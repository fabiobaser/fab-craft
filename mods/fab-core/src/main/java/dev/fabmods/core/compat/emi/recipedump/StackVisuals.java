package dev.fabmods.core.compat.emi.recipedump;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL21C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.system.MemoryUtil;

/**
 * English display names and rendered icons of stacks and recipe categories. Client (render) thread only.
 *
 * <p>Names are resolved against {@code en_us} regardless of the game language, between
 * {@link #begin()} and {@link #end()}. Icons are drawn by EMI into an offscreen buffer and stored
 * content-addressed, so identical looking stacks share one file.
 *
 * <p>{@code icon(...)} returns a placeholder. {@link #animate()}, called once per client tick after
 * the last icon, finds the icons that change over time and records them; {@link #finish()} then
 * yields the file name behind every placeholder.
 */
final class StackVisuals implements AutoCloseable {
    static final int ICON_SIZE = 64;

    /** Rounds in which every icon is rendered again to see whether it changed. */
    private static final int PROBE_ROUNDS = 3;
    private static final int PROBE_PAUSE_TICKS = 23;
    private static final long PROBE_BUDGET_NANOS = 15_000_000L;
    /** Ticks recorded per animated icon: loops of up to half of this are detected. */
    private static final int RECORD_TICKS = 200;
    /** Animated icons recorded at the same time. */
    private static final int RECORD_BATCH = 100;

    /** An icon as first rendered, plus its recording if it turns out to be animated. */
    private static final class Icon {
        final Consumer<GuiGraphics> draw;
        final byte[] still;
        final String stillHash;
        boolean animated;
        /** Distinct frames by hash, and the hash seen in each recorded tick. */
        Map<String, byte[]> frames;
        List<String> samples;
        byte[] result;

        Icon(Consumer<GuiGraphics> draw, byte[] still) {
            this.draw = draw;
            this.still = still;
            this.stillHash = hash(still);
        }
    }

    private final IconMode iconMode;
    private final Language english;
    private final Map<String, String> names = new HashMap<>();
    private final Map<String, String> iconFiles = new HashMap<>();
    private final Map<String, byte[]> icons = new LinkedHashMap<>();
    /** By placeholder. */
    private final Map<String, Icon> rendered = new LinkedHashMap<>();
    private List<Icon> probing;
    private int probeRound;
    private int probeIndex;
    private int pause = PROBE_PAUSE_TICKS;
    private List<Icon> animated;
    private int recordedIcons;
    private int recordedTicks;
    private Language previous;
    private TextureTarget target;

    StackVisuals(IconMode iconMode) {
        this.iconMode = iconMode;
        english = ClientLanguage.loadFrom(Minecraft.getInstance().getResourceManager(), List.of("en_us"), false);
    }

    /** Switches the game to English until {@link #end()}. */
    void begin() {
        previous = Language.getInstance();
        Language.inject(english);
    }

    void end() {
        if (previous != null) {
            Language.inject(previous);
            previous = null;
        }
    }

    /** PNG bytes by file name, for the writer. Filled by {@link #finish()}. */
    Map<String, byte[]> icons() {
        return icons;
    }

    /** @param identity cache key of the stack's appearance, or null to not cache */
    String name(EmiStack stack, String identity) {
        String cached = identity == null ? null : names.get(identity);
        if (cached != null) {
            return cached;
        }
        String name = stack.getName().getString();
        if (identity != null) {
            names.put(identity, name);
        }
        return name;
    }

    /** Returns the icon's placeholder, or null with {@link IconMode#NONE}. */
    String icon(EmiStack stack, String identity) throws IOException {
        if (iconMode == IconMode.NONE) {
            return null;
        }
        String cached = identity == null ? null : iconFiles.get(identity);
        if (cached != null) {
            return cached;
        }
        // Icon only: no amount text, remainder marker or other overlays.
        String file = add(graphics -> stack.render(graphics, 0, 0, 0f, EmiIngredient.RENDER_ICON));
        if (identity != null) {
            iconFiles.put(identity, file);
        }
        return file;
    }

    /** Returns the placeholder of the category's icon, as EMI shows it on its recipe tab, or null. */
    String icon(EmiRecipeCategory category) throws IOException {
        if (iconMode == IconMode.NONE) {
            return null;
        }
        return add(graphics -> {
            // Item icons would otherwise carry the same overlays as stacks in a slot.
            if (category.icon instanceof EmiStack stack) {
                stack.render(graphics, 0, 0, 0f, EmiIngredient.RENDER_ICON);
            } else {
                category.render(graphics, 0, 0, 0f);
            }
        });
    }

    private String add(Consumer<GuiGraphics> draw) throws IOException {
        Icon icon = new Icon(draw, render(draw));
        String placeholder = "icon#" + rendered.size();
        rendered.put(placeholder, icon);
        return placeholder;
    }

    /**
     * Does one tick of animation work and returns true when nothing is left. The game advances
     * animated textures once per tick, so consecutive calls see consecutive frames.
     */
    boolean animate() {
        if (probing == null) {
            probing = List.copyOf(rendered.values());
        }
        if (probeRound < PROBE_ROUNDS) {
            probe();
            return false;
        }
        if (animated == null) {
            animated = probing.stream().filter(icon -> icon.animated).toList();
        }
        if (recordedIcons < animated.size()) {
            record();
        }
        return recordedIcons >= animated.size();
    }

    /** Number of animated icons, once probing is done. */
    int animatedCount() {
        return animated == null ? 0 : animated.size();
    }

    private void probe() {
        if (pause > 0) {
            pause--;
            return;
        }
        long deadline = System.nanoTime() + PROBE_BUDGET_NANOS;
        while (probeIndex < probing.size() && System.nanoTime() < deadline) {
            Icon icon = probing.get(probeIndex++);
            if (!icon.animated) {
                byte[] now = tryRender(icon);
                icon.animated = now != null && !hash(now).equals(icon.stillHash);
            }
        }
        if (probeIndex >= probing.size()) {
            probeIndex = 0;
            probeRound++;
            pause = PROBE_PAUSE_TICKS;
        }
    }

    private void record() {
        List<Icon> batch = animated.subList(recordedIcons, Math.min(recordedIcons + RECORD_BATCH, animated.size()));
        for (Icon icon : batch) {
            if (icon.samples == null) {
                icon.frames = new HashMap<>();
                icon.samples = new ArrayList<>(RECORD_TICKS);
            }
            byte[] now = tryRender(icon);
            byte[] frame = now == null ? icon.still : now;
            String hash = hash(frame);
            icon.frames.putIfAbsent(hash, frame);
            icon.samples.add(hash);
        }
        if (++recordedTicks >= RECORD_TICKS) {
            batch.forEach(StackVisuals::encode);
            recordedTicks = 0;
            recordedIcons += batch.size();
        }
    }

    private static void encode(Icon icon) {
        // Images numbered in hash order, so the loop's starting point depends only on its content.
        List<String> hashes = icon.frames.keySet().stream().sorted().toList();
        Map<String, Integer> numbers = new HashMap<>();
        for (int i = 0; i < hashes.size(); i++) {
            numbers.put(hashes.get(i), i);
        }
        int[] samples = icon.samples.stream().mapToInt(numbers::get).toArray();
        icon.result = Apng.encode(hashes.stream().map(icon.frames::get).toList(), Apng.loop(samples));
        icon.frames = null;
        icon.samples = null;
    }

    /** A failed re-render leaves the icon as first rendered. */
    private byte[] tryRender(Icon icon) {
        try {
            return render(icon.draw);
        } catch (VirtualMachineError e) {
            throw e;
        } catch (Throwable t) {
            RecipeDump.LOGGER.debug("Could not render an icon again", t);
            return null;
        }
    }

    /** File name by placeholder. Fills {@link #icons()}. */
    Map<String, String> finish() {
        Map<String, String> files = new HashMap<>();
        rendered.forEach((placeholder, icon) -> {
            byte[] png = icon.result == null ? icon.still : icon.result;
            String file = hash(png) + ".png";
            icons.putIfAbsent(file, png);
            files.put(placeholder, file);
        });
        return files;
    }

    private byte[] render(Consumer<GuiGraphics> draw) throws IOException {
        Minecraft mc = Minecraft.getInstance();
        if (target == null) {
            target = new TextureTarget(ICON_SIZE, ICON_SIZE, true, Minecraft.ON_OSX);
            target.setClearColor(0f, 0f, 0f, 0f);
        }
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);

        // Same projection as the in-game GUI, covering one 16x16 slot.
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(
                new Matrix4f().setOrtho(0f, 16f, 16f, 0f, 1000f, 21000f), VertexSorting.ORTHOGRAPHIC_Z);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.identity();
        modelView.translate(0f, 0f, -11000f);
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
        try {
            GuiGraphics graphics = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            try {
                draw.accept(graphics);
            } finally {
                graphics.flush();
            }
            try (NativeImage image = new NativeImage(ICON_SIZE, ICON_SIZE, false)) {
                readPixels(image);
                return image.asByteArray();
            }
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    /**
     * Copies the offscreen buffer into the image, top row first.
     *
     * <p>Not with {@link NativeImage#downloadTexture}: that reads whatever texture OpenGL has bound, at its full size.
     * An item renderer that binds a texture past Minecraft's state cache makes the bind before it a no-op, and a
     * larger texture then overruns the image and crashes the JVM. This call never writes more than the icon.
     */
    private void readPixels(NativeImage image) {
        ByteBuffer pixels = MemoryUtil.memAlloc(ICON_SIZE * ICON_SIZE * 4);
        try {
            GL30C.glBindFramebuffer(GL30C.GL_FRAMEBUFFER, target.frameBufferId);
            GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER, 0);
            GL11C.glPixelStorei(GL11C.GL_PACK_ALIGNMENT, 4);
            GL11C.glPixelStorei(GL11C.GL_PACK_ROW_LENGTH, 0);
            GL11C.glPixelStorei(GL11C.GL_PACK_SKIP_ROWS, 0);
            GL11C.glPixelStorei(GL11C.GL_PACK_SKIP_PIXELS, 0);
            GL11C.glReadPixels(0, 0, ICON_SIZE, ICON_SIZE, GL11C.GL_RGBA, GL11C.GL_UNSIGNED_BYTE, pixels);
            // RGBA bytes read as a little-endian int are the ABGR value NativeImage takes.
            pixels.order(ByteOrder.LITTLE_ENDIAN);
            for (int y = 0; y < ICON_SIZE; y++) {
                for (int x = 0; x < ICON_SIZE; x++) {
                    image.setPixelRGBA(x, ICON_SIZE - 1 - y, pixels.getInt((y * ICON_SIZE + x) * 4));
                }
            }
        } finally {
            MemoryUtil.memFree(pixels);
        }
    }

    @Override
    public void close() {
        end();
        if (target != null) {
            target.destroyBuffers();
            target = null;
        }
    }

    private static String hash(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data), 0, 12);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

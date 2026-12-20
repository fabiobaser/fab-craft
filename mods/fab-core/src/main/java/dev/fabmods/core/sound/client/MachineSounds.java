package dev.fabmods.core.sound.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.lowdragmc.mbd2.client.MachineSound;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.MachineState;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineClientTickEvent;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.sound.EarProtection;
import java.io.Reader;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import org.slf4j.Logger;

/**
 * Plays the machine sounds of Multiblocked2 machines in place of MBD2.
 *
 * <p>MBD2 starts a state's sound when the client learns of a new state, but LDLib2 hands it the old state first: so it
 * starts the sound of the state the machine has just left, which stops on the next tick. It also plays nothing for a
 * machine that was already working when it came into view. So Fab Core cancels every sound MBD2 starts and plays them
 * itself: each client tick it starts the current state's sound if the machine has none playing for that state. A sound
 * that does not loop is started once per state, as MBD2 means it to.
 *
 * <p>A machine with very short recipes (the Boiler: one tick) drops to its idle state for a few ticks between two
 * recipes. A sound keeps playing while the machine is in a state without a sound of its own, for
 * {@code hold_ticks} after it last was in the sound's state ({@code assets/<namespace>/machine_sounds.json}, the
 * last resource pack wins), so such a machine sounds steady instead of starting its loop again and again.
 *
 * <p>It also makes machine sounds quieter while the player wears ear protection on the head ({@link EarProtection}):
 * from the start of a sound and every tick after, so putting it on or off changes a playing loop at once.
 */
@EventBusSubscriber(modid = FabCore.MOD_ID, value = Dist.CLIENT)
public final class MachineSounds {
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * The settings from {@code machine_sounds.json}.
     *
     * @param holdTicks how long a sound keeps playing after its machine left the sound's state for a state without
     *                  a sound
     */
    public record Settings(int holdTicks) {
        public static final Settings DEFAULT = new Settings(20);
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, 1200).optionalFieldOf("hold_ticks", DEFAULT.holdTicks).forGetter(Settings::holdTicks)
        ).apply(i, Settings::new));
    }

    private static volatile Settings settings = Settings.DEFAULT;

    /** The volume each machine sound was made with, before ear protection. */
    private static final Map<MachineSound, Float> BASE_VOLUME = new WeakHashMap<>();
    /** The sounds Fab Core started; MBD2's own are cancelled. */
    private static final Set<MachineSound> OWN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<MBDMachine, Playing> PLAYING = new WeakHashMap<>();

    /** The sound a machine plays, for which state, and the game time the machine was last in that state. */
    private static final class Playing {
        final String state;
        MachineSound sound;
        long lastInState;

        Playing(String state, long now) {
            this.state = state;
            this.lastInState = now;
        }
    }

    private MachineSounds() {
    }

    public static Settings settings() {
        return settings;
    }

    @SubscribeEvent
    static void onPlaySound(PlaySoundEvent event) {
        if (event.getSound() instanceof MachineSound sound) {
            if (OWN.contains(sound)) {
                muffle(sound);
            } else {
                event.setSound(null);
            }
        }
    }

    @SubscribeEvent
    static void onClientTick(MachineClientTickEvent event) {
        MBDMachine machine = event.getMachine();
        ClientLevel level = Minecraft.getInstance().level;
        MachineState state = machine.getMachineState();
        Playing playing = PLAYING.get(machine);
        if (level == null || state == null || !state.machineSound().isEnable()) {
            // No sound of its own: a playing sound runs on until its hold time is over.
            if (playing != null && playing.sound != null) {
                muffle(playing.sound);
            }
            return;
        }
        long now = level.getGameTime();
        String name = machine.getMachineStateName();
        if (playing == null || !playing.state.equals(name)) {
            if (playing != null && playing.sound != null) {
                playing.sound.release();
            }
            playing = new Playing(name, now);
            PLAYING.put(machine, playing);
            start(machine, state, playing);
            return;
        }
        playing.lastInState = now;
        MachineSound sound = playing.sound;
        if (sound == null || sound.isStopped() && sound.loop) {
            start(machine, state, playing);
        } else {
            muffle(sound);
        }
    }

    private static void start(MBDMachine machine, MachineState state, Playing playing) {
        MachineSound sound = state.createMachineSound(machine.getPos(), () -> isWanted(machine, playing));
        playing.sound = sound;
        if (sound != null) {
            OWN.add(sound);
            sound.play();
        }
    }

    private static boolean isWanted(MBDMachine machine, Playing playing) {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && PLAYING.get(machine) == playing
                && level.getGameTime() - playing.lastInState <= settings.holdTicks();
    }

    private static void muffle(MachineSound sound) {
        float base = BASE_VOLUME.computeIfAbsent(sound, s -> s.volume);
        sound.volume = base * EarProtection.volumeFactor(Minecraft.getInstance().player);
    }

    @SubscribeEvent
    static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) MachineSounds::load);
    }

    private static void load(ResourceManager manager) {
        Settings loaded = Settings.DEFAULT;
        for (Resource resource : manager.getResourceStack(FabCore.id("machine_sounds.json"))) {
            try (Reader reader = resource.openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                loaded = Settings.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
            } catch (Exception e) {
                LOGGER.error("Could not read machine_sounds.json from {}", resource.sourcePackId(), e);
            }
        }
        settings = loaded;
    }
}

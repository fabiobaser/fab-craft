package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.machine.IMultiController;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.lowdragmc.mbd2.common.trait.IAutoIOTrait;
import com.lowdragmc.mbd2.common.trait.IProxyAutoIOTrait;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Fab Core's own auto IO for the hatches, in place of MBD2's (its {@code auto_io_panel} offered settings that make no
 * sense, such as an output hatch that pulls inputs). Each of the six sides of a hatch is on or off; what an active side
 * does follows the hatch's direction: an input hatch pulls from the neighbour, an output hatch pushes into it. Sides that
 * face a block of a formed machine the hatch belongs to are locked. Hatches without a direction (AE2) have none.
 *
 * <p>The sides are kept in the hatch's custom data ({@code fabcore.auto_io}): {@code off}, a bit per world direction
 * that the player switched off, and {@code front}, the side that faced the player when the hatch was placed (the
 * panel names the sides from there; hatches have no facing of their own). The data stays when the wrench or a button
 * swaps the hatch for another direction. How often a hatch moves is {@code auto_io_interval} in its stage's
 * {@code hatches} JSON.
 *
 * <p>The moving itself is the trait's own {@link IProxyAutoIOTrait#handleAutoIO}. MBD2 21.1.1.a looks up the
 * neighbour of items and fluids at {@code port.relative(side)}, but that of energy, chemicals and heat at
 * {@code port} itself, so those traits get the neighbour's position and the opposite side instead.
 */
public final class HatchAutoIO {
    public static final String KEY = "auto_io";
    public static final String OFF = "off";
    public static final String FRONT = "front";
    public static final String TAB_ID = FabCore.MOD_ID + ":auto_io_tab";

    /** The sides as the panel names them, seen by a player standing in front of the hatch. */
    public enum Side {
        TOP, LEFT, FRONT, RIGHT, BACK, BOTTOM;

        public String key() {
            return "fabcore.hatch.auto_io.side." + name().toLowerCase(java.util.Locale.ROOT);
        }

        /** The direction in the world of this side of a hatch whose front is {@code front} (horizontal). */
        public Direction in(Direction front) {
            return switch (this) {
                case FRONT -> front;
                case BACK -> front.getOpposite();
                case TOP -> Direction.UP;
                case BOTTOM -> Direction.DOWN;
                case LEFT -> front.getClockWise();   // looking at the front, the player's left
                case RIGHT -> front.getCounterClockWise();
            };
        }
    }

    private HatchAutoIO() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, HatchAutoIO::onTick);
        NeoForge.EVENT_BUS.addListener(BlockEvent.EntityPlaceEvent.class, HatchAutoIO::onPlace);
        // After Hatches and TraitUIs, which add the trait's UI and the direction buttons to the same screen.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MachineUIEvent.class, HatchAutoIO::onUI);
    }

    // ---------------------------------------------------------------- state

    /** The direction of a hatch, or null for a block that is no hatch or has none (AE2). */
    public static IO io(MBDMachine machine) {
        Hatches.Entry entry = Hatches.get(machine.getDefinition().id());
        if (entry == null || entry.variant() == null || entry.variant().direction().isEmpty()) {
            return null;
        }
        return entry.variant().direction().get().equals(Hatches.INPUT) ? IO.IN : IO.OUT;
    }

    private static CompoundTag read(MBDMachine machine) {
        return machine.getCustomData().getCompound(FabCore.MOD_ID).getCompound(KEY);
    }

    private static void edit(MBDMachine machine, java.util.function.Consumer<CompoundTag> change) {
        CompoundTag copy = machine.getCustomData().copy();
        CompoundTag own = copy.getCompound(FabCore.MOD_ID);
        CompoundTag data = own.getCompound(KEY);
        change.accept(data);
        own.put(KEY, data);
        copy.put(FabCore.MOD_ID, own);
        machine.setCustomData(copy);
    }

    /** The side that faced the player when the hatch was placed; north for hatches placed before. */
    public static Direction front(MBDMachine machine) {
        CompoundTag data = read(machine);
        Direction front = data.contains(FRONT) ? Direction.from3DDataValue(data.getInt(FRONT)) : Direction.NORTH;
        return front.getAxis().isHorizontal() ? front : Direction.NORTH;
    }

    public static void setFront(MBDMachine machine, Direction front) {
        edit(machine, d -> d.putInt(FRONT, front.get3DDataValue()));
    }

    /** Whether the player has left this side on (every side is, until switched off). */
    public static boolean isOn(MBDMachine machine, Direction side) {
        return (read(machine).getByte(OFF) & (1 << side.ordinal())) == 0;
    }

    public static void set(MBDMachine machine, Direction side, boolean on) {
        edit(machine, d -> {
            int off = d.getByte(OFF);
            off = on ? off & ~(1 << side.ordinal()) : off | (1 << side.ordinal());
            d.putByte(OFF, (byte) off);
        });
    }

    /** Switches every side on or off; locked sides stay as they are, since they never move anything. */
    public static void setAll(MBDMachine machine, boolean on) {
        edit(machine, d -> d.putByte(OFF, (byte) (on ? 0 : 0b111111)));
    }

    /** The sides that face a block of a formed machine the hatch belongs to. */
    public static Set<Direction> locked(MBDMachine machine) {
        Set<Direction> locked = EnumSet.noneOf(Direction.class);
        if (!(machine instanceof IMultiPart part)) {
            return locked;
        }
        for (IMultiController c : part.getControllers()) {
            if (!(c instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
                continue;
            }
            Set<BlockPos> parts = Set.of(controller.getPartPositions());
            for (Direction side : Direction.values()) {
                BlockPos next = machine.getPos().relative(side);
                if (next.equals(controller.getPos()) || parts.contains(next)
                        || controller.getMultiblockState().isPosInCache(next)
                        || controller.getProxyWhileFormedPositions().contains(next)) {
                    locked.add(side);
                }
            }
        }
        return locked;
    }

    // ---------------------------------------------------------------- moving

    private static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getLevel() instanceof Level level) || level.isClientSide()
                || Hatches.get(BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock())) == null) {
            return;
        }
        IMachine.ofMachine(level, event.getPos()).ifPresent(m -> {
            if (m instanceof MBDMachine machine) {
                setFront(machine, player.getDirection().getOpposite());
            }
        });
    }

    private static void onTick(MachineTickEvent event) {
        MBDMachine machine = event.getMachine();
        Level level = machine.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        IO io = io(machine);
        if (io == null) {
            return;
        }
        int interval = Math.max(1, Hatches.get(machine.getDefinition().id()).settings().autoIoInterval());
        if ((level.getGameTime() + machine.getPos().asLong()) % interval != 0) {
            return;
        }
        move(machine, io);
    }

    /** Moves once over every side that is on and not locked. */
    public static void move(MBDMachine machine, IO io) {
        Set<Direction> locked = locked(machine);
        BlockPos pos = machine.getPos();
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait instanceof IAutoIOTrait own && own.getRuntimeAutoIO() != null && own.getRuntimeAutoIO().enable.get()) {
                own.getRuntimeAutoIO().enable.set(false); // MBD2's own auto IO would run beside this one
            }
            if (!(trait instanceof IProxyAutoIOTrait autoIO)) {
                continue;
            }
            boolean neighbourAtPort = trait instanceof ItemSlotCapabilityTrait || trait instanceof FluidTankCapabilityTrait;
            for (Direction side : Direction.values()) {
                if (locked.contains(side) || !isOn(machine, side)) {
                    continue;
                }
                if (neighbourAtPort) {
                    autoIO.handleAutoIO(pos, side, io);
                } else {
                    autoIO.handleAutoIO(pos.relative(side), side.getOpposite(), io);
                }
            }
        }
    }

    // ---------------------------------------------------------------- the panel

    /** What the panel shows, sent by the server: the hatch's front, the sides off and locked, and the neighbours. */
    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(FRONT, front(machine).get3DDataValue());
        tag.putByte(OFF, read(machine).getByte(OFF));
        int locked = 0;
        for (Direction d : locked(machine)) {
            locked |= 1 << d.ordinal();
        }
        tag.putByte("locked", (byte) locked);
        ListTag neighbours = new ListTag();
        for (Direction d : Direction.values()) {
            var block = machine.getLevel().getBlockState(machine.getPos().relative(d)).getBlock();
            neighbours.add(StringTag.valueOf(BuiltInRegistries.BLOCK.getKey(block).toString()));
        }
        tag.put("neighbours", neighbours);
        return tag;
    }

    private static void onUI(MachineUIEvent event) {
        MBDMachine machine = event.getMachine();
        IO io = io(machine);
        if (event.getUi() == null || io == null) {
            return;
        }
        UI ui = event.getUi();
        UIElement root = ui.getRootElement();
        UIElement strip = MachineTabs.strip(root, "fab-tabs");
        strip.addChild(tab(machine, io));
        // The hatch's screen comes from its MBD2 template: Fab Core's stylesheet is added for the tab.
        Stylesheet own = StylesheetManager.INSTANCE.getStylesheet(MachineScreens.STYLESHEET);
        if (own != null && !ui.getStylesheets().contains(own)) {
            List<Stylesheet> sheets = new ArrayList<>(ui.getStylesheets());
            sheets.add(own);
            event.setUi(UI.of(root, sheets, ui.getDynamicSize()));
        }
    }

    private static UIElement tab(MBDMachine machine, IO io) {
        Component title = Component.translatable("fabcore.hatch.auto_io");
        UIElement tab = MachineTabs.tab(TAB_ID, title, "fab-auto-io-handle");
        UIElement panel = tab.getChildren().get(1);
        panel.addClass("fab-auto-io-panel");
        panel.addChild(new Label().setText(title).addClass("fab-tab-title"));
        panel.addChild(new Label().setText(Component.translatable(io == IO.IN ? "fabcore.hatch.auto_io.pulls" : "fabcore.hatch.auto_io.pushes"))
                .addClass("fab-auto-io-text"));

        ResourceLocation id = machine.getDefinition().id();
        String texture = "sprite(" + id.getNamespace() + ":textures/block/hatch/" + id.getPath() + ".png) scale(0.8)";
        Map<Side, Button> buttons = new EnumMap<>(Side.class);
        UIElement net = new UIElement();
        net.addClass("fab-net");
        Side[][] layout = {
                {null, Side.TOP, null, null},
                {Side.LEFT, Side.FRONT, Side.RIGHT, Side.BACK},
                {null, Side.BOTTOM, null, null}};
        for (Side[] line : layout) {
            UIElement row = new UIElement();
            row.addClass("fab-net-row");
            for (Side side : line) {
                if (side == null) {
                    row.addChild(new UIElement().addClass("fab-net-gap"));
                    continue;
                }
                Button button = new Button();
                button.noText();
                button.addClass("fab-side");
                UIElement icon = new UIElement().addClass("fab-side-icon");
                icon.lss("overlay", texture);
                UIElement lock = new UIElement().addClass("fab-side-lock");
                button.addChildren(icon, lock);
                button.setOnServerClick(e -> {
                    Direction d = side.in(front(machine));
                    if (!locked(machine).contains(d)) {
                        set(machine, d, !isOn(machine, d));
                    }
                });
                buttons.put(side, button);
                row.addChild(button);
            }
            net.addChild(row);
        }
        panel.addChild(net);

        UIElement all = new UIElement();
        all.addClass("fab-modes");
        Button on = new Button().setText(Component.translatable("fabcore.hatch.auto_io.all_on"));
        on.addClass("fab-mode");
        on.setOnServerClick(e -> setAll(machine, true));
        Button off = new Button().setText(Component.translatable("fabcore.hatch.auto_io.all_off"));
        off.addClass("fab-mode");
        off.setOnServerClick(e -> setAll(machine, false));
        all.addChildren(on, off);
        panel.addChild(all);
        int interval = Hatches.get(machine.getDefinition().id()).settings().autoIoInterval();
        panel.addChild(new Label().setText(Component.translatable("fabcore.hatch.auto_io.interval",
                String.format(java.util.Locale.ROOT, "%.2f", interval / 20f).replaceAll("\\.?0+$", ""))).addClass("fab-auto-io-text"));

        BindableValue<Tag> value = new BindableValue<>();
        MachineScreens.show(value, false);
        value.bind(DataBindingBuilder.tagS2C(() -> data(machine)).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag c) {
                show(buttons, c, io);
            }
        }).build());
        panel.addChild(value);
        return tab;
    }

    private static void show(Map<Side, Button> buttons, CompoundTag tag, IO io) {
        Direction front = Direction.from3DDataValue(tag.getInt(FRONT));
        int off = tag.getByte(OFF);
        int locked = tag.getByte("locked");
        ListTag neighbours = tag.getList("neighbours", Tag.TAG_STRING);
        buttons.forEach((side, button) -> {
            Direction d = side.in(front);
            boolean isLocked = (locked & (1 << d.ordinal())) != 0;
            boolean isOn = !isLocked && (off & (1 << d.ordinal())) == 0;
            setClass(button, "fab-locked", isLocked);
            setClass(button, "fab-on", isOn);
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(neighbours.getString(d.ordinal())));
            Component state = isLocked ? Component.translatable("fabcore.hatch.auto_io.locked")
                    : isOn ? Component.translatable(io == IO.IN ? "fabcore.hatch.auto_io.pulling" : "fabcore.hatch.auto_io.pushing")
                    : Component.translatable("fabcore.hatch.auto_io.off");
            button.style(s -> s.tooltips(Component.translatable(side.key()), block.getName(), state));
        });
    }

    private static void setClass(UIElement element, String clazz, boolean on) {
        if (on) {
            element.addClass(clazz);
        } else {
            element.removeClass(clazz);
        }
    }
}

package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import dev.fabmods.core.FabCore;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The tabs of a machine screen ({@link MachineScreens}): words on the left edge of the screen, each of which shows another
 * view in place of the machine's own ({@link #view}). The look is in the stylesheet ({@code fab-nav}, {@code fab-nav-tab},
 * {@code fab-view}, {@code fab-on}).
 * <p>
 * The Hatches view lists every Fab Core hatch of the formed machine with its type and contents ({@link HatchCards}).
 */
public final class MachineTabs {
    /**
     * What a hatch holds: amount, capacity and unit (empty for items).
     *
     * @param contents what the Hatches view draws: {@code items} (a list of {@code item} and {@code count}), a {@code fluid},
     *                 or {@code name} (as JSON), {@code sprite} (in the block atlas) and {@code tint}; empty for only the amount
     */
    public record Amount(long amount, long capacity, String unit, CompoundTag contents) {
        public Amount(long amount, long capacity, String unit) {
            this(amount, capacity, unit, new CompoundTag());
        }
    }

    private static final List<BiFunction<Level, BlockPos, Amount>> CONTENT_TEXTS = new ArrayList<>();

    static {
        CONTENT_TEXTS.add(MachineTabs::items);
        CONTENT_TEXTS.add(MachineTabs::fluids);
        CONTENT_TEXTS.add(MachineTabs::energy);
    }

    private MachineTabs() {
    }

    /**
     * Adds a way to describe what a hatch holds, for contents NeoForge has no capability for (such as Mekanism's
     * chemicals). It returns null when the block holds nothing of its kind.
     */
    public static void addContentText(BiFunction<Level, BlockPos, Amount> text) {
        CONTENT_TEXTS.add(text);
    }

    static void add(UIElement root, MBDMultiblockMachine machine, MachinePanels.State state) {
        hatchesView(root, machine);
        MachinePanels.voidView(root, machine, state);
        MachinePanels.redstoneView(root, machine, state);
    }

    /**
     * Adds a tab with this ID and its view, which takes the place of the machine's own ({@code fab-main}) while the tab is
     * selected. The machine's view keeps its place in the layout, so the screen never changes its size.
     */
    static UIElement view(UIElement root, String id, Component title) {
        UIElement nav = root.getChildren().stream().filter(c -> c.hasClass("fab-nav")).findFirst().orElse(null);
        if (nav == null) {
            nav = MachineScreens.element("fab-nav");
            root.addChild(nav);
            Button machine = navTab(root, nav, FabCore.MOD_ID + ":machine_tab", Component.translatable("fabcore.machine.tab.machine"), null);
            machine.addClass("fab-on");
        }
        UIElement view = MachineScreens.element("fab-view");
        MachineScreens.show(view, false);
        root.addChild(view);
        navTab(root, nav, id, title, view);
        return view;
    }

    private static Button navTab(UIElement root, UIElement nav, String id, Component title, UIElement view) {
        Button tab = new Button();
        tab.setId(id);
        tab.setText(title);
        tab.addClass("fab-nav-tab");
        tab.setOnClick(e -> {
            nav.getChildren().forEach(t -> setClass(t, "fab-on", t == tab));
            for (UIElement child : root.getChildren()) {
                if (child.hasClass("fab-view")) {
                    MachineScreens.show(child, child == view);
                } else if (child.hasClass("fab-main")) {
                    child.setVisible(view == null);
                }
            }
        });
        nav.addChild(tab);
        return tab;
    }

    static void setClass(UIElement element, String clazz, boolean on) {
        if (on) {
            element.addClass(clazz);
        } else {
            element.removeClass(clazz);
        }
    }

    // ---------------------------------------------------------------- the folding side tab of the hatch screens

    /** The strip of tabs with this class on the screen; made when there is none. */
    static UIElement strip(UIElement root, String clazz) {
        for (UIElement child : root.getChildren()) {
            if (child.hasClass(clazz)) {
                return child;
            }
        }
        UIElement strip = new UIElement();
        strip.addClass(clazz);
        root.addChild(strip);
        return strip;
    }

    /** A tab: a handle that folds out its panel on a click ({@link HatchAutoIO}). */
    static UIElement tab(String id, Component tooltip, String handleClass) {
        UIElement tab = new UIElement();
        tab.setId(id);
        tab.addClass("fab-tab");
        UIElement panel = new UIElement();
        panel.addClass("fab-tab-panel");
        Button handle = new Button();
        handle.noText();
        handle.addClass("fab-tab-handle");
        handle.addClass(handleClass);
        handle.style(s -> s.tooltips(tooltip));
        handle.setOnClick(e -> {
            if (panel.hasClass("fab-open")) {
                panel.removeClass("fab-open");
            } else {
                panel.addClass("fab-open");
            }
        });
        tab.addChildren(handle, panel);
        return tab;
    }

    // ---------------------------------------------------------------- the Hatches view

    private static void hatchesView(UIElement root, MBDMultiblockMachine machine) {
        UIElement view = view(root, "fabcore:hatches_tab", Component.translatable("fabcore.machine.tab.hatches"));
        HatchCards cards = new HatchCards(view, machine.getLevel().registryAccess());
        BindableValue<Tag> data = new BindableValue<>();
        MachineScreens.show(data, false);
        data.bind(DataBindingBuilder.tagS2C(() -> hatches(machine)).onRemoteSyncReceived(cards::show).build());
        view.addChild(data);
    }

    /** The hatches of the formed machine: block, position, type, direction and contents. */
    public static ListTag hatches(MBDMultiblockMachine machine) {
        ListTag list = new ListTag();
        Level level = machine.getLevel();
        if (level == null || !machine.isFormed()) {
            return list;
        }
        for (BlockPos pos : machine.getPartPositions()) {
            var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
            Hatches.Entry entry = Hatches.get(id);
            if (entry == null || entry.variant() == null) {
                continue;
            }
            CompoundTag row = new CompoundTag();
            row.putString("type", entry.variant().type());
            entry.variant().direction().ifPresent(d -> row.putString("direction", d));
            row.putLong("pos", pos.asLong());
            Amount amount = contents(level, pos);
            if (amount != null) {
                row.putLong("amount", amount.amount());
                row.putLong("capacity", amount.capacity());
                row.putString("unit", amount.unit());
                row.merge(amount.contents());
            }
            list.add(row);
        }
        return list;
    }

    public static Amount contents(Level level, BlockPos pos) {
        for (var text : CONTENT_TEXTS) {
            Amount c = text.apply(level, pos);
            if (c != null) {
                return c;
            }
        }
        return null;
    }

    static Component text(long amount, long capacity, String unit) {
        NumberFormat f = NumberFormat.getIntegerInstance(Locale.ROOT);
        return Component.translatable("fabcore.machine.tab.amount", f.format(amount), f.format(capacity), unit);
    }

    private static Amount items(Level level, BlockPos pos) {
        var items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        if (items == null || items.getSlots() == 0) {
            return null;
        }
        long count = 0;
        long capacity = 0;
        ListTag list = new ListTag();
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            count += stack.getCount();
            capacity += items.getSlotLimit(i);
            if (!stack.isEmpty()) {
                CompoundTag item = new CompoundTag();
                item.put("item", stack.copyWithCount(1).save(level.registryAccess()));
                item.putInt("count", stack.getCount());
                list.add(item);
            }
        }
        CompoundTag contents = new CompoundTag();
        contents.put("items", list);
        return new Amount(count, capacity, "", contents);
    }

    private static Amount fluids(Level level, BlockPos pos) {
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        if (fluids == null || fluids.getTanks() == 0) {
            return null;
        }
        long amount = 0;
        long capacity = 0;
        CompoundTag contents = new CompoundTag();
        for (int i = 0; i < fluids.getTanks(); i++) {
            FluidStack fluid = fluids.getFluidInTank(i);
            amount += fluid.getAmount();
            capacity += fluids.getTankCapacity(i);
            if (!fluid.isEmpty() && contents.isEmpty()) {
                contents.put("fluid", fluid.copyWithAmount(1).save(level.registryAccess()));
            }
        }
        return new Amount(amount, capacity, "mB", contents);
    }

    private static Amount energy(Level level, BlockPos pos) {
        var energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (energy == null || energy.getMaxEnergyStored() == 0) {
            return null;
        }
        return new Amount(energy.getEnergyStored(), energy.getMaxEnergyStored(), "FE");
    }
}

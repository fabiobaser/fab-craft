package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ScrollerView;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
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
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * The side tabs of a machine screen ({@link MachineScreens}): a strip of handles to the right of the screen, each
 * folding out its panel beside it (the pattern of MBD2's own auto IO tab). The look is in the stylesheet
 * ({@code fab-tabs}, {@code fab-tab}, {@code fab-tab-handle}, {@code fab-tab-panel}, {@code fab-open}).
 * <p>
 * The Hatches tab lists every Fab Core hatch of the formed machine with its type, direction and contents. The server
 * sends the list as one tag, and the client rebuilds the rows from it, so they need no slots or bindings of their own.
 */
public final class MachineTabs {
    /** What a hatch holds: amount, capacity and unit (empty for items). */
    public record Amount(long amount, long capacity, String unit) {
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
        UIElement top = strip(root, "fab-tabs");
        top.addChild(hatchesTab(machine));
        top.addChild(MachinePanels.voidTab(machine, state));
        strip(root, "fab-tabs-bottom").addChild(MachinePanels.redstoneTab(machine, state));
    }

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

    static UIElement tab(String id, Component tooltip, String handleClass) {
        return tab(id, tooltip, handleClass, false);
    }

    /**
     * A tab: a handle that folds out its panel on a click. {@code left}: the panel lies left of the handle, for tabs on
     * the left of the screen.
     */
    static UIElement tab(String id, Component tooltip, String handleClass, boolean left) {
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
        if (left) {
            tab.addChildren(panel, handle);
        } else {
            tab.addChildren(handle, panel);
        }
        return tab;
    }

    private static UIElement hatchesTab(MBDMultiblockMachine machine) {
        Component title = Component.translatable("fabcore.machine.tab.hatches");
        UIElement tab = tab("fabcore:hatches_tab", title, "fab-hatches-handle");
        UIElement panel = tab.getChildren().get(1);
        panel.addChild(new Label().setText(title).addClass("fab-tab-title"));
        ScrollerView rows = new ScrollerView();
        rows.addClass("fab-hatch-rows");
        panel.addChild(rows);
        BindableValue<Tag> data = new BindableValue<>();
        MachineScreens.show(data, false);
        data.bind(DataBindingBuilder.tagS2C(() -> hatches(machine)).onRemoteSyncReceived(tag -> fill(rows, tag)).build());
        panel.addChild(data);
        return tab;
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
            }
            list.add(row);
        }
        return list;
    }

    /** Rows shown at once; more scroll. */
    static final int VISIBLE_ROWS = 6;
    /** Height of one row in GUI pixels, with the gap: two lines of text and the padding. */
    static final int ROW_HEIGHT = 25;

    private static void fill(ScrollerView rows, Tag tag) {
        rows.clearAllScrollViewChildren();
        int count = tag instanceof ListTag l ? l.size() : 0;
        rows.lss("height", String.valueOf(Math.max(1, Math.min(count, VISIBLE_ROWS)) * ROW_HEIGHT), StyleOrigin.INLINE);
        if (!(tag instanceof ListTag list) || list.isEmpty()) {
            rows.addScrollViewChild(new Label().setText(Component.translatable("fabcore.machine.tab.no_hatches")));
            return;
        }
        for (Tag t : list) {
            CompoundTag row = (CompoundTag) t;
            String type = row.getString("type");
            UIElement element = new UIElement();
            element.addClass("fab-hatch-row");
            UIElement ring = new UIElement();
            ring.addClass("fab-ring");
            ring.addClass("fab-type-" + type);
            Component name = row.contains("direction")
                    ? Component.translatable("fabcore.machine.tab.hatch", Component.translatable("fabcore.hatch.type." + type),
                    Component.translatable("fabcore.hatch." + row.getString("direction")))
                    : Component.translatable("fabcore.hatch.type." + type);
            Label label = new Label();
            label.setText(name);
            label.addClass("fab-hatch-name");
            Component contents = row.contains("capacity")
                    ? text(row.getLong("amount"), row.getLong("capacity"), row.getString("unit")) : Component.empty();
            Label amount = new Label();
            amount.setText(contents);
            amount.addClass("fab-hatch-contents");
            BlockPos pos = BlockPos.of(row.getLong("pos"));
            element.style(s -> s.tooltips(Component.translatable("fabcore.machine.tab.hatch_pos", pos.getX(), pos.getY(), pos.getZ())));
            UIElement text = new UIElement();
            text.addClass("fab-hatch-text");
            text.addChildren(label, amount);
            element.addChildren(ring, text);
            rows.addScrollViewChild(element);
        }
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
        for (int i = 0; i < items.getSlots(); i++) {
            count += items.getStackInSlot(i).getCount();
            capacity += items.getSlotLimit(i);
        }
        return new Amount(count, capacity, "");
    }

    private static Amount fluids(Level level, BlockPos pos) {
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        if (fluids == null || fluids.getTanks() == 0) {
            return null;
        }
        long amount = 0;
        long capacity = 0;
        for (int i = 0; i < fluids.getTanks(); i++) {
            amount += fluids.getFluidInTank(i).getAmount();
            capacity += fluids.getTankCapacity(i);
        }
        return new Amount(amount, capacity, "mB");
    }

    private static Amount energy(Level level, BlockPos pos) {
        var energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (energy == null || energy.getMaxEnergyStored() == 0) {
            return null;
        }
        return new Amount(energy.getEnergyStored(), energy.getMaxEnergyStored(), "FE");
    }
}

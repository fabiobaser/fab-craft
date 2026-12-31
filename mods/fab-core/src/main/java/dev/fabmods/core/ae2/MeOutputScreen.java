package dev.fabmods.core.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.storage.cells.StorageCell;
import appeng.me.cells.BasicCellInventory;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ProgressBar;
import dev.fabmods.core.multiblock.MachineScreens;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The ME Output Hatch's part of its screen (mockup: {@code docs/design/me-output-hatch}): the cell slot with its fill,
 * a read-only grid of what is in the cell, and a status line. The rest of the hatch's screen comes from
 * {@code multiblock/Hatches} (title, inventory).
 */
final class MeOutputScreen {
    static final int SHOWN = 9;

    private MeOutputScreen() {
    }

    static void template(UIElement container, String id) {
        container.lss("flex-direction", "column");
        container.lss("gap-all", "2");
        UIElement top = new UIElement();
        top.lss("flex-direction", "row");
        top.lss("gap-all", "4");
        top.lss("align-items", "center");
        top.addChild(new ItemSlot().setId(id + "_cell"));
        UIElement info = new UIElement();
        info.lss("flex-direction", "column");
        info.lss("gap-all", "1");
        info.addChild(new Label().setId(id + "_name"));
        ProgressBar bar = MachineScreens.bar("fab-cell-bar");
        bar.setId(id + "_bar");
        bar.setRange(0, 1);
        bar.label(l -> l.setText(Component.empty()));
        info.addChild(bar);
        info.addChild(new Label().setId(id + "_bytes").addClass("fab-dim"));
        top.addChild(info);
        container.addChild(top);
        container.addChild(new Label().setText(Component.translatable("fabcore.me_output.in_cell")).addClass("fab-dim"));
        UIElement grid = new UIElement();
        grid.lss("flex-direction", "row");
        for (int i = 0; i < SHOWN; i++) {
            grid.addChild(new ItemSlot().setId(id + "_c" + i)); // a local slot: shows, holds nothing
        }
        container.addChild(grid);
        container.addChild(new Label().setId(id + "_status"));
    }

    static void init(MeOutputTrait trait, UI ui, String id) {
        ui.selectId(id + "_cell", ItemSlot.class).findFirst().ifPresent(slot -> slot.bind(trait.cell, 0));
        UIElement container = ui.selectId(id).findFirst().orElse(null);
        if (container == null) {
            return;
        }
        BindableValue<Tag> value = new BindableValue<>();
        value.lss("display", "none");
        value.bind(DataBindingBuilder.tagS2C(() -> data(trait)).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag c) {
                show(ui, id, c, trait.getMachine().getLevel().registryAccess());
            }
        }).build());
        container.addChild(value);
    }

    /** What the client shows: the cell's name and fill, up to {@value #SHOWN} kinds it holds, and the status. */
    static CompoundTag data(MeOutputTrait trait) {
        CompoundTag tag = new CompoundTag();
        StorageCell storage = trait.storage();
        ItemStack stack = trait.cell.getStackInSlot(0);
        String status = storage == null ? "no_cell" : !trait.takesProducts() ? "full" : trait.isOnline() ? "online" : "no_network";
        tag.putString("status", status);
        if (storage != null) {
            tag.putString("cell", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            if (storage instanceof BasicCellInventory basic) {
                tag.putLong("used", basic.getUsedBytes());
                tag.putLong("total", basic.getTotalBytes());
                tag.putLong("types", basic.getStoredItemTypes());
                tag.putLong("total_types", basic.getTotalItemTypes());
            }
            List<Object2LongMap.Entry<AEKey>> entries = new ArrayList<>();
            storage.getAvailableStacks().forEach(entries::add);
            entries.sort(Comparator.comparingLong((Object2LongMap.Entry<AEKey> e) -> e.getLongValue()).reversed());
            ListTag list = new ListTag();
            for (int i = 0; i < Math.min(SHOWN, entries.size()); i++) {
                CompoundTag e = new CompoundTag();
                e.put("key", entries.get(i).getKey().toTagGeneric(trait.getMachine().getLevel().registryAccess()));
                e.putLong("amount", entries.get(i).getLongValue());
                list.add(e);
            }
            tag.put("contents", list);
        }
        return tag;
    }

    private static void show(UI ui, String id, CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        boolean hasCell = tag.contains("cell");
        Component name = hasCell ? new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("cell")))).getHoverName()
                : Component.translatable("fabcore.me_output.insert_cell");
        ui.selectId(id + "_name", Label.class).findFirst().ifPresent(l -> l.setText(name));
        long used = tag.getLong("used");
        long total = tag.getLong("total");
        ui.selectId(id + "_bar", ProgressBar.class).findFirst().ifPresent(b -> {
            b.lss("display", hasCell && total > 0 ? "flex" : "none");
            b.setProgress(total > 0 ? (float) used / total : 0);
        });
        ui.selectId(id + "_bytes", Label.class).findFirst().ifPresent(l -> l.setText(hasCell && total > 0
                ? Component.translatable("fabcore.me_output.bytes", used, total, tag.getLong("types"), tag.getLong("total_types"))
                : Component.empty()));
        ListTag contents = tag.getList("contents", Tag.TAG_COMPOUND);
        for (int i = 0; i < SHOWN; i++) {
            CompoundTag e = i < contents.size() ? contents.getCompound(i) : null;
            ItemStack shown = e == null ? ItemStack.EMPTY : MeStockingTrait.display(AEKey.fromTagGeneric(provider, e.getCompound("key")), e.getLong("amount"));
            ui.selectId(id + "_c" + i, ItemSlot.class).findFirst().ifPresent(v -> v.setValue(shown, false));
        }
        String status = tag.getString("status");
        ui.selectId(id + "_status", Label.class).findFirst()
                .ifPresent(l -> l.setText(Component.translatable("fabcore.me_output.status." + status)));
    }
}

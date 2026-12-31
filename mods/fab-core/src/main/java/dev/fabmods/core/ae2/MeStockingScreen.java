package dev.fabmods.core.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextField;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * The ME Stocking Input Hatch's part of its screen (mockup: {@code docs/design/me-stocking-input-hatch}): the Keep row
 * of config slots (EMI drag and drop, a click with a stack, the mouse wheel, a right-click to clear), the Holds row
 * with the stock, the amount field of the chosen slot and a status line. The server sends the state as one tag; the
 * client sends each change as a command tag ({@link MeStockingTrait#command}).
 */
final class MeStockingScreen {
    private MeStockingScreen() {
    }

    static void template(UIElement container, String id) {
        container.lss("flex-direction", "column");
        container.lss("gap-all", "2");
        container.lss("width", "162"); // nine slots
    }

    static void init(MeStockingTrait trait, UI ui, String id) {
        UIElement container = ui.selectId(id).findFirst().orElse(null);
        if (container == null) {
            return;
        }
        HolderLookup.Provider provider = trait.getMachine().getLevel().registryAccess();
        BindableValue<Tag> command = new BindableValue<>();
        command.lss("display", "none");
        command.bind(DataBindingBuilder.tagC2S(tag -> {
            if (tag instanceof CompoundTag c) {
                trait.command(c, provider);
            }
        }).build());
        int[] nonce = {0};
        var send = new Object() {
            void op(int slot, String op, CompoundTag extra) {
                CompoundTag tag = extra.copy();
                tag.putInt("n", ++nonce[0]);
                tag.putInt("slot", slot);
                tag.putString("op", op);
                command.setValue(tag, true);
            }
        };
        int[] selected = {-1};
        CompoundTag[] state = {new CompoundTag()};

        container.addChild(new Label().setText(Component.translatable("fabcore.me_stocking.keep")).addClass("fab-dim"));
        UIElement keepRow = row();
        List<ItemSlot> keep = new ArrayList<>();
        UIElement amountRow = new UIElement();
        amountRow.lss("gap-all", "2");
        Label amountName = new Label();
        TextField amountField = new TextField();
        amountField.setNumbersOnlyLong(1, Long.MAX_VALUE);
        amountField.lss("width", "84");
        for (int i = 0; i < MeStockingTrait.SLOTS; i++) {
            int slot = i;
            ItemSlot s = new ItemSlot().xeiPhantom();
            s.registerValueListener(stack -> {
                AEKey key = MeStockingTrait.keyOf(stack);
                if (key != null && !key.equals(keyAt(state[0], slot, "config", provider))) {
                    CompoundTag extra = new CompoundTag();
                    extra.put("key", key.toTagGeneric(provider));
                    send.op(slot, "set", extra);
                }
            });
            s.addEventListener(UIEvents.MOUSE_DOWN, e -> {
                ItemStack carried = s.getModularUI() == null || s.getModularUI().getMenu() == null
                        ? ItemStack.EMPTY : s.getModularUI().getMenu().getCarried();
                if (e.button == 1) {
                    send.op(slot, "clear", new CompoundTag());
                } else if (!carried.isEmpty()) {
                    AEKey key = MeStockingTrait.keyOf(carried);
                    if (key != null) {
                        CompoundTag extra = new CompoundTag();
                        extra.put("key", key.toTagGeneric(provider));
                        send.op(slot, "set", extra);
                    }
                } else if (keyAt(state[0], slot, "config", provider) != null) {
                    selected[0] = slot;
                    showAmount(state[0], slot, provider, amountRow, amountName, amountField);
                }
                e.stopPropagation();
            });
            s.addEventListener(UIEvents.MOUSE_WHEEL, e -> wheel(e, state[0], slot, provider, send::op));
            s.getStyle().appendTooltips(Component.translatable("fabcore.me_stocking.keep.tooltip"));
            keep.add(s);
            keepRow.addChild(s);
        }
        container.addChild(keepRow);
        container.addChild(new Label().setText(Component.translatable("fabcore.me_stocking.holds")).addClass("fab-dim"));
        UIElement holdsRow = row();
        List<ItemSlot> holds = new ArrayList<>();
        for (int i = 0; i < MeStockingTrait.SLOTS; i++) {
            ItemSlot s = new ItemSlot();
            holds.add(s);
            holdsRow.addChild(s);
        }
        container.addChild(holdsRow);

        Button set = new Button().setText(Component.translatable("fabcore.me_stocking.set"));
        set.setOnClick(e -> {
            if (selected[0] >= 0 && !amountField.getText().isEmpty()) {
                CompoundTag extra = new CompoundTag();
                extra.putLong("amount", Long.parseLong(amountField.getText()));
                send.op(selected[0], "amount", extra);
            }
        });
        Button clear = new Button().setText(Component.translatable("fabcore.me_stocking.clear"));
        clear.setOnClick(e -> {
            if (selected[0] >= 0) {
                send.op(selected[0], "clear", new CompoundTag());
                selected[0] = -1;
                amountRow.lss("display", "none");
            }
        });
        UIElement amount = row();
        amount.lss("gap-all", "3");
        for (Button button : List.of(set, clear)) {
            button.lss("width", "36");
        }
        amount.addChildren(amountField, set, clear);
        amountRow.addChildren(amountName, amount);
        amountRow.lss("display", "none");
        container.addChild(amountRow);
        Label status = new Label();
        container.addChild(status);

        BindableValue<Tag> value = new BindableValue<>();
        value.lss("display", "none");
        value.bind(DataBindingBuilder.tagS2C(() -> data(trait, provider)).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag c) {
                state[0] = c;
                show(c, provider, keep, holds, status);
                if (selected[0] >= 0 && keyAt(c, selected[0], "config", provider) == null) {
                    selected[0] = -1;
                    amountRow.lss("display", "none");
                }
            }
        }).build());
        container.addChild(value);
        container.addChild(command);
    }

    private static UIElement row() {
        UIElement row = new UIElement();
        row.lss("flex-direction", "row");
        return row;
    }

    private interface Sender {
        void op(int slot, String op, CompoundTag extra);
    }

    /** The mouse wheel: ±1, with Shift ±64 items or ±1,000 mB. */
    private static void wheel(UIEvent e, CompoundTag state, int slot, HolderLookup.Provider provider, Sender send) {
        AEKey key = keyAt(state, slot, "config", provider);
        if (key == null || e.deltaY == 0) {
            return;
        }
        long step = e.isShiftDown() ? key instanceof appeng.api.stacks.AEItemKey ? 64 : 1000 : 1;
        CompoundTag extra = new CompoundTag();
        extra.putLong("delta", e.deltaY > 0 ? step : -step);
        send.op(slot, "add", extra);
        e.stopPropagation();
    }

    private static void showAmount(CompoundTag state, int slot, HolderLookup.Provider provider, UIElement row, Label name, TextField field) {
        AEKey key = keyAt(state, slot, "config", provider);
        if (key == null) {
            return;
        }
        name.setText(key.getDisplayName());
        field.setText(Long.toString(slotTag(state, slot).getLong("amount")));
        row.lss("display", "flex");
    }

    /** The state the client shows: each slot's config and stock, and the status. */
    static CompoundTag data(MeStockingTrait trait, HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        List<Component> shortOf = new ArrayList<>();
        for (int i = 0; i < MeStockingTrait.SLOTS; i++) {
            CompoundTag slot = new CompoundTag();
            GenericStack config = trait.slots.config[i];
            if (config != null) {
                slot.put("config", config.what().toTagGeneric(provider));
                slot.putLong("amount", config.amount());
                boolean full = config.what().equals(trait.slots.heldKey[i]) && trait.slots.held[i] >= config.amount();
                if (!full) {
                    shortOf.add(config.what().getDisplayName());
                }
            }
            if (trait.slots.heldKey[i] != null && trait.slots.held[i] > 0) {
                slot.put("held_key", trait.slots.heldKey[i].toTagGeneric(provider));
                slot.putLong("held", trait.slots.held[i]);
            }
            list.add(slot);
        }
        tag.put("slots", list);
        int[] stocked = trait.stocked();
        Component status;
        if (stocked[0] == 0) {
            status = Component.translatable("fabcore.me_stocking.status.empty");
        } else if (!trait.isOnline()) {
            status = Component.translatable("fabcore.me_stocking.status.no_network");
        } else if (shortOf.isEmpty()) {
            status = Component.translatable("fabcore.me_stocking.status.stocked", stocked[1], stocked[0]);
        } else {
            // At most two names, so the line fits the screen
            Component names = shortOf.size() == 1 ? shortOf.get(0) : shortOf.get(0).copy().append(", ").append(shortOf.get(1));
            status = shortOf.size() <= 2 ? Component.translatable("fabcore.me_stocking.status.short", names)
                    : Component.translatable("fabcore.me_stocking.status.short_more", names, shortOf.size() - 2);
        }
        tag.putString("status", Component.Serializer.toJson(status, provider));
        return tag;
    }

    private static CompoundTag slotTag(CompoundTag state, int slot) {
        ListTag list = state.getList("slots", Tag.TAG_COMPOUND);
        return slot < list.size() ? list.getCompound(slot) : new CompoundTag();
    }

    private static AEKey keyAt(CompoundTag state, int slot, String name, HolderLookup.Provider provider) {
        CompoundTag tag = slotTag(state, slot);
        return tag.contains(name) ? AEKey.fromTagGeneric(provider, tag.getCompound(name)) : null;
    }

    private static void show(CompoundTag state, HolderLookup.Provider provider, List<ItemSlot> keep, List<ItemSlot> holds, Label status) {
        for (int i = 0; i < MeStockingTrait.SLOTS; i++) {
            CompoundTag slot = slotTag(state, i);
            AEKey config = keyAt(state, i, "config", provider);
            AEKey held = keyAt(state, i, "held_key", provider);
            long amount = slot.getLong("amount");
            long has = slot.getLong("held");
            keep.get(i).setValue(MeStockingTrait.display(config, amount), false);
            holds.get(i).setValue(MeStockingTrait.display(held, has), false);
            Component tip = config == null ? Component.empty()
                    : Component.translatable("fabcore.me_stocking.slot", config.getDisplayName(), amount, config.equals(held) ? has : 0);
            holds.get(i).getStyle().tooltips(tip);
        }
        Component text = Component.Serializer.fromJson(state.getString("status"), provider);
        status.setText(text == null ? Component.empty() : text);
    }
}

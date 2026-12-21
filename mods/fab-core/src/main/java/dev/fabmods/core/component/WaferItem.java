package dev.fabmods.core.component;

import dev.fabmods.core.ModContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A wafer of the chip production (stage 7), or the die cut from it. Each step of the chain is its own item; from the
 * Lithography Stepper on, the wafer type (logic, memory, processor, quantum) is the data component
 * {@code fabcore:wafer_type}, which recipes match. The tooltip shows the type and the step, "Logic · Step 6 of 9".
 */
public class WaferItem extends Item {
    /** The steps of the chain: Silicon Wafer is the first, the Die the last. */
    public static final int STEPS = 9;
    /** The types the photomasks of Fab Core make. A modpack may use others: their name is {@code wafer_type.<namespace>.<path>}. */
    public static final List<String> TYPES = List.of("logic", "memory", "processor", "quantum");

    private final int step;
    private final boolean typed;

    /**
     * @param step  where the item is in the chain, 1 to {@link #STEPS}
     * @param typed whether the item carries a wafer type (from the Lithography Stepper on)
     */
    public WaferItem(Properties properties, int step, boolean typed) {
        super(properties);
        this.step = step;
        this.typed = typed;
    }

    public int step() {
        return step;
    }

    public boolean typed() {
        return typed;
    }

    /** This item with the given wafer type. */
    public ItemStack withType(String type) {
        ItemStack stack = new ItemStack(this);
        stack.set(ModContent.WAFER_TYPE.get(), type);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String type = stack.get(ModContent.WAFER_TYPE.get());
        Component line = type == null
                ? Component.translatable("item.fabcore.wafer.step", step, STEPS)
                : Component.translatable("item.fabcore.wafer.typed_step", typeName(type), step, STEPS);
        tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
    }

    /** The name of a wafer type: "logic" is {@code wafer_type.fabcore.logic}, "mypack:optical" {@code wafer_type.mypack.optical}. */
    public static Component typeName(String type) {
        int colon = type.indexOf(':');
        String key = colon < 0 ? "wafer_type.fabcore." + type : "wafer_type." + type.substring(0, colon) + "." + type.substring(colon + 1);
        return Component.translatableWithFallback(key, type);
    }
}

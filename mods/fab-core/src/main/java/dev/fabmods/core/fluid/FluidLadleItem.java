package dev.fabmods.core.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.compat.mekanism.LadleChemicals;
import dev.fabmods.core.fluid.client.FluidLadleClient;
import dev.fabmods.core.multiblock.LadleTanks;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * The Fluid Ladle carries any amount of one fluid or one Mekanism chemical ({@link LadleChemicals}) between the tanks of
 * machines by hand, before pipes and buckets are affordable. In a machine's screen a left click on a tank takes up and a right click pours ({@link LadleTanks}).
 * Sneak + right-click on a block pours in if the block takes it, and else takes up what it made; anywhere else it empties
 * the ladle. A right-click on a source in the world takes it up like a bucket.
 *
 * <p>Its capacity is the data map {@code data/<namespace>/data_maps/item/fluid_ladle.json}.
 */
public class FluidLadleItem extends Item {
    /** @param capacity in mB */
    public record Settings(int capacity) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("capacity").forGetter(Settings::capacity)
        ).apply(i, Settings::new));
    }

    public static final DataMapType<Item, Settings> SETTINGS = DataMapType.builder(FabCore.id("fluid_ladle"), Registries.ITEM, Settings.CODEC)
            .synced(Settings.CODEC, false).build();
    private static final int DEFAULT_CAPACITY = 4000;
    /** Ticks after a click on a tank in which the same click, or the button still held, cannot empty the ladle. */
    private static final int COOLDOWN = 5;

    public FluidLadleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterDataMapTypesEvent.class, e -> e.register(SETTINGS));
        modEventBus.addListener(RegisterCapabilitiesEvent.class, e -> e.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> new Handler(stack), ModContent.FLUID_LADLE.get()));
        LadleChemicals.register(modEventBus);
    }

    public static int capacity(ItemStack ladle) {
        Settings settings = ladle.getItemHolder().getData(SETTINGS);
        return settings == null ? DEFAULT_CAPACITY : settings.capacity();
    }

    public static FluidStack fluid(ItemStack ladle) {
        return ladle.getOrDefault(ModContent.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    public static boolean isEmpty(ItemStack ladle) {
        return amount(ladle) == 0;
    }

    private static long amount(ItemStack ladle) {
        return fluid(ladle).getAmount() + LadleChemicals.chemical(ladle).getAmount();
    }

    /** The content is lost. */
    public static void empty(ItemStack ladle) {
        ladle.remove(ModContent.FLUID_CONTENT.get());
        ladle.remove(LadleChemicals.CONTENT.get());
    }

    /** Pours as much as fits from the ladle into the tank; returns what was moved. The ladle's stack itself changes. */
    public static FluidStack pour(ItemStack ladle, IFluidHandler tank) {
        IFluidHandlerItem handler = ladle.getCapability(Capabilities.FluidHandler.ITEM);
        return handler == null ? FluidStack.EMPTY : FluidUtil.tryFluidTransfer(tank, handler, Integer.MAX_VALUE, true);
    }

    /** Takes up as much as fits from the tank into the ladle; returns what was moved. The ladle's stack itself changes. */
    public static FluidStack take(ItemStack ladle, IFluidHandler tank) {
        IFluidHandlerItem handler = ladle.getCapability(Capabilities.FluidHandler.ITEM);
        return handler == null ? FluidStack.EMPTY : FluidUtil.tryFluidTransfer(handler, tank, Integer.MAX_VALUE, true);
    }

    /** Everyone near hears the bucket sound of what {@code content}, a ladle, holds; the player too. */
    public static void playSound(Player player, ItemStack content, boolean poured) {
        FluidStack fluid = fluid(content);
        SoundEvent sound = fluid.isEmpty() ? poured ? SoundEvents.BOTTLE_EMPTY : SoundEvents.BOTTLE_FILL
                : fluid.getFluidType().getSound(fluid, poured ? SoundActions.BUCKET_EMPTY : SoundActions.BUCKET_FILL);
        if (sound != null) {
            player.level().playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), sound, SoundSource.BLOCKS, 1, 1);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        // PASS on the client, so that a click through water at the ground behind it still reaches use(). The server decides.
        if (player == null || !player.isSecondaryUseActive() || !(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        ItemStack ladle = context.getItemInHand();
        if (!level.mayInteract(player, pos)) {
            return InteractionResult.PASS;
        }
        if (LadleTanks.hasTanks(level, pos)) {
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        ItemStack before = ladle.copy();
        boolean poured = LadleTanks.pour(level, pos, context.getClickedFace(), ladle);
        if (!poured && !LadleTanks.take(level, pos, context.getClickedFace(), ladle)) {
            return InteractionResult.PASS;
        }
        playSound(player, poured ? before : ladle, poured);
        player.swing(context.getHand(), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ladle = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            return emptyOut(level, player, hand);
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        BlockPos pos = hit.getBlockPos();
        if (hit.getType() != HitResult.Type.BLOCK || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos.relative(hit.getDirection()), hit.getDirection(), ladle)) {
            return InteractionResultHolder.pass(ladle);
        }
        var result = FluidUtil.tryPickUpFluid(ladle, player, level, pos, hit.getDirection());
        return result.isSuccess() ? InteractionResultHolder.sidedSuccess(result.getResult(), level.isClientSide)
                : InteractionResultHolder.pass(ladle);
    }

    /** Sneak + right-click empties the ladle like Mekanism's Gauge Dropper, but not at a tank that takes nothing more. */
    private static InteractionResultHolder<ItemStack> emptyOut(Level level, Player player, InteractionHand hand) {
        ItemStack ladle = player.getItemInHand(hand);
        if (isEmpty(ladle)) {
            return InteractionResultHolder.pass(ladle);
        }
        if (level instanceof ServerLevel server) {
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
            if (hit.getType() == HitResult.Type.BLOCK && LadleTanks.hasTanks(server, hit.getBlockPos())) {
                return InteractionResultHolder.pass(ladle);
            }
            playSound(player, ladle, true);
            empty(ladle);
            player.swing(hand, true);
        }
        return InteractionResultHolder.consume(ladle);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !isEmpty(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.clamp(Math.round(13f * amount(stack) / capacity(stack)), 1, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return FluidLadleClient.color(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        FluidStack fluid = fluid(stack);
        Component name = fluid.isEmpty() ? LadleChemicals.chemical(stack).getTextComponent() : fluid.getHoverName();
        String capacity = String.format(Locale.ROOT, "%,d", capacity(stack));
        tooltip.add((isEmpty(stack) ? Component.translatable("item.fabcore.fluid_ladle.empty", capacity)
                : Component.translatable("item.fabcore.fluid_ladle.holds", name,
                        String.format(Locale.ROOT, "%,d", amount(stack)), capacity)).withStyle(ChatFormatting.GRAY));
        for (String line : List.of("screen", "block", "dump")) {
            tooltip.add(Component.translatable("item.fabcore.fluid_ladle." + line).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** No fluid on top of a chemical. */
    private static final class Handler extends FluidHandlerItemStack {
        Handler(ItemStack ladle) {
            super(ModContent.FLUID_CONTENT, ladle, FluidLadleItem.capacity(ladle));
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return LadleChemicals.chemical(container).isEmpty();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack fluid) {
            return canFillFluidType(fluid);
        }
    }
}

package dev.fabmods.ores.prospecting;

import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.client.DeepScannerScreen;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.OreTypes;
import dev.fabmods.ores.vein.VeinGrid;
import dev.fabmods.ores.vein.VeinSearch;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Searches a large area for the veins of one ore, also in land that nobody has seen, and marks them on the map. Sneaking
 * and right-click choose the ore.
 */
public class DeepScannerItem extends ProspectorItem {
    /** From the screen: the player chose an ore for the scanner in this hand. */
    private record Choose(boolean mainHand, Block ore) implements CustomPacketPayload {
        static final Type<Choose> TYPE = new Type<>(FabOres.id("choose_ore"));
        static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL.<ByteBuf>cast(), Choose::mainHand,
                ByteBufCodecs.registry(Registries.BLOCK), Choose::ore,
                Choose::new);

        @Override
        public Type<Choose> type() {
            return TYPE;
        }
    }

    public DeepScannerItem(Properties properties) {
        super(properties);
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToServer(Choose.TYPE, Choose.CODEC, (payload, context) -> {
                    ItemStack stack = context.player().getItemInHand(payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                    if (stack.getItem() instanceof DeepScannerItem) {
                        stack.set(ModContent.ORE.get(), payload.ore());
                    }
                }));
    }

    /** On the client: asks the server to set the ore. */
    public static void requestOre(InteractionHand hand, Block ore) {
        PacketDistributor.sendToServer(new Choose(hand == InteractionHand.MAIN_HAND, ore));
    }

    /** The ore it searches for, or null if none was chosen yet. */
    @Nullable
    public static Block ore(ItemStack stack) {
        return stack.get(ModContent.ORE.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() || ore(stack) == null) {
            if (level.isClientSide) {
                DeepScannerScreen.open(hand);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    protected boolean prospect(ServerPlayer player, ItemStack stack, Prospector settings) {
        ServerLevel level = player.serverLevel();
        Block ore = ore(stack);
        Set<ResourceLocation> wanted = OreTypes.richIn(ore, OreTypes.veins(level.registryAccess(), level.dimension()), settings.minShare());
        if (wanted.isEmpty()) {
            player.displayClientMessage(Component.translatable("fabores.deep_scanner.not_here", ore.getName()).withStyle(ChatFormatting.RED), true);
            return false;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 1.4F);
        VeinSearch.find(level, VeinGrid.of(level), player.chunkPosition(), settings.radius(), wanted)
                .thenAccept(veins -> show(player, level, ore, veins, settings));
        return true;
    }

    private static void show(ServerPlayer player, ServerLevel level, Block ore, List<GeneratedVeins.Entry> veins, Prospector settings) {
        KnownVeins.add(player, level.dimension(), veins);
        player.displayClientMessage(veins.stream().mapToDouble(vein -> distance(vein, player)).min().stream()
                .mapToObj(nearest -> Component.translatable("fabores.deep_scanner.marked", ore.getName(), veins.size(), settings.rounded(nearest)))
                .findFirst()
                .orElseGet(() -> Component.translatable("fabores.deep_scanner.none", ore.getName(), settings.side(), settings.side())), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Prospector settings = Prospector.of(stack);
        if (settings == null) {
            return;
        }
        Block ore = ore(stack);
        tooltip.add(ore == null ? Component.translatable("fabores.deep_scanner.no_ore").withStyle(ChatFormatting.GRAY)
                : Component.translatable("fabores.deep_scanner.ore", ore.getName().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("fabores.deep_scanner.tooltip", settings.side(), settings.side()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("fabores.deep_scanner.tooltip.choose").withStyle(ChatFormatting.GRAY));
        appendEnergy(stack, settings, tooltip);
    }
}

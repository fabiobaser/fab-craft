package dev.fabmods.ores.prospecting;

import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.Vein;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;

/**
 * Finds the ore veins around the player with a right-click. What it searches and what it costs is in its
 * {@link Prospector} settings; a use also takes durability if the item has any. It knows only veins in chunks that exist
 * already (see {@link GeneratedVeins}).
 */
public class ProspectorItem extends Item {
    private static final int BAR_COLOR = 0x5CE1FF;

    public ProspectorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> {
            Prospector settings = Prospector.of(stack);
            // takes energy only: a use takes it out of the component itself
            return settings == null || settings.capacity() == 0 ? null
                    : new ComponentEnergyStorage(stack, ModContent.ENERGY.get(), settings.capacity(), settings.capacity(), 0);
        }, ModContent.PROSPECTOR_HAMMER.get(), ModContent.ELECTRIC_PROSPECTOR.get(), ModContent.DEEP_SCANNER.get());
    }

    public static int energy(ItemStack stack) {
        return stack.getOrDefault(ModContent.ENERGY.get(), 0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Prospector settings = Prospector.of(stack);
        if (settings == null) {
            return InteractionResultHolder.pass(stack);
        }
        boolean free = player.hasInfiniteMaterials();
        int cost = cost(stack, settings);
        if (!free && energy(stack) < cost) {
            player.displayClientMessage(Component.translatable("fabores.prospector.no_energy", cost)
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer && prospect(serverPlayer, stack, settings)) {
            if (!free && cost > 0) {
                stack.set(ModContent.ENERGY.get(), energy(stack) - cost);
            }
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, settings.cooldown());
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** FE for one use. */
    public int cost(ItemStack stack, Prospector settings) {
        return settings.energy();
    }

    /** Searches, and returns whether that takes energy and durability. */
    protected boolean prospect(ServerPlayer player, ItemStack stack, Prospector settings) {
        boolean map = settings.show() == Prospector.Show.MAP;
        player.level().playSound(null, player.blockPosition(), map ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.STONE_BREAK,
                SoundSource.PLAYERS, 0.8F, map ? 1.6F : 0.8F);
        List<GeneratedVeins.Entry> veins = find(player, settings.radius());
        if (veins.isEmpty()) {
            player.displayClientMessage(Component.translatable("fabores.prospector.none", settings.side(), settings.side()), true);
        } else if (map) {
            KnownVeins.add(player, veins);
            player.displayClientMessage(Component.translatable("fabores.prospector.marked", veins.size()), true);
        } else {
            player.sendSystemMessage(Component.translatable("fabores.prospector.found").withStyle(ChatFormatting.GOLD));
            veins.forEach(vein -> player.sendSystemMessage(line(vein, player, settings)));
        }
        return true;
    }

    /** The veins whose middle is at most {@code radius} chunks from the player's chunk, the nearest first. */
    public static List<GeneratedVeins.Entry> find(ServerPlayer player, int radius) {
        return GeneratedVeins.of(player.serverLevel()).around(player.chunkPosition(), radius).stream()
                .sorted(Comparator.comparingDouble(vein -> distance(vein, player)))
                .toList();
    }

    /** Blocks from the player to the middle of the vein, height left out. */
    static double distance(GeneratedVeins.Entry vein, Player player) {
        return Math.hypot(vein.middle().getX() - player.getBlockX(), vein.middle().getZ() - player.getBlockZ());
    }

    /** One line of the list, such as "Tin Vein: about 48 blocks away". */
    public static Component line(GeneratedVeins.Entry vein, Player player, Prospector settings) {
        int distance = settings.rounded(distance(vein, player));
        return distance == 0 ? Component.translatable("fabores.prospector.vein.here", Vein.name(vein.vein()))
                : Component.translatable("fabores.prospector.vein", Vein.name(vein.vein()), distance);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Prospector settings = Prospector.of(stack);
        if (settings == null) {
            return;
        }
        tooltip.add(Component.translatable("fabores.prospector.tooltip." + settings.show().getSerializedName(),
                settings.side(), settings.side()).withStyle(ChatFormatting.GRAY));
        appendEnergy(stack, settings, tooltip);
    }

    void appendEnergy(ItemStack stack, Prospector settings, List<Component> tooltip) {
        if (settings.capacity() > 0) {
            tooltip.add(Component.translatable("fabores.prospector.energy", String.format("%,d", energy(stack)),
                    String.format("%,d", settings.capacity()), String.format("%,d", cost(stack, settings))).withStyle(ChatFormatting.GRAY));
        }
    }

    // The bar shows the energy of a prospector that has some, otherwise the durability.
    @Override
    public boolean isBarVisible(ItemStack stack) {
        Prospector settings = Prospector.of(stack);
        return settings != null && settings.capacity() > 0 || super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        Prospector settings = Prospector.of(stack);
        return settings == null || settings.capacity() == 0 ? super.getBarWidth(stack)
                : Math.clamp(Math.round(13F * energy(stack) / settings.capacity()), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        Prospector settings = Prospector.of(stack);
        return settings == null || settings.capacity() == 0 ? super.getBarColor(stack) : BAR_COLOR;
    }

    /** A charge is no reason for the hand to play the swap animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }
}

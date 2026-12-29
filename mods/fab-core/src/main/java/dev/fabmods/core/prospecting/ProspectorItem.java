package dev.fabmods.core.prospecting;

import dev.fabmods.core.ModContent;
import dev.fabmods.core.compat.gtmogs.OreVeins;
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
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;

/**
 * Finds the ore veins of GregTech Modern Ore Generation: Standalone (GTMOGS) around the player with a right-click. What
 * it searches and what it costs is in its {@link Prospector} settings; a use also takes durability if the item has any.
 * It knows only veins in chunks that exist already. Without GTMOGS it finds nothing, has no recipe and is in no tab.
 */
public class ProspectorItem extends Item {
    private static final int BAR_COLOR = 0x5CE1FF;

    public ProspectorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Whether there are ore veins to find at all. */
    public static boolean hasVeins() {
        return ModList.get().isLoaded(OreVeins.MOD_ID);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> {
            Prospector settings = Prospector.of(stack);
            // takes energy only: a use takes it out of the component itself
            return settings == null || settings.capacity() == 0 ? null
                    : new ComponentEnergyStorage(stack, ModContent.ENERGY.get(), settings.capacity(), settings.capacity(), 0);
        }, ModContent.PROSPECTOR_HAMMER.get(), ModContent.ELECTRIC_PROSPECTOR.get());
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
        if (!free && energy(stack) < settings.energy()) {
            player.displayClientMessage(Component.translatable("fabcore.prospector.no_energy", settings.energy())
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            prospect(serverPlayer, settings);
            if (!free && settings.energy() > 0) {
                stack.set(ModContent.ENERGY.get(), energy(stack) - settings.energy());
            }
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, settings.cooldown());
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void prospect(ServerPlayer player, Prospector settings) {
        boolean map = settings.show() == Prospector.Show.MAP;
        player.level().playSound(null, player.blockPosition(), map ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.STONE_BREAK,
                SoundSource.PLAYERS, 0.8F, map ? 1.6F : 0.8F);
        List<FoundVein> veins = !hasVeins() ? List.of()
                : map ? OreVeins.showOnMap(player, settings.radius()) : OreVeins.find(player, settings.radius());
        if (veins.isEmpty()) {
            player.displayClientMessage(Component.translatable("fabcore.prospector.none", settings.side(), settings.side()), true);
        } else if (map) {
            player.displayClientMessage(Component.translatable("fabcore.prospector.marked", veins.size()), true);
        } else {
            player.sendSystemMessage(Component.translatable("fabcore.prospector.found").withStyle(ChatFormatting.GOLD));
            for (FoundVein vein : veins) {
                player.sendSystemMessage(line(vein, settings));
            }
        }
    }

    /** One line of the list, such as "Tin Vein: about 48 blocks away". */
    public static Component line(FoundVein vein, Prospector settings) {
        int distance = settings.rounded(vein.distance());
        return distance == 0 ? Component.translatable("fabcore.prospector.vein.here", vein.name())
                : Component.translatable("fabcore.prospector.vein", vein.name(), distance);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Prospector settings = Prospector.of(stack);
        if (settings == null) {
            return;
        }
        tooltip.add(Component.translatable("fabcore.prospector.tooltip." + settings.show().getSerializedName(),
                settings.side(), settings.side()).withStyle(ChatFormatting.GRAY));
        if (settings.capacity() > 0) {
            tooltip.add(Component.translatable("fabcore.prospector.energy", String.format("%,d", energy(stack)),
                    String.format("%,d", settings.capacity()), String.format("%,d", settings.energy())).withStyle(ChatFormatting.GRAY));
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

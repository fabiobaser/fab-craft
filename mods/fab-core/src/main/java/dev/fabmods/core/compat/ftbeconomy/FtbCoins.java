package dev.fabmods.core.compat.ftbeconomy;

import dev.fabmods.core.FabCore;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftblibrary.integration.currency.CurrencyHelper;
import dev.ftb.mods.ftblibrary.integration.currency.CurrencyProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Makes FTB Economy's coins the currency of FTB Library, which the currency reward of FTB Quests pays out. FTB Economy
 * 21.1.1 does not do it itself, and without a currency that reward gives nothing.
 */
final class FtbCoins implements CurrencyProvider {
    private FtbCoins() {
    }

    /** Leaves a currency alone that another mod has set. */
    static void register() {
        if (!CurrencyHelper.getInstance().getProvider().isValidProvider()) {
            CurrencyHelper.getInstance().setActiveImpl(new FtbCoins());
            FabCore.LOGGER.info("FTB Economy's coins are the currency of FTB Library");
        }
    }

    private static PlayerAccount account(Player player) {
        return FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player.getGameProfile());
    }

    @Override
    public String getName() {
        return "FTB Economy (Fab Core)";
    }

    @Override
    public long getTotalCurrency(Player player) {
        return player.level().isClientSide ? 0 : account(player).getBalance();
    }

    @Override
    public boolean takeCurrency(Player player, long amount) {
        return amount <= 0 || account(player).withdrawFunds(amount);
    }

    @Override
    public void giveCurrency(Player player, long amount) {
        if (amount > 0) {
            account(player).depositFunds(amount);
        }
    }

    @Override
    public Component coinName(boolean plural) {
        return Component.translatable(plural ? "fabcore.coins" : "fabcore.coin");
    }
}

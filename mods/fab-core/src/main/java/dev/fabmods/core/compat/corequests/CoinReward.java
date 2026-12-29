package dev.fabmods.core.compat.corequests;

import dev.fabmods.core.FabCore;
import dev.ftb.mods.ftblibrary.integration.currency.CurrencyHelper;
import dev.nightbeam.corerpg.quests.book.Icon;
import dev.nightbeam.corerpg.quests.reward.Reward;
import dev.nightbeam.corerpg.quests.reward.RewardContext;
import dev.nightbeam.corerpg.quests.reward.RewardType;
import dev.nightbeam.corerpg.quests.reward.RewardTypes;
import dev.nightbeam.corerpg.quests.schema.Props;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The reward {@code fabcore:coins} of Core RPG - Quests Engine: coins ({@code "coins": 10}) for the player's account, in
 * the currency of FTB Library, which is FTB Economy's (see {@code compat/ftbeconomy/FtbCoins}).
 */
public final class CoinReward extends Reward {
    static final RewardType<CoinReward> TYPE = RewardTypes.register(FabCore.id("coins"), CoinReward::new,
            () -> Icon.texture(ResourceLocation.fromNamespaceAndPath("ftblibrary", "textures/icons/money.png")));

    private int coins = 10;

    /** Loads the class, which registers the type. */
    static void register() {
    }

    @Override
    public RewardType<?> type() {
        return TYPE;
    }

    @Override
    protected void defineProps(Props p) {
        super.defineProps(p);
        p.category("reward");
        p.integer("coins", 10, 1, 1_000_000_000, () -> coins, v -> coins = v);
    }

    @Override
    public void claim(RewardContext ctx) {
        CurrencyHelper.getInstance().getProvider().giveCurrency(ctx.player(), coins);
        ctx.announce(defaultTitle());
    }

    @Override
    protected Component defaultTitle() {
        return Component.literal(coins + " ").append(Component.translatable(coins == 1 ? "fabcore.coin" : "fabcore.coins"));
    }
}

package dev.fabmods.core.compat.ftbeconomy;

import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOpenUIEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUseWithoutItemEvent;
import dev.fabmods.core.FabCore;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * The Vending Machine sells for the coins of FTB Economy: a formed one opens a server shop of FTB Economy, whose offers
 * are {@link VendingOffers}. FTB Economy keeps shops in the world, so the offers are written into the shop at every
 * start and {@code /reload}; changes made in the shop's own editor do not last. Without FTB Economy the machine has only
 * its empty screen.
 */
public final class VendingMachine {
    public static final String MOD_ID = "ftbeconomy";
    public static final ResourceLocation ID = FabCore.id("vending_machine");
    /** The shop's name in {@code /ftbeconomy server-shop}. */
    public static final String SHOP = "fabcore_vending_machine";

    private VendingMachine() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FMLLoadCompleteEvent.class, e -> e.enqueueWork(FtbCoins::register));
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, VendingOffers::addLoader);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> stock(VendingOffers.all()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, e -> {
            if (e.getPlayer() == null) { // a reload, not a player who joins
                stock(VendingOffers.all());
            }
        });
        // A click on the controller. The result must be a success on both sides, or the held block would be placed.
        NeoForge.EVENT_BUS.addListener(MachineUseWithoutItemEvent.class, e -> {
            if (sells(e.getMachine())) {
                if (e.getPlayer() instanceof ServerPlayer player) {
                    open(player);
                }
                e.setInteractionResult(InteractionResult.sidedSuccess(e.getPlayer().level().isClientSide));
            }
        });
        // A click on another block of the machine: MBD2 would open the machine's own screen.
        NeoForge.EVENT_BUS.addListener(MachineOpenUIEvent.class, e -> {
            if (sells(e.getMachine()) && e.getPlayer() instanceof ServerPlayer player) {
                open(player);
                e.setCanceled(true);
            }
        });
    }

    private static boolean sells(MBDMachine machine) {
        return machine instanceof MBDMultiblockMachine multiblock && multiblock.isFormed() && machine.getDefinition().id().equals(ID);
    }

    public static ServerShop shop() {
        var shops = FTBEconomyAPI.api().getShopManager();
        return shops.getServerShopByName(SHOP)
                .orElseGet(() -> shops.createServerShop(SHOP, Component.translatable("block.fabcore.vending_machine")));
    }

    /** Makes the shop sell exactly these offers. An offer that has not changed stays in the baskets. */
    public static void stock(List<VendingOffers> offers) {
        ServerShop shop = shop();
        Map<Long, TradeOffer> wanted = new HashMap<>();
        for (int i = 0; i < offers.size(); i++) {
            TradeOffer offer = offer(shop, offers.get(i), id(offers.size() - i));
            wanted.put(offer.getOfferId(), offer);
        }
        for (TradeOffer old : List.copyOf(shop.allOffers())) {
            if (!same(old, wanted.get(old.getOfferId()))) {
                shop.withdrawOffer(old, false);
            } else {
                wanted.remove(old.getOfferId());
            }
        }
        wanted.values().forEach(shop::addOffer);
        FabCore.LOGGER.info("The Vending Machine has {} offers", shop.allOffers().size());
    }

    /**
     * FTB Economy shows offers in the order of a fastutil map with their IDs as keys, which runs from the highest slot to
     * the lowest. This is the ID whose slot is {@code rank}, so the offers come in the order of the files.
     */
    private static long id(int rank) {
        return HashCommon.invMix((long) rank);
    }

    private static TradeOffer offer(ServerShop shop, VendingOffers offer, long id) {
        var api = FTBEconomyAPI.api();
        return TradeOfferImpl.createClientside(id, shop.getOwnerId(),
                TradeResourceBundle.of(Shipment.of(api.makeItemResource(offer.item()), offer.item().getCount())),
                TradeResourceBundle.of(Shipment.of(api.ftbCoinResource(), offer.price())), true, offer.stage());
    }

    private static boolean same(TradeOffer a, TradeOffer b) {
        return b != null && a.isInfiniteOffer() == b.isInfiniteOffer() && a.getGameStage().equals(b.getGameStage())
                && a.offering().shipments().equals(b.offering().shipments()) && a.asking().shipments().equals(b.asking().shipments());
    }

    public static void open(ServerPlayer player) {
        ServerShop shop = shop();
        ShopBlockEntity.syncToClient(player, shop);
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return shop.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player user) {
                return new ShopMenu(id, inventory, AbstractEconomyMenu.Source.command(), shop);
            }

            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                AbstractEconomyMenu.writeMenuData(buffer, AbstractEconomyMenu.Source.command(), Optional.of(shop));
            }
        });
    }
}

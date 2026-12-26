package dev.fabmods.core.compat.ftbeconomy;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * What the Vending Machine sells, from every {@code data/<namespace>/vending_machine/<name>.json}:
 * <pre>{"stage": "...", "offers": [{"item": {"id": "minecraft:slime_ball", "count": 4}, "price": 20}]}</pre>
 * {@code stage} is a game stage the player needs to see and buy the offers of the file; without it everybody can. The
 * screen shows the files by name and their offers in the order of the file. Fab Core has no offers of its own.
 *
 * @param item  the items of one sale
 * @param price coins for one sale
 * @param stage the game stage, or an empty string
 */
public record VendingOffers(ItemStack item, int price, String stage) {
    private record Entry(ItemStack item, int price) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("item").forGetter(Entry::item),
                ExtraCodecs.POSITIVE_INT.fieldOf("price").forGetter(Entry::price)
        ).apply(i, Entry::new));
    }

    private static volatile List<VendingOffers> current = List.of();

    public static List<VendingOffers> all() {
        return current;
    }

    static void addLoader(AddReloadListenerEvent event) {
        event.addListener(new Loader(event.getRegistryAccess()));
    }

    /** A broken offer, for example with an item of a mod that is gone, is left out; the others stay. */
    public static List<VendingOffers> parse(Map<ResourceLocation, JsonElement> files, HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        var offers = new ArrayList<VendingOffers>();
        new TreeMap<>(files).forEach((id, json) -> {
            if (!json.isJsonObject() || !json.getAsJsonObject().has("offers") || !json.getAsJsonObject().get("offers").isJsonArray()) {
                FabCore.LOGGER.error("vending_machine {} has no list 'offers'", id);
                return;
            }
            var stage = json.getAsJsonObject().get("stage");
            for (JsonElement offer : json.getAsJsonObject().getAsJsonArray("offers")) {
                Entry.CODEC.parse(ops, offer)
                        .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read an offer of vending_machine {}: {}", id, error))
                        .ifPresent(e -> offers.add(new VendingOffers(e.item(), e.price(), stage == null ? "" : stage.getAsString())));
            }
        });
        return List.copyOf(offers);
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private final HolderLookup.Provider registries;

        Loader(HolderLookup.Provider registries) {
            super(new Gson(), "vending_machine");
            this.registries = registries;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            current = parse(files, registries);
        }
    }
}

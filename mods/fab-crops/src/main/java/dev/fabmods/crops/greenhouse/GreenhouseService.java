package dev.fabmods.crops.greenhouse;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.soil.SoilAdditive;
import dev.fabmods.crops.soil.SoilValues;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;

/**
 * What the Managed Greenhouse does at each growth tick, apart from Multiblocked2: it takes its energy, removes weeds and
 * fills Moisture and Nutrients of the crop sticks it serves, from a {@link Supply}. {@link ManagedGreenhouse} gives it the
 * hatches of the machine as the supply; game tests give it one of their own.
 */
public final class GreenhouseService {
    private GreenhouseService() {
    }

    /** Where the greenhouse takes from and puts into. */
    public interface Supply {
        /** Takes this much FE if it is all there; otherwise takes nothing and returns false. */
        boolean takeEnergy(int amount);

        /** Takes up to this many mB of water and returns how much it took. */
        int drainWater(int amount);

        /** Takes one of the item; returns false if there is none. */
        boolean takeItem(Item item);

        /** Puts all the items into the output; if not all fit, puts none and returns false. */
        boolean output(List<ItemStack> items);
    }

    /**
     * @param cropSticks how many crop sticks it served
     * @param powered    whether it had the energy for them; without, it did nothing
     */
    public record Result(int cropSticks, boolean powered) {
    }

    /**
     * One growth tick of the greenhouse.
     *
     * @param ticks      game ticks since the last time, for the energy
     * @param allowWeeds the player allows weeds: they are neither removed nor are infested plants cleaned
     * @param harvest    harvest ripe plants into the output, as long as it takes the items
     */
    public static Result serve(ServerLevel level, List<CropSticksBlockEntity> sticks, Supply supply, boolean allowWeeds,
                               boolean harvest, int ticks) {
        Settings settings = Settings.get(level.registryAccess());
        Settings.Greenhouse config = settings.greenhouse();
        if (sticks.isEmpty()) {
            return new Result(0, true);
        }
        if (!supply.takeEnergy(config.energyUse(sticks.size()) * ticks)) {
            return new Result(sticks.size(), false);
        }
        List<Fertilizer> fertilizers = fertilizers();
        // Marked a bit longer than until the next time, so that Jade does not flicker between two growth ticks.
        long until = level.getGameTime() + 2L * settings.growth().tickInterval();
        boolean outputFull = false;
        for (CropSticksBlockEntity stick : sticks) {
            // The harvest first, so that it has room before the Plant Fiber of the weeds.
            if (harvest && !outputFull && stick.isRipe() && !stick.harvestInto(supply::output)) {
                outputFull = true;
            }
            if (!allowWeeds && (stick.hasWeeds() || stick.isInfested())) {
                List<ItemStack> drops =
                        CropSticksBlock.weedDrops(level, stick.getBlockPos(), stick, null, ItemStack.EMPTY);
                if (supply.output(drops)) {
                    stick.removeWeeds();
                }
            }
            water(stick, supply, config);
            fertilize(stick, supply, config, fertilizers);
            stick.markManaged(until);
        }
        return new Result(sticks.size(), true);
    }

    private static void water(CropSticksBlockEntity stick, Supply supply, Settings.Greenhouse config) {
        float moisture = stick.soil().moisture();
        if (moisture >= config.refillBelow() || config.fillTo() <= moisture) {
            return;
        }
        if (config.waterPerMoisture() <= 0) {
            stick.improveSoil(new SoilAdditive(config.fillTo() - moisture, 0));
            return;
        }
        int wanted = Mth.ceil((config.fillTo() - moisture) * config.waterPerMoisture());
        int drained = supply.drainWater(wanted);
        if (drained > 0) {
            stick.improveSoil(new SoilAdditive(Math.min(config.fillTo() - moisture, drained / config.waterPerMoisture()), 0));
        }
    }

    /** Uses up fertilizer items, each only if its whole value fits into the sticks, until they reach {@code fill_to}. */
    private static void fertilize(CropSticksBlockEntity stick, Supply supply, Settings.Greenhouse config,
                                  List<Fertilizer> fertilizers) {
        if (stick.soil().nutrients() >= config.refillBelow()) {
            return;
        }
        boolean took = true;
        while (took && stick.soil().nutrients() < config.fillTo()) {
            took = false;
            float room = SoilValues.MAX - stick.soil().nutrients();
            for (Fertilizer fertilizer : fertilizers) {
                if (fertilizer.nutrients() <= room && supply.takeItem(fertilizer.item())) {
                    stick.improveSoil(new SoilAdditive(0, fertilizer.nutrients()));
                    took = true;
                    break;
                }
            }
        }
    }

    private record Fertilizer(Item item, float nutrients) {
    }

    /** The items of the data map {@code soil_additives} that give Nutrients, the strongest first. */
    private static List<Fertilizer> fertilizers() {
        Map<ResourceKey<Item>, SoilAdditive> map = BuiltInRegistries.ITEM.getDataMap(ModContent.SOIL_ADDITIVES);
        return map.entrySet().stream()
                .filter(e -> e.getValue().nutrients() > 0)
                .map(e -> new Fertilizer(BuiltInRegistries.ITEM.get(e.getKey()), e.getValue().nutrients()))
                .filter(f -> !(f.item() instanceof PotionItem))
                .sorted(Comparator.comparingDouble(Fertilizer::nutrients).reversed())
                .toList();
    }
}

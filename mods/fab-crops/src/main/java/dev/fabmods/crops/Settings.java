package dev.fabmods.crops;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Inheritance;
import dev.fabmods.crops.genetics.NumericGene;
import dev.fabmods.crops.genetics.Trait;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Balancing that applies to all crops, loaded from {@code data/fabcrops/fabcrops/settings/default.json}.
 * The client gets a copy, because the Crop Analyzer and breaking crop sticks need them there.
 */
public record Settings(
        CropSticks cropSticks,
        Growth growth,
        Harvest harvest,
        Soil soil,
        Breeding breeding,
        Inheritance mutation,
        Weeds weeds,
        Greenhouse greenhouse) {
    public static final ResourceKey<Registry<Settings>> REGISTRY =
            ResourceKey.createRegistryKey(FabCrops.id("settings"));
    private static final ResourceKey<Settings> DEFAULT = ResourceKey.create(REGISTRY, FabCrops.id("default"));

    /**
     * @param axeBreakSeconds   how long it takes to break crop sticks with any axe
     * @param otherBreakSeconds the same by hand or with another item
     */
    public record CropSticks(float axeBreakSeconds, float otherBreakSeconds) {
        private static final Codec<Float> SECONDS = Codec.floatRange(0, 1000);

        static final Codec<CropSticks> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        SECONDS.fieldOf("axe_break_seconds").forGetter(CropSticks::axeBreakSeconds),
                        SECONDS.fieldOf("other_break_seconds").forGetter(CropSticks::otherBreakSeconds))
                .apply(instance, CropSticks::new));
    }

    /**
     * @param tickInterval  game ticks between two growth ticks
     * @param speedPerPoint extra growth speed for each point of Growth above 1
     */
    public record Growth(int tickInterval, float speedPerPoint) {
        static final Codec<Growth> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.intRange(1, 24000).fieldOf("tick_interval").forGetter(Growth::tickInterval),
                        Codec.floatRange(0, 100).fieldOf("speed_per_point").forGetter(Growth::speedPerPoint))
                .apply(instance, Growth::new));

        /** The game ticks that the chances in the settings refer to: 5 seconds, whatever the tick interval is. */
        public static final int CHANCE_TICKS = 100;

        public float speed(int expressedGrowth) {
            return 1 + (expressedGrowth - 1) * speedPerPoint;
        }

        /**
         * The chance per growth tick of something that has the given chance per 5 seconds. So a shorter tick
         * interval does not make breeding or weeds more frequent.
         */
        public double chancePerTick(double chancePerFiveSeconds) {
            double chance = Math.clamp(chancePerFiveSeconds, 0, 1);
            if (tickInterval == CHANCE_TICKS || chance == 0 || chance == 1) {
                return chance;
            }
            return 1 - Math.pow(1 - chance, (double) tickInterval / CHANCE_TICKS);
        }
    }

    /** @param yieldPerPoint extra products for each point of Yield above 1 */
    public record Harvest(float yieldPerPoint) {
        static final Codec<Harvest> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.floatRange(0, 100).fieldOf("yield_per_point").forGetter(Harvest::yieldPerPoint))
                .apply(instance, Harvest::new));

        public float productMultiplier(int expressedYield) {
            return 1 + (expressedYield - 1) * yieldPerPoint;
        }
    }

    /**
     * @param moistureUse              moisture that a growing plant uses per minute
     * @param dryGrowthMultiplier      growth speed without moisture
     * @param drynessResistance        how much of the normal speed each point of Resilience gives back without moisture
     * @param naturalNutrients         the nutrient demand that a soil covers for free, if it has no value of its own in the
     *                                 data map {@code natural_nutrients}
     * @param nutrientUsePerDemand     nutrients that a growing plant uses per minute for each point of demand above that
     * @param underfedGrowthMultiplier growth speed of a plant that needs nutrients but has none
     * @param frugalReduction          how much the trait Frugal lowers the demand
     */
    public record Soil(
            float moistureUse,
            float dryGrowthMultiplier,
            float drynessResistance,
            int naturalNutrients,
            float nutrientUsePerDemand,
            float underfedGrowthMultiplier,
            int frugalReduction) {
        // Without a lower limit, a plant could stop forever and would have no time until ripe.
        private static final Codec<Float> GROWTH_MULTIPLIER = Codec.floatRange(0.01F, 1);

        static final Codec<Soil> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.floatRange(0, 1000).fieldOf("moisture_use_per_minute").forGetter(Soil::moistureUse),
                        GROWTH_MULTIPLIER.fieldOf("dry_growth_multiplier").forGetter(Soil::dryGrowthMultiplier),
                        Codec.floatRange(0, 1)
                                .fieldOf("dryness_resistance_per_resilience")
                                .forGetter(Soil::drynessResistance),
                        Codec.intRange(0, 100).fieldOf("natural_nutrients").forGetter(Soil::naturalNutrients),
                        Codec.floatRange(0, 1000)
                                .fieldOf("nutrient_use_per_demand_per_minute")
                                .forGetter(Soil::nutrientUsePerDemand),
                        GROWTH_MULTIPLIER
                                .fieldOf("underfed_growth_multiplier")
                                .forGetter(Soil::underfedGrowthMultiplier),
                        Codec.intRange(0, 100).fieldOf("frugal_demand_reduction").forGetter(Soil::frugalReduction))
                .apply(instance, Soil::new));

        /** Growth + Yield, lowered by the trait Frugal. */
        public int nutrientDemand(Genome genome) {
            int demand = NumericGene.express(genome.growth()) + NumericGene.express(genome.yield());
            return Trait.express(genome.trait()) == Trait.FRUGAL ? demand - frugalReduction : demand;
        }
    }

    /**
     * @param chancePerFertility   chance per 5 seconds of a new plant in crossed sticks, for each point of Fertility
     * @param fertilizerCost       nutrients that each of two parents pays for a child with more good mutations
     * @param fertilizerMultiplier multiplies the chances of higher numbers and new traits if both parents can pay
     */
    public record Breeding(float chancePerFertility, float fertilizerCost, float fertilizerMultiplier) {
        static final Codec<Breeding> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.floatRange(0, 1).fieldOf("chance_per_fertility").forGetter(Breeding::chancePerFertility),
                        Codec.floatRange(0, 100).fieldOf("fertilizer_cost").forGetter(Breeding::fertilizerCost),
                        Codec.floatRange(1, 100)
                                .fieldOf("fertilizer_mutation_multiplier")
                                .forGetter(Breeding::fertilizerMultiplier))
                .apply(instance, Breeding::new));
    }

    /**
     * @param enabled                  without weeds, nothing spawns or spreads
     * @param spawnChance              chance per 5 seconds that weeds appear in empty crop sticks
     * @param underfedSpawnMultiplier  multiplies that chance if a plant on one of the four sides is Underfed
     * @param growthSeconds            how long weeds need until they are fully grown and spread
     * @param spreadChance             chance per 5 seconds that fully grown weeds spread to one of the four sides
     * @param infestedGrowthMultiplier growth speed of an infested plant
     * @param infestedYieldMultiplier  harvest of an infested plant
     * @param infestedMutationMultiplier multiplies all mutation chances if at least one parent is infested
     * @param blockChancePerResilience how much each point of Resilience lowers the chance that a plant is infested
     * @param mulchSeconds             how long mulch protects crop sticks
     * @param nutrientSpawnBonus       how much full sticks raise the chance that weeds appear in them: the chance is
     *                                 multiplied by 1 + this × nutrients / 100
     * @param nutrientUse              nutrients that weeds, or the vines of an infested plant, take per minute
     */
    public record Weeds(
            boolean enabled,
            float spawnChance,
            float underfedSpawnMultiplier,
            float growthSeconds,
            float spreadChance,
            float infestedGrowthMultiplier,
            float infestedYieldMultiplier,
            float infestedMutationMultiplier,
            float blockChancePerResilience,
            float mulchSeconds,
            float nutrientSpawnBonus,
            float nutrientUse) {
        static final Codec<Weeds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.BOOL.fieldOf("enabled").forGetter(Weeds::enabled),
                        Codec.floatRange(0, 1).fieldOf("spawn_chance").forGetter(Weeds::spawnChance),
                        Codec.floatRange(0, 100)
                                .fieldOf("underfed_spawn_multiplier")
                                .forGetter(Weeds::underfedSpawnMultiplier),
                        Codec.floatRange(1, 100_000).fieldOf("growth_seconds").forGetter(Weeds::growthSeconds),
                        Codec.floatRange(0, 1).fieldOf("spread_chance").forGetter(Weeds::spreadChance),
                        // Not 0, for the same reason as the multipliers of the soil.
                        Codec.floatRange(0.01F, 1)
                                .fieldOf("infested_growth_multiplier")
                                .forGetter(Weeds::infestedGrowthMultiplier),
                        Codec.floatRange(0, 1)
                                .fieldOf("infested_yield_multiplier")
                                .forGetter(Weeds::infestedYieldMultiplier),
                        Codec.floatRange(1, 100)
                                .fieldOf("infested_mutation_multiplier")
                                .forGetter(Weeds::infestedMutationMultiplier),
                        Codec.floatRange(0, 1)
                                .fieldOf("block_chance_per_resilience")
                                .forGetter(Weeds::blockChancePerResilience),
                        Codec.floatRange(0, 1_000_000).fieldOf("mulch_seconds").forGetter(Weeds::mulchSeconds),
                        Codec.floatRange(0, 100)
                                .fieldOf("nutrient_spawn_bonus")
                                .forGetter(Weeds::nutrientSpawnBonus),
                        Codec.floatRange(0, 1000)
                                .fieldOf("nutrient_use_per_minute")
                                .forGetter(Weeds::nutrientUse))
                .apply(instance, Weeds::new));

        /** The chance that spreading weeds infest a plant with this expressed Resilience. */
        public float infestChance(int expressedResilience) {
            return Math.max(0, 1 - expressedResilience * blockChancePerResilience);
        }
    }

    /**
     * The Managed Greenhouse.
     *
     * @param waterPerMoisture   mB of water for one point of Moisture
     * @param refillBelow        it fills crop sticks whose Moisture or Nutrients are below this
     * @param fillTo             up to this
     * @param energyPerTick      FE per tick that it always uses while it works
     * @param energyPerCropSticks FE per tick for each crop sticks it serves
     */
    public record Greenhouse(float waterPerMoisture, float refillBelow, float fillTo, int energyPerTick,
                             int energyPerCropSticks) {
        public static final Greenhouse DEFAULT = new Greenhouse(10, 50, 100, 20, 2);
        private static final Codec<Float> SOIL_VALUE = Codec.floatRange(0, 100);

        static final Codec<Greenhouse> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.floatRange(0, 100_000).optionalFieldOf("water_per_moisture", DEFAULT.waterPerMoisture)
                                .forGetter(Greenhouse::waterPerMoisture),
                        SOIL_VALUE.optionalFieldOf("refill_below", DEFAULT.refillBelow).forGetter(Greenhouse::refillBelow),
                        SOIL_VALUE.optionalFieldOf("fill_to", DEFAULT.fillTo).forGetter(Greenhouse::fillTo),
                        Codec.intRange(0, 1_000_000).optionalFieldOf("energy_per_tick", DEFAULT.energyPerTick)
                                .forGetter(Greenhouse::energyPerTick),
                        Codec.intRange(0, 1_000_000)
                                .optionalFieldOf("energy_per_crop_sticks", DEFAULT.energyPerCropSticks)
                                .forGetter(Greenhouse::energyPerCropSticks))
                .apply(instance, Greenhouse::new));

        /** FE per tick for this many crop sticks. */
        public int energyUse(int cropSticks) {
            return energyPerTick + energyPerCropSticks * cropSticks;
        }
    }

    private static final Codec<Inheritance> MUTATION_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.floatRange(0, 1).fieldOf("chance").forGetter(Inheritance::chance),
                    Codec.floatRange(0, 1).fieldOf("trait_chance").forGetter(Inheritance::traitChance),
                    Codec.floatRange(0, 1).fieldOf("increase_chance").forGetter(Inheritance::increaseChance))
            .apply(instance, Inheritance::new));

    public static final Codec<Settings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    CropSticks.CODEC.fieldOf("crop_sticks").forGetter(Settings::cropSticks),
                    Growth.CODEC.fieldOf("growth").forGetter(Settings::growth),
                    Harvest.CODEC.fieldOf("harvest").forGetter(Settings::harvest),
                    Soil.CODEC.fieldOf("soil").forGetter(Settings::soil),
                    Breeding.CODEC.fieldOf("breeding").forGetter(Settings::breeding),
                    MUTATION_CODEC.fieldOf("mutation").forGetter(Settings::mutation),
                    Weeds.CODEC.fieldOf("weeds").forGetter(Settings::weeds),
                    Greenhouse.CODEC.optionalFieldOf("greenhouse", Greenhouse.DEFAULT).forGetter(Settings::greenhouse))
            .apply(instance, Settings::new));

    public static Settings get(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(REGISTRY).getOrThrow(DEFAULT).value();
    }
}

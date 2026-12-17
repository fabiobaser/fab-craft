package dev.fabmods.crops.breeding;

import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Inheritance;
import dev.fabmods.crops.genetics.Trait;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;

/**
 * What crossed crop sticks can give with certain parents. Every crop is expected to grow on the soil below the sticks.
 *
 * @param averageSeconds how long it takes on average until the child is there
 */
public record Forecast(
        Chances<Holder.Reference<Crop>> crops,
        Chances<AllelePair<Integer>> growth,
        Chances<AllelePair<Integer>> yield,
        Chances<AllelePair<Integer>> fertility,
        Chances<AllelePair<Integer>> resilience,
        Chances<AllelePair<Climate>> climate,
        Chances<AllelePair<Trait>> trait,
        double averageSeconds) {

    /**
     * @param parents    one or two plants
     * @param fertilized whether both parents have enough nutrients for more good mutations
     * @param infested   whether at least one parent is infested by weeds
     */
    public static Forecast of(
            HolderLookup.Provider registries, List<Breeding.Plant> parents, boolean fertilized, boolean infested) {
        Breeding.Plant plantA = parents.getFirst();
        Breeding.Plant plantB = parents.getLast();
        Genome a = plantA.genome();
        Genome b = plantB.genome();

        Settings settings = Settings.get(registries);
        double seconds = (double) settings.growth().tickInterval()
                / SharedConstants.TICKS_PER_SECOND
                / Breeding.chancePerAttempt(settings, plantA, plantB);
        if (parents.size() == 1) {
            return new Forecast(
                    Chances.certain(plantA.crop()),
                    Chances.certain(a.growth()),
                    Chances.certain(a.yield()),
                    Chances.certain(a.fertility()),
                    Chances.certain(a.resilience()),
                    Chances.certain(a.climate()),
                    Chances.certain(a.trait()),
                    seconds);
        }
        Inheritance inheritance = Breeding.inheritance(settings, fertilized, infested);
        return new Forecast(
                Breeding.cropsOfChild(registries, plantA, plantB, crop -> true),
                inheritance.number(a.growth(), b.growth()),
                inheritance.number(a.yield(), b.yield()),
                inheritance.number(a.fertility(), b.fertility()),
                inheritance.number(a.resilience(), b.resilience()),
                inheritance.climate(a.climate(), b.climate()),
                inheritance.trait(a.trait(), b.trait()),
                seconds);
    }
}

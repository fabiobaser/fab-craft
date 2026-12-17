package dev.fabmods.crops.analyzer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.Genome;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A plant in the world that a player picked as a parent. The Crop Analyzer stores it with its crop and genome, so it can
 * also calculate when the plant is far away.
 *
 * @param fertilized whether the plant has enough nutrients for a child with more good mutations
 * @param infested   whether weeds have attacked the plant, which makes all mutations more likely
 */
public record SelectedPlant(
        GlobalPos pos, ResourceKey<Crop> crop, Genome genome, boolean fertilized, boolean infested) {
    static final int MAX = 2;

    public static final Codec<List<SelectedPlant>> LIST_CODEC = RecordCodecBuilder.<SelectedPlant>create(
                    instance -> instance.group(
                                    GlobalPos.CODEC.fieldOf("pos").forGetter(SelectedPlant::pos),
                                    ResourceKey.codec(Crop.REGISTRY).fieldOf("crop").forGetter(SelectedPlant::crop),
                                    Genome.CODEC.fieldOf("genome").forGetter(SelectedPlant::genome),
                                    Codec.BOOL
                                            .optionalFieldOf("fertilized", false)
                                            .forGetter(SelectedPlant::fertilized),
                                    Codec.BOOL
                                            .optionalFieldOf("infested", false)
                                            .forGetter(SelectedPlant::infested))
                            .apply(instance, SelectedPlant::new))
            .listOf(0, MAX);

    static Optional<SelectedPlant> at(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks
                ? sticks.asPlant()
                        .map(plant -> new SelectedPlant(
                                GlobalPos.of(level.dimension(), pos),
                                plant.crop().key(),
                                plant.genome(),
                                sticks.hasFertilizerForChild(),
                                sticks.isInfested()))
                : Optional.empty();
    }

    public static List<SelectedPlant> of(ItemStack analyzer) {
        return analyzer.getOrDefault(ModContent.SELECTED_PLANTS, List.of());
    }

    /** The selection of the analyzer in one of the player's hands. */
    public static List<SelectedPlant> heldBy(Player player) {
        return Stream.of(player.getMainHandItem(), player.getOffhandItem())
                .filter(stack -> stack.is(ModContent.CROP_ANALYZER))
                .findFirst()
                .map(SelectedPlant::of)
                .orElse(List.of());
    }

    /** Empty if a data pack no longer contains the crop. */
    Optional<Breeding.Plant> asPlant(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Crop.REGISTRY).get(crop).map(holder -> new Breeding.Plant(holder, genome));
    }

    /** This plant as it is now. Empty if it is gone, and unchanged if it is too far away to check. */
    Optional<SelectedPlant> updated(Level level) {
        boolean canCheck = pos.dimension() == level.dimension() && level.isLoaded(pos.pos());
        return canCheck ? at(level, pos.pos()) : Optional.of(this);
    }
}

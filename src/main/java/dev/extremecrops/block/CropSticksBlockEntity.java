package dev.extremecrops.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.genetics.Genome;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers which crop grows in the crop sticks and the genome of that one plant. */
public class CropSticksBlockEntity extends BlockEntity {
    private static final String PLANT_TAG = "plant";

    private record Plant(ResourceKey<Crop> crop, Genome genome) {
        static final Codec<Plant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        ResourceKey.codec(Crop.REGISTRY).fieldOf("crop").forGetter(Plant::crop),
                        Genome.CODEC.fieldOf("genome").forGetter(Plant::genome))
                .apply(instance, Plant::new));
    }

    @Nullable
    private Plant plant;

    public CropSticksBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.CROP_STICKS_BLOCK_ENTITY.get(), pos, state);
    }

    public boolean hasPlant() {
        return plant != null;
    }

    /** The planted species. Empty without a plant, or when a data pack no longer contains the crop. */
    public Optional<Crop> crop() {
        if (plant == null || level == null) {
            return Optional.empty();
        }
        return level.registryAccess()
                .lookupOrThrow(Crop.REGISTRY)
                .get(plant.crop)
                .map(Holder::value);
    }

    public Optional<Genome> genome() {
        return Optional.ofNullable(plant).map(Plant::genome);
    }

    public void plant(Holder.Reference<Crop> crop) {
        setPlant(new Plant(crop.key(), crop.value().genome()));
    }

    public void clear() {
        setPlant(null);
    }

    private void setPlant(@Nullable Plant newPlant) {
        plant = newPlant;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (plant != null) {
            tag.put(PLANT_TAG, Plant.CODEC.encodeStart(NbtOps.INSTANCE, plant).getOrThrow());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        plant = tag.contains(PLANT_TAG)
                ? Plant.CODEC
                        .parse(NbtOps.INSTANCE, tag.get(PLANT_TAG))
                        .resultOrPartial(error ->
                                ExtremeCrops.LOGGER.error("Cannot load plant at {}: {}", worldPosition, error))
                        .orElse(null)
                : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

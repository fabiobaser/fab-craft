package dev.fabmods.crops.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.Product;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.NumericGene;
import dev.fabmods.crops.soil.GrowthAccelerator;
import dev.fabmods.crops.soil.SoilAdditive;
import dev.fabmods.crops.soil.SoilValues;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the one plant in the crop sticks, with its crop, genome and progress, and the soil values of the sticks. */
public class CropSticksBlockEntity extends BlockEntity {
    /** Progress from which a plant counts as ripe, so that rounding errors do not cost a growth tick. */
    private static final float RIPE_ENOUGH = 0.9999F;

    private static final String PLANT_TAG = "plant";
    private static final String SOIL_TAG = "soil";
    private static final String WEEDS_TAG = "weeds";
    private static final String MULCH_TAG = "mulch";
    private static final String MANAGED_TAG = "managed_until";

    /**
     * @param progress from 0 (just planted) to 1 (ripe)
     * @param infested whether weeds have attacked the plant
     */
    private record Plant(ResourceKey<Crop> crop, Genome genome, float progress, boolean infested) {
        static final Codec<Plant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        ResourceKey.codec(Crop.REGISTRY).fieldOf("crop").forGetter(Plant::crop),
                        Genome.CODEC.fieldOf("genome").forGetter(Plant::genome),
                        Codec.floatRange(0, 1).optionalFieldOf("progress", 0F).forGetter(Plant::progress),
                        Codec.BOOL.optionalFieldOf("infested", false).forGetter(Plant::infested))
                .apply(instance, Plant::new));

        Plant withProgress(float newProgress) {
            return new Plant(crop, genome, newProgress, infested);
        }

        Plant withInfested(boolean newInfested) {
            return new Plant(crop, genome, progress, newInfested);
        }
    }

    @Nullable
    private Plant plant;

    /** The growth of the weeds in sticks without a plant, from 0 to 1 (fully grown). Null without weeds. */
    @Nullable
    private Float weeds;

    /** Game ticks until the mulch on the sticks is used up. */
    private int mulchTicks;
    /** Game time until which a Managed Greenhouse serves the sticks. */
    private long managedUntil;

    private SoilValues soil = SoilValues.EMPTY;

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

    public Optional<Component> cropName() {
        return Optional.ofNullable(plant).map(plant -> Crop.displayName(plant.crop));
    }

    /** A seed with the genome of the plant. */
    public Optional<ItemStack> seed() {
        return crop().map(crop -> crop.seedWith(plant.crop, plant.genome));
    }

    public Optional<Genome> genome() {
        return Optional.ofNullable(plant).map(Plant::genome);
    }

    public float progress() {
        return plant == null ? 0 : plant.progress;
    }

    public boolean isRipe() {
        return progress() >= 1;
    }

    public void plant(Holder.Reference<Crop> crop, Genome genome) {
        plant(crop, genome, 0);
    }

    /** Plants a crop that has already grown, for example to show a ripe plant in a preview. */
    public void plant(Holder.Reference<Crop> crop, Genome genome, float progress) {
        setPlant(new Plant(crop.key(), genome, progress, false));
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, CropSticksBlockEntity sticks) {
        if (sticks.ticksSinceGrowth() != 0) {
            return;
        }
        int interval = sticks.settings().growth().tickInterval();
        sticks.soakUpWater();
        sticks.useUpMulch(interval);
        sticks.feedWeeds(interval);
        if (sticks.hasWeeds()) {
            sticks.growWeeds(interval);
            sticks.spreadWeeds(level.random);
        } else if (state.getValue(CropSticksBlock.CROSSED)) {
            sticks.breed();
        } else {
            sticks.grow(interval);
        }
        sticks.spawnWeeds(level.random);
    }

    // Weeds

    public boolean hasWeeds() {
        return weeds != null;
    }

    /** The growth of the weeds from 0 to 1, or 0 without weeds. */
    public float weedProgress() {
        return weeds == null ? 0 : weeds;
    }

    public boolean areWeedsGrown() {
        return weeds != null && weeds >= 1;
    }

    /** The look of the weeds: 0, 1 or 2. Fully grown weeds always have the last one. */
    public int weedStage() {
        return Math.min(WeedsBlock.MAX_AGE, (int) (weedProgress() * WeedsBlock.MAX_AGE));
    }

    public boolean isInfested() {
        return plant != null && plant.infested;
    }

    /** Whether mulch keeps weeds out of the sticks. */
    public boolean isMulched() {
        return mulchTicks > 0;
    }

    public int mulchTicks() {
        return mulchTicks;
    }

    /** Marks the sticks as served by a Managed Greenhouse until the given game time. */
    public void markManaged(long until) {
        if (managedUntil != until) {
            managedUntil = until;
            setChanged();
        }
    }

    /** Whether a Managed Greenhouse serves the sticks. Server only. */
    public boolean isManaged() {
        return level != null && level.getGameTime() < managedUntil;
    }

    /**
     * Empty sticks can get weeds by chance. Nutrients in them make it more likely, and so do plants without enough
     * nutrients next to them.
     */
    public void spawnWeeds(RandomSource random) {
        Settings.Weeds settings = settings().weeds();
        if (!settings.enabled() || hasPlant() || hasWeeds() || isMulched()) {
            return;
        }
        float chance =
                settings.spawnChance() * (1 + settings.nutrientSpawnBonus() * soil.nutrients() / SoilValues.MAX);
        if (neighbors().stream().anyMatch(CropSticksBlockEntity::isUnderfed)) {
            chance *= settings.underfedSpawnMultiplier();
        }
        if (random.nextDouble() < settings().growth().chancePerTick(chance)) {
            setWeeds(0F);
        }
    }

    /** Weeds, and the vines of an infested plant, take nutrients out of the sticks. */
    public void feedWeeds(int ticks) {
        if (hasWeeds() || isInfested()) {
            useUp(0, settings().weeds().nutrientUse() * ticks / SharedConstants.TICKS_PER_MINUTE);
        }
    }

    public void growWeeds(int ticks) {
        if (weeds == null || weeds >= 1) {
            return;
        }
        int stageBefore = weedStage();
        weeds = Math.min(1, weeds + ticks / (settings().weeds().growthSeconds() * SharedConstants.TICKS_PER_SECOND));
        setChanged();
        if (weedStage() != stageBefore) {
            sendToClients();
        }
    }

    /** Fully grown weeds can move to one of the four sides. */
    public void spreadWeeds(RandomSource random) {
        Settings.Weeds settings = settings().weeds();
        if (!settings.enabled()
                || !areWeedsGrown()
                || random.nextDouble() >= settings().growth().chancePerTick(settings.spreadChance())) {
            return;
        }
        BlockPos pos = worldPosition.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
        if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof CropSticksBlockEntity neighbor) {
            neighbor.attackByWeeds(random);
        }
    }

    /** Empty sticks get young weeds. A plant becomes infested, unless its Resilience protects it. */
    public void attackByWeeds(RandomSource random) {
        if (isMulched() || hasWeeds() || isInfested()) {
            return;
        }
        if (plant == null) {
            setWeeds(0F);
            return;
        }
        float chance = settings().weeds().infestChance(NumericGene.express(plant.genome.resilience()));
        if (random.nextFloat() < chance) {
            setPlant(plant.withInfested(true));
        }
    }

    /** Takes out the weeds or cleans an infested plant. Returns false if there is nothing to remove. */
    public boolean removeWeeds() {
        if (hasWeeds()) {
            setWeeds(null);
            return true;
        }
        if (isInfested()) {
            setPlant(plant.withInfested(false));
            return true;
        }
        return false;
    }

    /** Protects the sticks from weeds for the time in the settings. Returns false if they have weeds or fresh mulch. */
    public boolean mulch() {
        int ticks = (int) (settings().weeds().mulchSeconds() * SharedConstants.TICKS_PER_SECOND);
        if (hasWeeds() || mulchTicks >= ticks) {
            return false;
        }
        mulchTicks = ticks;
        setChanged();
        updateMulchedState();
        return true;
    }

    public void useUpMulch(int ticks) {
        if (mulchTicks > 0) {
            mulchTicks = Math.max(0, mulchTicks - ticks);
            setChanged();
            updateMulchedState();
        }
    }

    /** The mulch is a part of the block model. */
    private void updateMulchedState() {
        BlockState state = getBlockState();
        if (state.getValue(CropSticksBlock.MULCHED) != isMulched()) {
            level.setBlockAndUpdate(worldPosition, state.setValue(CropSticksBlock.MULCHED, isMulched()));
        }
    }

    private void setWeeds(@Nullable Float newWeeds) {
        weeds = newWeeds;
        setChanged();
        sendToClients();
    }

    /** Wet farmland and rain keep the sticks full of moisture. */
    private void soakUpWater() {
        BlockState ground = level.getBlockState(worldPosition.below());
        boolean wet = ground.hasProperty(FarmBlock.MOISTURE)
                && ground.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE;
        if (wet || level.isRainingAt(worldPosition)) {
            improveSoil(new SoilAdditive(SoilValues.MAX, 0));
        }
    }

    public SoilValues soil() {
        return soil;
    }

    /** Returns false if the sticks are already full. */
    public boolean improveSoil(SoilAdditive additive) {
        if (!additive.isUsefulFor(soil)) {
            return false;
        }
        soil = soil.plus(additive.moisture(), additive.nutrients());
        setChanged();
        return true;
    }

    /**
     * One attempt of crossed sticks to get a new plant from the ripe plants on their four sides. On success they become
     * simple sticks that hold it.
     */
    public void breed() {
        if (hasPlant() || hasWeeds() || !getBlockState().getValue(CropSticksBlock.CROSSED)) {
            return;
        }
        // Of more than two, two random ones are the parents.
        List<CropSticksBlockEntity> parents =
                Util.toShuffledList(ripeNeighbors().stream(), level.random).stream()
                        .limit(2)
                        .toList();
        float cost = settings().breeding().fertilizerCost();
        boolean fertilized =
                parents.size() == 2 && parents.stream().allMatch(CropSticksBlockEntity::hasFertilizerForChild);
        List<Breeding.Plant> plants =
                parents.stream().flatMap(parent -> parent.asParent().stream()).toList();
        BlockState ground = level.getBlockState(worldPosition.below());
        boolean infested = parents.stream().anyMatch(CropSticksBlockEntity::isInfested);
        Breeding.attempt(level.registryAccess(), plants, fertilized, infested, ground, level.random)
                .ifPresent(child -> {
                    level.setBlockAndUpdate(worldPosition, getBlockState().setValue(CropSticksBlock.CROSSED, false));
                    plant(child.crop(), child.genome());
                    level.playSound(null, worldPosition, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (fertilized) {
                        parents.forEach(parent -> parent.useUp(0, cost));
                    }
                });
    }

    /** Whether this plant can pay for a child with more good mutations. The other parent must be able to pay, too. */
    public boolean hasFertilizerForChild() {
        return soil.nutrients() >= settings().breeding().fertilizerCost();
    }

    private List<CropSticksBlockEntity> ripeNeighbors() {
        return neighbors().stream()
                .filter(neighbor -> neighbor.asParent().isPresent())
                .toList();
    }

    /** The crop sticks on the four sides. */
    private List<CropSticksBlockEntity> neighbors() {
        List<CropSticksBlockEntity> neighbors = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos pos = worldPosition.relative(side);
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof CropSticksBlockEntity neighbor) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    private void useUp(float moisture, float nutrients) {
        soil = soil.plus(-moisture, -nutrients);
        setChanged();
    }

    private Optional<Breeding.Plant> asParent() {
        return isRipe() ? asPlant() : Optional.empty();
    }

    /** The plant as breeding sees it, whether it is ripe or not. */
    public Optional<Breeding.Plant> asPlant() {
        if (plant == null || level == null) {
            return Optional.empty();
        }
        return level.registryAccess()
                .lookupOrThrow(Crop.REGISTRY)
                .get(plant.crop)
                .map(crop -> new Breeding.Plant(crop, plant.genome));
    }

    /** Game ticks since the last growth tick. The position spreads the growth ticks of a field over time. */
    private int ticksSinceGrowth() {
        int interval = settings().growth().tickInterval();
        return (int) Math.floorMod(level.getGameTime() + worldPosition.hashCode(), (long) interval);
    }

    private Settings settings() {
        return Settings.get(level.registryAccess());
    }

    /** Lets the plant grow for the given number of game ticks, and use up water and nutrients. Ripe plants need none. */
    public void grow(int ticks) {
        if (isRipe()) {
            return;
        }
        crop().ifPresent(crop -> {
            float before = plant.progress;
            float acceleration = acceleration();
            float progress = before + ticks * progressPerTick(crop, acceleration);
            // A plant that should be ripe after exactly one growth tick must not need a second one through rounding.
            plant = plant.withProgress(progress >= RIPE_ENOUGH ? 1 : progress);
            // Accelerated plants use up water and nutrients faster, so a harvest needs as much as without.
            float minutes = acceleration * ticks / SharedConstants.TICKS_PER_MINUTE;
            Settings.Soil settings = settings().soil();
            useUp(settings.moistureUse() * minutes, unmetDemand() * settings.nutrientUsePerDemand() * minutes);
            // The client only needs to know when the plant looks different or can be harvested.
            if (isRipe() || crop.plantState(before) != crop.plantState(plant.progress)) {
                sendToClients();
            }
        });
    }

    /** Game ticks until the plant is ripe, if its supply stays as it is now. Server only. */
    public OptionalInt ticksUntilRipe() {
        Optional<Crop> crop = crop();
        if (crop.isEmpty()) {
            return OptionalInt.empty();
        }
        if (isRipe()) {
            return OptionalInt.of(0);
        }
        int remaining = Mth.ceil((RIPE_ENOUGH - plant.progress) / progressPerTick(crop.get(), acceleration()));
        return OptionalInt.of(Math.max(1, remaining - ticksSinceGrowth()));
    }

    private float progressPerTick(Crop crop, float acceleration) {
        int growth = NumericGene.express(plant.genome.growth());
        float speed = settings().growth().speed(growth)
                * acceleration
                * waterMultiplier()
                * nutrientMultiplier()
                * weedMultiplier();
        return speed / (crop.growthSeconds() * SharedConstants.TICKS_PER_SECOND);
    }

    /** How many times as fast the growth accelerators below the soil make the plant grow; 1 without any. */
    public float acceleration() {
        return GrowthAccelerator.factor(level, worldPosition.below());
    }

    /** Whether the plant grows slower because it has no water. Server only. */
    public boolean isDry() {
        return hasPlant() && !isRipe() && waterMultiplier() < 1;
    }

    /** Whether the plant grows slower because it has too few nutrients. Server only. */
    public boolean isUnderfed() {
        return hasPlant() && !isRipe() && nutrientMultiplier() < 1;
    }

    private float weedMultiplier() {
        return plant.infested ? settings().weeds().infestedGrowthMultiplier() : 1;
    }

    private float waterMultiplier() {
        if (soil.moisture() > 0) {
            return 1;
        }
        Settings.Soil settings = settings().soil();
        int resilience = NumericGene.express(plant.genome.resilience());
        return Math.min(1, settings.dryGrowthMultiplier() + resilience * settings.drynessResistance());
    }

    private float nutrientMultiplier() {
        return soil.nutrients() > 0 || unmetDemand() == 0 ? 1 : settings().soil().underfedGrowthMultiplier();
    }

    /** The part of the nutrient demand that the ground does not cover for free. */
    private int unmetDemand() {
        Settings.Soil settings = settings().soil();
        int demand = settings.nutrientDemand(plant.genome);
        Integer ofGround =
                level.getBlockState(worldPosition.below()).getBlockHolder().getData(ModContent.NATURAL_NUTRIENTS);
        return Math.max(0, demand - (ofGround == null ? settings.naturalNutrients() : ofGround));
    }

    /** Takes the products from a ripe plant, which then starts to grow again. */
    public List<ItemStack> harvest() {
        List<ItemStack> drops = ripeDrops();
        if (isRipe()) {
            setPlant(plant.withProgress(0));
        }
        return drops;
    }

    /**
     * Harvests a ripe plant only if {@code output} takes its items (for example the output hatches of a greenhouse).
     * Returns false if the plant is not ripe or the output did not take them; the plant then stays ripe.
     */
    public boolean harvestInto(java.util.function.Predicate<List<ItemStack>> output) {
        if (!isRipe()) {
            return false;
        }
        if (!output.test(ripeDrops())) {
            return false;
        }
        setPlant(plant.withProgress(0));
        return true;
    }

    /** Takes the whole plant out: its seed and, if ripe, everything a harvest gives. */
    public List<ItemStack> uproot() {
        List<ItemStack> drops = ripeDrops();
        seed().ifPresent(drops::add);
        setPlant(null);
        return drops;
    }

    private List<ItemStack> ripeDrops() {
        List<ItemStack> drops = new ArrayList<>();
        Optional<Crop> crop = crop();
        if (!isRipe() || crop.isEmpty()) {
            return drops;
        }
        Settings.Harvest settings = settings().harvest();
        RandomSource random = level.random;
        float multiplier = settings.productMultiplier(NumericGene.express(plant.genome.yield()));
        if (plant.infested) {
            multiplier *= settings().weeds().infestedYieldMultiplier();
        }
        for (Product product : crop.get().harvest()) {
            // The fraction is the chance of one more item, so the average is exact.
            int count = Mth.floor(product.count() * multiplier + random.nextFloat());
            int maxStackSize = product.item().getDefaultMaxStackSize();
            for (; count > 0; count -= maxStackSize) {
                drops.add(new ItemStack(product.item(), Math.min(count, maxStackSize)));
            }
        }
        return drops;
    }

    private void setPlant(@Nullable Plant newPlant) {
        plant = newPlant;
        setChanged();
        sendToClients();
    }

    private void sendToClients() {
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
        tag.put(SOIL_TAG, SoilValues.CODEC.encodeStart(NbtOps.INSTANCE, soil).getOrThrow());
        if (weeds != null) {
            tag.putFloat(WEEDS_TAG, weeds);
        }
        if (mulchTicks > 0) {
            tag.putInt(MULCH_TAG, mulchTicks);
        }
        if (managedUntil > 0) {
            tag.putLong(MANAGED_TAG, managedUntil);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        plant = tag.contains(PLANT_TAG)
                ? Plant.CODEC
                        .parse(NbtOps.INSTANCE, tag.get(PLANT_TAG))
                        .resultOrPartial(error ->
                                FabCrops.LOGGER.error("Cannot load plant at {}: {}", worldPosition, error))
                        .orElse(null)
                : null;
        soil = SoilValues.CODEC
                .parse(NbtOps.INSTANCE, tag.getCompound(SOIL_TAG))
                .result()
                .orElse(SoilValues.EMPTY);
        weeds = tag.contains(WEEDS_TAG) ? Mth.clamp(tag.getFloat(WEEDS_TAG), 0, 1) : null;
        mulchTicks = tag.getInt(MULCH_TAG);
        managedUntil = tag.getLong(MANAGED_TAG);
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

package dev.fabmods.crops.greenhouse;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import dev.fabmods.core.multiblock.MachineScreens;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The Managed Greenhouse, the Multiblocked2 machine {@code fabcrops:managed_greenhouse}: at each growth tick it serves
 * the crop sticks on its planted floor ({@link GreenhouseService}) with the energy, water and fertilizer of its
 * hatches, and puts the Plant Fiber of removed weeds, and the harvest if the player switched it on, into its output
 * hatches. It has no recipes; it sets the status of
 * its recipe logic itself, which Fab Core's machine screen shows.
 */
public final class ManagedGreenhouse {
    public static final ResourceLocation ID = FabCrops.id("managed_greenhouse");

    /** In the controller's custom data. */
    static final String DATA = FabCrops.MOD_ID + ".greenhouse";
    static final String ALLOW_WEEDS = "allow_weeds";
    static final String HARVEST = "harvest";
    static final String CROP_STICKS = "crop_sticks";
    static final String ENERGY = "energy";

    private ManagedGreenhouse() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, ManagedGreenhouse::onTick);
        MachineScreens.setCenter(ID, GreenhouseScreen::center);
    }

    private static void onTick(MachineTickEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine controller) || !controller.isFormed()
                || !(controller.getLevel() instanceof ServerLevel level)
                || !controller.getDefinition().id().equals(ID)) {
            return;
        }
        Settings settings = Settings.get(level.registryAccess());
        int interval = settings.growth().tickInterval();
        if ((level.getGameTime() + controller.getPos().asLong()) % interval != 0) {
            return;
        }
        RecipeLogic logic = controller.getRecipeLogic();
        if (logic.isSuspend()) {
            return; // switched off (Fab Core's power switch or redstone)
        }
        List<CropSticksBlockEntity> sticks = cropSticks(controller);
        GreenhouseService.Result result =
                GreenhouseService.serve(level, sticks, new HatchSupply(controller), allowsWeeds(controller),
                        harvests(controller), interval);
        store(controller, result.cropSticks(), settings.greenhouse().energyUse(result.cropSticks()));
        if (result.cropSticks() == 0) {
            logic.setWaiting(Component.translatable("fabcrops.greenhouse.no_crop_sticks"));
        } else if (!result.powered()) {
            logic.setWaiting(Component.translatable("fabcore.machine.not_enough_energy"));
        } else {
            logic.setStatus(RecipeLogic.Status.WORKING);
        }
    }

    /**
     * The crop sticks on the planted floor: inside the frame of the structure (one block in from every side of its
     * bounding box), one block above its lowest layer.
     */
    static List<CropSticksBlockEntity> cropSticks(MBDMultiblockMachine controller) {
        List<BlockPos> positions = new ArrayList<>(controller.getMultiblockState().getCache());
        positions.add(controller.getPos());
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : positions) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        List<CropSticksBlockEntity> sticks = new ArrayList<>();
        for (int x = minX + 1; x < maxX; x++) {
            for (int z = minZ + 1; z < maxZ; z++) {
                BlockPos pos = new BlockPos(x, minY + 1, z);
                if (controller.getLevel().isLoaded(pos)
                        && controller.getLevel().getBlockEntity(pos) instanceof CropSticksBlockEntity stick) {
                    sticks.add(stick);
                }
            }
        }
        return sticks;
    }

    static CompoundTag data(MBDMachine machine) {
        return machine.getCustomData().getCompound(DATA);
    }

    static boolean allowsWeeds(MBDMachine machine) {
        return data(machine).getBoolean(ALLOW_WEEDS);
    }

    /** On in a new greenhouse (decided by the user). */
    static boolean harvests(MBDMachine machine) {
        CompoundTag tag = data(machine);
        return !tag.contains(HARVEST) || tag.getBoolean(HARVEST);
    }

    /** The harvest switch of the screen. */
    static void toggleHarvest(MBDMachine machine) {
        boolean on = harvests(machine);
        update(machine, tag -> tag.putBoolean(HARVEST, !on));
    }

    /** The weeds switch of the screen. */
    static void toggleWeeds(MBDMachine machine) {
        update(machine, tag -> tag.putBoolean(ALLOW_WEEDS, !tag.getBoolean(ALLOW_WEEDS)));
    }

    private static void store(MBDMachine machine, int cropSticks, int energy) {
        CompoundTag tag = data(machine);
        if (tag.getInt(CROP_STICKS) != cropSticks || tag.getInt(ENERGY) != energy) {
            update(machine, t -> {
                t.putInt(CROP_STICKS, cropSticks);
                t.putInt(ENERGY, energy);
            });
        }
    }

    private static void update(MBDMachine machine, java.util.function.Consumer<CompoundTag> change) {
        CompoundTag copy = machine.getCustomData().copy();
        CompoundTag tag = copy.getCompound(DATA);
        change.accept(tag);
        copy.put(DATA, tag);
        machine.setCustomData(copy);
    }

    /** The machine's recipe handlers (its own and those of its hatches, AE2 hatches included) as the supply. */
    private record HatchSupply(MBDMultiblockMachine controller) implements GreenhouseService.Supply {
        @Override
        public boolean takeEnergy(int amount) {
            if (amount <= 0) {
                return true;
            }
            List<Integer> content = List.of(amount);
            if (!handle(inputs(ForgeEnergyRecipeCapability.CAP), IO.IN, content, true).isEmpty()) {
                return false;
            }
            handle(inputs(ForgeEnergyRecipeCapability.CAP), IO.IN, content, false);
            return true;
        }

        @Override
        public int drainWater(int amount) {
            List<SizedFluidIngredient> wanted =
                    List.of(new SizedFluidIngredient(FluidIngredient.of(Fluids.WATER), amount));
            List<?> left = handle(inputs(FluidRecipeCapability.CAP), IO.IN, wanted, false);
            int missing = left.stream().mapToInt(o -> ((SizedFluidIngredient) o).amount()).sum();
            return amount - missing;
        }

        @Override
        public boolean takeItem(Item item) {
            return handle(inputs(ItemRecipeCapability.CAP), IO.IN,
                    List.of(new SizedIngredient(Ingredient.of(item), 1)), false).isEmpty();
        }

        @Override
        public boolean output(List<ItemStack> items) {
            if (items.isEmpty()) {
                return true;
            }
            List<SizedIngredient> content = items.stream().filter(s -> !s.isEmpty())
                    .map(s -> new SizedIngredient(s.getComponentsPatch().isEmpty() ? Ingredient.of(s.getItem())
                            : DataComponentIngredient.of(false, s), s.getCount()))
                    .toList();
            List<IRecipeHandler<?>> outputs = new ArrayList<>(handlers(IO.BOTH, ItemRecipeCapability.CAP));
            outputs.addAll(handlers(IO.OUT, ItemRecipeCapability.CAP));
            if (!handle(outputs, IO.OUT, content, true).isEmpty()) {
                return false;
            }
            handle(outputs, IO.OUT, content, false);
            return true;
        }

        private List<IRecipeHandler<?>> inputs(RecipeCapability<?> capability) {
            List<IRecipeHandler<?>> inputs = new ArrayList<>(handlers(IO.IN, capability));
            inputs.addAll(handlers(IO.BOTH, capability));
            return inputs;
        }

        private List<IRecipeHandler<?>> handlers(IO io, RecipeCapability<?> capability) {
            List<IRecipeHandler<?>> list = controller.getRecipeCapabilitiesProxy().get(io, capability);
            return list == null ? List.of() : list;
        }

        /** Hands the contents to one handler after the other; returns what none of them took. */
        private static List<?> handle(List<IRecipeHandler<?>> handlers, IO io, List<?> content, boolean simulate) {
            List<?> left = content;
            for (IRecipeHandler<?> handler : handlers) {
                if (left == null || left.isEmpty()) {
                    break;
                }
                left = handler.handleRecipe(io, null, left, null, simulate);
            }
            return left == null ? List.of() : left;
        }
    }
}

package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.configurator.ui.ConfiguratorGroup;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.multiblock.MachineRotation;
import dev.fabmods.core.multiblock.RepeatedColumns;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The machines that make bulk materials run up to 8 recipes at once, see {@link RepeatedColumns}. The definitions are in
 * the playground instance, so the tests of machines pass unchecked where the development run has no copy in
 * {@code ldlib2/assets/mbd2}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ParallelRecipesGameTests {
    private static final String FTB = "ftbmaterials:";
    private static final String FAB = "fabcore:";

    @GameTest(template = "gametest_empty")
    public static void bulkMachinesRunEight(GameTestHelper helper) {
        for (String machine : List.of("clay_kiln", "hammer_mill", "bessemer_converter", "electrolytic_cell", "kroll_reactor",
                "haber_bosch_converter", "autoclave")) {
            RepeatedColumns.Settings s = RepeatedColumns.get(FabCore.id(machine));
            helper.assertTrue(s != null && RepeatedColumns.maxParallel(s, 1) == 8, machine + " reads as " + s);
        }
        for (String machine : List.of("assembler", "wafer_saw", "crystal_puller")) {
            helper.assertTrue(RepeatedColumns.get(FabCore.id(machine)) == null, machine + " should run one recipe");
        }
        helper.succeed();
    }

    /** Eight times the items, but not eight times the speed. Create is not in this run, so its capability is played. */
    @GameTest(template = "gametest_empty")
    public static void rotationIsNotMultiplied(GameTestHelper helper) {
        Map<RecipeCapability<?>, List<Content>> inputs = new HashMap<>();
        inputs.put(new Rotation(), List.of(content(16)));
        inputs.put(ForgeEnergyRecipeCapability.CAP, List.of(content(100)));
        MBDRecipe eight = RepeatedColumns.times(new MBDRecipe(null, FabCore.id("test"), inputs, Map.of(), List.of(),
                new CompoundTag(), 20, false, 0), 8);
        eight.inputs.forEach((cap, contents) -> {
            int amount = (Integer) contents.getFirst().content;
            helper.assertTrue(amount == (cap instanceof Rotation ? 16 : 800), cap.name + " is " + amount);
        });
        helper.succeed();
    }

    /** A recipe with rotation gives its machine the Rotation tab; one that only takes energy does not. */
    @GameTest(template = "gametest_empty")
    public static void recipesWithRotationAreFound(GameTestHelper helper) {
        for (RecipeCapability<?> cap : List.of(new Rotation(), ForgeEnergyRecipeCapability.CAP)) {
            MBDRecipe recipe = new MBDRecipe(null, FabCore.id("test"), Map.of(cap, List.of(content(16))), Map.of(), List.of(),
                    new CompoundTag(), 20, false, 0);
            helper.assertTrue(MachineRotation.needsRotation(recipe) == cap instanceof Rotation, cap.name + " is read wrong");
        }
        helper.succeed();
    }

    private static Content content(int amount) {
        return new Content(amount, false, 1, 0, "", "");
    }

    private static final class Rotation extends RecipeCapability<Integer> {
        Rotation() {
            super("create_rotation", ForgeEnergyRecipeCapability.CAP.serializer);
        }

        @Override
        public Integer createDefaultContent() {
            return 0;
        }

        @Override
        public UIElement createPreview(Supplier<Integer> content) {
            return new UIElement();
        }

        @Override
        public UIElement createXEITemplate() {
            return new UIElement();
        }

        @Override
        public void bindXEIWidget(UIElement element, Content content, IO io) {
        }

        @Override
        public void createContentConfigurator(ConfiguratorGroup group, Supplier<Integer> get, Consumer<Integer> set) {
        }

        @Override
        public Component getLeftErrorInfo(List<Integer> left) {
            return Component.empty();
        }
    }

    /** Ten gold dust: eight melt at once, in the time of one, and burn eight times the fuel. */
    @GameTest(template = "gametest_empty", batch = "parallel_1", timeoutTicks = 500)
    public static void clayKilnMeltsEightAtOnce(GameTestHelper helper) {
        if (!BuiltInRegistries.BLOCK.containsKey(FabCore.id("clay_kiln"))) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 0));
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, 0, 0), pos.offset(1, 2, 2))) {
            helper.getLevel().setBlockAndUpdate(p, BuiltInRegistries.BLOCK.get(FabCore.id("fire_bricks")).defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id("clay_kiln")).defaultBlockState());
        MachineBatch.whenFormed(helper, pos, "The Clay Kiln does not form", kiln -> {
            slots(kiln, "fuel").storage.setStackInSlot(0, new ItemStack(Items.CHARCOAL, 4));
            slots(kiln, "in").storage.setStackInSlot(0, item(FTB + "gold_dust", 10));
            helper.runAfterDelay(100, () -> helper.assertTrue(RepeatedColumns.running(kiln) == 8,
                    "The kiln runs " + RepeatedColumns.running(kiln)));
            helper.runAfterDelay(180, () -> {
                int made = slots(kiln, "out").storage.getStackInSlot(0).getCount();
                helper.assertTrue(made == 8, "The kiln made " + made + " ingots");
                helper.assertTrue(RepeatedColumns.running(kiln) == 2, "Then it runs " + RepeatedColumns.running(kiln));
                // 160 ticks × 8 are 1280 of the 800 a piece of charcoal burns: the second one is burning
                int left = slots(kiln, "fuel").storage.getStackInSlot(0).getCount();
                helper.assertTrue(left == 2, left + " charcoal left");
                helper.succeed();
            });
        });
    }

    /** One mould serves all of them. */
    @GameTest(template = "gametest_empty", batch = "parallel_2", timeoutTicks = 500)
    public static void oneMouldMakesFourGearsAtOnce(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("extrusion_press", "fabcore:steel_casing", 5, 3, 0), 160,
                Map.of("minecraft:iron_ingot", 16, FAB + "gear_mould", 1),
                Map.of(FTB + "iron_gear", 4, FAB + "gear_mould", 1));
    }

    @GameTest(template = "gametest_empty", batch = "parallel_3", timeoutTicks = 700)
    public static void bessemerConverterBlowsEightCharges(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("bessemer_converter", "fabcore:riveted_iron_casing", 3, 4, 0, true), 400,
                Map.of(FAB + "pig_iron", 32, FAB + "compressed_air", 16000),
                Map.of(FTB + "steel_ingot", 32, FAB + "slag", 8));
    }

    /** At 81 times the power the machine's storage holds two recipes, so it runs two instead of none. */
    @GameTest(template = "gametest_empty", batch = "parallel_4", timeoutTicks = 300)
    public static void overclockedItRunsAsManyAsThePowerAllows(GameTestHelper helper) {
        overclocked(helper, new ItemStack(ModContent.QUANTUM_CIRCUIT.get(), 64), 2);
    }

    @GameTest(template = "gametest_empty", batch = "parallel_5", timeoutTicks = 300)
    public static void overclockedTheRecipesMultiply(GameTestHelper helper) {
        overclocked(helper, new ItemStack(ModContent.ELECTRONIC_CIRCUIT.get(), 64), 8);
    }

    private static void overclocked(GameTestHelper helper, ItemStack circuits, int expected) {
        OverclockingGameTests.rollingMill(helper, circuits.getItem(), circuits.getCount(), true, mill -> {
            OverclockingGameTests.insert(mill, FTB + "steel_ingot", 64);
            OverclockingGameTests.powered(helper, mill, 40);
            OverclockingGameTests.whenWorking(helper, mill, 15, 10, () -> {
                int running = RepeatedColumns.running(mill);
                helper.assertTrue(running == expected, "The mill runs " + running + " at once");
                helper.succeed();
            });
        });
    }

    private static ItemStack item(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)), count);
    }

    private static ItemSlotCapabilityTrait slots(MBDMultiblockMachine machine, String name) {
        return MachineBatch.traits(machine, ItemSlotCapabilityTrait.class)
                .filter(t -> t.getDefinition().getName().equals(name)).findFirst().orElseThrow();
    }
}

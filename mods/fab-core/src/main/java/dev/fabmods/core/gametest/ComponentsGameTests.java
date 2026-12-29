package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.component.WaferItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeSerializer;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The technical components (DESIGN.md: Technical components): their hand recipes and the wafers of the chip production. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ComponentsGameTests {
    /** The crafting recipes in data/fabcore/recipe/component: the hand recipes of stages 4 to 7. */
    private static final int HAND_RECIPES = 38;

    /** Every hand recipe loads, and every ingredient of it is an item that exists (no tag of FTB Materials is misspelt). */
    @GameTest(template = "gametest_empty")
    public static void everyHandRecipeLoadsWithItsIngredients(GameTestHelper helper) {
        var recipes = new ArrayList<RecipeHolder<?>>();
        recipes.addAll(helper.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(h -> h.id().getNamespace().equals(FabCore.MOD_ID) && h.id().getPath().startsWith("component/")).toList());
        helper.assertTrue(recipes.size() == HAND_RECIPES, "Hand recipes of components: " + recipes.size() + ", expected " + HAND_RECIPES);
        recipes.addAll(helper.getLevel().getRecipeManager().getAllRecipesFor(ModContent.METALWORKING.get()).stream()
                .filter(h -> h.id().getPath().equals("metalworking/iron_bolts") || h.id().getPath().equals("metalworking/spring")).toList());
        helper.assertTrue(recipes.size() == HAND_RECIPES + 2, "The Metalworking Bench recipes of Iron Bolts and Spring are missing");
        var empty = new ArrayList<String>();
        for (var holder : recipes) {
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (!ingredient.isEmpty() && ingredient.getItems().length == 0) {
                    empty.add(holder.id().toString());
                }
            }
        }
        helper.assertTrue(empty.isEmpty(), "Recipes with an ingredient that matches no item: " + empty);
        helper.succeed();
    }

    /** Stage 4: a steel gear between two Iron Bolts over two steel rods makes a Gearbox. */
    @GameTest(template = "gametest_empty")
    public static void boltsGearAndRodsMakeAGearbox(GameTestHelper helper) {
        var parts = Map.of('B', new ItemStack(ModContent.IRON_BOLTS.get()), 'G', item("ftbmaterials:steel_gear"),
                'R', item("ftbmaterials:steel_rod"));
        ItemStack result = craft(helper, List.of("BGB", "R R"), parts);
        helper.assertTrue(result.is(ModContent.GEARBOX.get()) && result.getCount() == 1, "Bolts, gear and rods gave " + result);
        helper.succeed();
    }

    /** Stage 6: two N-Doped Plates around a P-Doped Plate under three Conductors make two Transistors. */
    @GameTest(template = "gametest_empty")
    public static void dopedPlatesMakeTransistors(GameTestHelper helper) {
        var parts = Map.of('C', new ItemStack(ModContent.CONDUCTOR.get()), 'N', new ItemStack(ModContent.N_DOPED_PLATE.get()),
                'P', new ItemStack(ModContent.P_DOPED_PLATE.get()));
        ItemStack result = craft(helper, List.of("CCC", "NPN"), parts);
        helper.assertTrue(result.is(ModContent.TRANSISTOR.get()) && result.getCount() == 2, "Doped plates gave " + result);
        helper.succeed();
    }

    /** A circuit holds the one before it: two Analog Circuits go into an Electronic Circuit, and it comes out alone. */
    @GameTest(template = "gametest_empty")
    public static void analogCircuitsGoIntoTheElectronicCircuit(GameTestHelper helper) {
        ItemStack tube = craft(helper, List.of("CGC", "SRS", "CCC"), Map.of('C', new ItemStack(ModContent.CONDUCTOR.get()),
                'G', new ItemStack(net.minecraft.world.item.Items.GLASS_PANE), 'S', item("ftbmaterials:steel_rod"),
                'R', new ItemStack(net.minecraft.world.item.Items.REDSTONE)));
        helper.assertTrue(tube.is(ModContent.VACUUM_TUBE.get()) && tube.getCount() == 1, "Tube parts gave " + tube);
        ItemStack circuit = craft(helper, List.of("TAT", "CBC", "TAT"), Map.of('T', new ItemStack(ModContent.TRANSISTOR.get()),
                'A', new ItemStack(ModContent.ANALOG_CIRCUIT.get()), 'C', new ItemStack(ModContent.CAPACITOR.get()),
                'B', new ItemStack(ModContent.CERAMIC_BOARD.get())));
        helper.assertTrue(circuit.is(ModContent.ELECTRONIC_CIRCUIT.get()) && circuit.getCount() == 1, "Circuit parts gave " + circuit);
        helper.succeed();
    }

    /** Stage 7: two copper plates and a tin nugget make four Lead Frames; an Electronic Circuit in glass and quartz a Logic Photomask. */
    @GameTest(template = "gametest_empty")
    public static void leadFramesAndPhotomasksAreCrafted(GameTestHelper helper) {
        ItemStack frames = craft(helper, List.of("PNP"), Map.of('P', item("ftbmaterials:copper_plate"), 'N', item("ftbmaterials:tin_nugget")));
        helper.assertTrue(frames.is(ModContent.LEAD_FRAME.get()) && frames.getCount() == 4, "Copper plates and tin nugget gave " + frames);
        var parts = Map.of('G', new ItemStack(net.minecraft.world.item.Items.GLASS_PANE), 'q', new ItemStack(net.minecraft.world.item.Items.QUARTZ),
                'X', new ItemStack(ModContent.ELECTRONIC_CIRCUIT.get()));
        ItemStack mask = craft(helper, List.of("GqG", "qXq", "GqG"), parts);
        helper.assertTrue(mask.is(ModContent.LOGIC_PHOTOMASK.get()), "Glass, quartz and an Electronic Circuit gave " + mask);
        helper.succeed();
    }

    /**
     * The wafers before the Lithography Stepper have no type; from it on each step is one item with the type as a data
     * component. The tooltip names the type and the step; the creative tab holds each typed wafer once per type.
     */
    @GameTest(template = "gametest_empty")
    public static void wafersShowTheirTypeAndStep(GameTestHelper helper) {
        ItemStack etched = ModContent.ETCHED_WAFER.get().withType("logic");
        helper.assertTrue("logic".equals(etched.get(ModContent.WAFER_TYPE.get())), "The etched wafer has no type");
        TranslatableContents line = tooltip(etched);
        helper.assertTrue(line.getKey().equals("item.fabcore.wafer.typed_step")
                        && line.getArgs()[0] instanceof Component type
                        && type.getContents() instanceof TranslatableContents name && name.getKey().equals("wafer_type.fabcore.logic")
                        && line.getArgs()[1].equals(6) && line.getArgs()[2].equals(WaferItem.STEPS),
                "Tooltip of a logic Etched Wafer: " + line);
        TranslatableContents first = tooltip(new ItemStack(ModContent.SILICON_WAFER.get()));
        helper.assertTrue(first.getKey().equals("item.fabcore.wafer.step") && first.getArgs()[0].equals(1),
                "Tooltip of a Silicon Wafer: " + first);

        CreativeModeTab tab = ModContent.TAB.get();
        var level = helper.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        for (Item item : List.of(ModContent.EXPOSED_WAFER.get(), ModContent.DIE.get())) {
            for (String type : WaferItem.TYPES) {
                helper.assertTrue(tab.getDisplayItems().stream().anyMatch(s -> s.is(item) && type.equals(s.get(ModContent.WAFER_TYPE.get()))),
                        "The tab has no " + type + " " + item);
            }
            helper.assertFalse(tab.getDisplayItems().stream().anyMatch(s -> s.is(item) && s.get(ModContent.WAFER_TYPE.get()) == null),
                    "The tab has an untyped " + item);
        }
        helper.assertTrue(tab.getDisplayItems().stream().anyMatch(s -> s.is(ModContent.SILICON_WAFER.get())), "The tab has no Silicon Wafer");
        helper.succeed();
    }

    private static TranslatableContents tooltip(ItemStack stack) {
        var lines = new ArrayList<Component>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.EMPTY, lines, TooltipFlag.NORMAL);
        return (TranslatableContents) lines.getFirst().getContents();
    }

    private static ItemStack craft(GameTestHelper helper, List<String> rows, Map<Character, ItemStack> parts) {
        var stacks = new ArrayList<ItemStack>();
        for (String row : rows) {
            for (char ch : row.toCharArray()) {
                stacks.add(ch == ' ' ? ItemStack.EMPTY : parts.get(ch).copy());
            }
        }
        var input = CraftingInput.of(rows.getFirst().length(), rows.size(), stacks);
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    /**
     * The chip machines' recipes (Multiblocked2) name a wafer of one type as the ingredient fabcore:wafer, in the NBT
     * form the generator writes. Multiblocked2 decodes the recipes of its recipe types without registry access, so the
     * test does too (NeoForge's neoforge:components failed there and the outputs were lost): the recipe keeps its input
     * and output, the input matches only wafers of that type, and the output is a wafer of it.
     */
    @GameTest(template = "gametest_empty")
    public static void typedWaferIngredientMatchesItsType(GameTestHelper helper) throws Exception {
        CompoundTag nbt = TagParser.parseTag("{duration:200,priority:0,type:\"fabcore:wet_bench\","
                + "inputs:{item:[{content:{type:\"fabcore:wafer\",item:\"fabcore:exposed_wafer\",wafer_type:\"memory\",count:4}}]},"
                + "outputs:{item:[{content:{type:\"fabcore:wafer\",item:\"fabcore:etched_wafer\",wafer_type:\"memory\",count:4}}]}}");
        MBDRecipe recipe = MBDRecipeSerializer.SERIALIZER.codec().codec().parse(NbtOps.INSTANCE, nbt).getOrThrow();
        List<Content> inputs = recipe.inputs.getOrDefault(ItemRecipeCapability.CAP, List.of());
        List<Content> outputs = recipe.outputs.getOrDefault(ItemRecipeCapability.CAP, List.of());
        helper.assertTrue(inputs.size() == 1 && outputs.size() == 1, "input and output decoded: " + inputs + " " + outputs);
        SizedIngredient in = (SizedIngredient) inputs.get(0).content;
        var exposed = ModContent.EXPOSED_WAFER.get();
        helper.assertTrue(in.count() == 4, "count " + in.count());
        helper.assertTrue(in.ingredient().test(exposed.withType("memory")), "a Memory wafer matches");
        helper.assertFalse(in.ingredient().test(exposed.withType("logic")), "a Logic wafer does not match");
        helper.assertFalse(in.ingredient().test(new ItemStack(exposed)), "a wafer without type does not match");
        ItemStack[] made = ((SizedIngredient) outputs.get(0).content).getItems();
        helper.assertTrue(made.length == 1 && made[0].is(ModContent.ETCHED_WAFER.get()) && made[0].getCount() == 4
                && "memory".equals(made[0].get(ModContent.WAFER_TYPE.get())), "the output is 4 Memory Etched Wafers: " + List.of(made));
        helper.succeed();
    }
}

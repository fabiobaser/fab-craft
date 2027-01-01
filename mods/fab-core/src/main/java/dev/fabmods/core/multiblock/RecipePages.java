package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.FillDirection;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ProgressBar;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.ScrollDataSource;
import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;
import com.lowdragmc.lowdraglib2.math.Size;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.api.recipe.event.RecipeUIEvent;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.definition.MBDMachineDefinition;
import dev.fabmods.core.compat.create.RotationWords;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The page of a machine recipe in EMI and JEI, in the look of the machine screens ({@link MachineScreens}): fuel and energy, the
 * inputs, the ring with the time, the outputs, and the pipes between them ({@link MachineProcess}). It is made from the
 * recipe itself, so it shows everything a recipe takes and gives, whatever the UI of the recipe type has slots for. What is not
 * an item or a liquid is there in words: the power and the rotation.
 * <p>
 * The recipe types of fuels get a page too: the fuel, and how long it burns.
 * <p>
 * MBD2 always makes a page 176 wide. {@code mixin/mbd2} asks {@link #width} and {@link #height} instead, for JEI {@link #largest}.
 */
public final class RecipePages {
    /** The width of a page with little on it, as EMI's own. */
    private static final int MIN_WIDTH = 170;
    private static final int PADDING = 6;
    private static final int PADDING_TOP = 4;
    private static final int PADDING_BOTTOM = 4;
    private static final int GAP = 5;
    private static final int FOOTER = 15;
    /** A tank, and the words about the power under it. */
    private static final int TANK_AND_WORDS = 67;
    /** The ring with its bezel, and a bit of pipe on each side. */
    private static final int RING = 70;

    /** What a recipe shows in the zones for inputs or outputs. */
    private record Side(List<Content> items, Map<MachineProcess.Kind, List<Tank>> tanks) {
        int width() {
            int width = items.isEmpty() ? 0 : itemColumns(items.size()) * 18;
            for (List<Tank> list : tanks.values()) {
                width += (width > 0 ? 4 : 0) + list.size() * 18 + (list.size() - 1) * 3;
            }
            return width;
        }

        int kinds() {
            return (items.isEmpty() ? 0 : 1) + tanks.size();
        }
    }

    private record Tank(RecipeCapability<?> capability, Content content) {
    }

    private RecipePages() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(RecipeUIEvent.class, event -> {
            if (covers(event.getRecipeType()) && FMLEnvironment.dist.isClient()) {
                event.ui = create(event.getRecipe(), ClientRecipes.manager());
            }
        });
    }

    /** Only the client has a recipe manager without a server. */
    private static final class ClientRecipes {
        static RecipeManager manager() {
            return Minecraft.getInstance().getConnection().getRecipeManager();
        }
    }

    public static boolean covers(MBDRecipeType type) {
        return type.getRegistryName() != null && MachineNamespaces.covers(type.getRegistryName());
    }

    // ---------------------------------------------------------------- size

    public static int width(MBDRecipe recipe) {
        if (isFuel(recipe.recipeType)) {
            return MIN_WIDTH;
        }
        Side in = side(recipe.inputs);
        Side out = side(recipe.outputs);
        int width = 2 * PADDING + RING + in.width() + GAP + out.width() + GAP;
        if (recipe.recipeType.isRequireFuelForWorking()) {
            width += 18 + GAP;
        }
        if (hasEnergy(recipe)) {
            width += 11 + GAP;
        }
        return Math.max(MIN_WIDTH, width);
    }

    public static int height(MBDRecipe recipe) {
        Side out = side(recipe.outputs);
        int lines = Math.max(1, Math.max(inputKinds(recipe), out.kinds() - 1));
        int body = MachineProcess.LINES_Y + lines * MachineProcess.LINE_STEP - 2;
        if (words(recipe).isEmpty()) {
            return PADDING_TOP + body + PADDING_BOTTOM;
        }
        return PADDING_TOP + PADDING_BOTTOM + (wordsInCorner(recipe) ? Math.max(body, TANK_AND_WORDS) : body + FOOTER);
    }

    /** The size that holds the page of every recipe of a type, for JEI. */
    public static Size largest(MBDRecipeType type) {
        return largest(type, ClientRecipes.manager());
    }

    public static Size largest(MBDRecipeType type, RecipeManager recipes) {
        int width = MIN_WIDTH;
        int height = 0;
        for (RecipeHolder<MBDRecipe> holder : recipes.getAllRecipesFor(type)) {
            width = Math.max(width, width(holder.value()));
            height = Math.max(height, height(holder.value()));
        }
        return Size.of(width, height);
    }

    /** The corner under the outputs is free for the words about the power, unless pipes run there; then they get a row. */
    private static boolean wordsInCorner(MBDRecipe recipe) {
        return side(recipe.outputs).kinds() <= 1;
    }

    private static int inputKinds(MBDRecipe recipe) {
        return side(recipe.inputs).kinds() + (recipe.recipeType.isRequireFuelForWorking() ? 1 : 0);
    }

    // ---------------------------------------------------------------- the page

    /** {@code recipes}: where the fuels of the recipe's type are. */
    public static UI create(MBDRecipe recipe, RecipeManager recipes) {
        MBDRecipeType type = recipe.recipeType;
        boolean burns = type.isRequireFuelForWorking();
        boolean isFuel = isFuel(type);
        UIElement root = MachineScreens.element("fab-machine");
        root.addClass("fab-recipe");
        root.lss("width", String.valueOf(width(recipe)), StyleOrigin.INLINE);
        root.lss("height", String.valueOf(height(recipe)), StyleOrigin.INLINE);

        UIElement center = MachineScreens.element("fab-progress");
        center.addClass("fab-ring-text");
        for (Component line : time(recipe)) {
            center.addChild(new Label().setText(line).addClass("fab-progress-text"));
        }
        center.style(s -> s.tooltips(timeHint(recipe)));
        MachineProcess process = new MachineProcess(recipe, burns, center);

        UIElement resources = MachineScreens.element("fab-resources");
        if (burns) {
            UIElement fuel = flame();
            ItemSlot slot = fuelSlot(type, recipe, recipes);
            fuel.addChild(slot);
            resources.addChild(fuel);
            process.input(slot, MachineProcess.Kind.FUEL);
        }
        if (hasEnergy(recipe)) {
            ProgressBar bar = MachineScreens.bar("fab-bar");
            bar.addClass("fab-energy");
            bar.setProgress(1);
            bar.progressBarStyle(s -> s.fillDirection(FillDirection.DOWN_TO_UP));
            bar.style(s -> s.tooltips(energyHint(recipe)));
            resources.addChild(bar);
        }

        UIElement body = MachineScreens.element("fab-body");
        body.lss("min-height", "0", StyleOrigin.INLINE);
        body.addChild(process); // first, so the slots and tanks lie over its pipes
        if (!resources.getChildren().isEmpty()) {
            body.addChild(resources);
        }
        UIElement inputs = zone(side(recipe.inputs), IO.IN, process, isFuel ? MachineProcess.Kind.FUEL : MachineProcess.Kind.ITEM);
        if (isFuel) {
            UIElement flame = flame();
            flame.addChild(inputs);
            inputs = flame;
        }
        body.addChildren(inputs, center);
        if (!recipe.outputs.isEmpty()) {
            body.addChild(zone(side(recipe.outputs), IO.OUT, process, MachineProcess.Kind.ITEM));
        }
        root.addChild(body);
        List<Words> words = words(recipe);
        if (!words.isEmpty()) {
            UIElement info = MachineScreens.element("fab-info");
            info.addClass(wordsInCorner(recipe) ? "fab-corner" : "fab-row");
            for (Words w : words) {
                Label chip = new Label();
                chip.setText(w.text()).addClass("fab-chip");
                chip.style(style -> style.tooltips(w.hint()));
                info.addChild(chip);
            }
            root.addChild(info);
        }
        List<Stylesheet> sheets = new ArrayList<>();
        Stylesheet look = StylesheetManager.INSTANCE.getStylesheet(MachineScreens.STYLESHEET);
        if (look != null) {
            sheets.add(look);
        }
        return UI.of(root, sheets);
    }

    /** {@code itemKind}: the colour of the items' pipe. */
    private static UIElement zone(Side side, IO io, MachineProcess process, MachineProcess.Kind itemKind) {
        UIElement zone = MachineScreens.element(io == IO.IN ? "fab-inputs" : "fab-outputs");
        if (!side.items().isEmpty()) {
            UIElement items = MachineScreens.element("fab-items");
            for (Content content : side.items()) {
                UIElement slot = bound(ItemRecipeCapability.CAP, content, io);
                MachineScreens.unstyle(slot, "background");
                if (content.chance < 1) {
                    slot.addChild(new Label().setText(content.chance <= 0 ? Component.translatable("fabcore.recipe.kept")
                            : Component.literal(percent(content.chance))).addClass("fab-chance"));
                }
                items.addChild(slot);
            }
            MachineScreens.columns(items, side.items().size());
            zone.addChild(items);
            pipe(process, io, items, itemKind);
        }
        side.tanks().forEach((kind, list) -> {
            UIElement tanks = MachineScreens.element("fab-tanks");
            for (Tank tank : list) {
                UIElement slot = bound(tank.capability(), tank.content(), io);
                MachineScreens.restyleTank(slot, kind);
                tanks.addChild(slot);
                pipe(process, io, slot, kind);
            }
            zone.addChild(tanks);
        });
        return zone;
    }

    private static void pipe(MachineProcess process, IO io, UIElement vessel, MachineProcess.Kind kind) {
        if (io == IO.IN) {
            process.input(vessel, kind);
        } else {
            process.output(vessel, kind);
        }
    }

    /** MBD2's slot for a content, which EMI knows as an ingredient, with MBD2's words about its chance as the tooltip. */
    private static UIElement bound(RecipeCapability<?> capability, Content content, IO io) {
        UIElement slot = capability.createXEITemplate();
        capability.bindXEIWidget(slot, content, io);
        List<Component> tooltips = new ArrayList<>();
        content.appendTooltip(tooltips);
        if (!tooltips.isEmpty()) {
            slot.style(s -> s.tooltips(tooltips.toArray(Component[]::new)));
        }
        return slot;
    }

    private static UIElement flame() {
        UIElement fuel = MachineScreens.element("fab-fuel");
        ProgressBar flame = MachineScreens.bar("fab-flame");
        flame.setProgress(1);
        fuel.addChild(flame);
        return fuel;
    }

    /** The lines in the ring. */
    private static List<Component> time(MBDRecipe recipe) {
        return strokes(recipe) ? List.of(Component.literal(number(recipe.duration)), Component.translatable("fabcore.recipe.strokes"))
                : List.of(Component.translatable("fabcore.machine.time", seconds(recipe.duration)));
    }

    private static Component timeHint(MBDRecipe recipe) {
        if (isFuel(recipe.recipeType)) {
            return Component.translatable("fabcore.recipe.burns", seconds(recipe.duration));
        }
        return strokes(recipe) ? Component.translatable("fabcore.recipe.strokes.hint", recipe.duration)
                : Component.translatable("fabcore.recipe.time", seconds(recipe.duration));
    }

    /** Whether the recipes count strokes instead of ticks (the Stamp Mill). */
    private static boolean strokes(MBDRecipe recipe) {
        for (MBDMachineDefinition machine : MBDRegistries.MACHINE_DEFINITIONS) {
            if (RepeatedColumns.countsStrokes(machine.id()) && machine.runsRecipeType(recipe.recipeType)) {
                return true;
            }
        }
        return false;
    }

    /** Something a recipe needs or makes besides items, fluids and chemicals, in short, and as a tooltip. */
    public record Words(Component text, Component hint) {
    }

    public static List<Words> words(MBDRecipe recipe) {
        List<Words> words = new ArrayList<>();
        if (!isFuel(recipe.recipeType)) {
            words(recipe, recipe.inputs, words, "fabcore.recipe.uses");
            words(recipe, recipe.outputs, words, "fabcore.recipe.makes");
            recipe.conditions.forEach(c -> words.add(new Words(c.getTooltips(), c.getTooltips())));
        }
        return words;
    }

    private static void words(MBDRecipe recipe, Map<RecipeCapability<?>, List<Content>> contents, List<Words> words, String hint) {
        contents.forEach((capability, list) -> {
            for (Content content : list) {
                if (capability == ForgeEnergyRecipeCapability.CAP) {
                    int energy = ForgeEnergyRecipeCapability.CAP.of(content.content);
                    Component text = Component.translatable(
                            content.perTick ? "fabcore.recipe.energy_per_tick" : "fabcore.recipe.energy", number(energy));
                    words.add(new Words(text, Component.translatable(hint, text).append("\n").append(energyHint(recipe))));
                } else if (MachineProcess.Kind.of(capability.name) == MachineProcess.Kind.OTHER) {
                    words.add(ModList.get().isLoaded("create") && capability.name.equals("create_rotation")
                            ? RotationWords.of(content) : other(capability, content));
                }
            }
        });
    }

    private static <T> Words other(RecipeCapability<T> capability, Content content) {
        Component text = capability.getLeftErrorInfo(List.of(capability.of(content.content)));
        return new Words(text, text);
    }

    private static Component energyHint(MBDRecipe recipe) {
        long energy = 0;
        for (var contents : List.of(recipe.inputs, recipe.outputs)) {
            for (Content content : contents.getOrDefault(ForgeEnergyRecipeCapability.CAP, List.of())) {
                energy += (long) ForgeEnergyRecipeCapability.CAP.of(content.content) * (content.perTick ? recipe.duration : 1);
            }
        }
        return Component.translatable("fabcore.recipe.energy_total", number(energy));
    }

    private static boolean hasEnergy(MBDRecipe recipe) {
        return recipe.inputs.containsKey(ForgeEnergyRecipeCapability.CAP)
                || recipe.outputs.containsKey(ForgeEnergyRecipeCapability.CAP);
    }

    // ---------------------------------------------------------------- fuel

    /** A fuel of a recipe type: the item, and how long one of it burns in ticks. */
    public record Fuel(ItemStack stack, int ticks) {
    }

    /** Whether machines burn what the recipes of this type take. */
    public static boolean isFuel(MBDRecipeType type) {
        return !machinesBurning(type).isEmpty();
    }

    /** The machines that burn the fuels of this type. */
    public static List<MBDMachineDefinition> machinesBurning(MBDRecipeType fuel) {
        List<MBDMachineDefinition> machines = new ArrayList<>();
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (type.isRequireFuelForWorking() && type.getFuelRecipeConfig().getFuelRecipeTypes().contains(fuel.getRegistryName())) {
                for (MBDMachineDefinition machine : MBDRegistries.MACHINE_DEFINITIONS) {
                    if (machine.runsRecipeType(type) && machine.item() != null && !machines.contains(machine)) {
                        machines.add(machine);
                    }
                }
            }
        }
        return machines;
    }

    /** Every item the machines of this recipe type burn. */
    public static List<Fuel> fuels(MBDRecipeType type, RecipeManager recipes) {
        List<Fuel> fuels = new ArrayList<>();
        for (ResourceLocation id : type.getFuelRecipeConfig().getFuelRecipeTypes()) {
            if (!(BuiltInRegistries.RECIPE_TYPE.get(id) instanceof MBDRecipeType fuelType)) {
                continue;
            }
            for (RecipeHolder<MBDRecipe> holder : recipes.getAllRecipesFor(fuelType)) {
                for (Content content : holder.value().inputs.getOrDefault(ItemRecipeCapability.CAP, List.of())) {
                    for (ItemStack stack : ItemRecipeCapability.CAP.of(content.content).getItems()) {
                        fuels.add(new Fuel(stack, holder.value().duration));
                    }
                }
            }
        }
        return fuels;
    }

    /**
     * Goes through all fuels. EMI shows it, but it is no ingredient of the recipe, or every recipe of a kiln would be a
     * use of charcoal; the page of the fuel says which machines burn it.
     */
    private static ItemSlot fuelSlot(MBDRecipeType type, MBDRecipe recipe, RecipeManager recipes) {
        List<Fuel> fuels = fuels(type, recipes);
        ItemSlot slot = new ItemSlot();
        slot.addClass("fab-fuel-slot");
        MachineScreens.unstyle(slot, "background");
        if (fuels.isEmpty()) {
            return slot;
        }
        ItemStack[] stacks = fuels.stream().map(Fuel::stack).toArray(ItemStack[]::new);
        if (stacks.length == 1) {
            slot.setItem(stacks[0]);
        } else {
            slot.bindDataSource(ScrollDataSource.of(Arrays.asList(stacks)));
        }
        slot.xeiRecipeSlot(IngredientIO.NONE, 1, 1, () -> Arrays.stream(stacks));
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("fabcore.recipe.fuel"));
        for (Fuel fuel : fuels) {
            tooltip.add(Component.translatable("fabcore.recipe.fuel.burns", fuel.stack().getHoverName(), seconds(fuel.ticks())));
        }
        slot.style(s -> s.tooltips(tooltip.toArray(Component[]::new)));
        return slot;
    }

    // ---------------------------------------------------------------- helpers

    private static Side side(Map<RecipeCapability<?>, List<Content>> contents) {
        List<Content> items = new ArrayList<>();
        Map<MachineProcess.Kind, List<Tank>> tanks = new EnumMap<>(MachineProcess.Kind.class); // fluids, then chemicals
        contents.forEach((capability, list) -> {
            MachineProcess.Kind kind = MachineProcess.Kind.of(capability.name);
            if (capability == ItemRecipeCapability.CAP) {
                items.addAll(list);
            } else if (kind == MachineProcess.Kind.FLUID || kind == MachineProcess.Kind.CHEMICAL) {
                list.forEach(c -> tanks.computeIfAbsent(kind, k -> new ArrayList<>()).add(new Tank(capability, c)));
            }
        });
        return new Side(items, tanks);
    }

    private static int itemColumns(int slots) {
        return slots <= 2 ? slots : slots <= 4 ? 2 : 3;
    }

    private static String seconds(int ticks) {
        return ticks % 20 == 0 ? number(ticks / 20) : String.format(Locale.ROOT, "%.1f", ticks / 20f);
    }

    private static String percent(float chance) {
        return Math.round(chance * 100) + "%";
    }

    private static String number(long number) {
        return String.format(Locale.ROOT, "%,d", number);
    }
}

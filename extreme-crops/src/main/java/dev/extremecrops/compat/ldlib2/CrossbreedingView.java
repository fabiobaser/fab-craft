package dev.extremecrops.compat.ldlib2;

import com.lowdragmc.lowdraglib2.LDLib2;
import com.lowdragmc.lowdraglib2.editor.resource.FilePath;
import com.lowdragmc.lowdraglib2.editor.resource.UIResource;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UITemplate;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import com.mojang.brigadier.context.CommandContext;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.breeding.CrossbreedingRecipe;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.crop.SeedItem;
import dev.extremecrops.genetics.AllelePair;
import dev.extremecrops.genetics.Climate;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.genetics.GenomeText;
import dev.extremecrops.genetics.NumericGene;
import dev.extremecrops.genetics.Trait;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.w3c.dom.Document;

/**
 * EXPERIMENT: the Crossbreeding view of EMI, built with the UI of LDLib2 to compare both. The client command
 * {@code /ecropsui crossbreeding <recipe>} opens it, for example {@code extremecrops:ferrowheat}. The layout is the XML
 * file {@code assets/extremecrops/ui/crossbreeding.xml}; this class only fills in the data.
 */
public final class CrossbreedingView {
    /** The layout, which the LDLib2 editor can open. */
    static final ResourceLocation LAYOUT = ExtremeCrops.id("ui/crossbreeding.xml");

    /** The file name of the UI template, made from the layout, that the editor can edit visually. */
    static final String TEMPLATE = "extremecrops_crossbreeding.ui.nbt";

    private static final int GOOD = 0x2E6B2A;

    /** A command closes the chat screen after it ran, so the view opens on the next tick. */
    private static Screen pending;

    private CrossbreedingView() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CrossbreedingView::registerCommand);
        NeoForge.EVENT_BUS.addListener(CrossbreedingView::openPending);
        SetupScene.register();
    }

    private static void registerCommand(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ecropsui")
                .then(Commands.literal("crossbreeding")
                        .then(Commands.argument("recipe", ResourceLocationArgument.id())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                                        recipes().listElementIds().map(ResourceKey::location), builder))
                                .executes(CrossbreedingView::open))));
    }

    private static void openPending(ClientTickEvent.Post event) {
        if (pending != null) {
            Minecraft.getInstance().setScreen(pending);
            pending = null;
        }
    }

    private static HolderLookup.RegistryLookup<CrossbreedingRecipe> recipes() {
        return registries().lookupOrThrow(CrossbreedingRecipe.REGISTRY);
    }

    private static RegistryAccess registries() {
        return Minecraft.getInstance().level.registryAccess();
    }

    private static int open(CommandContext<CommandSourceStack> context) {
        ResourceLocation id = ResourceLocationArgument.getId(context, "recipe");
        Optional<CrossbreedingRecipe> recipe =
                recipes().get(ResourceKey.create(CrossbreedingRecipe.REGISTRY, id)).map(Holder::value);
        HolderLookup.RegistryLookup<Crop> crops = registries().lookupOrThrow(Crop.REGISTRY);
        if (recipe.isEmpty() || recipe.get().parents().stream().anyMatch(key -> crops.get(key).isEmpty())
                || crops.get(recipe.get().result()).isEmpty()) {
            context.getSource().sendFailure(Component.literal("No crossbreeding recipe " + id));
            return 0;
        }
        UI ui = template().map(UITemplate::createUI).orElse(null);
        if (ui == null) {
            Document layout = layout();
            if (layout == null) {
                context.getSource().sendFailure(Component.literal("The layout " + LAYOUT + " could not be read"));
                return 0;
            }
            ui = UI.of(layout);
        }
        fill(ui, recipe.get(), crops);
        pending = new ModularUIScreen(
                ModularUI.of(ui), Component.translatable("emi.category.extremecrops.crossbreeding"));
        return 1;
    }

    /**
     * The UI template {@value #TEMPLATE} from the global UI folder of the LDLib2 editor, if there is one. Unlike the XML,
     * the editor edits a template with its hierarchy and inspector. It takes precedence over the XML.
     */
    static Optional<UITemplate> template() {
        File file = templateFile();
        if (!file.isFile()) {
            return Optional.empty();
        }
        return Optional.ofNullable(UIResource.INSTANCE.getResourceInstance().getResource(new FilePath(file)));
    }

    /** Where the editor keeps global UI templates. */
    static File templateFile() {
        return new File(LDLib2.getAssetsDir(), "ldlib2/resources/global/" + TEMPLATE);
    }

    /**
     * The layout from the folder of the LDLib2 editor if it has a copy, so that changes there show at once. Otherwise
     * the one in the mod.
     */
    static Document layout() {
        File file = new File(LDLib2.getAssetsDir(), LAYOUT.getNamespace() + "/" + LAYOUT.getPath());
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                Document document = XmlUtils.loadXml(in);
                if (document != null) {
                    return document;
                }
            } catch (IOException e) {
                ExtremeCrops.LOGGER.warn("Could not read {}", file, e);
            }
        }
        return XmlUtils.loadXml(LAYOUT);
    }

    /** Puts the crops, texts and genome into the elements that the layout marks with classes. */
    private static void fill(UI ui, CrossbreedingRecipe recipe, HolderLookup.RegistryLookup<Crop> crops) {
        Holder.Reference<Crop> result = crops.getOrThrow(recipe.result());
        item(ui, "parent-a", SeedItem.of(recipe.parents().get(0)));
        item(ui, "parent-b", SeedItem.of(recipe.parents().get(1)));
        item(ui, "child", SeedItem.of(result.key()));
        item(ui, "soil", soil(result.value()));
        ui.select(".soil", ItemSlot.class).forEach(slot ->
                slot.style(style -> style.appendTooltips(Component.translatable("emi.extremecrops.soil"))));
        Component any = Component.translatable("emi.extremecrops.any");
        ui.select(".subsoil", ItemSlot.class).forEach(slot ->
                slot.style(style -> style.tooltips(Component.translatable("emi.extremecrops.subsoil", any))));

        text(ui, "chance", Component.translatable(
                "emi.extremecrops.crossbreeding.chance",
                Component.literal(percent(recipe.chance()) + "%").withColor(GOOD)));
        text(ui, "biome", Component.translatable("emi.extremecrops.biome", any));
        List<Component> requirements = GenomeText.lines(recipe.requires());
        ui.select(".requirements").forEach(container -> {
            List.copyOf(container.getChildren()).forEach(container::removeChild);
            container.setDisplay(!requirements.isEmpty());
            if (!requirements.isEmpty()) {
                container.addChild(label(Component.translatable("emi.extremecrops.crossbreeding.requires")));
                requirements.forEach(line -> container.addChild(label(Component.literal(" ").append(line))));
            }
        });

        Genome genome = result.value().genome();
        gene(ui, "growth", genome.growth());
        gene(ui, "yield", genome.yield());
        gene(ui, "fertility", genome.fertility());
        gene(ui, "resilience", genome.resilience());
        text(ui, "climate-value", Component.literal(" ").append(Climate.express(genome.climate()).displayName()));
        text(ui, "trait-value", Component.literal(" ").append(Trait.express(genome.trait()).displayName()));
    }

    private static void gene(UI ui, String gene, AllelePair<Integer> alleles) {
        text(ui, gene + "-value", Component.literal("" + NumericGene.express(alleles)));
        text(ui, gene + "-alleles", Component.literal("[" + alleles.first() + "|" + alleles.second() + "]"));
    }

    private static void item(UI ui, String marker, ItemStack stack) {
        ui.select("." + marker, ItemSlot.class).forEach(slot -> slot.setItem(stack));
    }

    private static void text(UI ui, String marker, Component text) {
        ui.select("." + marker, Label.class).forEach(label -> label.setText(text));
    }

    /** Styled by the rule for {@code label} in the layout. */
    private static Label label(Component text) {
        Label label = new Label();
        label.setText(text);
        return label;
    }

    /** The first block of the soil that has an item. */
    private static ItemStack soil(Crop crop) {
        return crop.soil().stream()
                .map(block -> new ItemStack(block.value().asItem()))
                .filter(stack -> !stack.is(Items.AIR))
                .findFirst()
                .orElse(ItemStack.EMPTY);
    }

    /** For example "15" or "0.5". */
    private static String percent(float chance) {
        return new BigDecimal(Float.toString(chance))
                .movePointRight(2)
                .round(new MathContext(3))
                .stripTrailingZeros()
                .toPlainString();
    }
}

package dev.fabmods.crops.client;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.cabinet.SeedCabinetMenu;
import dev.fabmods.crops.cabinet.SeedCabinetPayloads;
import dev.fabmods.crops.cabinet.SeedStorage;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.GenomeText;
import dev.fabmods.crops.genetics.NumericGene;
import dev.fabmods.crops.genetics.Trait;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The screen of the Seed Cabinet, in the look of the Crop Analyzer. On the left the families, with the crops of the open
 * one; on the right one line per genome, sorted by a column. Below, seeds go in and out. In creative mode, the Cheat
 * button swaps the table for an editor of a genome of any crop, and Extract for Give.
 */
public class SeedCabinetScreen extends AbstractContainerScreen<SeedCabinetMenu> {
    private static final int CASE = 0xFFCF7A56;
    private static final int CASE_LIGHT = 0xFFEBA583;
    private static final int CASE_DARK = 0xFF8F4A33;
    private static final int CASE_BORDER = 0xFF3A170C;
    private static final int SCREEN = 0xFF12241D;
    private static final int SCREEN_SHADOW = 0xFF0A1511;
    private static final int LINE = 0xFF2F5A48;
    private static final int TRACK = 0xFF1A3329;
    private static final int SLOT = 0xFFA4553A;
    private static final int SLOT_SHADOW = 0xFF54271A;
    private static final int SLOT_LIGHT = 0xFFE69A78;
    private static final int SECOND_ROW = 0x1A8FF09A;
    private static final int HOVERED_ROW = 0x408FF09A;
    private static final int SELECTED_ROW = 0xFF2F5A48;
    private static final int COLD = 0xFF7FB8E8;
    private static final int HOT = 0xFFD98A4B;
    private static final int TRAIT = 0xFFC9B458;

    private static final int TOP_PANELS = 18;
    private static final int BOTTOM_PANELS = 143;
    private static final int NAV_LEFT = 5;
    private static final int NAV_RIGHT = 75;
    private static final int NAV_TOP = 31;
    private static final int NAV_HEIGHT = 10;
    private static final int NAV_ROWS = 11;
    private static final int TABLE_LEFT = 77;
    private static final int TABLE_RIGHT = 243;
    private static final int HEADER_TOP = 31;
    private static final int ROWS_LEFT = 79;
    private static final int ROWS_RIGHT = 236;
    private static final int ROWS_TOP = 42;
    private static final int ROW_HEIGHT = 9;
    private static final int ROWS = 11;
    private static final int SCROLL_BAR_LEFT = 238;

    private static final int DEPOSIT_LABEL_TOP = 144;
    private static final int EXTRACT_LABEL_TOP = 172;
    private static final int EXTRACT_SLOT_LEFT = 8;
    private static final int EXTRACT_SLOT_TOP = 180;
    private static final int AMOUNT_LEFT = 42;
    private static final int AMOUNT_TOP = 180;
    private static final int AMOUNT_WIDTH = 24;

    private static final int CHEAT_LEFT = 112;
    private static final int GENE_LABEL_LEFT = 81;
    private static final int GENE_HEADER_TOP = 32;
    private static final int GENE_TOP = 43;
    private static final int GENE_STEP = 13;
    private static final int[] ALLELE_LEFT = {134, 178};
    private static final int ALLELE_WIDTH = 33;
    private static final int EXPRESSED_CENTER = 230;
    private static final String[] NUMERIC_GENES = {"growth", "yield", "fertility", "resilience"};

    private static final int SEARCH_LEFT = 144;
    private static final int SEARCH_TOP = 4;
    private static final int SEARCH_RIGHT = 243;

    /** A column of the table, which the table can be sorted by. */
    private enum Column {
        AMOUNT("amount", 88, 110, Align.RIGHT, 109),
        GROWTH("growth", 110, 124, Align.CENTER, 117),
        YIELD("yield", 124, 138, Align.CENTER, 131),
        FERTILITY("fertility", 138, 152, Align.CENTER, 145),
        RESILIENCE("resilience", 152, 166, Align.CENTER, 159),
        CLIMATE("climate", 166, 193, Align.LEFT, 168),
        TRAIT("trait", 193, 236, Align.LEFT, 196);

        final String id;
        final int left;
        final int right;
        final Align align;
        /** The left edge, the center or the right edge of the text. */
        final int anchor;

        Column(String id, int left, int right, Align align, int anchor) {
            this.id = id;
            this.left = left;
            this.right = right;
            this.align = align;
            this.anchor = anchor;
        }
    }

    private enum Align { LEFT, CENTER, RIGHT }

    /** One kind of seed in the cabinet. */
    private record Row(
            ItemStack seed, long count, Optional<Holder.Reference<Crop>> crop, Optional<Genome> genome, String name) {
        int value(Column column) {
            if (genome.isEmpty()) {
                return 0;
            }
            Genome g = genome.get();
            return switch (column) {
                case AMOUNT -> 0;
                case GROWTH -> NumericGene.express(g.growth());
                case YIELD -> NumericGene.express(g.yield());
                case FERTILITY -> NumericGene.express(g.fertility());
                case RESILIENCE -> NumericGene.express(g.resilience());
                case CLIMATE -> Climate.express(g.climate()).ordinal();
                case TRAIT -> Trait.express(g.trait()).ordinal();
            };
        }

        Optional<ResourceKey<Crop>> cropKey() {
            return crop.map(Holder.Reference::key);
        }
    }

    /** A line of the list on the left: "All seeds", a family, or a crop of the open one. */
    private record NavLine(
            Component label,
            long count,
            boolean group,
            boolean open,
            @Nullable TagKey<Crop> family,
            @Nullable ResourceKey<Crop> crop,
            boolean selected) {}

    private List<CropFamily> families = List.of();
    private List<Row> allRows = List.of();
    private List<Row> rows = List.of();
    private List<NavLine> nav = List.of();
    private int shownVersion = -1;

    /** The open family; null is "All seeds". */
    private @Nullable TagKey<Crop> openFamily;
    private @Nullable ResourceKey<Crop> selectedCrop;
    private @Nullable ItemStack selectedSeed;
    private Column sortColumn = Column.YIELD;
    private boolean descending = true;
    private int amount = 64;
    private int rowScroll;
    private int navScroll;

    /** Cheat mode, only in creative mode: the crop and the genome of the seeds to give. */
    private boolean cheating;
    private @Nullable ResourceKey<Crop> cheatCrop;
    private final int[][] cheatAlleles = new int[NUMERIC_GENES.length][2];
    private final Climate[] cheatClimate = {Climate.TEMPERATE, Climate.TEMPERATE};
    private final Trait[] cheatTrait = {Trait.NONE, Trait.NONE};
    private boolean bothAlleles = true;
    private int cheatAmount = 64;
    private final List<AbstractWidget> extractWidgets = new ArrayList<>();
    private final List<AbstractWidget> cheatWidgets = new ArrayList<>();
    private final CabinetButton[][] cyclers = new CabinetButton[2][2];
    private @Nullable CabinetButton cheatButton;
    private CabinetButton bothButton;
    private CabinetButton giveButton;

    private EditBox search;
    private CabinetButton extractButton;
    private boolean rendersOwnTooltip;

    public SeedCabinetScreen(SeedCabinetMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = SeedCabinetMenu.WIDTH;
        imageHeight = SeedCabinetMenu.HEIGHT;
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelX = SeedCabinetMenu.INVENTORY_LEFT - 1;
        inventoryLabelY = DEPOSIT_LABEL_TOP;
    }

    @Override
    protected void init() {
        super.init();
        families = CropFamily.all(registries());
        search = new EditBox(font, leftPos + SEARCH_LEFT + 3, topPos + SEARCH_TOP + 3, SEARCH_RIGHT - SEARCH_LEFT - 5, 9,
                label("search"));
        search.setBordered(false);
        search.setMaxLength(50);
        search.setTextColor(AnalyzerText.BRIGHT);
        search.setHint(label("search").withColor(AnalyzerText.DIM));
        search.setResponder(text -> rebuild());
        addRenderableWidget(search);

        addRenderableWidget(button(29, 153, 50, 14, label("deposit_all"), CabinetButton.Look.CASE,
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SeedCabinetMenu.DEPOSIT_ALL)));
        extractWidgets.clear();
        cheatWidgets.clear();
        extractWidgets.add(addRenderableWidget(button(29, 180, 12, 12, Component.literal("-"),
                CabinetButton.Look.SCREEN, () -> setAmount(amount() - (hasShiftDown() ? 16 : 1)))));
        extractWidgets.add(addRenderableWidget(button(67, 180, 12, 12, Component.literal("+"),
                CabinetButton.Look.SCREEN, () -> setAmount(amount() + (hasShiftDown() ? 16 : 1)))));
        extractWidgets.add(addRenderableWidget(button(29, 194, 15, 11, Component.literal("1"),
                CabinetButton.Look.SCREEN, () -> setAmount(1))));
        extractWidgets.add(addRenderableWidget(button(45, 194, 15, 11, Component.literal("64"),
                CabinetButton.Look.SCREEN, () -> setAmount(64))));
        extractWidgets.add(addRenderableWidget(button(61, 194, 18, 11, label("all"),
                CabinetButton.Look.SCREEN, () -> setAmount(Integer.MAX_VALUE))));
        extractButton = addRenderableWidget(button(8, 208, 71, 14, Component.empty(), CabinetButton.Look.CASE,
                () -> extract(amount())));
        extractWidgets.add(extractButton);
        initCheat();
        rebuild();
    }

    private boolean creative() {
        return minecraft.player != null && minecraft.player.isCreative();
    }

    private void initCheat() {
        cheatButton = null;
        if (!creative()) {
            cheating = false;
            return;
        }
        cheatButton = addRenderableWidget(button(CHEAT_LEFT, SEARCH_TOP, 30, 12, label("cheat"),
                CabinetButton.Look.CASE, () -> setCheating(!cheating)));
        cheatButton.setTooltip(Tooltip.create(label("cheat.tooltip")));
        cheatWidgets.add(addRenderableWidget(button(29, 180, 12, 12, Component.literal("-"),
                CabinetButton.Look.SCREEN, () -> setCheatAmount(cheatAmount - (hasShiftDown() ? 16 : 1)))));
        cheatWidgets.add(addRenderableWidget(button(67, 180, 12, 12, Component.literal("+"),
                CabinetButton.Look.SCREEN, () -> setCheatAmount(cheatAmount + (hasShiftDown() ? 16 : 1)))));
        cheatWidgets.add(addRenderableWidget(button(29, 194, 15, 11, Component.literal("1"),
                CabinetButton.Look.SCREEN, () -> setCheatAmount(1))));
        cheatWidgets.add(addRenderableWidget(button(45, 194, 15, 11, Component.literal("16"),
                CabinetButton.Look.SCREEN, () -> setCheatAmount(16))));
        cheatWidgets.add(addRenderableWidget(button(61, 194, 18, 11, Component.literal("64"),
                CabinetButton.Look.SCREEN, () -> setCheatAmount(64))));
        giveButton = addRenderableWidget(button(8, 208, 71, 14, Component.empty(), CabinetButton.Look.CASE,
                this::give));
        cheatWidgets.add(giveButton);
        CabinetButton reset = addRenderableWidget(button(198, TOP_PANELS + 2, 41, 11, label("cheat.reset"),
                CabinetButton.Look.CASE, () -> resetGenome()));
        reset.setTooltip(Tooltip.create(label("cheat.reset.tooltip")));
        cheatWidgets.add(reset);
        for (int gene = 0; gene < NUMERIC_GENES.length; gene++) {
            int top = GENE_TOP + gene * GENE_STEP;
            for (int allele = 0; allele < 2; allele++) {
                int left = ALLELE_LEFT[allele];
                int g = gene;
                int a = allele;
                cheatWidgets.add(addRenderableWidget(button(left, top, 9, 11, Component.literal("-"),
                        CabinetButton.Look.SCREEN, () -> stepAllele(g, a, -1))));
                cheatWidgets.add(addRenderableWidget(button(left + ALLELE_WIDTH - 9, top, 9, 11, Component.literal("+"),
                        CabinetButton.Look.SCREEN, () -> stepAllele(g, a, 1))));
            }
        }
        for (int row = 0; row < 2; row++) {
            int top = GENE_TOP + (NUMERIC_GENES.length + row) * GENE_STEP;
            for (int allele = 0; allele < 2; allele++) {
                int r = row;
                int a = allele;
                CabinetButton cycler = addRenderableWidget(button(ALLELE_LEFT[allele], top, ALLELE_WIDTH, 11,
                        Component.empty(), CabinetButton.Look.SCREEN, () -> cycle(r, a, 1)))
                        .onBack(() -> cycle(r, a, -1));
                cycler.setTooltip(Tooltip.create(label("cheat.cycle.tooltip")));
                cyclers[row][allele] = cycler;
                cheatWidgets.add(cycler);
            }
        }
        bothButton = addRenderableWidget(button(GENE_LABEL_LEFT, GENE_TOP + 6 * GENE_STEP + 3, 80, 12,
                Component.empty(), CabinetButton.Look.SCREEN, () -> {
                    bothAlleles = !bothAlleles;
                    updateCheatWidgets();
                }));
        bothButton.setTooltip(Tooltip.create(label("cheat.both.tooltip")));
        cheatWidgets.add(bothButton);
        setCheating(cheating);
    }

    private void setCheating(boolean on) {
        cheating = on && cheatButton != null;
        if (cheatButton != null) {
            cheatButton.setPressed(cheating);
        }
        extractWidgets.forEach(widget -> widget.visible = !cheating);
        cheatWidgets.forEach(widget -> widget.visible = cheating);
        navScroll = 0;
        updateCheatWidgets();
        rebuild();
    }

    private void setCheatCrop(ResourceKey<Crop> crop) {
        cheatCrop = crop;
        resetGenome();
    }

    /** The genome of the chosen crop itself. */
    private void resetGenome() {
        if (cheatCrop == null) {
            return;
        }
        registries().lookupOrThrow(Crop.REGISTRY).get(cheatCrop).ifPresent(crop -> {
            Genome genome = crop.value().genome();
            List<AllelePair<Integer>> numeric =
                    List.of(genome.growth(), genome.yield(), genome.fertility(), genome.resilience());
            for (int gene = 0; gene < numeric.size(); gene++) {
                cheatAlleles[gene][0] = numeric.get(gene).first();
                cheatAlleles[gene][1] = numeric.get(gene).second();
            }
            cheatClimate[0] = genome.climate().first();
            cheatClimate[1] = genome.climate().second();
            cheatTrait[0] = genome.trait().first();
            cheatTrait[1] = genome.trait().second();
        });
        updateCheatWidgets();
    }

    private void stepAllele(int gene, int allele, int step) {
        int value = Math.clamp(cheatAlleles[gene][allele] + step, NumericGene.MIN, NumericGene.MAX);
        cheatAlleles[gene][allele] = value;
        if (bothAlleles) {
            cheatAlleles[gene][1 - allele] = value;
        }
        updateCheatWidgets();
    }

    /** Row 0 is Climate, row 1 Trait. */
    private void cycle(int row, int allele, int step) {
        if (row == 0) {
            Climate[] values = Climate.values();
            Climate value = values[Math.floorMod(cheatClimate[allele].ordinal() + step, values.length)];
            cheatClimate[allele] = value;
            if (bothAlleles) {
                cheatClimate[1 - allele] = value;
            }
        } else {
            Trait[] values = Trait.values();
            Trait value = values[Math.floorMod(cheatTrait[allele].ordinal() + step, values.length)];
            cheatTrait[allele] = value;
            if (bothAlleles) {
                cheatTrait[1 - allele] = value;
            }
        }
        updateCheatWidgets();
    }

    private void setCheatAmount(int value) {
        cheatAmount = Math.clamp(value, 1, SeedCabinetMenu.CHEAT_MAX);
        updateCheatWidgets();
    }

    private Genome cheatGenome() {
        List<AllelePair<Integer>> numeric = new ArrayList<>();
        for (int[] alleles : cheatAlleles) {
            numeric.add(new AllelePair<>(alleles[0], alleles[1]));
        }
        return new Genome(numeric.get(0), numeric.get(1), numeric.get(2), numeric.get(3),
                new AllelePair<>(cheatClimate[0], cheatClimate[1]), new AllelePair<>(cheatTrait[0], cheatTrait[1]));
    }

    /** The seed that Give gives, or empty while no crop is chosen. */
    private ItemStack cheatSeed() {
        if (cheatCrop == null) {
            return ItemStack.EMPTY;
        }
        return registries().lookupOrThrow(Crop.REGISTRY).get(cheatCrop)
                .map(crop -> crop.value().seedWith(cheatCrop, cheatGenome()))
                .orElse(ItemStack.EMPTY);
    }

    private void updateCheatWidgets() {
        if (giveButton == null) {
            return;
        }
        giveButton.active = cheatCrop != null;
        giveButton.setMessage(cheatCrop == null ? label("cheat.no_crop") : label("cheat.give", compact(cheatAmount)));
        for (int allele = 0; allele < 2; allele++) {
            cyclers[0][allele].setMessage(label("climate." + cheatClimate[allele].getSerializedName()));
            Trait trait = cheatTrait[allele];
            cyclers[1][allele].setMessage(
                    fitting(trait == Trait.NONE ? Component.literal("-") : trait.displayName(), ALLELE_WIDTH - 4));
        }
        bothButton.setMessage(Component.literal(bothAlleles ? "[x] " : "[ ] ").append(label("cheat.both")));
        for (AbstractWidget widget : cheatWidgets) {
            if (widget != giveButton && widget != bothButton && cheatCrop == null) {
                widget.active = false;
            } else {
                widget.active = widget != giveButton || cheatCrop != null;
            }
        }
    }

    private void give() {
        if (cheatCrop != null && creative()) {
            PacketDistributor.sendToServer(
                    new SeedCabinetPayloads.Cheat(menu.containerId, cheatCrop, cheatGenome(), cheatAmount));
        }
    }

    private CabinetButton button(
            int left, int top, int width, int height, Component text, CabinetButton.Look look, Runnable onPress) {
        return new CabinetButton(leftPos + left, topPos + top, width, height, text, look, onPress);
    }

    private HolderLookup.Provider registries() {
        return minecraft.level.registryAccess();
    }

    @Override
    protected void containerTick() {
        if ((cheatButton != null) != creative()) {
            // The game mode changed: the Cheat button comes or goes.
            rebuildWidgets();
            return;
        }
        if (menu.contentsVersion() != shownVersion) {
            rebuild();
        }
    }

    /** Builds the lists again from the contents, the search, the selection and the sorting. */
    private void rebuild() {
        shownVersion = menu.contentsVersion();
        HolderLookup.RegistryLookup<Crop> crops = registries().lookupOrThrow(Crop.REGISTRY);
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        List<Row> all = new ArrayList<>();
        for (SeedStorage.Entry entry : menu.contents()) {
            ItemStack seed = entry.seed();
            Optional<Holder.Reference<Crop>> crop =
                    Optional.ofNullable(seed.get(ModContent.CROP)).flatMap(crops::get);
            Optional<Genome> genome = Optional.ofNullable(seed.get(ModContent.GENOME))
                    .or(() -> crop.map(c -> c.value().genome()));
            String name = shortName(seed.getHoverName().getString());
            if (query.isEmpty() || name.toLowerCase(Locale.ROOT).contains(query)) {
                all.add(new Row(seed, entry.count(), crop, genome, name));
            }
        }
        allRows = all;
        if (selectedSeed != null
                && menu.contents().stream().noneMatch(e -> ItemStack.isSameItemSameComponents(e.seed(), selectedSeed))) {
            selectedSeed = null;
        }
        nav = cheating ? buildCheatNav(crops, query) : buildNav();
        rows = allRows.stream().filter(this::isShown).sorted(comparator()).toList();
        rowScroll = Math.clamp(rowScroll, 0, Math.max(0, rows.size() - ROWS));
        navScroll = Math.clamp(navScroll, 0, Math.max(0, nav.size() - NAV_ROWS));
        if (extractButton != null) {
            extractButton.active = selectedSeed != null;
            extractButton.setMessage(selectedSeed == null
                    ? label("select")
                    : label("extract", compact(amount())));
        }
    }

    private boolean isShown(Row row) {
        if (selectedCrop != null) {
            return row.cropKey().filter(selectedCrop::equals).isPresent();
        }
        if (openFamily != null) {
            return family(openFamily).map(family -> row.crop().filter(family::contains).isPresent()).orElse(false);
        }
        return true;
    }

    private Optional<CropFamily> family(TagKey<Crop> key) {
        return families.stream().filter(family -> family.key().equals(key)).findFirst();
    }

    private List<NavLine> buildNav() {
        List<NavLine> lines = new ArrayList<>();
        long total = allRows.stream().mapToLong(Row::count).sum();
        lines.add(new NavLine(label("all_seeds"), total, true, openFamily == null, null, null,
                openFamily == null && selectedCrop == null));
        if (openFamily == null) {
            Set<ResourceKey<Crop>> stored = new LinkedHashSet<>();
            allRows.stream()
                    .sorted(Comparator.comparing(Row::name))
                    .forEach(row -> row.cropKey().ifPresent(stored::add));
            stored.forEach(crop -> lines.add(cropLine(crop)));
        }
        for (CropFamily family : families) {
            long count = allRows.stream()
                    .filter(row -> row.crop().filter(family::contains).isPresent())
                    .mapToLong(Row::count)
                    .sum();
            if (count == 0) {
                continue;
            }
            boolean open = family.key().equals(openFamily);
            lines.add(new NavLine(family.displayName(), count, true, open, family.key(), null,
                    open && selectedCrop == null));
            if (open) {
                for (Holder.Reference<Crop> member : family.members()) {
                    if (allRows.stream().anyMatch(row -> row.cropKey().filter(member.key()::equals).isPresent())) {
                        lines.add(cropLine(member.key()));
                    }
                }
            }
        }
        return lines;
    }

    /** In cheat mode the list has every crop of the game, as far as it matches the search. */
    private List<NavLine> buildCheatNav(HolderLookup.RegistryLookup<Crop> crops, String query) {
        return crops.listElementIds()
                .map(key -> new NavLine(Component.literal(shortName(Crop.displayName(key).getString())), 0, false,
                        false, null, key, key.equals(cheatCrop)))
                .filter(line -> query.isEmpty()
                        || line.label().getString().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(line -> line.label().getString()))
                .toList();
    }

    private NavLine cropLine(ResourceKey<Crop> crop) {
        long count = allRows.stream()
                .filter(row -> row.cropKey().filter(crop::equals).isPresent())
                .mapToLong(Row::count)
                .sum();
        Component name = Component.literal(shortName(Crop.displayName(crop).getString()));
        return new NavLine(name, count, false, false, openFamily, crop, crop.equals(selectedCrop));
    }

    private Comparator<Row> comparator() {
        Comparator<Row> byCount = Comparator.comparingLong(Row::count);
        Comparator<Row> order = sortColumn == Column.AMOUNT
                ? byCount
                : Comparator.comparingInt((ToIntFunction<Row>) row -> row.value(sortColumn)).thenComparing(byCount);
        order = order.thenComparing(Row::name, Comparator.reverseOrder());
        return descending ? order.reversed() : order;
    }

    private long available() {
        return selectedSeed == null ? 0 : allRowsCount(selectedSeed);
    }

    private long allRowsCount(ItemStack seed) {
        return menu.contents().stream()
                .filter(entry -> ItemStack.isSameItemSameComponents(entry.seed(), seed))
                .mapToLong(SeedStorage.Entry::count)
                .findFirst()
                .orElse(0);
    }

    /** The amount to extract, never more than there is. */
    private int amount() {
        if (selectedSeed == null) {
            return amount;
        }
        return (int) Math.max(1, Math.min(amount, Math.min(available(), Integer.MAX_VALUE)));
    }

    private void setAmount(int value) {
        amount = Math.max(1, value);
        rebuild();
    }

    private void extract(int count) {
        if (selectedSeed != null && count > 0) {
            PacketDistributor.sendToServer(new SeedCabinetPayloads.Extract(menu.containerId, selectedSeed, count));
        }
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 || button == 1) {
            int row = rowAt(mouseX, mouseY);
            if (row >= 0) {
                Row clicked = rows.get(row);
                selectedSeed = clicked.seed().copyWithCount(1);
                if (hasShiftDown()) {
                    extract(clicked.seed().getMaxStackSize());
                }
                click();
                rebuild();
                return true;
            }
            int line = navAt(mouseX, mouseY);
            if (line >= 0) {
                NavLine clicked = nav.get(line);
                if (cheating) {
                    setCheatCrop(clicked.crop());
                } else if (clicked.group()) {
                    openFamily = clicked.family();
                    selectedCrop = null;
                } else {
                    selectedCrop = clicked.crop();
                }
                rowScroll = 0;
                click();
                rebuild();
                return true;
            }
            for (Column column : cheating ? new Column[0] : Column.values()) {
                if (isHovering(column.left, HEADER_TOP - 1, column.right - column.left, 10, mouseX, mouseY)) {
                    descending = sortColumn != column || !descending;
                    sortColumn = column;
                    click();
                    rebuild();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step = (int) -Math.signum(scrollY);
        if (isHovering(ROWS_LEFT, ROWS_TOP, SCROLL_BAR_LEFT + 3 - ROWS_LEFT, ROWS * ROW_HEIGHT, mouseX, mouseY)) {
            rowScroll = Math.clamp(rowScroll + step, 0, Math.max(0, rows.size() - ROWS));
            return true;
        }
        if (isHovering(NAV_LEFT, NAV_TOP, NAV_RIGHT - NAV_LEFT, NAV_ROWS * NAV_HEIGHT, mouseX, mouseY)) {
            navScroll = Math.clamp(navScroll + step, 0, Math.max(0, nav.size() - NAV_ROWS));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // While typing, letters do not close the screen.
        if (search.isFocused() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            return search.keyPressed(keyCode, scanCode, modifiers) || search.canConsumeInput()
                    || super.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int rowAt(double mouseX, double mouseY) {
        if (cheating) {
            return -1;
        }
        for (int i = 0; i < ROWS && rowScroll + i < rows.size(); i++) {
            if (isHovering(ROWS_LEFT, ROWS_TOP + i * ROW_HEIGHT + 1, ROWS_RIGHT - ROWS_LEFT, ROW_HEIGHT - 2,
                    mouseX, mouseY)) {
                return rowScroll + i;
            }
        }
        return -1;
    }

    private int navAt(double mouseX, double mouseY) {
        for (int i = 0; i < NAV_ROWS && navScroll + i < nav.size(); i++) {
            if (isHovering(NAV_LEFT + 2, NAV_TOP + i * NAV_HEIGHT + 1, NAV_RIGHT - NAV_LEFT - 4, NAV_HEIGHT - 2,
                    mouseX, mouseY)) {
                return navScroll + i;
            }
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (!menu.getCarried().isEmpty() || hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        rendersOwnTooltip = true;
        renderOwnTooltip(graphics, mouseX, mouseY);
        rendersOwnTooltip = false;
    }

    private void renderOwnTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            graphics.renderComponentTooltip(font, rowTooltip(rows.get(row)), mouseX, mouseY);
            return;
        }
        if (cheating) {
            if (cheatCrop != null && isHovering(EXTRACT_SLOT_LEFT + 1, EXTRACT_SLOT_TOP + 1, 16, 16, mouseX, mouseY)) {
                List<Component> lines = new ArrayList<>();
                lines.add(cheatSeed().getHoverName().copy().withColor(AnalyzerText.BRIGHT));
                lines.addAll(GenomeText.lines(cheatGenome(), true));
                graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
            return;
        }
        for (Column column : Column.values()) {
            if (isHovering(column.left, HEADER_TOP - 1, column.right - column.left, 10, mouseX, mouseY)) {
                graphics.renderComponentTooltip(
                        font, List.of(label("sort", label("column." + column.id + ".full"))), mouseX, mouseY);
                return;
            }
        }
        Slot deposit = menu.getSlot(0);
        if (isHovering(deposit.x, deposit.y, 16, 16, mouseX, mouseY)) {
            graphics.renderTooltip(font, font.split(label("deposit.tooltip"), 160), mouseX, mouseY);
            return;
        }
        if (selectedSeed != null && isHovering(EXTRACT_SLOT_LEFT + 1, EXTRACT_SLOT_TOP + 1, 16, 16, mouseX, mouseY)) {
            rows.stream()
                    .filter(r -> ItemStack.isSameItemSameComponents(r.seed(), selectedSeed))
                    .findFirst()
                    .ifPresent(r -> graphics.renderComponentTooltip(font, rowTooltip(r), mouseX, mouseY));
        }
    }

    private List<Component> rowTooltip(Row row) {
        List<Component> lines = new ArrayList<>();
        lines.add(row.seed().getHoverName().copy().withColor(AnalyzerText.BRIGHT));
        lines.add(label("stored", String.format(Locale.ROOT, "%,d", row.count())).withColor(AnalyzerText.NORMAL));
        row.genome().ifPresent(genome -> lines.addAll(GenomeText.lines(genome, true)));
        lines.add(label("row.hint").withColor(AnalyzerText.DIM));
        return lines;
    }

    /** The tooltips of this screen have the colors of the Crop Analyzer. Those of items do not change. */
    static void colorTooltip(RenderTooltipEvent.Color event) {
        if (Minecraft.getInstance().screen instanceof SeedCabinetScreen screen && screen.rendersOwnTooltip) {
            event.setBackground(AnalyzerText.TOOLTIP_BACKGROUND);
            event.setBorderStart(AnalyzerText.DIM);
            event.setBorderEnd(AnalyzerText.DIM);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        int right = left + imageWidth;
        int bottom = top + imageHeight;
        graphics.fill(left, top, right, bottom, CASE_BORDER);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, CASE_DARK);
        graphics.fill(left + 1, top + 1, right - 3, bottom - 3, CASE_LIGHT);
        graphics.fill(left + 3, top + 3, right - 3, bottom - 3, CASE);
        screenPanel(graphics, left + NAV_LEFT, top + TOP_PANELS, left + NAV_RIGHT, top + BOTTOM_PANELS);
        screenPanel(graphics, left + TABLE_LEFT, top + TOP_PANELS, left + TABLE_RIGHT, top + BOTTOM_PANELS);
        graphics.fill(left + SEARCH_LEFT, top + SEARCH_TOP, left + SEARCH_RIGHT, top + SEARCH_TOP + 12, CASE_BORDER);
        graphics.fill(left + SEARCH_LEFT + 1, top + SEARCH_TOP + 1, left + SEARCH_RIGHT - 1, top + SEARCH_TOP + 11,
                SCREEN);
        for (Slot slot : menu.slots) {
            slotBackground(graphics, left + slot.x - 1, top + slot.y - 1);
        }
        slotBackground(graphics, left + EXTRACT_SLOT_LEFT, top + EXTRACT_SLOT_TOP);
    }

    private static void screenPanel(GuiGraphics graphics, int left, int top, int right, int bottom) {
        graphics.fill(left, top, right, bottom, CASE_BORDER);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, SCREEN_SHADOW);
        graphics.fill(left + 3, top + 3, right - 1, bottom - 1, SCREEN);
    }

    private static void slotBackground(GuiGraphics graphics, int left, int top) {
        graphics.fill(left, top, left + 18, top + 18, SLOT_LIGHT);
        graphics.fill(left, top, left + 17, top + 17, SLOT_SHADOW);
        graphics.fill(left + 1, top + 1, left + 17, top + 17, SLOT);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        draw(graphics, title, titleLabelX, titleLabelY, CASE_BORDER);
        draw(graphics, playerInventoryTitle, inventoryLabelX, inventoryLabelY, CASE_BORDER);
        draw(graphics, label("deposit"), 8, DEPOSIT_LABEL_TOP, CASE_BORDER);
        draw(graphics, label(cheating ? "cheat.title" : "extract.title"), 8, EXTRACT_LABEL_TOP, CASE_BORDER);
        renderNav(graphics, mouseX, mouseY);
        if (cheating) {
            renderGenomeEditor(graphics);
            renderCheatAmount(graphics);
        } else {
            renderTable(graphics, mouseX, mouseY);
            renderExtract(graphics);
        }
    }

    private void renderNav(GuiGraphics graphics, int mouseX, int mouseY) {
        draw(graphics, label(cheating ? "cheat.crops" : "families"), NAV_LEFT + 4, 21, AnalyzerText.DIM);
        int hovered = navAt(mouseX, mouseY);
        for (int i = 0; i < NAV_ROWS && navScroll + i < nav.size(); i++) {
            NavLine line = nav.get(navScroll + i);
            int top = NAV_TOP + i * NAV_HEIGHT;
            int textTop = top + 1;
            if (line.selected()) {
                graphics.fill(NAV_LEFT + 2, top, NAV_RIGHT - 2, top + NAV_HEIGHT, SELECTED_ROW);
            } else if (navScroll + i == hovered) {
                graphics.fill(NAV_LEFT + 2, top, NAV_RIGHT - 2, top + NAV_HEIGHT, HOVERED_ROW);
            }
            Component count = Component.literal(compact(line.count()));
            int countLeft = NAV_RIGHT - 3 - font.width(count);
            int labelLeft;
            if (line.group()) {
                arrow(graphics, NAV_LEFT + 4, top + 2, line.open());
                labelLeft = NAV_LEFT + 10;
                // The name comes first; the count only shows if both fit. The table shows it too.
                if (labelLeft + font.width(line.label()) + 3 <= countLeft) {
                    draw(graphics, count, countLeft, textTop, AnalyzerText.DIM);
                } else {
                    countLeft = NAV_RIGHT - 2;
                }
            } else {
                graphics.pose().pushPose();
                graphics.pose().translate(NAV_LEFT + 10, top + 1, 0);
                graphics.pose().scale(0.5F, 0.5F, 1);
                graphics.renderItem(SeedItem.of(line.crop()), 0, 0);
                graphics.pose().popPose();
                labelLeft = NAV_LEFT + 20;
                countLeft = NAV_RIGHT - 2;
            }
            draw(graphics, fitting(line.label(), countLeft - labelLeft - 2), labelLeft, textTop,
                    line.group() ? AnalyzerText.BRIGHT : AnalyzerText.NORMAL);
        }
        scrollBar(graphics, NAV_RIGHT - 3, NAV_TOP, NAV_ROWS * NAV_HEIGHT, nav.size(), NAV_ROWS, navScroll);
    }

    /** A small triangle: pointing right when closed, down when open. */
    private static void arrow(GuiGraphics graphics, int left, int top, boolean open) {
        for (int i = 0; i < 3; i++) {
            if (open) {
                graphics.fill(left + i, top + 1 + i, left + 5 - i, top + 2 + i, AnalyzerText.DIM);
            } else {
                graphics.fill(left + 1 + i, top + i, left + 2 + i, top + 5 - i, AnalyzerText.DIM);
            }
        }
    }

    private void renderTable(GuiGraphics graphics, int mouseX, int mouseY) {
        Component title;
        if (selectedCrop != null) {
            title = Component.literal(shortName(Crop.displayName(selectedCrop).getString()));
        } else if (openFamily != null) {
            title = family(openFamily).map(CropFamily::displayName).orElse(Component.empty());
        } else {
            title = label("all_seeds");
        }
        long seeds = rows.stream().mapToLong(Row::count).sum();
        Component subtitle = label("seeds", String.format(Locale.ROOT, "%,d", seeds));
        int subtitleLeft = TABLE_RIGHT - 4 - font.width(subtitle);
        draw(graphics, subtitle, subtitleLeft, 21, AnalyzerText.DIM);
        draw(graphics, fitting(title, subtitleLeft - (TABLE_LEFT + 4) - 4), TABLE_LEFT + 4, 21, AnalyzerText.BRIGHT);

        for (Column column : Column.values()) {
            boolean active = column == sortColumn;
            Component name = label("column." + column.id);
            int width = font.width(name) + (active ? 4 : 0);
            int textLeft = switch (column.align) {
                case LEFT -> column.anchor;
                case CENTER -> column.anchor - width / 2;
                case RIGHT -> column.anchor - font.width(name);
            };
            draw(graphics, name, textLeft, HEADER_TOP, active ? AnalyzerText.BRIGHT : AnalyzerText.DIM);
            if (active) {
                int arrowLeft = textLeft + font.width(name) + 1;
                for (int i = 0; i < 2; i++) {
                    int y = HEADER_TOP + 3 + (descending ? i : 1 - i);
                    graphics.fill(arrowLeft + i, y, arrowLeft + 3 - i, y + 1, AnalyzerText.BRIGHT);
                }
            }
        }
        graphics.fill(ROWS_LEFT, ROWS_TOP - 2, ROWS_RIGHT, ROWS_TOP - 1, LINE);

        if (rows.isEmpty()) {
            draw(graphics, label(menu.contents().isEmpty() ? "empty" : "no_match"), ROWS_LEFT + 2, ROWS_TOP + 2,
                    AnalyzerText.DIM);
        }
        int hovered = rowAt(mouseX, mouseY);
        for (int i = 0; i < ROWS && rowScroll + i < rows.size(); i++) {
            Row row = rows.get(rowScroll + i);
            int top = ROWS_TOP + i * ROW_HEIGHT;
            if (selectedSeed != null && ItemStack.isSameItemSameComponents(row.seed(), selectedSeed)) {
                graphics.fill(ROWS_LEFT, top, ROWS_RIGHT, top + ROW_HEIGHT, SELECTED_ROW);
            } else if (rowScroll + i == hovered) {
                graphics.fill(ROWS_LEFT, top, ROWS_RIGHT, top + ROW_HEIGHT, HOVERED_ROW);
            } else if (i % 2 == 1) {
                graphics.fill(ROWS_LEFT, top, ROWS_RIGHT, top + ROW_HEIGHT, SECOND_ROW);
            }
            renderRow(graphics, row, top);
        }
        scrollBar(graphics, SCROLL_BAR_LEFT, ROWS_TOP, ROWS * ROW_HEIGHT, rows.size(), ROWS, rowScroll);
    }

    private void renderRow(GuiGraphics graphics, Row row, int top) {
        int textTop = top + 1;
        graphics.pose().pushPose();
        graphics.pose().translate(ROWS_LEFT + 1, top + 0.5F, 0);
        graphics.pose().scale(0.5F, 0.5F, 1);
        graphics.renderItem(row.seed(), 0, 0);
        graphics.pose().popPose();
        cell(graphics, Column.AMOUNT, Component.literal(compact(row.count())), textTop, AnalyzerText.BRIGHT);
        if (row.genome().isEmpty()) {
            return;
        }
        for (Column column : List.of(Column.GROWTH, Column.YIELD, Column.FERTILITY, Column.RESILIENCE)) {
            int value = row.value(column);
            int color = NumericGene.isRecessive(value)
                    ? AnalyzerText.BRIGHT
                    : value <= 2 ? AnalyzerText.DIM : AnalyzerText.NORMAL;
            cell(graphics, column, Component.literal(Integer.toString(value)), textTop, color);
        }
        Climate climate = Climate.express(row.genome().get().climate());
        int climateColor = switch (climate) {
            case COLD -> COLD;
            case HOT -> HOT;
            case TEMPERATE -> AnalyzerText.DIM;
        };
        cell(graphics, Column.CLIMATE, label("climate." + climate.getSerializedName()), textTop, climateColor);
        Trait trait = Trait.express(row.genome().get().trait());
        Component traitName = trait == Trait.NONE ? Component.literal("-") : trait.displayName();
        cell(graphics, Column.TRAIT, traitName, textTop, trait == Trait.NONE ? AnalyzerText.DIM : TRAIT);
    }

    private void cell(GuiGraphics graphics, Column column, Component text, int top, int color) {
        int width = column.align == Align.LEFT ? column.right - column.anchor : column.right - column.left - 1;
        Component shown = fitting(text, width);
        int left = switch (column.align) {
            case LEFT -> column.anchor;
            case CENTER -> column.anchor - font.width(shown) / 2;
            case RIGHT -> column.anchor - font.width(shown);
        };
        draw(graphics, shown, left, top, color);
    }

    private static void scrollBar(GuiGraphics graphics, int left, int top, int height, int lines, int shown, int scroll) {
        if (lines <= shown) {
            return;
        }
        int thumbHeight = Math.max(4, height * shown / lines);
        int thumbTop = top + (height - thumbHeight) * scroll / (lines - shown);
        graphics.fill(left, top, left + 2, top + height, TRACK);
        graphics.fill(left, thumbTop, left + 2, thumbTop + thumbHeight, AnalyzerText.DIM);
    }

    private void renderGenomeEditor(GuiGraphics graphics) {
        if (cheatCrop == null) {
            draw(graphics, label("cheat.no_crop"), TABLE_LEFT + 4, 21, AnalyzerText.DIM);
            return;
        }
        draw(graphics, fitting(Component.literal(shortName(Crop.displayName(cheatCrop).getString())), 112),
                TABLE_LEFT + 4, 21, AnalyzerText.BRIGHT);
        for (int allele = 0; allele < 2; allele++) {
            Component header = label("cheat.allele", allele + 1);
            draw(graphics, header, ALLELE_LEFT[allele] + (ALLELE_WIDTH - font.width(header)) / 2, GENE_HEADER_TOP,
                    AnalyzerText.DIM);
        }
        Component expressedHeader = label("cheat.expressed");
        draw(graphics, expressedHeader, EXPRESSED_CENTER - font.width(expressedHeader) / 2, GENE_HEADER_TOP,
                AnalyzerText.DIM);
        graphics.fill(ROWS_LEFT, GENE_TOP - 2, SCROLL_BAR_LEFT + 2, GENE_TOP - 1, LINE);
        Genome genome = cheatGenome();
        List<AllelePair<Integer>> numeric =
                List.of(genome.growth(), genome.yield(), genome.fertility(), genome.resilience());
        for (int gene = 0; gene < NUMERIC_GENES.length; gene++) {
            int top = GENE_TOP + gene * GENE_STEP;
            draw(graphics, label("column." + NUMERIC_GENES[gene] + ".full"), GENE_LABEL_LEFT, top + 2,
                    AnalyzerText.NORMAL);
            for (int allele = 0; allele < 2; allele++) {
                int value = cheatAlleles[gene][allele];
                Component text = Component.literal(Integer.toString(value));
                draw(graphics, text, ALLELE_LEFT[allele] + (ALLELE_WIDTH - font.width(text) + 1) / 2, top + 2,
                        geneColor(value));
            }
            int expressed = NumericGene.express(numeric.get(gene));
            Component text = Component.literal(Integer.toString(expressed));
            draw(graphics, text, EXPRESSED_CENTER - font.width(text) / 2, top + 2, geneColor(expressed));
        }
        int climateTop = GENE_TOP + NUMERIC_GENES.length * GENE_STEP;
        draw(graphics, label("column.climate.full"), GENE_LABEL_LEFT, climateTop + 2, AnalyzerText.NORMAL);
        Climate climate = Climate.express(genome.climate());
        Component climateText = label("climate." + climate.getSerializedName());
        draw(graphics, climateText, EXPRESSED_CENTER - font.width(climateText) / 2, climateTop + 2,
                switch (climate) {
                    case COLD -> COLD;
                    case HOT -> HOT;
                    case TEMPERATE -> AnalyzerText.DIM;
                });
        int traitTop = climateTop + GENE_STEP;
        draw(graphics, label("column.trait.full"), GENE_LABEL_LEFT, traitTop + 2, AnalyzerText.NORMAL);
        Trait trait = Trait.express(genome.trait());
        Component traitText = fitting(trait == Trait.NONE ? Component.literal("-") : trait.displayName(),
                TABLE_RIGHT - 2 - (ALLELE_LEFT[1] + ALLELE_WIDTH + 2));
        draw(graphics, traitText, Math.min(EXPRESSED_CENTER - font.width(traitText) / 2,
                TABLE_RIGHT - 3 - font.width(traitText)), traitTop + 2,
                trait == Trait.NONE ? AnalyzerText.DIM : TRAIT);
    }

    private static int geneColor(int value) {
        return NumericGene.isRecessive(value) ? AnalyzerText.BRIGHT
                : value <= 2 ? AnalyzerText.DIM : AnalyzerText.NORMAL;
    }

    private void renderCheatAmount(GuiGraphics graphics) {
        ItemStack seed = cheatSeed();
        if (!seed.isEmpty()) {
            graphics.renderItem(seed, EXTRACT_SLOT_LEFT + 1, EXTRACT_SLOT_TOP + 1);
        }
        graphics.fill(AMOUNT_LEFT, AMOUNT_TOP, AMOUNT_LEFT + AMOUNT_WIDTH, AMOUNT_TOP + 12, CASE_BORDER);
        graphics.fill(AMOUNT_LEFT + 1, AMOUNT_TOP + 1, AMOUNT_LEFT + AMOUNT_WIDTH - 1, AMOUNT_TOP + 11, SCREEN);
        Component text = Component.literal(compact(cheatAmount));
        draw(graphics, text, AMOUNT_LEFT + (AMOUNT_WIDTH - font.width(text) + 1) / 2, AMOUNT_TOP + 2,
                cheatCrop == null ? AnalyzerText.DIM : AnalyzerText.BRIGHT);
    }

    private void renderExtract(GuiGraphics graphics) {
        if (selectedSeed != null) {
            graphics.renderItem(selectedSeed, EXTRACT_SLOT_LEFT + 1, EXTRACT_SLOT_TOP + 1);
        }
        graphics.fill(AMOUNT_LEFT, AMOUNT_TOP, AMOUNT_LEFT + AMOUNT_WIDTH, AMOUNT_TOP + 12, CASE_BORDER);
        graphics.fill(AMOUNT_LEFT + 1, AMOUNT_TOP + 1, AMOUNT_LEFT + AMOUNT_WIDTH - 1, AMOUNT_TOP + 11, SCREEN);
        Component text = Component.literal(compact(amount()));
        draw(graphics, text, AMOUNT_LEFT + (AMOUNT_WIDTH - font.width(text) + 1) / 2, AMOUNT_TOP + 2,
                selectedSeed == null ? AnalyzerText.DIM : AnalyzerText.BRIGHT);
    }

    /** "Potato" instead of "Potato Seeds", so that names fit. */
    private static String shortName(String name) {
        return name.endsWith(" Seeds") ? name.substring(0, name.length() - " Seeds".length()) : name;
    }

    /** A number in at most 4 characters: "999", "1.2k", "35k", "1.5M". */
    static String compact(long number) {
        if (number < 1000) {
            return Long.toString(number);
        }
        String[] units = {"k", "M", "G", "T", "P", "E"};
        double value = number;
        int unit = -1;
        while (value >= 999.5 && unit < units.length - 1) {
            value /= 1000;
            unit++;
        }
        String digits = value < 9.95
                ? String.format(Locale.ROOT, "%.1f", value).replace(".0", "")
                : Long.toString(Math.round(value));
        return digits + units[unit];
    }

    private static MutableComponent label(String id, Object... arguments) {
        return Component.translatable("screen.fabcrops.seed_cabinet." + id, arguments);
    }

    private void draw(GuiGraphics graphics, Component text, int left, int top, int color) {
        graphics.drawString(font, text, left, top, color, false);
    }

    /** As much of the text as fits, ending with a dot if it was cut. */
    private Component fitting(Component text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        String start = font.plainSubstrByWidth(text.getString(), Math.max(0, width - font.width(".")));
        return start.isEmpty() ? Component.empty() : Component.literal(start + ".");
    }
}

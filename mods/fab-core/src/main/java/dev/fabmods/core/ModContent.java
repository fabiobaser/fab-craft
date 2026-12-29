package dev.fabmods.core;

import com.mojang.serialization.Codec;
import dev.fabmods.core.anchor.FabricaEntity;
import dev.fabmods.core.anchor.SupplyCapsuleBlock;
import dev.fabmods.core.anchor.SupplyCapsuleBlockEntity;
import dev.fabmods.core.compat.guideme.GuideBook;
import dev.fabmods.core.component.WaferItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Rarity;
import dev.fabmods.core.metalworking.MetalworkingBenchBlock;
import dev.fabmods.core.metalworking.MetalworkingMenu;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import dev.fabmods.core.projector.ProjectorItem;
import dev.fabmods.core.prospecting.ProspectorItem;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import dev.fabmods.core.compat.mdg.MdgExhaust;
import dev.fabmods.core.multiblock.ExhaustPortBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.common.crafting.IngredientType;
import dev.fabmods.core.component.WaferIngredient;

/** All registrations of Fab Core. */
public final class ModContent {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FabCore.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FabCore.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FabCore.MOD_ID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, FabCore.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FabCore.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, FabCore.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FabCore.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, FabCore.MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FabCore.MOD_ID);

    /** The type of a wafer of the chip production, from the Lithography Stepper on: "logic", "memory", "processor", "quantum" (see WaferItem). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> WAFER_TYPE = DATA_COMPONENTS.registerComponentType(
            "wafer_type", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    /** The FE an item holds (see ProspectorItem). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = DATA_COMPONENTS.registerComponentType(
            "energy", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, FabCore.MOD_ID);
    /** The ingredient fabcore:wafer: an item with one wafer type (see WaferIngredient). */
    public static final DeferredHolder<IngredientType<?>, IngredientType<WaferIngredient>> WAFER_INGREDIENT =
            INGREDIENT_TYPES.register("wafer", () -> WaferIngredient.TYPE);

    // Ceramics of the primitive stages. The recipes are data (data/fabcore/recipe), so a modpack can change them.
    public static final DeferredItem<Item> FIRE_CLAY = ITEMS.registerSimpleItem("fire_clay");
    public static final DeferredItem<Item> UNFIRED_FIRE_BRICK = ITEMS.registerSimpleItem("unfired_fire_brick");
    public static final DeferredItem<Item> FIRE_BRICK = ITEMS.registerSimpleItem("fire_brick");
    public static final DeferredBlock<Block> FIRE_BRICKS = BLOCKS.registerSimpleBlock("fire_bricks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.SAND));
    public static final DeferredItem<BlockItem> FIRE_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(FIRE_BRICKS);

    // Stage 2 (bronze): clay moulds for the Foundry, fired from fire clay. A mould is not used up when casting.
    public static final DeferredItem<Item> UNFIRED_INGOT_MOULD = ITEMS.registerSimpleItem("unfired_ingot_mould");
    public static final DeferredItem<Item> INGOT_MOULD = ITEMS.registerSimpleItem("ingot_mould");
    public static final DeferredItem<Item> UNFIRED_PLATE_MOULD = ITEMS.registerSimpleItem("unfired_plate_mould");
    public static final DeferredItem<Item> PLATE_MOULD = ITEMS.registerSimpleItem("plate_mould");
    public static final DeferredItem<Item> UNFIRED_ROD_MOULD = ITEMS.registerSimpleItem("unfired_rod_mould");
    public static final DeferredItem<Item> ROD_MOULD = ITEMS.registerSimpleItem("rod_mould");
    public static final DeferredItem<Item> UNFIRED_GEAR_MOULD = ITEMS.registerSimpleItem("unfired_gear_mould");
    public static final DeferredItem<Item> GEAR_MOULD = ITEMS.registerSimpleItem("gear_mould");
    public static final DeferredItem<Item> UNFIRED_BLADE_MOULD = ITEMS.registerSimpleItem("unfired_blade_mould");
    public static final DeferredItem<Item> BLADE_MOULD = ITEMS.registerSimpleItem("blade_mould");

    // Stage 3 (iron): the bloomery chain. Ground ore is roasted, then reduced to a bloom that the Hammer Mill forges.
    public static final DeferredItem<Item> GROUND_IRON_ORE = ITEMS.registerSimpleItem("ground_iron_ore");
    public static final DeferredItem<Item> ROASTED_IRON_ORE = ITEMS.registerSimpleItem("roasted_iron_ore");
    public static final DeferredItem<Item> QUICKLIME = ITEMS.registerSimpleItem("quicklime");
    public static final DeferredItem<Item> IRON_BLOOM = ITEMS.registerSimpleItem("iron_bloom");
    public static final DeferredItem<Item> SLAG = ITEMS.registerSimpleItem("slag");

    // Building blocks of the stage 2 and stage 3 machines: planks bound with metal bands.
    public static final DeferredBlock<Block> COPPER_BOUND_PLANKS = BLOCKS.registerSimpleBlock("copper_bound_planks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F, 4.0F));
    public static final DeferredItem<BlockItem> COPPER_BOUND_PLANKS_ITEM = ITEMS.registerSimpleBlockItem(COPPER_BOUND_PLANKS);
    public static final DeferredBlock<Block> BRONZE_BOUND_PLANKS = BLOCKS.registerSimpleBlock("bronze_bound_planks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(3.0F, 5.0F));
    public static final DeferredItem<BlockItem> BRONZE_BOUND_PLANKS_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_BOUND_PLANKS);

    // Stage 4 (steel): intermediate products of the iron and steel chain.
    public static final DeferredItem<Item> IRON_ORE_FINES = ITEMS.registerSimpleItem("iron_ore_fines");
    public static final DeferredItem<Item> IRON_SINTER = ITEMS.registerSimpleItem("iron_sinter");
    public static final DeferredItem<Item> PIG_IRON = ITEMS.registerSimpleItem("pig_iron");
    public static final DeferredItem<Item> STEEL_BEAM = ITEMS.registerSimpleItem("steel_beam");

    // Stage 5 (aluminium): the Bayer process, and magnesium for the Kroll process of stage 6.
    public static final DeferredItem<Item> RED_MUD = ITEMS.registerSimpleItem("red_mud");
    public static final DeferredItem<Item> ALUMINA_HYDRATE = ITEMS.registerSimpleItem("alumina_hydrate");
    public static final DeferredItem<Item> ALUMINA = ITEMS.registerSimpleItem("alumina");
    public static final DeferredItem<Item> MAGNESIUM_CHLORIDE = ITEMS.registerSimpleItem("magnesium_chloride");
    public static final DeferredItem<Item> MAGNESIUM_INGOT = ITEMS.registerSimpleItem("magnesium_ingot");
    public static final DeferredItem<Item> ALUMINIUM_PROFILE = ITEMS.registerSimpleItem("aluminium_profile");

    // Stage 6 (titanium): from ilmenite sand to titanium sponge.
    public static final DeferredItem<Item> ILMENITE_SAND = ITEMS.registerSimpleItem("ilmenite_sand");
    public static final DeferredItem<Item> TITANIUM_SLAG = ITEMS.registerSimpleItem("titanium_slag");
    public static final DeferredItem<Item> TITANIUM_SPONGE = ITEMS.registerSimpleItem("titanium_sponge");

    // Stage 7 (composites and chips): silicon and carbon fibre.
    public static final DeferredItem<Item> METALLURGICAL_SILICON = ITEMS.registerSimpleItem("metallurgical_silicon");
    public static final DeferredItem<Item> POLYSILICON = ITEMS.registerSimpleItem("polysilicon");
    public static final DeferredItem<Item> SILICON_BOULE = ITEMS.registerSimpleItem("silicon_boule");
    public static final DeferredItem<Item> PRECURSOR_FIBRE = ITEMS.registerSimpleItem("precursor_fibre");
    public static final DeferredItem<Item> CARBON_FIBRE = ITEMS.registerSimpleItem("carbon_fibre");
    public static final DeferredItem<Item> CARBON_COMPOSITE = ITEMS.registerSimpleItem("carbon_composite");

    // Rubber, from the latex of the Rubber Dandelion of Fab Crops to insulated wire (stages 2 to 7).
    public static final DeferredItem<Item> LATEX = ITEMS.registerSimpleItem("latex");
    public static final DeferredItem<Item> RAW_RUBBER = ITEMS.registerSimpleItem("raw_rubber");
    public static final DeferredItem<Item> RUBBER_COMPOUND = ITEMS.registerSimpleItem("rubber_compound");
    public static final DeferredItem<Item> VULCANIZED_RUBBER = ITEMS.registerSimpleItem("vulcanized_rubber");
    public static final DeferredItem<Item> CARBON_BLACK = ITEMS.registerSimpleItem("carbon_black");
    public static final DeferredItem<Item> INSULATED_COPPER_WIRE = ITEMS.registerSimpleItem("insulated_copper_wire");

    // Technical components (DESIGN.md: Technical components): parts for the recipes of the later machines, stage by stage.
    // Stage 3: from the Metalworking Bench.
    public static final DeferredItem<Item> IRON_BOLTS = ITEMS.registerSimpleItem("iron_bolts");
    public static final DeferredItem<Item> SPRING = ITEMS.registerSimpleItem("spring");
    // Stage 4: steam-age parts.
    public static final DeferredItem<Item> GEARBOX = ITEMS.registerSimpleItem("gearbox");
    public static final DeferredItem<Item> GASKET = ITEMS.registerSimpleItem("gasket");
    public static final DeferredItem<Item> PRESSURE_VALVE = ITEMS.registerSimpleItem("pressure_valve");
    public static final DeferredItem<Item> PRESSURE_GAUGE = ITEMS.registerSimpleItem("pressure_gauge");
    public static final DeferredItem<Item> SMALL_PISTON = ITEMS.registerSimpleItem("small_piston");
    public static final DeferredItem<Item> SMALL_HEAT_EXCHANGER = ITEMS.registerSimpleItem("small_heat_exchanger");
    public static final DeferredItem<Item> REDSTONE_CONTROL_MODULE = ITEMS.registerSimpleItem("redstone_control_module");
    // Stage 5: the first electrical parts, the Analog Circuit, Motor and Pump.
    public static final DeferredItem<Item> CONDUCTOR = ITEMS.registerSimpleItem("conductor");
    public static final DeferredItem<Item> RESISTOR = ITEMS.registerSimpleItem("resistor");
    public static final DeferredItem<Item> CAPACITOR = ITEMS.registerSimpleItem("capacitor");
    public static final DeferredItem<Item> VACUUM_TUBE = ITEMS.registerSimpleItem("vacuum_tube");
    public static final DeferredItem<Item> PHENOLIC_BOARD = ITEMS.registerSimpleItem("phenolic_board");
    public static final DeferredItem<Item> ANALOG_CIRCUIT = ITEMS.registerSimpleItem("analog_circuit");
    public static final DeferredItem<Item> COPPER_COIL = ITEMS.registerSimpleItem("copper_coil");
    public static final DeferredItem<Item> MAGNETIC_STEEL_ROD = ITEMS.registerSimpleItem("magnetic_steel_rod");
    public static final DeferredItem<Item> MOTOR = ITEMS.registerSimpleItem("motor");
    public static final DeferredItem<Item> PUMP = ITEMS.registerSimpleItem("pump");
    public static final DeferredItem<Item> CONVEYOR_MODULE = ITEMS.registerSimpleItem("conveyor_module");
    public static final DeferredItem<Item> BORIC_ACID = ITEMS.registerSimpleItem("boric_acid");
    // Stage 6: doped silicon, transistors and the Electronic Circuit; titanium motors and pumps.
    public static final DeferredItem<Item> PHOSPHORUS = ITEMS.registerSimpleItem("phosphorus");
    public static final DeferredItem<Item> BORON = ITEMS.registerSimpleItem("boron");
    // Stage 6: the platinum route (DESIGN.md: Ore routes of the unified metals)
    public static final DeferredItem<Item> PGM_CONCENTRATE = ITEMS.registerSimpleItem("pgm_concentrate");
    public static final DeferredItem<Item> FURNACE_MATTE = ITEMS.registerSimpleItem("furnace_matte");
    public static final DeferredItem<Item> CONVERTER_MATTE = ITEMS.registerSimpleItem("converter_matte");
    public static final DeferredItem<Item> PGM_RESIDUE = ITEMS.registerSimpleItem("pgm_residue");
    public static final DeferredItem<Item> AMMONIUM_CHLORIDE = ITEMS.registerSimpleItem("ammonium_chloride");
    public static final DeferredItem<Item> PLATINUM_SALT = ITEMS.registerSimpleItem("platinum_salt");
    public static final DeferredItem<Item> PLATINUM_SPONGE = ITEMS.registerSimpleItem("platinum_sponge");
    public static final DeferredItem<Item> N_DOPED_PLATE = ITEMS.registerSimpleItem("n_doped_plate");
    public static final DeferredItem<Item> P_DOPED_PLATE = ITEMS.registerSimpleItem("p_doped_plate");
    public static final DeferredItem<Item> TRANSISTOR = ITEMS.registerSimpleItem("transistor");
    public static final DeferredItem<Item> CERAMIC_BOARD = ITEMS.registerSimpleItem("ceramic_board");
    public static final DeferredItem<Item> ELECTRONIC_CIRCUIT = ITEMS.registerSimpleItem("electronic_circuit");
    public static final DeferredItem<Item> SENSOR = ITEMS.registerSimpleItem("sensor");
    public static final DeferredItem<Item> TURBINE_BLADE = ITEMS.registerSimpleItem("turbine_blade");
    public static final DeferredItem<Item> LARGE_MOTOR = ITEMS.registerSimpleItem("large_motor");
    public static final DeferredItem<Item> LARGE_PUMP = ITEMS.registerSimpleItem("large_pump");
    public static final DeferredItem<Item> ADVANCED_MOTOR = ITEMS.registerSimpleItem("advanced_motor");
    public static final DeferredItem<Item> ADVANCED_PUMP = ITEMS.registerSimpleItem("advanced_pump");
    public static final DeferredItem<Item> ROBOT_ARM = ITEMS.registerSimpleItem("robot_arm");
    public static final DeferredItem<Item> MEDIUM_HEAT_EXCHANGER = ITEMS.registerSimpleItem("medium_heat_exchanger");
    // Stage 7: composite parts, and the chip production from the Silicon Boule to the Quantum Circuit.
    public static final DeferredItem<Item> LIGHTWEIGHT_FRAME = ITEMS.registerSimpleItem("lightweight_frame");
    public static final DeferredItem<Item> ROTOR_BLADE = ITEMS.registerSimpleItem("rotor_blade");
    public static final DeferredItem<Item> UV_EMITTER = ITEMS.registerSimpleItem("uv_emitter");
    public static final DeferredItem<Item> LARGE_HEAT_EXCHANGER = ITEMS.registerSimpleItem("large_heat_exchanger");
    public static final DeferredItem<Item> LARGE_ADVANCED_MOTOR = ITEMS.registerSimpleItem("large_advanced_motor");
    public static final DeferredItem<Item> LARGE_ADVANCED_PUMP = ITEMS.registerSimpleItem("large_advanced_pump");
    public static final DeferredItem<Item> EPOXY_BOARD = ITEMS.registerSimpleItem("epoxy_board");
    public static final DeferredItem<Item> LEAD_FRAME = ITEMS.registerSimpleItem("lead_frame");
    public static final DeferredItem<Item> LOGIC_PHOTOMASK = ITEMS.registerSimpleItem("logic_photomask");
    public static final DeferredItem<Item> MEMORY_PHOTOMASK = ITEMS.registerSimpleItem("memory_photomask");
    public static final DeferredItem<Item> PROCESSOR_PHOTOMASK = ITEMS.registerSimpleItem("processor_photomask");
    public static final DeferredItem<Item> QUANTUM_PHOTOMASK = ITEMS.registerSimpleItem("quantum_photomask");
    public static final DeferredItem<WaferItem> SILICON_WAFER = wafer("silicon_wafer", 1, false);
    public static final DeferredItem<WaferItem> POLISHED_WAFER = wafer("polished_wafer", 2, false);
    public static final DeferredItem<WaferItem> OXIDIZED_WAFER = wafer("oxidized_wafer", 3, false);
    public static final DeferredItem<WaferItem> COATED_WAFER = wafer("coated_wafer", 4, false);
    public static final DeferredItem<WaferItem> EXPOSED_WAFER = wafer("exposed_wafer", 5, true);
    public static final DeferredItem<WaferItem> ETCHED_WAFER = wafer("etched_wafer", 6, true);
    public static final DeferredItem<WaferItem> DOPED_WAFER = wafer("doped_wafer", 7, true);
    public static final DeferredItem<WaferItem> METALLIZED_WAFER = wafer("metallized_wafer", 8, true);
    public static final DeferredItem<WaferItem> DIE = wafer("die", 9, true);
    public static final DeferredItem<Item> LOGIC_GATES = ITEMS.registerSimpleItem("logic_gates");
    public static final DeferredItem<Item> MEMORY_CHIP = ITEMS.registerSimpleItem("memory_chip");
    public static final DeferredItem<Item> PROCESSING_UNIT = ITEMS.registerSimpleItem("processing_unit");
    public static final DeferredItem<Item> QUANTUM_CHIP = ITEMS.registerSimpleItem("quantum_chip");
    public static final DeferredItem<Item> DIGITAL_CIRCUIT = ITEMS.registerSimpleItem("digital_circuit");
    public static final DeferredItem<Item> ADVANCED_DIGITAL_CIRCUIT = ITEMS.registerSimpleItem("advanced_digital_circuit");
    public static final DeferredItem<Item> QUANTUM_CIRCUIT = ITEMS.registerSimpleItem("quantum_circuit", new Item.Properties().rarity(Rarity.EPIC));

    // Building blocks of the stage 4 to 7 machines: one casing per stage, refractory bricks for the hot furnaces.
    public static final DeferredBlock<Block> REFRACTORY_BRICKS = BLOCKS.registerSimpleBlock("refractory_bricks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.TERRACOTTA_WHITE).strength(3.0F, 8.0F));
    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(REFRACTORY_BRICKS);
    public static final DeferredBlock<ConnectedCasingBlock> RIVETED_IRON_CASING = casing("riveted_iron_casing", MapColor.METAL, 5.0F);
    public static final DeferredItem<BlockItem> RIVETED_IRON_CASING_ITEM = ITEMS.registerSimpleBlockItem(RIVETED_IRON_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> STEEL_CASING = casing("steel_casing", MapColor.COLOR_GRAY, 5.5F);
    public static final DeferredItem<BlockItem> STEEL_CASING_ITEM = ITEMS.registerSimpleBlockItem(STEEL_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> ALUMINIUM_CASING = casing("aluminium_casing", MapColor.SNOW, 5.0F);
    public static final DeferredItem<BlockItem> ALUMINIUM_CASING_ITEM = ITEMS.registerSimpleBlockItem(ALUMINIUM_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> TITANIUM_CASING = casing("titanium_casing", MapColor.COLOR_LIGHT_BLUE, 6.0F);
    public static final DeferredItem<BlockItem> TITANIUM_CASING_ITEM = ITEMS.registerSimpleBlockItem(TITANIUM_CASING);

    // Where the fumes of a burning machine leave it, in the top layer of its pattern (see multiblock/Exhaust). With
    // Mekanism Diesel Generators the block is its subclass that MDG's exhaust pipes and stacks join.
    public static final DeferredBlock<ExhaustPortBlock> EXHAUST_PORT = BLOCKS.registerBlock("exhaust_port",
            properties -> ModList.get().isLoaded(MdgExhaust.MOD_ID) ? MdgExhaust.portBlock(properties) : new ExhaustPortBlock(properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL).strength(5.0F, 6.0F));
    public static final DeferredItem<BlockItem> EXHAUST_PORT_ITEM = ITEMS.registerSimpleBlockItem(EXHAUST_PORT);

    // What the ship drops for the Orbital Anchor (see anchor): a capsule with a component the ground cannot make yet. The
    // capsule has no item.
    public static final DeferredItem<Item> POWER_REGULATOR = ITEMS.registerSimpleItem("power_regulator", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> HEAT_REGULATOR = ITEMS.registerSimpleItem("heat_regulator", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> PROCESS_COMPUTER = ITEMS.registerSimpleItem("process_computer", new Item.Properties().rarity(Rarity.UNCOMMON));
    // The crown of the Anchor's last phase, and the ship it brings down.
    public static final DeferredBlock<Block> FIELD_EMITTER = BLOCKS.registerSimpleBlock("field_emitter",
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLACK).strength(5.0F, 6.0F).lightLevel(state -> 7));
    public static final DeferredItem<BlockItem> FIELD_EMITTER_ITEM = ITEMS.registerSimpleBlockItem(FIELD_EMITTER);
    public static final DeferredHolder<EntityType<?>, EntityType<FabricaEntity>> FABRICA = ENTITY_TYPES.register("fabrica",
            () -> EntityType.Builder.<FabricaEntity>of(FabricaEntity::new, MobCategory.MISC).sized(1, 1).noSave().noSummon()
                    .fireImmune().clientTrackingRange(32).updateInterval(200).build("fabrica"));
    public static final DeferredBlock<SupplyCapsuleBlock> SUPPLY_CAPSULE = BLOCKS.registerBlock("supply_capsule", SupplyCapsuleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(3.0F, 3600000.0F).sound(SoundType.METAL)
                    .noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(SupplyCapsuleBlock.SMOKING) ? 7 : 0));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupplyCapsuleBlockEntity>> SUPPLY_CAPSULE_ENTITY =
            BLOCK_ENTITIES.register("supply_capsule", () -> BlockEntityType.Builder.of(SupplyCapsuleBlockEntity::new, SUPPLY_CAPSULE.get()).build(null));

    // Helps building multiblocks: lists the machines and shows a hologram of one in the world (see projector).
    public static final DeferredItem<ProjectorItem> MACHINE_PROJECTOR = ITEMS.registerItem("machine_projector", ProjectorItem::new);

    // Find the ore veins of GTMOGS (see prospecting): the hammer from stage 2, the electric one from stage 5.
    public static final DeferredItem<ProspectorItem> PROSPECTOR_HAMMER = ITEMS.registerItem("prospector_hammer", ProspectorItem::new,
            new Item.Properties().durability(64));
    public static final DeferredItem<ProspectorItem> ELECTRIC_PROSPECTOR = ITEMS.registerItem("electric_prospector", ProspectorItem::new);

    // Metal parts by hand (see metalworking): the bench, its copper tools and its recipe type. Not automatable.
    public static final DeferredBlock<MetalworkingBenchBlock> METALWORKING_BENCH = BLOCKS.registerBlock("metalworking_bench",
            MetalworkingBenchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(2.5F).sound(SoundType.WOOD));
    public static final DeferredItem<BlockItem> METALWORKING_BENCH_ITEM = ITEMS.registerSimpleBlockItem(METALWORKING_BENCH);
    public static final DeferredItem<Item> HAMMER = ITEMS.registerSimpleItem("hammer", new Item.Properties().durability(128));
    public static final DeferredItem<Item> FILE = ITEMS.registerSimpleItem("file", new Item.Properties().durability(128));
    public static final DeferredItem<Item> DRAW_PLATE = ITEMS.registerSimpleItem("draw_plate", new Item.Properties().durability(128));
    /** Every tool the bench's tool slot takes: the tags fabcore:tools/hammer, fabcore:tools/file and fabcore:tools/draw_plate. */
    public static final TagKey<Item> METALWORKING_TOOLS = TagKey.create(Registries.ITEM, FabCore.id("metalworking_tools"));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MetalworkingRecipe>> METALWORKING = RECIPE_TYPES.register("metalworking",
            () -> RecipeType.simple(FabCore.id("metalworking")));
    public static final DeferredHolder<RecipeSerializer<?>, MetalworkingRecipe.Serializer> METALWORKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("metalworking", MetalworkingRecipe.Serializer::new);
    public static final DeferredHolder<MenuType<?>, MenuType<MetalworkingMenu>> METALWORKING_MENU = MENUS.register("metalworking_bench",
            () -> new MenuType<>(MetalworkingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /**
     * Fab Core's own tab: the guide book (with GuideME), then every item with the namespace fabcore, also the machine items Multiblocked2 registers for
     * Fab Core's definitions, in the order they were registered.
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("fabcore",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fabcore"))
                    .icon(() -> new ItemStack(FIRE_BRICKS_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        if (ModList.get().isLoaded("guideme")) {
                            output.accept(GuideBook.item());
                        }
                        BuiltInRegistries.ITEM.stream()
                                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(FabCore.MOD_ID))
                                .filter(item -> !(item instanceof ProspectorItem) || ProspectorItem.hasVeins())
                                .forEach(item -> {
                                    if (item instanceof WaferItem wafer && wafer.typed()) {
                                        WaferItem.TYPES.forEach(type -> output.accept(wafer.withType(type)));
                                    } else {
                                        output.accept(item);
                                    }
                                });
                    })
                    .build());

    private ModContent() {
    }

    private static DeferredItem<WaferItem> wafer(String name, int step, boolean typed) {
        return ITEMS.registerItem(name, properties -> new WaferItem(properties, step, typed));
    }

    private static DeferredBlock<ConnectedCasingBlock> casing(String name, MapColor color, float hardness) {
        return BLOCKS.registerBlock(name, ConnectedCasingBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                .mapColor(color).strength(hardness, 6.0F));
    }

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        // pipes empty a capsule too, so the landing pad can be automated
        modEventBus.addListener(RegisterCapabilitiesEvent.class, e -> e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                SUPPLY_CAPSULE_ENTITY.get(), (capsule, side) -> new InvWrapper(capsule)));
        modEventBus.addListener(RegisterCapabilitiesEvent.class, ProspectorItem::registerCapabilities);
        MENUS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        INGREDIENT_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}

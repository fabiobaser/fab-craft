package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.pattern.TraceabilityPredicate;
import com.lowdragmc.mbd2.api.pattern.predicates.PatternPredicate;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureFormedEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.mixin.mbd2.BlockPatternAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.bus.api.IEventBus;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The hatches of the machines from stage 4 on. Each type is crafted as a hatch of its own, and each combination of type
 * and direction is a Multiblocked2 part with a fixed IO. The hatch's screen gets buttons for the direction, and a wrench
 * (item tag {@code c:tools/wrench}) switches it too: both swap the block for the variant of the other direction, and
 * the contents stay (every variant names its trait the same).
 *
 * <p>The hatches: {@code data/<namespace>/hatches/<name>.json}, so a modpack can change and add them.
 */
public final class Hatches {
    public static final TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:tools/wrench"));
    public static final String INPUT = "input";
    public static final String OUTPUT = "output";
    /** The ID of the element with the direction buttons in a hatch's screen. */
    public static final String CONFIG_ID = FabCore.MOD_ID + ":hatch_config";

    /**
     * One hatch with a type.
     *
     * @param direction {@code input}, {@code output}, or empty for a hatch that serves both (the AE2 hatches)
     * @param mod       a mod the hatch needs (its trait comes from that mod's integration); without it, it is not offered
     */
    public record Variant(ResourceLocation block, String type, Optional<String> direction, Optional<String> mod) {
        public static final Codec<Variant> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("block").forGetter(Variant::block),
                Codec.STRING.fieldOf("type").forGetter(Variant::type),
                Codec.STRING.optionalFieldOf("direction").forGetter(Variant::direction),
                Codec.STRING.optionalFieldOf("mod").forGetter(Variant::mod)
        ).apply(i, Variant::new));

        /** Whether the hatch can be chosen: its block exists and the mod it needs, if any, is loaded. */
        public boolean available() {
            return BuiltInRegistries.BLOCK.containsKey(block) && mod.map(m -> ModList.get().isLoaded(m)).orElse(true);
        }
    }

    /** Ticks between two moves of a hatch's auto IO, unless its stage's JSON says otherwise. */
    public static final int AUTO_IO_INTERVAL = 20;

    /**
     * The hatches of one file.
     *
     * @param autoIoInterval     ticks between two moves of the auto IO of these hatches ({@link HatchAutoIO})
     * @param meOutputInterval   ticks between two moves of an ME Output Hatch from its cell into the network
     * @param meOutputMaxPerMove the most items or mB an ME Output Hatch moves at once
     * @param meStockingInterval ticks between two restocks of an ME Stocking Input Hatch
     * @param meStockingMaxItems the most items one slot of an ME Stocking Input Hatch may keep
     * @param meStockingMaxFluid the most mB one slot of an ME Stocking Input Hatch may keep
     */
    public record Settings(List<Variant> variants, int autoIoInterval, int meOutputInterval, long meOutputMaxPerMove,
                           int meStockingInterval, long meStockingMaxItems, long meStockingMaxFluid) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Variant.CODEC.listOf().fieldOf("variants").forGetter(Settings::variants),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("auto_io_interval", AUTO_IO_INTERVAL).forGetter(Settings::autoIoInterval),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("me_output_interval", 1).forGetter(Settings::meOutputInterval),
                Codec.LONG.optionalFieldOf("me_output_max_per_move", Long.MAX_VALUE).forGetter(Settings::meOutputMaxPerMove),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("me_stocking_interval", 1).forGetter(Settings::meStockingInterval),
                Codec.LONG.optionalFieldOf("me_stocking_max_items", 4096L).forGetter(Settings::meStockingMaxItems),
                Codec.LONG.optionalFieldOf("me_stocking_max_fluid", 64000L).forGetter(Settings::meStockingMaxFluid)
        ).apply(i, Settings::new));

        /** The variant of a type, in the given direction if it has one, else the first of that type. */
        @Nullable
        public Variant find(String type, @Nullable String direction) {
            Variant first = null;
            for (Variant v : variants) {
                if (v.type().equals(type)) {
                    if (direction == null || v.direction().isEmpty() || v.direction().get().equals(direction)) {
                        return v;
                    }
                    if (first == null) {
                        first = v;
                    }
                }
            }
            return first;
        }
    }

    /** A hatch block: the file it is in, and its variant. */
    public record Entry(Settings settings, Variant variant) {
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Entry> byBlock = Map.of();
    /** Checks for contents the capabilities of NeoForge do not show, such as Mekanism chemicals: true if not empty. */
    private static final List<BiPredicate<Level, BlockPos>> CONTENT_CHECKS = new ArrayList<>();
    /** Move outputs of kinds of their own (an optional mod's, such as Mekanism chemicals) from a controller into its hatches. */
    private static final List<OutputMover> OUTPUT_MOVERS = new ArrayList<>();
    /** Ticks between a swap and opening the new hatch's screen. */
    public static final int REOPEN_DELAY = 5;
    private static final List<Pending> PENDING = new ArrayList<>();

    private Hatches() {
    }

    public static void register(IEventBus modEventBus) {
        // The client builds the hatch screens too, so it needs the list.
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToClient(Sync.TYPE, Sync.CODEC, (payload, context) -> set(payload.files())));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, e -> {
            Sync sync = new Sync(byBlock.values().stream().map(Entry::settings).distinct().toList());
            // Fake players (game tests) have no connection that takes the payload.
            e.getRelevantPlayers().filter(p -> p.connection.hasChannel(Sync.TYPE))
                    .forEach(p -> PacketDistributor.sendToPlayer(p, sync));
        });
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, Hatches::onTick);
        NeoForge.EVENT_BUS.addListener(MachineStructureFormedEvent.class, e -> {
            hatchesFirst(e.getMachine());
            noAutoIOWithin(e.getMachine());
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, Hatches::onRightClick);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, Hatches::onServerTick);
    }

    /** Adds a check for contents of a kind of its own (an optional mod's): it returns true if the block holds some. */
    public static void addContentCheck(BiPredicate<Level, BlockPos> hasContents) {
        CONTENT_CHECKS.add(hasContents);
    }

    /** Moves what a controller's trait holds into the traits of its hatches, for a kind of output Hatches does not know. */
    @FunctionalInterface
    public interface OutputMover {
        /** {@code controllerTrait} is any trait of a formed controller; {@code hatchTraits} are all traits of its hatches. */
        void move(ITrait controllerTrait, List<ITrait> hatchTraits);
    }

    /** Adds a mover that {@link #onTick} runs every second for each trait of a formed Fab Core controller. */
    public static void addOutputMover(OutputMover mover) {
        OUTPUT_MOVERS.add(mover);
    }

    @Nullable
    public static Entry get(ResourceLocation block) {
        return byBlock.get(block);
    }

    /** Whether the structure of this multiblock takes a hatch at any place. The same on both sides. */
    public static boolean possible(MBDMultiblockMachine controller) {
        for (TraceabilityPredicate[][] slice : ((BlockPatternAccessor) controller.getPattern()).fabcore$blockMatches()) {
            for (TraceabilityPredicate[] row : slice) {
                for (TraceabilityPredicate place : row) {
                    if (place != null && Stream.concat(place.common.stream(), place.limited.stream()).anyMatch(Hatches::takesHatch)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean takesHatch(PatternPredicate predicate) {
        BlockInfo[] blocks = predicate.getCandidates(); // null for a place that takes any block
        return blocks != null && Arrays.stream(blocks)
                .anyMatch(b -> get(BuiltInRegistries.BLOCK.getKey(b.getBlockState().getBlock())) != null);
    }

    @Nullable
    private static Entry get(Level level, BlockPos pos) {
        return get(BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()));
    }

    // ---------------------------------------------------------------- the screen (HatchScreens)

    /** Runs a swap after the click is handled, then opens the screen of the new hatch. */
    static void later(MBDMachine machine, Player player, Runnable swap) {
        if (machine.getLevel() instanceof ServerLevel level) {
            swapAndReopen(level, machine.getPos().immutable(), player, swap);
        }
    }

    /**
     * Closes the player's screen, runs the swap and opens the new hatch's screen {@value #REOPEN_DELAY} ticks later:
     * the client must have the new block before, or it builds the screen of the old one, whose slots do not match
     * (that crashed the client).
     */
    public static void swapAndReopen(ServerLevel level, BlockPos pos, Player player, Runnable swap) {
        level.getServer().execute(() -> {
            player.closeContainer();
            swap.run();
            PENDING.add(new Pending(level.getServer().getTickCount() + REOPEN_DELAY, () -> {
                if (player.isAlive() && player.level() == level && player.distanceToSqr(pos.getCenter()) < 64) {
                    IMachine.ofMachine(level, pos).ifPresent(m -> {
                        if (m instanceof MBDMachine mbd) {
                            mbd.openUI(player);
                        }
                    });
                }
            }));
        });
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) {
            return;
        }
        int now = event.getServer().getTickCount();
        List<Pending> due = PENDING.stream().filter(p -> p.tick() <= now).toList();
        PENDING.removeAll(due);
        due.forEach(p -> p.task().run());
    }

    private record Pending(int tick, Runnable task) {
    }

    // ---------------------------------------------------------------- outputs

    /**
     * MBD2 lists a formed machine's own handlers before those of its parts, and puts a recipe's outputs into the first
     * that has room: they would stay in the controller and reach a hatch only once it is full. So the handlers of the
     * hatches go first for outputs (and for the AE2 hatches, which serve both); inputs are taken from all alike.
     */
    public static void hatchesFirst(MBDMachine machine) {
        if (!(machine instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
            return;
        }
        Set<IRecipeHandler<?>> hatchHandlers = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m && get(m.getDefinition().id()) != null) {
                hatchHandlers.addAll(part.getRecipeHandlers());
            }
        }
        if (hatchHandlers.isEmpty()) {
            return;
        }
        var proxy = controller.getRecipeCapabilitiesProxy();
        // MBD2 gives outputs to the OUT handlers before the BOTH ones, so the AE2 hatches (BOTH) would only get what the
        // controller's own slots cannot hold: they go to the front of the OUT handlers too.
        for (var cell : List.copyOf(proxy.row(IO.BOTH).entrySet())) {
            List<IRecipeHandler<?>> out = proxy.row(IO.OUT).get(cell.getKey());
            if (out == null) {
                out = new java.util.ArrayList<>();
                proxy.put(IO.OUT, cell.getKey(), out);
            }
            int at = 0;
            for (IRecipeHandler<?> h : cell.getValue()) {
                if (hatchHandlers.contains(h) && !out.contains(h)) {
                    out.add(at++, h);
                }
            }
        }
        Set<IRecipeHandler<?>> both = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        proxy.row(IO.BOTH).values().forEach(both::addAll);
        for (IO io : List.of(IO.OUT, IO.BOTH)) {
            proxy.row(io).values().forEach(handlers -> {
                putFirst(handlers, hatchHandlers);
                putFirst(handlers, both); // AE2 before the output hatches; stable, so the hatches stay before the controller
            });
        }
    }

    /**
     * Every second, a formed controller moves what lies in its own output slots and tanks into its hatches (AE2
     * hatches first, as for new products): it is kept there only while the hatches are full, or from before they
     * were placed. Kinds of an optional mod (Mekanism chemicals) are moved by the {@link OutputMover}s.
     */
    private static void onTick(MachineTickEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine controller) || !controller.isFormed()
                || (controller.getLevel().getGameTime() + controller.getPos().asLong()) % 20 != 0
                || !MachineNamespaces.covers(controller)) {
            return;
        }
        List<ITrait> ae2 = new java.util.ArrayList<>();
        List<ItemSlotCapabilityTrait> itemHatches = new java.util.ArrayList<>();
        List<FluidTankCapabilityTrait> fluidHatches = new java.util.ArrayList<>();
        List<ITrait> hatchTraits = new java.util.ArrayList<>();
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m && get(m.getDefinition().id()) != null) {
                for (ITrait t : m.getAdditionalTraits()) {
                    hatchTraits.add(t);
                    if (t instanceof ItemSlotCapabilityTrait it && isOutput(it)) itemHatches.add(it);
                    else if (t instanceof FluidTankCapabilityTrait ft && isOutput(ft)) fluidHatches.add(ft);
                    else if (t instanceof dev.fabmods.core.ae2.MeOutputTrait) ae2.add(t);
                    else if (t instanceof com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait rt
                            && rt.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.BOTH)) ae2.add(t);
                }
            }
        }
        for (ITrait trait : controller.getAdditionalTraits()) {
            if (trait instanceof ItemSlotCapabilityTrait items && isOutput(items)) {
                for (int i = 0; i < items.storage.getSlots(); i++) {
                    ItemStack stack = items.storage.getStackInSlot(i).copy();
                    if (stack.isEmpty()) {
                        continue;
                    }
                    ItemStack rest = toAe2(ae2, stack);
                    for (ItemSlotCapabilityTrait hatch : itemHatches) {
                        rest = net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(hatch.storage, rest, false);
                    }
                    items.storage.extractItem(i, stack.getCount() - rest.getCount(), false);
                }
            } else if (trait instanceof FluidTankCapabilityTrait tanks && isOutput(tanks)) {
                for (var tank : tanks.storages) {
                    FluidStack fluid = tank.getFluid().copy();
                    if (fluid.isEmpty()) {
                        continue;
                    }
                    int left = toAe2(ae2, fluid);
                    for (FluidTankCapabilityTrait hatch : fluidHatches) {
                        for (var hatchTank : hatch.storages) {
                            left -= hatchTank.fill(fluid.copyWithAmount(left), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                    tank.drain(fluid.getAmount() - left, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                }
            } else {
                for (OutputMover mover : OUTPUT_MOVERS) {
                    mover.move(trait, hatchTraits);
                }
            }
        }
    }

    /** Gives {@code stack} to the AE2 hatches as a recipe output; returns what they did not take. */
    private static ItemStack toAe2(List<ITrait> ae2, ItemStack stack) {
        int left = stack.getCount();
        for (ITrait trait : ae2) {
            for (var h : ((com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait) trait).getRecipeHandlerTraits()) {
                if (left > 0 && h.getRecipeCapability() == ItemRecipeCapability.CAP) {
                    Ingredient ingredient = stack.getComponentsPatch().isEmpty() ? Ingredient.of(stack.getItem())
                            : DataComponentIngredient.of(false, stack);
                    List<?> rest = h.handleRecipe(IO.OUT, null, List.of(new SizedIngredient(ingredient, left)), null, false);
                    left = rest == null ? 0 : rest.stream().mapToInt(r -> ((SizedIngredient) r).count()).sum();
                }
            }
        }
        return stack.copyWithCount(left);
    }

    /** Gives {@code fluid} to the AE2 hatches as a recipe output; returns the amount they did not take. */
    private static int toAe2(List<ITrait> ae2, FluidStack fluid) {
        int left = fluid.getAmount();
        for (ITrait trait : ae2) {
            for (var h : ((com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait) trait).getRecipeHandlerTraits()) {
                if (left > 0 && h.getRecipeCapability() == FluidRecipeCapability.CAP) {
                    List<?> rest = h.handleRecipe(IO.OUT, null,
                            List.of(new SizedFluidIngredient(FluidIngredient.of(fluid.copyWithAmount(1)), left)), null, false);
                    left = rest == null ? 0 : rest.stream().mapToInt(r -> ((SizedFluidIngredient) r).amount()).sum();
                }
            }
        }
        return left;
    }

    /** Whether the trait gives recipe outputs (one of its handlers is {@link IO#OUT}). */
    public static boolean isOutput(com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait trait) {
        return trait.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.OUT);
    }

    /**
     * Auto IO moves contents to and from the neighbouring blocks without asking the recipes: the controller would pull
     * the products out of an output hatch, or what an AE2 hatch holds, into its input slots, and hatches would trade
     * with one another. So on every forming, each side of the controller and of a Fab Core part that faces a block of
     * the structure gets MBD2's auto IO {@link IO#NONE}; sides that face out keep theirs. The hatches with a direction
     * move through {@link HatchAutoIO} instead, which locks those sides by itself.
     */
    public static void noAutoIOWithin(MBDMachine machine) {
        if (!(machine instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
            return;
        }
        Set<BlockPos> structure = new java.util.HashSet<>(controller.getMultiblockState().getCache());
        structure.add(controller.getPos()); // not in MBD2's cache
        structure.addAll(java.util.Arrays.asList(controller.getPartPositions()));
        structure.addAll(controller.getProxyWhileFormedPositions()); // casings that pass the controller's storage on
        List<MBDMachine> machines = new java.util.ArrayList<>();
        machines.add(controller);
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m && MachineNamespaces.covers(m)) {
                machines.add(m);
            }
        }
        for (MBDMachine m : machines) {
            Direction front = m.getFrontFacing().orElse(Direction.NORTH);
            for (com.lowdragmc.mbd2.common.trait.ITrait trait : m.getAdditionalTraits()) {
                if (trait instanceof com.lowdragmc.mbd2.common.trait.IAutoIOTrait autoIO && autoIO.getRuntimeAutoIO() != null) {
                    for (Direction side : Direction.values()) {
                        BlockPos next = m.getPos().relative(side);
                        if (structure.contains(next) || m.getLevel().getBlockEntity(next) instanceof com.lowdragmc.mbd2.api.blockentity.ProxyPartBlockEntity) {
                            autoIO.getRuntimeAutoIO().slot(front, side).set(IO.NONE); // MBD2 takes the front first
                        }
                    }
                }
            }
        }
    }

    /** Moves the elements of {@code list} that are in {@code first} to its front; keeps the order within both groups. */
    public static <T> void putFirst(List<T> list, Set<T> first) {
        list.sort(java.util.Comparator.comparingInt(h -> first.contains(h) ? 0 : 1));
    }

    // ---------------------------------------------------------------- the wrench

    private static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity().isSecondaryUseActive()
                || !event.getItemStack().is(WRENCHES)) {
            return;
        }
        Entry entry = get(level, event.getPos());
        if (entry == null || entry.variant().direction().isEmpty()) {
            return;
        }
        chooseDirection(level, event.getPos(), entry.variant().direction().get().equals(INPUT) ? OUTPUT : INPUT);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    // ---------------------------------------------------------------- swapping

    /** Turns the hatch at pos the given way; its contents stay. */
    public static boolean chooseDirection(Level level, BlockPos pos, String direction) {
        Entry entry = get(level, pos);
        if (entry == null || entry.variant().direction().isEmpty()
                || entry.variant().direction().get().equals(direction)) {
            return false;
        }
        Variant target = entry.settings().find(entry.variant().type(), direction);
        return target != null && target != entry.variant() && target.available() && swap(level, pos, BuiltInRegistries.BLOCK.get(target.block()), true);
    }

    /**
     * Replaces the block at pos by another, with the same block state properties where it has them. With keepContents,
     * the block entity's data goes into the new block's; otherwise it is dropped unseen (only used for empty blocks).
     * Nothing drops: the old block entity is removed before the block is.
     */
    public static boolean swap(Level level, BlockPos pos, Block target, boolean keepContents) {
        BlockState old = level.getBlockState(pos);
        if (old.is(target)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        CompoundTag data = keepContents && be != null ? be.saveCustomOnly(level.registryAccess()) : null;
        BlockState state = target.defaultBlockState();
        for (Property<?> property : old.getProperties()) {
            state = copy(old, state, property);
        }
        level.removeBlockEntity(pos);
        level.setBlockAndUpdate(pos, state);
        BlockEntity now = level.getBlockEntity(pos);
        if (data != null && now != null) {
            now.loadCustomOnly(data, level.registryAccess());
            now.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
        return true;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
    }

    /** Whether the block at pos holds items, fluids, energy or, through the content checks, anything else. */
    public static boolean hasContents(Level level, BlockPos pos) {
        var items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        if (items != null) {
            for (int i = 0; i < items.getSlots(); i++) {
                if (!items.getStackInSlot(i).isEmpty()) {
                    return true;
                }
            }
        }
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        if (fluids != null) {
            for (int i = 0; i < fluids.getTanks(); i++) {
                if (!fluids.getFluidInTank(i).isEmpty()) {
                    return true;
                }
            }
        }
        var energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (energy != null && energy.getEnergyStored() > 0) {
            return true;
        }
        return CONTENT_CHECKS.stream().anyMatch(check -> check.test(level, pos));
    }

    private static void set(List<Settings> files) {
        Map<ResourceLocation, Entry> loaded = new HashMap<>();
        files.forEach(s -> s.variants().forEach(v -> loaded.put(v.block(), new Entry(s, v))));
        byBlock = Map.copyOf(loaded);
    }

    private record Sync(List<Settings> files) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(FabCore.id("hatches"));
        static final StreamCodec<ByteBuf, Sync> CODEC = ByteBufCodecs.fromCodec(Settings.CODEC.listOf()).map(Sync::new, Sync::files);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "hatches");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            List<Settings> loaded = new ArrayList<>();
            files.forEach((file, json) -> Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read hatches {}: {}", file, error))
                    .ifPresent(loaded::add));
            set(loaded);
            FabCore.LOGGER.info("Loaded {} hatches", byBlock.size());
        }
    }
}

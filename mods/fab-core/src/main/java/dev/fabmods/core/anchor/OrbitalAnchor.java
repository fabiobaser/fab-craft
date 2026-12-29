package dev.fabmods.core.anchor;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineDropsEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachinePlacedEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.FormedCasings;
import dev.fabmods.core.multiblock.MachineScreens;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * The Orbital Anchor, the Multiblocked2 machine {@code fabcore:orbital_anchor}. It has no recipes: each phase takes its
 * items out of the hatches, then charges with at least a minimum power, and then the player can call a capsule with a
 * component of the next stage ({@link CapsuleLanding}); none comes down by itself. Energy charged stays charged: below
 * the minimum it only pauses (an MBD2 recipe would lose progress). The first capsule of a phase is free, each further
 * one costs energy alone, so a lost component never blocks the way on.
 *
 * <p>The minimum is what the hatches can give, so energy stores between generator and Anchor count (decided).
 */
public final class OrbitalAnchor {
    public static final ResourceLocation ID = FabCore.id("orbital_anchor");
    static final String TEXT = "fabcore.orbital_anchor.";
    /** The lamp at the tip of the mast, from the controller. */
    private static final int LAMP_UP = 17;
    private static final int LAMP_BACK = 2;

    private OrbitalAnchor() {
    }

    public static void register() {
        AnchorSettings.register();
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, OrbitalAnchor::onTick);
        NeoForge.EVENT_BUS.addListener(MachineDropsEvent.class, OrbitalAnchor::onDrops);
        NeoForge.EVENT_BUS.addListener(MachinePlacedEvent.class, OrbitalAnchor::onPlaced);
        FormedCasings.addPositions(ID, AnchorExtensions::finished);
        MachineScreens.setCenter(ID, AnchorScreen::center);
    }

    static boolean is(MBDMachine machine) {
        return machine.getDefinition().id().equals(ID);
    }

    // ---------------------------------------------------------------- the work

    private static void onTick(MachineTickEvent event) {
        AnchorSettings settings = AnchorSettings.get();
        if (settings == null || !is(event.getMachine()) || !(event.getMachine() instanceof MBDMultiblockMachine controller)
                || !controller.isFormed() || !(controller.getLevel() instanceof ServerLevel level)
                || (level.getGameTime() + controller.getPos().asLong()) % settings.interval() != 0) {
            return;
        }
        step(level, controller, settings);
    }

    /** One step of the machine, every {@link AnchorSettings#interval} ticks. */
    public static void step(ServerLevel level, MBDMultiblockMachine controller, AnchorSettings settings) {
        AnchorState state = AnchorState.of(controller);
        RecipeLogic logic = controller.getRecipeLogic();
        state.capsules.removeIf(c -> CapsuleRecords.found(level.getServer(), c));
        if (state.landing >= settings.phases().size()) {
            state.landing = -1;
        }
        if (state.landing >= 0) { // also while switched off: it is falling
            AnchorSettings.Capsule capsule = settings.phases().get(state.landing).capsule().orElse(null);
            AnchorState.Landed landed = capsule == null ? null
                    : CapsuleLanding.tick(level, controller, capsule, settings.accuracy(state.phase), settings);
            if (landed != null) {
                state.capsules.add(landed);
            }
            if (landed != null || capsule == null) {
                state.landing = -1;
            }
        }
        AnchorExtensions.Check extensions = AnchorExtensions.check(level, controller);
        FabricaEntity.tickAnchor(level, controller, state, settings);
        if (logic.isSuspend()) { // the power switch or redstone
            state.charging = false;
            state.power = 0;
            state.save(controller);
            blink(level, controller, false);
            return;
        }
        if (state.calling >= settings.phases().size() || state.calling >= 0 && settings.phases().get(state.calling).capsule().isEmpty()) {
            state.calling = -1;
        }
        AnchorSettings.Phase phase = state.phase < settings.phases().size() ? settings.phases().get(state.phase) : null;
        if (phase != null) {
            takeItems(controller, state, phase);
        }
        Component waiting = null;
        if (level.dimensionType().hasCeiling()) {
            waiting = Component.translatable(TEXT + "no_sky");
            stop(state);
        } else if (state.calling >= 0) {
            AnchorSettings.Phase called = settings.phases().get(state.calling);
            long energy = called.capsule().orElseThrow().energy();
            long taken = charge(controller, state, called.minPower(), energy - state.callCharge, settings);
            state.callCharge += taken;
            waiting = lowPower(state, called);
            if (state.callCharge >= energy && state.landing < 0) {
                state.landing = state.calling;
                state.calling = -1;
                state.callCharge = 0;
            }
        } else if (phase != null && extensions.built() < state.phase) {
            waiting = extensions.next() == null || extensions.block() == null ? Component.translatable(TEXT + "needs_blocks")
                    : Component.translatable(TEXT + "needs_blocks.next", extensions.missing(), extensions.block().getName(),
                            extensions.next().getX(), extensions.next().getY(), extensions.next().getZ());
            stop(state);
        } else if (phase != null && !delivered(state, phase)) {
            waiting = Component.translatable(TEXT + "needs_parts");
            stop(state);
        } else if (phase != null) {
            state.charge += charge(controller, state, phase.minPower(), phase.energy() - state.charge, settings);
            waiting = lowPower(state, phase);
            if (state.charge >= phase.energy() && state.landing < 0) {
                if (phase.capsule().isPresent()) {
                    state.free.add(state.phase);
                    CapsuleLanding.tell(level, controller.getPos(), settings.landing(), Component.translatable(TEXT + "ready"));
                }
                state.phase++;
                state.selected = -1;
                if (phase.ship()) {
                    state.ship = Math.max(1, level.getGameTime());
                }
                state.delivered.clear();
                state.charge = 0;
            }
        } else {
            stop(state);
        }
        state.save(controller);
        setStatus(logic, state.charging, waiting);
        blink(level, controller, state.charging);
    }

    private static void stop(AnchorState state) {
        state.charging = false;
        state.power = 0;
    }

    private static Component lowPower(AnchorState state, AnchorSettings.Phase phase) {
        return state.charging ? null : Component.translatable(TEXT + "low_power", number(phase.minPower()));
    }

    private static void setStatus(RecipeLogic logic, boolean charging, Component waiting) {
        if (charging) {
            logic.setStatus(RecipeLogic.Status.WORKING);
        } else if (waiting == null) {
            logic.setStatus(RecipeLogic.Status.IDLE);
        } else if (!logic.isWaiting() || !waiting.equals(logic.getWaitingReason())) {
            logic.setWaiting(waiting);
        }
    }

    /**
     * Takes energy out of the hatches for {@code interval} ticks: all but a small buffer, at least the minimum. Without
     * the minimum it takes nothing and stops, and starts again once the buffer is full, so it does not flicker.
     */
    private static long charge(MBDMultiblockMachine controller, AnchorState state, long minPower, long missing,
                               AnchorSettings settings) {
        if (missing <= 0) {
            stop(state);
            return 0;
        }
        List<ForgeEnergyCapabilityTrait> hatches = energyHatches(controller);
        long stored = 0;
        long capacity = 0;
        for (ForgeEnergyCapabilityTrait hatch : hatches) {
            stored += hatch.storage.getEnergyStored();
            capacity += hatch.storage.getMaxEnergyStored();
        }
        long least = minPower * settings.interval();
        long buffer = Math.max(least, Math.min(minPower * settings.buffer(), capacity / 2));
        if (stored < Math.min(missing, state.charging ? least : buffer)) {
            stop(state);
            return 0;
        }
        long take = Math.min(missing, Math.max(Math.min(least, stored), stored - buffer));
        long left = take;
        for (ForgeEnergyCapabilityTrait hatch : hatches) {
            left -= hatch.storage.extractEnergy((int) Math.min(left, hatch.storage.getEnergyStored()), false);
        }
        state.charging = true;
        state.power = (take - left) / settings.interval();
        return take - left;
    }

    private static List<ForgeEnergyCapabilityTrait> energyHatches(MBDMultiblockMachine controller) {
        List<ForgeEnergyCapabilityTrait> hatches = new ArrayList<>();
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine machine) {
                for (ITrait trait : machine.getAdditionalTraits()) {
                    if (trait instanceof ForgeEnergyCapabilityTrait energy
                            && energy.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.IN)) {
                        hatches.add(energy);
                    }
                }
            }
        }
        return hatches;
    }

    // ---------------------------------------------------------------- the deliveries

    static int missing(AnchorState state, AnchorSettings.Delivery delivery) {
        return Math.max(0, delivery.count() - state.delivered.getOrDefault(delivery.key(), 0));
    }

    static boolean delivered(AnchorState state, AnchorSettings.Phase phase) {
        return phase.deliveries().stream().allMatch(d -> missing(state, d) == 0);
    }

    /** Takes what the phase still misses out of the input hatches (AE2 hatches too). What is to be kept stays in them. */
    private static void takeItems(MBDMultiblockMachine controller, AnchorState state, AnchorSettings.Phase phase) {
        for (AnchorSettings.Delivery delivery : phase.deliveries()) {
            int missing = missing(state, delivery);
            List<?> left = List.of(new SizedIngredient(Ingredient.of(delivery.items().toArray(Item[]::new)), Math.max(1, missing)));
            for (IO io : missing > 0 ? List.of(IO.IN, IO.BOTH) : List.<IO>of()) {
                List<IRecipeHandler<?>> handlers = controller.getRecipeCapabilitiesProxy().get(io, ItemRecipeCapability.CAP);
                for (IRecipeHandler<?> handler : handlers == null ? List.<IRecipeHandler<?>>of() : handlers) {
                    if (left != null && !left.isEmpty()) {
                        left = handler.handleRecipe(IO.IN, null, left, null, delivery.keep());
                    }
                }
            }
            if (missing > 0) {
                int rest = left == null ? 0 : left.stream().mapToInt(o -> ((SizedIngredient) o).count()).sum();
                deliver(state, delivery, missing - rest);
            }
        }
    }

    private static void deliver(AnchorState state, AnchorSettings.Delivery delivery, int count) {
        if (count > 0) {
            state.delivered.merge(delivery.key(), count, Integer::sum);
        }
    }

    /** The Deliver button: takes what the phase still misses out of the player's inventory, or only looks at what is to be kept. */
    public static void deliverFrom(MBDMachine machine, Player player) {
        deliverFrom(machine, player, AnchorSettings.get());
    }

    public static void deliverFrom(MBDMachine machine, Player player, @org.jetbrains.annotations.Nullable AnchorSettings settings) {
        AnchorState state = AnchorState.of(machine);
        if (settings == null || state.phase >= settings.phases().size()) {
            return;
        }
        for (AnchorSettings.Delivery delivery : settings.phases().get(state.phase).deliveries()) {
            int missing = missing(state, delivery);
            for (int slot = 0; slot < player.getInventory().items.size() && missing > 0; slot++) {
                ItemStack stack = player.getInventory().items.get(slot);
                if (delivery.items().contains(stack.getItem())) {
                    int count = Math.min(missing, stack.getCount());
                    if (!delivery.keep()) {
                        stack.shrink(count);
                    }
                    deliver(state, delivery, count);
                    missing -= count;
                }
            }
        }
        player.getInventory().setChanged();
        state.save(machine);
    }

    // ---------------------------------------------------------------- calling a capsule

    /** The finished phases with a capsule. */
    static List<Integer> callable(AnchorState state, AnchorSettings settings) {
        return IntStream.range(0, Math.min(state.phase, settings.phases().size()))
                .filter(i -> settings.phases().get(i).capsule().isPresent()).boxed().toList();
    }

    /** The phase whose capsule the Call button brings, or -1: the chosen one, else the latest free one, else the latest. */
    static int selected(AnchorState state, AnchorSettings settings) {
        List<Integer> phases = callable(state, settings);
        if (phases.isEmpty() || phases.contains(state.selected)) {
            return phases.isEmpty() ? -1 : state.selected;
        }
        return phases.stream().filter(state.free::contains).reduce((a, b) -> b).orElse(phases.getLast());
    }

    /** The Other button: the capsule of the phase before, and after the first the latest again. */
    public static void selectNext(MBDMachine machine) {
        AnchorSettings settings = AnchorSettings.get();
        AnchorState state = AnchorState.of(machine);
        if (settings == null || state.calling >= 0) {
            return;
        }
        List<Integer> phases = callable(state, settings);
        if (phases.size() > 1) {
            state.selected = phases.get(Math.floorMod(phases.indexOf(selected(state, settings)) - 1, phases.size()));
            state.save(machine);
        }
    }

    /** Whether the capsule of the phase can be called now: the phase is done and no other call or landing is under way. */
    static boolean canCall(AnchorState state, int phase) {
        return phase >= 0 && phase < state.phase && state.calling < 0 && state.landing < 0;
    }

    /**
     * The Call button: brings the free first capsule of the phase at once, or starts to charge for another one, or gives
     * up the call (its energy is lost).
     */
    public static void toggleCall(MBDMachine machine, int phase) {
        AnchorState state = AnchorState.of(machine);
        if (canCall(state, phase) && state.free.contains(phase)) {
            if (machine.getLevel() == null || machine.getLevel().dimensionType().hasCeiling()) {
                return; // no sky: it stays free
            }
            state.free.remove(phase);
            state.landing = phase;
        } else if (canCall(state, phase)) {
            state.calling = phase;
        } else if (state.calling >= 0 && state.calling == phase) {
            state.calling = -1;
        } else {
            return;
        }
        state.callCharge = 0;
        state.save(machine);
    }

    // ---------------------------------------------------------------- the controller item keeps the progress

    private static void onDrops(MachineDropsEvent event) {
        MBDMachine machine = event.getMachine();
        if (!is(machine)) {
            return;
        }
        AnchorState state = AnchorState.of(machine);
        if (!state.started()) {
            return;
        }
        for (ItemStack drop : event.getDrops()) {
            if (BuiltInRegistries.ITEM.getKey(drop.getItem()).equals(ID)) {
                CompoundTag tag = new CompoundTag();
                tag.put(AnchorState.KEY, state.write());
                drop.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                drop.set(DataComponents.LORE, new ItemLore(List.of(itemText(state))));
                return;
            }
        }
    }

    private static Component itemText(AnchorState state) {
        AnchorSettings settings = AnchorSettings.get();
        if (settings == null || state.phase >= settings.phases().size()) {
            return Component.translatable(TEXT + "item.done", state.phase);
        }
        AnchorSettings.Phase phase = settings.phases().get(state.phase);
        return Component.translatable(TEXT + "item.phase", state.phase + 1, Component.translatable(phase.key()),
                percent(state.charge, phase.energy()));
    }

    private static void onPlaced(MachinePlacedEvent event) {
        MBDMachine machine = event.getMachine();
        CustomData data = event.getItemStack().get(DataComponents.CUSTOM_DATA);
        if (is(machine) && data != null && data.contains(AnchorState.KEY)
                && machine.getLevel() != null && !machine.getLevel().isClientSide()) {
            AnchorState state = AnchorState.read(data.copyTag().getCompound(AnchorState.KEY));
            stop(state);
            state.save(machine);
        }
    }

    // ---------------------------------------------------------------- the lamp

    /**
     * The lamp at the tip blinks once a second while the Anchor charges. It is part of the structure, so it changes
     * quietly: otherwise Multiblocked2 would form the Anchor again twice a second.
     */
    private static void blink(ServerLevel level, MBDMultiblockMachine controller, boolean charging) {
        Direction front = controller.getFrontFacing().orElse(Direction.NORTH);
        BlockPos pos = controller.getPos().above(LAMP_UP).relative(front.getOpposite(), LAMP_BACK);
        if (!level.isLoaded(pos)) {
            return;
        }
        BlockState lamp = level.getBlockState(pos);
        boolean lit = charging && level.getGameTime() % 20 < 10;
        if (!lamp.is(Blocks.REDSTONE_LAMP) || lamp.getValue(RedstoneLampBlock.LIT) == lit || !lit && level.hasNeighborSignal(pos)) {
            return;
        }
        FormedCasings.setQuietly(level, pos, lamp.setValue(RedstoneLampBlock.LIT, lit));
        if (lit) {
            level.scheduleTick(pos, Blocks.REDSTONE_LAMP, 15); // it goes out even if the Anchor breaks now
        }
    }

    // ---------------------------------------------------------------- numbers

    static int percent(long part, long whole) {
        return (int) (100.0 * part / whole);
    }

    /** 1,024 */
    static String number(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    /** 640, 9.9k: short enough to stand under a slot. */
    static String count(int value) {
        return value >= 1000 ? decimal(value / 1e3) + "k" : String.valueOf(value);
    }

    /** 12.5M, for the large sums of energy. */
    static String compact(long value) {
        if (value >= 1_000_000_000_000L) {
            return decimal(value / 1e12) + "T";
        }
        if (value >= 1_000_000_000L) {
            return decimal(value / 1e9) + "G";
        }
        if (value >= 1_000_000L) {
            return decimal(value / 1e6) + "M";
        }
        return value >= 10_000 ? decimal(value / 1e3) + "k" : number(value);
    }

    private static String decimal(double value) {
        String text = String.format(Locale.ROOT, "%.1f", Math.floor(value * 10) / 10);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }
}

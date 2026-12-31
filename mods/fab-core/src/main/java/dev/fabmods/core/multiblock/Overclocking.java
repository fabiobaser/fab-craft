package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.api.recipe.content.ContentModifier;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOnRecipeFinishEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineRecipeModifyEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * The Overclocking Hatch: circuits in its one slot make the machine it belongs to faster, each one less than the one
 * before, for more power. They are not used up. With n circuits of a kind the speed is 1 + bonus × √n, and a recipe
 * takes speed ^ {@code cost_exponent} times its power per tick; its ingredients and products stay the same.
 *
 * <p>Only recipes that take FE per tick get faster. If a machine has several of these hatches, only the fastest counts.
 * The bonus of each circuit and the exponent are data: {@code data/fabcore/overclocking/settings.json}. What fits into
 * the hatch is the item tag {@code fabcore:overclocking_circuits}.
 */
public final class Overclocking {
    /** The type of the hatch in {@link Hatches}. */
    public static final String HATCH_TYPE = "overclocking";
    public static final ResourceLocation SETTINGS = FabCore.id("settings");

    /**
     * @param costExponent the power per tick is the speed to the power of this; above 1, a recipe takes more in total
     * @param circuits     the bonus of the first circuit of each kind
     */
    public record Settings(double costExponent, Map<ResourceLocation, Double> circuits) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.doubleRange(0, 10).fieldOf("cost_exponent").forGetter(Settings::costExponent),
                Codec.unboundedMap(ResourceLocation.CODEC, Codec.doubleRange(0, 1000)).fieldOf("circuits")
                        .forGetter(Settings::circuits)
        ).apply(i, Settings::new));

        public double speed(ItemStack circuits) {
            double bonus = this.circuits.getOrDefault(BuiltInRegistries.ITEM.getKey(circuits.getItem()), 0.0);
            return 1 + bonus * Math.sqrt(circuits.getCount());
        }

        public double power(double speed) {
            return Math.pow(speed, costExponent);
        }
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Settings settings = new Settings(1, Map.of());
    /** The speed each machine's last recipe was modified for (server only). */
    private static final Map<MBDMachine, Double> APPLIED = new WeakHashMap<>();

    private Overclocking() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        // Before RepeatedColumns, so that it runs only as many recipes at once as the power of the faster ones allows.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, MachineRecipeModifyEvent.After.class, Overclocking::onRecipeModified);
        NeoForge.EVENT_BUS.addListener(MachineOnRecipeFinishEvent.class, Overclocking::onRecipeFinished);
    }

    public static Settings settings() {
        return settings;
    }

    private static boolean isHatch(MBDMachine machine) {
        Hatches.Entry entry = Hatches.get(machine.getDefinition().id());
        return entry != null && entry.variant().type().equals(HATCH_TYPE);
    }

    /** The speed the circuits in a hatch give. */
    private static double hatchSpeed(MBDMachine hatch) {
        double speed = 1;
        for (ITrait trait : hatch.getAdditionalTraits()) {
            if (trait instanceof ItemSlotCapabilityTrait items) {
                for (int slot = 0; slot < items.storage.getSlots(); slot++) {
                    speed = Math.max(speed, settings.speed(items.storage.getStackInSlot(slot)));
                }
            }
        }
        return speed;
    }

    /** The speed of the machine with its fastest Overclocking Hatch, 1 without one. */
    public static double speed(MBDMachine machine) {
        double speed = 1;
        if (machine instanceof MBDMultiblockMachine controller && controller.isFormed()) {
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof MBDMachine m && isHatch(m)) {
                    speed = Math.max(speed, hatchSpeed(m));
                }
            }
        }
        return speed;
    }

    /**
     * The recipe as the machine's circuits make it run; the recipe itself without any, or if it takes no FE per tick.
     * The power is that of the speed the recipe really reaches, since its duration is a whole number of ticks.
     */
    public static MBDRecipe apply(MBDMachine machine, MBDRecipe recipe) {
        return apply(recipe, speed(machine));
    }

    public static MBDRecipe apply(MBDRecipe recipe, double speed) {
        List<Content> energy = recipe.inputs.getOrDefault(ForgeEnergyRecipeCapability.CAP, List.of());
        if (speed <= 1 || recipe.duration <= 1 || energy.stream().noneMatch(c -> c.perTick)) {
            return recipe;
        }
        MBDRecipe copy = recipe.copy(ContentModifier.IDENTITY, false); // the registered recipe stays as it is
        copy.duration = (int) Math.max(1, Math.ceil(recipe.duration / speed - 1e-6));
        double power = settings.power((double) recipe.duration / copy.duration);
        List<Content> faster = new ArrayList<>();
        for (Content c : energy) {
            Object fe = c.perTick
                    ? (int) Math.min(Integer.MAX_VALUE, Math.round(ForgeEnergyRecipeCapability.CAP.of(c.content) * power))
                    : c.content;
            faster.add(new Content(fe, c.perTick, c.chance, c.tierChanceBoost, c.slotName, c.uiName));
        }
        copy.inputs.put(ForgeEnergyRecipeCapability.CAP, faster);
        return copy;
    }

    private static void onRecipeModified(MachineRecipeModifyEvent.After event) {
        MBDMachine machine = event.getMachine();
        MBDRecipe recipe = event.getRecipe();
        if (recipe == null || machine.getLevel() == null || machine.getLevel().isClientSide()
                || !MachineNamespaces.covers(machine)) {
            return;
        }
        double speed = speed(machine);
        APPLIED.put(machine, speed);
        MBDRecipe faster = apply(recipe, speed);
        if (faster != recipe) {
            event.setRecipe(faster);
        }
    }

    /** MBD2 repeats the last recipe as it was modified: after a change of the circuits it must be modified again. */
    private static void onRecipeFinished(MachineOnRecipeFinishEvent event) {
        MBDMachine machine = event.getMachine();
        if (machine.getLevel() == null || machine.getLevel().isClientSide() || !MachineNamespaces.covers(machine)) {
            return;
        }
        Double applied = APPLIED.get(machine);
        if (applied == null || applied != speed(machine)) {
            machine.getRecipeLogic().markLastRecipeDirty();
        }
    }

    /**
     * FE per tick the overclocked recipe takes if that is more than the machine and its energy hatches can hold
     * together, so that it can never start; otherwise 0.
     */
    static int neverEnough(MBDMultiblockMachine controller, MBDRecipe recipe) {
        long need = recipe.inputs.getOrDefault(ForgeEnergyRecipeCapability.CAP, List.of()).stream()
                .filter(c -> c.perTick).mapToLong(c -> ForgeEnergyRecipeCapability.CAP.of(c.content)).sum();
        List<ITrait> traits = new ArrayList<>(controller.getAdditionalTraits());
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m) {
                traits.addAll(m.getAdditionalTraits());
            }
        }
        long room = 0;
        for (ITrait trait : traits) {
            if (trait instanceof ForgeEnergyCapabilityTrait energy
                    && energy.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.IN)) {
                room += energy.storage.getMaxEnergyStored();
            }
        }
        return need > room ? (int) Math.min(Integer.MAX_VALUE, need) : 0;
    }

    /** The footer of the machine screen says only the speed; the Energy view has the rest ({@link #data}). */
    static Component chip(MBDMachine machine) {
        double speed = speed(machine);
        return speed <= 1 ? Component.empty()
                : MachineEnergy.takesEnergy(machine) ? Component.translatable("fabcore.machine.overclock.speed", number(speed))
                : Component.translatable("fabcore.machine.overclock.no_power");
    }

    /** What the Energy view tells about the machine's circuits: the stack, speed, power, and what makes up the use now. */
    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        double speed = speed(machine);
        if (speed <= 1 || !(machine instanceof MBDMultiblockMachine controller) || machine.getLevel() == null) {
            return tag;
        }
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine hatch && isHatch(hatch) && hatchSpeed(hatch) == speed) {
                for (ITrait trait : hatch.getAdditionalTraits()) {
                    if (trait instanceof ItemSlotCapabilityTrait items && !items.storage.getStackInSlot(0).isEmpty()) {
                        tag.put("item", items.storage.getStackInSlot(0).save(machine.getLevel().registryAccess()));
                    }
                }
            }
        }
        double power = settings.power(speed);
        int parallel = Math.max(1, RepeatedColumns.running(machine));
        tag.putString("speed", number(speed));
        tag.putString("power", number(power));
        tag.putInt("parallel", parallel);
        tag.putInt("base", (int) Math.round(MachineEnergy.use(machine) / power / parallel));
        if (machine.getRecipeLogic().getWaitingReason() != null
                && machine.getRecipeLogic().getWaitingReason().getContents() instanceof TranslatableContents t
                && t.getKey().equals(MachinePower.NOT_ENOUGH_STORAGE)) {
            tag.putString("problem", Component.Serializer.toJson(machine.getRecipeLogic().getWaitingReason(), machine.getLevel().registryAccess()));
        }
        return tag;
    }

    private static String number(double value) {
        String text = String.format(Locale.ROOT, "%.2f", value);
        return text.replaceAll("\\.?0+$", "");
    }

    /** The hatch's own screen ({@link HatchScreens}): the slot with its count, speed and power, and how the circuits add up. */
    static void describe(MBDMachine machine, UIElement contents, UIElement body) {
        contents.addClass("fab-circuits");
        Label count = new Label();
        count.addClass("fab-dim");
        count.bind(DataBindingBuilder.componentS2C(() -> {
            MachineTabs.Amount amount = MachineTabs.contents(machine.getLevel(), machine.getPos());
            return amount == null ? Component.empty() : Component.literal(amount.amount() + " / " + amount.capacity());
        }).build());
        contents.addChild(count);
        UIElement stats = MachineScreens.element("fab-stats");
        stats.addChildren(
                stat("fab-good", () -> Component.translatable("fabcore.machine.overclock.speed", number(hatchSpeed(machine)))),
                stat("fab-bad", () -> Component.translatable("fabcore.machine.overclock.power", number(settings.power(hatchSpeed(machine))))));
        UIElement text = MachineScreens.element("fab-overclocking-text");
        text.addChild(stats);
        for (int line = 1; line <= 2; line++) {
            text.addChild(new Label().setText(Component.translatable("fabcore.hatch.overclocking.line" + line)).addClass("fab-dim"));
        }
        body.addChild(text);
    }

    private static UIElement stat(String color, Supplier<Component> text) {
        UIElement stat = MachineScreens.element("fab-stat");
        Label label = new Label();
        label.addClass(color);
        label.bind(DataBindingBuilder.componentS2C(text).build());
        stat.addChild(label);
        return stat;
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "overclocking");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            JsonElement json = files.get(SETTINGS);
            if (json == null) {
                FabCore.LOGGER.error("No overclocking settings");
                return;
            }
            Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read overclocking {}: {}", SETTINGS, error))
                    .ifPresent(s -> settings = s);
        }
    }
}

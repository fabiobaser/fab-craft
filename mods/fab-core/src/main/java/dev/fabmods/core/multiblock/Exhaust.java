package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * The exhaust of burning machines. While such a machine works, its fumes leave through the Exhaust Ports in its
 * structure. An exhaust system (with Mekanism Diesel Generators: pipes, silencers and Exhaust Stacks in the open air)
 * leads them away; otherwise they collect around the machine and give the living entities near it status effects. A
 * machine works while its MBD2 state is {@value #WORKING_STATE}, the state in which its light and sound are on.
 *
 * <p>Which machines, and what their fumes do: {@code data/<namespace>/exhaust/<name>.json}, so a modpack can change it.
 * Without a {@link Tracer} (Mekanism Diesel Generators is not installed) no exhaust system can be built, so the fumes
 * do nothing.
 */
public final class Exhaust {
    /** A status effect the fumes give, renewed every {@code interval} ticks while they escape. */
    public record Effect(Holder<MobEffect> effect, int duration, int amplifier) {
        public static final Codec<Effect> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(Effect::effect),
                Codec.INT.optionalFieldOf("duration", 120).forGetter(Effect::duration),
                Codec.INT.optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier)
        ).apply(i, Effect::new));
    }

    /**
     * @param machine  the machine definition's ID
     * @param radius   how far from where the fumes escape living entities get the effects, in blocks
     * @param interval ticks between two checks of the exhaust system (and two doses of the effects)
     * @param smoke    how much smoke rises while the machine works: 1 is the default, 0 none; at the stacks at most 1
     * @param effects  what the fumes give
     */
    public record Settings(ResourceLocation machine, double radius, int interval, double smoke, List<Effect> effects) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Settings::machine),
                Codec.DOUBLE.optionalFieldOf("radius", 5.0).forGetter(Settings::radius),
                Codec.intRange(1, 1200).optionalFieldOf("interval", 20).forGetter(Settings::interval),
                Codec.doubleRange(0, 10).optionalFieldOf("smoke", 1.0).forGetter(Settings::smoke),
                Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(Settings::effects)
        ).apply(i, Settings::new));
    }

    /**
     * What an exhaust system does with the fumes of one port.
     *
     * @param polluting whether fumes escape (no stack, a stack under a roof, or an open pipe)
     * @param sources   where they escape: the port, the open pipes or the stacks under a roof
     * @param stacks    the stacks the fumes reach
     */
    public record Result(boolean polluting, List<BlockPos> sources, List<BlockPos> stacks) {
        /** No exhaust system: the fumes escape at the port. */
        public static Result open(BlockPos port) {
            return new Result(true, List.of(port.above()), List.of());
        }
    }

    /** Follows the exhaust system on top of a port. */
    public interface Tracer {
        Result trace(ServerLevel level, BlockPos port);

        /** Lets the stacks smoke as much as {@code smoke} (0 to 1; 0: not at all, the machine does not work). */
        void smoke(ServerLevel level, List<BlockPos> stacks, double smoke);
    }

    /** The name of the MBD2 state of a machine that works (its light and sound are on). */
    public static final String WORKING_STATE = "working";
    /** A machine counts as working for this many ticks after its state was {@value #WORKING_STATE}. */
    public static final int GRACE_TICKS = 10;
    /** Ticks between two puffs of smoke where the fumes escape. */
    public static final int PUFF_TICKS = 2;

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Settings> settings = Map.of();
    @Nullable
    private static Tracer tracer;
    /** Game time each machine was last in its working state. */
    private static final Map<MBDMultiblockMachine, Long> LAST_WORKED = new WeakHashMap<>();
    /** The stacks each machine's fumes reached at the last check, so their smoke stops when the system changes. */
    private static final Map<MBDMultiblockMachine, List<BlockPos>> LAST_STACKS = new WeakHashMap<>();
    /** Where each machine's fumes escaped at the last check: the smoke rises there between the checks. */
    private static final Map<MBDMultiblockMachine, List<BlockPos>> LAST_SOURCES = new WeakHashMap<>();

    private Exhaust() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, Exhaust::onTick);
    }

    /** Sets how exhaust systems are followed (compat/mdg); null: there are none. */
    public static void setTracer(@Nullable Tracer t) {
        tracer = t;
    }

    @Nullable
    public static Tracer tracer() {
        return tracer;
    }

    @Nullable
    public static Settings get(ResourceLocation machine) {
        return settings.get(machine);
    }

    private static void onTick(MachineTickEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine machine)
                || !(machine.getLevel() instanceof ServerLevel level) || tracer == null) {
            return;
        }
        Settings s = get(machine.getDefinition().id());
        if (s == null) {
            return;
        }
        long now = level.getGameTime();
        if (machine.isFormed() && WORKING_STATE.equals(machine.getMachineStateName())) {
            LAST_WORKED.put(machine, now);
        }
        if ((now + machine.getPos().asLong()) % s.interval() == 0) {
            check(machine, level, s);
        } else if (now % PUFF_TICKS == 0 && working(machine, now)) {
            for (BlockPos source : LAST_SOURCES.getOrDefault(machine, List.of())) {
                smoke(level, source, s);
            }
        }
    }

    private static boolean working(MBDMultiblockMachine machine, long now) {
        return machine.isFormed() && worked(LAST_WORKED.get(machine), now, GRACE_TICKS);
    }

    /** One check of the machine's exhaust: smoke at its stacks, and the fumes' effects where they escape. */
    public static void check(MBDMultiblockMachine machine, ServerLevel level, Settings s) {
        Tracer t = tracer;
        if (t == null) {
            return;
        }
        boolean working = working(machine, level.getGameTime());
        List<BlockPos> stacks = new ArrayList<>();
        List<BlockPos> sources = new ArrayList<>();
        if (machine.isFormed()) {
            for (BlockPos port : ports(machine, level)) {
                Result r = t.trace(level, port);
                stacks.addAll(r.stacks());
                if (r.polluting()) {
                    sources.addAll(r.sources());
                }
            }
        }
        List<BlockPos> before = LAST_STACKS.getOrDefault(machine, List.of());
        List<BlockPos> gone = before.stream().filter(p -> !stacks.contains(p)).toList();
        if (!gone.isEmpty()) {
            t.smoke(level, gone, 0);
        }
        t.smoke(level, stacks, working ? Math.min(1.0, s.smoke()) : 0);
        LAST_STACKS.put(machine, List.copyOf(stacks));
        LAST_SOURCES.put(machine, List.copyOf(sources));
        if (working) {
            for (BlockPos source : sources) {
                smoke(level, source, s);
                harm(level, source, s);
            }
        }
    }

    /** Whether a machine that last worked at {@code last} (null: never) still counts as working at {@code now}. */
    public static boolean worked(@Nullable Long last, long now, int grace) {
        return last != null && now - last <= grace;
    }

    /** The Exhaust Ports in the machine's formed structure. */
    public static List<BlockPos> ports(MBDMultiblockMachine machine, ServerLevel level) {
        List<BlockPos> ports = new ArrayList<>();
        for (BlockPos pos : machine.getMultiblockState().getCache()) {
            if (level.getBlockState(pos).getBlock() instanceof ExhaustPortBlock) {
                ports.add(pos.immutable());
            }
        }
        return ports;
    }

    /**
     * One puff of the fumes where they escape, sent every {@value #PUFF_TICKS} ticks while the machine works: a thick
     * column rising from the source, and a haze that spreads over the radius and sinks around the machine.
     */
    public static void smoke(ServerLevel level, BlockPos source, Settings s) {
        if (s.smoke() <= 0) {
            return;
        }
        var random = level.getRandom();
        double x = source.getX() + 0.5;
        double y = source.getY() + 0.1;
        double z = source.getZ() + 0.5;
        int column = Math.max(1, (int) Math.round(3 * s.smoke()));
        for (int i = 0; i < column; i++) { // count 0: the three values are the particle's speed
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x + (random.nextDouble() - 0.5) * 0.5, y,
                    z + (random.nextDouble() - 0.5) * 0.5, 0, (random.nextDouble() - 0.5) * 0.02,
                    0.06 + random.nextDouble() * 0.05, (random.nextDouble() - 0.5) * 0.02, 1.0);
        }
        double spread = s.radius() * 0.5;
        int haze = (int) Math.round(2 * s.smoke());
        if (haze > 0) {
            level.sendParticles(ParticleTypes.SMOKE, x, y - 1.0, z, haze * 2, spread, 1.0, spread, 0.002);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y - 1.0, z, haze, spread, 1.0, spread, 0.002);
        }
        if (random.nextFloat() < 0.15 * s.smoke()) { // now and then a tall, slow plume
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0, 0, 0.07, 0, 1.0);
        }
    }

    /** The fumes' effects on every living entity within the radius of where they escape. */
    public static void harm(ServerLevel level, BlockPos source, Settings s) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(source).inflate(s.radius()))) {
            for (Effect effect : s.effects()) {
                e.addEffect(new MobEffectInstance(effect.effect(), effect.duration(), effect.amplifier(), true, true));
            }
        }
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "exhaust");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Settings> loaded = new HashMap<>();
            files.forEach((file, json) -> Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read exhaust {}: {}", file, error))
                    .ifPresent(s -> loaded.put(s.machine(), s)));
            settings = Map.copyOf(loaded);
            FabCore.LOGGER.info("Loaded {} machines with exhaust", loaded.size());
        }
    }
}

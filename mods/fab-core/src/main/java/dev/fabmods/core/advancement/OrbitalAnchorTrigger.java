package dev.fabmods.core.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code fabcore:orbital_anchor}: the player is within {@code range} blocks of a formed Orbital Anchor that has finished
 * at least {@code phases} phases, and with {@code ship} also has brought the ship all the way down.
 */
public class OrbitalAnchorTrigger extends SimpleCriterionTrigger<OrbitalAnchorTrigger.Instance> {
    public record Instance(Optional<ContextAwarePredicate> player, int phases, boolean ship, int range) implements SimpleInstance {
        private static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("phases", 0).forGetter(Instance::phases),
                Codec.BOOL.optionalFieldOf("ship", false).forGetter(Instance::ship),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("range", 128).forGetter(Instance::range)
        ).apply(i, Instance::new));
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, int phases, boolean shipDown, double distance) {
        trigger(player, i -> phases >= i.phases() && (shipDown || !i.ship()) && distance <= i.range());
    }
}

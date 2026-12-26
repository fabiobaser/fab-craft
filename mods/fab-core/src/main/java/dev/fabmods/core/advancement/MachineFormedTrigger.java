package dev.fabmods.core.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code fabcore:machine_formed}: the player is near a formed multiblock. {@code machine} is the ID of a Multiblocked2
 * machine, or of a machine of Mekanism Diesel Generators ({@code mekanismdieselgenerators:genset6}), which counts when
 * the player forms or uses it. {@code range} is the distance from the controller in blocks.
 */
public class MachineFormedTrigger extends SimpleCriterionTrigger<MachineFormedTrigger.Instance> {
    public record Instance(Optional<ContextAwarePredicate> player, ResourceLocation machine, int range) implements SimpleInstance {
        private static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Instance::machine),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("range", 32).forGetter(Instance::range)
        ).apply(i, Instance::new));
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, ResourceLocation machine, double distance) {
        trigger(player, instance -> instance.machine().equals(machine) && distance <= instance.range());
    }
}

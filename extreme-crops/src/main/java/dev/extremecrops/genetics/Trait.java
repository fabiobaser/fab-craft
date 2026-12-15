package dev.extremecrops.genetics;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum Trait implements StringRepresentable {
    NONE("none"),
    NOCTURNAL("nocturnal"),
    LUMINOUS("luminous"),
    DOUBLE_HARVEST("double_harvest"),
    FRUGAL("frugal");

    public static final Codec<Trait> CODEC = StringRepresentable.fromEnum(Trait::values);

    private final String id;

    Trait(String id) {
        this.id = id;
    }

    /** Every trait is recessive, so it only shows when purebred. */
    public static Trait express(AllelePair<Trait> alleles) {
        return alleles.isPurebred() ? alleles.first() : NONE;
    }

    public Component displayName() {
        return Component.translatable("trait.extremecrops." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}

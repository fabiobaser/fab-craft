package dev.extremecrops.genetics;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum Climate implements StringRepresentable {
    COLD("cold"),
    TEMPERATE("temperate"),
    HOT("hot");

    public static final Codec<Climate> CODEC = StringRepresentable.fromEnum(Climate::values);

    private final String id;

    Climate(String id) {
        this.id = id;
    }

    /** Temperate is dominant. Cold and hot only show when purebred; together they even out to temperate. */
    public static Climate express(AllelePair<Climate> alleles) {
        return alleles.isPurebred() ? alleles.first() : TEMPERATE;
    }

    public Component displayName() {
        return Component.translatable("climate.extremecrops." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}

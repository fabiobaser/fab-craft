package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Settings that belong to no layer: {@code data/fabores/fabores/settings/default.json}.
 *
 * @param vanillaOreVeins whether Minecraft's own large veins of copper and iron (with granite and tuff) generate
 */
public record Settings(boolean vanillaOreVeins) {
    public static final ResourceKey<Registry<Settings>> REGISTRY = ResourceKey.createRegistryKey(FabOres.id("settings"));
    private static final ResourceKey<Settings> DEFAULT = ResourceKey.create(REGISTRY, FabOres.id("default"));

    public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("vanilla_ore_veins").forGetter(Settings::vanillaOreVeins)
    ).apply(i, Settings::new));

    public static Settings get(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(REGISTRY).getOrThrow(DEFAULT).value();
    }
}

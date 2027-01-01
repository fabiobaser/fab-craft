package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Nothing to set: the veins are a registry of their own. It lists their ores as ore features, which are never placed, for mods that
 * read from the features what the world has, such as Calculator Cirrus.
 */
public final class VeinConfiguration implements FeatureConfiguration {
    public static final Codec<VeinConfiguration> CODEC = Codec.unit(VeinConfiguration::new);

    @Override
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? Stream.empty() : server.registryAccess().lookup(Vein.REGISTRY).stream()
                .flatMap(veins -> ores(veins.listElements().map(Holder::value)));
    }

    public static Stream<ConfiguredFeature<?, ?>> ores(Stream<Vein> veins) {
        List<OreConfiguration.TargetBlockState> ores = veins.flatMap(vein -> vein.ores().blocks()).distinct()
                .map(Block::defaultBlockState).map(ore -> OreConfiguration.target(AlwaysTrueTest.INSTANCE, ore)).toList();
        return ores.isEmpty() ? Stream.empty() : Stream.of(new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(ores, 1)));
    }
}

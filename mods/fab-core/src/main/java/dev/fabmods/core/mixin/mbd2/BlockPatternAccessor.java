package dev.fabmods.core.mixin.mbd2;

import com.lowdragmc.mbd2.api.pattern.BlockPattern;
import com.lowdragmc.mbd2.api.pattern.TraceabilityPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** What a multiblock takes at each place of its structure. */
@Mixin(value = BlockPattern.class, remap = false)
public interface BlockPatternAccessor {
    @Accessor("blockMatches")
    TraceabilityPredicate[][][] fabcore$blockMatches();
}

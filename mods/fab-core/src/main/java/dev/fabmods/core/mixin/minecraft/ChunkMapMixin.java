package dev.fabmods.core.mixin.minecraft;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 1.21.1 can hang forever at "Saving worlds". The task that unloads a chunk queues itself again while something
 * is generated around the chunk, even if the chunk is in use again and there is nothing left to unload. A stopping server
 * works on that queue until it is empty, and the generation waits for the same thread.
 *
 * <p>Such a task is dropped here. It could not unload anything, and the game queues a new one when the chunk is released
 * again.
 */
@Mixin(ChunkMap.class)
abstract class ChunkMapMixin {
    @Shadow
    @Final
    private Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads;

    @Inject(method = "scheduleUnload", at = @At("HEAD"), cancellable = true)
    private void fabcore$dropStaleUnload(long chunkPos, ChunkHolder chunkHolder, CallbackInfo callback) {
        if (this.pendingUnloads.get(chunkPos) != chunkHolder) {
            callback.cancel();
        }
    }
}

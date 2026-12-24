package com.newuniverse.nusmp.mixin;

import com.newuniverse.nusmp.labyrinth.mega.EmptyChunks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Empty Mega-Dungeon chunks are not stored: a null tag removes the entry from the region file. See {@link EmptyChunks}. */
@Mixin(ChunkMap.class)
public abstract class ChunkMapEmptyMixin {
    @Shadow @Final ServerLevel level;

    @ModifyArg(method = "save(Lnet/minecraft/world/level/chunk/ChunkAccess;)Z", index = 1, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkMap;write(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/nbt/CompoundTag;)Ljava/util/concurrent/CompletableFuture;"))
    private CompoundTag anime_multiverse$skipEmpty(CompoundTag tag) {
        return EmptyChunks.filter(this.level, tag);
    }
}

package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.vfx.client.VfxManager;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Tensura projectile that is hidden behind the new look of a spell ({@code !shot}) does not show its own burst of particles where it hits either. */
@Mixin(ClientPacketListener.class)
public abstract class HiddenShotHitMixin {
    @Inject(method = "handleParticleEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER), cancellable = true)
    private void nusmp$hiddenHit(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        if (VfxManager.get().hiddenHit(packet.getX(), packet.getY(), packet.getZ())) ci.cancel();
    }
}

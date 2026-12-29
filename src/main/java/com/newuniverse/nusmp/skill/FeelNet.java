package com.newuniverse.nusmp.skill;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

/**
 * Why (5.72.0): the weight of a big hit (Susano'o's awakening, the fourth-hit slam, the Space-Time Tear): one packet to players within 48 blocks of the point, which shakes the camera (the existing VfxShake,
 * falling off with distance) and pinches the field of view for a few ticks (the "hit-stop" feel; the game itself is not paused). Sent only on those events (a few per minute at most), bounded power and length.
 */
public final class FeelNet {
    private FeelNet() {}

    public static volatile Consumer<Impact> client;

    /** {@code power} in tenths (0..40), {@code ticks} 0..40, {@code pinch} in tenths of a degree of FOV (0..150). */
    public record Impact(double x, double y, double z, int power, int ticks, int pinch) implements CustomPacketPayload {
        public static final Type<Impact> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "feel_impact"));
        public static final StreamCodec<FriendlyByteBuf, Impact> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeDouble(p.x()); b.writeDouble(p.y()); b.writeDouble(p.z()); b.writeByte(p.power()); b.writeByte(p.ticks()); b.writeShort(p.pinch()); },
                b -> new Impact(b.readDouble(), b.readDouble(), b.readDouble(), Math.max(0, Math.min(40, b.readByte())), Math.max(0, Math.min(40, b.readByte())), Math.max(0, Math.min(150, b.readShort()))));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Impact.TYPE, Impact.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { Consumer<Impact> c = client; if (c != null) c.accept(p); }));
    }

    /** power 1 = noticeable, 3 = huge; pinch in degrees. */
    public static void impact(ServerLevel level, Vec3 at, float power, int ticks, float pinchDeg) {
        PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, 48.0, new Impact(at.x, at.y, at.z, Math.round(power * 10), ticks, Math.round(pinchDeg * 10)));
    }
}

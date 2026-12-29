package com.newuniverse.nusmp.skill;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

/**
 * Why (5.69.0): the Sharingan eyes are drawn on the face for everyone who can see the owner. One tiny server-to-client packet: (entity id, state). State 0 = none, 1..3 = tomoe, 4 = Mangekyo right eye only,
 * 5 = left only, 6 = both; plus 16 while Susano'o is up. Sent only when the state changes, and again every 10 s while it is not 0 (so a player who starts to see the owner gets it). At most one packet per owner per change, to nearby players only.
 * No client class here: the client sets {@link #client}.
 */
public final class SharinganNet {
    private SharinganNet() {}

    public static volatile Consumer<Eyes> client;

    public record Eyes(int entity, int state) implements CustomPacketPayload {
        public static final Type<Eyes> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "sharingan_eyes"));
        public static final StreamCodec<FriendlyByteBuf, Eyes> STREAM_CODEC = StreamCodec.of((buf, p) -> { buf.writeVarInt(p.entity()); buf.writeByte(p.state()); },
                buf -> new Eyes(buf.readVarInt(), buf.readByte() & 31));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Eyes.TYPE, Eyes.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            Consumer<Eyes> c = client;
            if (c != null) c.accept(p);
        }));
    }

    static void send(ServerPlayer p, int state) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Eyes(p.getId(), state)); }
}

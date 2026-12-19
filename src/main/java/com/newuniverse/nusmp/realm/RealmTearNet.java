package com.newuniverse.nusmp.realm;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Why (5.76.0): the realm tears and gates (Witches' Forest, Hidden Sea Temple) are drawn as real rifts, like the dungeon rifts, not only as sparks. The server already decides where tears are; this sends
 * the ones near a player to that player: at most {@link #MAX} entries (the server's own tear cap), once a second, only while there is one near, to that player only. The client keeps them and lets a list
 * lapse when no new one arrives for three seconds. The data is checked on read (count, realm id), and the client only draws.
 */
public final class RealmTearNet {
    private RealmTearNet() {}

    public static final int MAX = RealmRules.MAX_TEARS;
    public static volatile Consumer<Tears> client;

    /** One tear: realm id (0 witches, 1 sea), world position, gate flag, ticks it still has to live. */
    public record Entry(int realm, float x, float y, float z, boolean gate, int left) {}

    public record Tears(List<Entry> list) implements CustomPacketPayload {
        public static final Type<Tears> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "realm_tears"));
        public static final StreamCodec<FriendlyByteBuf, Tears> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.list().size());
            for (Entry e : p.list()) { buf.writeByte(e.realm()); buf.writeFloat(e.x()); buf.writeFloat(e.y()); buf.writeFloat(e.z()); buf.writeBoolean(e.gate()); buf.writeVarInt(e.left()); }
        }, buf -> {
            int n = Math.min(buf.readVarInt(), MAX);
            List<Entry> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(new Entry(buf.readByte() & 1, buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), Math.max(0, buf.readVarInt())));
            return new Tears(l);
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Tears.TYPE, Tears.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            Consumer<Tears> c = client;
            if (c != null) c.accept(p);
        }));
    }

    static void send(ServerPlayer p, List<Entry> list) { if (!list.isEmpty()) PacketDistributor.sendToPlayer(p, new Tears(list)); }
}

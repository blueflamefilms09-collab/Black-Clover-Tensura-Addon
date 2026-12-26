package com.newuniverse.nusmp.arc.nameless;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

/**
 * Why: the Veldanava menu talks over two tiny packets and the server decides everything. DOWN, only to the winner: {@link Offer} (how many picks are pending and which pool entries they own / can
 * have, as two bitmasks; the names are the shared {@link NamelessLoot#POOL}). UP: {@link Pick}, one index; the sender must be a real player with a pick pending, the index is range-checked, the skill
 * must exist and not be owned, and asks are rate limited ({@link NamelessLoot#MIN_GAP_TICKS}); anything else is dropped without a word. The client hook is a plain {@code Consumer} set by the client class, so
 * this common file names no client class. Cost: one packet of about 30 bytes per win / login with a pending pick, one per click.
 */
public final class NamelessNet {
    private NamelessNet() {}

    /** Set by the client at start-up; null on a dedicated server. */
    public static volatile Consumer<Offer> clientOffer;

    /** {@code host}: who waits in the hall (hall.HallRules). {@code step}: the difficulty the pick was won on; {@code great}: the last skill is the extra one of a great fight; {@code skills}: the offered pool entries, empty = the old list screen. */
    public record Offer(int pending, long owned, long available, int step, boolean great, int[] skills, int host) implements CustomPacketPayload {
        public Offer(int pending, long owned, long available, int step, boolean great, int[] skills) { this(pending, owned, available, step, great, skills, 0); }
        public static final Type<Offer> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "nameless_offer"));
        public static final StreamCodec<FriendlyByteBuf, Offer> STREAM_CODEC = StreamCodec.of((buf, o) -> {
            buf.writeByte(o.pending());
            buf.writeLong(o.owned());
            buf.writeLong(o.available());
            buf.writeByte(o.step()); buf.writeBoolean(o.great()); buf.writeByte(o.skills().length); for (int i : o.skills()) buf.writeByte(i); buf.writeByte(o.host());
        }, buf -> { int n = buf.readByte(); long own = buf.readLong(), av = buf.readLong(); int step = buf.readByte(); boolean great = buf.readBoolean(); int[] s = new int[Math.max(0, Math.min(8, buf.readByte()))]; for (int i = 0; i < s.length; i++) s[i] = buf.readByte(); return new Offer(n, own, av, step, great, s, buf.readByte()); });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Pick(int index) implements CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "nameless_pick"));
        public static final StreamCodec<FriendlyByteBuf, Pick> STREAM_CODEC = StreamCodec.of((buf, p) -> buf.writeByte(p.index()), buf -> new Pick(buf.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void send(ServerPlayer p, Offer o) { if (p.connection != null) PacketDistributor.sendToPlayer(p, o); }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("3").optional();
        r.playToServer(Pick.TYPE, Pick.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) NamelessReward.onPick(sp, payload.index()); }));
        r.playToClient(Offer.TYPE, Offer.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<Offer> c = clientOffer; if (c != null) c.accept(payload); }));
    }
}

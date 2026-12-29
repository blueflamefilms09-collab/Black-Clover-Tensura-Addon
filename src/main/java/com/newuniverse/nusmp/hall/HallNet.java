package com.newuniverse.nusmp.hall;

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

/** The two packets of the hall with grimoires and relics (skills have their own, arc.nameless.NamelessNet). DOWN, only to the player who looks: at most five ids and one short line each. UP: the number of a stand; the server checks everything ({@link HallServer#pick}). */
public final class HallNet {
    private HallNet() {}

    /** Set by the client at start-up; null on a dedicated server. */
    public static volatile Consumer<Offer> clientOffer;

    /** {@code answer}: a stand that was given, or LOOK, NO, CLOSED of {@link HallRules}; {@code ids}: relic ids, or COVER:MAGIC; {@code sides}: what the left corner says. */
    public record Offer(int kind, int host, int answer, List<String> ids, List<String> sides) implements CustomPacketPayload {
        public static final Type<Offer> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hall_offer"));
        public static final StreamCodec<FriendlyByteBuf, Offer> STREAM_CODEC = StreamCodec.of((buf, o) -> {
            buf.writeByte(o.kind()); buf.writeByte(o.host()); buf.writeByte(o.answer()); buf.writeByte(o.ids().size());
            for (int i = 0; i < o.ids().size(); i++) { buf.writeUtf(o.ids().get(i), 96); buf.writeUtf(o.sides().get(i), 96); }
        }, buf -> {
            int kind = buf.readByte(), host = buf.readByte(), answer = buf.readByte(), n = Math.max(0, Math.min(HallRules.MAX, buf.readByte())); List<String> ids = new ArrayList<>(), sides = new ArrayList<>();
            for (int i = 0; i < n; i++) { ids.add(buf.readUtf(96)); sides.add(buf.readUtf(96)); }
            return new Offer(kind, host, answer, ids, sides);
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Pick(int index) implements CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hall_pick"));
        public static final StreamCodec<FriendlyByteBuf, Pick> STREAM_CODEC = StreamCodec.of((buf, p) -> buf.writeByte(p.index()), buf -> new Pick(buf.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    static boolean reaches(ServerPlayer p) { return p.connection != null && !(p instanceof net.neoforged.neoforge.common.util.FakePlayer) && p.connection.hasChannel(Offer.TYPE); }
    static void send(ServerPlayer p, Offer o) { if (reaches(p)) PacketDistributor.sendToPlayer(p, o); }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Pick.TYPE, Pick.STREAM_CODEC, (o, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) HallServer.pick(p, o.index()); }));
        r.playToClient(Offer.TYPE, Offer.STREAM_CODEC, (o, ctx) -> ctx.enqueueWork(() -> { Consumer<Offer> c = clientOffer; if (c != null) c.accept(o); }));
    }
}

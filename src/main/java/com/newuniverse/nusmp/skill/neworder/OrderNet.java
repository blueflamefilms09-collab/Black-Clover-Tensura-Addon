package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.skill.NewOrderRuntime;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

/**
 * The small packets of New Order: UP {@link Pick} (the rule chosen on the wheel or in the Orders, or one to drop), DOWN {@link Seals} (what stands in the owner's own seals) and DOWN {@link Full} (no seal is free: ask which rule to drop). The server checks every pick (alive, owns the skill, the
 * rule is open, at most one pick in four ticks). Worst case: one packet of about 20 bytes each way per change, only to the owner.
 */
public final class OrderNet {
    private OrderNet() {}

    public static volatile Consumer<Seals> clientSeals;
    public static volatile Consumer<Full> clientFull;

    /** {@code shape}: the form to speak it in, -1 = as it is turned now. */
    public record Pick(int rule, boolean drop, int shape) implements CustomPacketPayload {
        public Pick(int rule, boolean drop) { this(rule, drop, -1); }
        public static final Type<Pick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "order_pick"));
        public static final StreamCodec<FriendlyByteBuf, Pick> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.rule); b.writeBoolean(p.drop); b.writeByte(p.shape); }, b -> new Pick(b.readByte(), b.readBoolean(), b.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Every seal that fits this rule is taken. The answer is an ordinary {@link Pick} that drops one. */
    public record Full(int rule) implements CustomPacketPayload {
        public static final Type<Full> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "order_full"));
        public static final StreamCodec<FriendlyByteBuf, Full> STREAM_CODEC = StreamCodec.of((b, p) -> b.writeByte(p.rule), b -> new Full(b.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** One seal: the rule in it (-1 = none) and its shape, the ticks it still has and had (0 = until dropped), the ticks an empty seal still rests. */
    public record Seal(int rule, int shape, int left, int total, int rest) {
        public static final Seal EMPTY = new Seal(-1, 0, 0, 0, 0);
    }

    public record Seals(Seal[] seals) implements CustomPacketPayload {
        public static final int COUNT = OrderRules.GREAT_SLOTS + OrderRules.SMALL_SLOTS;
        public static final Type<Seals> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "order_seals"));
        public static final StreamCodec<FriendlyByteBuf, Seals> STREAM_CODEC = StreamCodec.of(
                (b, p) -> { for (Seal s : p.seals) { b.writeByte(s.rule); b.writeByte(s.shape); b.writeVarInt(s.left); b.writeVarInt(s.total); b.writeVarInt(s.rest); } },
                b -> {
                    Seal[] s = new Seal[COUNT];
                    for (int i = 0; i < COUNT; i++) s[i] = new Seal(b.readByte(), b.readByte(), b.readVarInt(), b.readVarInt(), b.readVarInt());
                    return new Seals(s);
                });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** DOWN: what the game rules say the client should draw. */
    public record Looks(boolean ownRings) implements CustomPacketPayload {
        public static final Type<Looks> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "order_looks"));
        public static final StreamCodec<FriendlyByteBuf, Looks> STREAM_CODEC = StreamCodec.of((b, p) -> b.writeBoolean(p.ownRings), b -> new Looks(b.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("3").optional();
        r.playToServer(Pick.TYPE, Pick.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) NewOrderRuntime.pick(sp, p.rule(), p.drop(), p.shape()); }));
        r.playToClient(Seals.TYPE, Seals.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { Consumer<Seals> c = clientSeals; if (c != null) c.accept(p); }));
        r.playToClient(Looks.TYPE, Looks.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> OrderRules.ownRingsSeen = p.ownRings()));
        r.playToClient(Full.TYPE, Full.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { Consumer<Full> c = clientFull; if (c != null) c.accept(p); }));
    }

    public static void toClient(ServerPlayer p, CustomPacketPayload s) { if (p.connection != null) PacketDistributor.sendToPlayer(p, s); }
}

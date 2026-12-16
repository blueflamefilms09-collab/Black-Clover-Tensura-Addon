package com.newuniverse.nusmp.gacha;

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
 * Why (6.11.0): the Unlimited Gacha talks over three small packets. UP: {@link Req} (open, roll, ten-roll, summon, recall, select, order): an ask only; the server checks the sender, rate limits and decides. DOWN, to that player
 * only: {@link View} (the collection card, sent when asked or after a change) and {@link Reveal} (at most ten results of one roll). The client halves hook in through two static consumers, so no client class is named here.
 */
public final class GachaNet {
    private GachaNet() {}

    public static final int OPEN = 0, ROLL = 1, ROLL10 = 2, SUMMON = 3, RECALL = 4, SELECT = 5, ORDER = 6, WIDE = 7, MAX_KIND = 7;
    public static volatile Consumer<View> clientView;
    public static volatile Consumer<Reveal> clientReveal;

    public record Req(int kind, int arg) implements CustomPacketPayload {
        public static final Type<Req> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_req"));
        public static final StreamCodec<FriendlyByteBuf, Req> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.kind()); b.writeByte(p.arg()); }, b -> new Req(b.readUnsignedByte(), b.readUnsignedByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** One card slot: stars (-1 not owned), seconds left recovering, active flag. */
    public record Slot(int stars, int recoverSecs, boolean active) { }

    public record View(boolean open, int density, int rollsLeft, int shards, int pityUr, int pitySur, int selected, int order, int cooldownSecs, int mana, int maxMana, List<Slot> slots, boolean wide) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_view"));
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, p) -> {
            b.writeBoolean(p.open()); b.writeByte(p.density()); b.writeVarInt(p.rollsLeft()); b.writeVarInt(p.shards()); b.writeVarInt(p.pityUr()); b.writeVarInt(p.pitySur());
            b.writeByte(p.selected()); b.writeByte(p.order()); b.writeVarInt(p.cooldownSecs()); b.writeVarInt(p.mana()); b.writeVarInt(p.maxMana());
            int n = Math.min(p.slots().size(), GachaCards.ALL.size());
            b.writeByte(n);
            for (int i = 0; i < n; i++) { Slot s = p.slots().get(i); b.writeByte(s.stars() + 1); b.writeVarInt(s.recoverSecs()); b.writeBoolean(s.active()); }
            b.writeBoolean(p.wide());
        }, b -> {
            boolean open = b.readBoolean(); int d = b.readUnsignedByte(), left = b.readVarInt(), sh = b.readVarInt(), pu = b.readVarInt(), ps = b.readVarInt(), sel = b.readUnsignedByte(), ord = b.readUnsignedByte();
            int cd = b.readVarInt(), mp = b.readVarInt(), mx = b.readVarInt();
            int n = Math.min(b.readUnsignedByte(), GachaCards.ALL.size());
            List<Slot> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(new Slot(b.readUnsignedByte() - 1, b.readVarInt(), b.readBoolean()));
            return new View(open, d, left, sh, pu, ps, sel, ord, cd, mp, mx, l, b.readBoolean());
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** One result: rarity ordinal, card index (-1 for an item), what was got (0 new, 1 star, 2 shards, 3 item), and the item's name. */
    public record Result(int rarity, int card, int got, String name) { }

    public record Reveal(int density, List<Result> results) implements CustomPacketPayload {
        public static final Type<Reveal> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_reveal"));
        public static final StreamCodec<FriendlyByteBuf, Reveal> STREAM_CODEC = StreamCodec.of((b, p) -> {
            b.writeByte(p.density());
            int n = Math.min(p.results().size(), GachaRules.TEN);
            b.writeByte(n);
            for (int i = 0; i < n; i++) { Result r = p.results().get(i); b.writeByte(r.rarity()); b.writeByte(r.card() + 1); b.writeByte(r.got()); b.writeUtf(r.name(), 80); }
        }, b -> {
            int d = b.readUnsignedByte(); int n = Math.min(b.readUnsignedByte(), GachaRules.TEN);
            List<Result> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(new Result(b.readUnsignedByte(), b.readUnsignedByte() - 1, b.readUnsignedByte(), b.readUtf(80)));
            return new Reveal(d, l);
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void send(ServerPlayer p, CustomPacketPayload c) { PacketDistributor.sendToPlayer(p, c); }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Req.TYPE, Req.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) GachaService.onReq(sp, payload.kind(), payload.arg()); }));
        r.playToClient(View.TYPE, View.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<View> c = clientView; if (c != null) c.accept(payload); }));
        r.playToClient(Reveal.TYPE, Reveal.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<Reveal> c = clientReveal; if (c != null) c.accept(payload); }));
    }
}

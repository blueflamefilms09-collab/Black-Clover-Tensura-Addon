package com.newuniverse.nusmp.skill.summon.grimoire;

import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** The two packets of the grimoire screen, built like shishou/system/SystemNet. Register View to the client and Req to the server next to the gacha packets. */
public final class GrimoireNet {
    private GrimoireNet() {}
    private static final int LINES = 128, TEXT = 64;
    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) { return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)); }

    public record View(GrimoireView v) implements CustomPacketPayload {
        public static final Type<View> TYPE = GrimoireNet.type("grimoire_view");
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, p) -> write(b, p.v), b -> new View(read(b)));
        @Override public Type<View> type() { return TYPE; }
    }
    /** what = GrimoireView.OPEN .. SPLIT. Never trust a, b or n. */
    public record Req(int what, String a, String b, int n) implements CustomPacketPayload {
        public static final Type<Req> TYPE = GrimoireNet.type("grimoire_req");
        public static final StreamCodec<FriendlyByteBuf, Req> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.what); b.writeUtf(p.a, TEXT); b.writeUtf(p.b, TEXT); b.writeVarInt(p.n); }, b -> new Req(b.readByte(), b.readUtf(TEXT), b.readUtf(TEXT), b.readVarInt()));
        @Override public Type<Req> type() { return TYPE; }
    }

    private static void write(FriendlyByteBuf b, GrimoireView v) {
        b.writeBoolean(v.ultimate()); b.writeFloat(v.mastery()); put(b, v.slots(), v.step(), v.spirit(), v.spiritMax()); b.writeDouble(v.mp()); b.writeDouble(v.mpMax()); put(b, v.field(), v.fieldMax(), v.order(), v.hell().level(), v.hell().growth(), v.hell().power()); b.writeFloat(v.hell().part());
        putList(b, v.cards(), c -> { s(b, c.id()); s(b, c.nick()); put(b, c.type(), c.rank(), c.count(), c.out(), c.plus(), c.stars(), c.awaken()); b.writeDouble(c.hp()); b.writeDouble(c.hit()); });
        putList(b, v.army(), u -> { s(b, u.id()); s(b, u.nick()); put(b, u.entity(), u.type(), u.rank(), u.command(), u.awaken()); b.writeFloat(u.part()); });
        putList(b, v.offers(), o -> { s(b, o.id()); put(b, o.type(), o.rank(), o.stones(), o.have()); b.writeDouble(o.cost()); b.writeBoolean(o.known()); b.writeBoolean(o.ok()); });
        putList(b, v.found(), id -> s(b, id));
        for (List<Line> l : List.of(v.blessings(), v.passives(), v.arts())) putList(b, l, x -> { s(b, x.id()); put(b, x.state(), x.secs()); b.writeFloat(x.part()); s(b, x.value()); });
    }
    private static GrimoireView read(FriendlyByteBuf b) {
        boolean ult = b.readBoolean(); float m = b.readFloat(); int[] i = get(b, 4); double mp = b.readDouble(), max = b.readDouble(); int[] f = get(b, 6); Hell hell = new Hell(f[3], b.readFloat(), f[4], f[5]);
        List<Card> cards = getList(b, () -> { String id = b.readUtf(TEXT), nick = b.readUtf(TEXT); int[] n = get(b, 7); return new Card(id, nick, n[0], n[1], n[2], n[3], n[4], n[5], b.readDouble(), b.readDouble(), n[6]); });
        List<Unit> army = getList(b, () -> { String id = b.readUtf(TEXT), nick = b.readUtf(TEXT); int[] n = get(b, 5); return new Unit(n[0], id, nick, n[1], n[2], n[3], b.readFloat(), n[4]); });
        List<Offer> offers = getList(b, () -> { String id = b.readUtf(TEXT); int[] n = get(b, 4); return new Offer(id, n[0], n[1], b.readDouble(), n[2], n[3], b.readBoolean(), b.readBoolean()); });
        List<String> found = getList(b, () -> b.readUtf(TEXT));
        return new GrimoireView(ult, m, i[0], i[1], i[2], i[3], mp, max, f[0], f[1], f[2], hell, cards, army, offers, lines(b), lines(b), lines(b), found);
    }
    private static List<Line> lines(FriendlyByteBuf b) { return getList(b, () -> { String id = b.readUtf(TEXT); int[] n = get(b, 2); return new Line(id, n[0], b.readFloat(), b.readUtf(TEXT), n[1]); }); }
    private static void put(FriendlyByteBuf b, int... n) { for (int x : n) b.writeVarInt(x); }
    private static int[] get(FriendlyByteBuf b, int k) { int[] n = new int[k]; for (int i = 0; i < k; i++) n[i] = b.readVarInt(); return n; }
    private static <T> void putList(FriendlyByteBuf b, List<T> l, Consumer<T> one) { int n = Math.min(LINES, l.size()); b.writeVarInt(n); for (T t : l.subList(0, n)) one.accept(t); }
    private static <T> List<T> getList(FriendlyByteBuf b, Supplier<T> one) { int n = b.readVarInt(); if (n < 0 || n > LINES) throw new IllegalArgumentException("grimoire list too long"); List<T> l = new ArrayList<>(n); for (int i = 0; i < n; i++) l.add(one.get()); return l; }
    private static void s(FriendlyByteBuf b, String s) { b.writeUtf(s.length() > TEXT ? s.substring(0, TEXT) : s, TEXT); }
}

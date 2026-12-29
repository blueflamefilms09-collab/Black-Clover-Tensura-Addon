package com.newuniverse.nusmp.saiyan.system;

import com.newuniverse.nusmp.saiyan.system.SaiyanView.Line;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** The two packets of the window, built like shishou/system/SystemNet. Register View to the client and Req to the server where the other Saiyan packets are registered. */
public final class SaiyanSystemNet {
    private SaiyanSystemNet() {}
    private static final int LINES = 64, TEXT = 160;
    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) { return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)); }

    public record View(SaiyanView v) implements CustomPacketPayload {
        public static final Type<View> TYPE = SaiyanSystemNet.type("saiyan_system_view");
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, p) -> write(b, p.v), b -> new View(read(b)));
        @Override public Type<View> type() { return TYPE; }
    }
    /** what = SaiyanView.REQ_*, id = the line that was clicked. */
    public record Req(int what, String id) implements CustomPacketPayload {
        public static final Type<Req> TYPE = SaiyanSystemNet.type("saiyan_system_req");
        public static final StreamCodec<FriendlyByteBuf, Req> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.what); b.writeUtf(p.id, 64); }, b -> new Req(b.readByte(), b.readUtf(64)));
        @Override public Type<Req> type() { return TYPE; }
    }

    private static void write(FriendlyByteBuf b, SaiyanView v) {
        b.writeBoolean(v.open()); s(b, v.name()); s(b, v.rank()); b.writeDouble(v.bp()); b.writeDouble(v.nextBp());
        for (int i : new int[]{v.ki(), v.kiMax(), v.stamina(), v.staminaMax(), v.points(), v.zenkai()}) b.writeVarInt(i);
        s(b, v.form()); s(b, v.unique()); s(b, v.ultimate()); b.writeBoolean(v.awakened()); b.writeFloat(v.mastery());
        for (List<Line> l : List.of(v.skills(), v.forms(), v.arts(), v.training(), v.paths())) {
            int n = Math.min(LINES, l.size()); b.writeVarInt(n);
            for (Line x : l.subList(0, n)) { s(b, x.id()); s(b, x.name()); s(b, x.right()); b.writeByte(x.state()); b.writeFloat(x.part()); s(b, x.tip()); }
        }
        int n = Math.min(LINES, v.log().size()); b.writeVarInt(n); for (String x : v.log().subList(0, n)) s(b, x);
        s(b, v.comment());
    }
    private static SaiyanView read(FriendlyByteBuf b) {
        boolean open = b.readBoolean(); String name = b.readUtf(TEXT), rank = b.readUtf(TEXT); double bp = b.readDouble(), next = b.readDouble();
        int[] i = new int[6]; for (int k = 0; k < 6; k++) i[k] = b.readVarInt();
        String form = b.readUtf(TEXT), uni = b.readUtf(TEXT), ult = b.readUtf(TEXT); boolean aw = b.readBoolean(); float m = b.readFloat();
        List<List<Line>> all = new ArrayList<>();
        for (int k = 0; k < 5; k++) { int n = Math.min(LINES, b.readVarInt()); List<Line> l = new ArrayList<>(n); for (int j = 0; j < n; j++) l.add(new Line(b.readUtf(TEXT), b.readUtf(TEXT), b.readUtf(TEXT), b.readByte(), b.readFloat(), b.readUtf(TEXT))); all.add(l); }
        int n = Math.min(LINES, b.readVarInt()); List<String> log = new ArrayList<>(n); for (int j = 0; j < n; j++) log.add(b.readUtf(TEXT));
        return new SaiyanView(open, name, rank, bp, next, i[0], i[1], i[2], i[3], i[4], i[5], form, uni, ult, aw, m, all.get(0), all.get(1), all.get(2), all.get(3), all.get(4), log, b.readUtf(TEXT));
    }
    private static void s(FriendlyByteBuf b, String s) { b.writeUtf(s == null ? "" : s.length() > TEXT ? s.substring(0, TEXT) : s, TEXT); }
}

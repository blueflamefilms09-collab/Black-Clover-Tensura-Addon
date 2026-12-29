package com.newuniverse.nusmp.shishou.system;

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
 * Why: the System talks over three small packets. UP: {@link Req} (open / refresh the view, buy a node, scrap a node): an ask only; the server checks the sender is the wielder, rate limits it and decides. DOWN, to the wielder
 * only: {@link View} (the whole System card, sent when asked or after a change, never per tick) and {@link Cutscene} (one beat of the System Lady's scene). The client halves are hooked in through the two static consumers, so
 * this common file names no client class.
 */
public final class SystemNet {
    private SystemNet() {}

    public static final int KIND_OPEN = 0, KIND_BUY = 1, KIND_SCRAP = 2, KIND_REFRESH = 3, KIND_CONSOLIDATE = 4, KIND_TOGGLE = 5, KIND_CAST = 6, KIND_STUDY = 7, KIND_TRAIN = 8, KIND_FORM = 9, KIND_MAX = 9;
    public static final int STR_MAX = 120;

    public static volatile Consumer<View> clientView;
    public static volatile Consumer<Cutscene> clientCutscene;

    public record Req(int kind, int arg) implements CustomPacketPayload {
        public static final Type<Req> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shishou_system_req"));
        public static final StreamCodec<FriendlyByteBuf, Req> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.kind()); b.writeByte(p.arg()); }, b -> new Req(b.readUnsignedByte(), b.readUnsignedByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** The System card. {@code open} asks the client to open the screen; {@code page} is the page to show (0 status, 1 skills, 2 evolution, 3 consolidation, 4 library, 5 announcements, 6 stats). */
    public record View(boolean open, int page, int stage, int rank, long stone, long nextStone, int points, long owned, boolean spFailed, int durability, int durabilityMax,
                       int mana, int maxMana, int level, int releaseSecs, int authoritySecs, int authority, boolean authLocked, List<String> log,
                       int masteryPct, String comment, List<String> stats, long castOff, long learned, long libLearned, int libCool, int libFails, int[] libXp) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shishou_system_view"));
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, p) -> {
            b.writeBoolean(p.open()); b.writeByte(p.page()); b.writeByte(p.stage()); b.writeVarInt(p.rank()); b.writeVarLong(p.stone()); b.writeVarLong(p.nextStone());
            b.writeVarInt(p.points()); b.writeVarLong(p.owned()); b.writeBoolean(p.spFailed()); b.writeVarInt(p.durability()); b.writeVarInt(p.durabilityMax());
            b.writeVarInt(p.mana()); b.writeVarInt(p.maxMana()); b.writeVarInt(p.level()); b.writeVarInt(p.releaseSecs()); b.writeVarInt(p.authoritySecs()); b.writeVarInt(p.authority()); b.writeBoolean(p.authLocked());
            int n = Math.min(p.log().size(), SystemRules.VIEW_LOG);
            b.writeByte(n);
            for (int i = 0; i < n; i++) b.writeUtf(p.log().get(i), STR_MAX);
            b.writeByte(p.masteryPct()); b.writeUtf(p.comment(), STR_MAX);                                                    // 7.x: mastery, her comment, the Stats page lines (only when asked for)
            int k = Math.min(p.stats().size(), SystemStats.MAX_LINES);
            b.writeByte(k);
            for (int i = 0; i < k; i++) b.writeUtf(p.stats().get(i), STR_MAX);
            b.writeVarLong(p.castOff());
            b.writeVarLong(Math.max(0L, p.learned()));
            b.writeVarLong(Math.max(0L, p.libLearned())); b.writeVarInt(Math.max(0, p.libCool())); b.writeByte(Math.max(0, Math.min(127, p.libFails())));
            for (int i = 0; i < SystemLibraryRules.SKILLS; i++) b.writeByte(p.libXp() != null && i < p.libXp().length ? Math.max(0, Math.min(SystemLibraryRules.MAX_XP, p.libXp()[i])) : 0);      // Library XP: one byte per skill (56 bytes, only when the window is asked for)      // lane shinso-ui: the Library state                                                                       // lane shinso-ui: the absorbed sword skills (for the merged skills window)
        }, b -> {
            boolean open = b.readBoolean(); int page = b.readUnsignedByte(), stage = b.readUnsignedByte(), rank = b.readVarInt(); long stone = b.readVarLong(), next = b.readVarLong();
            int points = b.readVarInt(); long owned = b.readVarLong(); boolean sp = b.readBoolean(); int dur = b.readVarInt(), durMax = b.readVarInt();
            int mana = b.readVarInt(), maxMana = b.readVarInt(), level = b.readVarInt(), rel = b.readVarInt(), auth = b.readVarInt(), authV = b.readVarInt(); boolean authLock = b.readBoolean();
            int n = Math.min(b.readUnsignedByte(), SystemRules.VIEW_LOG);
            List<String> log = new ArrayList<>(n);
            for (int i = 0; i < n; i++) log.add(b.readUtf(STR_MAX));
            int mastery = Math.min(100, b.readUnsignedByte()); String comment = b.readUtf(STR_MAX);
            int k = Math.min(b.readUnsignedByte(), SystemStats.MAX_LINES);
            List<String> stats = new ArrayList<>(k);
            for (int i = 0; i < k; i++) stats.add(b.readUtf(STR_MAX));
            long castOff = Math.max(0L, b.readVarLong());
            long learned = Math.max(0L, b.readVarLong());
            long libLearned = Math.max(0L, b.readVarLong()); int libCool = Math.max(0, b.readVarInt()), libFails = b.readUnsignedByte();
            int[] libXp = new int[SystemLibraryRules.SKILLS];
            for (int i = 0; i < libXp.length; i++) libXp[i] = Math.min(SystemLibraryRules.MAX_XP, b.readUnsignedByte());
            return new View(open, page, stage, rank, stone, next, points, owned, sp, dur, durMax, mana, maxMana, level, rel, auth, authV, authLock, log, mastery, comment, stats, castOff, learned, libLearned, libCool, libFails, libXp);
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** One beat of the System Lady's scene (see {@code SystemScene}); {@code a} and {@code b} are small numbers the beat shows (a counter, a percentage). */
    public record Cutscene(int beat, int a, int b) implements CustomPacketPayload {
        public static final Type<Cutscene> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shishou_system_scene"));
        public static final StreamCodec<FriendlyByteBuf, Cutscene> STREAM_CODEC = StreamCodec.of((buf, p) -> { buf.writeByte(p.beat()); buf.writeVarInt(p.a()); buf.writeVarInt(p.b()); },
                buf -> new Cutscene(buf.readUnsignedByte(), buf.readVarInt(), buf.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** The on-screen bar: a few small numbers, sent to the wielder only, about once every five seconds (never per tick). */
    public record Hud(int stage, int rank, int authority, boolean authLocked, int masteryPct, int releaseSecs, int authoritySecs) implements CustomPacketPayload {
        public static final Type<Hud> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shishou_system_hud"));
        public static final StreamCodec<FriendlyByteBuf, Hud> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.stage()); b.writeVarInt(p.rank()); b.writeVarInt(p.authority()); b.writeBoolean(p.authLocked());
                    b.writeByte(p.masteryPct()); b.writeVarInt(p.releaseSecs()); b.writeVarInt(p.authoritySecs()); },
                b -> new Hud(b.readUnsignedByte(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readUnsignedByte(), b.readVarInt(), b.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static volatile Consumer<Hud> clientHud;

    /** Lane shinso-ui: one cast's own effect (see {@link SystemFxRules}): which cast, where (the wielder) and which way he looks. 25 bytes, sent to players within {@link SystemFxRules#RANGE} blocks only, through the effect-packet budget. */
    public record Fx(int cast, float x, float y, float z, float dx, float dy, float dz) implements CustomPacketPayload {
        public static final Type<Fx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shishou_system_fx"));
        public static final StreamCodec<FriendlyByteBuf, Fx> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.cast()); b.writeFloat(p.x()); b.writeFloat(p.y()); b.writeFloat(p.z()); b.writeFloat(p.dx()); b.writeFloat(p.dy()); b.writeFloat(p.dz()); },
                b -> new Fx(b.readUnsignedByte(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static volatile Consumer<Fx> clientFx;

    /** Sends the effect of cast {@code cast} at {@code at}, looking along {@code dir}, to the players near it. At most one packet per cast; over the per-tick effect budget it is simply not shown. */
    public static void sendFx(net.minecraft.server.level.ServerLevel level, int cast, net.minecraft.world.phys.Vec3 at, net.minecraft.world.phys.Vec3 dir) {
        if (SystemFxRules.style(cast) == null || !com.newuniverse.nusmp.perf.PerfBudgets.effectPacket(level.getGameTime())) return;
        PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, SystemFxRules.RANGE, new Fx(cast, (float) at.x, (float) at.y, (float) at.z, (float) dir.x, (float) dir.y, (float) dir.z));
    }

    public static void send(ServerPlayer p, Hud h) { PacketDistributor.sendToPlayer(p, h); }

    public static void send(ServerPlayer p, View v) { PacketDistributor.sendToPlayer(p, v); }

    public static void send(ServerPlayer p, Cutscene c) { PacketDistributor.sendToPlayer(p, c); }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Req.TYPE, Req.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) SystemService.onReq(sp, payload.kind(), payload.arg()); }));
        r.playToClient(View.TYPE, View.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<View> c = clientView; if (c != null) c.accept(payload); }));
        r.playToClient(Hud.TYPE, Hud.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<Hud> c = clientHud; if (c != null) c.accept(payload); }));
        r.playToClient(Fx.TYPE, Fx.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<Fx> c = clientFx; if (c != null) c.accept(payload); }));
        r.playToClient(Cutscene.TYPE, Cutscene.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<Cutscene> c = clientCutscene; if (c != null) c.accept(payload); }));
    }
}

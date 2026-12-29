package com.newuniverse.nusmp.vfx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server-side entry point: build a payload and send it to nearby players. Also registers the packet. */
public final class VfxSpawn {
    public static final double SEND_RANGE = 96.0;

    private VfxSpawn() {}

    /** Mod-bus listener: registers the VFX packet (client-bound only). */
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(VfxPayload.TYPE, VfxPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.vfx.client.VfxManager.get().spawn(payload)));
    }

    /** Fire-and-forget effect between two points. */
    public static void send(ServerLevel level, VfxShape shape, Vec3 from, Vec3 to, int color, int duration, float power) {
        send(level, new VfxPayload(shape.ordinal(), from, to, color, duration, power, -1, level.random.nextLong()));
    }

    /** Effect that follows an entity (e.g. a magic circle under the caster's feet). */
    public static void sendFollowing(ServerLevel level, VfxShape shape, Entity follow, Vec3 to, int color, int duration, float power) {
        send(level, new VfxPayload(shape.ordinal(), follow.position(), to, color, duration, power, follow.getId(), level.random.nextLong()));
    }

    /** An effect tagged with a spell's own drawing ({@link SpellLooks}); {@code follow} null = it stays where it was sent. */
    public static void look(ServerLevel level, int look, int part, VfxShape shape, Entity follow, Vec3 from, Vec3 to, int color, int duration, float power) {
        send(level, new VfxPayload(shape.ordinal(), from, to, color, duration, power, follow == null ? -1 : follow.getId(), SpellLooks.tag(look, part, level.random.nextLong())));
    }

    private static final com.newuniverse.nusmp.perf.PerfProbe.Section SEND_SECTION = com.newuniverse.nusmp.perf.PerfProbe.section("s.vfx.send");

    /**
     * Every effect of the server goes out through here. 1.99.0 (performance pass): the effects of ONE tick have a budget ({@code maxEffectPacketsPerTick} in anime_multiverse/performance-common.toml, 160 by
     * default, 0 = no limit): a boss that loops a spell over a crowd of targets cannot send hundreds of packets to everyone in range in one tick; the ones over the budget are not sent (the
     * effect is not shown, nothing else changes) and are counted in {@code /multiverse perf report}.
     */
    public static void send(ServerLevel level, VfxPayload payload) {
        if (heard != null) heard.accept(payload = tagged(payload));
        if (!com.newuniverse.nusmp.perf.PerfBudgets.effectPacket(level.getGameTime())) return;
        payload = tagged(payload);
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        PacketDistributor.sendToPlayersNear(level, null, payload.from().x, payload.from().y, payload.from().z, SEND_RANGE, payload);
        com.newuniverse.nusmp.perf.PerfProbe.end(SEND_SECTION, t0);
    }

    /** For the self-tests only: hears every effect as it is sent. */
    public static java.util.function.Consumer<VfxPayload> heard;

    /** The drawings of an Ultimate that are due {@code age} ticks into its wind-up ({@link SpellArts.Use#at}); {@code sent} remembers which are out. Returns how many went out now. */
    public static int moment(ServerLevel level, SpellArts.Cast cast, java.util.BitSet sent, int age, int windup, Vec3 middle, Entity follow, float radius, int color) {
        if (cast == null) return 0;
        var more = SpellArts.ROWS.get(cast.row).more();
        int out = 0;
        for (int i = 0; i < more.size(); i++) {
            SpellArts.Use u = more.get(i);
            if (sent.get(i) || !u.due(age, windup)) continue;
            sent.set(i);
            out++;
            send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), middle, middle.add(0, 1, 0), color, u.ticks() > 0 ? u.ticks() : Math.max(1, windup - age), u.scale() * radius, follow == null ? -1 : follow.getId(),
                    SpellArts.tag(cast, u.part() | SpellLooks.EXTRA, level.random.nextLong())));
        }
        return out;
    }

    /** A drawing only the new look has ({@link SpellLooks#ZONE}, {@link SpellLooks#BURST}): players with the old look see nothing of it. {@code power} is whatever number the drawing reads. */
    public static void extra(ServerLevel level, SpellArts.Cast cast, int part, Entity follow, Vec3 at, int ticks, float power) {
        if (cast != null) send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), at, at.add(0, 1, 0), 0, ticks, power, follow == null ? -1 : follow.getId(),
                SpellArts.tag(cast, part | SpellLooks.EXTRA, level.random.nextLong())));
    }

    /** The same with a number the drawing reads ({@code CastSite.said}, 0 to 65535). */
    public static void extra(ServerLevel level, SpellArts.Cast cast, int part, Entity follow, Vec3 at, int ticks, float power, int said) {
        if (cast != null) send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), at, at.add(0, 1, 0), 0, ticks, power, follow == null ? -1 : follow.getId(), SpellArts.tag(cast, part | SpellLooks.EXTRA, said)));
    }

    /** An effect only the old look has; {@code cast}: whose page sends it, null = everybody sees it. */
    public static void old(ServerLevel level, SpellArts.Cast cast, VfxShape shape, Vec3 from, Vec3 to, int color, int duration, float power) {
        long seed = level.random.nextLong();
        send(level, new VfxPayload(shape.ordinal(), from, to, color, duration, power, -1, cast == null ? seed : SpellArts.tag(cast, SpellLooks.HIDE, SpellArts.bits(shape.ordinal(), seed))));
    }

    /** That cast broke off: its drawings at this place (or on this entity) end. */
    public static void stop(ServerLevel level, SpellArts.Cast cast, Vec3 middle, Entity follow, int color) {
        if (cast != null) send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), middle, middle.add(0, 1, 0), color, 1, 1, follow == null ? -1 : follow.getId(), SpellArts.tag(cast, SpellArts.STOP, 0)));
    }

    /** What the page that is cast now draws on this body ({@link SpellArts.Use#BODY}); nothing if its line asks for nothing. At most two small packets. */
    public static void body(net.minecraft.world.entity.LivingEntity on, int color, int ticks) {
        SpellArts.Cast cast = SpellArts.now();
        if (cast == null || !(on.level() instanceof ServerLevel level)) return;
        for (SpellArts.Use u : SpellArts.ROWS.get(cast.row).more()) {
            if (u.at() != SpellArts.Use.BODY) continue;
            Vec3 middle = on.position().add(0, 1, 0);
            send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), middle, middle.add(0, 1, 0), color, u.lasts(ticks), u.scale(), u.part() == SpellLooks.MARK_BODY ? on.getId() : -1,
                    SpellArts.tag(cast, u.part() | SpellLooks.EXTRA, level.random.nextLong())));
        }
    }

    /** Which way a {@code slope} goes from the hand: to the place one and a half blocks over the foe's feet, so its ground is the foe's; without a foe level, or, steeper than 30 degrees and to another height, to the block that was hit. */
    static Vec3 slope(Vec3 look, Vec3 hand, Vec3 hit, Vec3 feet) {
        Vec3 flat = look.horizontalDistanceSqr() > 1e-4 ? new Vec3(look.x, 0, look.z).normalize() : look;
        Vec3 to = feet != null ? feet.add(0, 1.5, 0) : Math.abs(look.y) < 0.5 || Math.abs(hit.y - (hand.y - 1.5)) < 1.1 ? null : look.y < 0 ? hit.add(0, 1.5, 0) : hit;
        return to == null || to.distanceToSqr(hand) < 0.25 ? flat : to.subtract(hand).normalize();
    }

    private static VfxPayload tagged(VfxPayload p) {
        SpellArts.Cast now = SpellArts.now();
        long seed = now != null && SpellLooks.look(p.seed()) < 0 && castCircle(p, SpellArts.ROWS.get(now.row)) ? SpellArts.tag(now, SpellLooks.HIDE, SpellArts.bits(p.shape(), p.seed())) : SpellArts.seed(p.shape(), p.seed());
        return seed == p.seed() ? p : new VfxPayload(p.shape(), p.from(), p.to(), p.color(), p.duration(), p.power(), p.followEntity(), seed);
    }

    /**
     * The circle under whoever casts: a book sends it from foot to eye (or flat on the ground) in the shape its attacks have, so a line would draw it as one more attack. It is worn, stands upright and lasts 12 or 22 ticks
     * ({@code GrimoireBook.castCircle} of each book); the worn shields of these shapes are one block high or last longer. The wiki books' own is not worn.
     */
    private static boolean castCircle(VfxPayload p, SpellArts.Row row) {
        if (p.from().x != p.to().x || p.from().z != p.to().z) return false;
        if (p.shape() == VfxShape.WIKI_MAGIC_CAST.ordinal()) return row.uses()[p.shape()] != null;
        return p.followEntity() >= 0 && (p.duration() == 12 || p.duration() == 22) && Math.abs(p.to().y - p.from().y - 1) > 1e-3;
    }

    /** What the drawing of a page needs besides the effects the page sends itself ({@link SpellArts}); {@code from} and {@code look}: where the caster stood and looked. At most a few for each cast. */
    public static void more(net.minecraft.server.level.ServerPlayer p, SpellArts.Cast cast, Vec3 from, Vec3 look, int color) {
        for (SpellArts.Use u : SpellArts.ROWS.get(cast.row).more()) {
            if (u.at() != SpellArts.Use.CAST) continue;                                       // an Ultimate's: see moment
            Vec3 a = cast.on < 0 ? from : new Vec3(cast.x, cast.y, cast.z), b = a.add(0, 1, 0);
            int ticks = u.ticks() > 0 ? u.ticks() : 20;
            if (u.blocks() >= 0) {
                boolean flies = (u.part() & 3) == SpellLooks.CAST;
                Vec3 eye = from.add(0, p.getEyeHeight(), 0), way = u.level() && flies && look.horizontalDistanceSqr() > 1e-4 ? new Vec3(look.x, 0, look.z).normalize() : look;
                Vec3 start = u.level() && flies ? from.add(0, 1, 0) : eye;                              // level: low enough to meet small foes too
                Vec3 hit = p.serverLevel().clip(new net.minecraft.world.level.ClipContext(start, start.add(way.scale(u.blocks())), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getLocation();
                double far = hit.distanceTo(start);
                Entity foe = null;
                if (u.body() || u.slope()) {
                    var met = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.serverLevel(), p, start, hit, new net.minecraft.world.phys.AABB(start, hit).inflate(1), e -> e instanceof net.minecraft.world.entity.LivingEntity && !e.isSpectator(), 0.6f);
                    if (met != null) foe = met.getEntity();
                    if (met != null) far = Math.min(far, Math.max(2, met.getEntity().getBoundingBox().getCenter().subtract(start).dot(way)));
                }
                Vec3 hand = from.add(0, 1.5, 0);                                               // a cast is drawn from one and a half blocks over the ground
                if (u.slope()) {
                    way = slope(look, hand, hit, foe == null ? null : foe.position());
                    far = foe != null && u.body() ? Math.max(2, foe.position().add(0, 1.5, 0).distanceTo(hand))
                            : p.serverLevel().clip(new net.minecraft.world.level.ClipContext(hand, hand.add(way.scale(u.blocks())), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getLocation().distanceTo(hand);
                    start = hand;
                }
                if (u.feet() && foe != null) hit = foe.position();
                if (u.pace() > 0) ticks = Math.max(2, (int) Math.round(far / u.pace()));
                a = flies ? hand : hit;
                b = flies ? u.level() ? hand.add(way.scale(far)) : start.add(way.scale(far)) : hit.add(0, 1, 0);
            }
            send(p.serverLevel(), new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), a, b, color, ticks, u.scale(), u.blocks() < 0 ? cast.on < 0 ? p.getId() : cast.on : -1,
                    SpellArts.tag(cast, u.part() | SpellLooks.EXTRA, SpellLooks.by(p.getId(), p.serverLevel().random.nextLong()))));
        }
    }
}

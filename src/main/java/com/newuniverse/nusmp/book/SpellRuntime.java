package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * Server-side spell objects with real hitboxes, ticked every server tick:
 * bolts (moving hit volumes, optional homing/piercing), zones, delayed strikes, temporary blocks.
 * No entity registration needed; visuals come from the anime_multiverse VFX payloads.
 */
public final class SpellRuntime {
    private SpellRuntime() {}

    // ---------------------------------------------------------------- bolts
    @FunctionalInterface public interface OnHit { void hit(Bolt bolt, LivingEntity target); }
    @FunctionalInterface public interface OnEnd { void end(Bolt bolt, Vec3 at); }

    public static final class Bolt {
        public final ServerLevel level;
        public final ServerPlayer owner;
        public Vec3 pos, vel;
        public final double radius;
        public int life;
        public final boolean pierce;
        public final LivingEntity homing;
        final OnHit onHit;
        final OnEnd onEnd;
        final Set<Entity> hit = new HashSet<>();
        boolean dead;
        /** The page that fired it ({@code SpellArts}): its impact is drawn as that spell's. */
        final com.newuniverse.nusmp.vfx.SpellArts.Cast art = com.newuniverse.nusmp.vfx.SpellArts.now();

        Bolt(ServerPlayer owner, Vec3 pos, Vec3 vel, double radius, int life, boolean pierce, LivingEntity homing, OnHit onHit, OnEnd onEnd) {
            this.level = owner.serverLevel(); this.owner = owner; this.pos = pos; this.vel = vel; this.radius = radius;
            this.life = life; this.pierce = pierce; this.homing = homing; this.onHit = onHit; this.onEnd = onEnd;
        }
    }

    private static final List<Bolt> BOLTS = new ArrayList<>();

    /** Fire a bolt. vel = blocks per tick. homing may be null. */
    public static Bolt bolt(ServerPlayer owner, Vec3 start, Vec3 vel, double radius, int life, boolean pierce,
                            LivingEntity homing, OnHit onHit, OnEnd onEnd) {
        // 1.27.0: a bolt fired inside a merged cast keeps the merge (colours, the second hit effect) when it hits or ends ticks later
        Bolt b = new Bolt(owner, com.newuniverse.nusmp.sylph.SylphCasting.origin(owner, com.newuniverse.nusmp.undine.UndineCasting.origin(owner, com.newuniverse.nusmp.firecast.FireCasting.origin(owner, start))), vel, radius, life, pierce, com.newuniverse.nusmp.firecast.FireCasting.homing(owner, homing), onHit, onEnd);      // fire casting: the emitter's start and a Magna launch's homing target (unchanged for every other caster)
        BOLTS.add(b);
        return b;
    }

    private static void tickBolt(Bolt b) {
        if (gone(b.owner, b.level)) { b.dead = true; return; }      // guide P1 #5: the caster logged out, died (a new player entity) or changed dimension: the bolt fizzles, no end effect
        if (b.homing != null && b.homing.isAlive()) {
            Vec3 want = b.homing.getBoundingBox().getCenter().subtract(b.pos).normalize().scale(b.vel.length());
            b.vel = b.vel.scale(0.75).add(want.scale(0.25));
        }
        Vec3 next = b.pos.add(b.vel);
        HitResult wall = b.level.clip(new ClipContext(b.pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b.owner));
        if (wall.getType() != HitResult.Type.MISS) next = wall.getLocation();
        if (com.newuniverse.nusmp.star.StarProps.absorbBolt(b.level, b.pos, next, b.owner)) { end(b, b.pos); return; }      // Quartile Scutum: a pane stops it (nothing while no pane stands)
        int trap = AshTraps.bolt(b.level, b.pos, next, b.owner);      // an ash trap in its way goes off, a counter trap swallows it (nothing while no trap lies)
        if (trap == 1) { end(b, b.pos); return; }
        if (trap == 2) { b.dead = true; return; }
        for (LivingEntity e : b.level.getEntitiesOfClass(LivingEntity.class, new AABB(b.pos, next).inflate(b.radius),
                e -> e != b.owner && e.isAlive() && !e.isSpectator() && !e.isAlliedTo(b.owner))) {
            if (!b.hit.add(e)) continue;
            com.newuniverse.nusmp.vfx.SpellArts.during(b.art, () -> { b.onHit.hit(b, e); return true; });
            if (!b.pierce) { end(b, e.getBoundingBox().getCenter()); return; }
        }
        b.pos = next;
        if (wall.getType() != HitResult.Type.MISS || --b.life <= 0) end(b, b.pos);
    }

    /**
     * 0.47 (Kotodama "Shatter"): ends every bolt within r of 'at' that isn't the keeper's or an ally's, without its end effect
     * (the spell comes apart). Returns how many.
     */
    public static int dissolveBolts(ServerLevel level, Vec3 at, double r, LivingEntity keeper) {
        int n = 0;
        for (Bolt b : BOLTS) {
            if (b.dead || b.level != level || b.owner == keeper || b.owner.isAlliedTo(keeper) || b.pos.distanceToSqr(at) > r * r) continue;
            b.dead = true;
            n++;
        }
        return n;
    }

    /** Spirit of Space: the same, but at most {@code max} bolts (the nearest are not picked, the list order is: a cast deletes a bounded number). */
    public static int dissolveBolts(ServerLevel level, Vec3 at, double r, LivingEntity keeper, int max) {
        int n = 0;
        for (Bolt b : BOLTS) {
            if (n >= max) break;
            if (b.dead || b.level != level || b.owner == keeper || b.owner.isAlliedTo(keeper) || b.pos.distanceToSqr(at) > r * r) continue;
            b.dead = true;
            n++;
        }
        return n;
    }

    /** Solomon (3.18.0): the same, and {@code owners} is told the caster of every bolt that was dissolved (the casters of a Mana Zone Erasure stutter). */
    public static int dissolveBolts(ServerLevel level, Vec3 at, double r, LivingEntity keeper, int max, java.util.function.Consumer<ServerPlayer> owners) {
        int n = 0;
        for (Bolt b : BOLTS) {
            if (n >= max) break;
            if (b.dead || b.level != level || b.owner == keeper || b.owner.isAlliedTo(keeper) || b.pos.distanceToSqr(at) > r * r) continue;
            b.dead = true;
            if (owners != null) owners.accept(b.owner);
            n++;
        }
        return n;
    }

    /** The owner can no longer act in this level: removed (death, logout) or disconnected or in another dimension. */
    public static boolean gone(ServerPlayer owner, ServerLevel level) {
        return owner.isRemoved() || owner.hasDisconnected() || owner.level() != level;
    }

    private static void end(Bolt b, Vec3 at) {
        if (b.dead) return;
        b.dead = true;
        if (b.onEnd != null) com.newuniverse.nusmp.vfx.SpellArts.during(b.art, () -> { b.onEnd.end(b, at); return true; });
    }

    // ---------------------------------------------------------------- zones & timers
    private record Zone(ServerLevel level, long until, int interval, IntConsumer step, long[] age) {}
    private record Later(ServerLevel level, long at, Runnable run) {}
    private record Temp(ServerLevel level, BlockPos pos, BlockState state, long until) {}

    private static final List<Zone> ZONES = new ArrayList<>();
    private static final List<Later> LATER = new ArrayList<>();
    private static final List<Temp> TEMP = new ArrayList<>();

    /** Runs step(age) every 'interval' ticks for 'ticks' ticks. */
    public static void zone(ServerLevel level, int ticks, int interval, IntConsumer step) {
        com.newuniverse.nusmp.vfx.SpellArts.Cast art = com.newuniverse.nusmp.vfx.SpellArts.now();
        ZONES.add(new Zone(level, level.getGameTime() + ticks, Math.max(1, interval), art == null ? step : age -> com.newuniverse.nusmp.vfx.SpellArts.during(art, () -> { step.accept(age); return true; }), new long[]{0}));
    }

    /** Tests: how many zones run. */
    static int zones() { return ZONES.size(); }

    public static void later(ServerLevel level, int delay, Runnable run) {
        LATER.add(new Later(level, level.getGameTime() + delay, com.newuniverse.nusmp.vfx.SpellArts.kept(run)));
    }

    /** Places a block in an air/replaceable spot and removes it after 'ticks'. */
    public static boolean tempBlock(ServerLevel level, BlockPos pos, BlockState state, int ticks) {
        BlockState now = level.getBlockState(pos);
        if (!now.isAir() && !now.canBeReplaced()) return false;
        level.setBlock(pos, state, 3);
        TEMP.add(new Temp(level, pos.immutable(), state, level.getGameTime() + ticks));
        return true;
    }

    // ---------------------------------------------------------------- tick
    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_BOOK_SPELL_RUNTIME = com.newuniverse.nusmp.perf.PerfProbe.section("s.book.spell_runtime");   // 1.99.0: performance probe (off by default: one flag read)

    public static void onServerTick(ServerTickEvent.Post event) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onServerTick0(event);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_BOOK_SPELL_RUNTIME, t0);
        }
    }

    private static void onServerTick0(ServerTickEvent.Post event) {
        // 1.27.0: one spell's code that throws (a bolt hit, a zone step, a delayed task) is caught and logged once, never crashes the tick
        for (Bolt b : new ArrayList<>(BOLTS)) if (!b.dead && !SafeCast.tick("spell-bolt", () -> tickBolt(b))) b.dead = true;
        BOLTS.removeIf(b -> b.dead);

        List<Zone> zs = new ArrayList<>(ZONES);
        ZONES.clear();
        for (Zone z : zs) {
            long now = z.level().getGameTime();
            if (now > z.until()) continue;
            if (z.age()[0] % z.interval() == 0) {
                int age = (int) z.age()[0];
                if (!SafeCast.tick("spell-zone", () -> z.step().accept(age))) continue;      // a zone whose step threw ends
            }
            z.age()[0]++;
            ZONES.add(z);
        }

        List<Later> due = new ArrayList<>();
        LATER.removeIf(l -> { if (l.level().getGameTime() >= l.at()) { due.add(l); return true; } return false; });
        due.forEach(l -> SafeCast.tick("spell-later", l.run()));

        TEMP.removeIf(t -> {
            if (t.level().getGameTime() < t.until()) return false;
            restore(t);
            return true;
        });
    }

    private static void restore(Temp t) {
        if (t.level().getBlockState(t.pos()).is(t.state().getBlock()))
            com.newuniverse.nusmp.dungeon.DungeonGuard.internal(() -> t.level().removeBlock(t.pos(), false));      // the spell's own block, even in the unbreakable Dungeon
    }

    /**
     * Guide P1 #5: on server stop every pending temporary block is taken back before the world saves (it would stay forever otherwise),
     * and the static lists are emptied so no player, level or skill instance outlives the server (single-player reopen, test servers).
     * shortcut: a crash skips this (no stopping event) and leaves the blocks, persist TEMP in SavedData if that is ever reported.
     */
    public static void onServerStopping(ServerStoppingEvent event) {
        for (Temp t : new ArrayList<>(TEMP)) SafeCast.tick("spell-temp-restore", () -> restore(t));
        clearAll();
    }

    /** Empties every list (server stop). */
    static void clearAll() {
        BOLTS.clear();
        ZONES.clear();
        LATER.clear();
        TEMP.clear();
    }
}

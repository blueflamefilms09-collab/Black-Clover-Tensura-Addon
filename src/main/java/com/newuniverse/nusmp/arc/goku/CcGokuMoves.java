package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.arc.BossFx;
import com.newuniverse.nusmp.arc.BossShapes;
import com.newuniverse.nusmp.arc.sds.SdsaStrikes;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.particle.fx.FxOld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why: the new attacks of CC Goku (docs/owner/goku_pack/CC_GOKU_BOSS.md, table in {@link CcGokuMoveTable}), added as the framework's {@link Move}s after his old ones. Each has a visible warning
 * (the move's tell: a ring, a line, gathering light), a way to beat it, a per-hit limit from the table and a cooldown from the table. They only run when {@code ccGoku} and {@code ccNewMoves} are on and
 * he is in a form the table allows ({@link GokuBoss#chooseMove}). Group A (this file's first eight): Ki Blast Barrage, Explosive Wave, Super Kamehameha, Dragon Fist, God Bind, Energy Landmine,
 * God Kamehameha, Instant Kamehameha.
 * <p>Worst case per use (rule 11): Barrage 12 hitscan balls over 24 ticks (one foe query, 12 ray clips, at most 12 effect lines); Wave one foe query and one projectile query (at most 24 removed);
 * Super Kamehameha 10 sweep steps (one ray clip and one foe query each); Dragon Fist one foe query; God Bind one foe query, then one entity held for at most 40 ticks (one velocity packet per tick
 * to that player); Landmine at most 6 mines for 300 ticks (every 4th tick at most 6 foe queries and 6 projectile queries, bounded by the foes near them); God Kamehameha one ray and one foe query;
 * Instant Kamehameha one blink, one ray and one foe query. No move spawns an entity; every point goes through {@link BossFx} / {@link GokuFx} (the per-tick particle budget). The state of a boss is in
 * its own {@link CcGokuState}.
 */
public final class CcGokuMoves {
    private CcGokuMoves() {}

    public static final String BARRAGE = "ki_barrage", WAVE = "explosive_wave", SUPER_KAME = "super_kamehameha", DRAGON = "dragon_fist", BIND = "god_bind", MINE = "energy_landmine",
            GOD_KAME = "god_kamehameha", INSTANT_KAME = "instant_kamehameha";

    /** The new attacks coded so far (the self test and the admin command read it; the rest of the table comes in the next groups). */
    public static final List<String> IMPLEMENTED = List.of(BARRAGE, WAVE, SUPER_KAME, DRAGON, BIND, MINE, GOD_KAME, INSTANT_KAME);

    static final double WAVE_RADIUS = 10.0, MINE_RADIUS = 3.0, MINE_TRIGGER = 1.4;
    static final int BARRAGE_BALLS = 12, SWEEP_STEPS = 10, MINE_TICKS = 300;

    private static int cd(String id) { return CcGokuMoveTable.row(id).waitTicks(); }

    private static GokuBoss goku(ZogratisBoss b) { return (GokuBoss) b; }

    /** The new moves in the order of the pack. Ids are unique and never renamed. */
    static List<Move> build() {
        List<Move> out = new ArrayList<>();
        out.add(Move.builder(BARRAGE, "Ki Blast Barrage").minPower(0).windUp(14).cooldown(cd(BARRAGE)).range(4, 28).weight(4).recovery(8)
                .tell((b, t, left, total) -> barrageTell(goku(b), t, left, total)).run((b, t) -> barrage(goku(b), t)));
        out.add(Move.builder(WAVE, "Explosive Wave").minPower(0).windUp(22).cooldown(cd(WAVE)).range(0, 9).weight(3).recovery(10)
                .tell((b, t, left, total) -> waveTell(goku(b), left, total)).run((b, t) -> wave(goku(b))));
        out.add(Move.builder(SUPER_KAME, "Super Kamehameha").minPower(0).windUp(50).cooldown(cd(SUPER_KAME)).range(8, 40).weight(3).recovery(20)
                .tell((b, t, left, total) -> beamTell(goku(b), t, left, total, 0xFFE060)).run((b, t) -> superKame(goku(b), t)));
        out.add(Move.builder(DRAGON, "Dragon Fist").minPower(0).windUp(30).cooldown(cd(DRAGON)).range(2, 8).weight(3).recovery(14)
                .tell((b, t, left, total) -> dragonTell(goku(b), t, left, total)).run((b, t) -> dragon(goku(b), t)));
        out.add(Move.builder(BIND, "God Bind").minPower(0).windUp(26).cooldown(cd(BIND)).range(6, 40).weight(2).recovery(8)
                .tell((b, t, left, total) -> bindTell(goku(b), t, left, total)).run((b, t) -> bind(goku(b), t)));
        out.add(Move.builder(MINE, "Energy Landmine").minPower(0).windUp(30).cooldown(cd(MINE)).range(4, 30).weight(2).recovery(8)
                .tell((b, t, left, total) -> mineTell(goku(b), left, total)).run((b, t) -> mines(goku(b), t)));
        out.add(Move.builder(GOD_KAME, "God Kamehameha").minPower(0).windUp(44).cooldown(cd(GOD_KAME)).range(8, 44).weight(3).recovery(18)
                .tell((b, t, left, total) -> beamTell(goku(b), t, left, total, 0x6EE8FF)).run((b, t) -> godKame(goku(b), t)));
        out.add(Move.builder(INSTANT_KAME, "Instant Kamehameha").minPower(0).windUp(30).cooldown(cd(INSTANT_KAME)).range(6, 44).weight(3).recovery(14)
                .tell((b, t, left, total) -> beamTell(goku(b), t, left, total, 0x9FD8FF)).run((b, t) -> instantKame(goku(b), t)));
        return out;
    }

    private static int rgb(GokuBoss g) { return GokuLadder.rgb(g.formIdx()) & 0xFFFFFF; }

    private static Vec3 chest(ZogratisBoss g) { return g.position().add(0.0, g.getBbHeight() * 0.62, 0.0); }

    private static Vec3 mid(LivingEntity e) { return e.position().add(0.0, e.getBbHeight() * 0.5, 0.0); }

    private static double share(String id, GokuBoss g) { return CcGokuMoveTable.hitShare(id, GokuBossConfig.hitShare()); }

    private static void push(LivingEntity f, Vec3 from, double power) {
        Vec3 away = f.position().subtract(from).multiply(1, 0, 1);
        if (away.lengthSqr() > 1e-4) f.knockback(power, -away.x, -away.z);
    }

    /** A flat line of {@code n} points from {@code a} along {@code dir} (unit) for {@code len} blocks, relative to {@code a}. */
    private static double[] lineAlong(Vec3 dir, double len, int n) {
        double[] out = new double[n * 3];
        for (int i = 0; i < n; i++) {
            double k = len * (i + 1) / n;
            out[i * 3] = dir.x * k;
            out[i * 3 + 1] = dir.y * k;
            out[i * 3 + 2] = dir.z * k;
        }
        return out;
    }

    // ================================================================ 1 Ki Blast Barrage
    private static void barrageTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        Vec3 hands = chest(g).add(g.getLookAngle().scale(0.7));
        GokuFx.gather(sl, hands, 0.45 + (total - left) * 0.03, 0xBFEFFF, 6);
        if (left % 6 == 0) BossFx.points(sl, chest(g), lineAlong(mid(t).subtract(chest(g)).normalize(), Math.min(12.0, g.distanceTo(t)), 8), 0xFFFFFF, 0.9f);
    }

    private static void barrage(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 o = chest(g);
        Vec3 dir = mid(t).subtract(o).normalize();                                   // frozen at the start: a player who runs sideways is not followed
        double yaw = Math.atan2(dir.z, dir.x);
        for (int i = 0; i < BARRAGE_BALLS; i++) {
            final int n = i;
            g.later(i * 2, () -> ball(g, sl, o, dir, yaw, n));
        }
    }

    private static void ball(GokuBoss g, ServerLevel sl, Vec3 o, Vec3 dir, double yaw, int n) {
        if (!g.isAlive()) return;
        double a = yaw + (((n % 5) - 2) * 0.07) + (g.getRandom().nextDouble() - 0.5) * 0.05;
        Vec3 d = new Vec3(Math.cos(a) * Math.sqrt(Math.max(0.0, 1.0 - dir.y * dir.y)), dir.y + (g.getRandom().nextDouble() - 0.5) * 0.06, Math.sin(a) * Math.sqrt(Math.max(0.0, 1.0 - dir.y * dir.y))).normalize();
        Vec3 from = chest(g).add(d.cross(new Vec3(0, 1, 0)).normalize().scale(n % 2 == 0 ? 0.35 : -0.35));
        Vec3 end = SdsaStrikes.clipEnd(sl, g, from, from.add(d.scale(30.0)));
        GokuFx.trail(sl, from, end, 0xBFEFFF);
        g.swing(n % 2 == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND);
        for (LivingEntity f : g.foes(34.0)) {
            Vec3 c = mid(f);
            if (GokuBossMath.distToSegment(c.x, c.y, c.z, from.x, from.y, from.z, end.x, end.y, end.z) > 0.8 + f.getBbWidth() * 0.5) continue;
            if (g.strike(f, g.base() * 0.5f, true, share(BARRAGE, g))) push(f, g.position(), 0.2);
        }
    }

    // ================================================================ 2 Explosive Wave
    private static void waveTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (left >= total - 3) g.announce("Goku crouches and his ki swells. Get ten blocks away!");
        double k = BossShapes.grow(total - left, total);
        BossFx.points(sl, g.position().add(0, 0.12, 0), BossShapes.ring(WAVE_RADIUS, 0.0, 28, 0.0), 0xFFB040, 1.2f);          // the edge of the dome, shown from the start
        BossFx.points(sl, g.position().add(0, 0.2, 0), BossShapes.ring(WAVE_RADIUS * k * 0.6, 0.0, 14, (total - left) * 0.3), 0xFFFFFF, 1.0f);
    }

    private static void wave(GokuBoss g) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 at = g.position();
        for (LivingEntity f : g.foesAround(at, WAVE_RADIUS)) {
            if (g.strike(f, g.base() * 1.2f, true, share(WAVE, g))) {
                push(f, at, 1.6);
                f.setDeltaMovement(f.getDeltaMovement().add(0, 0.45, 0));
                f.hurtMarked = true;
            }
        }
        int removed = 0;                                                                                          // the dome deletes arrows and other projectiles (at most 24)
        for (Projectile pr : sl.getEntitiesOfClass(Projectile.class, new AABB(at, at).inflate(WAVE_RADIUS), p -> p.getOwner() != g && p.distanceToSqr(at) <= WAVE_RADIUS * WAVE_RADIUS)) {
            if (removed++ >= 24) break;
            pr.discard();
        }
        GokuFx.shockwave(sl, at, rgb(g), WAVE_RADIUS);
        GokuFx.kiShock(sl, at, rgb(g), (float) WAVE_RADIUS);
        sl.playSound(null, g.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.2f, 1.1f);
    }

    // ================================================================ beams: the shared warning
    /** Hands glow and a line shows where the beam will go (the target's spot while he charges). */
    private static void beamTell(GokuBoss g, LivingEntity t, int left, int total, int rgb) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        Vec3 hands = chest(g).add(g.getLookAngle().scale(0.8));
        GokuFx.gather(sl, hands, 0.5 + (total - left) * 0.02, rgb, 6);
        if (left % 10 == 0) GokuFx.kiCharge(sl, g, hands, rgb, (total - left) / (float) Math.max(1, total));
        if (left % 9 == 0) GokuFx.beam(sl, g.getEyePosition(), mid(t), rgb);
    }

    // ================================================================ 3 Super Kamehameha
    private static void superKame(GokuBoss g, LivingEntity t) {
        Vec3 dir = mid(t).subtract(g.getEyePosition()).normalize();
        Set<Integer> seen = new HashSet<>();
        sweep(g, t, dir, 0, seen);
    }

    /** One step of the slow turn (7.5 degrees at most, every 3 ticks): he cannot follow a player who runs round him faster than that. Only one step is pending at a time. */
    private static void sweep(GokuBoss g, LivingEntity t, Vec3 dir, int step, Set<Integer> seen) {
        if (!g.isAlive() || step >= SWEEP_STEPS) return;
        Vec3 want = t.isAlive() ? mid(t).subtract(g.getEyePosition()) : dir;
        double[] d = CcGokuMoveTable.turnToward(new double[] {dir.x, dir.y, dir.z}, new double[] {want.x, want.y, want.z}, Math.toRadians(7.5));
        Vec3 nd = new Vec3(d[0], d[1], d[2]);
        g.beamAlong(nd, 40.0, 3.2, 3.2f, share(SUPER_KAME, g), 0xFFE060, seen);
        g.later(3, () -> sweep(g, t, nd, step + 1, seen));
    }

    // ================================================================ 4 Dragon Fist
    private static void dragonTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        CcGokuState s = g.ccs;
        Vec3 fist = chest(g).add(g.getLookAngle().scale(-0.4));
        GokuFx.gather(sl, fist, 0.4 + (total - left) * 0.02, 0xFFD040, 7);
        if (left > 12 || s.aim == null) {                                                                          // until 12 ticks before the punch his aim follows; then it is frozen
            Vec3 f = mid(t).subtract(chest(g));
            s.aim = new Vec3(f.x, 0.0, f.z).lengthSqr() < 1e-6 ? g.getLookAngle() : new Vec3(f.x, 0.0, f.z).normalize();
        }
        if (left % 6 == 0) BossFx.points(sl, chest(g), lineAlong(s.aim, 9.0, 9), 0xFFD040, 1.1f);               // the line of the punch: dodge sideways
    }

    private static void dragon(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        CcGokuState s = g.ccs;
        Vec3 dir = s.aim != null ? s.aim : g.getLookAngle();
        s.aim = null;
        Vec3 a = chest(g), b = a.add(dir.scale(9.0));
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        sl.playSound(null, g.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 2.0f, 0.7f);
        for (LivingEntity f : g.foesAround(g.position(), 11.0)) {
            Vec3 c = mid(f);
            if (!CcGokuMoveTable.nearSegment(new double[] {c.x, c.y, c.z}, new double[] {a.x, a.y, a.z}, new double[] {b.x, b.y, b.z}, 1.5 + f.getBbWidth() * 0.5)) continue;
            if (g.strike(f, g.base() * 3.5f, false, share(DRAGON, g))) {
                f.setDeltaMovement(f.getDeltaMovement().x * 0.2, 1.15, f.getDeltaMovement().z * 0.2);                // the dragon lifts him
                f.hurtMarked = true;
                GokuFx.helix(sl, f.position(), 3.2, 0.9, 0xFFD040, 3);
                GokuFx.burst(sl, f.position().add(0, 1, 0), 0xFFD040, 14);
            }
        }
        BossFx.points(sl, a, lineAlong(dir, 9.0, 12), 0xFFFFFF, 1.4f);
    }

    // ================================================================ 5 God Bind
    private static void bindTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        if (left >= total - 3) g.announce("Goku raises a hand: a god's grip! Allies, hit him to break it!");
        BossFx.points(sl, t.position().add(0, 0.1, 0), BossShapes.ring(1.1, 0.0, 14, (total - left) * 0.4), 0xFFA0E0, 1.3f);
        GokuFx.gather(sl, chest(g).add(g.getLookAngle().scale(0.8)), 0.6, 0xFFA0E0, 5);
    }

    private static void bind(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        CcGokuState s = g.ccs;
        long now = g.tickCount;
        Player victim = t instanceof Player p && !p.isCreative() ? p : null;
        List<Player> players = new ArrayList<>();
        for (LivingEntity f : g.foes(48.0)) if (f instanceof Player p) players.add(p);
        if (victim == null && !players.isEmpty()) victim = players.get(0);
        if (victim == null) return;
        Long seen = s.bindSeen.get(victim.getUUID());
        if (seen != null && now - seen < 1200L) {                                                                  // never the same target twice within 60 s: another one, or nothing
            victim = null;
            for (Player p : players) { Long sn = s.bindSeen.get(p.getUUID()); if (sn == null || now - sn >= 1200L) { victim = p; break; } }
            if (victim == null) return;
        }
        boolean alone = players.size() <= 1;
        s.bindVictim = victim.getUUID();
        s.bindStart = now;
        s.bindUntil = now + (alone ? 20 : 40);                                                                     // alone: 1 s only, with friends: 2 s
        s.remember(s.bindSeen, victim.getUUID(), now);
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) (s.bindUntil - now) + 2, 9, false, false), g);
        GokuFx.burst(sl, victim.position().add(0, 1, 0), 0xFFA0E0, 12);
        sl.playSound(null, victim.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5f, 0.6f);
    }

    private static void bindTick(GokuBoss g, ServerLevel sl, CcGokuState s, long now) {
        Player p = sl.getPlayerByUUID(s.bindVictim);
        if (p == null || !p.isAlive() || p.isCreative() || now >= s.bindUntil) { release(g, s, p); return; }
        p.setDeltaMovement(now - s.bindStart < 6 ? new Vec3(0.0, 0.32, 0.0) : Vec3.ZERO);                          // lifted, then held in the air
        p.hurtMarked = true;
        p.fallDistance = 0.0f;
        if (now % 5 == 0) {
            BossFx.points(sl, p.position().add(0, 0.1, 0), BossShapes.ring(0.9, 0.0, 10, now * 0.3), 0xFFA0E0, 1.1f);
            GokuFx.beam(sl, chest(g), mid(p), 0xFFA0E0);
        }
    }

    private static void release(GokuBoss g, CcGokuState s, Player p) {
        s.bindVictim = null;
        if (p != null && p.isAlive()) {
            p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false), g);                   // no fall damage after the hold
        }
    }

    // ================================================================ 6 Energy Landmine
    private static void mineTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (left >= total - 3) g.announce("Goku scatters small lights on the ground. Watch your step, or shoot them!");
        GokuFx.gather(sl, g.position().add(0, 0.4, 0), 1.2, 0xFFE040, 6);
    }

    private static void mines(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        CcGokuState s = g.ccs;
        s.mines.clear();
        double a0 = g.getRandom().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < CcGokuState.MAX_MINES; i++) {
            double a = a0 + i * Math.PI / 3.0, r = 3.0 + g.getRandom().nextDouble() * 4.0;
            Vec3 spot = ZogratisBoss.groundOrNull(sl, t.position().add(Math.cos(a) * r, 0.0, Math.sin(a) * r));
            if (spot != null && GokuArts.inLeash(g, spot)) s.mines.add(spot);
        }
        s.minesUntil = g.tickCount + MINE_TICKS;
        for (Vec3 m : s.mines) GokuFx.burst(sl, m.add(0, 0.3, 0), 0xFFE040, 4);
        sl.playSound(null, g.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.HOSTILE, 1.6f, 0.5f);
    }

    private static void mineTick(GokuBoss g, ServerLevel sl, CcGokuState s, long now) {
        if (now >= s.minesUntil || !g.isAlive()) { s.mines.clear(); return; }
        for (int i = s.mines.size() - 1; i >= 0; i--) {
            Vec3 m = s.mines.get(i);
            BossFx.points(sl, m.add(0, 0.25, 0), BossShapes.ring(0.35, 0.0, 6, now * 0.2), 0xFFE040, 1.1f);
            boolean trig = !g.foesAround(m, MINE_TRIGGER).isEmpty()
                    || !sl.getEntitiesOfClass(Projectile.class, new AABB(m, m).inflate(MINE_TRIGGER), p -> p.getOwner() != g).isEmpty();      // a step or a shot sets it off
            if (!trig) continue;
            s.mines.remove(i);
            for (LivingEntity f : g.foesAround(m, MINE_RADIUS)) if (g.strike(f, g.base() * 1.5f, true, share(MINE, g))) push(f, m, 0.9);
            GokuFx.burst(sl, m.add(0, 0.5, 0), 0xFFE040, 14);
            GokuFx.ring(sl, m, MINE_RADIUS, 0xFFE040, 14);
            sl.playSound(null, BlockPos.containing(m), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.4f);
        }
    }

    // ================================================================ 7 God Kamehameha, 8 Instant Kamehameha
    private static void godKame(GokuBoss g, LivingEntity t) {
        Vec3 dir = mid(t).subtract(g.getEyePosition()).normalize();
        g.beamAlong(dir, 44.0, 1.8, 3.8f, share(GOD_KAME, g), 0x6EE8FF, null);     // magic damage: armour does not stop it
    }

    private static void instantKame(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 from = g.position();
        Vec3 spot = null;
        double a0 = g.getRandom().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6 && spot == null; i++) {                                                              // at most 6 tries for a safe place next to the target
            double a = a0 + i * Math.PI / 3.0;
            Vec3 c = ZogratisBoss.groundOrNull(sl, t.position().add(Math.cos(a) * 2.6, 0.0, Math.sin(a) * 2.6));
            if (c != null && GokuArts.inLeash(g, c) && g.blinkTo(c)) spot = c;
        }
        if (spot != null) {
            GokuFx.kiAfterimage(sl, from, spot, rgb(g));
            BossFx.points(sl, spot.add(0, 0.1, 0), BossShapes.ring(1.4, 0.0, 12, 0.0), 0x9FD8FF, 1.4f);          // where he reappears: the cue to move
        }
        g.later(12, () -> {
            if (!g.isAlive() || !t.isAlive()) return;
            g.beamAlong(mid(t).subtract(g.getEyePosition()).normalize(), 30.0, 1.6, 3.2f, share(INSTANT_KAME, g), 0x9FD8FF, null);
        });
    }

    // ================================================================ per tick and on hit (called by GokuBoss, cheap when idle)
    static void tick(GokuBoss g, ServerLevel sl) {
        CcGokuState s = g.ccs;
        if (s.idle()) return;
        long now = g.tickCount;
        if (s.bindVictim != null) bindTick(g, sl, s, now);
        if (!s.mines.isEmpty() && now % 4 == 0) mineTick(g, sl, s, now);
    }

    /** A friend of the held player hit him: the bind breaks. */
    static void onHurt(GokuBoss g, DamageSource source) {
        CcGokuState s = g.ccs;
        if (s.bindVictim != null && source.getEntity() instanceof Player p && !p.getUUID().equals(s.bindVictim)) {
            release(g, s, g.level() instanceof ServerLevel sl ? sl.getPlayerByUUID(s.bindVictim) : null);
        }
    }

    /** Everything he left behind (mines, a held player) goes: death, removal, a lost fight. */
    static void clear(GokuBoss g) {
        CcGokuState s = g.ccs;
        if (s.bindVictim != null && g.level() instanceof ServerLevel sl) release(g, s, sl.getPlayerByUUID(s.bindVictim));
        s.clear();
    }

    // ================================================================ test seam (used by the CI self-test; never by the game)
    /** Draws every warning of this group once and fires the instant ones against {@code foe}; returns a report of what hit. Leaves no state behind. */
    static String testAll(GokuBoss g, LivingEntity foe) {
        List<String> notes = new ArrayList<>();
        for (Move m : build()) {
            if (m.tell() == null) notes.add(m.id() + " has no warning");
            else {
                m.tell().tell(g, foe, m.windUpTicks(), m.windUpTicks());
                m.tell().tell(g, foe, m.windUpTicks() / 2, m.windUpTicks());
                m.tell().tell(g, foe, 3, m.windUpTicks());
            }
        }
        float before = foe.getHealth();
        foe.invulnerableTime = 0;
        wave(g);
        foe.invulnerableTime = 0;
        dragon(g, foe);
        foe.invulnerableTime = 0;
        godKame(g, foe);
        float lost = before - foe.getHealth();
        mines(g, foe);
        int placed = g.ccs.mines.size();
        if (placed > CcGokuState.MAX_MINES) notes.add("too many mines " + placed);
        tick(g, (ServerLevel) g.level());
        clear(g);
        if (!g.ccs.mines.isEmpty() || g.ccs.bindVictim != null) notes.add("state left behind");
        notes.add("lost " + Math.round(lost * 10f) / 10f + " health, mines " + placed);
        return String.join(", ", notes);
    }
}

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
            GOD_KAME = "god_kamehameha", INSTANT_KAME = "instant_kamehameha",
            KAIO_KAME = "kaioken_kamehameha", RUSH = "kaioken_20_rush", EXTREME = "extreme_kamehameha", BIG_BANG = "universe_tree_ball", HAKAI = "hakai",
            COUNTER = "ui_counter", SLIDING = "silver_kamehameha", FINAL_BOMB = "final_spirit_bomb";

    /** The new attacks that are cast (the self test and the admin command read it). */
    public static final List<String> IMPLEMENTED = List.of(BARRAGE, WAVE, SUPER_KAME, DRAGON, BIND, MINE, GOD_KAME, INSTANT_KAME,
            KAIO_KAME, RUSH, EXTREME, BIG_BANG, HAKAI, SLIDING, FINAL_BOMB);

    /** Is this table row coded? (the casts above, and the Ultra Instinct Counter, which answers a dodge instead of being cast) */
    public static boolean coded(String id) { return IMPLEMENTED.contains(id) || COUNTER.equals(id); }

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
        out.add(Move.builder(KAIO_KAME, "Kaio-ken Kamehameha x10").minPower(0).windUp(40).cooldown(cd(KAIO_KAME)).range(8, 44).weight(3).recovery(60)       // 60 ticks of recovery: he cannot move for 3 s and is exposed
                .tell((b, t, left, total) -> beamTell(goku(b), t, left, total, 0xFF4060)).run((b, t) -> kaioKame(goku(b), t)));
        out.add(Move.builder(RUSH, "Kaio-ken x20 Rush").minPower(0).windUp(20).cooldown(cd(RUSH)).range(0, 24).weight(3).recovery(20)
                .tell((b, t, left, total) -> rushTell(goku(b), t, left, total)).run((b, t) -> rush(goku(b), t)));
        out.add(Move.builder(EXTREME, "Extreme Kamehameha").minPower(0).windUp(24).cooldown(cd(EXTREME)).range(2, 24).weight(3).recovery(30)
                .tell((b, t, left, total) -> extremeTell(goku(b), t, left, total)).run((b, t) -> extreme(goku(b), t)));
        out.add(Move.builder(BIG_BANG, "Universe Tree Ball, Big Bang").minPower(0).windUp(100).cooldown(cd(BIG_BANG)).range(0, 48).weight(2).ultimate().recovery(70)
                .tell((b, t, left, total) -> bangTell(goku(b), left, total)).run((b, t) -> bang(goku(b))));
        out.add(Move.builder(HAKAI, "Hakai").minPower(0).windUp(40).cooldown(cd(HAKAI)).range(0, 48).weight(2).recovery(10)
                .tell((b, t, left, total) -> hakaiTell(goku(b), left, total)).run((b, t) -> hakai(goku(b))));
        out.add(Move.builder(SLIDING, "Sliding Kamehameha").minPower(0).windUp(30).cooldown(cd(SLIDING)).range(8, 44).weight(3).recovery(14)
                .tell((b, t, left, total) -> beamTell(goku(b), t, left, total, 0xE8F0FF)).run((b, t) -> sliding(goku(b), t)));
        out.add(Move.builder(FINAL_BOMB, "Universe 7's Spirit Bomb").minPower(0).windUp(240).cooldown(cd(FINAL_BOMB)).range(0, 56).weight(1).ultimate().recovery(80)
                .tell((b, t, left, total) -> finalBombTell(goku(b), left, total)).run((b, t) -> finalBomb(goku(b))));
        // the Ultra Instinct Counter (ui_counter) is not a cast: it answers a dodge (GokuBoss.tryDodge -> counter)
        return out;
    }

    /** The moves a player may be hit by several times in one move: the table's limit is for the WHOLE move, so it is spent hit by hit and the last hits are cut. */
    static final class Budget {
        private final java.util.Map<Integer, Double> spent = new java.util.HashMap<>();
        final double total;

        Budget(double total) { this.total = total; }

        /** One blow of the move; returns whether it landed. The victim's health lost is counted against the move's share of their maximum health. */
        boolean hit(GokuBoss g, LivingEntity f, float base, boolean magic) {
            double left = total - spent.getOrDefault(f.getId(), 0.0);
            if (left <= 0.0005) return false;
            float before = f.getHealth() + f.getAbsorptionAmount();
            boolean landed = g.strike(f, base, magic, left);
            float lost = before - (f.getHealth() + f.getAbsorptionAmount());
            if (f instanceof Player && lost > 0f) spent.merge(f.getId(), (double) lost / Math.max(1.0, f.getMaxHealth()), Double::sum);
            return landed;
        }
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

    /** Where his hands hold the ki of a Kamehameha: at his right hip in the 3D look, else in front of him. */
    static Vec3 kameHands(GokuBoss g) {
        if (!GokuFx.solid()) return g.position().add(g.getLookAngle().scale(0.8)).add(0, g.getBbHeight() * 0.65, 0);
        double y = Math.toRadians(g.getYRot());
        return g.position().add(-Math.cos(y) * 0.42 - Math.sin(y) * 0.12, g.getBbHeight() * 0.42, -Math.sin(y) * 0.42 + Math.cos(y) * 0.12);
    }

    /** The ki in his hand while he warns (the 3D look only: before it was dust). */
    private static void hold(GokuBoss g, ServerLevel sl, Vec3 hand, int rgb, int left, int total) {
        if (GokuFx.solid() && GokuFx.due(total, left, 12)) GokuFx.kiCharge(sl, g, hand, rgb, (total - left) / (float) Math.max(1, total));
    }

    // ================================================================ 1 Ki Blast Barrage
    private static void barrageTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        Vec3 hands = chest(g).add(g.getLookAngle().scale(0.7));
        GokuFx.gather(sl, hands, 0.45 + (total - left) * 0.03, 0xBFEFFF, 6);
        hold(g, sl, hands, 0x9FD8FF, left, total);
        if (left % 6 == 0) BossFx.points(sl, chest(g), lineAlong(mid(t).subtract(chest(g)).normalize(), Math.min(12.0, g.distanceTo(t)), 8), 0xFFFFFF, 0.9f);
    }

    private static void barrage(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 o = chest(g);
        Vec3 dir = mid(t).subtract(o).normalize();                                   // frozen at the start: a player who runs sideways is not followed
        double yaw = Math.atan2(dir.z, dir.x);
        Budget budget = new Budget(share(BARRAGE, g));                               // the 4 % is for the whole barrage
        for (int i = 0; i < BARRAGE_BALLS; i++) {
            final int n = i;
            g.later(i * 2, () -> ball(g, sl, o, dir, yaw, n, budget));
        }
    }

    private static void ball(GokuBoss g, ServerLevel sl, Vec3 o, Vec3 dir, double yaw, int n, Budget budget) {
        if (!g.isAlive()) return;
        double a = yaw + (((n % 5) - 2) * 0.07) + (g.getRandom().nextDouble() - 0.5) * 0.05;
        Vec3 d = new Vec3(Math.cos(a) * Math.sqrt(Math.max(0.0, 1.0 - dir.y * dir.y)), dir.y + (g.getRandom().nextDouble() - 0.5) * 0.06, Math.sin(a) * Math.sqrt(Math.max(0.0, 1.0 - dir.y * dir.y))).normalize();
        Vec3 from = chest(g).add(d.cross(new Vec3(0, 1, 0)).normalize().scale(n % 2 == 0 ? 0.35 : -0.35));
        Vec3 end = SdsaStrikes.clipEnd(sl, g, from, from.add(d.scale(30.0)));
        GokuFx.trail(sl, from, end, 0xBFEFFF);
        GokuFx.blast(sl, from, end, 0x9FD8FF);
        g.swing(n % 2 == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND);
        for (LivingEntity f : g.foes(34.0)) {
            Vec3 c = mid(f);
            if (GokuBossMath.distToSegment(c.x, c.y, c.z, from.x, from.y, from.z, end.x, end.y, end.z) > 0.8 + f.getBbWidth() * 0.5) continue;
            if (budget.hit(g, f, g.base() * 0.5f, true)) push(f, g.position(), 0.2);
        }
    }

    // ================================================================ 2 Explosive Wave
    private static void waveTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (left >= total - 3) g.announce("Goku crouches and his ki swells. Get ten blocks away!");
        double k = BossShapes.grow(total - left, total);
        BossFx.points(sl, g.position().add(0, 0.12, 0), BossShapes.ring(WAVE_RADIUS, 0.0, 28, 0.0), 0xFFB040, 1.2f);          // the edge of the dome, shown from the start
        BossFx.points(sl, g.position().add(0, 0.2, 0), BossShapes.ring(WAVE_RADIUS * k * 0.6, 0.0, 14, (total - left) * 0.3), 0xFFFFFF, 1.0f);
        hold(g, sl, chest(g), rgb(g), left, total);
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
        Vec3 hands = GokuFx.solid() ? kameHands(g) : chest(g).add(g.getLookAngle().scale(0.8));
        GokuFx.gather(sl, hands, 0.5 + (total - left) * 0.02, rgb, 6);
        if (GokuFx.solid() ? GokuFx.due(total, left, 12) : left % 10 == 0) GokuFx.kiCharge(sl, g, hands, rgb, (total - left) / (float) Math.max(1, total));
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
        hold(g, sl, fist, 0xFFD040, left, total);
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
        boolean flown = false;
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        sl.playSound(null, g.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 2.0f, 0.7f);
        for (LivingEntity f : g.foesAround(g.position(), 11.0)) {
            Vec3 c = mid(f);
            if (!CcGokuMoveTable.nearSegment(new double[] {c.x, c.y, c.z}, new double[] {a.x, a.y, a.z}, new double[] {b.x, b.y, b.z}, 1.5 + f.getBbWidth() * 0.5)) continue;
            if (g.strike(f, g.base() * 3.5f, false, share(DRAGON, g))) {
                f.setDeltaMovement(f.getDeltaMovement().x * 0.2, 1.15, f.getDeltaMovement().z * 0.2);                // the dragon lifts him
                f.hurtMarked = true;
                if (!flown) GokuFx.dragon(sl, f, a.add(dir.scale(0.6)), 0xFFC832);                                  // one dragon a punch, round the first he hits
                flown = true;
                GokuFx.helix(sl, f.position(), 3.2, 0.9, 0xFFD040, 3);
                GokuFx.burst(sl, f.position().add(0, 1, 0), 0xFFD040, 14);
            }
        }
        if (!flown) GokuFx.dragonMiss(sl, b.subtract(0, g.getBbHeight() * 0.5, 0), a.add(dir.scale(0.6)), 0xFFC832);              // a miss: it flies on to the end of the punch
        if (!GokuFx.solid()) BossFx.points(sl, a, lineAlong(dir, 9.0, 12), 0xFFFFFF, 1.4f);
    }

    // ================================================================ 5 God Bind
    private static void bindTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        if (left >= total - 3) g.announce("Goku raises a hand: a god's grip! Allies, hit him to break it!");
        BossFx.points(sl, t.position().add(0, 0.1, 0), BossShapes.ring(1.1, 0.0, 14, (total - left) * 0.4), 0xFFA0E0, 1.3f);
        GokuFx.gather(sl, chest(g).add(g.getLookAngle().scale(0.8)), 0.6, 0xFFA0E0, 5);
        hold(g, sl, chest(g).add(g.getLookAngle().scale(0.8)), 0xFFA0E0, left, total);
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
        GokuFx.bindRings(sl, victim, 0xFFC832, (int) (s.bindUntil - now) + 4);
        sl.playSound(null, victim.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5f, 0.6f);
    }

    private static void bindTick(GokuBoss g, ServerLevel sl, CcGokuState s, long now) {
        Player p = sl.getPlayerByUUID(s.bindVictim);
        if (p == null || !p.isAlive() || p.isCreative() || now >= s.bindUntil) { release(g, s, p); return; }
        p.setDeltaMovement(now - s.bindStart < 6 ? new Vec3(0.0, 0.32, 0.0) : Vec3.ZERO);                          // lifted, then held in the air
        p.hurtMarked = true;
        p.fallDistance = 0.0f;
        if (now % 5 == 0 && !GokuFx.solid()) {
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
        hold(g, sl, chest(g).add(g.getLookAngle().scale(0.7)), 0xFFE040, left, total);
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
        for (Vec3 m : s.mines) if (GokuFx.solid()) GokuFx.mine(sl, m.add(0, 0.45, 0), 0xFFE040, 24); else GokuFx.burst(sl, m.add(0, 0.3, 0), 0xFFE040, 4);
        sl.playSound(null, g.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.HOSTILE, 1.6f, 0.5f);
    }

    private static void mineTick(GokuBoss g, ServerLevel sl, CcGokuState s, long now) {
        if (now >= s.minesUntil || !g.isAlive()) { s.mines.clear(); return; }
        for (int i = s.mines.size() - 1; i >= 0; i--) {
            Vec3 m = s.mines.get(i);
            if (GokuFx.solid()) { if (now % 20 == 0) GokuFx.mine(sl, m.add(0, 0.45, 0), 0xFFE040, 24); }
            else BossFx.points(sl, m.add(0, 0.25, 0), BossShapes.ring(0.35, 0.0, 6, now * 0.2), 0xFFE040, 1.1f);
            boolean trig = !g.foesAround(m, MINE_TRIGGER).isEmpty()
                    || !sl.getEntitiesOfClass(Projectile.class, new AABB(m, m).inflate(MINE_TRIGGER), p -> p.getOwner() != g).isEmpty();      // a step or a shot sets it off
            if (!trig) continue;
            s.mines.remove(i);
            for (LivingEntity f : g.foesAround(m, MINE_RADIUS)) if (g.strike(f, g.base() * 1.5f, true, share(MINE, g))) push(f, m, 0.9);
            GokuFx.mine(sl, m.add(0, 0.45, 0), 0xFFE040, 1);
            if (GokuFx.solid()) GokuFx.kiShock(sl, m, 0xFFE040, (float) MINE_RADIUS);
            else GokuFx.burst(sl, m.add(0, 0.5, 0), 0xFFE040, 14);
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

    // ================================================================ 9 Kaio-ken Kamehameha x10 (costs him health)
    /** The strain of a Kaio-ken move: he pays this share of his maximum health, never below the floor of his bar (so it is his weak spot, never his end). */
    static void pay(GokuBoss g, double share) {
        float floor = GokuLadder.floorHp(g.getMaxHealth(), GokuBossConfig.formFloor());
        float to = Math.max(floor, g.getHealth() - (float) (g.getMaxHealth() * share));
        if (to < g.getHealth()) g.setHealthQuiet(to);
    }

    private static void kaioKame(GokuBoss g, LivingEntity t) {
        pay(g, 0.03);
        Vec3 dir = mid(t).subtract(g.getEyePosition()).normalize();
        g.beamAlong(dir, 44.0, 2.2, 4.2f, share(KAIO_KAME, g), 0xFF4060, null);       // a blue beam in a red flame; after it he stands still for 3 s (recovery)
    }

    // ================================================================ 10 Kaio-ken x20 Rush
    private static void rushTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        double k = BossShapes.grow(total - left, total);
        BossFx.points(sl, t.position().add(0, 0.1, 0), BossShapes.ring(2.6, 0.0, 18, (total - left) * 0.5), 0xFF4060, 1.3f);
        BossFx.points(sl, t.position().add(0, 0.12, 0), BossShapes.ring(2.6 * k, 0.0, 9, 0.0), 0xFFFFFF, 1.0f);
        GokuFx.aura(sl, g, 0xFF4060, true);
    }

    private static void rush(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        pay(g, 0.05);
        Budget budget = new Budget(share(RUSH, g));                                   // nine hits from all sides in 2 s: 36 % for the whole rush
        double a0 = g.getRandom().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 9; i++) {
            final int n = i;
            g.later(i * 2, () -> {
                if (!g.isAlive() || !t.isAlive() || g.distanceTo(t) > 30.0) return;
                double a = a0 + n * Math.PI * 2.0 / 9.0 * 4.0;                          // a different side every time
                Vec3 spot = ZogratisBoss.groundOrNull(sl, t.position().add(Math.cos(a) * 2.2, 0.0, Math.sin(a) * 2.2));
                Vec3 from = g.position();
                if (spot != null && GokuArts.inLeash(g, spot) && g.blinkTo(spot)) GokuFx.kiAfterimage(sl, from, spot, 0xFF4060);
                if (g.distanceTo(t) <= 4.5 && budget.hit(g, t, g.base() * (4.0f / 9.0f), false)) {
                    push(t, g.position(), 0.35);
                    BossFx.spark(sl, FxOld.CRIT, mid(t), 4, 0.3, 0.2);
                }
            });
        }
    }

    // ================================================================ 11 Extreme Kamehameha
    private static void extremeTell(GokuBoss g, LivingEntity t, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl) || t == null) return;
        CcGokuState s = g.ccs;
        if (left > 6 || s.aim == null) s.aim = t.position();                                // the spot of the first punch is frozen for the last 6 ticks: step away from it
        BossFx.points(sl, s.aim.add(0, 0.1, 0), BossShapes.ring(2.2, 0.0, 16, (total - left) * 0.4), 0xFFD860, 1.3f);
        GokuFx.gather(sl, chest(g).add(g.getLookAngle().scale(0.6)), 0.5, 0xFFD860, 5);
        hold(g, sl, chest(g).add(g.getLookAngle().scale(0.6)), 0xFFD860, left, total);
    }

    private static void extreme(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        CcGokuState s = g.ccs;
        Vec3 spot = s.aim != null ? s.aim : t.position();
        s.aim = null;
        Budget budget = new Budget(share(EXTREME, g));                                  // the punches and the beam share the 42 %
        Vec3 from = g.position();
        Vec3 stand = ZogratisBoss.groundOrNull(sl, spot.add(g.position().subtract(spot).multiply(1, 0, 1).normalize().scale(1.8)));
        if (stand != null && GokuArts.inLeash(g, stand) && g.blinkTo(stand)) GokuFx.kiAfterimage(sl, from, stand, 0xFFD860);
        // the first punch: it only lands on whoever is still at the marked spot. Dodge it and no storm and no beam follow.
        boolean landedFirst = false;
        for (LivingEntity f : g.foesAround(spot, 2.4)) if (budget.hit(g, f, g.base() * 0.6f, false)) { landedFirst = true; push(f, g.position(), 0.5); }
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        GokuFx.burst(sl, spot.add(0, 1, 0), 0xFFD860, 10);
        if (!landedFirst) return;
        for (int i = 1; i <= 6; i++) {
            final int n = i;
            g.later(i * 2, () -> {
                if (!g.isAlive()) return;
                g.swing(n % 2 == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND);
                for (LivingEntity f : g.foesAround(g.position().add(g.getLookAngle().scale(2.0)), 3.0)) budget.hit(g, f, g.base() * 0.6f, false);
                GokuFx.burst(sl, g.position().add(g.getLookAngle().scale(2.0)).add(0, 1, 0), 0xFFD860, 4);
            });
        }
        g.later(18, () -> {
            if (!g.isAlive() || !t.isAlive()) return;
            Vec3 dir = mid(t).subtract(g.getEyePosition()).normalize();
            Set<Integer> seen = new HashSet<>();
            int hits = 0;
            // the beam is full of golden lightning: the shared budget keeps the whole move under 42 %
            for (LivingEntity f : g.foes(48.0)) {
                Vec3 c = mid(f), e = g.getEyePosition();
                if (CcGokuMoveTable.nearSegment(new double[] {c.x, c.y, c.z}, new double[] {e.x, e.y, e.z}, new double[] {e.x + dir.x * 44, e.y + dir.y * 44, e.z + dir.z * 44}, 2.4 + f.getBbWidth() * 0.5) && seen.add(f.getId())
                        && budget.hit(g, f, g.base() * 2.2f, true)) { hits++; push(f, g.position(), 0.9); }
            }
            GokuFx.shoot(sl, g, g.getEyePosition(), g.getEyePosition().add(dir.scale(44)), 0xFFD860, 1.4f);
            GokuFx.burst(sl, g.getEyePosition().add(dir.scale(10)), 0xFFFFFF, 8);
        });
    }

    // ================================================================ 12 Universe Tree Ball, Big Bang
    static final double BANG_RADIUS = 24.0;

    private static void bangTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (left >= total - 3) g.announce("A tiny ball glows in Goku's hand and grows. Leave the bright ring: you have five seconds!");
        double grow = 0.3 + 3.2 * (total - left) / (double) Math.max(1, total);
        Vec3 hand = g.position().add(0, g.getBbHeight() + 1.2, 0);
        GokuFx.gather(sl, hand, grow, 0xFFD860, 8);
        if (GokuFx.solid() ? GokuFx.due(total, left, 18) : left % 20 == 0) GokuFx.kiSphere(sl, g, hand, 0xFFD860, (float) grow);
        BossFx.points(sl, g.position().add(0, 0.12, 0), BossShapes.ring(BANG_RADIUS, 0.0, 32, (total - left) * 0.05), 0xFFFFFF, 1.6f);     // the edge of the blast, bright
    }

    private static void bang(GokuBoss g) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 at = g.position();
        for (LivingEntity f : g.foesAround(at, BANG_RADIUS)) {
            if (g.strike(f, g.base() * 4.8f, true, share(BIG_BANG, g))) push(f, at, 1.6);
        }
        GokuFx.fall(sl, g, at.add(0, g.getBbHeight() + 1.2, 0), at, 0xFFD860, 3.5f);
        GokuFx.burst(sl, at.add(0, 2, 0), 0xFFD860, 30);
        GokuFx.shockwave(sl, at, 0xFFD860, BANG_RADIUS);
        GokuFx.kiShock(sl, at, 0xFFD860, (float) BANG_RADIUS);
        sl.playSound(null, g.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4.0f, 0.5f);
    }

    // ================================================================ 13 Hakai
    private static final String SUMMON_TAG = com.newuniverse.nusmp.skill.SummonerSkill.SUMMON_TAG, OWNER_KEY = com.newuniverse.nusmp.skill.SummonerSkill.OWNER_KEY;

    /** One summoned creature of a player (a card summon of this mod: tagged and with an owner who is a player). Never a player, a pet, a boss or any other creature. Null when there is none within 48 blocks. */
    static LivingEntity hakaiTarget(GokuBoss g) {
        if (!(g.level() instanceof ServerLevel sl)) return null;
        for (net.minecraft.world.entity.Mob m : sl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(48.0), x -> x.isAlive() && x.getTags().contains(SUMMON_TAG) && x.getPersistentData().hasUUID(OWNER_KEY))) {
            if (com.newuniverse.nusmp.entity.zogratis.ZogratisEntities.isFamily(m) || m instanceof net.minecraft.world.entity.TamableAnimal) continue;      // never a pet or one of the bosses
            if (sl.getPlayerByUUID(m.getPersistentData().getUUID(OWNER_KEY)) != null) return m;
        }
        return null;
    }

    private static void hakaiTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        LivingEntity v = hakaiTarget(g);
        Vec3 hand = chest(g).add(g.getLookAngle().scale(0.8));
        GokuFx.gather(sl, hand, 0.35 + (total - left) * 0.02, 0xB040FF, 6);
        hold(g, sl, hand, 0xB040FF, left, total);                    // the purple ball forms in his hand: hit him now and it fails
        if (v != null && left % 6 == 0) GokuFx.beam(sl, hand, mid(v), 0xB040FF);
        if (left >= total - 3) g.announce("A purple ball forms in Goku's hand. Hit him to stop it!");
    }

    private static void hakai(GokuBoss g) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (g.hitDuringWindup()) { g.say("Heh, you stopped it!"); return; }                   // a hit during the 2 s of the purple ball breaks it
        LivingEntity v = hakaiTarget(g);
        if (v == null) return;
        Vec3 at = mid(v);
        GokuFx.burst(sl, at, 0xB040FF, 16);
        GokuFx.ring(sl, v.position(), 1.6, 0xB040FF, 14);
        if (GokuFx.solid()) GokuFx.kiShock(sl, v.position(), 0xB040FF, 2f);
        sl.playSound(null, v.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.4f, 1.6f);
        java.util.UUID owner = v.getPersistentData().getUUID(OWNER_KEY);
        v.discard();                                                                            // it goes home, and its owner cannot call a summon for 60 s
        com.newuniverse.nusmp.skill.SummonBan.ban(owner, sl.getGameTime(), sl.getGameTime() + 1200L);
        Player p = sl.getPlayerByUUID(owner);
        if (p != null) p.displayClientMessage(net.minecraft.network.chat.Component.literal("Goku's Hakai sent your summon home. You cannot call a summon for 60 seconds."), true);
    }

    // ================================================================ 15 Sliding Kamehameha
    private static void sliding(GokuBoss g, LivingEntity t) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 from = g.position();
        Vec3 toT = t.position().subtract(from).multiply(1, 0, 1);
        boolean through = t.isUsingItem() || t.getTags().contains("nusmp_channeling");        // the target is holding a beam / charging: he slides in along it, closer and faster
        Vec3 spot = toT.lengthSqr() < 1e-4 ? null : ZogratisBoss.groundOrNull(sl, t.position().subtract(toT.normalize().scale(through ? 2.4 : 4.0)));
        if (spot != null && GokuArts.inLeash(g, spot) && g.blinkTo(spot)) GokuFx.kiAfterimage(sl, from, spot, 0xE8F0FF);   // he slides in with the beam already in his hands
        GokuFx.trail(sl, from.add(0, 1, 0), g.position().add(0, 1, 0), 0xE8F0FF);
        g.later(through ? 4 : 8, () -> {
            if (!g.isAlive() || !t.isAlive()) return;
            g.beamAlong(mid(t).subtract(g.getEyePosition()).normalize(), 36.0, 2.0, 4.8f, share(SLIDING, g), 0xE8F0FF, null);
        });
    }

    // ================================================================ 16 Universe 7's Spirit Bomb
    private static void finalBombTell(GokuBoss g, int left, int total) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        if (left >= total - 3) g.announce("Goku lifts his arms: the whole universe lends him its strength! Hit him, all together, to break it!");
        double grow = 0.8 + 4.5 * (total - left) / (double) Math.max(1, total);
        Vec3 over = g.position().add(0, g.getBbHeight() + 4.0, 0);
        GokuFx.gather(sl, over, grow, 0xBFE8FF, 8);
        if (GokuFx.solid() ? GokuFx.due(total, left, 18) : left % 20 == 0) GokuFx.kiSphere(sl, g, over, 0xBFE8FF, (float) grow);
        if (left % 30 == 0) BossFx.points(sl, g.arenaCenter().add(0, 0.2, 0), BossShapes.ring(ZogratisBoss.ARENA_RADIUS * 0.5, 0.0, 32, left * 0.02), 0xBFE8FF, 1.5f);
    }

    private static void finalBomb(GokuBoss g) {
        if (!(g.level() instanceof ServerLevel sl)) return;
        Vec3 c = g.arenaCenter();
        Budget budget = new Budget(share(FINAL_BOMB, g));
        for (LivingEntity f : g.foesAround(c, ZogratisBoss.ARENA_RADIUS)) if (budget.hit(g, f, g.base() * 5.0f, true)) push(f, c, 1.2);
        GokuFx.burst(sl, c.add(0, 2, 0), 0xBFE8FF, 30);
        GokuFx.shockwave(sl, c, 0xBFE8FF, ZogratisBoss.ARENA_RADIUS * 0.6);
        GokuFx.fall(sl, g, g.position().add(0, g.getBbHeight() + 4.0, 0), c, 0xBFE8FF, 5.3f);
        if (GokuFx.solid()) g.later(GokuFx.FALL_TICKS - 1, () -> GokuFx.kiShock(sl, c, 0xBFE8FF, (float) (ZogratisBoss.ARENA_RADIUS * 0.6)));
        sl.playSound(null, BlockPos.containing(c), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 5.0f, 0.4f);
    }

    // ================================================================ 14 Ultra Instinct Counter (an answer, not a cast)
    /** After a dodge: he hits the attacker back (once every 4 s, only a foe within 6 blocks). */
    static void counter(GokuBoss g, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity a) || !g.isFoe(a) || g.distanceTo(a) > 6.0) return;
        long now = g.tickCount;
        if (now - g.ccs.counterAt < 80L) return;
        g.ccs.counterAt = now;
        g.later(3, () -> {
            if (!g.isAlive() || !a.isAlive() || !(g.level() instanceof ServerLevel sl)) return;
            Vec3 from = g.position();
            Vec3 spot = ZogratisBoss.groundOrNull(sl, a.position().subtract(a.getLookAngle().multiply(1, 0, 1).normalize().scale(1.6)));
            if (spot != null && GokuArts.inLeash(g, spot) && g.blinkTo(spot)) GokuFx.kiAfterimage(sl, from, spot, 0xD8E4FF);
            if (g.strike(a, g.base() * 1.6f, false, share(COUNTER, g))) push(a, g.position(), 0.6);
            GokuFx.burst(sl, a.position().add(0, 1, 0), 0xD8E4FF, 8);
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

    /** Tells the advancements of the players near him (at most the players of one scan: 10 counted, within 64 blocks) that something happened: form changes and a broken final Spirit Bomb. */
    static void fire(GokuBoss g, String key, String arg) {
        int n = 0;
        for (LivingEntity f : g.foes(64.0)) {
            if (n++ >= GokuBoss.SCAN_MAX) break;
            if (f instanceof net.minecraft.server.level.ServerPlayer sp) com.newuniverse.nusmp.quests.NusmpEvents.fire(sp, key, arg);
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

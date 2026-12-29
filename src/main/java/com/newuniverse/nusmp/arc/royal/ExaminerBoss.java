package com.newuniverse.nusmp.arc.royal;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcEntities;
import com.newuniverse.nusmp.arc.ArcLook;
import com.newuniverse.nusmp.arc.early.EarlyBoss;
import com.newuniverse.nusmp.arc.early.EarlyGeometry;
import com.newuniverse.nusmp.arc.early.EarlyMoves;
import com.newuniverse.nusmp.arc.early.Window;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the examiner of the Royal Knights Selection Test is a test of patience and timing, so the fight is built on one mechanic. In the <b>Parry Stance</b>
 * every blow that lands from the front is turned (no damage, the attacker is thrown back); after {@link RoyalTable#E_PARRIES} parries he is winded and open for
 * three seconds. Hitting the stance harder does nothing: the lesson is to wait it out, hit from the side or behind, or cut it with anti-magic. The rest is a
 * swordsman's kit (wind blades, slash, thrust, a test of speed, a circle) and the Final Verdict, a locked circle followed by two rings that are jumped.
 * Cost: no entity spawns, no block changes; one stance window and one counter.
 */
public class ExaminerBoss extends EarlyBoss {
    public static final ArcCharacter CHARACTER = RoyalTable.EXAMINER;
    public static final DeferredHolder<EntityType<?>, EntityType<ExaminerBoss>> TYPE = ArcEntities.boss(CHARACTER.id(), ExaminerBoss::new, 0.62f, 1.95f,
            new ArcLook(RoyalBosses.BODY, RoyalBosses.BODY_HEIGHT, 1.6f, 2.6f, 0.5f, 1.4f, 0.8f, true), ExaminerBoss::createAttributes);

    private static final int RGB = CHARACTER.color(), ACCENT = CHARACTER.accent(), WARN = 0xFF4A4A;
    private static final int ARGB = 0xFF000000 | RGB;

    private final Window stance = new Window();
    private int parries;

    public ExaminerBoss(EntityType<ExaminerBoss> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), CHARACTER.armor() * 0.5);
    }

    @Override public ArcCharacter character() { return CHARACTER; }
    @Override protected ChatFormatting chatColor() { return ChatFormatting.GOLD; }
    @Override protected float meleeDamage() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7f; }
    @Override protected double preferredRange(double suggested) { return Math.max(3, Math.min(8, suggested)); }
    @Override protected String guardedMove() { return RoyalTable.E_VERDICT; }

    private Vec3 chest() { return position().add(0, getBbHeight() * 0.7, 0); }
    private Vec3 facing() { return EarlyMoves.flat(getViewVector(1f), new Vec3(0, 0, 1)); }

    @Override
    protected String powerLine(int old, int now) {
        if (now >= 80 && old < 80) return "Now the real test begins.";
        if (now >= 60 && old < 60) return "Good. Few last this long.";
        if (now >= 40 && old < 40) return "Let us raise the standard.";
        return "Begin.";
    }

    @Override
    protected void onFightStart() {
        stance.close();
        parries = 0;
        forgetMarks();
        announce("The Examiner's Parry Stance turns every blow from the front. Do not hammer it: step round to his side or back, or cut it with anti-magic.");
    }

    @Override
    protected void onFightEnd(boolean won) {
        stance.close();
        parries = 0;
        super.onFightEnd(won);
    }

    @Override
    protected void onChannelBroken() {
        say("Hm. You broke my verdict.");
        stagger(60, 1.5f);
    }

    /** The stance turns a blow from the front: no damage, the attacker is thrown back; the third parry winds him. */
    @Override
    protected float mitigate(DamageSource source, float amount) {
        if (!(level() instanceof ServerLevel sl) || !stance.active(sl.getGameTime())) return amount;
        if (antiMagic(source)) {
            stance.close();
            parries = 0;
            announce("Anti-magic cuts the Examiner's stance!");
            stagger(RoyalTable.E_PARRY_STAGGER, RoyalTable.E_PARRY_BONUS);
            return amount;
        }
        Entity attacker = source.getEntity();
        Vec3 from = attacker != null ? attacker.position() : source.getSourcePosition();
        if (from == null) return amount;
        Vec3 to = from.subtract(position());
        double angle = EarlyGeometry.angleBetween(facing().x, facing().z, to.x, to.z);
        if (angle > 1.2) return amount;                                           // from the side or behind: it lands in full
        if (attacker instanceof LivingEntity who) EarlyMoves.shove(who, position(), 0.9);
        EarlyMoves.sound(sl, position(), SoundEvents.ANVIL_PLACE, 1.0f, 1.8f);
        if (++parries >= RoyalTable.E_PARRIES) {
            stance.close();
            parries = 0;
            announce("The Examiner is winded: strike now!");
            stagger(RoyalTable.E_PARRY_STAGGER, RoyalTable.E_PARRY_BONUS);
        }
        return 0f;
    }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (level() instanceof ServerLevel sl && tickCount % 6 == 0 && stance.active(sl.getGameTime()))
            Tells.gather(sl, chest().add(facing().scale(0.8)), 0.45, ACCENT, 5);
    }

    // ================================================================ moves
    @Override
    protected List<Move> moves() { return buildAll(RoyalTable.examinerRows(), this::runOf, this::tellOf); }

    private Move.MoveRun runOf(String id) {
        return switch (id) {
            case RoyalTable.E_WIND -> this::runWind;
            case RoyalTable.E_SLASH -> this::runSlash;
            case RoyalTable.E_THRUST -> this::runThrust;
            case RoyalTable.E_RUSH -> this::runRush;
            case RoyalTable.E_CIRCLE -> this::runCircle;
            case RoyalTable.E_SWEEP -> this::runSweep;
            case RoyalTable.E_STANCE -> this::runStance;
            case RoyalTable.E_VERDICT -> this::runVerdict;
            default -> (b, t) -> { };
        };
    }

    private Move.MoveTell tellOf(String id) {
        return switch (id) {
            case RoyalTable.E_WIND -> this::tellWind;
            case RoyalTable.E_SLASH -> this::tellSlash;
            case RoyalTable.E_THRUST -> (b, t, left, total) -> tellLane(t, left, total, RoyalTable.E_THRUST_LEN, RoyalTable.E_THRUST_HALF);
            case RoyalTable.E_RUSH -> (b, t, left, total) -> tellLane(t, left, total, RoyalTable.E_RUSH_LEN, RoyalTable.E_RUSH_HALF);
            case RoyalTable.E_CIRCLE -> (b, t, left, total) -> tellDisc(t, left, total, RoyalTable.E_CIRCLE_RADIUS, 0.55);
            case RoyalTable.E_SWEEP -> (b, t, left, total) -> {
                if (level() instanceof ServerLevel sl) Tells.ring(sl, position(), Math.max(1.5, RoyalTable.E_SWEEP_RADIUS * (total - left) / Math.max(1, total)), RGB, 1.3f, 36);
            };
            case RoyalTable.E_STANCE -> (b, t, left, total) -> {
                if (level() instanceof ServerLevel sl) { Tells.ring(sl, position(), 1.8, ACCENT, 1.2f, 20); Tells.gather(sl, chest(), 0.8, ACCENT, 6); }
            };
            case RoyalTable.E_VERDICT -> this::tellVerdict;
            default -> null;
        };
    }

    private void tellDisc(LivingEntity t, int left, int total, double radius, double follow) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, follow);
        boolean locked = (total - left) / (double) Math.max(1, total) >= follow;
        Tells.ring(sl, m, radius, locked ? WARN : ACCENT, 1.4f, (int) Math.min(72, 14 + radius * 5));
        Tells.ring(sl, m, Math.max(0.6, radius * left / Math.max(1, total)), RGB, 1.1f, 24);
        Tells.column(sl, m, 4, ACCENT);
    }

    private void tellLane(LivingEntity t, int left, int total, double length, double half) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, 0.5);
        Vec3 dir = EarlyMoves.flat(m.subtract(position()), getViewVector(1f)), o = chest(), end = o.add(dir.scale(length));
        Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(half);
        boolean locked = (total - left) / (double) Math.max(1, total) >= 0.5;
        Tells.line(sl, o.add(side), end.add(side), locked ? WARN : ACCENT);
        Tells.line(sl, o.subtract(side), end.subtract(side), locked ? WARN : ACCENT);
        Tells.gather(sl, o, 0.5, ACCENT, 3);
    }

    private List<Vec3> bladeStarts(int n) {
        List<Vec3> out = new ArrayList<>();
        Vec3 f = facing();
        for (double a : EarlyGeometry.fan(n, 2.4)) {
            double[] r = EarlyGeometry.rotate(-f.z, f.x, a);
            out.add(chest().add(r[0] * 1.4, 0.3, r[1] * 1.4).add(f.scale(0.6)));
        }
        return out;
    }

    private void tellWind(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        for (Vec3 s : bladeStarts(RoyalTable.blades(tuning().castSlots()))) Tells.line(sl, s, t.getBoundingBox().getCenter(), RGB);
        Tells.gather(sl, chest(), 1.0, ACCENT, 6);
    }

    private void runWind(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        List<Vec3> starts = bladeStarts(RoyalTable.blades(tuning().castSlots()));
        swing(InteractionHand.MAIN_HAND);
        for (int i = 0; i < starts.size(); i++) {
            final Vec3 from = starts.get(i);
            later(i * 2, EarlyMoves.safe("wind blade", () -> {
                if (!isAlive()) return;
                Vec3 aim = t.isAlive() ? t.getBoundingBox().getCenter().subtract(from) : getViewVector(1f);
                if (aim.lengthSqr() < 1e-4) aim = getViewVector(1f);
                Vec3 dir = aim.normalize(), end = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(30)), this);
                VfxSpawn.send(sl, VfxShape.WIND_SLASH, from, end, ARGB, (int) Math.max(6, from.distanceTo(end) / 1.5), 0.9f);
                EarlyMoves.sound(sl, from, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 1.4f);
                EarlyMoves.bolt(this, from, dir, 1.5, 22, 0.6, RoyalTable.E_WIND_HIT, false, (lv, where, victim) -> { });
            }));
        }
        quip("Wind.", "Read the blades.");
    }

    private void tellSlash(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 f = facing(), o = position().add(0, 1.0, 0);
        for (double a : new double[]{-RoyalTable.E_SLASH_HALF, 0, RoyalTable.E_SLASH_HALF}) {
            double[] r = EarlyGeometry.rotate(f.x, f.z, a);
            Tells.line(sl, o, o.add(r[0] * RoyalTable.E_SLASH_REACH, 0, r[1] * RoyalTable.E_SLASH_REACH), a == 0 ? WARN : RGB);
        }
    }

    private void runSlash(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        Vec3 f = EarlyMoves.flat(t.position().subtract(position()), getViewVector(1f));
        Vec3 tip = position().add(f.scale(RoyalTable.E_SLASH_REACH * 0.6)).add(0, 1.0, 0);
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, tip, tip.add(f), ARGB, 16, 0.9f);
        EarlyMoves.sound(sl, position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.9f);
        for (LivingEntity e : EarlyMoves.inCone(this, position(), f, RoyalTable.E_SLASH_REACH, RoyalTable.E_SLASH_HALF)) {
            if (strike(e, RoyalTable.E_SLASH_HIT, false)) EarlyMoves.shove(e, position(), 0.9);
        }
        quip("Too slow.", "Again.");
    }

    private void runThrust(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 to = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(RoyalTable.E_THRUST_LEN)), this);
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, from, to, ARGB, 8, 1.6f);
        EarlyMoves.sound(sl, position(), SoundEvents.PLAYER_ATTACK_STRONG, 1.6f, 1.0f);
        swing(InteractionHand.MAIN_HAND);
        for (LivingEntity e : EarlyMoves.inCorridor(this, from, to, RoyalTable.E_THRUST_HALF)) {
            if (strike(e, RoyalTable.E_THRUST_HIT, false)) EarlyMoves.shove(e, from, 0.6);
        }
        quip("Pierce.");
    }

    private void runRush(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 end = EarlyMoves.stopAtWall(sl, chest(), chest().add(dir.scale(RoyalTable.E_RUSH_LEN)), this);
        double len = Math.max(3, end.subtract(chest()).multiply(1, 0, 1).length()), speed = 1.7;
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, chest(), end, ARGB, 8, 1.2f);
        EarlyMoves.charge(this, dir, speed, (int) Math.ceil(len / speed), RoyalTable.E_RUSH_HALF, RoyalTable.E_RUSH_HIT, 1.0);
        quip("Keep up.");
    }

    private void runCircle(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), ARGB, 26, 2.0f);
        EarlyMoves.sound(sl, m, SoundEvents.PLAYER_ATTACK_CRIT, 1.6f, 0.8f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, RoyalTable.E_CIRCLE_RADIUS)) {
            if (!strike(e, RoyalTable.E_CIRCLE_HIT, false)) continue;
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.5, 0));
            e.hurtMarked = true;
        }
        quip("Hold your ground.");
    }

    private void runSweep(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, position(), position().add(0, 1, 0), ARGB, 20, 1.8f);
        EarlyMoves.sound(sl, position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.7f);
        EarlyMoves.ringWave(this, position(), RoyalTable.E_SWEEP_RADIUS, RoyalTable.E_SWEEP_HIT, 0.9, false, RGB);
        quip("Back.");
    }

    private void runStance(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        stance.open(sl.getGameTime(), RoyalTable.E_STANCE_TICKS);
        parries = 0;
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, chest(), chest().add(facing()), ARGB, 24, 1.4f);
        EarlyMoves.sound(sl, position(), SoundEvents.ANVIL_LAND, 1.4f, 1.6f);
        announce("The Examiner takes the Parry Stance: blows from the front are turned. Wait, go round him, or use anti-magic.");
        quip("Come at me, then.");
    }

    private void tellVerdict(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, 0.4);
        boolean locked = (total - left) / (double) Math.max(1, total) >= 0.4;
        if (first(left, total)) {
            armGuard();
            announce("The Examiner passes his Final Verdict: leave the circle, then jump the two rings. A heavy burst of damage breaks the cast.");
            EarlyMoves.sound(sl, position(), SoundEvents.WARDEN_SONIC_CHARGE, 3f, 0.6f);
        }
        Tells.ring(sl, m, RoyalTable.E_VERDICT_RADIUS, locked ? WARN : ACCENT, 1.5f, 72);
        Tells.ring(sl, m, Math.max(1.0, RoyalTable.E_VERDICT_RADIUS * left / Math.max(1, total)), RGB, 1.2f, 32);
        Tells.column(sl, m, 6, ACCENT);
    }

    private void runVerdict(ZogratisBoss b, LivingEntity t) {
        disarmGuard();
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, m, m.add(0, 1, 0), ARGB, 32, 4.5f);
        EarlyMoves.sound(sl, m, SoundEvents.WITHER_SPAWN, 3f, 0.7f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, RoyalTable.E_VERDICT_RADIUS)) {
            if (strike(e, RoyalTable.E_VERDICT_HIT, false)) EarlyMoves.shove(e, m, 1.4);
        }
        for (int k = 1; k <= 2; k++) {
            final int wave = k;
            later(wave * RoyalTable.E_VERDICT_GAP, EarlyMoves.safe("verdict ring", () ->
                    EarlyMoves.ringWave(this, m, RoyalTable.E_VERDICT_RINGS, RoyalTable.E_VERDICT_AFTER, 0.9, false, wave == 2 ? WARN : RGB)));
        }
        say("Final Verdict.");
    }
}

package com.newuniverse.nusmp.arc.royal;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcEntities;
import com.newuniverse.nusmp.arc.ArcLook;
import com.newuniverse.nusmp.arc.early.EarlyBoss;
import com.newuniverse.nusmp.arc.early.EarlyGeometry;
import com.newuniverse.nusmp.arc.early.EarlyMoves;
import com.newuniverse.nusmp.arc.early.Window;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: Megicula is the curse devil, so the fight is built on two things. <b>The curse</b>: his moves leave a curse on whoever they touch; a cursed fighter
 * loses health every second for ten seconds, and the curse jumps to any fighter within three blocks of a cursed one, so a party that bunches up infects itself
 * (spread out). <b>The ward</b>: in the Curse Ward he takes only a third of every blow, but anti-magic cuts straight through, ends the ward, lifts every curse
 * and leaves him open. Cost: no entity spawns, no block changes; the curses are a map of at most {@value RoyalTable#CURSE_CAP} fighters (by UUID), ticked once a
 * second from the boss, cleared when the fight ends or he dies.
 */
public class MegiculaBoss extends EarlyBoss {
    public static final ArcCharacter CHARACTER = RoyalTable.MEGICULA;
    public static final DeferredHolder<EntityType<?>, EntityType<MegiculaBoss>> TYPE = ArcEntities.boss(CHARACTER.id(), MegiculaBoss::new, 0.62f, 1.95f,
            new ArcLook(RoyalBosses.BODY, RoyalBosses.BODY_HEIGHT, 1.6f, 2.6f, 0.5f, 1.4f, 0.8f, true), MegiculaBoss::createAttributes);

    private static final int RGB = CHARACTER.color(), ACCENT = CHARACTER.accent(), WARN = 0xFF4A4A;
    private static final int ARGB = 0xFF000000 | RGB;

    private final Window ward = new Window();
    /** Cursed fighters: UUID to the game tick the curse ends. */
    private final Map<UUID, Long> curses = new HashMap<>();

    public MegiculaBoss(EntityType<MegiculaBoss> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), CHARACTER.armor() * 0.5);
    }

    @Override public ArcCharacter character() { return CHARACTER; }
    @Override protected ChatFormatting chatColor() { return ChatFormatting.DARK_PURPLE; }
    @Override protected float meleeDamage() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7f; }
    @Override protected double preferredRange(double suggested) { return Math.max(3, Math.min(9, suggested)); }
    @Override protected String guardedMove() { return RoyalTable.M_DEATH; }

    private Vec3 chest() { return position().add(0, getBbHeight() * 0.7, 0); }
    private Vec3 facing() { return EarlyMoves.flat(getViewVector(1f), new Vec3(0, 0, 1)); }

    @Override
    protected String powerLine(int old, int now) {
        if (now >= 80 && old < 80) return "Wither! Wither, all of you!";
        if (now >= 60 && old < 60) return "You are still standing? How curious.";
        if (now >= 40 && old < 40) return "Let the curse breathe.";
        return "Who dares walk into my curse?";
    }

    @Override
    protected void onFightStart() {
        ward.close();
        curses.clear();
        forgetMarks();
        announce("Megicula's curses spread between fighters who stand close: keep apart. In his Curse Ward he takes a third of every blow; anti-magic breaks it.");
    }

    @Override
    protected void onFightEnd(boolean won) {
        ward.close();
        curses.clear();
        super.onFightEnd(won);
    }

    @Override
    public void die(DamageSource source) {
        curses.clear();
        super.die(source);
    }

    // ================================================================ the curse
    private void curse(LivingEntity e) {
        if (e == this || !e.isAlive() || !(level() instanceof ServerLevel sl)) return;
        if (curses.size() >= RoyalTable.CURSE_CAP && !curses.containsKey(e.getUUID())) return;
        boolean fresh = !curses.containsKey(e.getUUID());
        curses.put(e.getUUID(), sl.getGameTime() + RoyalTable.CURSE_TICKS);
        if (fresh) {
            VfxSpawn.send(sl, VfxShape.CURSE_FX3, e.position(), e.position().add(0, 1, 0), ARGB, 16, 0.8f);
            if (e instanceof net.minecraft.world.entity.player.Player p) p.displayClientMessage(net.minecraft.network.chat.Component.literal("You are cursed: stay away from your friends, or break it with anti-magic."), true);
        }
    }

    /** Once a second: the curse bites, and jumps to anyone within reach of a cursed fighter. */
    private void tickCurses(ServerLevel sl) {
        if (curses.isEmpty()) return;
        long now = sl.getGameTime();
        List<LivingEntity> foes = foes(40);
        List<LivingEntity> cursed = new ArrayList<>();
        for (LivingEntity e : foes) {
            Long end = curses.get(e.getUUID());
            if (end != null && end > now && e.isAlive()) cursed.add(e);
        }
        curses.values().removeIf(end -> end <= now);
        curses.keySet().removeIf(id -> cursed.stream().noneMatch(e -> e.getUUID().equals(id)));
        float dps = RoyalTable.curseDps(PowerCurve.stage(power()));
        for (LivingEntity e : cursed) {
            strike(e, dps, true);
            Tells.gather(sl, e.position().add(0, 1, 0), 0.5, ACCENT, 4);
            for (LivingEntity o : foes) {
                if (o != e && o.distanceToSqr(e) <= RoyalTable.CURSE_SPREAD * RoyalTable.CURSE_SPREAD) curse(o);
            }
        }
    }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (!(level() instanceof ServerLevel sl)) return;
        if (tickCount % 20 == 0) tickCurses(sl);
        if (tickCount % 6 == 0 && ward.active(sl.getGameTime())) Tells.ring(sl, position(), 1.6, ACCENT, 1.0f, 16);
    }

    // ================================================================ the ward
    @Override
    protected float filterDamage(DamageSource source, float amount) {
        if (level() instanceof ServerLevel sl && ward.active(sl.getGameTime()) && antiMagic(source)) {
            ward.close();
            curses.clear();
            announce("Anti-magic tears Megicula's ward and lifts every curse!");
            say("That blade... it cuts the curse itself!");
            interruptCast();
            forgetMarks();
            stagger(RoyalTable.WARD_STAGGER, RoyalTable.WARD_BREAK_BONUS);
            VfxSpawn.send(sl, VfxShape.CURSE_WARDING_FX3, chest(), chest().add(0, 0.5, 0), ARGB, 28, 2.0f);
        }
        return super.filterDamage(source, amount);
    }

    @Override
    protected float mitigate(DamageSource source, float amount) {
        if (level() instanceof ServerLevel sl && ward.active(sl.getGameTime()) && !antiMagic(source)) return amount * RoyalTable.WARD_FACTOR;
        return amount;
    }

    // ================================================================ moves
    @Override
    protected List<Move> moves() { return buildAll(RoyalTable.megiculaRows(), this::runOf, this::tellOf); }

    private Move.MoveRun runOf(String id) {
        return switch (id) {
            case RoyalTable.M_BOLT -> this::runBolts;
            case RoyalTable.M_CLAW -> this::runClaw;
            case RoyalTable.M_LANE -> this::runLane;
            case RoyalTable.M_FIELD -> this::runField;
            case RoyalTable.M_AURA -> this::runAura;
            case RoyalTable.M_WARD -> this::runWard;
            case RoyalTable.M_NOVA -> this::runNova;
            case RoyalTable.M_DEATH -> this::runDeath;
            default -> (b, t) -> { };
        };
    }

    private Move.MoveTell tellOf(String id) {
        return switch (id) {
            case RoyalTable.M_BOLT -> this::tellBolts;
            case RoyalTable.M_CLAW -> this::tellClaw;
            case RoyalTable.M_LANE -> (b, t, left, total) -> tellLane(t, left, total);
            case RoyalTable.M_FIELD -> (b, t, left, total) -> tellDisc(t, left, total, RoyalTable.M_FIELD_RADIUS, 0.55);
            case RoyalTable.M_AURA -> (b, t, left, total) -> {
                if (level() instanceof ServerLevel sl) Tells.ring(sl, position(), Math.max(1.5, RoyalTable.M_AURA_RADIUS * (total - left) / Math.max(1, total)), RGB, 1.3f, 36);
            };
            case RoyalTable.M_WARD -> (b, t, left, total) -> {
                if (level() instanceof ServerLevel sl) { Tells.ring(sl, position(), 1.8, ACCENT, 1.2f, 20); Tells.gather(sl, chest(), 0.8, ACCENT, 6); }
            };
            case RoyalTable.M_NOVA -> (b, t, left, total) -> {
                if (level() instanceof ServerLevel sl) {
                    Tells.ring(sl, position(), Math.max(1.5, RoyalTable.M_NOVA_RADIUS * (total - left) / Math.max(1, total)), RGB, 1.3f, 40);
                    if (left % 6 == 0) Tells.ring(sl, position(), RoyalTable.M_NOVA_RADIUS, WARN, 1.1f, 48);
                }
            };
            case RoyalTable.M_DEATH -> this::tellDeath;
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

    private void tellLane(LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, 0.5);
        Vec3 dir = EarlyMoves.flat(m.subtract(position()), getViewVector(1f)), o = chest(), end = o.add(dir.scale(RoyalTable.M_LANE_LEN));
        Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(RoyalTable.M_LANE_HALF);
        boolean locked = (total - left) / (double) Math.max(1, total) >= 0.5;
        Tells.line(sl, o.add(side), end.add(side), locked ? WARN : ACCENT);
        Tells.line(sl, o.subtract(side), end.subtract(side), locked ? WARN : ACCENT);
    }

    private List<Vec3> boltStarts(int n) {
        List<Vec3> out = new ArrayList<>();
        Vec3 f = facing();
        for (double a : EarlyGeometry.fan(n, 2.4)) {
            double[] r = EarlyGeometry.rotate(-f.z, f.x, a);
            out.add(chest().add(r[0] * 1.4, 0.3, r[1] * 1.4).add(f.scale(0.6)));
        }
        return out;
    }

    private void tellBolts(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        for (Vec3 s : boltStarts(RoyalTable.blades(tuning().castSlots()))) Tells.line(sl, s, t.getBoundingBox().getCenter(), RGB);
        Tells.gather(sl, chest(), 1.0, ACCENT, 6);
    }

    private void runBolts(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        List<Vec3> starts = boltStarts(RoyalTable.blades(tuning().castSlots()));
        swing(InteractionHand.MAIN_HAND);
        for (int i = 0; i < starts.size(); i++) {
            final Vec3 from = starts.get(i);
            later(i * 2, EarlyMoves.safe("curse bolt", () -> {
                if (!isAlive()) return;
                Vec3 aim = t.isAlive() ? t.getBoundingBox().getCenter().subtract(from) : getViewVector(1f);
                if (aim.lengthSqr() < 1e-4) aim = getViewVector(1f);
                Vec3 dir = aim.normalize(), end = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(30)), this);
                VfxSpawn.send(sl, VfxShape.CURSE_FX1, from, end, ARGB, (int) Math.max(6, from.distanceTo(end) / 1.5), 0.9f);
                EarlyMoves.sound(sl, from, SoundEvents.SOUL_ESCAPE.value(), 1.0f, 0.8f);
                EarlyMoves.bolt(this, from, dir, 1.4, 24, 0.6, RoyalTable.M_BOLT_HIT, true, (lv, where, victim) -> curse(victim));
            }));
        }
        quip("Curse.", "Every one of you.");
    }

    private void tellClaw(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 f = facing(), o = position().add(0, 1.0, 0);
        for (double a : new double[]{-RoyalTable.M_CLAW_HALF, 0, RoyalTable.M_CLAW_HALF}) {
            double[] r = EarlyGeometry.rotate(f.x, f.z, a);
            Tells.line(sl, o, o.add(r[0] * RoyalTable.M_CLAW_REACH, 0, r[1] * RoyalTable.M_CLAW_REACH), a == 0 ? WARN : RGB);
        }
    }

    private void runClaw(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        Vec3 f = EarlyMoves.flat(t.position().subtract(position()), getViewVector(1f));
        Vec3 tip = position().add(f.scale(RoyalTable.M_CLAW_REACH * 0.6)).add(0, 1.0, 0);
        VfxSpawn.send(sl, VfxShape.CURSE_FX2, tip, tip.add(f), ARGB, 16, 0.9f);
        EarlyMoves.sound(sl, position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.6f);
        for (LivingEntity e : EarlyMoves.inCone(this, position(), f, RoyalTable.M_CLAW_REACH, RoyalTable.M_CLAW_HALF)) {
            if (strike(e, RoyalTable.M_CLAW_HIT, false)) { EarlyMoves.shove(e, position(), 0.9); curse(e); }
        }
        quip("Rot.");
    }

    private void runLane(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 to = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(RoyalTable.M_LANE_LEN)), this);
        VfxSpawn.send(sl, VfxShape.CURSE_FX1, from, to, ARGB, 8, 1.7f);
        EarlyMoves.sound(sl, position(), SoundEvents.WITHER_SHOOT, 1.2f, 0.8f);
        swing(InteractionHand.MAIN_HAND);
        for (LivingEntity e : EarlyMoves.inCorridor(this, from, to, RoyalTable.M_LANE_HALF)) {
            if (strike(e, RoyalTable.M_LANE_HIT, true)) { EarlyMoves.shove(e, from, 0.6); curse(e); }
        }
        quip("Pierce them.");
    }

    private void runField(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.CURSE_FX3, m, m.add(0, 1, 0), ARGB, 26, 2.0f);
        EarlyMoves.sound(sl, m, SoundEvents.WITHER_AMBIENT, 1.6f, 0.7f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, RoyalTable.M_FIELD_RADIUS)) {
            if (strike(e, RoyalTable.M_FIELD_HIT, true)) curse(e);
        }
        quip("The ground itself is cursed.");
    }

    private void runAura(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        VfxSpawn.send(sl, VfxShape.CURSE_FX2, position(), position().add(0, 1, 0), ARGB, 22, 1.8f);
        EarlyMoves.sound(sl, position(), SoundEvents.WITHER_AMBIENT, 1.2f, 0.6f);
        EarlyMoves.ringWave(this, position(), RoyalTable.M_AURA_RADIUS, RoyalTable.M_AURA_HIT, 0.8, true, RGB);
        for (LivingEntity e : EarlyMoves.inCircle(this, position(), RoyalTable.M_AURA_RADIUS)) curse(e);
        quip("Breathe it in.");
    }

    private void runWard(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        ward.open(sl.getGameTime(), RoyalTable.WARD_TICKS);
        VfxSpawn.send(sl, VfxShape.CURSE_WARDING_FX2, chest(), chest().add(0, 0.5, 0), ARGB, 24, 1.6f);
        EarlyMoves.sound(sl, position(), SoundEvents.BEACON_ACTIVATE, 1.6f, 0.5f);
        announce("Megicula wraps himself in the Curse Ward: he takes a third of every blow. Anti-magic cuts straight through.");
        quip("Curses slide off me.");
    }

    private void runNova(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        VfxSpawn.send(sl, VfxShape.CURSE_FX3, position(), position().add(0, 1, 0), ARGB, 28, 2.4f);
        EarlyMoves.sound(sl, position(), SoundEvents.WITHER_BREAK_BLOCK, 1.6f, 0.8f);
        EarlyMoves.ringWave(this, position(), RoyalTable.M_NOVA_RADIUS, RoyalTable.M_NOVA_HIT, 1.0, true, RGB);
        for (LivingEntity e : EarlyMoves.inCircle(this, position(), RoyalTable.M_NOVA_RADIUS)) curse(e);
        quip("Spread.");
    }

    private void tellDeath(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, 0.4);
        boolean locked = (total - left) / (double) Math.max(1, total) >= 0.4;
        if (first(left, total)) {
            armGuard();
            announce("Megicula gathers Withering Death: leave the circle, then jump the ring. A heavy burst of damage breaks the cast.");
            EarlyMoves.sound(sl, position(), SoundEvents.WARDEN_SONIC_CHARGE, 3f, 0.5f);
        }
        Tells.ring(sl, m, RoyalTable.M_DEATH_RADIUS, locked ? WARN : ACCENT, 1.5f, 72);
        Tells.ring(sl, m, Math.max(1.0, RoyalTable.M_DEATH_RADIUS * left / Math.max(1, total)), RGB, 1.2f, 32);
        Tells.column(sl, m, 6, ACCENT);
    }

    @Override
    protected void onChannelBroken() {
        say("You dare interrupt my curse?");
        stagger(60, 1.5f);
    }

    private void runDeath(ZogratisBoss b, LivingEntity t) {
        disarmGuard();
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.CURSE_FX3, m, m.add(0, 1, 0), ARGB, 32, 4.5f);
        EarlyMoves.sound(sl, m, SoundEvents.WITHER_SPAWN, 3f, 0.5f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, RoyalTable.M_DEATH_RADIUS)) {
            if (strike(e, RoyalTable.M_DEATH_HIT, true)) { EarlyMoves.shove(e, m, 1.2); curse(e); }
        }
        later(14, EarlyMoves.safe("death ring", () -> EarlyMoves.ringWave(this, m, RoyalTable.M_DEATH_RADIUS + 4, RoyalTable.M_NOVA_HIT, 0.9, true, WARN)));
        say("Wither.");
    }
}

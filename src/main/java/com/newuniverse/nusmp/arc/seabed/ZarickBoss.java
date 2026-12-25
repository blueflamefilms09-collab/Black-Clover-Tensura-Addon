package com.newuniverse.nusmp.arc.seabed;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcEntities;
import com.newuniverse.nusmp.arc.ArcLook;
import com.newuniverse.nusmp.arc.early.EarlyGeometry;
import com.newuniverse.nusmp.arc.early.EarlyMoves;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

/**
 * Why (5.49.0): Zarick of the Eye of the Midnight Sun fights with Chain Magic. Heavy Chain swings a weight (slows), the Scorpio Chain's Sting Pull grabs a foe from range and drags them
 * to him poisoned, chains snare and cage, and the Chain Storm is a guarded channel (a hard burst of damage breaks it). Cost: no spawns, no block changes; effects only on foes the
 * move touches.
 */
public class ZarickBoss extends SeabedInvader {
    public static final ArcCharacter CHARACTER = SeabedTable.ZARICK;
    public static final DeferredHolder<EntityType<?>, EntityType<ZarickBoss>> TYPE = ArcEntities.boss(CHARACTER.id(), ZarickBoss::new, 0.62f, 1.95f,
            new ArcLook(SeabedBosses.BODY, SeabedBosses.BODY_HEIGHT, 1.6f, 2.6f, 0.5f, 1.4f, 0.8f, true), ZarickBoss::createAttributes);

    public ZarickBoss(EntityType<ZarickBoss> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), CHARACTER.armor() * 0.5);
    }

    @Override public ArcCharacter character() { return CHARACTER; }
    @Override protected int rgb() { return CHARACTER.color(); }
    @Override protected int accent() { return CHARACTER.accent(); }
    @Override protected ChatFormatting chatColor() { return ChatFormatting.GRAY; }
    @Override protected float meleeDamage() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7f; }
    @Override protected double preferredRange(double suggested) { return Math.max(3, Math.min(9, suggested)); }
    @Override protected String guardedMove() { return SeabedTable.Z_STORM; }

    @Override protected String powerLine(int old, int now) { return now >= 60 && old < 60 ? "Now the chains get heavy." : "Hold still."; }

    @Override
    protected List<Move> moves() { return buildAll(SeabedTable.zarickRows(), this::runOf, this::tellOf); }

    private Move.MoveRun runOf(String id) {
        return switch (id) {
            case SeabedTable.Z_HEAVY -> this::runHeavy;
            case SeabedTable.Z_SCORPIO -> this::runScorpio;
            case SeabedTable.Z_LASH -> this::runLash;
            case SeabedTable.Z_SNARE -> this::runSnare;
            case SeabedTable.Z_SPIN -> this::runSpin;
            case SeabedTable.Z_CAGE -> this::runCage;
            case SeabedTable.Z_RUSH -> this::runRush;
            case SeabedTable.Z_STORM -> this::runStorm;
            default -> (b, t) -> { };
        };
    }

    private Move.MoveTell tellOf(String id) {
        return switch (id) {
            case SeabedTable.Z_HEAVY -> this::tellHeavy;
            case SeabedTable.Z_SCORPIO -> (b, t, left, total) -> tellLane(t, left, total, SeabedTable.Z_SCORPIO_LEN, SeabedTable.Z_SCORPIO_HALF);
            case SeabedTable.Z_LASH -> (b, t, left, total) -> tellLane(t, left, total, SeabedTable.Z_LASH_LEN, SeabedTable.Z_LASH_HALF);
            case SeabedTable.Z_SNARE -> (b, t, left, total) -> tellDisc(t, left, total, SeabedTable.Z_SNARE_RADIUS, 0.55);
            case SeabedTable.Z_SPIN -> (b, t, left, total) -> tellRing(left, total, SeabedTable.Z_SPIN_RADIUS);
            case SeabedTable.Z_CAGE -> (b, t, left, total) -> tellDisc(t, left, total, SeabedTable.Z_CAGE_RADIUS, 0.5);
            case SeabedTable.Z_RUSH -> (b, t, left, total) -> tellLane(t, left, total, SeabedTable.Z_RUSH_LEN, SeabedTable.Z_RUSH_HALF);
            case SeabedTable.Z_STORM -> this::tellStorm;
            default -> null;
        };
    }

    private void tellHeavy(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 f = facing(), o = position().add(0, 1.0, 0);
        for (double a : new double[]{-SeabedTable.Z_HEAVY_HALF, 0, SeabedTable.Z_HEAVY_HALF}) {
            double[] r = EarlyGeometry.rotate(f.x, f.z, a);
            Tells.line(sl, o, o.add(r[0] * SeabedTable.Z_HEAVY_REACH, 0, r[1] * SeabedTable.Z_HEAVY_REACH), a == 0 ? WARN : rgb());
        }
    }

    private void runHeavy(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        Vec3 f = EarlyMoves.flat(t.position().subtract(position()), getViewVector(1f));
        Vec3 tip = position().add(f.scale(SeabedTable.Z_HEAVY_REACH * 0.6)).add(0, 1.0, 0);
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, tip, tip.add(f), argb(), 16, 0.9f);
        EarlyMoves.sound(sl, position(), SoundEvents.CHAIN_BREAK, 1.4f, 0.7f);
        for (LivingEntity e : EarlyMoves.inCone(this, position(), f, SeabedTable.Z_HEAVY_REACH, SeabedTable.Z_HEAVY_HALF)) {
            if (strike(e, SeabedTable.Z_HEAVY_HIT, false)) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1)); EarlyMoves.shove(e, position(), 0.8); }
        }
        quip("Heavy Chain!");
    }

    private void runScorpio(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 to = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(SeabedTable.Z_SCORPIO_LEN)), this);
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, from, to, argb(), 8, 1.2f);
        EarlyMoves.sound(sl, from, SoundEvents.CHAIN_PLACE, 1.6f, 0.6f);
        swing(InteractionHand.MAIN_HAND);
        for (LivingEntity e : EarlyMoves.inCorridor(this, from, to, SeabedTable.Z_SCORPIO_HALF)) {
            if (!strike(e, SeabedTable.Z_SCORPIO_HIT, false)) continue;
            pull(e, position(), SeabedTable.PULL_BLOCKS);                       // Sting Pull
            e.addEffect(new MobEffectInstance(MobEffects.POISON, SeabedTable.POISON_TICKS, 0));
            break;                                                              // one chain, one catch
        }
        quip("Sting Pull!");
    }

    private void runLash(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 to = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(SeabedTable.Z_LASH_LEN)), this);
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, from, to, argb(), 8, 1.0f);
        EarlyMoves.sound(sl, from, SoundEvents.CHAIN_HIT, 1.4f, 1.2f);
        swing(InteractionHand.MAIN_HAND);
        for (LivingEntity e : EarlyMoves.inCorridor(this, from, to, SeabedTable.Z_LASH_HALF)) strike(e, SeabedTable.Z_LASH_HIT, false);
    }

    private void runSnare(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), argb(), 20, 1.4f);
        EarlyMoves.sound(sl, m, SoundEvents.CHAIN_PLACE, 1.6f, 0.8f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, SeabedTable.Z_SNARE_RADIUS)) if (strike(e, SeabedTable.Z_SNARE_HIT, false)) root(e, SeabedTable.SNARE_TICKS);
        quip("Caught.");
    }

    private void runSpin(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, position(), position().add(0, 1, 0), argb(), 20, 1.6f);
        EarlyMoves.sound(sl, position(), SoundEvents.CHAIN_BREAK, 1.4f, 0.6f);
        EarlyMoves.ringWave(this, position(), SeabedTable.Z_SPIN_RADIUS, SeabedTable.Z_SPIN_HIT, 0.9, false, rgb());
    }

    private void runCage(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), argb(), 24, 1.8f);
        EarlyMoves.sound(sl, m, SoundEvents.CHAIN_PLACE, 1.6f, 0.5f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, SeabedTable.Z_CAGE_RADIUS)) { pull(e, m, 3.0); strike(e, SeabedTable.Z_CAGE_HIT, false); }
        quip("In you go.");
    }

    private void runRush(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 end = EarlyMoves.stopAtWall(sl, chest(), chest().add(dir.scale(SeabedTable.Z_RUSH_LEN)), this);
        double len = Math.max(3, end.subtract(chest()).multiply(1, 0, 1).length()), speed = 1.6;
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, chest(), end, argb(), 8, 1.2f);
        EarlyMoves.charge(this, dir, speed, (int) Math.ceil(len / speed), SeabedTable.Z_RUSH_HALF, SeabedTable.Z_RUSH_HIT, 1.0);
    }

    private void tellStorm(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (first(left, total)) {
            armGuard();
            announce("Zarick winds up the Chain Storm: get out of the circle. A heavy burst of damage breaks the cast.");
            EarlyMoves.sound(sl, position(), SoundEvents.CHAIN_PLACE, 3f, 0.5f);
        }
        Tells.ring(sl, position(), SeabedTable.Z_STORM_RADIUS, WARN, 1.5f, 72);
        Tells.ring(sl, position(), Math.max(1.0, SeabedTable.Z_STORM_RADIUS * left / Math.max(1, total)), rgb(), 1.2f, 32);
    }

    private void runStorm(ZogratisBoss b, LivingEntity t) {
        disarmGuard();
        if (!(level() instanceof ServerLevel sl)) return;
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, position(), position().add(0, 1, 0), argb(), 32, 4.0f);
        EarlyMoves.sound(sl, position(), SoundEvents.CHAIN_BREAK, 3f, 0.4f);
        for (LivingEntity e : EarlyMoves.inCircle(this, position(), SeabedTable.Z_STORM_RADIUS)) if (strike(e, SeabedTable.Z_STORM_HIT, false)) pull(e, position(), 4.0);
        say("Chain Storm!");
    }
}

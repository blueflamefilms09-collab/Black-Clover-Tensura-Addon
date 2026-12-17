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
 * Why (5.49.0): Zuta of the Eye of the Midnight Sun fights with Vine and Trap Magic. Bind Vine and Trap Circle root a foe for four seconds, the Sleeping Decoy (the design pack's
 * Charmy-style bait) pulls the whole party toward a spot, Mana Drain saps health from everyone in reach, and the Overgrown Garden is a guarded channel. Cost: no spawns, no block
 * changes; effects only on foes a move touches.
 */
public class ZutaBoss extends SeabedInvader {
    public static final ArcCharacter CHARACTER = SeabedTable.ZUTA;
    public static final DeferredHolder<EntityType<?>, EntityType<ZutaBoss>> TYPE = ArcEntities.boss(CHARACTER.id(), ZutaBoss::new, 0.62f, 1.95f,
            new ArcLook(SeabedBosses.BODY, SeabedBosses.BODY_HEIGHT, 1.6f, 2.6f, 0.5f, 1.4f, 0.8f, true), ZutaBoss::createAttributes);

    public ZutaBoss(EntityType<ZutaBoss> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), CHARACTER.armor() * 0.5);
    }

    @Override public ArcCharacter character() { return CHARACTER; }
    @Override protected int rgb() { return CHARACTER.color(); }
    @Override protected int accent() { return CHARACTER.accent(); }
    @Override protected ChatFormatting chatColor() { return ChatFormatting.DARK_GREEN; }
    @Override protected float meleeDamage() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7f; }
    @Override protected double preferredRange(double suggested) { return Math.max(3, Math.min(10, suggested)); }
    @Override protected String guardedMove() { return SeabedTable.V_GARDEN; }

    @Override protected String powerLine(int old, int now) { return now >= 60 && old < 60 ? "The whole floor is mine now." : "Watch your step."; }

    @Override
    protected List<Move> moves() { return buildAll(SeabedTable.zutaRows(), this::runOf, this::tellOf); }

    private Move.MoveRun runOf(String id) {
        return switch (id) {
            case SeabedTable.V_BIND -> this::runBind;
            case SeabedTable.V_TRAP -> this::runTrap;
            case SeabedTable.V_WHIP -> this::runWhip;
            case SeabedTable.V_SEEDS -> this::runSeeds;
            case SeabedTable.V_WALL -> this::runWall;
            case SeabedTable.V_DECOY -> this::runDecoy;
            case SeabedTable.V_DRAIN -> this::runDrain;
            case SeabedTable.V_GARDEN -> this::runGarden;
            default -> (b, t) -> { };
        };
    }

    private Move.MoveTell tellOf(String id) {
        return switch (id) {
            case SeabedTable.V_BIND -> (b, t, left, total) -> tellDisc(t, left, total, SeabedTable.V_BIND_RADIUS, 0.55);
            case SeabedTable.V_TRAP -> (b, t, left, total) -> tellDisc(t, left, total, SeabedTable.V_TRAP_RADIUS, 0.6);
            case SeabedTable.V_WHIP -> this::tellWhip;
            case SeabedTable.V_SEEDS -> (b, t, left, total) -> tellLane(t, left, total, 22, 1.4);
            case SeabedTable.V_WALL -> (b, t, left, total) -> tellLane(t, left, total, SeabedTable.V_WALL_LEN, SeabedTable.V_WALL_HALF);
            case SeabedTable.V_DECOY -> (b, t, left, total) -> tellDisc(t, left, total, SeabedTable.V_DECOY_RADIUS, 0.5);
            case SeabedTable.V_DRAIN -> (b, t, left, total) -> tellRing(left, total, SeabedTable.V_DRAIN_RADIUS);
            case SeabedTable.V_GARDEN -> this::tellGarden;
            default -> null;
        };
    }

    private void tellWhip(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 f = facing(), o = position().add(0, 1.0, 0);
        for (double a : new double[]{-SeabedTable.V_WHIP_HALF, 0, SeabedTable.V_WHIP_HALF}) {
            double[] r = EarlyGeometry.rotate(f.x, f.z, a);
            Tells.line(sl, o, o.add(r[0] * SeabedTable.V_WHIP_REACH, 0, r[1] * SeabedTable.V_WHIP_REACH), a == 0 ? WARN : rgb());
        }
    }

    private void runBind(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), argb(), 20, 1.2f);
        EarlyMoves.sound(sl, m, SoundEvents.AZALEA_LEAVES_BREAK, 1.6f, 0.6f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, SeabedTable.V_BIND_RADIUS)) if (strike(e, SeabedTable.V_BIND_HIT, false)) root(e, SeabedTable.ROOT_TICKS);
        quip("Bind Vine!");
    }

    private void runTrap(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), argb(), 24, 1.6f);
        EarlyMoves.sound(sl, m, SoundEvents.AZALEA_LEAVES_BREAK, 1.6f, 0.5f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, SeabedTable.V_TRAP_RADIUS)) {
            if (!strike(e, SeabedTable.V_TRAP_HIT, false)) continue;
            root(e, SeabedTable.ROOT_TICKS);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        }
        quip("You stepped in it.");
    }

    private void runWhip(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        swing(InteractionHand.MAIN_HAND);
        Vec3 f = EarlyMoves.flat(t.position().subtract(position()), getViewVector(1f));
        Vec3 tip = position().add(f.scale(SeabedTable.V_WHIP_REACH * 0.6)).add(0, 1.0, 0);
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, tip, tip.add(f), argb(), 16, 0.9f);
        EarlyMoves.sound(sl, position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.9f);
        for (LivingEntity e : EarlyMoves.inCone(this, position(), f, SeabedTable.V_WHIP_REACH, SeabedTable.V_WHIP_HALF)) if (strike(e, SeabedTable.V_WHIP_HIT, false)) EarlyMoves.shove(e, position(), 0.8);
    }

    private void runSeeds(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        for (int i = 0; i < 3; i++) {
            final double spread = (i - 1) * 0.25;
            later(i * 3, EarlyMoves.safe("seed", () -> {
                if (!isAlive()) return;
                double[] r = EarlyGeometry.rotate(dir.x, dir.z, spread);
                Vec3 d = new Vec3(r[0], 0, r[1]), end = EarlyMoves.stopAtWall(sl, from, from.add(d.scale(24)), this);
                VfxSpawn.send(sl, VfxShape.WIND_SLASH, from, end, argb(), 8, 0.7f);
                EarlyMoves.bolt(this, from, d, 1.5, 22, 0.6, SeabedTable.V_SEED_HIT, false, (lv, where, victim) -> { });
            }));
        }
        swing(InteractionHand.MAIN_HAND);
    }

    private void runWall(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 from = chest(), dir = EarlyMoves.flat(takeMark(t).subtract(position()), getViewVector(1f));
        Vec3 to = EarlyMoves.stopAtWall(sl, from, from.add(dir.scale(SeabedTable.V_WALL_LEN)), this);
        VfxSpawn.send(sl, VfxShape.SLASH_FX1, from, to, argb(), 8, 1.4f);
        EarlyMoves.sound(sl, from, SoundEvents.AZALEA_LEAVES_BREAK, 1.6f, 0.5f);
        for (LivingEntity e : EarlyMoves.inCorridor(this, from, to, SeabedTable.V_WALL_HALF)) if (strike(e, SeabedTable.V_WALL_HIT, false)) { e.setDeltaMovement(e.getDeltaMovement().add(0, 0.6, 0)); e.hurtMarked = true; }
    }

    private void runDecoy(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = takeMark(t);
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, m, m.add(0, 1, 0), argb(), 24, 1.8f);
        EarlyMoves.sound(sl, m, SoundEvents.AZALEA_LEAVES_BREAK, 1.6f, 0.4f);
        for (LivingEntity e : EarlyMoves.inCircle(this, m, SeabedTable.V_DECOY_RADIUS)) { pull(e, m, 4.0); strike(e, SeabedTable.V_DECOY_HIT, false); }
        quip("Is that a sleeping child?");
    }

    private void runDrain(ZogratisBoss b, LivingEntity t) {
        if (!(level() instanceof ServerLevel sl)) return;
        VfxSpawn.send(sl, VfxShape.SLASH_FX2, position(), position().add(0, 1, 0), argb(), 20, 1.4f);
        EarlyMoves.sound(sl, position(), SoundEvents.SCULK_CATALYST_BLOOM, 1.4f, 0.8f);
        for (LivingEntity e : EarlyMoves.inCircle(this, position(), SeabedTable.V_DRAIN_RADIUS)) {
            if (strike(e, SeabedTable.V_DRAIN_HIT, false)) { e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0)); heal(SeabedTable.V_DRAIN_HIT * 0.5f); }
        }
    }

    private void tellGarden(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (first(left, total)) {
            armGuard();
            announce("Zuta raises the Overgrown Garden: leave the circle. A heavy burst of damage breaks the cast.");
            EarlyMoves.sound(sl, position(), SoundEvents.AZALEA_LEAVES_BREAK, 3f, 0.4f);
        }
        Tells.ring(sl, position(), SeabedTable.V_GARDEN_RADIUS, WARN, 1.5f, 72);
        Tells.ring(sl, position(), Math.max(1.0, SeabedTable.V_GARDEN_RADIUS * left / Math.max(1, total)), rgb(), 1.2f, 32);
    }

    private void runGarden(ZogratisBoss b, LivingEntity t) {
        disarmGuard();
        if (!(level() instanceof ServerLevel sl)) return;
        VfxSpawn.send(sl, VfxShape.SLASH_FX3, position(), position().add(0, 1, 0), argb(), 32, 4.0f);
        EarlyMoves.sound(sl, position(), SoundEvents.AZALEA_LEAVES_BREAK, 3f, 0.3f);
        for (LivingEntity e : EarlyMoves.inCircle(this, position(), SeabedTable.V_GARDEN_RADIUS)) if (strike(e, SeabedTable.V_GARDEN_HIT, false)) root(e, SeabedTable.ROOT_TICKS);
        say("Overgrown Garden.");
    }
}

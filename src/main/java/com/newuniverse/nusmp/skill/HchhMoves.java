package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.hchh.FrostBlocks;
import com.newuniverse.nusmp.skill.hchh.HeatRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The six starting moves. Every number is from BALANCE.md; [start, 50%, mastered]. Each search is one bounded box or ray. */
public final class HchhMoves {
    private HchhMoves() {}

    static final int[][] PRICE = {{150, 300}, {250, 500}, {250, 500}, {250, 500}, {150, 300}, {150, 300}};
    static final float[][] HEAT = {{4, 10}, {8, 15}, {6, 14}, {5, 18}, {6, 12}, {8, 12}};
    static final int[] REST = {80, 120, 160, 60, 100, 120};

    private static final int ICE_COLOUR = 0xFFBFE4FF, FIRE_COLOUR = 0xFFFF7A1E;
    private static final ResourceLocation SKATE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hchh_skate");

    private record Grip(UUID owner, LivingEntity foe, long until, boolean full, float power, Vec3 at) {}
    private record Stream(long until, int range, float power, double mastery, ManasSkillInstance inst) {}
    private record Dash(long until, float power, double mastery, ManasSkillInstance inst, Set<UUID> burnt) {}
    private static final Map<UUID, Grip> GRIPS = new HashMap<>();       // by the foe
    private static final Map<UUID, Stream> STREAMS = new HashMap<>();   // by the caster
    private static final Map<UUID, Dash> DASHES = new HashMap<>();
    private static final Map<UUID, Long> LAUNCHES = new HashMap<>();   // by the caster: when a landing can count

    private static int stage(double mastery) { return mastery >= 1 ? 2 : mastery >= 0.5 ? 1 : 0; }

    private static void fx(ServerPlayer p, int phase, Vec3 from, Vec3 to, int ticks, float size, int follow) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.HALF_COLD_HALF_HOT.ordinal(), from, to, phase >= HeatRules.FX_GRIP && phase <= HeatRules.FX_FROST ? ICE_COLOUR : FIRE_COLOUR, ticks, size, follow, phase));
    }

    private static void pose(ServerPlayer p, String clip) { com.newuniverse.nusmp.anim.CastAnim.play(p, "hchh_" + clip); }

    private static void sound(ServerPlayer p, net.minecraft.sounds.SoundEvent s, float pitch) { p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 0.8f, pitch); }

    private static boolean fail(ServerPlayer p, String key, String english) { SkillUtil.fail(p, SkillMsg.t(key, english)); return false; }

    static boolean use(ManasSkillInstance inst, ServerPlayer p, int move, boolean charged, float power, double mastery) {
        return switch (move) {
            case HalfColdHalfHotSkill.PATH -> path(p, charged, mastery);
            case HalfColdHalfHotSkill.WALL -> wall(p, charged, mastery);
            case HalfColdHalfHotSkill.GRIP -> grip(inst, p, charged, power, mastery);
            case HalfColdHalfHotSkill.STREAM -> charged && mastery >= 0.25 ? flameWall(inst, p, power, mastery) : stream(inst, p, power, mastery);
            case HalfColdHalfHotSkill.JET -> jet(inst, p, charged, power, mastery);
            default -> warmth(p, charged);
        };
    }

    // ---------------------------------------------------------------- ice
    /** A flat sheet of frost under your feet (a full bridge over air and water), spikes along its edges. Held: a solid slope 3 high, a quarter block a step, so you walk straight up it. */
    private static boolean path(ServerPlayer p, boolean ramp, double mastery) {
        Vec3 ahead = p.getViewVector(1f).multiply(1, 0, 1).normalize(), side = new Vec3(-ahead.z, 0, ahead.x);
        BlockPos feet = p.blockPosition();
        boolean low = p.level().getBlockState(feet.below()).canBeReplaced();
        int length = new int[]{16, 24, 32}[stage(mastery)], ticks = new int[]{300, 400, 500}[stage(mastery)], placed = 0, climbed = 0;
        BlockPos last = null;
        for (int n = 0; n <= length; n++) {
            Vec3 at = p.position().add(ahead.scale(n));
            BlockPos column = BlockPos.containing(at.x, feet.getY(), at.z);
            if (last != null && column.getX() == last.getX() && column.getZ() == last.getZ()) continue;
            last = column;
            int height = ramp ? Math.min(24, 2 * climbed++) : 0;                  // eighths above the ground
            BlockState state;
            BlockPos pos;
            if (height == 0) {
                pos = low ? column.below() : column;
                state = FrostBlocks.PATH.get().defaultBlockState().setValue(FrostBlocks.LAYERS, low ? 8 : 1);
            } else {
                pos = column.above((height - 1) / 8 - (low ? 1 : 0));
                state = FrostBlocks.PATH.get().defaultBlockState().setValue(FrostBlocks.LAYERS, (height - 1) % 8 + 1);
            }
            if (height > 8 && climbed <= 13)                                       // solid under the slope
                for (BlockPos fill = low ? column.below() : column; fill.getY() < pos.getY(); fill = fill.above())
                    HchhIce.place(p, fill, FrostBlocks.PATH.get().defaultBlockState().setValue(FrostBlocks.LAYERS, 8), ticks, n / 3);
            if (HchhIce.place(p, pos, state, ticks, n / 3)) placed++;
            else if (!p.level().getBlockState(pos).canBeReplaced() && !p.level().getBlockState(pos).is(FrostBlocks.PATH.get())) break;
            if (!ramp && n > 1 && n % 3 == 0)
                HchhIce.place(p, BlockPos.containing(at.add(side.scale(n % 2 == 0 ? 1 : -1)).x, feet.getY(), at.add(side.scale(n % 2 == 0 ? 1 : -1)).z), FrostBlocks.SPIKES.get().defaultBlockState(), ticks, n / 3 + 2);
        }
        if (placed == 0) return fail(p, "hchh.no_room", "No room for ice here.");
        pose(p, "path");
        sound(p, SoundEvents.GLASS_PLACE, 0.7f);
        fx(p, HeatRules.FX_FROST, p.position(), p.position().add(ahead.scale(Math.min(length, 12))), 18, 1f, -1);
        return true;
    }

    /** Packed ice in front; held: a ring round you, or stairs when you look up. */
    private static boolean wall(ServerPlayer p, boolean charged, double mastery) {
        Vec3 ahead = p.getViewVector(1f).multiply(1, 0, 1).normalize(), side = new Vec3(-ahead.z, 0, ahead.x);
        int stage = stage(mastery), wide = new int[]{5, 6, 7}[stage], high = stage == 0 ? 3 : 4, ticks = new int[]{200, 280, 360}[stage], placed = 0;
        var ice = Blocks.PACKED_ICE.defaultBlockState();
        if (charged && p.getXRot() < -35) {                                       // stairs
            for (int n = 1; n <= 8; n++) if (HchhIce.place(p, BlockPos.containing(p.position().add(ahead.scale(n)).add(0, n - 1, 0)), ice, ticks, n)) placed++;
        } else if (charged) {
            for (int n = 0; n < 20; n++) for (int y = 0; y < 3; y++)
                if (HchhIce.place(p, BlockPos.containing(p.position().add(Math.cos(n * Math.PI / 10) * 3, y, Math.sin(n * Math.PI / 10) * 3)), ice, ticks, y + 1)) placed++;
        } else {
            Vec3 mid = p.position().add(ahead.scale(3));
            for (int w = 0; w < wide; w++) for (int y = 0; y < high; y++)
                if (HchhIce.place(p, BlockPos.containing(mid.add(side.scale(w - (wide - 1) / 2.0)).add(0, y, 0)), ice, ticks, y * 2 + 1)) placed++;
            for (int w = 0; w < wide; w++) {                                      // a jagged crest, and shards at its foot
                Vec3 at = mid.add(side.scale(w - (wide - 1) / 2.0));
                var spikes = FrostBlocks.SPIKES.get().defaultBlockState();
                if (w % 2 == 0) HchhIce.place(p, BlockPos.containing(at.add(0, high, 0)), spikes, ticks, high * 2 + 2);
                else HchhIce.place(p, BlockPos.containing(at.subtract(ahead)), spikes, ticks, 2);
            }
        }
        if (placed == 0) return fail(p, "hchh.no_room", "No room for ice here.");
        pose(p, "wall");
        sound(p, SoundEvents.GLASS_PLACE, 0.5f);
        fx(p, HeatRules.FX_FROST, p.position(), p.position().add(ahead.scale(3)), 14, 1.6f, -1);
        return true;
    }

    /** One foe: the feet (tap) or all of it (held). A player is held at most 1.5 s, a boss only by the feet for 1 s. */
    private static boolean grip(ManasSkillInstance inst, ServerPlayer p, boolean full, float power, double mastery) {
        LivingEntity foe = SkillTargets.lookFoe(p, 6);
        if (foe == null || !p.hasLineOfSight(foe)) return fail(p, "hchh.no_foe", "No foe within reach.");
        if (GRIPS.size() >= 64 || !BalanceLaw.beginControl(p)) return fail(p, "hchh.grip_rest", "Frost Grip is still resting.");
        boolean boss = BalanceLaw.isBoss(foe);
        full &= !boss;
        int[] feet = {40, 40, 60}, all = {20, 30, 40};
        int ticks = BalanceLaw.controlTicks(foe, boss ? 20 : full ? all[stage(mastery)] : feet[stage(mastery)]);
        if (ticks <= 0) return fail(p, "hchh.shrugs", "It shrugs the frost off.");
        GRIPS.put(foe.getUUID(), new Grip(p.getUUID(), foe, p.level().getGameTime() + ticks, full, power, foe.position()));
        foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9), p);
        if (full) foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 9), p);
        pose(p, full ? "grip" : "grip_feet");
        sound(p, SoundEvents.PLAYER_HURT_FREEZE, 0.8f);
        fx(p, HeatRules.FX_GRIP, foe.position(), foe.position(), ticks, full ? 2f : 1f, foe.getId());
        SkillUtil.actionbar(p, SkillMsg.t("hchh.gripped", "Frost Grip: held %s s", String.format(java.util.Locale.ROOT, "%.1f", ticks / 20f)));
        return true;
    }

    // ---------------------------------------------------------------- fire
    private static boolean underwater(ServerPlayer p) {
        if (!p.isUnderWater()) return false;
        fx(p, HeatRules.FX_STEAM, p.position(), p.position(), 16, 1f, p.getId());
        fail(p, "hchh.wet", "Only steam: the water puts the flame out.");
        return true;
    }

    private static float rain(ServerPlayer p, float power) { return p.level().isRainingAt(p.blockPosition()) ? power * 0.7f : power; }

    private static boolean stream(ManasSkillInstance inst, ServerPlayer p, float power, double mastery) {
        if (underwater(p)) return false;
        int range = new int[]{10, 12, 14}[stage(mastery)];
        STREAMS.put(p.getUUID(), new Stream(p.level().getGameTime() + 30, range, rain(p, power), mastery, inst));
        pose(p, "stream");
        sound(p, SoundEvents.BLAZE_SHOOT, 0.8f);
        fx(p, HeatRules.FX_FLAME, p.position(), p.position(), 30, range, p.getId());
        return true;
    }

    private static boolean flameWall(ManasSkillInstance inst, ServerPlayer p, float power, double mastery) {
        if (underwater(p)) return false;
        double raw = new int[]{12, 16, 20}[stage(mastery)] * rain(p, power);
        int hit = 0;
        Vec3 look = p.getViewVector(1f);
        for (LivingEntity foe : SkillTargets.foesInCone(p, 9, 0.64)) {
            if (hit >= 10) break;
            if (!p.hasLineOfSight(foe)) continue;
            hit++;
            SkillDamage.hit(p, foe, raw, mastery, SkillDamage.Kind.ATTACK, inst);
            foe.igniteForSeconds(6);
            if (!BalanceLaw.isBoss(foe)) { foe.setDeltaMovement(look.x * 1.1, 0.35, look.z * 1.1); foe.hurtMarked = true; }
        }
        HchhIce.melt(p.server, p.getUUID(), p.level().dimension(), BlockPos.containing(p.position().add(look.scale(4))), 6);
        pose(p, "wall");
        sound(p, SoundEvents.FIRECHARGE_USE, 0.6f);
        fx(p, HeatRules.FX_FLAME, p.position(), p.position().add(look.multiply(1, 0, 1).normalize().scale(8)), 18, 9f, -1);
        return true;
    }

    private static boolean jet(ManasSkillInstance inst, ServerPlayer p, boolean launch, float power, double mastery) {
        if (underwater(p)) return false;
        Vec3 look = p.getViewVector(1f);
        if (launch) {
            p.setDeltaMovement(look.x * 0.5, 1.35, look.z * 0.5);
            LAUNCHES.put(p.getUUID(), p.level().getGameTime() + 8);        // airborne from here; tick() plays the landing
        } else {
            p.setDeltaMovement(look.scale(new double[]{1.6, 1.9, 2.2}[stage(mastery)]).add(0, 0.15, 0));
            DASHES.put(p.getUUID(), new Dash(p.level().getGameTime() + 8, rain(p, power), mastery, inst, new HashSet<>()));
        }
        p.hurtMarked = true;
        p.getPersistentData().putLong(OfaWhip.GRACE, p.level().getGameTime() + 160);   // the shared no-fall-damage window
        pose(p, launch ? "launch" : "jet");
        sound(p, SoundEvents.FIRECHARGE_USE, 1.2f);
        fx(p, HeatRules.FX_JET, p.position(), p.position().subtract(look.scale(3)), launch ? 20 : 10, 1f, p.getId());
        return true;
    }

    private static void thaw(LivingEntity e) {
        e.setTicksFrozen(0);
        e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        e.removeEffect(MobEffects.DIG_SLOWDOWN);
        GRIPS.remove(e.getUUID());
    }

    /** Thaws you; held: thaws friends in 6 blocks and melts your own ice there. Never hurts. */
    private static boolean warmth(ServerPlayer p, boolean ring) {
        thaw(p);
        if (ring) {
            int n = 0;
            for (LivingEntity friend : SkillTargets.alliesAround(p, p.position(), 6)) {
                if (n++ >= 8) break;
                thaw(friend);
                friend.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0), p);
            }
            HchhIce.melt(p.server, p.getUUID(), p.level().dimension(), p.blockPosition(), 6);
        }
        pose(p, "warm");
        sound(p, SoundEvents.FIRE_AMBIENT, 1.2f);
        fx(p, HeatRules.FX_WARM, p.position(), p.position(), ring ? 60 : 20, ring ? 6f : 1f, p.getId());
        return true;
    }

    // ---------------------------------------------------------------- every tick
    /** Skating: on your own ice you are 60% faster and step up one block. */
    public static void tick(ServerPlayer p) {
        Long air = LAUNCHES.get(p.getUUID());
        if (air != null) {
            long over = p.level().getGameTime() - air;
            if (over > 200 || p.getAbilities().flying || p.isInWater()) LAUNCHES.remove(p.getUUID());
            else if (over >= 0 && p.onGround()) {
                LAUNCHES.remove(p.getUUID());
                pose(p, "land");
                sound(p, SoundEvents.FIRECHARGE_USE, 0.7f);
                fx(p, HeatRules.FX_WARM, p.position(), p.position(), 8, 1f, p.getId());
            }
        }
        boolean skating = p.tickCount % 2 == 0 ? HalfColdHalfHotSkill.of(p) != null && p.onGround() && (HchhIce.mine(p, p.blockPosition()) || HchhIce.mine(p, BlockPos.containing(p.getX(), p.getY() - 0.1, p.getZ())))
                : p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SKATE) != null;
        if (p.tickCount % 2 == 0) {
            var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
            var step = p.getAttribute(Attributes.STEP_HEIGHT);
            if (skating) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(SKATE, 0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                step.addOrUpdateTransientModifier(new AttributeModifier(SKATE, 0.6, AttributeModifier.Operation.ADD_VALUE));
                p.getPersistentData().putLong(OfaWhip.GRACE, p.level().getGameTime() + 20);
            } else if (speed.getModifier(SKATE) != null || step.getModifier(SKATE) != null) {
                speed.removeModifier(SKATE);
                step.removeModifier(SKATE);
            }
        }
        long now = p.level().getGameTime();
        Stream s = STREAMS.get(p.getUUID());
        if (s != null) {
            if (now > s.until() || !p.isAlive() || p.isUnderWater()) STREAMS.remove(p.getUUID());
            else if ((s.until() - now) % 5 == 0) {
                Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1f).scale(s.range()));
                var hit = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                if (hit.getType() == HitResult.Type.BLOCK) { end = hit.getLocation(); HchhIce.melt(p.server, p.getUUID(), p.level().dimension(), hit.getBlockPos(), 1.6); }
                int n = 0;
                var inst = s.inst();
                for (LivingEntity foe : SkillTargets.foesAlong(p, eye, end, 1.3)) {
                    if (n++ >= 10) break;
                    foe.invulnerableTime = 0;
                    SkillDamage.hit(p, foe, 3 * s.power(), s.mastery(), SkillDamage.Kind.ATTACK, inst);
                    foe.igniteForSeconds(4);
                }
            }
        }
        Dash d = DASHES.get(p.getUUID());
        if (d != null) {
            if (now > d.until() || !p.isAlive()) DASHES.remove(p.getUUID());
            else for (LivingEntity foe : SkillTargets.foes(p, p.position(), 2)) {
                var inst = d.inst();
                if (d.burnt().size() >= 4 || !d.burnt().add(foe.getUUID())) continue;
                SkillDamage.hit(p, foe, 4 * d.power(), d.mastery(), SkillDamage.Kind.ATTACK, inst);
                foe.igniteForSeconds(3);
            }
        }
    }

    /** Holds the gripped in place; frees them when time is up. */
    public static void tickGrips(MinecraftServer server) {
        for (var it = GRIPS.values().iterator(); it.hasNext(); ) {
            Grip g = it.next();
            LivingEntity foe = g.foe();
            if (!foe.isAlive() || foe.isRemoved() || foe.level().getGameTime() > g.until()) { it.remove(); continue; }
            foe.setTicksFrozen(Math.max(foe.getTicksFrozen(), 60));
            Vec3 v = foe.getDeltaMovement();
            foe.setDeltaMovement(0, Math.min(0, v.y), 0);
            if (g.full() && foe.position().distanceToSqr(g.at()) > 0.04) foe.teleportTo(g.at().x, g.at().y, g.at().z);   // encased: cannot be walked out of
            if (foe instanceof Mob mob) { mob.getNavigation().stop(); if (g.full()) mob.setTarget(null); }
        }
    }

    /** A hit on a fully frozen foe shatters the shell for 6 more. Returns the extra raw damage to add, 0 if none. */
    public static float shatter(LivingEntity foe) {
        Grip g = GRIPS.get(foe.getUUID());
        if (g == null || !g.full()) return 0;
        GRIPS.remove(foe.getUUID());
        foe.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        foe.removeEffect(MobEffects.WEAKNESS);
        foe.level().levelEvent(2001, foe.blockPosition(), net.minecraft.world.level.block.Block.getId(Blocks.ICE.defaultBlockState()));
        return 6 * g.power();
    }

    public static void forget(UUID player) {
        LAUNCHES.remove(player);
        STREAMS.remove(player);
        DASHES.remove(player);
    }
}

package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.rules.SummonerMoves;
import com.newuniverse.nusmp.skill.rules.SummonerMoves.Area;
import com.newuniverse.nusmp.skill.rules.SummonerMoves.Eff;
import com.newuniverse.nusmp.skill.rules.SummonerMoves.Op;
import com.newuniverse.nusmp.skill.rules.SummonerMoves.Pair;
import com.newuniverse.nusmp.skill.rules.SummonerMoves.Step;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: runs the table of {@link SummonerMoves}: the special and awakened moves of the 43 followers that came with the new models. A step is an area (a target, a burst, a cone, a line, the team, the owner) with
 * a damage multiple and an effect, or one of the special operations (dash, young, grow, swap, revive, reflect, dome, ring, black hole, tether, food, repair, feathers, appraise, track, revive guard, open sky,
 * fusion, anchor, store beam, execute, pawns). All hits go through {@link SummonerPower#special}, so the numbers are the pack's. Everything is decided on the server, per owner; nothing is global except one
 * tether guard flag. Cost (rule 11): a move touches at most 8 foes or 24 allies in one query, waits 100 ticks or more, and the lasting parts (dome, ring, black hole, cleanse, melt, big) run once per 10 ticks per
 * follower for at most 600 ticks; young are capped at eight per owner and the server's summonerMaxActive.
 */
public final class SummonerMoveRunner {
    private SummonerMoveRunner() {}

    static final String K_DOME_R = "nusmp_mv_dome_r", K_RING_UNTIL = "nusmp_mv_ring", K_RING_R = "nusmp_mv_ring_r", K_HOLE_R = "nusmp_mv_hole_r", K_HOLE_PIN = "nusmp_mv_hole_pin", K_CLEAN_UNTIL = "nusmp_mv_clean",
            K_MELT_ID = "nusmp_mv_melt_id", K_MELT_UNTIL = "nusmp_mv_melt_until", K_BIG_UNTIL = "nusmp_mv_big", K_BIG_MULT = "nusmp_mv_big_mult", K_BIG_KIND = "nusmp_mv_big_kind", K_POWER = "nusmp_mv_power",
            K_TETHER_UNTIL = "nusmp_tether_until", K_TETHER_LEADER = "nusmp_tether_leader", K_TETHER_LIST = "nusmp_mv_tether", K_PAWN = "nusmp_mv_pawn", K_KNIGHT_UNTIL = "nusmp_mv_knight",
            K_FALLEN = "nusmp_fallen", K_REVIVE_UNTIL = "nusmp_revive_until", K_REVIVE_FRAC = "nusmp_revive_frac", K_REVIVE_LOSE = "nusmp_revive_lose", K_SKY_UNTIL = "nusmp_sky_until",
            K_FEATHER_UNTIL = "nusmp_feather_until", K_ANCHOR_UNTIL = "nusmp_anchor_until", K_ANCHOR_SUM = "nusmp_anchor_sum", K_FUSION_UNTIL = "nusmp_fusion_until", K_DAWN_UNTIL = "nusmp_dawn_until";

    private static final ResourceLocation MELT = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_melt"), BIG_SCALE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_big_scale"),
            BIG_HP = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_big_hp"), FUSION_ATK = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_fusion_atk"),
            FUSION_HP = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_fusion_hp");

    // ---------------------------------------------------------------- entry points
    /** The special move of a follower of the new set, when it is ready and a foe is in reach. */
    static void special(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, long now, LivingEntity t, boolean target) {
        Pair pr = SummonerMoves.of(f.species());
        if (pr == null || pr.special().length == 0) return;
        long force = data.getLong(SummonerSpecialRunner.K_FORCE);
        boolean forced = force > 0 && now >= force;
        if (force > 0 && !forced) return;
        if (forced) data.putLong(SummonerSpecialRunner.K_FORCE, 0L);
        if (!forced && !SummonerSpecials.ready(now, data.getLong(SummonerSpecialRunner.K_CD))) return;
        boolean needsFoe = false;
        for (Step st : pr.special()) if (st.area() == Area.TARGET || st.area() == Area.TARGET_RADIUS || st.area() == Area.CONE || st.area() == Area.LINE || st.op() == Op.DASH || st.op() == Op.APPRAISE || st.op() == Op.TRACK || st.op() == Op.STING) needsFoe = true;
        if (needsFoe && (!target || f.distanceToSqr(t) > 24.0 * 24.0)) return;
        if (!needsFoe && f.species() != SummonSpecies.ROOK && f.species() != SummonSpecies.MOLEY && !(target || owner.tickCount - owner.getLastHurtByMobTimestamp() < 200)) return;   // team and owner moves are for a fight
        if (SummonerMagic.tryMagic(f, owner, target ? t : null, false)) { data.putLong(SummonerSpecialRunner.K_CD, now + pr.cooldown()); return; }   // a real Tensura skill when the table has one
        if (run(f, owner, level, data, now, t, target, pr.special())) data.putLong(SummonerSpecialRunner.K_CD, now + (SummonerArts.inTerritory(owner, f) ? pr.cooldown() / 2 : pr.cooldown()));
    }

    /** The awakened move (queued by Awakening, All Awaken or the grimoire). */
    static void awakened(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, long now, LivingEntity t, boolean target) {
        Pair pr = SummonerMoves.of(f.species());
        if (pr == null || SummonerMagic.tryMagic(f, owner, target ? t : null, true)) return;
        run(f, owner, level, data, now, t, target, pr.awakened());
    }

    /** The lasting parts, once per ten ticks. */
    static void ongoing(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, long now, LivingEntity t, boolean target) {
        long big = data.getLong(K_BIG_UNTIL);
        if (big > 0 && now >= big) endBig(f, data);
        if (data.getLong(K_MELT_UNTIL) > 0 && now >= data.getLong(K_MELT_UNTIL)) endMelt(level, data);
        if (data.getLong(K_CLEAN_UNTIL) > now) for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), 24.0)) cleanse(a);
        if (data.getLong(SummonerSpecialRunner.K_DOME_UNTIL) > now && data.getDouble(K_DOME_R) > 8.0) projectiles(f, owner, level, data.getDouble(K_DOME_R));   // a bigger dome (the 8-block one is Genbu's)
        if (data.getLong(K_RING_UNTIL) > now) ring(f, owner, data);
            }

    private static boolean run(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, long now, LivingEntity t, boolean target, Step[] steps) {
        boolean used = false;
        for (Step st : steps) {
            if (!SummonerMoves.bounded(st)) continue;
            used |= st.op() != Op.NONE ? op(f, owner, level, data, now, t, target, st, steps) : area(f, owner, level, data, t, target, st);
        }
        return used;
    }

    // ---------------------------------------------------------------- areas
    private static boolean area(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, LivingEntity t, boolean target, Step st) {
        switch (st.area()) {
            case TEAM -> {
                int n = 0;
                for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), st.range() <= 0 ? 24.0 : st.range())) {
                    if (n++ >= st.foes()) break;
                    ally(a, st, f, data);
                }
                if (st.eff() == Eff.CLEANSE && st.ticks() > 0) data.putLong(K_CLEAN_UNTIL, level.getGameTime() + st.ticks());
                return n > 0;
            }
            case OWNER -> { ally(owner, st, f, data); return true; }
            case SELF -> { ally(f, st, f, data); return true; }
            default -> { }
        }
        List<LivingEntity> foes = foesOf(f, owner, t, target, st);
        if (foes.isEmpty()) return false;
        int n = 0;
        for (LivingEntity e : foes) {
            if (n++ >= Math.min(SummonerMoves.MAX_FOES, st.foes())) break;
            AttributeInstance armour = st.eff() == Eff.PIERCE ? e.getAttribute(Attributes.ARMOR) : null;
            if (armour != null) armour.addOrUpdateTransientModifier(new AttributeModifier(K_PIERCE, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if (st.mult() > 0) for (int i = 0; i < st.hits(); i++) { if (i > 0) e.invulnerableTime = 0; SummonerPower.special(f, owner, e, st.mult()); }
            if (armour != null) armour.removeModifier(K_PIERCE);
            foe(e, st, f, owner, data);
        }
        if (st.area() == Area.CONE || st.area() == Area.SELF_RADIUS) SkillFx.ring(level, f.position(), Math.min(st.range(), 16.0), 0xC8A0FF);
        return true;
    }

    private static List<LivingEntity> foesOf(SummonBeast f, ServerPlayer owner, LivingEntity t, boolean target, Step st) {
        switch (st.area()) {
            case TARGET: return target && f.distanceToSqr(t) <= (st.range() + 2.0) * (st.range() + 2.0) ? List.of(t) : List.of();
            case SELF_RADIUS: return SkillTargets.foes(owner, f.position(), st.range());
            case TARGET_RADIUS: return target ? SkillTargets.foes(owner, t.position(), st.range()) : List.of();
            case CONE: {
                if (!target) return List.of();
                Vec3 dir = t.position().subtract(f.position()).multiply(1, 0, 1);
                if (dir.lengthSqr() < 1.0e-4) return List.of(t);
                dir = dir.normalize();
                List<LivingEntity> out = new ArrayList<>();
                for (LivingEntity e : SkillTargets.foes(owner, f.position(), st.range())) {
                    Vec3 to = e.position().subtract(f.position()).multiply(1, 0, 1);
                    if (to.lengthSqr() < 1.0e-4 || to.normalize().dot(dir) >= 0.5) out.add(e);
                }
                return out;
            }
            case LINE: {
                Vec3 from = f.getEyePosition(), dir = target ? t.getBoundingBox().getCenter().subtract(from) : f.getLookAngle();
                if (dir.lengthSqr() < 1.0e-4) return List.of();
                return SkillTargets.foesAlong(owner, from, from.add(dir.normalize().scale(st.range())), 1.5);
            }
            default: return List.of();
        }
    }

    // ---------------------------------------------------------------- effects
    private static void foe(LivingEntity e, Step st, SummonBeast f, ServerPlayer owner, CompoundTag data) {
        boolean boss = BalanceLaw.isBoss(e);
        int ticks = st.ticks() <= 0 ? 60 : st.ticks();
        switch (st.eff()) {
            case SLOW -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, st.amp()));
            case BLIND -> e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks, 0));
            case WEAKEN -> e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, st.amp()));
            case POISON -> e.addEffect(new MobEffectInstance(MobEffects.POISON, ticks, st.amp()));
            case WITHER -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, ticks, st.amp()));
            case FREEZE -> { e.setTicksFrozen(e.getTicksRequiredToFreeze() + ticks); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks + 40, 2)); }
            case BURN -> e.igniteForSeconds(Math.max(1, ticks / 20));
            case PIN -> {
                int t = boss ? SummonerMoves.bossTicks(ticks) : ticks;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 9));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t, 1));
                e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
            }
            case GLOW -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, true, false));
            case MELT -> melt(e, data, f.level().getGameTime() + ticks);
            case PUSH -> { Vec3 away = e.position().subtract(f.position()).multiply(1, 0, 1); if (away.lengthSqr() > 1.0e-4) { away = away.normalize().scale(1.2); e.push(away.x, 0.3, away.z); e.hurtMarked = true; } }
            case SUN -> { if (e.isInvertedHealAndHarm()) e.igniteForSeconds(8); }
            case SHIELD_BREAK -> { if (e instanceof Player p && p.isBlocking()) { p.getCooldowns().addCooldown(p.getUseItem().getItem(), 100); p.stopUsingItem(); } }
            default -> { }
        }
    }

    private static final ResourceLocation K_PIERCE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summon_pierce");

    /** A share of the player's largest magicule store, never past it. */
    private static void magicule(LivingEntity a, double share) {
        if (!(a instanceof ServerPlayer p)) return;
        var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(p);
        double max = io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(p);
        ex.setMagicule(Math.min(max, ex.getMagicule() + max * share)); ex.markDirty();
    }

    /** The ore the sneaking owner looks at, broken for them: claims and protections see an ordinary block break by the owner, mobGriefing off stops it. */
    private static boolean dig(ServerPlayer owner, ServerLevel level, double reach) {
        if (!owner.isShiftKeyDown() || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) || !owner.mayBuild()) return false;
        if (!(owner.pick(reach, 0f, false) instanceof net.minecraft.world.phys.BlockHitResult hit) || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return false;
        var pos = hit.getBlockPos(); var state = level.getBlockState(pos);
        if (!state.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || state.getDestroySpeed(level, pos) < 0 || !level.mayInteract(owner, pos)) return false;
        if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, owner)).isCanceled()) return false;
        return level.destroyBlock(pos, true, owner);
    }

    private static void ally(LivingEntity a, Step st, SummonBeast f, CompoundTag data) {
        int ticks = st.ticks() <= 0 ? 100 : st.ticks();
        switch (st.eff()) {
            case HEAL -> a.heal((float) (a.getMaxHealth() * st.mult()));
            case SHIELD -> a.setAbsorptionAmount((float) Math.max(a.getAbsorptionAmount(), a.getMaxHealth() * st.mult()));
            case RESIST -> a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, st.amp(), true, true));
            case SPEED -> a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, st.amp(), true, true));
            case STRENGTH -> a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks, st.amp(), true, true));
            case REGEN -> a.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, st.amp(), true, true));
            case CLEANSE -> cleanse(a);
            case MAGICULE -> magicule(a, st.mult());
            case INVULN -> a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 4, true, true));
            case INVIS -> a.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, true, false));
            case HEALTH -> a.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, ticks, st.amp(), true, true));
            default -> { }
        }
    }

    private static void cleanse(LivingEntity a) {
        List<net.minecraft.core.Holder<MobEffect>> bad = new ArrayList<>();
        for (MobEffectInstance i : a.getActiveEffects()) if (i.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) bad.add(i.getEffect());
        for (var h : bad) a.removeEffect(h);
    }

    private static void melt(LivingEntity e, CompoundTag data, long until) {
        endMelt((ServerLevel) e.level(), data);
        AttributeInstance armor = e.getAttribute(Attributes.ARMOR);
        if (armor == null) return;
        armor.removeModifier(MELT);
        armor.addTransientModifier(new AttributeModifier(MELT, -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));   // armour -40 %
        data.putUUID(K_MELT_ID, e.getUUID());
        data.putLong(K_MELT_UNTIL, until);
    }

    private static void endMelt(ServerLevel level, CompoundTag data) {
        if (data.getLong(K_MELT_UNTIL) <= 0) return;
        net.minecraft.world.entity.Entity e = level.getEntity(data.getUUID(K_MELT_ID));
        if (e instanceof LivingEntity le && le.getAttribute(Attributes.ARMOR) != null) le.getAttribute(Attributes.ARMOR).removeModifier(MELT);
        data.putLong(K_MELT_UNTIL, 0L);
    }

    private static void projectiles(SummonBeast f, ServerPlayer owner, ServerLevel level, double r) {
        for (net.minecraft.world.entity.projectile.Projectile p : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, f.getBoundingBox().inflate(r),
                pr -> pr.distanceToSqr(f) <= r * r && !(pr.getOwner() != null && (pr.getOwner() == owner || SkillTargets.isOwnedBy(pr.getOwner(), owner.getUUID()))))) p.discard();
    }

    private static void ring(SummonBeast f, ServerPlayer owner, CompoundTag data) {
        double r = data.getDouble(K_RING_R);
        Vec3 c = new Vec3(data.getDouble(SummonerSpecialRunner.K_HX), data.getDouble(SummonerSpecialRunner.K_HY), data.getDouble(SummonerSpecialRunner.K_HZ));
        int n = 0;
        for (LivingEntity e : SkillTargets.foes(owner, c, r + 4.0)) {          // foes that are in or near the ring are held inside it
            if (n++ >= SummonerMoves.MAX_FOES) break;
            double d = e.position().distanceTo(c);
            if (d > r * 0.85) { Vec3 in = c.subtract(e.position()).multiply(1, 0, 1); if (in.lengthSqr() > 1.0e-4) { in = in.normalize().scale(0.8); e.push(in.x, 0.1, in.z); e.hurtMarked = true; } }
        }
    }

    // ---------------------------------------------------------------- operations
    private static boolean op(SummonBeast f, ServerPlayer owner, ServerLevel level, CompoundTag data, long now, LivingEntity t, boolean target, Step st, Step[] all) {
        Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, data.getInt(SummonerPower.K_TIER)))];
        switch (st.op()) {
            case DIG -> { return dig(owner, level, st.range()); }
            case DASH -> {
                if (!target) return false;
                Vec3 from = f.position(), to = t.position();
                double dist = from.distanceTo(to);
                if (dist > 3.0 && dist <= st.range() + 4.0) {
                    Vec3 dest = to.subtract(to.subtract(from).normalize().scale(1.6));
                    if (level.noCollision(f, f.getBoundingBox().move(dest.subtract(from)))) { f.teleportTo(dest.x, to.y, dest.z); f.getNavigation().stop(); }
                }
                return true;
            }
            case YOUNG, PAWNS -> { return Summons.young(owner, f, st.op() == Op.PAWNS, st.foes(), st.mult(), st.ticks()) > 0; }
            case BIG -> {
                Mob who = f;
                if (st.amp() == 3) {                                                    // Pectan: one other follower grows
                    who = null;
                    for (Mob m : Summons.owned(owner)) if (m != f && m instanceof SummonBeast && (who == null || m.getMaxHealth() > who.getMaxHealth())) who = m;
                    if (who == null) return false;
                }
                big(who, st, now);
                return true;
            }
            case SWAP -> {
                if (f.level() != owner.level() || f.distanceToSqr(owner) > 48.0 * 48.0) return false;
                Vec3 o = owner.position(), me = f.position();
                owner.teleportTo(me.x, me.y, me.z);
                f.teleportTo(o.x, o.y, o.z);
                f.getNavigation().stop();
                return true;
            }
            case REVIVE -> { return revive(owner, tier, st.foes()) > 0; }
            case REFLECT -> {
                List<Mob> who = new ArrayList<>();
                if (f.species() == SummonSpecies.RION) { for (Mob m : Summons.owned(owner)) if (m.getPersistentData().contains(SummonerPower.K_RANK)) who.add(m); } else who.add(f);
                for (Mob m : who) {
                    if (st.amp() > 0) { m.getPersistentData().putInt(SummonerSpecialRunner.K_REFLECT, st.amp()); m.getPersistentData().putLong(SummonerSpecialRunner.K_REFLECT_UNTIL, now + st.ticks()); }
                    else m.getPersistentData().putLong(SummonerSpecialRunner.K_REFLECT_FULL, now + st.ticks());
                }
                SkillFx.burst(level, f.position().add(0, f.getBbHeight() * 0.5, 0), true, 10, 0.5);
                return true;
            }
            case DOME -> {
                data.putLong(SummonerSpecialRunner.K_DOME_UNTIL, now + st.ticks());
                data.putDouble(K_DOME_R, st.range());
                SkillFx.ring(level, f.position(), st.range(), 0x58B8E8);
                if (st.range() <= 8.0) projectiles(f, owner, level, st.range());
                return true;
            }
            case RING -> {
                data.putLong(K_RING_UNTIL, now + st.ticks());
                data.putDouble(K_RING_R, st.range());
                data.putDouble(SummonerSpecialRunner.K_HX, f.getX()); data.putDouble(SummonerSpecialRunner.K_HY, f.getY()); data.putDouble(SummonerSpecialRunner.K_HZ, f.getZ());
                SkillFx.ring(level, f.position(), st.range(), 0x601020);
                return true;
            }
            case HOLE -> {
                if (!target) return false;
                data.putLong(SummonerSpecialRunner.K_HOLE_UNTIL, now + st.ticks());
                data.putDouble(K_HOLE_R, st.range());
                data.putDouble(SummonerSpecialRunner.K_HX, t.getX()); data.putDouble(SummonerSpecialRunner.K_HY, t.getY()); data.putDouble(SummonerSpecialRunner.K_HZ, t.getZ());
                int n = 0;
                for (LivingEntity e : SkillTargets.foes(owner, t.position(), st.range())) { if (n++ >= SummonerMoves.MAX_FOES) break; foe(e, new Step(Op.NONE, Area.TARGET, 0, 0, Eff.PIN, 0, 60, 1, 1), f, owner, data); }
                SkillFx.ring(level, t.position(), st.range(), 0x7040B0);
                return true;
            }
            case TETHER -> {
                List<LivingEntity> foes = SkillTargets.foes(owner, f.position(), st.range());
                ListTag ids = new ListTag();
                for (LivingEntity e : foes) {
                    if (ids.size() >= st.foes()) break;
                    e.getPersistentData().putLong(K_TETHER_UNTIL, now + st.ticks());
                    e.getPersistentData().putUUID(K_TETHER_LEADER, f.getUUID());
                    ids.add(StringTag.valueOf(e.getUUID().toString()));
                }
                data.put(K_TETHER_LIST, ids);
                return !ids.isEmpty();
            }
            case FOOD -> {
                var fd = owner.getFoodData();
                if (st.amp() == 1 && fd.getFoodLevel() >= 12) return false;           // Nettle only feeds a hungry owner
                fd.setFoodLevel(20);
                fd.setSaturation(Math.min(20f, fd.getSaturationLevel() + 6f));
                return true;
            }
            case FEAST -> {
                level.addFreshEntity(new ItemEntity(level, owner.getX(), owner.getY() + 0.5, owner.getZ(), new ItemStack(Items.BEETROOT, Math.max(1, Math.min(16, st.foes())))));
                return true;
            }
            case REPAIR -> {
                List<ItemStack> gear = new ArrayList<>(owner.getInventory().armor);
                gear.add(owner.getMainHandItem());
                gear.add(owner.getOffhandItem());
                for (ItemStack s : gear) if (!s.isEmpty() && s.isDamageableItem()) s.setDamageValue(Math.max(0, s.getDamageValue() - (int) (s.getMaxDamage() * st.mult())));
                return true;
            }
            case FEATHERS -> {
                int n = 0;
                for (ServerPlayer p : SkillTargets.playersAround(owner, f.position(), 24.0)) {
                    if (p != owner && !p.isAlliedTo(owner)) continue;
                    if (n++ >= SummonerMoves.MAX_ALLIES) break;
                    p.getPersistentData().putLong(K_FEATHER_UNTIL, now + st.ticks());
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, st.ticks(), 0, true, true));
                    if (!p.getAbilities().mayfly && !p.isCreative() && !p.isSpectator()) { p.getAbilities().mayfly = true; p.onUpdateAbilities(); p.getPersistentData().putBoolean("nusmp_feather_fly", true); }
                }
                return n > 0;
            }
            case APPRAISE -> {
                if (!target) return false;
                owner.displayClientMessage(Component.literal(t.getName().getString() + ": health " + (int) t.getHealth() + " / " + (int) t.getMaxHealth() + ", armour " + t.getArmorValue() + ", power "
                        + String.format(java.util.Locale.ROOT, "%.0f", SummonerPower.epOf(t))), false);
                return true;
            }
            case TRACK -> {
                if (!target) return false;
                t.addEffect(new MobEffectInstance(MobEffects.GLOWING, st.ticks(), 0, true, false));
                return true;
            }
            case GUARD_REVIVE -> {
                var d = owner.getPersistentData();
                d.putLong(K_REVIVE_UNTIL, now + st.ticks());
                d.putDouble(K_REVIVE_FRAC, st.mult());
                d.putBoolean(K_REVIVE_LOSE, st.amp() == 1);
                owner.displayClientMessage(Component.literal("A feather watches over you: a deadly blow will leave you at " + (int) (st.mult() * 100) + " % health."), true);
                return true;
            }
            case SKY -> { owner.getPersistentData().putLong(K_SKY_UNTIL, now + st.ticks()); SkillFx.ring(level, owner.position(), 6.0, 0x4060C0); return true; }
            case FUSION -> {
                AttributeInstance atk = owner.getAttribute(Attributes.ATTACK_DAMAGE), hp = owner.getAttribute(Attributes.MAX_HEALTH);
                if (atk == null || hp == null) return false;
                atk.removeModifier(FUSION_ATK); hp.removeModifier(FUSION_HP);
                atk.addTransientModifier(new AttributeModifier(FUSION_ATK, f.getAttributeValue(Attributes.ATTACK_DAMAGE) * st.mult(), AttributeModifier.Operation.ADD_VALUE));
                hp.addTransientModifier(new AttributeModifier(FUSION_HP, f.getMaxHealth() * st.mult(), AttributeModifier.Operation.ADD_VALUE));
                owner.getPersistentData().putLong(K_FUSION_UNTIL, now + st.ticks());
                SkillFx.burst(level, owner.position().add(0, 1, 0), true, 12, 0.6);
                return true;
            }
            case ANCHOR -> {
                owner.getPersistentData().putLong(K_ANCHOR_UNTIL, now + st.ticks());
                owner.getPersistentData().putDouble(K_ANCHOR_SUM, 0.0);
                owner.getPersistentData().putUUID("nusmp_anchor_by", f.getUUID());
                SkillFx.ring(level, f.position(), 4.0, 0x58B8E8);
                return true;
            }
            case STORE_BEAM -> {
                double hit = Math.max(1.0e-3, f.getAttributeValue(Attributes.ATTACK_DAMAGE)), mult = SummonerSpecials.beam(data.getDouble(SummonerSpecialRunner.K_STORE), hit * SummonerSpecials.STORE_LIMIT_MULT) / hit;
                if (mult <= 0.0) return false;
                data.putDouble(SummonerSpecialRunner.K_STORE, 0.0);
                Vec3 from = f.getEyePosition(), to = from.add(f.getLookAngle().scale(st.range()));
                int n = 0;
                for (LivingEntity e : SkillTargets.foesAlong(owner, from, to, 1.5)) { if (n++ >= SummonerMoves.MAX_FOES) break; SummonerPower.special(f, owner, e, mult); }
                SkillFx.beam(level, from, to, true);
                return true;
            }
            case EXECUTE -> {
                if (!target) return false;
                for (int i = 0; i < st.foes(); i++) {
                    t.invulnerableTime = 0;
                    boolean weak = !BalanceLaw.isBoss(t) && !(t instanceof Player) && t.getHealth() <= t.getMaxHealth() * SummonerSpecials.INSTANT_KILL_BELOW;
                    if (weak) { SummonerPower.finish(f, owner, t); break; } else SummonerPower.special(f, owner, t, st.mult());
                }
                return true;
            }
            case REPEAT -> {                                                          // Magra: every breath of its special at once
                Pair pr = SummonerMoves.of(f.species());
                boolean any = false;
                if (pr != null) for (Step s2 : pr.special()) if (s2.op() == Op.NONE && SummonerMoves.bounded(s2)) any |= area(f, owner, level, data, t, target, s2);
                return any;
            }
            case STING -> {
                if (!(target && t instanceof Mob stung) || BalanceLaw.isBoss(t) || data.getLong(SummonerSpecialRunner.K_STING_UNTIL) > now) return false;
                stung.getPersistentData().putUUID(SummonerSkill.OWNER_KEY, owner.getUUID());
                stung.setTarget(null);
                data.putUUID(SummonerSpecialRunner.K_STING_ID, stung.getUUID());
                data.putLong(SummonerSpecialRunner.K_STING_UNTIL, now + st.ticks());
                return true;
            }
            default -> { return false; }
        }
    }

    // ---------------------------------------------------------------- grow
    private static void big(Mob m, Step st, long now) {
        var d = m.getPersistentData();
        d.putLong(K_BIG_UNTIL, now + st.ticks());
        d.putDouble(K_BIG_MULT, st.mult());
        d.putInt(K_BIG_KIND, st.amp());
        if (st.amp() == 2 || st.amp() == 3) {                                   // Luvanka's Phantom Beast and Pectan's Giant: bigger body
            AttributeInstance sc = m.getAttribute(Attributes.SCALE), hp = m.getAttribute(Attributes.MAX_HEALTH);
            if (sc != null && sc.getModifier(BIG_SCALE) == null) sc.addTransientModifier(new AttributeModifier(BIG_SCALE, st.amp() == 3 ? 1.0 : 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            if (hp != null && st.amp() == 2 && hp.getModifier(BIG_HP) == null) { hp.addTransientModifier(new AttributeModifier(BIG_HP, 0.6, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); m.heal(m.getMaxHealth() * 0.3f); }
        }
    }

    private static void endBig(Mob m, CompoundTag d) {
        d.putLong(K_BIG_UNTIL, 0L);
        d.putDouble(K_BIG_MULT, 0.0);
        d.putInt(K_BIG_KIND, 0);
        AttributeInstance sc = m.getAttribute(Attributes.SCALE), hp = m.getAttribute(Attributes.MAX_HEALTH);
        if (sc != null) sc.removeModifier(BIG_SCALE);
        if (hp != null) { hp.removeModifier(BIG_HP); if (m.getHealth() > m.getMaxHealth()) m.setHealth(m.getMaxHealth()); }
    }

    /** The damage factor of a follower that is grown or strengthened (Luvanka, Pectan's giant, Cinder Seraph, Gildmantle, Magra, Rion) and of a young one (read once per hit). */
    static double powerFactor(Mob m) {
        var d = m.getPersistentData();
        double f = d.getDouble(K_POWER) > 0 ? d.getDouble(K_POWER) : 1.0;
        if (d.getLong(K_BIG_UNTIL) > m.level().getGameTime() && d.getDouble(K_BIG_MULT) > 0) f *= d.getDouble(K_BIG_MULT);
        if (d.getLong(K_KNIGHT_UNTIL) > m.level().getGameTime()) f *= 1.5;
        return f;
    }

    // ---------------------------------------------------------------- the fallen and the revive guard
    /** Remembers a fallen follower so Reprint, Angel's Tears and Rebirth can bring it back (the last ten). */
    static void fallen(ServerPlayer owner, SummonSpecies sp) {
        var d = owner.getPersistentData();
        if (!d.contains(K_FALLEN, Tag.TAG_LIST)) d.put(K_FALLEN, new ListTag());
        ListTag l = d.getList(K_FALLEN, Tag.TAG_STRING);
        l.add(StringTag.valueOf(sp.id));
        while (l.size() > 10) l.remove(0);
    }

    private static int revive(ServerPlayer owner, Tier tier, int most) {
        var d = owner.getPersistentData();
        if (!d.contains(K_FALLEN, Tag.TAG_LIST)) return 0;
        ListTag l = d.getList(K_FALLEN, Tag.TAG_STRING);
        int made = 0, room = NUConfig.summonerMaxActive() - Summons.owned(owner).size();
        while (!l.isEmpty() && made < most && made < room) {
            SummonSpecies sp = SummonSpecies.byId(l.getString(l.size() - 1));
            l.remove(l.size() - 1);
            if (sp != null) made += Summons.call(owner, sp, tier, 1);
        }
        return made;
    }

    /** A lethal blow on a player whose Revive guard stands (Quatro's Phoenix Feather, Solwing's Second Sunrise). True when it was caught. */
    static boolean catchesDeath(ServerPlayer p, LivingIncomingDamageEvent e) {
        var d = p.getPersistentData();
        long now = p.level().getGameTime();
        if (d.getLong(K_REVIVE_UNTIL) <= now || e.getAmount() < p.getHealth() + p.getAbsorptionAmount()) return false;
        e.setCanceled(true);
        p.setHealth((float) (p.getMaxHealth() * Math.max(0.1, Math.min(1.0, d.getDouble(K_REVIVE_FRAC)))));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, true, true));
        d.putLong(K_REVIVE_UNTIL, 0L);
        if (d.getBoolean(K_REVIVE_LOSE)) Summons.recall(p);
        p.displayClientMessage(Component.literal("The feather answers: you rise again."), false);
        return true;
    }

    // ---------------------------------------------------------------- blows: tether, anchor
    private static boolean tethering;

    /** Tether (Kiriha's Loom): a tied foe's blow is shared at half with the others; Deep Heart (Skarn): the owner's blows go to the anchor follower and half comes back at the end. */
    public static void onIncomingDamage(LivingIncomingDamageEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide) return;
        var d = v.getPersistentData();
        if (d.contains(K_TETHER_UNTIL) && !tethering && v.level().getGameTime() < d.getLong(K_TETHER_UNTIL) && d.hasUUID(K_TETHER_LEADER) && v.level() instanceof ServerLevel sl) {
            var leader = sl.getEntity(d.getUUID(K_TETHER_LEADER));
            if (leader != null && leader.getPersistentData().contains(K_TETHER_LIST)) {
                tethering = true;
                try {
                    ListTag ids = leader.getPersistentData().getList(K_TETHER_LIST, Tag.TAG_STRING);
                    for (int i = 0; i < ids.size(); i++) {
                        try {
                            var other = sl.getEntity(java.util.UUID.fromString(ids.getString(i)));
                            if (other instanceof LivingEntity le && le != v && le.isAlive()) le.hurt(sl.damageSources().magic(), e.getAmount() * 0.5f);
                        } catch (IllegalArgumentException ignored) { /* a bad id is skipped */ }
                    }
                } finally { tethering = false; }
            }
        }
        if (v instanceof ServerPlayer p) {
            long now = p.level().getGameTime();
            if (p.getPersistentData().getLong(K_ANCHOR_UNTIL) > now && p.getPersistentData().hasUUID("nusmp_anchor_by") && p.level() instanceof ServerLevel sl) {
                var by = sl.getEntity(p.getPersistentData().getUUID("nusmp_anchor_by"));
                if (by instanceof LivingEntity anchor && anchor.isAlive()) {
                    p.getPersistentData().putDouble(K_ANCHOR_SUM, p.getPersistentData().getDouble(K_ANCHOR_SUM) + e.getAmount());
                    anchor.hurt(sl.damageSources().generic(), e.getAmount());
                    e.setCanceled(true);
                }
            }
        }
    }

    /** Once a second for a player: ends Deep Heart (half of what the anchor took comes back), Open Sky's quicker cooldowns, the fusion and the feather flight. */
    static void playerTick(ServerPlayer p) {
        var d = p.getPersistentData();
        long now = p.level().getGameTime();
        if (d.contains(K_ANCHOR_UNTIL) && d.getLong(K_ANCHOR_UNTIL) > 0 && now >= d.getLong(K_ANCHOR_UNTIL)) {
            d.putLong(K_ANCHOR_UNTIL, 0L);
            float back = (float) (d.getDouble(K_ANCHOR_SUM) * 0.5);
            d.putDouble(K_ANCHOR_SUM, 0.0);
            if (back > 0f) p.hurt(p.damageSources().magic(), Math.min(back, p.getMaxHealth() * 0.5f));
        }
        if (d.getLong(K_SKY_UNTIL) > now) {                                                            // Open Sky: your other skills wait half as long (one extra second off every second)
            try {
                for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p).getLearnedSkills()) {
                    if (i.getSkill() instanceof SummonerSkill) continue;
                    for (int m = 0; m < i.getModes(); m++) { int cd = i.getCoolDown(m); if (cd > 0) { i.setCoolDown(cd - 1, m); } }
                }
            } catch (RuntimeException ignored) { /* a skill list that cannot be read is skipped */ }
        }
        if (d.getLong(K_FUSION_UNTIL) > 0 && now >= d.getLong(K_FUSION_UNTIL)) {
            d.putLong(K_FUSION_UNTIL, 0L);
            AttributeInstance atk = p.getAttribute(Attributes.ATTACK_DAMAGE), hp = p.getAttribute(Attributes.MAX_HEALTH);
            if (atk != null) atk.removeModifier(FUSION_ATK);
            if (hp != null) { hp.removeModifier(FUSION_HP); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
        }
        if (d.getBoolean("nusmp_feather_fly") && now >= d.getLong(K_FEATHER_UNTIL)) {
            d.putBoolean("nusmp_feather_fly", false);
            if (!p.isCreative() && !p.isSpectator() && !d.getBoolean(SummonerPassives.K_WINGS)) { p.getAbilities().mayfly = false; p.getAbilities().flying = false; p.onUpdateAbilities(); }
            d.putLong(SummonerPassives.K_WINGS_UNTIL, now + 200L);
        }
    }

    /** A kill by a Dawn follower heals the team 5 %, a pawn's kill makes it a knight (Cinder Seraph's Last Dawn, Rook's Promotion). */
    static void onKill(ServerPlayer owner, Mob killer) {
        var d = killer.getPersistentData();
        long now = killer.level().getGameTime();
        if (d.getLong(K_BIG_UNTIL) > now && d.getInt(K_BIG_KIND) == 1) for (LivingEntity a : SkillTargets.alliesAround(owner, killer.position(), 24.0)) a.heal(a.getMaxHealth() * 0.05f);
        if (d.getBoolean(K_PAWN)) d.putLong(K_KNIGHT_UNTIL, now + 600L);
    }
}

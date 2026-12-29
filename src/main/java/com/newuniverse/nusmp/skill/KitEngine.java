package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.kit.KitRules;
import com.newuniverse.nusmp.skill.kit.FollowerElement;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Eff;
import com.newuniverse.nusmp.skill.kit.KitSpec.PKind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Passive;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.damage.TensuraDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Why: the ONE place a follower-kit move or passive is carried out (docs/gacha/follower_kits.md), for the player's skill AND for the follower that owns the same skill: the same row, the same numbers, the same
 * shapes. The server decides everything; nothing here touches a client class (the effect goes out as one budgeted {@link VfxSpawn} packet to nearby players). Worst case per cast (rule 11): at most
 * {@link KitRules#MAX_HITS} damage calls, {@link KitRules#MAX_PACKETS} effect packets and {@link KitRules#MAX_ALLIES} allies; a passive pass touches at most {@link KitRules#SCAN_FOES} foes and runs once a second.
 * No entity is spawned, nothing is stored (the effects are plain status effects that expire by themselves), so there is nothing to clean up on logout, death or dimension change.
 */
public final class KitEngine {
    private KitEngine() {}

    // ---------------------------------------------------------------- mapping rows to the game
    static Holder<MobEffect> holder(Eff e) {
        return switch (e) {
            case SLOW -> MobEffects.MOVEMENT_SLOWDOWN;
            case WEAK -> MobEffects.WEAKNESS;
            case BLIND -> MobEffects.BLINDNESS;
            case GLOW -> MobEffects.GLOWING;
            case LEVITATE -> MobEffects.LEVITATION;
            case WITHER -> MobEffects.WITHER;
            case FATIGUE -> MobEffects.DIG_SLOWDOWN;
            case NAUSEA -> MobEffects.CONFUSION;
            case SPEED -> MobEffects.MOVEMENT_SPEED;
            case STRENGTH -> MobEffects.DAMAGE_BOOST;
            case HASTE -> MobEffects.DIG_SPEED;
            case RESIST -> MobEffects.DAMAGE_RESISTANCE;
            case REGEN -> MobEffects.REGENERATION;
            case JUMP -> MobEffects.JUMP;
            case FIRE_RES -> MobEffects.FIRE_RESISTANCE;
            case NIGHT -> MobEffects.NIGHT_VISION;
            case WATER -> MobEffects.WATER_BREATHING;
            case SLOW_FALL -> MobEffects.SLOW_FALLING;
            case ABSORB -> MobEffects.ABSORPTION;
            default -> null;
        };
    }

    /** The stock shape of a move (also read by the client for the classic look, {@link FollowerFx#classic}). */
    public static VfxShape shape(Active a) {
        if (a.vfx() != null && !a.vfx().isEmpty()) {
            try { return VfxShape.valueOf(a.vfx()); } catch (IllegalArgumentException ignored) { /* falls to the default of its shape */ }
        }
        return switch (a.arch()) {
            case LINE, VOLLEY -> VfxShape.THREAD_LINE;
            case CONE -> VfxShape.WIND_SLASH;
            case DASH -> VfxShape.FX_SPIRIT_OVERDRIVE;
            case NOVA -> VfxShape.FX_SPIRIT_NOVA;
            case BURST, PULL -> VfxShape.FIRE_BURST;
            case GUARD, BUFF -> VfxShape.SPIRIT_AURA;
            case HEAL -> VfxShape.WATER_RING;
            case CONTROL -> VfxShape.SEAL_CHAINS;
        };
    }

    private static SoundEvent sound(Arch arch) {
        return switch (arch) {
            case LINE, CONE -> SoundEvents.PLAYER_ATTACK_SWEEP;
            case BURST, PULL, NOVA -> SoundEvents.ANVIL_LAND;
            case DASH -> SoundEvents.PLAYER_ATTACK_KNOCKBACK;
            case GUARD -> SoundEvents.SHIELD_BLOCK;
            case HEAL -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case BUFF -> SoundEvents.ENCHANTMENT_TABLE_USE;
            case VOLLEY -> SoundEvents.ARROW_SHOOT;
            case CONTROL -> SoundEvents.BELL_BLOCK;
        };
    }

    // ---------------------------------------------------------------- targets
    static List<LivingEntity> foesNear(LivingEntity caster, Vec3 centre, double r) { return foesNear(caster, centre, r, null); }

    /**
     * Foes near a point, nearest first. A player follows the shared skill rules (SkillTargets); a mob (a follower) hits hostile creatures and the one it fights ({@code aim}: its owner may fight a golem or a
     * Tensura being the game does not count as a monster), never players or other followers.
     */
    static List<LivingEntity> foesNear(LivingEntity caster, Vec3 centre, double r, LivingEntity aim) {
        if (caster instanceof ServerPlayer p) return SkillTargets.foes(p, centre, r);
        if (!(caster.level() instanceof ServerLevel level)) return List.of();
        double rr = Math.min(KitRules.MAX_RADIUS + 12, Math.max(0.5, r));
        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(rr),
                e -> e != caster && e.isAlive() && (e == aim || e instanceof Enemy) && !(e instanceof Player) && e.distanceToSqr(centre) <= rr * rr);
        found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(centre)));
        return found.size() > 16 ? new ArrayList<>(found.subList(0, 16)) : found;
    }

    /** Foes near a point for code outside the skill package (the follower's choice of move). */
    public static List<LivingEntity> foesNearPublic(LivingEntity caster, Vec3 centre, double r) { return foesNear(caster, centre, r); }

    private static List<LivingEntity> along(LivingEntity caster, Vec3 from, Vec3 to, double width, LivingEntity aim) {
        Vec3 mid = from.add(to).scale(0.5);
        double half = from.distanceTo(to) * 0.5 + width + 1.0;
        Vec3 seg = to.subtract(from);
        double len2 = Math.max(1.0e-6, seg.lengthSqr());
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : foesNear(caster, mid, half, aim)) {
            Vec3 c = e.getBoundingBox().getCenter();
            double t = Math.max(0.0, Math.min(1.0, c.subtract(from).dot(seg) / len2));
            if (from.add(seg.scale(t)).distanceTo(c) <= width + e.getBbWidth() * 0.5) out.add(e);
        }
        return out;
    }

    /** The caster, the players and the owner's other followers near it (never more than {@link KitRules#MAX_ALLIES} others); a follower also covers its owner. */
    private static List<LivingEntity> allies(LivingEntity caster, Player owner, double r) {
        List<LivingEntity> out = new ArrayList<>();
        out.add(caster);
        if (owner != null && owner != caster && owner.isAlive() && owner.distanceToSqr(caster) <= 24 * 24) out.add(owner);
        if (r > 0 && caster.level() instanceof ServerLevel level) {
            for (Player o : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(Math.min(r, KitRules.MAX_RADIUS)), x -> x != caster && x != owner && x.isAlive() && !x.isSpectator())) {
                if (out.size() > KitRules.MAX_ALLIES) break;
                out.add(o);
            }
            java.util.UUID lord = owner != null ? owner.getUUID() : caster.getUUID();                    // the other followers of the same player are friends too
            for (var f : level.getEntitiesOfClass(com.newuniverse.nusmp.gacha.GachaFollowerEntity.class, caster.getBoundingBox().inflate(Math.min(r, KitRules.MAX_RADIUS)), x -> x != caster && x.isAlive() && lord.equals(x.owner()))) {
                if (out.size() > KitRules.MAX_ALLIES) break;
                out.add(f);
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- effects
    private static void foeEffect(LivingEntity foe, Eff e, int ticks, int amp) {
        if (e == Eff.NONE || ticks <= 0) return;
        if (e == Eff.BURN) { foe.setRemainingFireTicks(Math.max(foe.getRemainingFireTicks(), ticks)); return; }
        Holder<MobEffect> h = holder(e);
        if (h != null) foe.addEffect(new MobEffectInstance(h, ticks, Math.max(0, Math.min(3, amp)), false, true));
    }

    private static void selfEffect(LivingEntity who, Eff e, int ticks, int amp) {
        if (e == Eff.NONE || ticks <= 0) return;
        Holder<MobEffect> h = holder(e);
        if (h != null && e != Eff.BURN) who.addEffect(new MobEffectInstance(h, ticks, Math.max(0, Math.min(3, amp)), false, true));
    }

    /** Whether a creature still has what a boost gives, at least as strong and for three seconds more. */
    public static boolean has(LivingEntity who, Active a) {
        Holder<MobEffect> h = holder(a.self());
        MobEffectInstance now = h == null ? null : who.getEffect(h);
        return now != null && now.getAmplifier() >= a.selfAmp() && now.getDuration() > 60;
    }

    private static void shove(LivingEntity e, Vec3 dir, double force, double up) {
        if (force <= 0 || e == null) return;
        Vec3 d = dir.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : dir.normalize();
        e.setDeltaMovement(e.getDeltaMovement().add(d.x * force, up, d.z * force));
        e.hurtMarked = true;
    }

    private static void fx(ServerLevel level, VfxShape shape, Vec3 from, Vec3 to, int rgb, int ticks, float power) {
        try {
            VfxSpawn.send(level, shape, from, to, rgb, ticks, power);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }

    private static void fxFollowing(ServerLevel level, VfxShape shape, LivingEntity follow, int rgb, int ticks, float power) {
        try {
            VfxSpawn.sendFollowing(level, shape, follow, follow.position(), rgb, ticks, power);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }

    /** The approved effect of a move that has one: one packet. False = the move still uses its stock shape. {@code in} = who was hit (or helped). */
    private static boolean own(ServerLevel level, Active a, LivingEntity caster, LivingEntity aim, Vec3 look, Vec3 point, double range, List<? extends LivingEntity> in, float power) {
        FollowerFx.Move m = FollowerFx.of(a.id());
        if (m == null) return false;
        Vec3 spot = aim == null ? point : new Vec3(point.x, aim.getY(), point.z);
        try {
            VfxSpawn.send(level, FollowerFx.payload(m, caster, look, spot, range, in, power));
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
        return true;
    }

    /** True when a Volley has a foe in sight (checked before the price is paid). */
    static boolean hasTarget(Active a, ServerPlayer p, boolean mastered) {
        return foesNear(p, p.position(), KitRules.range(a, mastered)).stream().anyMatch(p::hasLineOfSight);
    }

    // ---------------------------------------------------------------- a cast
    /**
     * Carries out one active. {@code caster} is the player or the follower; {@code owner} the player a follower walks with (null for a player); {@code aim} the target a follower fights (null for a player: it aims
     * where it looks). {@code base} is the damage the move scales from, {@code rankMult} the row's rank multiplier. Returns false when nothing could happen (the caller then takes no price and sets no cooldown).
     */
    public static boolean cast(Active a, LivingEntity caster, Player owner, LivingEntity aim, double base, double rankMult, double masteryFrac, ManasSkillInstance inst, boolean mastered, int rgb) {
        if (!(caster.level() instanceof ServerLevel level) || !caster.isAlive()) return false;
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        double range = KitRules.range(a, mastered), radius = KitRules.radius(a, mastered);
        double dmg = KitRules.damage(a, base, NUConfig.KIT_DAMAGE_SCALE.get(), rankMult, mastered);
        Vec3 eye = caster.getEyePosition();
        Vec3 look = aim != null ? aim.getBoundingBox().getCenter().subtract(eye) : caster.getViewVector(1.0F);
        look = look.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : look.normalize();
        Vec3 point = aim != null ? clip(eye, aim.getBoundingBox().getCenter(), range) : player != null ? DMUtil.lookPoint(player, range) : eye.add(look.scale(range));
        Vec3 hand = eye.add(look.scale(0.6)).add(0, -0.3, 0);
        Vec3 pos = caster.position();
        int rgbc = rgb | 0xFF000000;
        boolean did = true;
        int boost = NUConfig.FOLLOWER_LONG_BUFFS.get() ? KitRules.buffTicks(a, rankMult) : a.selfTicks();

        switch (a.arch()) {
            case LINE -> {
                Vec3 to = hand.add(look.scale(range));
                List<LivingEntity> in = along(caster, hand, to, Math.max(0.6, radius), aim);
                hurtDir(a, caster, in, dmg, masteryFrac, inst, look);
                if (!own(level, a, caster, aim, look, point, range, in, 1.0f)) fx(level, shape(a), hand, to, rgbc, 14, 1.0f);
            }
            case CONE -> {
                List<LivingEntity> in = new ArrayList<>();
                for (LivingEntity e : foesNear(caster, pos, range, aim)) {
                    Vec3 d = e.getBoundingBox().getCenter().subtract(eye);
                    double len = d.length();
                    if (len < 0.01 || d.scale(1.0 / len).dot(look) >= 0.5) in.add(e);
                }
                hurtDir(a, caster, in, dmg, masteryFrac, inst, look);
                if (!own(level, a, caster, aim, look, point, range, in, 1.0f)) fx(level, shape(a), hand, hand.add(look.scale(range)), rgbc, 12, 1.0f);
            }
            case BURST, PULL -> {
                List<LivingEntity> in = foesNear(caster, point, radius, aim);
                hurtAll(a, caster, in, dmg, masteryFrac, inst, null, point, a.arch() == Arch.PULL);
                if (!own(level, a, caster, aim, look, point, range, in, (float) Math.max(1.5, radius))) fx(level, shape(a), point, point, rgbc, 30, (float) Math.max(1.5, radius));
            }
            case NOVA -> {
                List<LivingEntity> in = foesNear(caster, pos, radius, aim);
                hurtAll(a, caster, in, dmg, masteryFrac, inst, null, pos, false);
                if (!own(level, a, caster, aim, look, point, range, in, (float) Math.max(1.5, radius))) fx(level, shape(a), pos, pos, rgbc, 24, (float) Math.max(1.5, radius));
            }
            case DASH -> {
                Vec3 flat = new Vec3(look.x, Math.max(-0.2, Math.min(0.3, look.y)), look.z).normalize();
                Vec3 from = pos.add(0, 1.0, 0), to = from.add(flat.scale(range));
                List<LivingEntity> in = along(caster, from, to, Math.max(1.2, radius), aim);
                hurtDir(a, caster, in, dmg, masteryFrac, inst, flat);
                caster.setDeltaMovement(flat.scale(mastered ? 2.0 : 1.6).add(0, 0.15, 0));
                caster.hurtMarked = true;
                caster.resetFallDistance();
                caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
                if (!own(level, a, caster, aim, look, point, range, in, 1.0f)) fx(level, shape(a), from, to, rgbc, 14, 1.0f);
            }
            case GUARD -> {
                float ab = KitRules.absorb(a, rankMult);
                List<LivingEntity> warded = allies(caster, owner, a.range() > a.radius() ? range : 0);      // a guard that reaches farther than it pushes covers the friends within its range
                for (LivingEntity w : warded) {
                    ward(w, ab);
                    selfEffect(w, a.self(), boost, a.selfAmp());
                }
                int n = 0;
                for (LivingEntity foe : foesNear(caster, pos, Math.max(2.5, radius), aim)) {
                    if (n++ >= KitRules.MAX_HITS) break;
                    shove(foe, foe.position().subtract(pos), Math.max(0.5, a.knock()), 0.15);
                }
                if (!own(level, a, caster, aim, look, point, range, warded, (float) Math.max(2.0, radius))) fxFollowing(level, shape(a), caster, rgbc, 40, (float) Math.max(2.0, radius));
            }
            case HEAL -> {
                double share = KitRules.healShare(a, rankMult);
                for (LivingEntity w : allies(caster, owner, radius)) {
                    w.heal((float) (w.getMaxHealth() * share));
                    selfEffect(w, a.self(), boost, a.selfAmp());
                }
                if (!own(level, a, caster, aim, look, point, range, allies(caster, owner, radius), (float) Math.max(2.0, radius))) fxFollowing(level, shape(a), caster, rgbc, 30, (float) Math.max(2.0, radius));
            }
            case BUFF -> {
                for (LivingEntity w : allies(caster, owner, radius)) selfEffect(w, a.self(), boost, a.selfAmp());
                if (!own(level, a, caster, aim, look, point, range, allies(caster, owner, radius), 1.0f)) fxFollowing(level, shape(a), caster, rgbc, 40, 1.0f);
            }
            case CONTROL -> {
                Vec3 centre = a.range() <= 2.0 ? pos : point;
                int n = 0;
                List<LivingEntity> in = foesNear(caster, centre, radius, aim);
                for (LivingEntity foe : in) {
                    if (n++ >= KitRules.MAX_HITS) break;
                    foeEffect(foe, a.eff(), a.effTicks(), a.effAmp());
                    if (dmg > 0) deal(a, caster, foe, dmg, masteryFrac, inst);
                    shove(foe, foe.position().subtract(centre), a.knock(), 0.1);
                }
                selfEffect(caster, a.self(), boost, a.selfAmp());
                if (!own(level, a, caster, aim, look, point, range, in, (float) Math.max(1.5, radius))) fx(level, shape(a), centre, centre, rgbc, 30, (float) Math.max(1.5, radius));
            }
            case VOLLEY -> {
                List<LivingEntity> in = new ArrayList<>();
                boolean stock = FollowerFx.of(a.id()) == null;
                int sent = 0, cap = Math.min(KitRules.hits(a), KitRules.MAX_PACKETS - 1);
                for (LivingEntity foe : foesNear(caster, pos, range, aim)) {
                    if (sent >= cap) break;
                    if (!caster.hasLineOfSight(foe)) continue;
                    deal(a, caster, foe, dmg, masteryFrac, inst);
                    foeEffect(foe, a.eff(), a.effTicks(), a.effAmp());
                    shove(foe, foe.position().subtract(pos), a.knock(), 0.05);
                    in.add(foe);
                    if (stock) fx(level, shape(a), hand, foe.getBoundingBox().getCenter(), rgbc, 10, 1.0f);
                    sent++;
                }
                did = sent > 0;
                if (did && !stock) own(level, a, caster, aim, look, point, range, in, 1.0f);
            }
        }
        if (did) {
            if (a.arch() != Arch.GUARD && a.arch() != Arch.HEAL && a.arch() != Arch.BUFF && a.arch() != Arch.CONTROL) selfEffect(caster, a.self(), boost, a.selfAmp());
            if (!com.newuniverse.nusmp.gacha.FollowerSounds.play(level, caster.position(), a.id(), 1.6F)) SkillFx.sound(level, caster.position(), sound(a.arch()), 1.0F, 0.9F);
            if (a.id().equals("wtree_the_tree_still_stands")) com.newuniverse.nusmp.gacha.FollowerTree.grow(level, caster, Math.max(200, a.selfTicks()));
        }
        return did;
    }

    private static Vec3 clip(Vec3 from, Vec3 to, double range) {
        Vec3 d = to.subtract(from);
        return d.length() <= range ? to : from.add(d.normalize().scale(range));
    }

    /** Damage, status and knock on every foe of a list (at most the move's hits), pushed along {@code dir} or away from / towards {@code centre}. */
    private static void hurtDir(Active a, LivingEntity caster, List<LivingEntity> foes, double dmg, double masteryFrac, ManasSkillInstance inst, Vec3 dir) {
        int n = 0, cap = KitRules.hits(a);
        for (LivingEntity foe : foes) {
            if (n++ >= cap) break;
            deal(a, caster, foe, dmg, masteryFrac, inst);
            foeEffect(foe, a.eff(), a.effTicks(), a.effAmp());
            shove(foe, dir == null ? foe.position().subtract(caster.position()) : dir, a.knock(), a.knock() > 0 ? 0.25 : 0.0);
        }
    }

    private static void hurtAll(Active a, LivingEntity caster, List<LivingEntity> foes, double dmg, double masteryFrac, ManasSkillInstance inst, Vec3 unusedDir, Vec3 centre, boolean pull) {
        int n = 0, cap = KitRules.hits(a);
        for (LivingEntity foe : foes) {
            if (n++ >= cap) break;
            deal(a, caster, foe, dmg, masteryFrac, inst);
            foeEffect(foe, a.eff(), a.effTicks(), a.effAmp());
            Vec3 away = foe.position().subtract(centre);
            shove(foe, pull ? away.scale(-1) : away, pull ? Math.max(0.5, a.knock()) : a.knock(), a.knock() > 0 ? 0.25 : 0.0);
        }
    }

    private static void deal(Active a, LivingEntity caster, LivingEntity foe, double dmg, double masteryFrac, ManasSkillInstance inst) {
        if (!(dmg > 0)) return;
        var type = elemental(FollowerElement.ofMove(a.id()));
        if (caster instanceof ServerPlayer p) {
            if (type == null) SkillDamage.hit(p, foe, dmg, masteryFrac, SkillDamage.Kind.MAGIC, inst);
            else SkillDamage.hit(p, foe, dmg, masteryFrac, type, inst);
        } else {
            foe.invulnerableTime = 0;      // a move lands in full right after another hit (the game would swallow it), and does not swallow the owner's next one
            foe.hurt(type == null ? caster.damageSources().mobAttack(caster) : TensuraDamageTypes.getEntityDamageSource(caster.level(), type, caster), (float) dmg);
            foe.invulnerableTime = 0;
        }
    }

    /** Tensura's damage type of an element, or null for plain magic (and for everything while SERVER {@code followerElements} is off). */
    private static net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> elemental(FollowerElement e) {
        if (!com.newuniverse.nusmp.NUConfig.FOLLOWER_ELEMENTS.get()) return null;
        return switch (e) {
            case MAGIC -> null;
            case FIRE -> TensuraDamageTypes.FIRE_ELEMENTAL;
            case ICE -> TensuraDamageTypes.ICE_ELEMENTAL;
            case WIND -> TensuraDamageTypes.WIND_ELEMENTAL;
            case EARTH -> TensuraDamageTypes.EARTH_ELEMENTAL;
            case LIGHTNING -> TensuraDamageTypes.LIGHTNING_ELEMENTAL;
            case LIGHT -> TensuraDamageTypes.LIGHT_ELEMENTAL;
            case DARKNESS -> TensuraDamageTypes.DARKNESS_ELEMENTAL;
            case SPACE -> TensuraDamageTypes.SPACE_ELEMENTAL;
            case GRAVITY -> TensuraDamageTypes.GRAVITY_ELEMENTAL;
            case BLOOD -> TensuraDamageTypes.BLOOD_RAY;
            case WATER -> TensuraDamageTypes.WATER_ELEMENTAL;
        };
    }

    /** The source of a mage's or archer's plain shot: its card's element. */
    public static net.minecraft.world.damagesource.DamageSource shot(LivingEntity caster, String card) {
        var type = elemental(FollowerElement.of(card));
        return type == null ? caster.damageSources().mobAttack(caster) : TensuraDamageTypes.getEntityDamageSource(caster.level(), type, caster);
    }

    // ---------------------------------------------------------------- passives
    private static final ResourceLocation WARD = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "follower_ward");

    /** Gives at least {@code points} of absorption. The most a creature may hold is an attribute that starts at 0, so room is made first; without it no heart ever appeared. */
    public static void ward(LivingEntity who, float points) {
        if (who.getAbsorptionAmount() >= points) return;
        var room = who.getAttribute(Attributes.MAX_ABSORPTION);
        if (room != null && room.getValue() < points) {
            var mine = room.getModifier(WARD);
            room.addOrUpdateTransientModifier(new AttributeModifier(WARD, points - room.getValue() + (mine == null ? 0 : mine.amount()), AttributeModifier.Operation.ADD_VALUE));
        }
        who.setAbsorptionAmount(points);
    }

    /**
     * One pass of a row's passives on {@code who} (a player under its toggle, or a follower that holds the skill): plain status effects a little longer than the period, absorption plates that re-form every fifth pass,
     * auras on at most {@link KitRules#SCAN_FOES} foes and on nearby allies. Call it once every {@link KitRules#PASSIVE_PERIOD} ticks. Cost: one entity query only when the row has an aura.
     */
    public static void passives(LivingEntity who, Player owner, Row row, boolean mastered) {
        if (row.passives().isEmpty() || !who.isAlive() || !(who.level() instanceof ServerLevel)) return;
        double auraR = 0;
        boolean ally = false;
        for (Passive p : row.passives()) {
            if (p.aura()) auraR = Math.max(auraR, p.radius());
            if (p.kind() == PKind.AURA_ALLY_REGEN) ally = true;
            int amp = KitRules.amp(p, mastered);
            int t = KitRules.PASSIVE_TICKS;
            switch (p.kind()) {
                case REGENERATE -> who.addEffect(new MobEffectInstance(MobEffects.REGENERATION, t, amp, true, false));
                case RESISTANCE -> who.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, t, amp, true, false));
                case SWIFTNESS -> who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, t, amp, true, false));
                case MIGHT -> who.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, t, amp, true, false));
                case QUICKHANDS -> who.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, t, amp, true, false));
                case LEAPING -> who.addEffect(new MobEffectInstance(MobEffects.JUMP, t, amp, true, false));
                case NIGHT_SIGHT -> who.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
                case GILLS -> who.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, t, 0, true, false));
                case FIREPROOF -> who.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, t, 0, true, false));
                case FEATHER -> who.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, t, 0, true, false));
                case PLATING -> { if ((who.tickCount / KitRules.PASSIVE_PERIOD) % 5 == 0) ward(who, 2.0f * (amp + 1)); }
                default -> { /* the auras are applied below, in one pass over the nearby foes */ }
            }
        }
        if (auraR <= 0 && !ally) return;
        Vec3 at = who.position();
        int touched = 0;
        if (auraR > 0) {
            for (LivingEntity foe : foesNear(who, at, auraR)) {
                if (touched++ >= KitRules.SCAN_FOES) break;
                double d2 = foe.distanceToSqr(at);
                for (Passive p : row.passives()) {
                    if (!p.aura() || p.kind() == PKind.AURA_ALLY_REGEN || d2 > p.radius() * p.radius()) continue;
                    int amp = KitRules.amp(p, mastered);
                    switch (p.kind()) {
                        case AURA_SLOW -> foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, amp, true, false));
                        case AURA_WEAK -> foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, amp, true, false));
                        case AURA_BURN -> foe.setRemainingFireTicks(Math.max(foe.getRemainingFireTicks(), 40));
                        case AURA_GLOW -> foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
                        case AURA_BLIND -> foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, true, false));
                        case AURA_WITHER -> foe.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0, true, false));
                        default -> { }
                    }
                }
            }
        }
        if (ally) {
            for (Passive p : row.passives()) {
                if (p.kind() != PKind.AURA_ALLY_REGEN) continue;
                for (LivingEntity w : allies(who, owner, p.radius())) w.addEffect(new MobEffectInstance(MobEffects.REGENERATION, KitRules.PASSIVE_TICKS, KitRules.amp(p, mastered), true, false));
            }
        }
    }
}

package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.boss.rules.BossIdentity;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.BlackCatArtSkill;
import com.newuniverse.nusmp.skill.BlackCatSkills;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the six race skills of the Black Cat line (owner's numbers, all in {@link BlackCatConfig}), decided on the server. Cost: a few numbers per player on the line and one distance a tick; one effect
 * packet a second while charges are held or the domain is up; a roar or a prowl looks once at the foes around (at most {@link #CAP} touched), the domain once a second at most {@link #SIGHT} sight checks.
 */
public final class BlackCatArts {
    private BlackCatArts() {}

    private static final int VIOLET = 0xFF9650EB, CAP = 24, SIGHT = 8;

    private static final class State {
        int marks, charges;
        boolean storm;
        long reflexAt, prowlUntil, markedAt, chargeUntil;
        UUID marked;
        double x, z, run;
    }

    /** Only players on the line have an entry (looked up every 2 s). */
    private static final Map<UUID, State> STATES = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(BlackCatArts::tick);
        bus.addListener(BlackCatArts::target);
        bus.addListener((LivingDeathEvent e) -> { if (!e.isCanceled() && e.getEntity() instanceof ServerPlayer p) STATES.remove(p.getUUID()); });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> STATES.remove(e.getEntity().getUUID()));
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> STATES.remove(e.getEntity().getUUID()));
    }

    /** The rank while the race skills are on, else 0. */
    static int rank(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        return c.enabled && c.raceSkills ? BlackCat.rankOf(p) : 0;
    }

    /** Has the player's rank this skill, and is its own game rule (animeMultiverseUse...) on? */
    private static boolean has(ServerPlayer p, DeferredHolder<ManasSkill, BlackCatArtSkill> skill) {
        int rank = rank(p);
        return rank > 0 && BlackCatSkills.ARTS.stream().anyMatch(a -> a.skill() == skill && rank >= a.rank()) && NUGameRules.skillOn(p.level(), skill.getId());
    }

    /** The race skills a rank has in the skill menu. */
    static List<ManasSkill> skills(int rank) {
        BlackCatConfig c = BlackCatConfig.get();
        List<ManasSkill> out = new ArrayList<>();
        if (c.enabled && c.raceSkills) for (BlackCatSkills.Art a : BlackCatSkills.ARTS) if (rank >= a.rank() && (c.traits || !a.trait())) out.add(a.skill().get());
        return out;
    }

    static void forget(ServerPlayer p) { STATES.remove(p.getUUID()); }

    private static State state(ServerPlayer p) { return STATES.computeIfAbsent(p.getUUID(), k -> new State()); }

    /** Between two recordings: no charge is left from the one before. */
    static void calm(ServerPlayer p) { State s = STATES.get(p.getUUID()); if (s != null) { s.charges = 0; s.run = 0; } }

    /** Admin: both waits over, Cat Reflex ready, charges full. */
    static void ready(ServerPlayer p) {
        int rank = rank(p);
        if (rank == 0) return;
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills != null) for (var s : List.of(BlackCatSkills.SHADOW_PROWL, BlackCatSkills.CELESTIAL_ROAR)) skills.getSkill(s.getId()).ifPresent(i -> { i.setCoolDown(0, 0); i.markDirty(); });
        State s = state(p);
        s.reflexAt = 0;
        if (rank >= 4) { s.charges = Math.min(9, BlackCatConfig.get().stormChargeMax); s.chargeUntil = p.level().getGameTime() + BlackCatConfig.get().stormChargeSeconds * 20L; }
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.tickCount % 40 == 0) { if (rank(p) == 0) STATES.remove(p.getUUID()); else state(p).storm = has(p, BlackCatSkills.STORM_CHARGE); }
        State s = STATES.get(p.getUUID());
        if (s == null || !s.storm) return;
        BlackCatConfig c = BlackCatConfig.get();
        long now = p.level().getGameTime();
        double ran = Math.hypot(p.getX() - s.x, p.getZ() - s.z);
        s.x = p.getX();
        s.z = p.getZ();
        if (p.isSprinting() && ran > 0.05 && ran < 2) {                 // a teleport is not a run
            s.run += ran;
            if (s.charges > 0) s.chargeUntil = now + c.stormChargeSeconds * 20L;
            if (s.run >= Math.max(1, c.stormChargeBlocks)) {
                s.run = 0;
                if (s.charges < Math.min(9, c.stormChargeMax)) {
                    s.charges++;
                    s.chargeUntil = now + c.stormChargeSeconds * 20L;
                    sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 0.7F + 0.25F * s.charges);
                    if (!prowling(p)) showCharges(p, s);
                }
            }
        }
        if (s.charges == 0) return;
        if (now >= s.chargeUntil) s.charges = 0;
        else if (p.tickCount % 20 == 0 && !prowling(p)) showCharges(p, s);
    }
    /** Longer than the second to the next one: the end of it is the fading. */
    private static void showCharges(ServerPlayer p, State s) { VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.CAT_STORM_CHARGE, p, p.position(), VIOLET, 34, s.charges); }

    /** What a dodge looks and sounds like, without its rules (also {@code /blackcat reflex}). */
    static void reflexLook(ServerPlayer p, net.minecraft.world.phys.Vec3 foe) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_REFLEX.ordinal(), p.position(), foe, VIOLET, 25, 1.0F, p.getId(), p.getRandom().nextLong()));
        sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.7F);
    }

    /** Cat Reflex: true when the hit misses. Only blows of somebody, never the void or a command. */
    static boolean dodge(ServerPlayer p, DamageSource source, float amount) {
        if (amount <= 0 || source.getEntity() == null || source.getEntity() == p || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || p.invulnerableTime > 10) return false;
        BlackCatConfig c = BlackCatConfig.get();
        State s = STATES.get(p.getUUID());
        if (s == null) return false;
        long now = p.level().getGameTime();
        if (!BlackCatRules.ready(now, s.reflexAt, c.reflexWaitSeconds * 20L) || p.getRandom().nextDouble() >= c.reflexChance || !has(p, BlackCatSkills.CAT_REFLEX)) return false;
        s.reflexAt = now;
        reflexLook(p, source.getEntity().position());
        NusmpEvents.fire(p, "blackcat.reflex");
        return true;
    }

    /** A melee hit: Shadow Prowl's opening blow and Predator Mark. */
    static float strike(ServerPlayer p, LivingEntity t, float amount) {
        if (rank(p) < 2 || t.invulnerableTime > 10) return amount;          // a hit that does nothing uses nothing up
        BlackCatConfig c = BlackCatConfig.get();
        State s = state(p);
        long now = p.level().getGameTime();
        boolean same = t.getUUID().equals(s.marked);
        if (now == s.markedAt && !same) return amount;                   // a sweep touches others in the same tick: they are not the prey
        if (s.prowlUntil > now) {
            amount *= (float) (1 + c.prowlHit);
            reveal(p, s, now);
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_SHADOW_PROWL.ordinal(), t.position(), p.position(), VIOLET, 18, 0, t.getId(), p.getId()));      // power 0 = the first blow
            NusmpEvents.fire(p, "blackcat.prowl_hit");
        }
        boolean lost = s.marks > 0 && !same;
        s.marks = BlackCatRules.marks(s.marks, same, now - s.markedAt, c.markSeconds * 20L);
        s.marked = t.getUUID();
        s.markedAt = now;
        int stacks = Math.min(s.marks, c.markMax);
        if (stacks > 0 && has(p, BlackCatSkills.PREDATORS_MARK)) {
            amount *= (float) (1 + stacks * c.markPerHit);
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_PREDATOR_MARK.ordinal(), t.position(), t.position(), VIOLET, c.markSeconds * 20 + 14, Math.min(5, stacks) + Math.min(0.95F, t.getBbHeight() / 10), t.getId(), p.getId()));   // whole part = pieces, rest = a tenth of its height; it stays as long as the mark, then 14 ticks of ash
            if (s.marks == c.markMax) NusmpEvents.fire(p, "blackcat.mark");
        } else if (lost && has(p, BlackCatSkills.PREDATORS_MARK)) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_PREDATOR_MARK.ordinal(), t.position(), t.position(), VIOLET, 1, 0, t.getId(), p.getId()));      // power 0 = the last prey is free
        return amount;
    }

    /** Storm Charge: the damage of the held charges, let go by the hit {@link #strike} just counted; added after everything that multiplies. */
    static float discharge(ServerPlayer p, LivingEntity t) {
        State s = STATES.get(p.getUUID());
        if (s == null || s.charges == 0 || !t.getUUID().equals(s.marked) || s.markedAt != p.level().getGameTime() || t.invulnerableTime > 10 || !has(p, BlackCatSkills.STORM_CHARGE)) return 0;
        float damage = (float) (s.charges * BlackCatConfig.get().stormChargeDamage);
        if (s.charges >= BlackCatConfig.get().stormChargeMax) NusmpEvents.fire(p, "blackcat.charge");
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_STORM_CHARGE.ordinal(), p.position(), t.getBoundingBox().getCenter(), VIOLET, 16, -s.charges, p.getId(), t.getId()));      // below 0 = let go
        s.charges = 0;
        BlackCatAwakening.pounce(p, p.position().add(0, 1, 0), t, 1.6F);
        sound(p, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4F, 1.7F);
        return damage;
    }

    private static boolean start(ServerPlayer p, ManasSkillInstance i, int rank) {
        if (rank(p) < rank) return false;
        if (!i.onCoolDown(0)) return true;
        BlackCatAwakening.fail(p, "cooldown", "Not ready yet.");
        return false;
    }

    /** Shadow Prowl. */
    public static void prowl(ServerPlayer p, ManasSkillInstance i) {
        if (!start(p, i, 2)) return;
        BlackCatConfig c = BlackCatConfig.get();
        int ticks = c.prowlSeconds * 20;
        state(p).prowlUntil = p.level().getGameTime() + ticks;
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false, true));
        List<Mob> hunters = p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24), m -> m.getTarget() == p && !BossIdentity.isBoss(m));
        for (Mob m : hunters.subList(0, Math.min(CAP, hunters.size()))) { m.setTarget(null); m.getNavigation().stop(); }
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_SHADOW_PROWL.ordinal(), p.position(), p.position().add(Vec3.directionFromRotation(0, p.getYRot())), VIOLET, 24, c.prowlSeconds, p.getId(), p.getRandom().nextLong()));
        sound(p, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.7F, 0.6F);
        BlackCatArtSkill.rest(i, c.prowlWaitSeconds);
    }

    /** True during Shadow Prowl: no effect or automatic strike may give the player away. */
    static boolean prowling(ServerPlayer p) {
        State s = STATES.get(p.getUUID());
        return s != null && s.prowlUntil > p.level().getGameTime();
    }

    private static void reveal(ServerPlayer p, State s, long now) {
        MobEffectInstance own = p.getEffect(MobEffects.INVISIBILITY);
        if (own != null && own.getDuration() <= s.prowlUntil - now + 1) p.removeEffect(MobEffects.INVISIBILITY);   // a longer potion stays
        s.prowlUntil = 0;
    }

    private static void target(LivingChangeTargetEvent e) {
        if (!(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p)) return;
        State s = STATES.get(p.getUUID());
        if (s != null && s.prowlUntil > p.level().getGameTime() && !BossIdentity.isBoss(e.getEntity())) e.setNewAboutToBeSetTarget(null);
    }

    /** Celestial Roar. */
    public static void roar(ServerPlayer p, ManasSkillInstance i) {
        if (!start(p, i, 5)) return;
        BlackCatConfig c = BlackCatConfig.get();
        float power = (float) (Math.clamp(c.roarRange, 1, 24) / 8);
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_CELESTIAL_ROAR.ordinal(), p.position(), p.position().add(Vec3.directionFromRotation(0, p.getYRot())), VIOLET, 38, power, -1, p.getId()));
        for (LivingEntity t : foes(p, c.roarRange, CAP)) {
            boolean held = t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, c.roarSeconds * 20, 1), p);
            held |= t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, c.roarSeconds * 20, 0), p);
            if (held) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_CELESTIAL_ROAR.ordinal(), t.position(), p.position(), VIOLET, c.roarSeconds * 20 + 8, -power, t.getId(), p.getId()));      // the chain lasts as long as the weight, then fades
        }
        sound(p, SoundEvents.RAVAGER_ROAR, 1.2F, 0.75F);
        NusmpEvents.fire(p, "blackcat.roar");
        BlackCatArtSkill.rest(i, c.roarWaitSeconds);
    }

    /** Thunder Domain, once a second from the awakening. */
    static void domain(ServerPlayer p) {
        if (!has(p, BlackCatSkills.SOVEREIGNS_DOMAIN)) return;
        BlackCatConfig c = BlackCatConfig.get();
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.CAT_SOVEREIGN_DOMAIN, p, p.position(), VIOLET, 24, (float) (Math.min(24, c.domainRange) / 10));
        for (LivingEntity t : foes(p, c.domainRange, SIGHT)) {
            if (!p.hasLineOfSight(t)) continue;
            int shield = t.invulnerableTime;                             // the strike neither waits for the player's own blows nor blocks the next one
            t.invulnerableTime = 0;
            t.hurt(p.damageSources().indirectMagic(p, p), (float) c.domainDamage);
            t.invulnerableTime = shield;
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_SOVEREIGN_STRIKE.ordinal(), t.position(), p.position(), VIOLET, 20, 1.0F, t.getId(), p.getRandom().nextLong()));      // the foe's id tells its size
            NusmpEvents.fire(p, "blackcat.domain");
            p.level().playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.35F, 1.5F);
            return;
        }
    }

    /** Foes around, nearest first. */
    private static List<LivingEntity> foes(ServerPlayer p, double range, int most) {
        double r = Math.min(24, range);
        return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r), t -> BlackCatAwakening.foe(p, t) && t.distanceToSqr(p) <= r * r)
                .stream().sorted(Comparator.comparingDouble(t -> t.distanceToSqr(p))).limit(most).toList();
    }

    private static void sound(ServerPlayer p, SoundEvent s, float volume, float pitch) { p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, volume, pitch); }
}

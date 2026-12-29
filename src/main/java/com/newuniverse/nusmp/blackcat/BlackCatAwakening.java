package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.skill.BlackCatSkills;
import com.newuniverse.nusmp.skill.BlackThunderSkill;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the rules of Black Thunder, decided on the server; every number is in {@link BlackCatConfig}. Close range only: the dash, the claw and a jump to one neighbour, never a bolt.
 * Cost: per awakened player one aura write and one effect packet a second; a hit looks at mobs within 3 blocks, a dash once along at most 8 blocks.
 */
public final class BlackCatAwakening {
    private BlackCatAwakening() {}

    private static final ResourceLocation SPEED = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "black_thunder_speed");
    private static final int VIOLET = 0xFF9650EB;

    /** Awakened players and the game time it ends. */
    private static final Map<UUID, Long> UNTIL = new HashMap<>();
    /** Targets a Thunder Fang stopped from healing. */
    private static final Map<UUID, Long> NO_HEAL = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(BlackCatAwakening::tick);
        bus.addListener((LivingHealEvent e) -> {
            Long until = NO_HEAL.get(e.getEntity().getUUID());
            if (until == null) return;
            if (e.getEntity().level().getGameTime() < until) e.setCanceled(true); else NO_HEAL.remove(e.getEntity().getUUID());
        });
        bus.addListener((LivingDeathEvent e) -> {
            NO_HEAL.remove(e.getEntity().getUUID());
            if (!e.isCanceled() && e.getEntity() instanceof ServerPlayer p) end(p, false);
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) end(p, false); });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) end(p, false); });
    }

    static boolean active(ServerPlayer p) { return UNTIL.containsKey(p.getUUID()); }

    private static ManasSkillInstance skill(ServerPlayer p) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        return skills == null ? null : skills.getSkill(BlackCatSkills.BLACK_THUNDER.getId()).orElse(null);
    }

    /** 7.57.0: does this player's own rank bring this Black Cat skill? */
    public static boolean brings(ServerPlayer p, net.minecraft.resources.ResourceLocation id) {
        int rank = BlackCat.rankOf(p);
        if (BlackCatSkills.BLACK_THUNDER.getId().equals(id)) return BlackCatRules.step(rank) == 3;
        return BlackCatSkills.ARTS.stream().anyMatch(a -> a.skill().getId().equals(id) && rank >= a.rank());
    }

    /** The skills follow the race: each rank has its own and those before it, everyone else none. */
    static void reconcile(ServerPlayer p) {
        try {
            Skills skills = SkillAPI.getSkillsFrom(p);
            if (skills == null) return;
            BlackCatConfig c = BlackCatConfig.get();
            int rank = BlackCat.rankOf(p);
            List<io.github.manasmods.manascore.skill.api.ManasSkill> arts = BlackCatArts.skills(rank);
            for (BlackCatSkills.Art a : BlackCatSkills.ARTS) {
                var art = a.skill();
                boolean wanted = arts.contains(art.get());
                if (wanted == skills.getSkill(art.getId()).isPresent()) continue;
                if (wanted) skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(art.get()), Component.translatableWithFallback("anime_multiverse.black_cat.skill.learned", "New race skill: %s. Read about it in the skill menu.", art.get().getName()));
                else skills.forgetSkill(art.getId());
            }
            boolean want = c.enabled && c.awakening && BlackCatRules.step(rank) == 3;
            boolean has = skills.getSkill(BlackCatSkills.BLACK_THUNDER.getId()).isPresent();
            if (want == has) return;
            if (want) skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(BlackCatSkills.BLACK_THUNDER.get()), Component.translatableWithFallback("anime_multiverse.black_cat.awakening.learned", "The black thunder answers you."));
            else { end(p, false); skills.forgetSkill(BlackCatSkills.BLACK_THUNDER.getId()); }
        } catch (RuntimeException | LinkageError e) {
            com.mojang.logging.LogUtils.getLogger().warn("Black Cat: skills not updated ({})", e.toString());
        }
    }

    /** Admin: all three modes ready again. */
    static void ready(ServerPlayer p) {
        ManasSkillInstance i = skill(p);
        if (i == null) return;
        for (int mode = 0; mode < 3; mode++) i.setCoolDown(0, mode);
        i.markDirty();
    }

    public static void press(ServerPlayer p, ManasSkillInstance instance, int mode) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.enabled || !c.awakening || BlackCat.stepOf(p) != 3) return;
        if (mode == 0 && active(p)) { end(p, true); return; }
        if (instance.onCoolDown(mode)) { fail(p, "cooldown", "Not ready yet."); return; }
        if (mode == 0) start(p);
        else if (!active(p)) fail(p, "need", "Awaken the black thunder first.");
        else if (mode == 1) step(p, instance, c);
        else fang(p, instance, c);
    }

    static void fail(ServerPlayer p, String key, String text) {
        p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.black_cat.awakening." + key, text), true);
    }

    private static void start(ServerPlayer p) {
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.awaken");
        BlackCatConfig c = BlackCatConfig.get();
        UNTIL.put(p.getUUID(), p.level().getGameTime() + seconds(p, c) * 20L);
        AttributeInstance speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED, c.awakeningSpeed, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        arcs(p);
        if (c.awakeningCustomLook) VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.BLACK_THUNDER_BURST, p, p.position().add(Vec3.directionFromRotation(0, p.getYRot())), VIOLET, 80, 1.0F);
        sound(p, 1.4F);
    }

    private static int seconds(ServerPlayer p, BlackCatConfig c) { return BlackCat.rankOf(p) == BlackCatRules.RANKS ? c.sovereignAwakeningSeconds : c.awakeningSeconds; }

    /** Ends it (if on), starts the wait, and heals when it ran its course. */
    static void end(ServerPlayer p, boolean heal) {
        if (UNTIL.remove(p.getUUID()) == null) return;
        AttributeInstance speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED);
        ManasSkillInstance i = skill(p);
        if (i != null) BlackThunderSkill.rest(i, 0, BlackCatConfig.get().awakeningWaitSeconds * 20);
        if (heal && p.isAlive()) p.heal((float) BlackCatConfig.get().awakeningEndHeal);
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.tickCount % 40 == 0) reconcile(p);
        Long until = UNTIL.get(p.getUUID());
        if (until == null) return;
        BlackCatConfig c = BlackCatConfig.get();
        long left = until - p.level().getGameTime();
        if (left <= 0) { end(p, true); return; }
        if (left % 20 != 0) return;
        var ex = TensuraStorages.getExistenceFrom(p);
        double cost = EnergyHelper.getMaxAura(p) * c.awakeningAuraPerSecond;
        if (ex != null && !p.isCreative()) {
            if (ex.getAura() < cost) { end(p, true); return; }
            ex.setAura(ex.getAura() - cost);
            ex.markDirty();
        }
        long ran = seconds(p, c) * 20L - left;
        if (c.awakeningHpEverySeconds > 0 && !p.isCreative() && ran > 0 && ran % (c.awakeningHpEverySeconds * 20L) == 0)
            p.setHealth((float) Math.max(Math.min(2, p.getHealth()), p.getHealth() - c.awakeningHpCost));
        if (BlackCatArts.prowling(p)) return;
        arcs(p);
        BlackCatArts.domain(p);
    }

    static boolean foe(ServerPlayer p, LivingEntity t) {
        if (t == p || !t.isAlive() || t.isAlliedTo(p)) return false;
        return t instanceof Player other ? p.canHarmPlayer(other) : t instanceof Enemy;
    }

    /** From the melee damage listener, while awakened: more damage, the lightning, and its jump to one neighbour. */
    static float melee(ServerPlayer p, LivingEntity target, float amount) {
        BlackCatConfig c = BlackCatConfig.get();
        boolean blade = BlackCatBond.blade(p);
        double hit = blade ? c.thunderBladeHit : c.awakeningHit;
        if (blade) BlackCatBond.moon(p, target);
        double r = Math.min(8, blade ? c.thunderBladeJump : c.awakeningJump);
        target.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(r), t -> t != target && foe(p, t) && t.distanceToSqr(target) <= r * r)
                .stream().sorted(Comparator.comparingDouble(t -> t.distanceToSqr(target))).limit(blade ? Math.min(8, c.thunderBladeTargets) : 1).forEach(t -> {
                    t.hurt(p.damageSources().indirectMagic(p, p), (float) hit);
                    Vec3 from = target.getBoundingBox().getCenter(), to = t.getBoundingBox().getCenter();
                    if (c.awakeningCustomLook) pounce(p, from, t, 1.0F);
                    else VfxSpawn.send((ServerLevel) t.level(), VfxShape.FX_LIGHTNING_ARC, from, to, VIOLET, 8, 1.0F);
                });
        return (float) (amount * (1 + c.awakeningMelee) + hit);
    }

    private static void step(ServerPlayer p, ManasSkillInstance instance, BlackCatConfig c) {
        Vec3 from = p.position();
        Vec3 move = BlackCatRules.dash(p.getViewVector(1.0F), Math.min(16, c.stepBlocks), p.onGround(), o -> p.level().noCollision(p, p.getBoundingBox().move(o)));
        if (move == null) { fail(p, "no_room", "No room to step."); return; }          // no wait used
        Vec3 to = from.add(move);
        List<LivingEntity> hit = p.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.5),
                t -> foe(p, t) && t.getBoundingBox().inflate(1.0).clip(from.add(0, 0.9, 0), to.add(0, 0.9, 0)).isPresent());
        for (LivingEntity t : hit.subList(0, Math.min(c.stepTargets, hit.size()))) t.hurt(p.damageSources().indirectMagic(p, p), (float) c.stepDamage);
        p.teleportTo(to.x, to.y, to.z);
        p.fallDistance = 0;
        if (c.awakeningCustomLook) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.BLACK_THUNDER_STEP.ordinal(), from.add(0, 0.9, 0), to.add(0, 0.9, 0), VIOLET, 26, 1.2F, -1, p.getId()));      // the seed says who steps
        else VfxSpawn.send(p.serverLevel(), VfxShape.LIGHTNING_SPEAR, from.add(0, 0.9, 0), to.add(0, 0.9, 0), VIOLET, 12, 1.2F);
        sound(p, 1.8F);
        BlackThunderSkill.rest(instance, 1, c.stepWaitSeconds * 20);
    }

    private static void fang(ServerPlayer p, ManasSkillInstance instance, BlackCatConfig c) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1.0F).scale(4));
        LivingEntity t = p.level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1),
                        e -> e != p && e.isAlive() && !e.isAlliedTo(p) && (!(e instanceof Player o) || p.canHarmPlayer(o)) && e.getBoundingBox().inflate(0.3).clip(eye, end).isPresent() && p.hasLineOfSight(e))
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).orElse(null);
        if (t == null) { fail(p, "no_target", "Nothing in reach."); return; }
        t.hurt(p.damageSources().indirectMagic(p, p), (float) c.fangDamage);
        NO_HEAL.put(t.getUUID(), p.level().getGameTime() + c.fangHealStopSeconds * 20L);
        Vec3 mid = t.getBoundingBox().getCenter(), side = p.getViewVector(1.0F).cross(new Vec3(0, 1, 0)).normalize().scale(0.6);
        if (c.awakeningCustomLook) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.BLACK_THUNDER_FANG.ordinal(), p.getEyePosition(), mid, VIOLET, Math.clamp(c.fangHealStopSeconds * 20L, 32, 600),
                (float) Math.max(0.8, Math.min(2, t.getBbHeight() / 1.8)), t.getId(), p.getId()));                    // it stays on the foe, its marks as long as it cannot heal; the seed says who bites
        else VfxSpawn.send(p.serverLevel(), VfxShape.DARK_SLASH_DIMENSION, mid.add(side).add(0, 0.9, 0), mid.subtract(side).add(0, -0.9, 0), VIOLET, 10, 0.8F);
        sound(p, 0.8F);
        BlackThunderSkill.rest(instance, 2, c.fangWaitSeconds * 20);
    }

    /** A panther of black lightning jumps from there to that foe and goes with it. */
    static void pounce(ServerPlayer p, Vec3 from, LivingEntity t, float power) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.BLACK_THUNDER_ARC.ordinal(), from, t.getBoundingBox().getCenter(), VIOLET, 14, power, t.getId(), p.getRandom().nextLong()));
    }

    /** Black arcs that follow the player (a power above 1.5 draws this shape black). */
    private static void arcs(ServerPlayer p) {
        BlackCatBond.burn(p);
        if (BlackCatConfig.get().awakeningCustomLook) VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.BLACK_THUNDER_AURA, p, p.position(), VIOLET, 24, 1.0F);
        else VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.LIGHTNING_FIEND, p, p.position().add(0, 1, 0), VIOLET, 22, 1.6F);
    }

    private static void sound(ServerPlayer p, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5F, pitch);
    }
}

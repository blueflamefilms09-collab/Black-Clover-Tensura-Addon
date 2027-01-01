package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.book.SpellRuntime;
import com.newuniverse.nusmp.skill.NewOrderRuntime.Standing;
import com.newuniverse.nusmp.skill.neworder.OrderConfig;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.BodyShape;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What each rule of New Order and Themis does (docs/new_order.md). Server only; {@link NewOrderRuntime} calls in here and owns the seals. Every search is capped: 24 foes, 32 shots. */
public final class NewOrderEffects {
    private NewOrderEffects() {}

    private static final ResourceLocation HEAVY = id("heavy"), GROUNDED = id("grounded"), FOOTING = id("footing"), CUT = id("cut");
    private static final String HEAL_CUT = "nusmp_order_heal_cut", SAFE = "nusmp_order_safe", PUNISHED = "nusmp_order_punished", FREE_WARP = "nusmp_order_free_warp", THIEF = "nusmp_order_thief", NO_HEAL = "nusmp_order_no_heal", HEAL_THIEF = "nusmp_order_heal_thief";
    private static final String CAUGHT = "nusmp_order_caught";
    private static final int SHOTS = 32, GIANT_BLOWS = 8;
    private static boolean echoing;

    private static ResourceLocation id(String s) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "new_order/" + s); }

    // ------------------------------------------------------------------ before the price: is there something to set the rule on?
    /** Finds the target or the place. Returns why it cannot be done, or null. */
    static Component aim(ServerPlayer p, Standing s) {
        switch (s.rule) {
            case BIND, HEAL_CUT -> {
                s.target = SkillTargets.lookFoe(p, OrderRules.TOUCH);
                if (s.target == null) return SkillMsg.t("neworder.touch", "You must touch it first.");
                if (s.target.isInvisible()) return SkillMsg.t("neworder.no_name", "It has no name you can call.");
                int left = s.rule == Rule.BIND ? BalanceLaw.controlCooldownLeft(p) : 0;
                if (left > 0) return SkillMsg.t("neworder.wait", "%s cannot be spoken again for %s s.", s.rule.title, NewOrderRuntime.seconds(left));
                s.at = s.target.position();
            }
            case WEAPON -> {
                if (p.getMainHandItem().isEmpty()) return SkillMsg.t("neworder.no_weapon", "Hold the weapon you want to name.");
                s.weapon = p.getMainHandItem();
                if (OrderConfig.flagSwords()) {                                    // the blow is taken from the weapon as it is named; the radius carries the number of swords to the client
                    s.radius = OrderRules.swordCount(s.themis, s.mastery);
                    s.amount = blade(s.weapon);
                }
            }
            case VACUUM -> { s.radius = OrderRules.vacuumRadius(s.themis, s.mastery); s.at = DMUtil.lookPoint(p, OrderRules.VACUUM_RANGE); }
            case SLICK -> { s.radius = OrderRules.SLICK_RADIUS; s.at = DMUtil.lookPoint(p, OrderRules.VACUUM_RANGE); }
            case GRAVITY -> s.radius = OrderRules.GRAVITY_RADIUS;
            case WORLD -> {
                if (!OrderRules.shapeOpen(s.rule, s.shape, s.mastery)) return SkillMsg.t("neworder.locked", "You cannot speak this rule yet.");
                s.radius = OrderRules.worldRadius(OrderConfig.worldRadius(), s.mastery);
            }
            case WALL -> {
                s.look = flat(s.look);
                s.at = p.position().add(s.look.scale(OrderRules.WALL_AHEAD));
                s.radius = OrderRules.WALL_HALF_WIDTH;
                s.amount = p.getMaxHealth() * 0.20;
            }
            case VOLLEY -> {
                s.shots = new ArrayList<>();                                       // filled in tick(): every shot fired while the rule stands
            }
            case CATCH -> {
                Projectile near = catchable(p);                                    // none yet: the rule waits for the next one
                s.shots = near == null ? List.of() : List.of(near);
            }
            default -> { }
        }
        return null;
    }

    /** The shots in flight round a point, nearest first: ours (the owner's and the allies') or theirs. */
    private static List<Projectile> shots(ServerPlayer p, Vec3 at, double radius, boolean ours) {
        List<Projectile> found = p.serverLevel().getEntitiesOfClass(Projectile.class, new AABB(at, at).inflate(radius), q -> q.isAlive() && flying(q) && mine(p, q) == ours);
        found.sort(Comparator.comparingDouble(q -> q.distanceToSqr(at)));
        return found.size() > SHOTS ? found.subList(0, SHOTS) : found;
    }

    /** An arrow that sticks in a block keeps a speed, but it no longer moves. */
    private static boolean flying(Projectile q) { return q.getDeltaMovement().lengthSqr() > 0.01 && (q.tickCount < 2 || q.distanceToSqr(q.xo, q.yo, q.zo) > 1.0e-4); }

    private static Projectile catchable(ServerPlayer p) {
        for (Projectile q : shots(p, p.position(), OrderRules.SHOT_REACH, false)) if (q.getBbWidth() <= OrderRules.SHOT_MAX_SIZE) return q;
        return null;
    }

    private static boolean mine(ServerPlayer p, Projectile q) { return q.getOwner() instanceof LivingEntity o && friend(p, o); }

    private static boolean friend(ServerPlayer p, LivingEntity e) { return e == p || SkillTargets.isOwnedBy(e, p.getUUID()) || p.isAlliedTo(e) || e instanceof Player o && !p.canHarmPlayer(o); }

    // ------------------------------------------------------------------ the first moment
    static void start(ServerPlayer p, Standing s) {
        ServerLevel level = p.serverLevel();
        switch (s.rule) {
            case BIND -> { BalanceLaw.beginControl(p); if (OrderConfig.bindChains()) chain(p, s); }
            case HEAL_CUT -> {                                                       // the wound stays open: the top of its health is gone while the rule stands
                s.target.getPersistentData().putLong(HEAL_CUT, s.end);
                NewOrderRuntime.buff(s.target, Attributes.MAX_HEALTH, CUT, -OrderRules.healthCut(s.themis, s.mastery, BalanceLaw.isBoss(s.target)));
                if (s.target.getHealth() > s.target.getMaxHealth()) s.target.setHealth(s.target.getMaxHealth());
                if (s.target instanceof ServerPlayer foe) SkillUtil.actionbar(foe, SkillMsg.t("neworder.wound", "Your wounds stay open: less health, less healing.").withStyle(ChatFormatting.RED));
            }
            case FOOTING -> { if (OrderRules.flies(s.themis, s.mastery)) NewOrderRuntime.buff(p, NeoForgeMod.CREATIVE_FLIGHT, FOOTING, 1.0, AttributeModifier.Operation.ADD_VALUE); }
            case CATCH -> { if (!s.shots.isEmpty()) hold(p, s); }
            case SHOVE -> {
                int n = 0;
                for (LivingEntity foe : SkillTargets.foesInCone(p, OrderRules.SHOVE_REACH, 0.5)) {
                    if (n++ >= OrderRules.SHOVE_FOES) break;
                    foe.knockback(1.6, p.getX() - foe.getX(), p.getZ() - foe.getZ());
                    foe.hurtMarked = true;
                }
                s.look = flat(s.look);
            }
            case WORLD -> {
                Component ban = NewOrderSkill.shapeName(Rule.WORLD, s.shape);
                for (LivingEntity foe : worldFoes(p, s)) if (foe instanceof ServerPlayer f)
                    SkillUtil.actionbar(f, SkillMsg.t("neworder.ban_warning", "Rule of this place: %s. %s s.", ban, OrderRules.WARN_TICKS / 20).withStyle(ChatFormatting.RED));
            }
            case SANCTUARY -> { s.radius = OrderRules.SANCTUARY_RADIUS; second(p, s, s.start); }
            default -> { }
        }
        if (s.rule == Rule.SHOVE) SkillFx.sound(level, p.position(), SoundEvents.WIND_CHARGE_BURST.value(), 1.0F, 0.8F);
    }

    // ------------------------------------------------------------------ every tick (only small things: no search but the wall's)
    /** False = the rule is over. */
    static boolean tick(ServerPlayer p, Standing s, long now) {
        switch (s.rule) {
            case BIND -> { return OrderConfig.bindChains() ? chained(p, s, now) : watch(p, s); }
            case WEAPON -> { if (OrderConfig.flagSwords()) swords(p, s, now); }
            case VOLLEY -> { if ((now & 1) == 0) volley(p, s); }
            case HEAL_CUT -> { return s.target.isAlive(); }
            case GIANT -> { if (p.swinging && p.swingTime <= 1 && now >= s.next) fist(p, s, now); }
            case CATCH -> {
                if (s.shots.isEmpty()) {
                    Projectile near = catchable(p);
                    if (near == null) return true;
                    s.shots = List.of(near);
                    hold(p, s);
                    NewOrderRuntime.caught(p, s);
                }
                Projectile q = s.shots.get(0);
                if (!q.isAlive()) return false;
                q.setDeltaMovement(Vec3.ZERO);
                q.setPos(p.getEyePosition().add(p.getViewVector(1.0F).scale(1.4)));
                q.hurtMarked = true;
            }
            case WALL -> { if ((now & 1) == 0) return wall(p, s); }
            case FOOTING -> footing(p, s, now);
            case GRAVITY -> { if (OrderConfig.gravityJump()) for (LivingEntity foe : s.touched) ground(foe); }
            default -> { }
        }
        return true;
    }

    /** The caught shot takes up to three of your own arrows into itself. */
    private static void hold(ServerPlayer p, Standing s) {
        Projectile first = s.shots.get(0);
        first.getPersistentData().putBoolean(CAUGHT, true);
        int joined = 0;
        if (first instanceof AbstractArrow lead) for (Projectile q : shots(p, p.position(), OrderRules.SHOT_REACH, true)) {
            if (joined >= OrderRules.JOINED_SHOTS) break;
            if (!(q instanceof AbstractArrow a)) continue;
            joined++;
            lead.setBaseDamage(lead.getBaseDamage() + a.getBaseDamage());
            a.discard();
        }
        s.radius = Math.max(0.6, first.getBbWidth());
    }

    /** Every shot you fire while the rule stands chases the foe you look at (the last one, when you look away): at most eight at once, one small search every second tick. */
    private static void volley(ServerPlayer p, Standing s) {
        s.shots.removeIf(q -> !q.isAlive() || q.level() != p.level() || !flying(q));
        if (s.shots.size() < OrderRules.VOLLEY_SHOTS) for (Projectile q : shots(p, p.position(), OrderRules.SHOT_REACH + 2, true))
            if (s.shots.size() < OrderRules.VOLLEY_SHOTS && q.getOwner() == p && !s.shots.contains(q)) s.shots.add(q);
        if (s.shots.isEmpty()) return;
        LivingEntity foe = SkillTargets.lookFoe(p, 40);
        if (foe != null) s.prey = foe;
        if (s.prey == null || !s.prey.isAlive() || s.prey.level() != p.level()) { s.prey = null; return; }
        for (Projectile q : s.shots) turn(q, s.prey.getBoundingBox().getCenter(), 1.0);
    }

    /** Bind: chains hold the target to the ground at once. How long is the law's decision (at most 5 s, a player 3 s, a boss 1 s, less when it is chained again soon). */
    private static void chain(ServerPlayer p, Standing s) {
        LivingEntity t = s.target;
        int ticks = BalanceLaw.controlTicks(t, (int) (s.end - s.start));
        s.end = s.start + ticks;
        s.radius = Math.max(0.6, Math.max(t.getBbWidth(), t.getBbHeight() * 0.5));
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, false, true), p);      // level 10 = no walking speed left
        com.newuniverse.nusmp.book.EnergyBridge.effect(t, "paralysis", ticks, 4);                          // Tensura: level 5 = no speed, no jump, half the attack speed
        com.newuniverse.nusmp.book.EnergyBridge.effect(t, "silence", ticks, 1);                            // Tensura: its magic is jammed
        NewOrderRuntime.buff(t, Attributes.JUMP_STRENGTH, GROUNDED, -1.0);
        s.touched = Set.of(t);
        if (t instanceof net.minecraft.world.entity.Mob m) m.getNavigation().stop();
        SkillFx.sound(p.serverLevel(), t.position(), SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
    }

    /** The chains stay tight: no push moves it, a flyer is pulled down, and one that got more than a block away is pulled back. */
    private static boolean chained(ServerPlayer p, Standing s, long now) {
        LivingEntity t = s.target;
        if (!t.isAlive() || t.isRemoved() || t.level() != p.level()) return false;
        double dx = t.getX() - s.at.x, dz = t.getZ() - s.at.z, far = dx * dx + dz * dz;
        if (far > 64) return false;                                                 // a real warp breaks them
        if (far > 1) t.teleportTo(s.at.x, t.getY(), s.at.z);
        t.setDeltaMovement(0, t.onGround() ? Math.min(0, t.getDeltaMovement().y) : -0.6, 0);
        t.hurtMarked = true;
        if ((now - s.start) % 20 == 10) SkillFx.sound(p.serverLevel(), t.position(), SoundEvents.CHAIN_STEP, 0.8F, 0.6F);
        return true;
    }

    /** Bind waits: the first real step of its target closes the rings. */
    private static boolean watch(ServerPlayer p, Standing s) {
        LivingEntity t = s.target;
        if (!t.isAlive() || t.isRemoved() || t.level() != p.level()) return false;
        double dx = t.getX() - s.at.x, dz = t.getZ() - s.at.z;
        if (dx * dx + dz * dz < OrderRules.BIND_MOVED * OrderRules.BIND_MOVED) return true;
        int ticks = BalanceLaw.controlTicks(t, OrderRules.BIND_HOLD_TICKS);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, false, true), p);      // level 10 = no walking speed left
        t.setDeltaMovement(0, Math.min(0, t.getDeltaMovement().y), 0);
        t.hurtMarked = true;
        SkillFx.sound(p.serverLevel(), t.position(), SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
        NewOrderRuntime.fx(p, t, t.position(), t.position(), s.rule, OrderRules.FX_HIT, ticks, Math.max(0.8, t.getBbWidth()), p.getRandom().nextLong());
        return false;
    }

    /** The air giant copies the swing: a marked circle for one second, then its fist. */
    private static void fist(ServerPlayer p, Standing s, long now) {
        s.next = now + OrderRules.GIANT_EVERY_TICKS;
        Vec3 at = DMUtil.lookPoint(p, OrderRules.GIANT_REACH);
        NewOrderRuntime.fx(p, null, at, p.position(), s.rule, OrderRules.FX_HIT, OrderRules.GIANT_WARN_TICKS + 16, OrderRules.GIANT_HIT, p.getRandom().nextLong());
        SpellRuntime.later(p.serverLevel(), OrderRules.GIANT_WARN_TICKS, () -> {
            if (NewOrderRuntime.get(p, Rule.GIANT) != s) return;                 // dropped, dead or gone in that second: no blow
            int ready = p.attackStrengthTicker, n = 0;
            for (LivingEntity foe : SkillTargets.foes(p, at, OrderRules.GIANT_HIT)) {
                if (n++ < GIANT_BLOWS) { p.attackStrengthTicker = 200; p.attack(foe); }                  // your own full blow: weapon, enchantments and every effect you have switched on
                if (foe.isAlive()) hit(p, foe, s, SkillDamage.Kind.ATTACK);                                // the fist itself: only what is more than that blow counts
            }
            p.attackStrengthTicker = ready;
            if (n >= 3) NewOrderRuntime.deed(p, "big_friend");
            SkillFx.sound(p.serverLevel(), at, SoundEvents.MACE_SMASH_GROUND, 1.0F, 0.7F);
        });
    }

    /** Foes are pushed back out of the wall and shots that cross it fall. Each takes some of its strength. */
    private static boolean wall(ServerPlayer p, Standing s) {
        Vec3 along = new Vec3(-s.look.z, 0, s.look.x);
        AABB box = new AABB(s.at, s.at.add(0, OrderRules.WALL_HEIGHT, 0)).inflate(OrderRules.WALL_HALF_WIDTH + 1.5, 0.5, OrderRules.WALL_HALF_WIDTH + 1.5);
        int n = 0;
        for (Entity e : p.serverLevel().getEntities(p, box, e -> e instanceof LivingEntity l && SkillTargets.isAimable(p, l) || e instanceof Projectile q && !mine(p, q))) {
            if (n++ >= SHOTS) break;
            Vec3 v = e.getDeltaMovement().scale(2);
            double pad = e.getBbWidth() * 0.5, side = Math.signum((e.getX() - s.at.x) * s.look.x + (e.getZ() - s.at.z) * s.look.z);
            boolean inside = Math.abs((e.getX() - s.at.x) * s.look.x + (e.getZ() - s.at.z) * s.look.z) < pad + 0.35 && Math.abs((e.getX() - s.at.x) * along.x + (e.getZ() - s.at.z) * along.z) < s.radius + pad;
            double across = OrderRules.crosses(e.getX(), e.getZ(), e.getX() + v.x, e.getZ() + v.z, s.at.x, s.at.z, s.look.x, s.look.z);
            if (!inside && !(Math.abs(across) <= s.radius + pad)) continue;
            if (e instanceof Projectile q) {
                q.setDeltaMovement(0, -0.1, 0);
                q.hurtMarked = true;
                s.amount -= 2;
            } else {
                e.setDeltaMovement(s.look.scale(side == 0 ? 0.35 : side * 0.35).add(0, Math.min(0, v.y), 0));
                e.hurtMarked = true;
                s.amount -= 0.2;
            }
        }
        if (s.amount > 0) return true;
        SkillFx.sound(p.serverLevel(), s.at, SoundEvents.GLASS_BREAK, 1.0F, 0.6F);
        return false;
    }

    /**
     * The air is a floor. The player's own game does the walking (client/neworder/OrderFooting: movement is the client's in Minecraft, so it stays smooth on a slow connection); here the server keeps the
     * vanilla "flying is not enabled" kick away, takes the fall damage and shows a step under every block of air that carries the player: at most one small packet every third tick.
     */
    private static void footing(ServerPlayer p, Standing s, long now) {
        if (p.connection != null) p.connection.aboveGroundTickCount = 0;
        p.fallDistance = 0;
        if (now % 3 != 0 || !p.onGround() || p.blockPosition().asLong() == s.step || !p.level().noCollision(p, p.getBoundingBox().move(0, -0.4, 0))) return;
        s.step = p.blockPosition().asLong();
        if (++s.count == 100) NewOrderRuntime.deed(p, "air_walk");
        Vec3 at = new Vec3(p.getBlockX() + 0.5, p.getY(), p.getBlockZ() + 0.5);
        NewOrderRuntime.fx(p, null, at, at, s.rule, OrderRules.FX_HIT, 30, 1.0, p.getRandom().nextLong());
    }

    // ------------------------------------------------------------------ once a second
    static void second(ServerPlayer p, Standing s, long now) {
        switch (s.rule) {
            case BODY -> { if (s.is(BodyShape.MEND) && now > s.start && (now - s.start) % OrderRules.MEND_TICKS == 0) BalanceLaw.heal(p, (float) (p.getMaxHealth() * s.amount)); }
            case VACUUM -> vacuum(p, s, now);
            case HAZARD -> { s.count = p.isInLava() ? s.count + 1 : 0; if (s.count == 10) NewOrderRuntime.deed(p, "warm_bath"); }
            case SLICK -> {
                int n = 0;
                for (LivingEntity foe : SkillTargets.foes(p, s.at, s.radius)) if (foe.onGround()) { n++; slip(p, foe, (now - s.start) % OrderRules.SLIP_TICKS == 0); }
                if (n >= 5) NewOrderRuntime.deed(p, "banana");
            }
            case GRAVITY -> gravity(p, s);
            case SANCTUARY -> {
                int n = 0;
                for (LivingEntity ally : SkillTargets.alliesAround(p, p.position(), OrderRules.SANCTUARY_RADIUS)) {
                    if (!friend(p, ally)) continue;
                    if (n++ >= OrderRules.SANCTUARY_ALLIES) break;
                    ally.getPersistentData().putLong(SAFE, p.level().getGameTime() + 25);
                    if (n == 8 && s.count++ == 0) NewOrderRuntime.deed(p, "eight");
                    if (OrderConfig.sanctuaryBuffs()) { bless(p, ally, MobEffects.REGENERATION); bless(p, ally, MobEffects.DAMAGE_RESISTANCE); }
                }
            }
            default -> { }
        }
    }

    /** No grip: slow, and every second second a foe that walks loses its feet: it slides on the way it went and lies there for a moment (never a boss). */
    private static void slip(ServerPlayer p, LivingEntity foe, boolean fall) {
        foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, false, true), p);
        Vec3 go = foe.getKnownMovement().multiply(1, 0, 1);
        if (!fall || go.lengthSqr() < 0.0009 || BalanceLaw.isBoss(foe)) return;
        foe.setDeltaMovement(go.normalize().scale(0.8).add(0, 0.12, 0));
        foe.hurtMarked = true;
        com.newuniverse.nusmp.book.EnergyBridge.effect(foe, "paralysis", 15, 1);
        SkillFx.sound(p.serverLevel(), foe.position(), SoundEvents.PLAYER_SPLASH, 0.6F, 1.5F);
    }

    /** The air does what its shape says to every foe inside: it is gone (damage, Wither), it is poison, or no healing works in it. Fires go out. Its speaker breathes. */
    private static void vacuum(ServerPlayer p, Standing s, long now) {
        boolean choke = now - s.start >= OrderRules.VACUUM_GRACE_TICKS;
        for (LivingEntity foe : SkillTargets.foes(p, s.at, s.radius)) {
            foe.clearFire();
            if (s.shape >= OrderRules.NO_HEALING) {
                foe.getPersistentData().putLong(NO_HEAL, now + 25);
                if (s.shape == OrderRules.STOLEN_HEALING) foe.getPersistentData().putUUID(HEAL_THIEF, p.getUUID()); else foe.getPersistentData().remove(HEAL_THIEF);
                continue;
            }
            if (!choke || s.shape == OrderRules.AIRLESS && foe.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER)) continue;
            hit(p, foe, s, SkillDamage.Kind.MAGIC);
            if (s.shape == OrderRules.POISON) com.newuniverse.nusmp.book.EnergyBridge.effect(foe, "magicule_poison", 60, 0);
            foe.addEffect(new MobEffectInstance(s.shape == OrderRules.POISON ? MobEffects.POISON : MobEffects.WITHER, 50, s.shape == OrderRules.POISON ? 1 : 0, false, false, true), p);
            foe.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, false, false, true), p);
        }
        if (p.position().distanceToSqr(s.at) <= s.radius * s.radius) p.clearFire();
    }

    private static void gravity(ServerPlayer p, Standing s) {
        Set<LivingEntity> now = new HashSet<>(SkillTargets.foes(p, s.at, s.radius));
        for (LivingEntity old : s.touched) if (!now.contains(old)) light(old);
        boolean jump = OrderConfig.gravityJump();
        for (LivingEntity foe : now) {
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, false, true), p);
            if (jump && !aloft(foe)) { NewOrderRuntime.buff(foe, Attributes.GRAVITY, HEAVY, 0); continue; }       // on its feet or in a jump: only slow
            NewOrderRuntime.buff(foe, Attributes.GRAVITY, HEAVY, 1.0);
            if (!jump) NewOrderRuntime.buff(foe, Attributes.JUMP_STRENGTH, GROUNDED, -1.0);
            com.newuniverse.nusmp.book.EnergyBridge.effect(foe, "burden", 25, 0);                       // Tensura: heavier still, and falls hurt more
            if (foe.onGround()) continue;
            if (flies(foe) && s.count++ == 0) NewOrderRuntime.deed(p, "grounded");
            foe.setDeltaMovement(foe.getDeltaMovement().x * 0.5, Math.min(foe.getDeltaMovement().y, -0.8), foe.getDeltaMovement().z * 0.5);
            foe.hurtMarked = true;
        }
        s.touched = now;
    }

    /** It flies, or is higher over the floor than a jump goes. */
    private static boolean aloft(LivingEntity e) {
        if (e.onGround() || e.isInWater() || e.isPassenger()) return false;
        return flies(e) || e.level().noCollision(e, e.getBoundingBox().expandTowards(0, -OrderRules.JUMP_ROOM, 0));
    }

    private static boolean flies(LivingEntity e) {
        return e.isFallFlying() || e instanceof Player p && p.getAbilities().flying || e.isNoGravity() || e instanceof net.minecraft.world.entity.FlyingMob || e instanceof net.minecraft.world.entity.animal.FlyingAnimal;
    }

    /** Every tick, no search: wings close and flight ends the moment it starts. A boss is only pulled once a second. */
    private static void ground(LivingEntity e) {
        if (!e.isAlive() || e.onGround() || !flies(e)) return;
        if (e instanceof ServerPlayer f) {
            if (f.isFallFlying()) f.stopFallFlying();
            if (f.getAbilities().flying) { f.getAbilities().flying = false; f.onUpdateAbilities(); }
        } else if (!BalanceLaw.isBoss(e)) {
            Vec3 v = e.getDeltaMovement();
            e.setDeltaMovement(v.x, Math.min(v.y, -0.4), v.z);
        }
    }

    /** Level 1, and renewed only when it runs out: a renewal every second would make Regeneration heal faster than it should. */
    private static void bless(ServerPlayer p, LivingEntity ally, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        MobEffectInstance has = ally.getEffect(effect);
        if (has == null || !has.isInfiniteDuration() && has.getDuration() <= OrderRules.BLESS_RENEW_TICKS) ally.addEffect(new MobEffectInstance(effect, OrderRules.BLESS_TICKS, 0, true, false, true), p);
    }

    private static void light(LivingEntity e) { NewOrderRuntime.buff(e, Attributes.GRAVITY, HEAVY, 0); NewOrderRuntime.buff(e, Attributes.JUMP_STRENGTH, GROUNDED, 0); }

    // ------------------------------------------------------------------ the end
    static void stop(ServerPlayer p, Standing s) {
        for (LivingEntity e : s.touched) light(e);
        s.touched = Set.of();
        if (s.rule == Rule.FOOTING) {
            NewOrderRuntime.buff(p, NeoForgeMod.CREATIVE_FLIGHT, FOOTING, 0);
            if (p.getAbilities().flying && !p.getAbilities().mayfly && !p.isSpectator() && p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) <= 0) { p.getAbilities().flying = false; p.onUpdateAbilities(); }
        }
        if (s.rule == Rule.HEAL_CUT) { s.target.getPersistentData().remove(HEAL_CUT); NewOrderRuntime.buff(s.target, Attributes.MAX_HEALTH, CUT, 0); }
        if (s.rule == Rule.CATCH && !s.shots.isEmpty() && s.shots.get(0).isAlive()) {          // sent back once, from now on it is yours
            Projectile q = s.shots.get(0);
            Entity from = q.getOwner();
            q.setOwner(p);
            LivingEntity foe = SkillTargets.lookFoe(p, 40);
            turn(q, foe != null ? foe.getBoundingBox().getCenter() : from != null && from.level() == p.level() ? from.getBoundingBox().getCenter() : DMUtil.lookPoint(p, 40), 1.6);
        }
    }

    private static void turn(Projectile q, Vec3 to, double least) {
        Vec3 dir = to.subtract(q.position());
        if (dir.lengthSqr() < 1.0e-4) return;
        q.setDeltaMovement(dir.normalize().scale(Math.max(least, q.getDeltaMovement().length())));
        q.setYRot((float) (Mth.atan2(dir.x, dir.z) * Mth.RAD_TO_DEG));
        q.yRotO = q.getYRot();
        q.hurtMarked = true;
    }

    private static Vec3 flat(Vec3 look) { Vec3 f = new Vec3(look.x, 0, look.z); return f.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : f.normalize(); }

    // ------------------------------------------------------------------ damage
    /** One hit of a rule. Themis is never weaker than the New Order it grew from: the hit is worked out as both and the bigger one counts. */
    private static void hit(ServerPlayer p, LivingEntity foe, Standing s, SkillDamage.Kind kind) { hit(p, foe, s, kind, 1.0); }

    private static void hit(ServerPlayer p, LivingEntity foe, Standing s, SkillDamage.Kind kind, double share) {
        double scale = OrderConfig.power() * share;
        ManasSkillInstance instance = s.skill;
        if (!s.themis) { SkillDamage.hit(p, foe, OrderRules.raw(s.rule, false) * scale, s.mastery, kind, instance); return; }
        if (scale <= 0 || !foe.isAlive() || !SkillTargets.isAimable(p, foe)) return;
        scale *= com.newuniverse.nusmp.NUConfig.DM_DAMAGE_MULT.get();
        float law = BalanceLaw.damage(p, foe, (float) (OrderRules.raw(s.rule, true) * scale), s.mastery, UltimateClass.LORD);
        float order = BalanceLaw.damage(p, foe, (float) (OrderRules.raw(s.rule, false) * scale), 1.0, null);
        if (Math.max(law, order) > 0) foe.hurt(SkillDamage.source(p, kind, instance), Math.max(law, order));
    }

    // ------------------------------------------------------------------ the World of Order
    private static List<LivingEntity> worldFoes(ServerPlayer p, Standing s) { return SkillTargets.foes(p, s.at, s.radius).stream().filter(e -> !(e instanceof Player) || OrderConfig.worldInPvp()).toList(); }

    private static boolean stealing;

    /** The owner of a World that bans this for this creature right now, or null. Costs nothing while no World stands. */
    private static ServerPlayer lawmaker(LivingEntity who, int ban) {
        if (NewOrderRuntime.WORLDS.isEmpty()) return null;
        for (var w : NewOrderRuntime.WORLDS.entrySet()) {
            Standing s = w.getValue();
            ServerPlayer p = w.getKey();
            if (s.shape != ban || who.level() != p.level() || who.level().getGameTime() - s.start < OrderRules.WARN_TICKS || who.position().distanceToSqr(s.at) > s.radius * s.radius) continue;
            if (friend(p, who) || !SkillTargets.isAimable(p, who) || who instanceof Player && !OrderConfig.worldInPvp()) continue;
            return p;
        }
        return null;
    }

    /** The price of breaking the ban, at most once every three seconds: the blow, one short slow, and what fits the ban: a caster is silenced, a striker weakened (a boss takes only the blow). */
    private static void punish(ServerPlayer p, LivingEntity who) {
        Standing s = NewOrderRuntime.get(p, Rule.WORLD);
        long now = who.level().getGameTime(), ready = who.getPersistentData().getLong(PUNISHED);
        if (s == null || now < ready && ready - now <= OrderRules.PUNISH_GAP_TICKS) return;
        who.getPersistentData().putLong(PUNISHED, now + OrderRules.PUNISH_GAP_TICKS);
        hit(p, who, s, SkillDamage.Kind.MAGIC);
        if (!BalanceLaw.isBoss(who)) {
            who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BalanceLaw.controlTicks(who, 30), 2, false, false, true), p);
            if (s.shape == OrderRules.CASTING) com.newuniverse.nusmp.book.EnergyBridge.effect(who, "silence", OrderRules.PUNISH_GAP_TICKS, 1);
            if (s.shape == OrderRules.STRIKING) who.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, OrderRules.PUNISH_GAP_TICKS, 1, false, false, true), p);
        }
        NewOrderRuntime.fx(p, who, who.position(), who.position(), Rule.WORLD, OrderRules.FX_HIT, 20, 1.2, p.getRandom().nextLong());
    }

    /** A skill was pressed. The cast still happens; it is punished one tick later, so a skill list that is being walked is never changed under its feet. */
    public static void onCast(LivingEntity who) {
        if (NewOrderRuntime.WORLDS.isEmpty() || !(who.level() instanceof ServerLevel level)) return;
        ServerPlayer p = lawmaker(who, OrderRules.CASTING);
        if (p == null || SkillAPI.getSkillsFrom(who).getSkill(ResourceLocation.fromNamespaceAndPath("tensura", "chant_annulment")).isPresent()) return;
        SpellRuntime.later(level, 1, () -> { if (who.isAlive()) punish(p, who); });
    }

    /** True = this warp is stopped. After one stopped warp that creature may warp freely for ten seconds. */
    public static boolean stopsWarp(Entity e) {
        if (NewOrderRuntime.WORLDS.isEmpty() || !(e instanceof LivingEntity who) || who.level().isClientSide) return false;
        ServerPlayer p = lawmaker(who, OrderRules.WARPING);
        long now = who.level().getGameTime(), free = who.getPersistentData().getLong(FREE_WARP);
        if (p == null || now < free && free - now <= OrderRules.FREE_WARP_TICKS) return false;
        who.getPersistentData().putLong(FREE_WARP, now + OrderRules.FREE_WARP_TICKS);
        if (who instanceof ServerPlayer f) SkillUtil.actionbar(f, SkillMsg.t("neworder.warp_stopped", "No warping here. This one was stopped.").withStyle(ChatFormatting.RED));
        NewOrderRuntime.fx(p, who, who.position(), who.position(), Rule.WORLD, OrderRules.FX_HIT, 20, 1.2, p.getRandom().nextLong());
        return true;
    }

    // ------------------------------------------------------------------ theft
    /** Rebel, always on. Tensura asks this before a skill is taken or copied (predation, usurping, analysing): the victim, the thief, true for a theft, the skill. New Order stays with its owner. */
    public static EventResult onPlunder(Entity victim, Entity thief, boolean steal, Changeable<ManasSkill> skill) {
        if (!(victim instanceof ServerPlayer p) || !(skill.get() instanceof NewOrderSkill) || !OrderConfig.enabled(p.level()) || !OrderConfig.rebel()) return EventResult.pass();
        // one blow every 2 s: Lucifer copies what hurts it, so the Rebel blow itself would otherwise call Rebel again
        long now = p.level().getGameTime();
        if (now - thief.getPersistentData().getLong("nusmp_rebel_at") < 40) return EventResult.interruptFalse();
        thief.getPersistentData().putLong("nusmp_rebel_at", now);
        SpellRuntime.later(p.serverLevel(), 1, () -> { if (thief instanceof LivingEntity t && t != p) rebel(p, t); });      // one tick later: the thief's skill list is being walked right now
        return EventResult.interruptFalse();
    }

    /** The skill turns on the thief: one blow, and Tensura's Anti-Skill: a player has no skills until they give New Order back, anything else for a minute (a boss ten seconds). */
    public static void rebel(ServerPlayer p, LivingEntity t) {
        ManasSkillInstance i = NewOrderRuntime.order(p);
        if (i == null || !t.isAlive() || t.level() != p.level()) return;
        Standing s = new Standing(Rule.REBEL, 0, p.level().getGameTime(), 0, 0);
        s.skill = i;
        s.themis = i.getSkill() instanceof NewOrderSkill n && n.isThemis();
        s.mastery = NUSkill.masteryFrac(i);
        hit(p, t, s, SkillDamage.Kind.MAGIC);
        NewOrderRuntime.deed(p, "not_yours");
        NewOrderRuntime.fx(p, t, t.position(), t.position(), Rule.REBEL, OrderRules.FX_HIT, 24, 1.2, p.getRandom().nextLong());
        p.sendSystemMessage(SkillMsg.t("neworder.rebelled", "%s reached for %s. It turns on them.", t.getDisplayName(), i.getSkill().getName()).withStyle(ChatFormatting.GOLD));
        if (!(t instanceof ServerPlayer foe)) { com.newuniverse.nusmp.book.EnergyBridge.effect(t, "anti_skill", BalanceLaw.isBoss(t) ? 200 : 1200, 0); return; }
        var kept = foe.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);        // survives death and logging out
        kept.putUUID(THIEF, p.getUUID());
        foe.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        hold(foe, true);
    }

    private static boolean thief(ServerPlayer p) { return p.getPersistentData().contains(Player.PERSISTED_NBT_TAG) && p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).hasUUID(THIEF); }

    private static void hold(ServerPlayer foe, boolean ask) {
        com.newuniverse.nusmp.book.EnergyBridge.effect(foe, "anti_skill", 100, 0);
        if (ask) foe.sendSystemMessage(SkillMsg.t("neworder.give_back", "New Order is not yours. Every skill you have is gone until you give it back.").withStyle(ChatFormatting.RED).append(" ")
                .append(SkillMsg.t("neworder.give_back_button", "[Give back New Order]").withStyle(st -> st.withColor(ChatFormatting.GOLD).withUnderlined(true).withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/neworder giveback")))));
    }

    /** Every two seconds: a thief stays without skills; the button comes again every thirty. One tag lookup for everybody else. */
    public static void onThief(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 0 || !thief(p)) return;
        if (OrderConfig.enabled(p.level()) && OrderConfig.rebel()) hold(p, p.tickCount % 600 == 0); else giveBack(p);
    }

    /** The thief lets go (the chat button, {@code /neworder giveback}): their skills return. False = they hold nothing. */
    public static boolean giveBack(ServerPlayer foe) {
        if (!thief(foe)) return false;
        var kept = foe.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        ServerPlayer owner = foe.server.getPlayerList().getPlayer(kept.getUUID(THIEF));
        kept.remove(THIEF);
        net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("tensura", "anti_skill")).ifPresent(foe::removeEffect);
        foe.sendSystemMessage(SkillMsg.t("neworder.gave_back", "You let go. Your skills are yours again.").withStyle(ChatFormatting.GREEN));
        if (owner != null) owner.sendSystemMessage(SkillMsg.t("neworder.returned", "%s let go of your New Order.", foe.getDisplayName()).withStyle(ChatFormatting.GREEN));
        return true;
    }

    // ------------------------------------------------------------------ the game's events
    private static boolean marked(LivingEntity e, String key, int most) {
        if (!e.getPersistentData().contains(key)) return false;
        long left = e.getPersistentData().getLong(key) - e.level().getGameTime();
        return left > 0 && left <= most;
    }

    public static void onIncoming(LivingIncomingDamageEvent e) {
        LivingEntity who = e.getEntity();
        if (who.level().isClientSide || NewOrderRuntime.idle()) return;
        var src = e.getSource();
        Standing hazard = NewOrderRuntime.get(who, Rule.HAZARD);
        if (hazard != null && src.is(hazard.shape == 0 ? DamageTypeTags.IS_FIRE : hazard.shape == 1 ? DamageTypeTags.IS_FREEZING : DamageTypeTags.IS_DROWNING)) { e.setCanceled(true); return; }
        if (src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Standing body = NewOrderRuntime.get(who, Rule.BODY);
        double left = OrderRules.left(body != null && body.is(BodyShape.TOUGH) ? body.amount : 0, marked(who, SAFE, 25));
        if (left < 1.0) e.setAmount((float) (e.getAmount() * left));
        if (!echoing && src.getEntity() instanceof LivingEntity striker && striker == src.getDirectEntity()) {
            ServerPlayer p = lawmaker(striker, OrderRules.STRIKING);
            if (p != null) SpellRuntime.later(p.serverLevel(), 1, () -> { if (striker.isAlive()) punish(p, striker); });
        }
    }

    /** The hand's own damage (1) plus what the weapon adds to it. */
    private static double blade(net.minecraft.world.item.ItemStack stack) {
        double[] sum = {1.0};
        stack.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) sum[0] += modifier.amount();
        });
        return sum[0];
    }

    /** The flag swords take turns: one blow at the nearest foe in sight within reach, never more than {@code swords} a second. One small search a turn. */
    private static void swords(ServerPlayer p, Standing s, long now) {
        if (now < s.next) return;
        s.next = now + OrderRules.swordGap((int) s.radius);
        for (LivingEntity foe : SkillTargets.foes(p, p.position(), OrderRules.SWORD_REACH)) {
            if (!p.hasLineOfSight(foe)) continue;
            float raw = (float) (s.amount * OrderRules.swordShare(s.themis, s.mastery) * OrderConfig.power());
            if (raw <= 0) return;
            foe.invulnerableTime = 0;                                               // the swords take turns faster than a hit protects
            echoing = true;
            try {
                var instance = s.skill;
                if (!s.themis) SkillDamage.hit(p, foe, raw, s.mastery, SkillDamage.Kind.ATTACK, instance);
                else {
                    float dealt = BalanceLaw.damage(p, foe, (float) (raw * com.newuniverse.nusmp.NUConfig.DM_DAMAGE_MULT.get()), s.mastery, UltimateClass.LORD);
                    if (dealt > 0) foe.hurt(SkillDamage.source(p, SkillDamage.Kind.ATTACK, s.skill), dealt);
                }
            } finally { echoing = false; }
            NewOrderRuntime.fx(p, null, foe.position(), p.position(), s.rule, OrderRules.FX_HIT, 12, 1.0, p.getRandom().nextLong());
            return;
        }
    }

    /** Weapon: a blow with the named weapon is followed by a second one, at most twice a second, half as strong with a Strong body. */
    public static void onDamaged(LivingDamageEvent.Post e) {
        if (echoing || OrderConfig.flagSwords() || NewOrderRuntime.idle() || !(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p || !e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        Standing s = NewOrderRuntime.get(p, Rule.WEAPON);
        long now = p.level().getGameTime();
        if (s == null || now < s.next || p.getMainHandItem().isEmpty() || p.getMainHandItem() != s.weapon) return;
        s.next = now + OrderRules.ECHO_GAP_TICKS;
        LivingEntity foe = e.getEntity();
        Standing body = NewOrderRuntime.get(p, Rule.BODY);
        SpellRuntime.later(p.serverLevel(), 4, () -> {
            if (!foe.isAlive() || NewOrderRuntime.get(p, Rule.WEAPON) != s) return;
            foe.invulnerableTime = 0;
            echoing = true;
            try { hit(p, foe, s, SkillDamage.Kind.ATTACK, body != null && body.is(BodyShape.STRONG) ? 0.5 : 1.0); } finally { echoing = false; }
            NewOrderRuntime.fx(p, null, foe.position(), p.position(), s.rule, OrderRules.FX_HIT, 12, 1.1 /* not a whole number: the old blades of light */, p.getRandom().nextLong());
        });
    }

    public static void onFall(LivingFallEvent e) {
        Standing s = NewOrderRuntime.get(e.getEntity(), Rule.BODY);
        if (s != null && s.is(BodyShape.SWIFT)) e.setDamageMultiplier(0f);
        else e.setDamageMultiplier(e.getDamageMultiplier() * sturdy(e.getEntity()));
    }

    public static void onKnockback(net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent e) { e.setStrength(e.getStrength() * sturdy(e.getEntity())); }

    /** The true passive: what is left of a fall or a knockback for one who owns New Order (half) or Themis (a quarter). */
    private static float sturdy(LivingEntity who) {
        if (!(who instanceof ServerPlayer p) || !OrderConfig.enabled(p.level())) return 1f;
        ManasSkillInstance i = NewOrderRuntime.order(p);
        return i == null ? 1f : i.getSkill() instanceof NewOrderSkill n && n.isThemis() ? 0.25f : 0.5f;
    }

    public static void onHeal(LivingHealEvent e) {
        LivingEntity who = e.getEntity();
        if (NewOrderRuntime.idle() || who.level().isClientSide) return;
        if (marked(who, HEAL_CUT, OrderRules.ticks(Rule.HEAL_CUT, true, 1.0, false))) e.setAmount((float) (e.getAmount() * OrderRules.HEAL_LEFT));
        if (stealing || !marked(who, NO_HEAL, 25)) return;
        e.setCanceled(true);
        if (!who.getPersistentData().hasUUID(HEAL_THIEF) || !(who.level().getPlayerByUUID(who.getPersistentData().getUUID(HEAL_THIEF)) instanceof ServerPlayer p) || !p.isAlive()) return;
        stealing = true;                                                                // stolen healing is never stolen back: two such domes would never end
        try { p.heal((float) (e.getAmount() * OrderRules.STOLEN_SHARE)); } finally { stealing = false; }
    }

    /** Refuse: the next harmful effect is turned away, once every twenty seconds. */
    public static void onEffect(MobEffectEvent.Applicable e) {
        Standing s = NewOrderRuntime.get(e.getEntity(), Rule.REFUSE);
        if (s == null || e.getEffectInstance() == null || e.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) return;
        long now = e.getEntity().level().getGameTime();
        if (now < s.next) return;
        s.next = now + OrderRules.REFUSE_EVERY_TICKS;
        e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        ServerPlayer p = (ServerPlayer) e.getEntity();
        NewOrderRuntime.deed(p, "refused");
        NewOrderRuntime.fx(p, p, p.position(), p.position(), s.rule, OrderRules.FX_HIT, 20, 1.2, p.getRandom().nextLong());
    }

    public static void onTeleport(EntityTeleportEvent e) {
        if (e instanceof EntityTeleportEvent.TeleportCommand || e instanceof EntityTeleportEvent.SpreadPlayersCommand) return;       // an admin's word stands over any rule
        if (stopsWarp(e.getEntity())) e.setCanceled(true);
    }

    /** The way to New Order: the player who kills a boss may learn it (rare; the shop never sells it). */
    public static void onDeath(LivingDeathEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer k) {
            var shot = e.getSource().getDirectEntity();
            if (shot != null && shot.getPersistentData().getBoolean(CAUGHT)) NewOrderRuntime.deed(k, "return_to_sender");
            Standing air = NewOrderRuntime.get(k, Rule.VACUUM);
            if (air != null && e.getEntity().position().distanceToSqr(air.at) <= air.radius * air.radius) NewOrderRuntime.deed(k, "hold_breath");
        }
        double chance = OrderConfig.bossDropPercent();
        if (chance <= 0 || !(e.getSource().getEntity() instanceof ServerPlayer p) || !BalanceLaw.isBoss(e.getEntity()) || e.getEntity() instanceof Player || !OrderConfig.enabled(p.level())) return;
        if (p.getRandom().nextDouble() * 100.0 >= chance) return;
        var skills = SkillAPI.getSkillsFrom(p);
        if (skills.getSkill(NUSkills.NEW_ORDER.getId()).isPresent() || skills.getSkill(NUSkills.THEMIS.getId()).isPresent()) return;
        ManasSkillInstance learned = NUSkills.NEW_ORDER.get().createDefaultInstance();
        skills.learnSkill(learned, SkillMsg.t("neworder.learned", "The fallen one leaves its word to you: New Order.").withStyle(ChatFormatting.GOLD));
    }
}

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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

    private static final ResourceLocation HEAVY = id("heavy"), GROUNDED = id("grounded"), FOOTING = id("footing");
    private static final String HEAL_CUT = "nusmp_order_heal_cut", SAFE = "nusmp_order_safe", PUNISHED = "nusmp_order_punished", FREE_WARP = "nusmp_order_free_warp";
    private static final int SHOTS = 32;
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
            }
            case VACUUM -> { s.radius = OrderRules.vacuumRadius(s.mastery); s.at = DMUtil.lookPoint(p, OrderRules.VACUUM_RANGE); }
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
                List<Projectile> near = shots(p, p.position(), OrderRules.SHOT_REACH, true);
                if (near.isEmpty()) return SkillMsg.t("neworder.no_shot", "There is no shot to name.");
                Projectile first = near.get(0);
                s.shots = near.stream().filter(q -> q.getType() == first.getType() && q.getOwner() == first.getOwner()).limit(OrderRules.VOLLEY_SHOTS).toList();
            }
            case CATCH -> {
                List<Projectile> near = shots(p, p.position(), OrderRules.SHOT_REACH, false);
                if (near.isEmpty()) return SkillMsg.t("neworder.no_shot", "There is no shot to name.");
                if (near.get(0).getBbWidth() > OrderRules.SHOT_MAX_SIZE) return SkillMsg.t("neworder.too_big", "This is too big to catch.");
                s.shots = new ArrayList<>(List.of(near.get(0)));
            }
            default -> { }
        }
        return null;
    }

    /** The shots in flight round a point, nearest first: ours (the owner's and the allies') or theirs. */
    private static List<Projectile> shots(ServerPlayer p, Vec3 at, double radius, boolean ours) {
        List<Projectile> found = p.serverLevel().getEntitiesOfClass(Projectile.class, new AABB(at, at).inflate(radius), q -> q.isAlive() && q.getDeltaMovement().lengthSqr() > 0.01 && mine(p, q) == ours);
        found.sort(Comparator.comparingDouble(q -> q.distanceToSqr(at)));
        return found.size() > SHOTS ? found.subList(0, SHOTS) : found;
    }

    private static boolean mine(ServerPlayer p, Projectile q) { return q.getOwner() instanceof LivingEntity o && friend(p, o); }

    private static boolean friend(ServerPlayer p, LivingEntity e) { return e == p || SkillTargets.isOwnedBy(e, p.getUUID()) || p.isAlliedTo(e) || e instanceof Player o && !p.canHarmPlayer(o); }

    // ------------------------------------------------------------------ the first moment
    static void start(ServerPlayer p, Standing s) {
        ServerLevel level = p.serverLevel();
        switch (s.rule) {
            case BIND -> BalanceLaw.beginControl(p);
            case HEAL_CUT -> s.target.getPersistentData().putLong(HEAL_CUT, s.end);
            case VOLLEY -> {
                LivingEntity foe = SkillTargets.lookFoe(p, 40);
                Vec3 to = foe != null ? foe.getBoundingBox().getCenter() : DMUtil.lookPoint(p, 40);
                for (Projectile q : s.shots) turn(q, to, 1.0);
            }
            case CATCH -> {
                Projectile first = s.shots.get(0);
                if (first instanceof AbstractArrow lead) for (Projectile q : shots(p, p.position(), OrderRules.SHOT_REACH, true)) {
                    if (s.shots.size() > OrderRules.JOINED_SHOTS) break;
                    if (!(q instanceof AbstractArrow a)) continue;
                    s.shots.add(a);
                    lead.setBaseDamage(lead.getBaseDamage() + a.getBaseDamage());
                    a.discard();
                }
                s.shots = List.of(first);
                s.radius = Math.max(0.6, first.getBbWidth());
            }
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
            case BIND -> { return watch(p, s); }
            case HEAL_CUT -> { return s.target.isAlive(); }
            case GIANT -> { if (p.swinging && p.swingTime <= 1 && now >= s.next) fist(p, s, now); }
            case CATCH -> {
                Projectile q = s.shots.get(0);
                if (!q.isAlive()) return false;
                q.setDeltaMovement(Vec3.ZERO);
                q.setPos(p.getEyePosition().add(p.getViewVector(1.0F).scale(1.4)));
                q.hurtMarked = true;
            }
            case WALL -> { if ((now & 1) == 0) return wall(p, s); }
            case FOOTING -> footing(p, s, now);
            default -> { }
        }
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
            for (LivingEntity foe : SkillTargets.foes(p, at, OrderRules.GIANT_HIT)) hit(p, foe, s, SkillDamage.Kind.ATTACK);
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

    /** The air is a floor: no weight while you step off an edge or onto water, six seconds at a time; sneak to come down. Gravity is a synced attribute, so the player's own game moves them smoothly. */
    private static void footing(ServerPlayer p, Standing s, long now) {
        double dy = p.getY() - s.lastY;
        s.lastY = p.getY();
        if (s.footingSince > 0) {
            if (p.onGround() || p.isShiftKeyDown() || now - s.footingSince > OrderRules.FOOTING_TICKS || p.isFallFlying()) {
                NewOrderRuntime.buff(p, Attributes.GRAVITY, FOOTING, 0);
                s.footingSince = p.onGround() ? 0 : -1;                             // used up: it carries again once you have stood on something
            }
            return;
        }
        if (s.footingSince < 0) { if (p.onGround()) s.footingSince = 0; return; }
        if (p.onGround() || p.isShiftKeyDown() || dy >= -0.01 || p.getAbilities().flying || p.isInWater()) return;
        var level = p.level();
        var below = p.blockPosition().below();
        boolean overWater = !level.getFluidState(below).isEmpty() && p.getY() - below.getY() < 1.3;
        if (!overWater) for (int k = 0; k < 3; k++) if (!level.getBlockState(below.below(k)).getCollisionShape(level, below.below(k)).isEmpty()) return;      // an ordinary jump or step
        s.footingSince = now;
        NewOrderRuntime.buff(p, Attributes.GRAVITY, FOOTING, -1);
        p.setDeltaMovement(p.getDeltaMovement().multiply(1, 0, 1));
        p.fallDistance = 0;
        p.hurtMarked = true;
    }

    // ------------------------------------------------------------------ once a second
    static void second(ServerPlayer p, Standing s, long now) {
        switch (s.rule) {
            case BODY -> { if (s.is(BodyShape.MEND) && now > s.start && (now - s.start) % OrderRules.MEND_TICKS == 0) BalanceLaw.heal(p, (float) (p.getMaxHealth() * s.amount)); }
            case VACUUM -> vacuum(p, s, now);
            case SLICK -> { for (LivingEntity foe : SkillTargets.foes(p, s.at, s.radius)) if (foe.onGround()) foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, false, true), p); }
            case GRAVITY -> gravity(p, s);
            case SANCTUARY -> {
                int n = 0;
                for (LivingEntity ally : SkillTargets.alliesAround(p, p.position(), OrderRules.SANCTUARY_RADIUS)) {
                    if (!friend(p, ally)) continue;
                    if (n++ >= OrderRules.SANCTUARY_ALLIES) break;
                    ally.getPersistentData().putLong(SAFE, p.level().getGameTime() + 25);
                }
            }
            default -> { }
        }
    }

    /** No air: fires on creatures go out; after two seconds everything that breathes is hurt once a second, the speaker too. */
    private static void vacuum(ServerPlayer p, Standing s, long now) {
        boolean choke = now - s.start >= OrderRules.VACUUM_GRACE_TICKS;
        for (LivingEntity foe : SkillTargets.foes(p, s.at, s.radius)) {
            foe.clearFire();
            if (choke && !foe.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER)) hit(p, foe, s, SkillDamage.Kind.MAGIC);
        }
        if (p.position().distanceToSqr(s.at) > s.radius * s.radius) return;
        p.clearFire();
        if (choke) p.hurt(p.damageSources().drown(), (float) OrderRules.VACUUM_RAW);
    }

    private static void gravity(ServerPlayer p, Standing s) {
        Set<LivingEntity> now = new HashSet<>(SkillTargets.foes(p, s.at, s.radius));
        for (LivingEntity old : s.touched) if (!now.contains(old)) light(old);
        for (LivingEntity foe : now) {
            NewOrderRuntime.buff(foe, Attributes.GRAVITY, HEAVY, 1.0);
            NewOrderRuntime.buff(foe, Attributes.JUMP_STRENGTH, GROUNDED, -1.0);
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0, false, false, true), p);
            if (foe.onGround()) continue;
            foe.setDeltaMovement(foe.getDeltaMovement().x * 0.5, Math.min(foe.getDeltaMovement().y, -0.8), foe.getDeltaMovement().z * 0.5);
            foe.hurtMarked = true;
        }
        s.touched = now;
    }

    private static void light(LivingEntity e) { NewOrderRuntime.buff(e, Attributes.GRAVITY, HEAVY, 0); NewOrderRuntime.buff(e, Attributes.JUMP_STRENGTH, GROUNDED, 0); }

    // ------------------------------------------------------------------ the end
    static void stop(ServerPlayer p, Standing s) {
        for (LivingEntity e : s.touched) light(e);
        s.touched = Set.of();
        if (s.rule == Rule.FOOTING) NewOrderRuntime.buff(p, Attributes.GRAVITY, FOOTING, 0);
        if (s.rule == Rule.HEAL_CUT) s.target.getPersistentData().remove(HEAL_CUT);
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

    /** The price of breaking the ban, at most once every three seconds: the blow, and one short slow (a boss takes only the blow). */
    private static void punish(ServerPlayer p, LivingEntity who) {
        Standing s = NewOrderRuntime.get(p, Rule.WORLD);
        long now = who.level().getGameTime(), ready = who.getPersistentData().getLong(PUNISHED);
        if (s == null || now < ready && ready - now <= OrderRules.PUNISH_GAP_TICKS) return;
        who.getPersistentData().putLong(PUNISHED, now + OrderRules.PUNISH_GAP_TICKS);
        hit(p, who, s, SkillDamage.Kind.MAGIC);
        if (!BalanceLaw.isBoss(who)) who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BalanceLaw.controlTicks(who, 30), 2, false, false, true), p);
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
    /** Tensura asks this before a skill is taken: the victim, the thief, true for a theft (false = only a copy), the skill. */
    public static EventResult onPlunder(Entity victim, Entity thief, boolean steal, Changeable<ManasSkill> skill) {
        if (!steal || !(victim instanceof ServerPlayer p) || !(skill.get() instanceof NewOrderSkill)) return EventResult.pass();
        Standing s = NewOrderRuntime.get(p, Rule.REBEL);
        if (s == null || !OrderConfig.enabled(p.level()) || !OrderConfig.rebel()) return EventResult.pass();
        s.skill.getOrCreateTag().putLong(NewOrderRuntime.QUIET, p.level().getGameTime() + OrderRules.REBEL_QUIET_TICKS);
        s.skill.markDirty();
        SkillUtil.actionbar(p, SkillMsg.t("neworder.rebelled", "New Order turns on the thief.").withStyle(ChatFormatting.GOLD));
        SpellRuntime.later(p.serverLevel(), 1, () -> {
            NewOrderRuntime.done(p, s);
            if (!(thief instanceof LivingEntity t) || !t.isAlive() || t.level() != p.level()) return;
            hit(p, t, s, SkillDamage.Kind.MAGIC);
            NewOrderRuntime.fx(p, t, t.position(), t.position(), Rule.REBEL, OrderRules.FX_HIT, 24, 1.2, p.getRandom().nextLong());
        });
        return EventResult.interruptFalse();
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

    /** Weapon: a blow with the named weapon is followed by a second one, at most twice a second, half as strong with a Strong body. */
    public static void onDamaged(LivingDamageEvent.Post e) {
        if (echoing || NewOrderRuntime.idle() || !(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p || !e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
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
            NewOrderRuntime.fx(p, null, foe.position(), p.position(), s.rule, OrderRules.FX_HIT, 12, 1.0, p.getRandom().nextLong());
        });
    }

    public static void onFall(LivingFallEvent e) {
        Standing s = NewOrderRuntime.get(e.getEntity(), Rule.BODY);
        if (s != null && s.is(BodyShape.SWIFT)) e.setDamageMultiplier(0f);
    }

    public static void onHeal(LivingHealEvent e) {
        if (!NewOrderRuntime.idle() && !e.getEntity().level().isClientSide && marked(e.getEntity(), HEAL_CUT, 400)) e.setAmount((float) (e.getAmount() * OrderRules.HEAL_LEFT));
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
        NewOrderRuntime.fx(p, p, p.position(), p.position(), s.rule, OrderRules.FX_HIT, 20, 1.2, p.getRandom().nextLong());
    }

    public static void onTeleport(EntityTeleportEvent e) {
        if (e instanceof EntityTeleportEvent.TeleportCommand || e instanceof EntityTeleportEvent.SpreadPlayersCommand) return;       // an admin's word stands over any rule
        if (stopsWarp(e.getEntity())) e.setCanceled(true);
    }

    /** The way to New Order: the player who kills a boss may learn it (rare; the shop never sells it). */
    public static void onDeath(LivingDeathEvent e) {
        double chance = OrderConfig.bossDropPercent();
        if (chance <= 0 || !(e.getSource().getEntity() instanceof ServerPlayer p) || !BalanceLaw.isBoss(e.getEntity()) || e.getEntity() instanceof Player || !OrderConfig.enabled(p.level())) return;
        if (p.getRandom().nextDouble() * 100.0 >= chance) return;
        var skills = SkillAPI.getSkillsFrom(p);
        if (skills.getSkill(NUSkills.NEW_ORDER.getId()).isPresent() || skills.getSkill(NUSkills.THEMIS.getId()).isPresent()) return;
        ManasSkillInstance learned = NUSkills.NEW_ORDER.get().createDefaultInstance();
        skills.learnSkill(learned, SkillMsg.t("neworder.learned", "The fallen one leaves its word to you: New Order.").withStyle(ChatFormatting.GOLD));
    }
}

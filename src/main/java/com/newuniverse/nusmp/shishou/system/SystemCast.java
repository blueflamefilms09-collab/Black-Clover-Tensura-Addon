package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the server side of the node casts (Inferno Burst, Convergence, Dimension Jump, Dimension Sword, Core Pierce, Guardian Armour; design section 6). One press = one cast: checks the node and the release lock
 * ({@link SystemCastRules#unlocked}), the rest of that cast, then spends Authority (nothing is spent when a cast has no target). Per cast at most one entity query and {@link SystemCastRules.Cast#cap} hits, one effect
 * packet burst of at most 4 shapes; per-player rests are keyed by UUID and dropped at logout.
 */
final class SystemCast {
    private SystemCast() {}

    private static final Map<UUID, long[]> READY = new HashMap<>();
    /** Lane shinso-ui: game tick until which Parallel Thought / High-Speed Thought shorten the rests, and the form each wielder wears (per UUID, dropped at logout). */
    private static final Map<UUID, Long> PARALLEL_UNTIL = new HashMap<>(), FAST_UNTIL = new HashMap<>();
    private static final Map<UUID, Integer> FORM = new HashMap<>();

    static void forget(UUID id) { ANCHOR.remove(id); READY.remove(id); PARALLEL_UNTIL.remove(id); FAST_UNTIL.remove(id); FORM.remove(id); }
    static void clear() { ANCHOR.clear(); READY.clear(); PARALLEL_UNTIL.clear(); FAST_UNTIL.clear(); FORM.clear(); }

    private static void say(ServerPlayer p, String text, ChatFormatting c) { p.displayClientMessage(Component.literal(text).withStyle(c), true); }

    /** Runs cast {@code index} for the wielder {@code p}. The caller has checked that p is the wielder and rate limited the press. */
    static void run(ServerPlayer p, int index) { exec(p, index, false); }

    /** {@code free}: she is in control (Authority Transfer): no Authority is charged, no lock applies and the rest is a third as long, so she can fight for the wielder. */
    static boolean exec(ServerPlayer p, int index, boolean free) {
        SystemCastRules.Cast c = SystemCastRules.Cast.byIndex(index);
        MinecraftServer server = p.getServer();
        if (c == null || server == null || !(p.level() instanceof ServerLevel sl)) return false;
        if (c.passive()) { if (!free) say(p, "《" + c.english + " is the armour form's passive now: take the armour form.》", ChatFormatting.GRAY); return false; }
        SystemState s = SystemData.get(server).state();
        long now = sl.getGameTime();
        if (!free && !SystemCastRules.unlocked(com.newuniverse.nusmp.shishou.ShishouConfig.lockCasts(), s.has(c.node), s.stage(), s.released(now))) { say(p, SystemCastRules.lockedLine(c, s.has(c.node)), ChatFormatting.GRAY); return false; }
        long[] rest = READY.computeIfAbsent(p.getUUID(), k -> new long[SystemCastRules.Cast.values().length]);
        if (now < rest[c.ordinal()]) { if (!free) say(p, "《" + c.english + " is resting (" + SystemRules.seconds(rest[c.ordinal()] - now) + " s).》", ChatFormatting.GRAY); return false; }
        long price = SystemLibraryRules.discounted(c.cost, s.libLearned(), s.libXp());                                    // lane shinso-ui: the Library's Honed Return etc.
        if (!free && (s.authorityLocked(now) || s.authorityValue(now) < price)) { say(p, "《Not enough Authority for " + c.english + " (" + s.authorityValue(now) + " / " + price + ").》", ChatFormatting.GRAY); return false; }
        Vec3 fxFrom = p.position().add(0, 1.0, 0), fxLook = p.getLookAngle();                                       // the cast's own effect starts where the wielder STOOD (a dash or a jump moves him before the packet is sent)
        boolean did = switch (c) {
            case INFERNO_BURST -> burst(p, sl, c);
            case CONVERGENCE -> convergence(p, sl, c);
            case DIMENSION_JUMP -> jump(p, sl, c);  // shinso-rework: anchor jump (not a copy of Spatial Motion)
            case DIMENSION_SWORD -> sword(p, sl, c);
            case CORE_PIERCE -> pierce(p, sl, c);
            case GUARDIAN_ARMOUR -> armour(p, c);
            case QUICK_ZONE -> quickZone(p, sl, c);
            case FINISHING_FLASH -> flash(p, sl, c, s.released(now));
            case SENSORY -> sensory(p, sl, c);
            case PARALLEL_THOUGHT -> parallel(p, sl, c, rest, now);
            case FORM_CHANGE -> form(p, sl);
            case MANA_DOPPELGANGER -> doppelganger(p, sl, c);
            case SKILL_TAKER -> skillTaker(p, sl, c);
            case HIGH_SPEED_THOUGHT -> highSpeed(p, sl, c, now);
            case HEAVENLY_EYE -> heavenlyEye(p, sl, c);
            case SLOW_SHIELD -> slowShield(p, sl, c);
        };
        if (!did) return false;
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "shinso.cast");                                           // lane shinso-ui advancements (rule 24)
        SystemNet.sendFx(sl, c.ordinal(), fxFrom, fxLook);                          // lane shinso-ui: the cast's own effect (one small packet to players near)
        if (!free) s.spendAuthority(now, price);
        double thought = SystemCastRules.thoughtFactor(PARALLEL_UNTIL.getOrDefault(p.getUUID(), 0L) > now, FAST_UNTIL.getOrDefault(p.getUUID(), 0L) > now);
        rest[c.ordinal()] = now + (int) Math.round(SystemCastRules.restTicks(c, s.has(SystemRules.Node.HIGH_SPEED_THOUGHT)) * thought * SystemLibraryRules.restFactor(s.libLearned(), s.libXp()) * SystemCastRules.masteryRest(s.castMastery(c.ordinal()))) / (free ? 3 : 1);
        if (!free) s.setCastMastery(c.ordinal(), s.castMastery(c.ordinal()) + 1);                                    // a use is a point of mastery
        s.announce("《" + c.english + ".》");
        SystemData.get(server).touch();
        say(p, "《" + c.english + ".》 mastery " + s.castMastery(c.ordinal()) + "%", ChatFormatting.WHITE);
        SystemService.sendView(p, false, 0);
        return true;
    }

    /** She is in control: one decision. Looks at the hostile creatures near the wielder (one query, at most 24 kept) and uses the best cast she has learned, for free. Returns true when she cast something. */
    static boolean autoAct(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel sl)) return false;
        MinecraftServer server = p.getServer();
        if (server == null) return false;
        SystemState s = SystemData.get(server).state();
        List<LivingEntity> foes = near(p, sl, p.position(), 24.0, 24);
        if (foes.isEmpty()) return false;
        boolean boss = false;
        for (LivingEntity f : foes) if (BalanceLaw.isBoss(f)) boss = true;
        SystemCastRules.Cast[] order = {
                                foes.size() >= 4 ? SystemCastRules.Cast.QUICK_ZONE : null,
                foes.size() >= 3 ? SystemCastRules.Cast.INFERNO_BURST : null,
                boss ? SystemCastRules.Cast.CORE_PIERCE : null,
                SystemCastRules.Cast.CONVERGENCE, SystemCastRules.Cast.FINISHING_FLASH, SystemCastRules.Cast.DIMENSION_SWORD, SystemCastRules.Cast.INFERNO_BURST};
        for (SystemCastRules.Cast c : order) {
            if (c == null || !s.has(c.node) || SystemCastRules.autoOff(s.castOff(), c.ordinal())) continue;
            if (exec(p, c.ordinal(), true)) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- helpers
    static boolean wielder(ServerPlayer p) { return SystemService.wielder(p); }

    static float hit(ServerPlayer p, ServerLevel sl, LivingEntity t, double raw) {
        if (p.getServer() != null) raw *= 1.0 + SystemLibraryRules.damageBoost(SystemData.get(p.getServer()).state().libLearned(), SystemData.get(p.getServer()).state().libXp()) / 100.0;          // the Library's damage books
        float dmg = BalanceLaw.damage(p, t, (float) raw, 0.5);
        if (t instanceof Player) dmg = SystemCastRules.playerCapped(dmg, t.getMaxHealth());
        if (dmg > 0f) t.hurt(sl.damageSources().playerAttack(p), dmg);
        return dmg;
    }

    static boolean foe(ServerPlayer p, LivingEntity e) { return e != p && e.isAlive() && !e.isAlliedTo(p) && !(e instanceof net.minecraft.world.entity.TamableAnimal t && t.isOwnedBy(p)); }

    /** The creature the wielder looks at (best match along the look line), or null. One query. */
    private static LivingEntity lookTarget(ServerPlayer p, ServerLevel sl, double range) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        AABB box = new AABB(eye, eye.add(look.scale(range))).inflate(2.0);
        LivingEntity best = null;
        double bestDot = 0.93;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> foe(p, x))) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > range || d < 1e-3) continue;
            double dot = to.scale(1.0 / d).dot(look);
            if (dot > bestDot) { bestDot = dot; best = e; }
        }
        if (best == null) {                                                                               // nothing exactly in the line of sight: she picks the nearest foe in reach
            double nearest = range * range;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), x -> foe(p, x))) {
                double d = e.distanceToSqr(p);
                if (d < nearest) { nearest = d; best = e; }
            }
        }
        return best;
    }

    private static List<LivingEntity> near(ServerPlayer p, ServerLevel sl, Vec3 centre, double r, int cap) {
        List<LivingEntity> all = sl.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(r), x -> foe(p, x) && x.position().distanceToSqr(centre) <= r * r);
        return all.size() > cap ? all.subList(0, cap) : all;
    }

    // ---------------------------------------------------------------- the casts
    private static boolean burst(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        Vec3 at = p.position();
        for (LivingEntity t : near(p, sl, at, c.range, c.cap)) hit(p, sl, t, c.raw);
        VfxSpawn.send(sl, VfxShape.FLAME_EXPLOSION, at.add(0, 1, 0), at.add(0, 1, 0), 0xFFFFC93C, 40, 3.0f);
        sl.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
        return true;
    }

    private static boolean convergence(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        LivingEntity t = lookTarget(p, sl, 32.0);
        if (t == null) { say(p, "《No target in sight.》", ChatFormatting.GRAY); return false; }
        Vec3 at = t.position();
        for (LivingEntity v : near(p, sl, at, c.range, c.cap)) hit(p, sl, v, c.raw);                       // five copies, five spells, one point: one combined hit per target
        Vec3 core = at.add(0, 1, 0);
        VfxSpawn.send(sl, VfxShape.MAGIC_CIRCLE, at.add(0, 0.05, 0), at.add(0, 1.05, 0), 0xFFFF2A2A, 40, 2.4f);                     // the red magic circle the five spells converge on (clip, S2 ep 5)
        for (int i = 0; i < 5; i++) {                                                                                 // five translucent copies, each firing in orange-red and golden flame
            double a = i * Math.PI * 2 / 5;
            Vec3 from = at.add(Math.cos(a) * 5, 3.2, Math.sin(a) * 5);
            VfxSpawn.send(sl, VfxShape.FIRE_SPEAR, from, core, i % 2 == 0 ? 0xFFFF4500 : 0xFFFFC93C, 28, 1.9f);
        }
        VfxSpawn.send(sl, VfxShape.WEAPON_CONSTRUCTS, at.add(0, 1.2, 0), core, 0xFFBFE8FF, 24, 1.2f);                    // the sword copies, white-blue, round the target
        return true;
    }

    /** Dimension Jump (rework, novel ch 81): the first cast sets an anchor where the wielder stands; the next cast within {@link #ANCHOR_RANGE} blocks in the same dimension jumps back to it. One map per UUID, dropped at logout. */
    static final double ANCHOR_RANGE = 128.0;
    private static final Map<UUID, Object[]> ANCHOR = new HashMap<>();

    private static boolean jump(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        Object[] a = ANCHOR.get(p.getUUID());
        Vec3 now = p.position();
        if (a == null || a[0] != sl.dimension() || ((Vec3) a[1]).distanceToSqr(now) > ANCHOR_RANGE * ANCHOR_RANGE) {
            ANCHOR.put(p.getUUID(), new Object[]{sl.dimension(), now});
            VfxSpawn.send(sl, VfxShape.SPACE_PORTAL, now.add(0, 1, 0), now.add(0, 2, 0), 0xFFFFD700, 30, 1.2f);
            say(p, "《Anchor set. Cast Dimension Jump again to return to it (up to 128 blocks).》", ChatFormatting.GOLD);
            return true;
        }
        Vec3 dest = (Vec3) a[1];
        if (!sl.noCollision(p.getBoundingBox().move(dest.subtract(now)))) { ANCHOR.remove(p.getUUID()); say(p, "《The anchor is blocked. It is cleared.》", ChatFormatting.GRAY); return false; }
        VfxSpawn.send(sl, VfxShape.SPACE_PORTAL, now.add(0, 1, 0), now.add(0, 2, 0), 0xFFFFD700, 20, 1.2f);
        p.teleportTo(dest.x, dest.y, dest.z);
        p.fallDistance = 0.0f;
        VfxSpawn.send(sl, VfxShape.SPACE_PORTAL, dest.add(0, 1, 0), dest.add(0, 2, 0), 0xFFFFD700, 20, 1.2f);
        ANCHOR.remove(p.getUUID());
        return true;
    }

    /** Finishing Flash (rework): the wielder dashes along the look line (at most 12 blocks, stops at a wall) and everything within 1.5 blocks of the line takes one cut, up to 8; twice as hard while Potential Release runs. One query. */
    private static boolean flash(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c, boolean released) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        double len = c.range;
        net.minecraft.world.phys.BlockHitResult wall = sl.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(look.scale(len)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) len = Math.max(0.0, eye.distanceTo(wall.getLocation()) - 0.6);
        int n = 0;
        double raw = c.raw * (released ? 2.0 : 1.0);
        for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye.add(look.scale(len))).inflate(1.5), x -> foe(p, x))) {
            if (n >= c.cap) break;
            Vec3 pt = t.getBoundingBox().getCenter();
            double along = pt.subtract(eye).dot(look);
            if (along < 0 || along > len || pt.distanceToSqr(eye.add(look.scale(along))) > 2.25) continue;
            hit(p, sl, t, raw);
            n++;
        }
        Vec3 from = p.position().add(0, 1, 0);
        for (double d = len; d >= 1.0; d -= 0.5) {                                                         // land at the farthest free spot of the line
            Vec3 shift = look.scale(d).multiply(1, 0, 1);
            if (sl.noCollision(p.getBoundingBox().move(shift)) && sl.getWorldBorder().isWithinBounds(p.getBoundingBox().move(shift))) { p.teleportTo(p.getX() + shift.x, p.getY(), p.getZ() + shift.z); break; }
        }
        sl.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.6f);
        return true;
    }

    private static boolean sword(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle(), end = eye.add(look.scale(c.range));
        int n = 0;
        for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1.5), x -> foe(p, x))) {
            if (n >= c.cap) break;
            Vec3 pt = t.getBoundingBox().getCenter();
            double along = pt.subtract(eye).dot(look);
            if (along < 0 || along > c.range || pt.distanceToSqr(eye.add(look.scale(along))) > 2.25) continue;     // within 1.5 blocks of the line
            hit(p, sl, t, c.raw);
            n++;
        }
        // a summoned blade of space: a gate opens before the wielder, spectral swords hang in it, one rift per 8 blocks cuts along the line (at most 3 rifts + 1 gate = 4 shapes; the swords themselves are drawn by the client)
        Vec3 gate = eye.add(look.scale(1.8));
        VfxSpawn.send(sl, VfxShape.SPACE_PORTAL, gate, gate.add(look), 0xFFFFE9A8, 24, 1.6f);
        for (int i = 1; i <= 3; i++) { Vec3 pt = eye.add(look.scale(c.range * i / 3.0)); VfxSpawn.send(sl, VfxShape.SPATIAL_RIFT, pt, pt.add(look), 0xFFFFF4C2, 14, 1.0f); }
        sl.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 0.9f, 1.6f);
        return true;
    }

    private static boolean pierce(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        LivingEntity t = lookTarget(p, sl, c.range);
        if (t == null) { say(p, "《No core in sight.》", ChatFormatting.GRAY); return false; }
        double mine = 0.0, theirs = 0.0;
        try {
            IExistence me = TensuraStorages.getExistenceFrom(p), tg = TensuraStorages.getExistenceFrom(t);
            if (me != null) mine = me.getEP();
            if (tg != null) theirs = tg.getEP();
        } catch (RuntimeException | LinkageError e) { mine = 0.0; }
        double share = SystemCastRules.pierceShare(SystemCastRules.epRatio(theirs, mine), BalanceLaw.isBoss(t), t instanceof Player);
        if (share <= 0.0) { say(p, "《Target exceeds my authority. Forgive me.》", ChatFormatting.RED); return true; }          // it still costs: she tried
        float amount = (float) (t.getMaxHealth() * share);
        t.hurt(t instanceof Player ? sl.damageSources().playerAttack(p) : sl.damageSources().genericKill(), amount);
        Vec3 at = t.position().add(0, t.getBbHeight() / 2, 0);
        VfxSpawn.send(sl, VfxShape.LIGHTNING_SPEAR, p.getEyePosition().add(p.getLookAngle().scale(0.8)), at, 0xFFFFFFFF, 10, 1.0f);   // a lance of light flies to the core
        VfxSpawn.send(sl, VfxShape.SPATIAL_RIFT, at, at.add(0, 0, 1), 0xFFFFE9A8, 20, 0.9f);                                      // and the core is cut out of the space it sits in
        sl.playSound(null, t.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.7f, 1.8f);
        return true;
    }

    /** Shinso Sensory: a custom Analytical Appraisal of the creature in sight, one chat block, no damage. */
    private static boolean sensory(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        LivingEntity t = lookTarget(p, sl, c.range);
        if (t == null) { say(p, "《Nothing in sight to sense.》", ChatFormatting.GRAY); return false; }
        double ep = 0.0;
        try { IExistence tg = TensuraStorages.getExistenceFrom(t); if (tg != null) ep = tg.getEP(); } catch (RuntimeException | LinkageError e) { ep = 0.0; }
        double atk = t.getAttributes().hasAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) ? t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) : 0.0;
        int lvl = com.newuniverse.nusmp.shishou.ShishouAppraisal.levelish(t.getMaxHealth(), atk, t.getArmorValue());
        int weak = com.newuniverse.nusmp.shishou.ShishouAppraisal.weaknesses(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t.getType()).toString());
        StringBuilder w = new StringBuilder();
        for (int bit = 1; bit <= 32; bit <<= 1) if ((weak & bit) != 0) w.append(w.length() == 0 ? "" : ", ").append(com.newuniverse.nusmp.shishou.ShishouAppraisal.weaknessKey(bit).substring("shishou.element.".length()));
        String line = "《Shinso Sensory》 " + t.getName().getString() + " | HP " + Math.round(t.getHealth()) + "/" + Math.round(t.getMaxHealth()) + " | EP " + Math.round(ep) + " | Level~" + lvl
                + " | Weak: " + (w.length() == 0 ? "none known" : w) + (BalanceLaw.isBoss(t) ? " | BOSS" : "");
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.AQUA));
        Vec3 at = t.position().add(0, t.getBbHeight() / 2, 0);
        VfxSpawn.send(sl, VfxShape.MIRROR_PANE, at, p.getEyePosition(), 0xFF7FE9FF, 30, 1.0f);
        return true;
    }

    private static boolean quickZone(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        List<LivingEntity> hit = near(p, sl, p.position(), c.range, c.cap);
        if (hit.isEmpty()) { say(p, "《Nothing hostile within reach.》", ChatFormatting.GRAY); return false; }
        for (LivingEntity t : hit) {                                                                       // everything near moves, attacks and casts at a fraction of its speed for 8 seconds
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 3, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 160, 3, false, false));
        }
        Vec3 at = p.position().add(0, 0.2, 0);
        VfxSpawn.send(sl, VfxShape.MAGIC_CIRCLE, at, at.add(0, 1, 0), 0xFF9FB3C8, 50, 3.2f);                                  // gold rings spread over the ground: the zone
        return true;
    }

    private static boolean armour(ServerPlayer p, SystemCastRules.Cast c) {
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 2, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 4, false, true));
        // Shishou turns herself into armour and merges with the wielder (VFX follows the wielder; one shape)
        if (p.level() instanceof ServerLevel sl) {
            VfxSpawn.sendFollowing(sl, VfxShape.WATER_DRESS, p, p.position(), 0xFFFFD700, 60, 1.4f);
            sl.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.PLAYERS, 1.0f, 0.7f);
        }
        say(p, "《Shishou merges with the wielder as armour.》", ChatFormatting.GOLD);
        return true;
    }

    // ---------------------------------------------------------------- lane shinso-ui: the five casts of the nodes that had none
    /** Parallel Thought: for 12 seconds every rest is halved and the ones running now are cut in half; a faint speed. One map write, no query. */
    private static boolean parallel(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c, long[] rest, long now) {
        PARALLEL_UNTIL.put(p.getUUID(), now + SystemCastRules.PARALLEL_TICKS);
        for (int i = 0; i < rest.length; i++) if (i != c.ordinal() && rest[i] > now) rest[i] = now + (rest[i] - now) / 2;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SystemCastRules.PARALLEL_TICKS, 0, false, false));
        VfxSpawn.sendFollowing(sl, VfxShape.MIRROR_PANE, p, p.position(), 0xFF9FD8FF, 50, 1.1f);
        sl.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.6f, 1.7f);
        say(p, "《Parallel Thought: two lines of thought. Every cast rests half as long for 12 s.》", ChatFormatting.AQUA);
        return true;
    }

    /** High-Speed Thought: 10 seconds of quick hands (haste, speed) and a further quarter off every rest. */
    private static boolean highSpeed(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c, long now) {
        FAST_UNTIL.put(p.getUUID(), now + SystemCastRules.FAST_TICKS);
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, SystemCastRules.FAST_TICKS, 1, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SystemCastRules.FAST_TICKS, 1, false, false));
        VfxSpawn.sendFollowing(sl, VfxShape.WATER_DRESS, p, p.position(), 0xFFB6F2FF, 40, 1.0f);
        sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 1.9f);
        say(p, "《High-Speed Thought: the world slows to a crawl.》", ChatFormatting.AQUA);
        return true;
    }

    /** Form Transformation: each press changes Shishou into the next form for 30 seconds: Katana (strength), Rapier (speed and haste), Spear (resistance and jump). Effects only, they end by themselves. */
    private static final Map<UUID, com.newuniverse.nusmp.shishou.ShishouForms> WANT = new HashMap<>();

    /** Form Transformation to a chosen form: the same node, rest and Authority as the cast. */
    static void chooseForm(ServerPlayer p, int ordinal) {
        com.newuniverse.nusmp.shishou.ShishouForms f = com.newuniverse.nusmp.shishou.ShishouForms.byOrdinal(ordinal);
        if (f.ordinal() != ordinal) return;
        WANT.put(p.getUUID(), f);
        try { run(p, SystemCastRules.Cast.FORM_CHANGE.ordinal()); } finally { WANT.remove(p.getUUID()); }
    }

    private static boolean form(ServerPlayer p, ServerLevel sl) {
        if (com.newuniverse.nusmp.shishou.ShishouConfig.realForms()) {                                       // shinso rework: a real form change (model, damage, speed, reach)
            com.newuniverse.nusmp.shishou.ShishouForms want = WANT.get(p.getUUID());
            if (want != null ? com.newuniverse.nusmp.shishou.ShishouFormService.set(p, want) : com.newuniverse.nusmp.shishou.ShishouFormService.cycle(p) != null) return true;
            say(p, "《Hold Shishou to change his form.》", ChatFormatting.GRAY);
            return false;
        }
        int f = SystemCastRules.nextForm(FORM.getOrDefault(p.getUUID(), -1));
        FORM.put(p.getUUID(), f);
        List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> formEffects = List.of(MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED, MobEffects.DAMAGE_RESISTANCE, MobEffects.JUMP);
        for (var e : formEffects) p.removeEffect(e);
        switch (f) {
            case 0 -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1, false, true));
            case 1 -> { p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 2, false, true)); p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 600, 1, false, true)); }
            default -> { p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 1, false, true)); p.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 1, false, true)); }
        }
        VfxSpawn.sendFollowing(sl, VfxShape.WEAPON_CONSTRUCTS, p, p.position(), f == 0 ? 0xFFFFE9A8 : f == 1 ? 0xFFB6F2FF : 0xFFCFA8FF, 30, 1.0f);
        sl.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.9f, 1.2f + f * 0.2f);
        say(p, "《Form: " + SystemCastRules.FORMS[f] + " (30 s). Press again for the next form.》", ChatFormatting.GOLD);
        return true;
    }

    /** Doppelganger Creation: three blades of mana, copies of the sword, strike the creature in sight at once (one query). */
    private static boolean doppelganger(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        LivingEntity t = lookTarget(p, sl, c.range);
        if (t == null) { say(p, "《No target in sight for the copies.》", ChatFormatting.GRAY); return false; }
        // shinso-rework: real mana copies on the sword's own clone table (<=4 per cast, <=6 in the world, 5 s, each strikes every 10 ticks for 35 %); no longer three instant hits
        int made = com.newuniverse.nusmp.shishou.ShishouLive.CLONES.spawn(p.getUUID(), t.getUUID(), 3, sl.getGameTime(), com.newuniverse.nusmp.shishou.ShishouRules.CLONE_LIFE, com.newuniverse.nusmp.shishou.ShishouRules.CLONES_PER_CAST, com.newuniverse.nusmp.shishou.ShishouRules.CLONES_GLOBAL);
        if (made <= 0) { say(p, "《Too many copies are alive.》", ChatFormatting.GRAY); return false; }
        Vec3 at = t.position().add(0, t.getBbHeight() / 2, 0);
        for (int k = 0; k < made; k++) {
            double a = k * Math.PI * 2 / 3;
            VfxSpawn.send(sl, VfxShape.WEAPON_CONSTRUCTS, at.add(Math.cos(a) * 3, 1.5, Math.sin(a) * 3), at, 0xFFFFF4C2, 16, 0.9f);
        }
        sl.playSound(null, t.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 0.8f, 1.5f);
        return true;
    }

    /** Skill Taker SP: takes the skill Skill Eater would get from the creature in sight (the steal table, always succeeding, and a borrowed skill of another mod when it has one). Nothing to take = nothing spent. */
    private static boolean skillTaker(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        LivingEntity t = lookTarget(p, sl, c.range);
        if (t == null) { say(p, "《No creature in sight to take a skill from.》", ChatFormatting.GRAY); return false; }
        var data = com.newuniverse.nusmp.shishou.ShishouData.get();
        var rec = data.record();
        String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t.getType()).toString();
        var row = com.newuniverse.nusmp.shishou.ShishouStealTable.lookup(id, t instanceof net.minecraft.world.entity.monster.Creeper k && k.isPowered());
        String got = null;
        if (row != null && rec.learn(row.skill())) got = row.skill().english();
        var borrowed = com.newuniverse.nusmp.shishou.ShishouBorrow.steal(rec, t);
        if (got == null && borrowed != null) got = borrowed.label();
        if (got == null) { say(p, "《" + t.getName().getString() + " has no skill I can take.》", ChatFormatting.GRAY); return false; }
        data.touch();
        Vec3 at = t.position().add(0, t.getBbHeight() / 2, 0);
        VfxSpawn.send(sl, VfxShape.LIGHTNING_SPEAR, at, p.getEyePosition(), 0xFFDA70D6, 20, 1.2f);                     // a purple-magenta beam like a blade (clip)
        sl.playSound(null, t.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9f, 1.3f);
        p.sendSystemMessage(Component.literal("《Skill Taker SP: " + got + " taken from " + t.getName().getString() + ".》").withStyle(ChatFormatting.LIGHT_PURPLE));
        return true;
    }

    // ---------------------------------------------------------------- shinso rework: the two casts the research file names and the code lacked
    /** Heavenly Eye: every creature within 35 blocks (one query, at most 64) glows through walls for 10 s; the strongest of the nearest eight is read out. */
    private static boolean heavenlyEye(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        List<LivingEntity> all = near(p, sl, p.position(), c.range, c.cap);
        if (all.isEmpty()) { say(p, "《Nothing hostile within sight.》", ChatFormatting.GRAY); return false; }
        for (LivingEntity t : all) t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
        LivingEntity best = null; double bestEp = -1.0;
        for (int i = 0; i < Math.min(8, all.size()); i++) {
            double ep = 0.0;
            try { IExistence tg = TensuraStorages.getExistenceFrom(all.get(i)); if (tg != null) ep = tg.getEP(); } catch (RuntimeException | LinkageError e) { ep = 0.0; }
            if (ep > bestEp) { bestEp = ep; best = all.get(i); }
        }
        for (int i = 0; i < Math.min(6, all.size()); i++) VfxSpawn.send(sl, VfxShape.LIGHTNING_SPEAR, p.getEyePosition(), all.get(i).position().add(0, all.get(i).getBbHeight() * 0.8, 0), 0xFFFFFFFF, 14, 0.8f);       // white spikes shoot through the air and pierce them (clip)
        p.sendSystemMessage(Component.literal("《Heavenly Eye》 " + all.size() + " marked" + (best == null ? "" : " | strongest: " + best.getName().getString() + " (EP " + Math.round(bestEp) + (BalanceLaw.isBoss(best) ? ", BOSS" : "") + ")")).withStyle(ChatFormatting.GOLD));
        return true;
    }

    /** Slow Shield: for 6 s, every 5 ticks, the projectiles within 6 blocks of the wielder (not the wielder's own, at most 32 per pulse) lose 60 % of their speed. One zone per cast, one box query per pulse. */
    private static boolean slowShield(ServerPlayer p, ServerLevel sl, SystemCastRules.Cast c) {
        com.newuniverse.nusmp.book.SpellRuntime.zone(sl, 120, 5, age -> {
            if (com.newuniverse.nusmp.book.SpellRuntime.gone(p, sl)) return;
            int n = 0;
            for (net.minecraft.world.entity.projectile.Projectile pr : sl.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, p.getBoundingBox().inflate(c.range), x -> x.getOwner() != p && !x.onGround())) {
                if (n++ >= c.cap) break;
                pr.setDeltaMovement(pr.getDeltaMovement().scale(0.4));
                pr.hurtMarked = true;
            }
        });
        VfxSpawn.sendFollowing(sl, VfxShape.MAGIC_CIRCLE, p, p.position().add(0, 0.1, 0), 0xFF00FFFF, 120, 1.8f);                // a cyan shield glyph round the wielder (clip)
        say(p, "《Slow Shield: projectiles near you crawl for 6 s.》", ChatFormatting.AQUA);
        return true;
    }
}

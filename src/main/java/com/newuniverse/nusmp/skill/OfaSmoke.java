package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.star.StarGame;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Smokescreen, the fourth quirk (opens at 55% mastery): tap for a cloud 6 blocks round (8 s), hold for Full Blast (14 blocks, 12 s), sneak and press to send one ahead.
 * Foes inside are blinded and mobs lose the holder. Rain halves it; an explosion, a Smash or Vacuum blows it away. One cloud a holder, 20 on the server, one search a second each.
 */
public final class OfaSmoke {
    private OfaSmoke() {}

    private record Cloud(ResourceKey<Level> dim, Vec3 at, double r, long since, long until) {
        boolean holds(Level l, Vec3 p) { return l.dimension() == dim && p.distanceToSqr(at) <= r * r; }
    }

    private static final Map<UUID, Cloud> CLOUDS = new HashMap<>();
    private static final int MOST = 20;

    /** A tap or a full blast round the holder; {@code ahead}: sent forward instead. */
    static void cast(ManasSkillInstance inst, ServerPlayer p, boolean full, boolean ahead) {
        long now = p.level().getGameTime();
        CLOUDS.values().removeIf(c -> now > c.until || now < c.since);
        if (inst.onCoolDown(OneForAllSkill.SMOKE)) return;
        if (!CLOUDS.containsKey(p.getUUID()) && CLOUDS.size() >= MOST) { SkillUtil.fail(p, SkillMsg.t("ofa.smoke_full", "Too much smoke in the world.")); return; }
        if (!NUSkill.pay(inst, p, OneForAllSkill.SMOKE, full ? 1200 : 400)) return;
        double r = full ? 14 : ahead ? 4 : 6;
        Vec3 at = ahead ? p.position().add(p.getViewVector(1f).multiply(1, 0, 1).normalize().scale(7)) : p.position();
        if (p.level().isRainingAt(p.blockPosition())) r /= 2;
        Cloud c = new Cloud(p.level().dimension(), at, r, now, now + (full ? 240 : 160));
        CLOUDS.put(p.getUUID(), c);
        NUSkill.cooldown(inst, OneForAllSkill.SMOKE, full ? 800 : 400);
        act(p, c);
        OneForAllSkill.pose(p, full ? "ofa_smoke_big" : "ofa_smoke");
        NusmpEvents.fire(p, "ofa.deed", "smoke");
        NUSkill.grow(inst, p, 1);
    }

    /** Every tick from the player; works once a second. */
    public static void tick(ServerPlayer p) {
        if (CLOUDS.isEmpty()) return;
        Cloud c = CLOUDS.get(p.getUUID());
        if (c == null) return;
        long now = p.level().getGameTime(), age = now - c.since;
        if (!p.isAlive() || c.dim != p.level().dimension() || now > c.until || age < 0 || OneForAllSkill.of(p) == null
                || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId()) || vacuumed(p.serverLevel(), c)) { CLOUDS.remove(p.getUUID()); return; }
        if (age > 0 && age % 20 == 0) act(p, c);
    }

    private static boolean vacuumed(ServerLevel level, Cloud c) {
        for (ServerPlayer o : level.players()) {
            var air = NewOrderRuntime.get(o, com.newuniverse.nusmp.skill.neworder.OrderRules.Rule.VACUUM);
            if (air != null && air.at.distanceTo(c.at) <= air.radius + c.r) return true;
        }
        return false;
    }

    /** Blinds up to 24 foes, makes mobs lose the holder, and shows the cloud for one more second. */
    private static void act(ServerPlayer p, Cloud c) {
        int n = 0;
        for (LivingEntity foe : SkillTargets.foes(p, c.at, c.r)) {
            if (n++ >= 24) break;
            if (foe instanceof ServerPlayer o && StarGame.antiMagicSource(o)) continue;
            foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, true), p);
            if (foe instanceof Mob m && m.getTarget() == p) m.setTarget(null);
        }
        int left = (int) Math.min(21, c.until - p.level().getGameTime());
        if (left > 0) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), c.at, c.at.add(0, p.level().getGameTime() - c.since, 0), 0xFFB58AE0, left, (float) c.r, p.getId(), OfaRules.FX_SMOKE));
    }

    /** A mob standing in the holder's smoke cannot pick the holder again. */
    public static void onTarget(LivingChangeTargetEvent e) {
        if (CLOUDS.isEmpty() || !(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p)) return;
        Cloud c = CLOUDS.get(p.getUUID());
        if (c != null && c.holds(e.getEntity().level(), e.getEntity().position())) e.setNewAboutToBeSetTarget(null);
    }

    /** Gearshift on your own smoke: it hangs three times longer and slows the foes in it. */
    static boolean hang(ServerPlayer p) {
        Cloud c = CLOUDS.get(p.getUUID());
        if (c == null || !c.holds(p.level(), p.position().add(p.getViewVector(1f).scale(3))) && !c.holds(p.level(), p.position())) return false;
        long now = p.level().getGameTime();
        CLOUDS.put(p.getUUID(), new Cloud(c.dim, c.at, c.r, c.since, now + Math.min(720, (c.until - now) * 3)));
        for (LivingEntity foe : SkillTargets.foes(p, c.at, c.r)) foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), p);
        return true;
    }

    /** A Smash or an explosion at {@code at} blows away every cloud it is in. */
    static void blow(Level level, Vec3 at) {
        if (!CLOUDS.isEmpty()) CLOUDS.values().removeIf(c -> c.holds(level, at));
    }

    public static void onExplosion(ExplosionEvent.Detonate e) { blow(e.getLevel(), e.getExplosion().center()); }
}

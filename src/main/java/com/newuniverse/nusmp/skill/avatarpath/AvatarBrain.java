package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.avatar.cast.SkillRoles;
import com.newuniverse.nusmp.entity.TensuraCaster;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * How an avatar fights, on top of Tensura's own humanoid brain (walk, strafe, melee, bow, spear): it lets go of what it may not or cannot hurt, raises its buffs when a fight begins,
 * heals when hurt, uses the skills of its race, its traits and what you lent it, and closes a gap with a leap. Passive skills stay switched on.
 * Cost: one look per loaded avatar every 10 ticks; at most one skill use per avatar per 2 s. Server thread only.
 */
final class AvatarBrain {
    private AvatarBrain() {}

    static final int EVERY = 10, GIVE_UP = 200, CAST_GAP = 40;

    private static final class Mind {
        int target, ignored;
        long since, ignoredUntil, nextCast, nextCall;
        float health;
        final Map<ResourceLocation, Long> ready = new HashMap<>();
    }

    private static final Map<CloneEntity, Mind> MINDS = new WeakHashMap<>();

    static void tick(CloneEntity c, AvatarRoster.Individual i) {
        if (c.isStatic()) return;
        Mind m = MINDS.computeIfAbsent(c, k -> new Mind());
        long now = c.level().getGameTime();
        LivingEntity t = c.getTarget();
        if (t == null) {
            m.target = 0;
            if (AvatarPathConfig.useSkills() && c.getHealth() < c.getMaxHealth() * 0.7f) cast(c, m, c, SkillRoles.Role.HEAL, now);
            return;
        }
        if (release(c, m, t, now)) {
            SubordinateHelper.removeTarget(c);
            m.target = 0;
            return;
        }
        if (!AvatarPathConfig.useSkills() || now < m.nextCast) return;
        double far = c.distanceTo(t);
        boolean sees = c.hasLineOfSight(t);
        if (c.getHealth() < c.getMaxHealth() * 0.5f && cast(c, m, c, SkillRoles.Role.HEAL, now)) return;
        if (sees && cast(c, m, t, SkillRoles.Role.BUFF, now)) return;
        if (sees && far > 3 && far < 24 && now >= m.nextCall && t.getMaxHealth() >= 30) {
            m.nextCall = now + (AvatarArts.call(c, t) ? AvatarArts.SUMMON_EVERY : 100);
            if (m.nextCall > now + 100) { m.nextCast = now + AvatarArts.SUMMON_HOLD; return; }
        }
        if (sees && far <= 20 && cast(c, m, t, SkillRoles.Role.ATTACK, now)) return;
        if (sees && far > 4 && far < 10 && c.onGround() && !c.usingRangedWeapon() && c.getRandom().nextInt(5) == 0) {
            Vec3 to = t.position().subtract(c.position()).multiply(1, 0, 1).normalize();
            c.setDeltaMovement(to.x * 0.8, 0.42, to.z * 0.8);
            c.hasImpulse = true;
        }
    }

    /** Should it stop: a target it may not hurt, or one it has neither hurt nor been hurt by for 10 seconds. It then leaves that one alone for as long. */
    private static boolean release(CloneEntity c, Mind m, LivingEntity t, long now) {
        if (!t.isAlive() || t.isRemoved() || !AvatarCombat.mayHurt(c, t)) return true;
        boolean hitMe = c.getLastHurtByMob() == t && c.tickCount - c.getLastHurtByMobTimestamp() < EVERY * 2;
        if (t.getId() == m.ignored && now < m.ignoredUntil && !hitMe) return true;
        if (t.getId() != m.target) {
            m.target = t.getId();
            m.since = now;
            m.health = t.getHealth();
        } else if (t.getHealth() < m.health || hitMe) {
            m.since = now;
            m.health = t.getHealth();
        } else m.health = t.getHealth();
        if (now - m.since < GIVE_UP) return false;
        m.ignored = t.getId();
        m.ignoredUntil = now + GIVE_UP;
        return true;
    }

    /** Uses one ready skill of that kind. */
    private static boolean cast(CloneEntity c, Mind m, LivingEntity at, SkillRoles.Role role, long now) {
        List<ResourceLocation> kit = SkillAPI.getSkillsFrom(c).getLearnedSkills().stream().map(ManasSkillInstance::getSkillId)
                .filter(id -> AvatarArts.role(id.toString()) == role && now >= m.ready.getOrDefault(id, 0L)).toList();
        if (kit.isEmpty()) return false;
        ResourceLocation used = TensuraCaster.cast(c, at, kit, role == SkillRoles.Role.ATTACK ? 20 : 5);
        if (used == null) return false;
        m.ready.put(used, now + SkillRoles.baseCooldown(role, false));
        m.nextCast = now + CAST_GAP;
        return true;
    }

    /** Switches on every passive it has that only helps itself (the 5 s look). Auras that frighten or strike what is near stay off. */
    static void passives(CloneEntity c) {
        if (!AvatarPathConfig.useSkills()) return;
        for (ManasSkillInstance s : List.copyOf(SkillAPI.getSkillsFrom(c).getLearnedSkills())) {
            String id = s.getSkillId().getPath();
            SkillRoles.Role role = SkillRoles.role(id);
            if (!(id.contains("resistance") || id.contains("nullification") || id.equals("scale_armor") || role == SkillRoles.Role.HEAL || role == SkillRoles.Role.BUFF)
                    || id.contains("haki") || id.contains("aura") || id.contains("berserk") || id.contains("fear")) continue;
            try {
                if (!s.canBeToggled(c) || s.isToggled() || !s.canInteractSkill(c)) continue;
                s.setToggled(true);
                s.onToggleOn(c);
                SkillAPI.getSkillsFrom(c).markDirty();
            } catch (RuntimeException e) {
                org.slf4j.LoggerFactory.getLogger(AvatarBrain.class).warn("Avatar passive {} could not be switched on", id, e);
            }
        }
    }
}

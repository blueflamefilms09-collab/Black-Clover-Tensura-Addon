package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.avatar.FtbTeamHelper;
import com.newuniverse.nusmp.balance.BalanceLaw;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** What avatars may hit and how hard: never their own side, the mod's damage law with the avatar as caster, and a limit on the whole legion per second. */
public final class AvatarCombat {
    private AvatarCombat() {}

    /** Damage all of one maker's avatars have done to one target this second. Emptied every second, so it stays tiny. */
    private static final Map<String, Double> THIS_SECOND = new HashMap<>();

    static void second() { THIS_SECOND.clear(); }

    private static com.newuniverse.nusmp.skill.rules.UltimateClass damageClass(boolean god) {
        return god ? com.newuniverse.nusmp.skill.rules.UltimateClass.GOD : null;
    }

    private static CloneEntity avatar(Entity e) {
        return AvatarPathService.isAvatar(e) ? (CloneEntity) e : null;
    }

    private static UUID owner(CloneEntity c) {
        return c.getPersistentData().getCompound(AvatarPathService.TAG).getUUID("owner");
    }

    /** May this maker's avatar hurt that target at all? */
    static boolean mayHurt(MinecraftServer server, UUID owner, LivingEntity target) {
        if (owner.equals(target.getUUID())) return false;
        CloneEntity other = avatar(target);
        if (other != null) return !(owner.equals(owner(other)) || FtbTeamHelper.sameTeam(owner, owner(other)));
        if (target instanceof Player player) {
            if (!server.isPvpAllowed() || FtbTeamHelper.sameTeam(owner, target.getUUID())) return false;
            var me = server.getPlayerList().getPlayer(owner);
            return me == null || me.canHarmPlayer(player);
        }
        return !(target instanceof OwnableEntity pet && pet.getOwnerUUID() != null && (owner.equals(pet.getOwnerUUID()) || FtbTeamHelper.sameTeam(owner, pet.getOwnerUUID())));
    }

    static void incoming(LivingIncomingDamageEvent e) {
        CloneEntity c = avatar(e.getSource().getEntity());
        if (c == null || c.getServer() == null) return;
        if (!mayHurt(c.getServer(), owner(c), e.getEntity())) { e.setCanceled(true); return; }
        if (e.getSource().getDirectEntity() != c) return;                       // a skill's projectile keeps its own numbers
        CompoundTag t = c.getPersistentData().getCompound(AvatarPathService.TAG);
        boolean god = AvatarGod.god(c.getServer(), owner(c));
        float raw = (float) AvatarRules.raw(AvatarRules.meleeRaw(Math.max(1, t.getInt("stage"))), god);
        e.setAmount((float) (BalanceLaw.damage(c, e.getEntity(), raw, t.getDouble("mastery"), damageClass(god)) * AvatarPathConfig.power()));
    }

    /** The final amount: half against players, and the legion limit on bosses and players. */
    static void limit(LivingDamageEvent.Pre e) {
        CloneEntity c = avatar(e.getSource().getEntity());
        if (c == null) return;
        LivingEntity target = e.getEntity();
        boolean player = target instanceof Player, boss = BalanceLaw.isBoss(target);
        double hit = player ? AvatarRules.vsPlayer(e.getNewDamage()) : e.getNewDamage();
        if (player || boss) {
            String key = owner(c) + ":" + target.getId();
            double done = THIS_SECOND.getOrDefault(key, 0.0);
            hit = AvatarRules.legionFit(hit, done, target.getMaxHealth(), boss, player, c.getServer() != null && AvatarGod.god(c.getServer(), owner(c)));
            THIS_SECOND.put(key, done + hit);
        }
        e.setNewDamage((float) hit);
    }

    /** Every 8 s a fighting avatar uses its race's signature strike on what it is fighting (within 16 blocks, in sight). */
    static void signature(CloneEntity c, AvatarRoster.Individual i) {
        LivingEntity t = c.getTarget();
        if (t == null || !t.isAlive() || c.isStatic() || c.distanceToSqr(t) > 256 || !c.hasLineOfSight(t) || !(c.level() instanceof ServerLevel level)) return;
        strike(c, i, t);
    }

    /** The signature strike itself: on its own every 8 s, or all at once in a God's Barrage. */
    static void strike(CloneEntity c, AvatarRoster.Individual i, LivingEntity t) {
        if (!(c.level() instanceof ServerLevel level) || !mayHurt(level.getServer(), owner(c), t)) return;
        boolean god = AvatarGod.god(level.getServer(), owner(c));
        float raw = (float) AvatarRules.raw(AvatarRules.signatureRaw(AvatarGod.family(c, i), AvatarRules.stage(i.evolutions)), god);
        Fx.spray(level, FxThemes.SKILL, FxOld.SOUL_FIRE_FLAME, t.getX(), t.getY(0.5), t.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        float amount = (float) (BalanceLaw.damage(c, t, raw, c.getPersistentData().getCompound(AvatarPathService.TAG).getDouble("mastery"), damageClass(god)) * AvatarPathConfig.power());
        // indirect on purpose: the melee rule above must not rewrite it
        t.hurt(c.damageSources().source(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC, null, c), amount);
    }
}

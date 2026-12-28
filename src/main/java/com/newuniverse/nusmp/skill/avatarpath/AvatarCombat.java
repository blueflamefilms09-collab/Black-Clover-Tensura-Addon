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

    static UUID owner(CloneEntity c) {
        return c.getPersistentData().getCompound(AvatarPathService.TAG).getUUID("owner");
    }

    /** May this maker's avatar hurt that target at all? */
    static boolean mayHurt(MinecraftServer server, UUID owner, LivingEntity target) {
        if (owner.equals(target.getUUID())) return false;
        CloneEntity other = avatar(target);
        if (other != null) return AvatarGrudge.hunting(other) || !(owner.equals(owner(other)) || FtbTeamHelper.sameTeam(owner, owner(other)));
        if (target instanceof Player player) {
            if (!server.isPvpAllowed() || FtbTeamHelper.sameTeam(owner, target.getUUID())) return false;
            var me = server.getPlayerList().getPlayer(owner);
            return me == null || me.canHarmPlayer(player);
        }
        return !(target instanceof OwnableEntity pet && pet.getOwnerUUID() != null && (owner.equals(pet.getOwnerUUID()) || FtbTeamHelper.sameTeam(owner, pet.getOwnerUUID())));
    }

    /** May this very avatar? One that hunts its maker may hurt them and whoever of theirs stands in its way, and no other player. */
    static boolean mayHurt(CloneEntity c, LivingEntity target) {
        if (c.getServer() == null || target == c) return false;
        if (!AvatarGrudge.hunting(c)) return mayHurt(c.getServer(), owner(c), target);
        if (target instanceof Player p) return p.getUUID().equals(owner(c)) && !p.isCreative() && !p.isSpectator();
        return true;
    }

    /** A creature an avatar called spares whom the avatar must spare. */
    static void aim(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent e) {
        if (e.getNewAboutToBeSetTarget() == null) return;
        CloneEntity by = AvatarArts.caller(e.getEntity());
        if (by != null && (e.getNewAboutToBeSetTarget() == by || !mayHurt(by, e.getNewAboutToBeSetTarget()))) e.setCanceled(true);
    }

    /** What its weapon adds: nothing for plain iron, up to two fifths for the best there is. */
    static double weapon(CloneEntity c) { return 1 + Math.clamp((AvatarHands.damage(c.getMainHandItem()) - 7) * 0.02, 0, 0.4); }

    static void incoming(LivingIncomingDamageEvent e) {
        CloneEntity by = AvatarArts.caller(e.getSource().getEntity());
        if (by != null && (e.getEntity() == by || !mayHurt(by, e.getEntity()))) { e.setCanceled(true); return; }
        CloneEntity c = avatar(e.getSource().getEntity());
        if (c == null || c.getServer() == null) return;
        if (!mayHurt(c, e.getEntity())) { e.setCanceled(true); return; }
        if (e.getSource().getDirectEntity() != c) return;                       // a skill's projectile keeps its own numbers
        CompoundTag t = c.getPersistentData().getCompound(AvatarPathService.TAG);
        boolean god = AvatarGod.god(c.getServer(), owner(c));
        float raw = (float) AvatarRules.raw(AvatarRules.meleeRaw(Math.max(1, t.getInt("stage"))), god);
        e.setAmount((float) (BalanceLaw.damage(c, e.getEntity(), raw, t.getDouble("mastery"), damageClass(god)) * AvatarPathConfig.power() * weapon(c)));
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
        if (player && target.getUUID().equals(owner(c))) hit = Math.min(hit, target.getMaxHealth() * 0.25);        // four blows at the least: there is time to run or to fight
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
        if (!(c.level() instanceof ServerLevel level) || !mayHurt(c, t)) return;
        boolean god = AvatarGod.god(level.getServer(), owner(c));
        float raw = (float) AvatarRules.raw(AvatarRules.signatureRaw(AvatarGod.family(c, i), AvatarRules.stage(i.evolutions)), god);
        Fx.spray(level, FxThemes.SKILL, FxOld.SOUL_FIRE_FLAME, t.getX(), t.getY(0.5), t.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        float amount = (float) (BalanceLaw.damage(c, t, raw, c.getPersistentData().getCompound(AvatarPathService.TAG).getDouble("mastery"), damageClass(god)) * AvatarPathConfig.power());
        // indirect on purpose: the melee rule above must not rewrite it
        t.hurt(c.damageSources().source(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC, null, c), amount);
    }
}

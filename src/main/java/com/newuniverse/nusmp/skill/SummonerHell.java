package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.summon.hell.HellMode;
import com.newuniverse.nusmp.skill.summon.hell.HellRules;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Why: connects Hell Mode (pack file 9, {@link HellMode} and {@link HellRules}) to the mod: once a second the player's growth is set and the follower power factor is kept in the player's data (so a hit reads one
 * number), a kill by the player or a follower gives Hell points (never for players, the player's own creatures or mobs from spawners), and a level up is announced. EP is never cut, only the growth is slower
 * (the pack's rule). SERVER setting summonerHellMode (true); false = normal growth and power 1. Cost: once a second per player two attribute writes at most; one EP read per kill.
 */
public final class SummonerHell {
    private SummonerHell() {}

    /** Once a second for every player. */
    static void tick(ServerPlayer p) {
        ManasSkillInstance inst = SummonerSkill.holder(p);
        HellMode.refresh(p, inst);
        double pow = inst != null && NUConfig.summonerHellMode() ? HellMode.power(p, inst) : 1.0;
        p.getPersistentData().putDouble("nusmp_hell_power", pow);
    }

    /** A kill by the player or one of their followers. */
    static void onKill(ServerPlayer owner, LivingEntity dead) {
        if (!NUConfig.summonerHellMode() || dead instanceof Player || dead == owner || SkillTargets.isSummon(dead)) return;
        try {
            var ex = TensuraStorages.getExistenceFrom(dead);
            if (ex != null && ex.getSpawnType() == MobSpawnType.SPAWNER) return;
        } catch (RuntimeException ignored) { /* a creature without an existence counts */ }
        ManasSkillInstance inst = SummonerSkill.holder(owner);
        if (inst == null) return;
        int up = HellMode.killed(owner, inst, dead, BalanceLaw.isBoss(dead));
        if (up > 0) owner.displayClientMessage(Component.literal("Hell Mode: level " + HellMode.state(owner, inst).level()), true);
    }

    /** A kill by the player themselves (the follower kills come through {@link SummonerPower#onKill}). */
    public static void onPlayerKill(LivingDeathEvent e) {
        if (e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.Mob m && m.getPersistentData().contains(SummonerPower.K_RANK)) return;   // a follower's kill is counted once, by SummonerPower
        if (e.getSource().getEntity() instanceof ServerPlayer p && !p.level().isClientSide && e.getEntity() != p) onKill(p, e.getEntity());
    }

    /** The Hell Mode numbers the grimoire shows: level, way to the next, growth %, power %. */
    static com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Hell view(ServerPlayer p, ManasSkillInstance inst) {
        if (!NUConfig.summonerHellMode()) return new com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Hell(0, 0f, 100, 100);
        HellRules.State s = HellMode.state(p, inst);
        return new com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Hell(s.level(), s.part(), (int) Math.round(HellRules.growth(s.level()) * 100), (int) Math.round(HellRules.power(s.level()) * 100));
    }
}

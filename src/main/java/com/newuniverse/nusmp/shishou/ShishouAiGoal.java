package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.shishou.system.SystemService;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

/**
 * Why (owner, lane shinso-ui, item 10): the sword AI. A target goal for the thrown / minion Shishou: while his wielder is not controlling him it picks the hostile creature with the highest EP in reach as his own target (the strike
 * goal then attacks it, thrown by Telekinesis included) and tells the wielder by thought, like Thought Communication does. Switched by the server setting {@code swordAi} and by the toggle in his menu (the Casts page, switch "Sword
 * AI"; {@code /multiverse shishou system switch sword_ai on|off}). Cost: one box query (at most {@link ShishouAiRules#CAP} creatures) every {@link ShishouAiRules#GAP} ticks per sword, a few field reads otherwise; the state is the
 * sword's own two longs (his owner is one UUID), nothing is kept elsewhere. It only picks among creatures {@link ShishouEntity#isValidTarget} allows, so every protection of the old hunt still holds.
 */
public final class ShishouAiGoal extends Goal {
    private final ShishouEntity sword;
    private LivingEntity found;
    private long nextLook, nextTell;
    private int tellId = -1;

    public ShishouAiGoal(ShishouEntity sword) {
        this.sword = sword;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!ShishouConfig.swordAi() || sword.isDormant() || !sword.isMinion() || !(sword.level() instanceof ServerLevel sl)) return false;
        long now = sl.getGameTime();
        if (now < nextLook) return false;
        nextLook = now + ShishouAiRules.GAP + (sword.getId() & 3);                                    // staggered, so many swords never look in the same tick
        ServerPlayer o = sword.owner();
        if (o == null || o.level() != sl || !SystemService.swordAiOn(sl.getServer())) return false;
        LivingEntity cur = sword.getTarget();
        if (cur != null && cur.isAlive() && sword.isValidTarget(cur)) return false;                    // he already has a target: no flipping between foes
        found = pick(sl, ShishouAiRules.range(ShishouConfig.minionLeash()));
        return found != null;
    }

    /** The EP of a creature (Tensura's read), or an estimate from its health when it has none. Shared with the System Lady's targeting. */
    public static double epOf(LivingEntity m) {
        double e = -1.0;
        try { IExistence ex = TensuraStorages.getExistenceFrom(m); if (ex != null) e = ex.getEP(); } catch (RuntimeException | LinkageError err) { e = -1.0; }
        return e >= 0.0 ? e : ShishouAiRules.fallbackEp(m.getMaxHealth());
    }

    private LivingEntity pick(ServerLevel sl, int range) {
        List<Mob> list = ShishouTargets.near(sl, Mob.class, sword.position(), range, ShishouAiRules.CAP, m -> m.isAlive() && !sword.isIgnored(m) && sword.isValidTarget(m));
        if (list.isEmpty()) return null;
        double[] ep = new double[list.size()], d2 = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Mob m = list.get(i);
            d2[i] = m.distanceToSqr(sword);
            ep[i] = epOf(m);
        }
        int at = ShishouAiRules.best(ep, d2);
        return at < 0 ? null : list.get(at);
    }

    @Override
    public void start() {
        if (found == null) return;
        sword.setTarget(found);
        ServerPlayer o = sword.owner();
        if (o != null) com.newuniverse.nusmp.skill.SkillAcquire.once(o, "shinso.ai", null);                       // the first time he picks a target alone (advancement)
        long now = sword.level().getGameTime();
        if (o != null && (found.getId() != tellId || now >= nextTell)) {                                // a thought to the wielder, at most once every five seconds
            tellId = found.getId();
            nextTell = now + ShishouAiRules.TELL_GAP;
            o.displayClientMessage(Component.literal("Shishou: " + found.getName().getString() + " is the strongest here. I will take it.").withStyle(ChatFormatting.AQUA), true);
        }
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = sword.getTarget();
        return sword.isMinion() && !sword.isDormant() && t != null && t.isAlive() && sword.isValidTarget(t) && !sword.isIgnored(t);
    }

    @Override
    public void stop() {
        found = null;
        LivingEntity t = sword.getTarget();
        if (t == null || !t.isAlive() || !sword.isValidTarget(t) || sword.isIgnored(t)) sword.setTarget(null);
    }
}

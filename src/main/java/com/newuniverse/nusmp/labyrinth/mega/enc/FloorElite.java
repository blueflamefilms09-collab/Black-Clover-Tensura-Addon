package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.mega.goal.DungeonGoals;
import com.newuniverse.nusmp.labyrinth.mega.goal.GoalText;
import com.newuniverse.nusmp.labyrinth.mega.poise.PoiseBearers;
import com.newuniverse.nusmp.labyrinth.mega.poise.PoiseSystem;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.List;

/**
 * Why: elites from floor 1 (7.34.0; before, only Mob Foundry mobs of floor 401 and up). An elite is an ordinary monster of a guaranteed squad that lasts {@code eliteHealth} times longer and hits
 * {@code eliteDamage} times harder, with the poise bar and the desperate phase every elite has. Both numbers are applied to the hit, like {@link ThreatMatch}, and not to the health bar: several
 * rules of the mod read a maximum health of 300 or more as "this is a boss". Must be registered before {@link DungeonHitCap}. Cost: two tag lookups per hit in the dungeon, nothing per tick.
 */
public final class FloorElite {
    private FloorElite() {}

    public static final String TAG = "nusmp_floor_elite";
    /** Persistent int on the marked elite: the sector whose stairs it holds. */
    public static final String MARK = "nusmp_marked_sector";

    /** Makes the toughest ordinary monster of a squad its elite; {@code markedFor} is the sector whose goal it is, or -1. Returns it, or null when there is none. */
    public static Mob promote(List<Mob> squad, int markedFor) {
        Mob best = null;
        for (Mob m : squad) if (m.isAlive() && DepthMobs.eligible(m) && (best == null || m.getMaxHealth() > best.getMaxHealth())) best = m;
        if (best == null) return null;
        Component name = best.getName();
        best.addTag(TAG);
        best.addTag(PoiseBearers.ELITE_TAG);
        if (markedFor >= 0) {
            best.getPersistentData().putInt(MARK, markedFor);
            best.setGlowingTag(true);
        }
        best.setCustomName(DungeonGoals.text(markedFor >= 0 ? GoalText.MARKED_NAME : GoalText.ELITE_NAME, name).withStyle(markedFor >= 0 ? ChatFormatting.RED : ChatFormatting.GOLD));
        best.setCustomNameVisible(true);
        PoiseSystem.consider(best);
        return best;
    }

    private static boolean is(net.minecraft.world.entity.Entity e) { return e instanceof Mob m && m.getTags().contains(TAG); }

    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getAmount() > 0f) || !Labyrinth.inMega(e.getEntity().level()) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        LivingEntity hurt = e.getEntity();
        if (is(hurt)) e.setAmount((float) (e.getAmount() / DepthConfig.get(DepthConfig.ELITE_HEALTH)));
        if (is(e.getSource().getEntity())) e.setAmount((float) (e.getAmount() * DepthConfig.get(DepthConfig.ELITE_DAMAGE)));
    }

    public static void onDeath(LivingDeathEvent e) {
        if (is(e.getEntity()) && e.getEntity().getKillCredit() instanceof ServerPlayer p) NusmpEvents.fire(p, "mega.elite");
    }
}

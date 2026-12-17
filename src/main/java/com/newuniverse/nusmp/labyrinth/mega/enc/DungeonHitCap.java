package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.boss.rules.BossIdentity;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Why: a player with 20,000 EP could not live through the dungeon: the many scalers (EP balance, floor threat, depth) stacked on one hit and a single blow from an ordinary monster could
 * take most of their health. The last word is now a ceiling: in the Mega-Dungeon one hit of a monster on a player takes at most {@code hitCapShare} of that player's maximum health
 * ({@code bossHitCapShare} for a boss). It runs last, so every other rule has already added its share, never touches damage that bypasses invulnerability (void, kill), and only ever lowers a
 * hit. Server only, one comparison per hit on a player, no state. {@code hitCapEnabled = false} restores the old behaviour.
 */
public final class DungeonHitCap {
    private DungeonHitCap() {}

    /** The ceiling for one hit: {@code share} of {@code maxHealth}, never below 1. Pure. */
    public static float ceiling(float maxHealth, double share) { return (float) Math.max(1.0, Math.max(0.0, maxHealth) * Math.max(0.0, share)); }

    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !Labyrinth.inMega(p.level()) || !DepthConfig.get(DepthConfig.HIT_CAP)) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(e.getSource().getEntity() instanceof Mob mob)) return;
        double share = DepthConfig.get(BossIdentity.isBoss(mob) ? DepthConfig.BOSS_HIT_CAP_SHARE : DepthConfig.HIT_CAP_SHARE);
        float cap = ceiling(p.getMaxHealth(), share);
        if (e.getAmount() > cap) e.setAmount(cap);
    }
}

package com.newuniverse.nusmp.labyrinth.mega.system;

import com.newuniverse.nusmp.labyrinth.Labyrinth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.UUID;

/**
 * Why: every reaction of the shadows to the game, in one class that only delegates (to {@link ShadowExtraction} and {@link ShadowMinions}): the server tick (their sweep, the extraction
 * window), the player tick (the "extraction ready" line, twice a second in the dungeon), deaths (what may be extracted), a guard that stops a shadow and its owner from hurting each
 * other, targets, loot, experience, a saved shadow coming back, a shadow leaving the dungeon, a logout and the server stopping. Every handler is wrapped so an exception here can never
 * break the game's own event, and the cheap checks come first.
 */
public final class SystemEvents {
    private SystemEvents() {}

    public static void register(IEventBus bus) {
        bus.addListener(SystemEvents::onServerTick);
        bus.addListener(SystemEvents::onPlayerTick);
        bus.addListener(SystemEvents::onDeath);
        bus.addListener(EventPriority.HIGH, SystemEvents::onFriendlyFire);
        bus.addListener(EventPriority.LOW, SystemEvents::onChangeTarget);
        bus.addListener(SystemEvents::onDrops);
        bus.addListener(SystemEvents::onExperience);
        bus.addListener(SystemEvents::onJoin);
        bus.addListener(SystemEvents::onTravel);
        bus.addListener(SystemEvents::onLogout);
        bus.addListener(SystemEvents::onStopped);
    }

    // ================================================================ ticks
    static void onServerTick(ServerTickEvent.Post e) {
        try {
            var server = e.getServer();
            int t = server.getTickCount();
            if (t % 10 == 3) ShadowMinions.sweep(server);
            if (t % 20 == 7) ShadowExtraction.expire(server);
        } catch (RuntimeException ex) {
            // the System must never break the server tick
        }
    }

    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_MEGA_SYSTEM_PLAYER = com.newuniverse.nusmp.perf.PerfProbe.section("s.mega.system_player");   // 1.99.0: performance probe (off by default: one flag read)

    static void onPlayerTick(PlayerTickEvent.Post e) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onPlayerTick0(e);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_MEGA_SYSTEM_PLAYER, t0);
        }
    }

    private static void onPlayerTick0(PlayerTickEvent.Post e) {
        try {
            if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 10 == 0 && SystemConfig.enabled() && Labyrinth.inMega(p.level())) ShadowExtraction.notifyReady(p);
        } catch (RuntimeException ex) {
            // a pop-up must never break the player's tick
        }
    }

    // ================================================================ deaths
    static void onDeath(LivingDeathEvent e) {
        try {
            LivingEntity dead = e.getEntity();
            if (dead.level().isClientSide) return;
            if (ShadowMinions.isMinion(dead)) {
                if (dead instanceof Mob m) ShadowMinions.onDeath(m);
                return;
            }
            if (!(dead.level() instanceof net.minecraft.server.level.ServerLevel level) || !Labyrinth.inMega(level)) return;
            ShadowExtraction.record(dead, e.getSource());
        } catch (RuntimeException ex) {
            // an extraction must never break a death
        }
    }

    // ================================================================ damage
    /** A shadow and its owner (and the owner's other shadows) are one side: nothing they do hurts each other, explosions and arrows included. */
    static void onFriendlyFire(LivingIncomingDamageEvent e) {
        try {
            if (e.getEntity().level().isClientSide) return;
            UUID hitter = ShadowMinions.principal(e.getSource().getEntity());
            if (hitter == null) return;
            UUID victim = ShadowMinions.principal(e.getEntity());
            if (victim != null && hitter.equals(victim) && (ShadowMinions.isMinion(e.getEntity()) || ShadowMinions.isMinion(e.getSource().getEntity()))) e.setCanceled(true);
        } catch (RuntimeException ex) {
            // never break a hit
        }
    }

    // ================================================================ shadows
    /** A shadow never picks its owner or a fellow shadow as a target. */
    static void onChangeTarget(LivingChangeTargetEvent e) {
        try {
            LivingEntity who = e.getEntity();
            LivingEntity next = e.getNewAboutToBeSetTarget();
            if (next == null || who.level().isClientSide || !ShadowMinions.isMinion(who)) return;
            UUID owner = ShadowMinions.ownerOf(who);
            if (owner != null && owner.equals(ShadowMinions.principal(next))) e.setCanceled(true);
        } catch (RuntimeException ex) {
            // never break a target change
        }
    }

    static void onDrops(LivingDropsEvent e) {
        if (ShadowMinions.isMinion(e.getEntity())) e.setCanceled(true);
    }

    static void onExperience(LivingExperienceDropEvent e) {
        if (ShadowMinions.isMinion(e.getEntity())) e.setCanceled(true);
    }

    /** A saved shadow comes back with its chunk: listed again and given its goals, or cancelled when its owner has been gone for good. */
    static void onJoin(EntityJoinLevelEvent e) {
        try {
            if (e.getLevel().isClientSide() || !e.loadedFromDisk()) return;
            if (e.getEntity() instanceof Mob m && ShadowMinions.isMinion(m) && !ShadowMinions.adopt(m)) e.setCanceled(true);
        } catch (RuntimeException ex) {
            // a damaged shadow just stays as it is
        }
    }

    /** A shadow never leaves the Mega-Dungeon by itself. */
    static void onTravel(EntityTravelToDimensionEvent e) {
        try {
            if (ShadowMinions.isMinion(e.getEntity()) && e.getDimension() != Labyrinth.MEGA_DIMENSION) e.setCanceled(true);
        } catch (RuntimeException ex) {
            // never break a portal
        }
    }

    // ================================================================ players
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        try {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.getServer() == null) return;
            ShadowMinions.ownerLeft(p.getServer(), p.getUUID());
        } catch (RuntimeException ex) {
            // never break a logout
        }
    }

    static void onStopped(ServerStoppedEvent e) {
        ShadowExtraction.clear();
        ShadowMinions.clear();
    }
}

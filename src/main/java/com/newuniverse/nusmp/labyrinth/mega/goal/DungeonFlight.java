package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.boss.god.FlightGuard;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: nobody flies over a floor of the Mega-Dungeon (7.34.0), whatever gave them flight: a Tensura skill, wings, a relic, NeoForge's flight attribute, an elytra. Creative and spectator may. A flyer
 * floats down with Slow Falling and takes no fall damage. Flight comes back on the way out by the same evidence rule as in the arena of Lucius ({@link FlightGuard}), so a flight that ended down here
 * is not turned into a permanent one. State is keyed by player UUID. Cost: four checks a second per player in the dungeon; an abilities packet only when something switched flight on again.
 */
public final class DungeonFlight {
    private DungeonFlight() {}

    static final ResourceLocation NO_FLY = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "dungeon_no_flight");
    private static final int EVERY = 5;
    private static final long TELL_EVERY = 1200L;

    private static final class State {
        final FlightGuard.Record flight = new FlightGuard.Record();
        long toldAt = Long.MIN_VALUE;
        boolean falling;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static boolean on(Level level) { return DepthConfig.get(DepthConfig.NO_FLIGHT) && NUGameRules.dungeonNoFlight(level); }

    /** Is flying banned here? For things that fly without the flight ability (brooms). */
    public static boolean forbids(Level level) { return MegaDungeon.in(level) && on(level); }

    static void onServerTick(ServerTickEvent.Post e) {
        if (e.getServer().getTickCount() % EVERY != 2) return;
        ServerLevel level = MegaDungeon.level(e.getServer());
        if (level == null || level.players().isEmpty()) return;
        boolean on = on(level);
        for (ServerPlayer p : level.players()) {
            if (on && !p.isCreative() && !p.isSpectator()) hold(p, level.getGameTime());
            else release(p, level.getGameTime());
        }
    }

    /** Keeps one player on the ground. */
    static void hold(ServerPlayer p, long now) {
        State st = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        AttributeInstance fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        boolean attribute = fly != null && fly.getValue() > 0.0;                              // flight given by the attribute (wings, relics) counts as flight too
        if (fly != null && !fly.hasModifier(NO_FLY)) fly.addTransientModifier(new AttributeModifier(NO_FLY, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        Abilities ab = p.getAbilities();
        boolean flew = ab.flying || p.isFallFlying();
        if (st.flight.tick(ab.mayfly, ab.flying, false, now) == FlightGuard.Action.GROUND || attribute) {
            ab.mayfly = false;
            ab.flying = false;
            p.onUpdateAbilities();
        }
        if (p.isFallFlying()) p.stopFallFlying();
        if (flew) {
            st.falling = true;
            if (st.toldAt == Long.MIN_VALUE || now - st.toldAt >= TELL_EVERY) {
                st.toldAt = now;
                if (SystemSync.hasConnection(p)) p.sendSystemMessage(DungeonGoals.text(GoalText.FLIGHT).withStyle(ChatFormatting.GRAY));
            }
        }
        if (!st.falling) return;
        p.resetFallDistance();
        if (p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable() || p.isPassenger()) st.falling = false;
        else if (!p.hasEffect(MobEffects.SLOW_FALLING)) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, true));
    }

    /** Gives back what {@link #hold} took. */
    static void release(ServerPlayer p, long now) {
        State st = STATES.remove(p.getUUID());
        if (st == null) return;
        AttributeInstance fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (fly != null) fly.removeModifier(NO_FLY);
        Abilities ab = p.getAbilities();
        if (st.flight.restore(now) && !p.isSpectator() && !ab.mayfly) {
            ab.mayfly = true;
            p.onUpdateAbilities();
        }
    }

    static boolean held(ServerPlayer p) { return STATES.containsKey(p.getUUID()); }

    static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !MegaDungeon.in(p.level())) release(p, p.level().getGameTime());
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) release(p, p.level().getGameTime());
    }

    /** A respawn is a new player entity with fresh abilities: nothing to give back. */
    static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { STATES.remove(e.getEntity().getUUID()); }

    static void onServerStopped(ServerStoppedEvent e) { STATES.clear(); }
}

package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.entity.zogratis.DarkDiscipleEntity;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * Why: everything Nameless knows about a player (the fighter list, the threat table) is keyed by the player's UUID and must not outlive the player's session: on logout, death or a change of
 * dimension he forgets them at once, and when the server stops nothing carries over. Four tiny listeners; each walks at most {@code globalCap} (3) bosses. Server side only.
 */
public final class NamelessEvents {
    private NamelessEvents() {}

    public static void register(IEventBus bus) {
        bus.addListener(NamelessEvents::onLogout);
        bus.addListener(NamelessEvents::onDeath);
        bus.addListener(NamelessEvents::onDimension);
        bus.addListener(NamelessEvents::onStopping);
        bus.addListener(NamelessEvents::onLogin);
    }

    static void forget(ServerPlayer p) {
        for (NamelessBoss b : NamelessBoss.live()) b.forget(p.getUUID());
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { if (e.getEntity() instanceof ServerPlayer p) { forget(p); NamelessReward.forget(p.getUUID()); DungeonTraps.forget(p.getUUID()); } }

    /** A winner who logged off with a pick pending gets the menu again. */
    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) NamelessReward.offer(p); }

    static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof NamelessBoss nb) {
            nb.titleCard("THE LICH FALLS", "The dead are free", 0.5f);
            nb.payOnce();
        } else if (e.getEntity() instanceof ServerPlayer p) {
            for (NamelessBoss b : NamelessBoss.live()) b.fell(p.getUUID());
            forget(p);
        } else if (e.getEntity() instanceof DarkDiscipleEntity d && d.ownerId() != null && !d.level().isClientSide) {        // an undead of his died: a grudge wisp stands there (the Grudge Pool)
            for (NamelessBoss b : NamelessBoss.live()) if (b.getUUID().equals(d.ownerId())) b.addWisp(d.position());
        }
    }

    static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) forget(p); }

    static void onStopping(ServerStoppingEvent e) { NamelessBoss.clearLive(); }
}

package com.newuniverse.nusmp.wizard.tower;

import com.newuniverse.nusmp.companion.talk.Bubble;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.perf.PerfProbe;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.wizard.TowerWizardEntity;
import com.newuniverse.nusmp.wizard.WizardNet;
import com.newuniverse.nusmp.wizard.WizardSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 7.26.0: what happens in the great tower while somebody is there. Like in the story: you walk in, the wizard calls down the hall that you are here for your ceremony, you climb the stairway to him, and it
 * begins. Every 10 ticks per player, and for a player who is nowhere near a tower that is one subtraction.
 */
public final class TowerLife {
    private TowerLife() {}

    private static final int SEEN = 160, EVERY = 10, TEND = 100, CALL_AGAIN = 600;
    private static final PerfProbe.Section PROBE = PerfProbe.section("s.wizard.tower");

    private static final class Visit {
        final BlockPos anchor;
        boolean inHall, asked;
        long calledAt = -CALL_AGAIN;

        Visit(BlockPos anchor) { this.anchor = anchor; }
    }

    private static final Map<UUID, Visit> VISITS = new HashMap<>();

    public static void register(IEventBus bus) {
        TowerGuard.register(bus);
        TowerSelfTests.register();
        bus.addListener((ServerStartedEvent e) -> TowerSite.onStarted(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> { TowerSite.onStopped(); com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceSite.onStopped(); VISITS.clear(); });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> VISITS.remove(e.getEntity().getUUID()));
        bus.addListener(TowerLife::onTick);
        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> { if (e.getEntity() instanceof ServerPlayer p && isSecret(p, e.getPos())) NusmpEvents.fireOnce(p, "tower.secret"); });
    }

    private static boolean isSecret(ServerPlayer p, BlockPos pos) {
        BlockPos a = TowerSite.near(p.level(), pos, 40);
        return a != null && pos.equals(a.offset(TowerPlan.SECRET[0], TowerPlan.SECRET[1], TowerPlan.SECRET[2]));
    }

    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % EVERY != 3) return;
        long t0 = PerfProbe.begin();
        try { visit(p); } finally { PerfProbe.end(PROBE, t0); }
    }

    static void visit(ServerPlayer p) {
        BlockPos a = p.isRemoved() ? null : TowerSite.near(p.level(), p.blockPosition(), SEEN);
        Visit v = VISITS.get(p.getUUID());
        if (a == null) {
            if (v != null) { VISITS.remove(p.getUUID()); show(p, null); }
            return;
        }
        if (v == null || !v.anchor.equals(a)) { VISITS.put(p.getUUID(), v = new Visit(a)); show(p, a); }
        ServerLevel level = p.serverLevel();
        if (p.tickCount % TEND < EVERY) {
            TowerSite.wizard(level, a);
            TowerMage.tend(level, a, MultiverseConfig.get(MultiverseConfig.TOWER_MAGES));
            if (TowerSite.near(level, p.blockPosition(), 48) != null) TowerBuilder.light(level, a);
        }
        if (p.isSpectator()) return;
        double x = p.getX() - a.getX() - 0.5, y = p.getY() - a.getY(), z = p.getZ() - a.getZ() - 0.5;
        if (TowerPlan.inHall(x, y, z)) {
            NusmpEvents.fireOnce(p, "tower.found");
            TowerWizardEntity w = v.inHall && (v.asked || !TowerPlan.onPlatform(x, y, z)) ? null : TowerSite.wizard(level, a);
            if (w == null) return;
            if (!v.inHall) { v.inHall = true; call(p, v, w); }
            if (!v.asked && TowerPlan.onPlatform(x, y, z)) { v.asked = true; WizardSystem.greetAtTop(p, w); }
        } else if (x * x + z * z > 30 * 30) v.inHall = v.asked = false;                       // out of the gate: the next visit starts anew
    }

    /** He calls down the hall. Everybody there sees the bubble over his head, only the one he means reads it in the chat. */
    private static void call(ServerPlayer p, Visit v, TowerWizardEntity w) {
        long now = p.level().getGameTime();
        if (now - v.calledAt < CALL_AGAIN) return;
        v.calledAt = now;
        String line = WizardSystem.greeting(p);
        WizardSystem.say(p, line);
        Bubble.say(w, Component.literal(line));
        p.level().playSound(null, w.blockPosition(), SoundEvents.WITCH_CELEBRATE, SoundSource.NEUTRAL, 2.0f, 0.6f);
    }

    /** Admin: the wizard treats the player as if they had just walked in. */
    static void forget(ServerPlayer p) { VISITS.remove(p.getUUID()); }

    /** The client draws the floating candles and the flying books around this anchor; null = no more. */
    private static void show(ServerPlayer p, BlockPos anchor) { PacketDistributor.sendToPlayer(p, new WizardNet.TowerNearPayload(anchor != null, anchor == null ? BlockPos.ZERO : anchor)); }

    /** Where a grimoire starts its flight: off a high shelf of the great tower; elsewhere from the wizard's hands. */
    public static Vec3 shelf(ServerPlayer p, Vec3 wizard) {
        BlockPos a = TowerSite.near(p.level(), BlockPos.containing(wizard), 30);
        if (a == null) return wizard.add(0, 1.6, 0);
        double turn = p.getRandom().nextDouble() * Math.PI * 2;
        return Vec3.atCenterOf(a).add(Math.cos(turn) * 13, TowerPlan.HALL + 16 + p.getRandom().nextInt(6), Math.sin(turn) * 13);
    }
}

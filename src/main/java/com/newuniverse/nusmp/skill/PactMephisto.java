package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactPower;
import com.newuniverse.nusmp.skill.pact.PactService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Mephisto's own powers (War, Law, Stage) and Enter Mind. Only powers listed in {@link #built} appear as modes, so nothing in a list is a dead button. */
public final class PactMephisto {
    private PactMephisto() {}

    /** Powers of Mephisto that are implemented and therefore listed. */
    public static boolean built(PactPower p) { return !p.ultimateOnly; }

    static boolean fifthFree(ServerPlayer p, boolean ultimate) { return false; }

    static boolean trueForm(ServerPlayer p) { return false; }

    static boolean run(ServerPlayer p, ManasSkillInstance inst, PactPower power, boolean ultimate, double frac, long now, PactFight.State st) { return false; }

    // ---- Enter Mind: the camera goes inside a deal partner's head; nobody can attack you there; sneak to come back ----
    private static final Map<UUID, UUID> INSIDE = new HashMap<>();

    public static boolean inside(UUID p) { return INSIDE.containsKey(p); }

    /** Returns true if the caster went in. Partner = somebody online with whom the caster has a running deal. */
    static boolean enterMind(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || INSIDE.containsKey(p.getUUID())) return false;
        var st = com.newuniverse.nusmp.skill.pact.PactStore.get(server);
        ServerPlayer partner = null;
        for (UUID id : st.active) {
            var d = st.deals.get(id);
            if (d == null || !d.running() || !d.party(p.getUUID())) continue;
            UUID other = d.maker.equals(p.getUUID()) ? d.target : d.maker;
            ServerPlayer o = other == null ? null : server.getPlayerList().getPlayer(other);
            if (o != null && o != p) { partner = o; break; }
        }
        if (partner == null) { p.displayClientMessage(SkillMsg.t("pact.no_partner", "No deal partner of yours is online."), true); return false; }
        INSIDE.put(p.getUUID(), partner.getUUID());
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200, 0, false, false));
        p.setInvulnerable(true);
        p.setCamera(partner);
        p.displayClientMessage(SkillMsg.t("pact.in_mind", "You are inside %s's head. Sneak to come back.", partner.getDisplayName()), true);
        return true;
    }

    static void leave(ServerPlayer p) {
        if (INSIDE.remove(p.getUUID()) == null) return;
        p.setCamera(p);
        p.setInvulnerable(false);
        p.removeEffect(MobEffects.INVISIBILITY);
    }

    public static void forget(ServerPlayer p) { leave(p); }

    /** Every 10 ticks: sneak, a partner who left, or 60 seconds bring the caster back. */
    static void tick(MinecraftServer server, long ticks) {
        if (INSIDE.isEmpty()) return;
        for (var it = new java.util.ArrayList<>(INSIDE.entrySet()).iterator(); it.hasNext(); ) {
            var e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey()), o = server.getPlayerList().getPlayer(e.getValue());
            if (p == null) { INSIDE.remove(e.getKey()); continue; }
            if (o == null || !o.isAlive() || p.isShiftKeyDown() || !PactConfig.enabled() || !p.hasEffect(MobEffects.INVISIBILITY)) { leave(p); continue; }
            Vec3 at = o.position();
            if (p.distanceToSqr(at) > 4) p.teleportTo(o.serverLevel(), at.x, at.y, at.z, p.getYRot(), p.getXRot());
        }
    }

    static boolean isMaker(ServerPlayer p) { return PactService.isMaker(p); }
}

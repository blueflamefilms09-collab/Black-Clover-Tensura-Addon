package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactPower;
import com.newuniverse.nusmp.skill.pact.PactRules;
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
    public static boolean built(PactPower p) {
        if (!p.ultimateOnly) return true;
        return switch (p) { case DEFAULT, LIQUIDATE, ASSET_FREEZE, EXCHANGE, IRONCLAD, REWRITE, CONDUCT, HOUSE_WINS, GRAND_FINALE, TRUE_FORM, BLACKMAIL, VAULT, MARIONETTE, FORGED_SIGNATURE, CLERKS, DEBT_COLLECTOR, HOSTILE_TAKEOVER, ENCORE, COURT, NULL_AND_VOID, INSURANCE, SURRENDER, WINGS, COUNTEROFFER -> true; default -> false; };
    }

    /** Fifth One Free: a passive Mephisto always has. */
    static boolean fifthFree(ServerPlayer p, boolean ultimate) { return ultimate; }

    /** True Form halves every price for 60 seconds, then doubles it for 60. Returns the factor as a boolean for the half; the double is applied by {@link #afterTrueForm}. */
    static boolean trueForm(ServerPlayer p) {
        PactFight.State s = PactFight.STATES_GET(p);
        return s != null && p.level().getGameTime() < s.trueUntil;
    }

    private static double pow() { return PactConfig.power(); }

    private static void hitShare(ServerPlayer p, net.minecraft.world.entity.LivingEntity f, double share, boolean parts) {
        double cap = f instanceof ServerPlayer ? 0.4 : 1.0;
        double amt = Math.min(share, cap) * f.getMaxHealth() * pow();
        if (parts && share > 0.04) amt = 0.04 * f.getMaxHealth() * pow();                  // a boss is paid in parts of at most 4 %: the first part now
        f.hurt(p.damageSources().indirectMagic(p, p), (float) amt);
    }

    static boolean run(ServerPlayer p, ManasSkillInstance inst, PactPower power, boolean ultimate, double frac, long now, PactFight.State st) {
        double pw = pow();
        switch (power) {
            case DEFAULT -> {
                var foe = PactFight.aimed(p, 24);
                if (foe == null) { p.displayClientMessage(SkillMsg.t("pact.no_target", "Nobody to aim at."), true); return false; }
                int seals = PactFight.sealsOn(foe, now);
                boolean boss = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(foe);
                if (PactRules.foreclosure(seals, foe.getHealth() / Math.max(1f, foe.getMaxHealth()), PactFight.ep(p), PactFight.ep(foe), frac >= 1.0, boss, foe instanceof ServerPlayer)) { foe.hurt(p.damageSources().indirectMagic(p, p), foe.getMaxHealth() * 10f); PactFight.clearSeals(foe); return true; }
                if (seals == 0) { p.displayClientMessage(SkillMsg.t("pact.no_seals_on", "That foe has no seal."), true); return false; }
                hitShare(p, foe, PactRules.defaultShare(seals, boss), boss);
                PactFight.clearSeals(foe);
                return true;
            }
            case LIQUIDATE -> {
                int n = 0;
                for (var f : SkillTargets.foes(p, p.position(), 24)) {
                    int seals = PactFight.sealsOn(f, now);
                    if (seals <= 0) continue;
                    for (int i = 0; i < seals; i++) SkillDamage.hit(p, f, PactRules.RAW_LIQUIDATE * pw, frac, SkillDamage.Kind.MAGIC, inst);
                    PactFight.clearSeals(f);
                    n++;
                }
                return n > 0;
            }
            case ASSET_FREEZE -> {
                var foe = PactFight.aimed(p, 24);
                io.github.manasmods.tensura.storage.ep.IExistence fx = foe == null ? null : PactFight.existence(foe);
                var mine = PactFight.existence(p);
                if (foe == null || fx == null || mine == null) { p.displayClientMessage(SkillMsg.t("pact.no_target", "Nobody to aim at."), true); return false; }
                double take = fx.getMagicule() * 0.10;
                fx.setMagicule(fx.getMagicule() - take);
                mine.setMagicule(Math.min(PactFight.maxMagicule(p), mine.getMagicule() + take));
                foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                return true;
            }
            case EXCHANGE -> {
                var foe = PactFight.aimed(p, 24);
                if (foe == null) return false;
                double[] r = PactRules.exchange(p.getHealth() / p.getMaxHealth(), foe.getHealth() / foe.getMaxHealth(), com.newuniverse.nusmp.balance.BalanceLaw.isBoss(foe));
                p.setHealth((float) (r[0] * p.getMaxHealth())); foe.setHealth((float) Math.max(1.0, r[1] * foe.getMaxHealth()));
                return true;
            }
            case IRONCLAD -> { st.wall = 2.0 * p.getMaxHealth() * pw; st.wallUntil = now + 200; return true; }
            case REWRITE -> {
                double[] back = null;
                for (double[] h : st.history) { if (now - h[0] <= 100) { back = h; break; } }
                if (back == null) return false;
                p.teleportTo(p.serverLevel(), back[1], back[2], back[3], p.getYRot(), p.getXRot());
                p.setHealth((float) Math.max(p.getHealth(), Math.min(p.getMaxHealth(), back[4])));
                p.removeAllEffects();
                return true;
            }
            case CONDUCT -> {
                for (var a : p.serverLevel().getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(24), x -> x.isAlive() && (x == p || x.isAlliedTo(p)))) {
                    a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1));
                    a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 0));
                }
                return true;
            }
            case HOUSE_WINS -> { st.houseUntil = now + 300; p.addEffect(new MobEffectInstance(MobEffects.LUCK, 300, 2)); return true; }
            case GRAND_FINALE -> {
                int n = 0;
                for (var f : SkillTargets.foes(p, p.position(), 32)) {
                    boolean boss = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(f);
                    double share = PactRules.finaleShare(PactFight.sealsOn(f, now), 0, boss, f instanceof ServerPlayer);
                    hitShare(p, f, share, boss);
                    SkillDamage.hit(p, f, PactRules.RAW_FINALE * pw, frac, SkillDamage.Kind.MAGIC, inst);
                    PactFight.clearSeals(f);
                    n++;
                }
                return n > 0;
            }
            case TRUE_FORM -> { st.trueUntil = now + 1200; st.afterUntil = now + 2400; p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0)); return true; }
            case BLACKMAIL -> {
                var foe = PactFight.aimed(p, 24);
                if (foe == null) return false;
                st.blackmailFoe = foe.getUUID(); st.blackmailUntil = now + 300;
                return true;
            }
            case NULL_AND_VOID -> {
                var foe = PactFight.aimed(p, 24);
                if (foe == null) return false;
                if (PactFight.ep(foe) > PactFight.ep(p) * 1.0 && !(foe instanceof net.minecraft.world.entity.Mob)) { for (var ef : new java.util.ArrayList<>(foe.getActiveEffects())) foe.addEffect(new MobEffectInstance(ef.getEffect(), ef.getDuration() / 2, ef.getAmplifier())); }
                else foe.removeAllEffects();
                return true;
            }
            case INSURANCE -> {
                var ally = PactFight.aimed(p, 24);
                var f = ally instanceof ServerPlayer sp && sp.isAlliedTo(p) ? sp : p;
                PactFight.INSURED.put(f.getUUID(), new long[]{now + 6000, 0});
                p.displayClientMessage(SkillMsg.t("pact.insured", "%s is insured for five minutes.", f.getDisplayName()), true);
                return true;
            }
            case SURRENDER -> {
                var foe = PactFight.aimed(p, 16);
                if (!(foe instanceof net.minecraft.world.entity.Mob m) || !PactRules.surrenders(m.getHealth() / m.getMaxHealth(), PactFight.ep(p), PactFight.ep(m), com.newuniverse.nusmp.balance.BalanceLaw.isBoss(m), false, false)) { p.displayClientMessage(SkillMsg.t("pact.no_surrender", "Nobody here may surrender."), true); return false; }
                m.setTarget(null);
                if (m instanceof net.minecraft.world.entity.TamableAnimal t) t.tame(p);
                m.setHealth(Math.max(m.getHealth(), m.getMaxHealth() * 0.3f));
                m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 4));
                return true;
            }
            case WINGS -> {
                boolean on = !p.getPersistentData().getBoolean("nusmp_pact_wings");
                p.getPersistentData().putBoolean("nusmp_pact_wings", on);
                p.getAbilities().mayfly = on || p.isCreative() || p.isSpectator();
                if (!on) p.getAbilities().flying = p.getAbilities().flying && (p.isCreative() || p.isSpectator());
                p.onUpdateAbilities();
                return true;
            }
            case MARIONETTE -> {
                var foe = PactFight.aimed(p, 24);
                if (foe == null || PactFight.STRINGS.size() >= 64) return false;
                PactFight.STRINGS.put(foe.getUUID(), new Object[]{p.getUUID(), now + (com.newuniverse.nusmp.balance.BalanceLaw.isBoss(foe) ? 20L : 100L)});
                return true;
            }
            case FORGED_SIGNATURE -> { st.forgeUntil = now + 200; return true; }
            case CLERKS -> {
                int n = 0;
                for (var f : SkillTargets.foes(p, p.position(), 24)) { if (n >= 6) break; f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 5)); n++; }
                return n > 0;
            }
            case DEBT_COLLECTOR -> {
                var foe = PactFight.aimed(p, 32);
                if (foe == null || PactFight.HUNTS.size() >= 64) return false;
                PactFight.HUNTS.put(foe.getUUID(), new Object[]{p.getUUID(), now + 600, now});
                return true;
            }
            case HOSTILE_TAKEOVER -> {
                int n = 0;
                for (var t : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.TamableAnimal.class, p.getBoundingBox().inflate(24), x -> x.isTame() && x.getOwnerUUID() != null && !x.getOwnerUUID().equals(p.getUUID()))) {
                    if (PactFight.TAKEN.size() >= 64 || PactFight.TAKEN.containsKey(t.getUUID())) break;
                    if (PactFight.ep(t) > PactFight.ep(p)) continue;
                    PactFight.TAKEN.put(t.getUUID(), new Object[]{t.getOwnerUUID(), now + 600, p.getUUID()});
                    t.setOwnerUUID(p.getUUID()); t.setTarget(null); n++;
                }
                return n > 0;
            }
            case ENCORE -> {
                var store = com.newuniverse.nusmp.skill.pact.PactStore.get(p.getServer());
                PactPower last = null;
                for (var id : store.active) {
                    var d = store.deals.get(id);
                    if (d == null || !d.running() || !d.party(p.getUUID())) continue;
                    var o = p.getServer().getPlayerList().getPlayer(d.maker.equals(p.getUUID()) ? d.target : d.maker);
                    var os = o == null || o.distanceTo(p) > 48 ? null : PactFight.STATES_GET(o);
                    if (os != null && os.lastPower != null && now - os.lastPowerAt < 1200 && os.lastPower != PactPower.ENCORE && built(os.lastPower)) last = os.lastPower;
                }
                if (last == null) { p.displayClientMessage(SkillMsg.t("pact.no_encore", "No partner of yours used a power near you."), true); return false; }
                return run(p, inst, last, ultimate, frac, now, st);
            }
            case VAULT -> { com.newuniverse.nusmp.skill.pact.PactVaultBridge.open(p); return true; }
            case COURT -> { PactFight.COURTS.put(p.getUUID(), new double[]{now + 400, p.getX(), p.getY(), p.getZ()}); p.displayClientMessage(SkillMsg.t("pact.court", "The Court is in session: every blow in 24 blocks also hurts the one who strikes."), true); return true; }
            case COUNTEROFFER -> { st.counterUntil = now + 10; return true; }
            default -> { return false; }
        }
    }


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

    public static void forget(ServerPlayer p) {
        leave(p);
        if (p.getPersistentData().getBoolean("nusmp_pact_wings")) { p.getPersistentData().putBoolean("nusmp_pact_wings", false); if (!p.isCreative() && !p.isSpectator()) { p.getAbilities().mayfly = false; p.getAbilities().flying = false; p.onUpdateAbilities(); } }
        PactFight.INSURED.remove(p.getUUID());
    }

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

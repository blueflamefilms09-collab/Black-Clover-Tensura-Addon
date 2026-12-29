package com.newuniverse.nusmp.realm.fight;

import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.labyrinth.mega.guard.LabyrinthGuardianEntity;
import com.newuniverse.nusmp.thread.RougeRules;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.ChatFormatting;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Why (5.44.0, owner: "build the Witch Queen fight"): the Queen of the Witches' Forest fights like Ursula Bloodlord (design pack, section 4.1) on top of her existing boss body and pocket moves.
 * Called once a second by {@code RealmService} while she is alive and a player is in the realm. Server only; the client sees particles and effects. Moves in turn, one every 8 seconds, shown on the
 * floor for 2 seconds first: Lifeblood Scythe (a cone in front of her), Scaffold of Fresh Blood (a 12 block ring that binds those on the ground), Puppet Bloodflow (one player is blood-bound and lashes at
 * the nearest ally). Her Crow Flock is an absorption shield renewed every 6 seconds; at 50% Mana Release shakes everyone near, at 30% the Blood Cocoon heals a quarter unless somebody fighting her is wet.
 * Water halves every blood hit. Worst case per second: up to {@value WitchFightRules#MAX_TARGETS} players hurt, three rings of 36 particles; nothing spawned, no block changes. Off with {@code realms.witchFight}.
 */
public final class WitchQueenFight {
    private WitchQueenFight() {}

    private enum Move { SCYTHE, SCAFFOLD, PUPPET }

    private static final class State { long nextAt = -1, landAt = -1, shieldAt = -1; boolean yielded, waterHit; long lastStrip = -100000; float puppetHp; Move move; int turn; boolean release, cocoon; double ax, az, dx, dz; UUID puppet; final Set<UUID> fighters = new LinkedHashSet<>(); }

    private static final int MAX_STATES = 4;
    private static final Map<UUID, State> STATES = new LinkedHashMap<>() {
        @Override protected boolean removeEldestEntry(Map.Entry<UUID, State> e) { return size() > MAX_STATES; }
    };
    private static final ParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.65f, 0.02f, 0.05f), 1.5f);

    public static void forget(UUID id) { STATES.remove(id); }

    /** The Queen fell: who fought her (hit her, or stood in the fight), at most {@link WitchFightRules#MAX_TARGETS}. Her fight is forgotten, so one victory pays once. */
    public static Set<UUID> takeFighters(UUID queen) {
        State s = STATES.remove(queen);
        return s == null ? Set.of() : s.fighters;
    }

    private static boolean counters() { return com.newuniverse.nusmp.realm.RealmConfig.get(com.newuniverse.nusmp.realm.RealmConfig.WITCH_COUNTERS); }

    /** 5.50.0: called when the Queen is hit by a player. A wet attacker (water magic) strips one Crow shield (at most every six seconds) and weakens her next Blood Cocoon. */
    public static void onHit(LabyrinthGuardianEntity q, ServerPlayer by) {
        if (by == null) return;
        State s = STATES.computeIfAbsent(q.getUUID(), k -> new State());
        if (!by.isCreative()) RougeRules.join(s.fighters, by.getUUID(), WitchFightRules.MAX_TARGETS);
        if (!counters() || !by.isInWaterRainOrBubble()) return;
        long now = q.level().getGameTime();
        s.waterHit = true;
        if (WitchFightRules.waterStripDue(s.lastStrip, now) && q.hasEffect(MobEffects.ABSORPTION)) { q.removeEffect(MobEffects.ABSORPTION); s.lastStrip = now; }
    }

    public static void tick(ServerLevel lvl, LabyrinthGuardianEntity q, List<ServerPlayer> here, long now) {
        if (q == null || !q.isAlive()) return;
        List<ServerPlayer> foes = new ArrayList<>();
        for (ServerPlayer p : here) if (p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceToSqr(q) <= WitchFightRules.RANGE * WitchFightRules.RANGE && foes.size() < WitchFightRules.MAX_TARGETS) foes.add(p);
        State s = STATES.computeIfAbsent(q.getUUID(), k -> new State());
        for (ServerPlayer p : foes) RougeRules.join(s.fighters, p.getUUID(), WitchFightRules.MAX_TARGETS);
        if (s.yielded) return;                                                                            // 5.49.0: she has conceded and no longer fights; the last blow is the players' (her drops and quest credit follow it)
        if (com.newuniverse.nusmp.realm.RealmConfig.get(com.newuniverse.nusmp.realm.RealmConfig.QUEEN_YIELD) && !foes.isEmpty() && q.getHealth() / Math.max(1f, q.getMaxHealth()) < WitchFightRules.YIELD_BELOW) {
            s.yielded = true;
            q.setHealth(Math.max(q.getHealth(), q.getMaxHealth() * 0.05f));
            q.setNoAi(true);
            say(lvl, "Ursula: Enough. The thread of fate has chosen. I concede... finish it, and take what you came for.");
            return;
        }
        if (foes.isEmpty()) { s.landAt = -1; return; }
        // the Crow Flock: a shield of feathers that takes the first blows, renewed every six seconds
        if (now >= s.shieldAt && !q.hasEffect(MobEffects.ABSORPTION)) {
            q.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 140, 3, true, false));
            lvl.sendParticles(Fx.options(FxThemes.WORLD, FxOld.LARGE_SMOKE), q.getX(), q.getY() + 1.5, q.getZ(), 14, 1.2, 0.8, 1.2, 0.02);
            s.shieldAt = now + WitchFightRules.SHIELD_GAP_TICKS;
        }
        double ratio = q.getHealth() / Math.max(1f, q.getMaxHealth());
        if (WitchFightRules.releaseDue(ratio, s.release)) { s.release = true; release(lvl, q, foes); }
        if (WitchFightRules.cocoonDue(ratio, s.cocoon)) { s.cocoon = true; cocoon(lvl, q, foes); }
        if (s.landAt >= 0) {
            show(lvl, s, q);
            if (now >= s.landAt) land(lvl, q, s, foes, here);
            return;
        }
        if (s.nextAt < 0) s.nextAt = now + WitchFightRules.WARN_TICKS * 2L;
        if (now < s.nextAt) return;
        s.move = Move.values()[s.turn++ % Move.values().length];
        s.nextAt = now + WitchFightRules.MOVE_GAP_TICKS;
        s.landAt = now + WitchFightRules.WARN_TICKS;
        s.ax = q.getX(); s.az = q.getZ();
        ServerPlayer t = foes.get(lvl.random.nextInt(foes.size()));
        double ex = t.getX() - q.getX(), ez = t.getZ() - q.getZ(), len = Math.hypot(ex, ez);
        if (len < 1e-3) { ex = 0; ez = 1; len = 1; }
        s.dx = ex / len; s.dz = ez / len;
        if (s.move == Move.PUPPET) { s.puppet = t.getUUID(); s.puppetHp = t.getHealth(); }
        lvl.playSound(null, q.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.4f, 0.5f);
    }

    private static void ring(ServerLevel lvl, ParticleOptions p, double x, double y, double z, double r, int n) {
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; lvl.sendParticles(p, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r, 1, 0, 0, 0, 0); }
    }

    private static void show(ServerLevel lvl, State s, LabyrinthGuardianEntity q) {
        switch (s.move) {
            case SCYTHE -> { for (int i = 0; i < 12; i++) { double d = WitchFightRules.SCYTHE_REACH * i / 11.0; lvl.sendParticles(BLOOD, s.ax + s.dx * d, q.getY() + 0.3, s.az + s.dz * d, 1, 0.4, 0.1, 0.4, 0); } }
            case SCAFFOLD -> ring(lvl, BLOOD, s.ax, q.getY(), s.az, WitchFightRules.SCAFFOLD_RADIUS, 36);
            case PUPPET -> { ServerPlayer t = s.puppet == null ? null : lvl.getServer().getPlayerList().getPlayer(s.puppet); if (t != null) lvl.sendParticles(BLOOD, t.getX(), t.getY() + 1, t.getZ(), 8, 0.4, 0.8, 0.4, 0); }
        }
    }

    private static void hurt(LabyrinthGuardianEntity q, ServerPlayer p, float base) {
        float a = WitchFightRules.wet(WitchFightRules.damage(base, p.getMaxHealth()), p.isInWaterRainOrBubble());
        p.hurt(q.level().damageSources().mobAttack(q), a);
    }

    private static void land(ServerLevel lvl, LabyrinthGuardianEntity q, State s, List<ServerPlayer> foes, List<ServerPlayer> here) {
        s.landAt = -1;
        switch (s.move) {
            case SCYTHE -> {
                for (ServerPlayer p : foes) {
                    double dx = p.getX() - s.ax, dz = p.getZ() - s.az, d = Math.hypot(dx, dz);
                    if (d > WitchFightRules.SCYTHE_REACH || (d > 1e-3 && (dx * s.dx + dz * s.dz) / d < 0.2)) continue;
                    hurt(q, p, WitchFightRules.SCYTHE);
                    p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                }
                lvl.sendParticles(Fx.options(FxThemes.WORLD, FxOld.SWEEP_ATTACK), s.ax + s.dx * 2.5, q.getY() + 1.2, s.az + s.dz * 2.5, 3, 0.8, 0.2, 0.8, 0);
            }
            case SCAFFOLD -> {
                for (ServerPlayer p : foes) {
                    if (Math.hypot(p.getX() - s.ax, p.getZ() - s.az) > WitchFightRules.SCAFFOLD_RADIUS || !p.onGround()) continue;
                    if (counters() && com.newuniverse.nusmp.entity.zogratis.DanteMoves.antiMagicHeld(p)) { p.displayClientMessage(Component.literal("Anti-Magic cuts the blood scaffold!").withStyle(ChatFormatting.AQUA), true); continue; }
                    int ticks = p.isInWaterRainOrBubble() ? 40 : 80;                                     // water weakens the binding
                    hurt(q, p, WitchFightRules.SCAFFOLD);
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 5));
                    p.addEffect(new MobEffectInstance(MobEffects.WITHER, ticks, 1));
                }
                ring(lvl, Fx.options(FxThemes.WORLD, FxOld.CRIMSON_SPORE), s.ax, q.getY(), s.az, WitchFightRules.SCAFFOLD_RADIUS, 36);
            }
            case PUPPET -> {
                ServerPlayer t = s.puppet == null ? null : lvl.getServer().getPlayerList().getPlayer(s.puppet);
                if (t == null || !t.isAlive() || t.level() != lvl) return;
                if (counters() && WitchFightRules.freed(com.newuniverse.nusmp.entity.zogratis.DanteMoves.antiMagicHeld(t), s.puppetHp, t.getHealth())) {
                    t.displayClientMessage(Component.literal("The blood link breaks!").withStyle(ChatFormatting.AQUA), true);
                    return;
                }
                t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                ServerPlayer ally = null; double best = 100.0;
                for (ServerPlayer p : foes) { double d = p.distanceToSqr(t); if (p != t && d < best) { best = d; ally = p; } }
                if (ally != null) {                                                                        // the puppet lashes out at the nearest friend
                    hurt(q, ally, WitchFightRules.PUPPET_LASH);
                    ally.displayClientMessage(Component.literal(t.getName().getString() + " is not themselves!").withStyle(ChatFormatting.DARK_RED), true);
                }
            }
        }
    }

    private static void release(ServerLevel lvl, LabyrinthGuardianEntity q, List<ServerPlayer> foes) {
        ring(lvl, Fx.options(FxThemes.WORLD, FxOld.CRIMSON_SPORE), q.getX(), q.getY(), q.getZ(), WitchFightRules.RELEASE_RADIUS, 36);
        for (ServerPlayer p : foes) {
            if (p.distanceToSqr(q) > WitchFightRules.RELEASE_RADIUS * WitchFightRules.RELEASE_RADIUS) continue;
            hurt(q, p, WitchFightRules.RELEASE);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 3));
        }
        say(lvl, "Ursula's mana floods the hall. Your legs will not move!");
    }

    private static void cocoon(ServerLevel lvl, LabyrinthGuardianEntity q, List<ServerPlayer> foes) {
        boolean wet = false;
        State st = STATES.get(q.getUUID());
        if (st != null && counters() && st.waterHit) wet = true;
        for (ServerPlayer p : foes) wet |= p.isInWaterRainOrBubble();
        q.heal(WitchFightRules.cocoonHeal(q.getMaxHealth(), wet));
        lvl.sendParticles(BLOOD, q.getX(), q.getY() + 1.2, q.getZ(), 40, 0.7, 1.0, 0.7, 0);
        say(lvl, wet ? "The water weakens the Blood Cocoon." : "A Blood Cocoon closes round the Witch Queen: she mends.");
    }

    private static void say(ServerLevel lvl, String text) {
        for (ServerPlayer p : lvl.players()) p.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), false);
    }
}

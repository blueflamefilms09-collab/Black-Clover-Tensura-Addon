package com.newuniverse.nusmp.labyrinth.mega.rift.pocket;

import com.newuniverse.nusmp.labyrinth.mega.guard.LabyrinthGuardianEntity;
import com.newuniverse.nusmp.labyrinth.mega.rift.PocketRealm;
import com.newuniverse.nusmp.labyrinth.mega.rift.RiftConfig;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketBossMovesRules.Move;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (5.31.0, owner: "newer designs and different abilities" for the bosses): the moves and the aura of the bosses of the hidden dungeons. Called once a second by the pocket's own tick for a boss that is
 * awake. Server only: the fight is decided here and the client only sees particles. Each boss has two of five moves from its seed (three in the second phase, {@link PocketBossMovesRules}); a move is shown on the
 * floor for two seconds and then lands once, for a share of the boss's attack capped by the victim's health. Worst case per boss per second: one aura of 24 particles, and per cast (one in 7 to 11 seconds) at most
 * {@code MAX_TARGETS} players hurt, 4 impact rings of 24 particles and one line or ring of 36; nothing is spawned and no block changes. Off with the server setting {@code rift.bossMoves}.
 */
public final class PocketBossMoves {
    private PocketBossMoves() {}

    private static final int MAX_STATES = 64;

    private static final class State { long nextAt = -1, landAt = -1; Move move; int turn; double ax, ay, az, dx, dz; final List<Vec3> spots = new ArrayList<>(); }

    private static final Map<UUID, State> STATES = new LinkedHashMap<>() {
        @Override protected boolean removeEldestEntry(Map.Entry<UUID, State> e) { return size() > MAX_STATES; }
    };

    /** Forgets a boss that is gone. */
    public static void forget(UUID id) { STATES.remove(id); }

    /** One second of a woken boss: its aura, and the next move of its set. {@code seed} is the pocket's seed. */
    public static void tick(ServerLevel level, LabyrinthGuardianEntity g, List<ServerPlayer> in, long now, long seed) {
        if (g == null || !g.isAlive() || !RiftConfig.get(RiftConfig.BOSS_MOVES)) return;
        aura(level, g, seed);
        List<ServerPlayer> foes = new ArrayList<>();
        for (ServerPlayer p : in) if (p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceToSqr(g) <= 40.0 * 40.0 && foes.size() < PocketBossMovesRules.MAX_TARGETS) foes.add(p);
        State s = STATES.computeIfAbsent(g.getUUID(), k -> new State());
        if (foes.isEmpty()) { s.landAt = -1; return; }
        boolean two = g.phaseTwo();
        if (s.landAt >= 0) {
            show(level, s, g);
            if (now >= s.landAt) land(level, g, s, foes);
            return;
        }
        if (s.nextAt < 0) s.nextAt = now + PocketBossMovesRules.WARN_TICKS * 2L;
        if (now < s.nextAt) return;
        Move[] set = PocketBossMovesRules.setFor(seed, two);
        s.move = set[s.turn++ % set.length];
        s.nextAt = now + PocketBossMovesRules.cooldown(two);
        s.landAt = now + PocketBossMovesRules.WARN_TICKS;
        ServerPlayer t = foes.get(level.random.nextInt(foes.size()));
        s.ax = g.getX(); s.ay = g.getY(); s.az = g.getZ();
        s.spots.clear();
        switch (s.move) {
            case SLASH -> {
                double ex = t.getX() - g.getX(), ez = t.getZ() - g.getZ(), len = Math.hypot(ex, ez);
                if (len < 1e-3) { ex = 0; ez = 1; len = 1; }
                s.dx = ex / len; s.dz = ez / len;
            }
            case METEORS -> { for (int i = 0; i < Math.min(PocketBossMovesRules.MAX_METEORS, foes.size() + 1); i++) { ServerPlayer v = foes.get(i % foes.size()); s.spots.add(new Vec3(v.getX() + (i >= foes.size() ? level.random.nextInt(5) - 2 : 0), v.getY(), v.getZ())); } }
            default -> { }
        }
        level.playSound(null, g.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.4f, 0.5f);
    }

    private static void aura(ServerLevel level, LabyrinthGuardianEntity g, long seed) {
        int rgb = PocketBossMovesRules.auraRgb(seed);
        ParticleOptions dust = new DustParticleOptions(new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), 1.4f);
        double r = 1.0 + 0.6 * g.getScale();
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI * 2 / 16;
            level.sendParticles(dust, g.getX() + Math.cos(a) * r, g.getY() + 0.1, g.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.END_ROD, g.getX(), g.getY() + g.getBbHeight() + 0.4, g.getZ(), 4, 0.3, 0.2, 0.3, 0.01);   // a crown of light
        level.sendParticles(dust, g.getX(), g.getY() + g.getBbHeight() * 0.5, g.getZ(), 4, r * 0.5, g.getBbHeight() * 0.3, r * 0.5, 0);
    }

    private static void ring(ServerLevel level, ParticleOptions p, double x, double y, double z, double r, int n) {
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            level.sendParticles(p, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    private static void show(ServerLevel level, State s, LabyrinthGuardianEntity g) {
        ParticleOptions warn = ParticleTypes.FLAME;
        switch (s.move) {
            case SHOCKWAVE -> ring(level, warn, s.ax, s.ay, s.az, PocketBossMovesRules.RING_RADIUS, 36);
            case GRAVITY -> ring(level, ParticleTypes.PORTAL, s.ax, s.ay, s.az, PocketBossMovesRules.PULL_RADIUS * 0.5, 30);
            case CHAINS -> ring(level, ParticleTypes.SOUL_FIRE_FLAME, s.ax, s.ay, s.az, PocketBossMovesRules.CHAIN_RADIUS, 36);
            case METEORS -> { for (Vec3 v : s.spots) ring(level, warn, v.x, v.y, v.z, PocketBossMovesRules.METEOR_RADIUS, 24); }
            case SLASH -> { for (int i = 0; i < 24; i++) { double d = PocketBossMovesRules.SLASH_LENGTH * i / 23.0; level.sendParticles(warn, s.ax + s.dx * d, s.ay + 0.2, s.az + s.dz * d, 1, 0, 0, 0, 0); } }
        }
    }

    private static void hit(LabyrinthGuardianEntity g, ServerPlayer p) {
        double amount = PocketBossMovesRules.damage(g.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getMaxHealth());
        p.hurt(g.level().damageSources().mobAttack(g), (float) amount);
    }

    private static void land(ServerLevel level, LabyrinthGuardianEntity g, State s, List<ServerPlayer> foes) {
        s.landAt = -1;
        for (ServerPlayer p : foes) {
            double dx = p.getX() - s.ax, dz = p.getZ() - s.az, d = Math.hypot(dx, dz);
            switch (s.move) {
                case SHOCKWAVE -> {
                    if (d <= PocketBossMovesRules.RING_RADIUS && p.getY() - s.ay < 1.0) {                       // a jump clears the ring
                        hit(g, p);
                        p.setDeltaMovement(p.getDeltaMovement().add(dx / Math.max(d, 0.5) * 0.9, 0.5, dz / Math.max(d, 0.5) * 0.9));
                        p.hurtMarked = true;
                    }
                }
                case METEORS -> {
                    for (Vec3 v : s.spots)
                        if (Math.hypot(p.getX() - v.x, p.getZ() - v.z) <= PocketBossMovesRules.METEOR_RADIUS && Math.abs(p.getY() - v.y) < 4) { hit(g, p); break; }
                }
                case CHAINS -> {
                    if (d <= PocketBossMovesRules.CHAIN_RADIUS) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
                        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                        hit(g, p);
                    }
                }
                case GRAVITY -> {
                    if (d <= PocketBossMovesRules.PULL_RADIUS) {
                        double k = Math.min(1.6, 0.35 + d * 0.08) / Math.max(d, 0.5);
                        p.setDeltaMovement(p.getDeltaMovement().add(-dx * k, 0.2, -dz * k));
                        p.hurtMarked = true;
                        if (d <= 3.5) hit(g, p);
                    }
                }
                case SLASH -> { if (PocketBossMovesRules.inSlash(s.ax, s.az, s.dx, s.dz, p.getX(), p.getZ()) && Math.abs(p.getY() - s.ay) < 4) hit(g, p); }
            }
        }
        level.playSound(null, s.ax, s.ay, s.az, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0f, 0.8f);
        ring(level, ParticleTypes.CRIT, s.ax, s.ay, s.az, 2.0, 16);
    }
}

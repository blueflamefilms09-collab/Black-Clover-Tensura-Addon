package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: Solarin's Silver Beans (pack file 2) plant a ward: normal hostile mobs cannot spawn or enter 24 blocks for 10 minutes; the awakened Gold Beans make it 40 blocks and push elites out too. Bosses ignore it.
 * Nothing in the world is changed: spawns are cancelled by the spawn event and mobs inside are pushed out. One ward per owner (a new one replaces the old), kept in memory only (it ends with a restart),
 * so at most one entry per online player. Cost (rule 11): the spawn check is one empty-map test for everybody else; a ward does one entity query of at most 24 mobs every 20 ticks for its owner.
 */
public final class SummonerWards {
    private SummonerWards() {}

    private record Ward(String dim, double x, double y, double z, double radius, long until, boolean gold) { }

    private static final Map<UUID, Ward> WARDS = new HashMap<>();

    public static void clear() { WARDS.clear(); }

    static void plant(ServerPlayer owner, Vec3 at, boolean gold, int ticks) {
        double r = gold ? SummonerSpecials.WARD_GOLD_RADIUS : SummonerSpecials.WARD_SILVER_RADIUS;
        WARDS.put(owner.getUUID(), new Ward(owner.level().dimension().location().toString(), at.x, at.y, at.z, r, owner.level().getGameTime() + Math.max(20, Math.min(ticks, SummonerSpecials.WARD_TICKS)), gold));
        SkillFx.ring(owner.serverLevel(), at, r, gold ? 0xFFE860 : 0xC8D0D8);
    }

    private static boolean inside(Ward w, String dim, double x, double y, double z) {
        double dx = x - w.x, dy = y - w.y, dz = z - w.z;
        return w.dim.equals(dim) && dx * dx + dy * dy + dz * dz <= w.radius * w.radius;
    }

    private static boolean isNormal(Mob m, boolean gold) {
        if (!(m instanceof Enemy) || !m.isAlive() || BalanceLaw.isBoss(m) || SkillTargets.isSummon(m)) return false;
        return gold || m.getMaxHealth() < 100.0f;   // the silver ward does not move elites (100 or more health), the gold one does
    }

    /** Natural spawns inside a ward are cancelled (never a command, an egg, a spawner block set by hand or a boss). */
    public static void onSpawn(FinalizeSpawnEvent e) {
        if (WARDS.isEmpty()) return;
        MobSpawnType t = e.getSpawnType();
        if (t != MobSpawnType.NATURAL && t != MobSpawnType.CHUNK_GENERATION && t != MobSpawnType.SPAWNER && t != MobSpawnType.PATROL && t != MobSpawnType.REINFORCEMENT) return;
        Mob m = e.getEntity();
        if (!(m instanceof Enemy) || BalanceLaw.isBoss(m)) return;
        ServerLevel level = e.getLevel().getLevel();
        String dim = level.dimension().location().toString();
        long now = level.getGameTime();
        for (Ward w : WARDS.values()) if (w.until > now && inside(w, dim, e.getX(), e.getY(), e.getZ())) { e.setSpawnCancelled(true); return; }
    }

    /** Every 20 ticks for the owner: an expired ward goes, a live one pushes the mobs inside out (at most 24). */
    static void tick(ServerPlayer p) {
        Ward w = WARDS.get(p.getUUID());
        if (w == null) return;
        ServerLevel level = p.serverLevel();
        if (w.until <= level.getGameTime()) { WARDS.remove(p.getUUID()); return; }
        if (!w.dim.equals(level.dimension().location().toString())) return;
        Vec3 c = new Vec3(w.x, w.y, w.z);
        List<Mob> in = level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(c, c).inflate(w.radius), m -> isNormal(m, w.gold) && m.distanceToSqr(c) <= w.radius * w.radius);
        int n = 0;
        for (Mob m : in) {
            if (n++ >= 24) break;
            Vec3 away = m.position().subtract(c).multiply(1, 0, 1);
            if (away.lengthSqr() < 1.0e-4) away = new Vec3(1, 0, 0);
            away = away.normalize().scale(1.2);
            m.push(away.x, 0.25, away.z);
            m.hurtMarked = true;
            m.setTarget(null);
            m.getNavigation().stop();
        }
    }
}

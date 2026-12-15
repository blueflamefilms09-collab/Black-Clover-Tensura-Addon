package com.newuniverse.nusmp.shishou.system;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (6.7.2): keeps at most ONE System Lady body per wielder. Once a second per wielder it checks whether she should be visible ({@link SystemService#ladyVisible}) and spawns her if she is not
 * already there; the entity removes itself when she should not be (or the wielder is gone). Cost: one map lookup per second for the wielder only; one entity per wielder at most (the wielder is
 * unique per world, so one in the whole world); no scan of the world. Forgotten on logout and when the server stops.
 */
public final class SystemLadyService {
    private SystemLadyService() {}

    private static final Map<UUID, Integer> BODY = new HashMap<>();

    /** Called from {@link SystemService#tick}. */
    public static void tick(ServerPlayer w) {
        if (w.tickCount % 20 != 0 || !(w.level() instanceof ServerLevel level)) return;
        Integer id = BODY.get(w.getUUID());
        Entity e = id == null ? null : level.getEntity(id);
        if (e instanceof SystemLadyEntity && e.isAlive()) return;
        BODY.remove(w.getUUID());
        if (!SystemService.ladyVisible(w)) return;
        SystemLadyEntity lady = SystemLadyEntities.SYSTEM_LADY.get().create(level);
        if (lady == null) return;
        lady.setOwner(w.getUUID());
        lady.moveTo(w.getX(), w.getY() + 0.5, w.getZ(), w.getYRot(), 0f);
        level.addFreshEntity(lady);
        BODY.put(w.getUUID(), lady.getId());
    }

    public static void forget(UUID id) { BODY.remove(id); }
    public static void clear() { BODY.clear(); }
    public static int count() { return BODY.size(); }
}

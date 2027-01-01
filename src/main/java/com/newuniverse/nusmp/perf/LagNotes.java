package com.newuniverse.nusmp.perf;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Says in the log what the server was busy with when it falls behind, for every mod's entities and worlds and not only ours: a player's log then answers "what lagged" by itself.
 * When the average tick passes {@link #SLOW_MS}, the next {@link #SAMPLE} ticks are timed per world and per entity type, and one note is written; at most one a minute.
 * Setting: {@code lagNotes} in anime_multiverse/performance-common.toml. Admins: {@code /multiverse perf lag} takes one sample now.
 * Cost: not sampling, one read of a static flag per entity tick; sampling, two clock reads and one map look-up per entity tick, for 5 s a minute at most. Server thread only.
 */
public final class LagNotes {
    private LagNotes() {}

    static final int SLOW_MS = 75, SAMPLE = 100, GAP = 1200;
    private static final Logger LOG = LoggerFactory.getLogger(LagNotes.class);

    static final class Cost {
        long nanos, calls;
        void add(long n) { nanos += n; calls++; }
    }

    private static boolean sampling;
    private static int ticks;
    private static int next;
    private static long entityStart, levelStart, tickStart, tickNanos;
    private static final Map<EntityType<?>, Cost> TYPES = new HashMap<>();
    private static final Map<String, Cost> WORLDS = new HashMap<>();
    private static Consumer<String> to;

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.HIGHEST, (EntityTickEvent.Pre e) -> { if (sampling && !e.getEntity().level().isClientSide) entityStart = System.nanoTime(); });
        bus.addListener(EventPriority.LOWEST, (EntityTickEvent.Post e) -> { if (sampling) entity(e.getEntity()); });
        bus.addListener(EventPriority.HIGHEST, (LevelTickEvent.Pre e) -> { if (sampling && !e.getLevel().isClientSide) levelStart = System.nanoTime(); });
        bus.addListener(EventPriority.LOWEST, (LevelTickEvent.Post e) -> { if (sampling) level(e.getLevel()); });
        bus.addListener(EventPriority.HIGHEST, (ServerTickEvent.Pre e) -> { if (sampling) tickStart = System.nanoTime(); });
        bus.addListener(EventPriority.LOWEST, (ServerTickEvent.Post e) -> tick(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> { clear(); next = 0; });
    }

    // the client thread of a singleplayer game fires the same events: it must not touch the maps
    private static void entity(Entity e) {
        if (e.level().isClientSide || entityStart == 0) return;
        TYPES.computeIfAbsent(e.getType(), k -> new Cost()).add(System.nanoTime() - entityStart);
        entityStart = 0;
    }

    private static void level(Level l) {
        if (l.isClientSide || levelStart == 0) return;
        WORLDS.computeIfAbsent(l.dimension().location().toString(), k -> new Cost()).add(System.nanoTime() - levelStart);
        levelStart = 0;
    }

    private static void tick(MinecraftServer server) {
        if (!sampling) {
            if (PerfSettings.lagNotes() && server.getTickCount() % 20 == 0 && server.getTickCount() >= next && server.getAverageTickTimeNanos() > SLOW_MS * 1_000_000L) start(null);
            return;
        }
        if (tickStart == 0) return;                                          // switched on in the middle of a tick
        tickNanos += System.nanoTime() - tickStart;
        tickStart = 0;
        if (++ticks < SAMPLE) return;
        List<String> lines = lines(named(), WORLDS, tickNanos, ticks);
        Consumer<String> out = to;
        clear();
        next = server.getTickCount() + GAP;
        lines.forEach(LOG::warn);
        if (out != null) lines.forEach(out);
    }

    /** The note always goes into the log; {@code out} (or null) is told as well. */
    static void start(Consumer<String> out) {
        clear();
        to = out;
        sampling = true;
    }

    static boolean sampling() { return sampling; }

    private static void clear() {
        sampling = false;
        ticks = 0;
        entityStart = levelStart = tickStart = tickNanos = 0;
        TYPES.clear();
        WORLDS.clear();
        to = null;
    }

    private static Map<String, Cost> named() {
        Map<String, Cost> out = new HashMap<>();
        TYPES.forEach((t, c) -> out.put(EntityType.getKey(t).toString(), c));
        return out;
    }

    /** The note: the average tick, the three slowest worlds, the six slowest kinds of entity and what is left over. */
    static List<String> lines(Map<String, Cost> types, Map<String, Cost> worlds, long nanos, int ticks) {
        List<String> out = new ArrayList<>();
        long entities = types.values().stream().mapToLong(c -> c.nanos).sum();
        out.add(String.format(Locale.ROOT, "[anime_multiverse] lag note: %.0f ms per tick over %d ticks (50 is full speed); entities %.0f ms, everything else (chunks, blocks, events) %.0f ms",
                ms(nanos, ticks), ticks, ms(entities, ticks), ms(Math.max(0, nanos - entities), ticks)));
        top(worlds, 3).forEach(e -> out.add(String.format(Locale.ROOT, "  world %s: %.1f ms per tick", e.getKey(), ms(e.getValue().nanos, ticks))));
        top(types, 6).forEach(e -> out.add(String.format(Locale.ROOT, "  %s: %.1f ms per tick, about %d of them", e.getKey(), ms(e.getValue().nanos, ticks), Math.max(1, e.getValue().calls / ticks))));
        return out;
    }

    private static List<Map.Entry<String, Cost>> top(Map<String, Cost> m, int n) {
        return m.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue().nanos, a.getValue().nanos)).limit(n).toList();
    }

    private static double ms(long nanos, int ticks) { return nanos / 1e6 / Math.max(1, ticks); }
}

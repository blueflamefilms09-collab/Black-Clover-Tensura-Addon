package com.newuniverse.nusmp.labyrinth.mega;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: nothing here can be played by the author, so each system of the Mega-Dungeon registers a SELF-TEST that the CI server smoke test
 * (tools/ci/server_smoke.py) runs in the real game, with a {@link FakePlayer} standing in for a person: rest at a marked seat, the Dungeon Master's
 * roll, a turf war, the Guardian and the Mana Core opening the sector Gatekeeper, the Crucible's single pick. A test is a function that reads the
 * generated sector 0 (the smoke script creates it first with {@code /multiverse mega expand}), drives the system through its OWN public entry
 * points (the same ones the event handlers call, advancing time by calling the tick methods in a loop), asserts what must hold, and returns a
 * one-line result. The registry catches every exception, so a broken system reports FAIL with the reason instead of stopping the run, and the
 * command {@code /multiverse mega selftest [key]} prints one line per test in a fixed format the script parses. Tests may change the world (they
 * run on a throw-away CI world); they must not depend on each other's side effects except through {@link MegaData}.
 */
public final class SelfTests {
    private SelfTests() {}

    /** The outcome of one test: pass or fail, with a short human detail (never multi-line). */
    public record Result(boolean ok, String detail) {
        public static Result ok(String detail) { return new Result(true, detail); }

        public static Result fail(String detail) { return new Result(false, detail); }
    }

    /** One self-test. Throw freely: {@link #run} turns an exception into a failed result. */
    @FunctionalInterface
    /** The same test with the dungeon set to two roads: for the tests of the rules that only exist there. */
    public static Test twoRoads(Test t) { return server -> OneRoad.asChecked(false, () -> t.run(server)); }

    public interface Test {
        Result run(MinecraftServer server) throws Exception;
    }

    private static final Map<String, Test> TESTS = new LinkedHashMap<>();

    /** Registers a test under a key such as {@code safe.rest}, from a registry's {@code init} (once; a repeated key replaces the old test). */
    public static synchronized void register(String key, Test test) {
        if (key != null && test != null) TESTS.put(key, test);
    }

    public static synchronized List<String> keys() { return new ArrayList<>(TESTS.keySet()); }

    /** Runs one test; never throws. An unknown key is a failure. */
    public static Result run(String key, MinecraftServer server) {
        Test t;
        synchronized (SelfTests.class) { t = TESTS.get(key); }
        if (t == null) return Result.fail("no such self-test");
        try {
            Result r = t.run(server);
            return r == null ? Result.fail("the test returned nothing") : r;
        } catch (Throwable e) {
            StackTraceElement[] st = e.getStackTrace();
            String where = st.length > 0 ? " at " + st[0].getClassName().substring(st[0].getClassName().lastIndexOf('.') + 1) + "." + st[0].getMethodName() + ":" + st[0].getLineNumber() : "";
            return Result.fail(e.getClass().getSimpleName() + ": " + e.getMessage() + where);
        }
    }

    /** The Mega-Dungeon's level, or null (then a test should FAIL with "no mega dimension"). */
    public static ServerLevel mega(MinecraftServer server) { return MegaDungeon.level(server); }

    /**
     * Lets the chunks loaded so far in this tick finish: a chunk {@code getChunk} just returned still hides its entities ({@code level.getEntity} answers null) until the
     * chunk source has run its waiting work. A test that loads chunks calls it before it looks for an entity by its id.
     */
    public static void settle(ServerLevel level) {
        for (int i = 0; i < 4000 && level.getChunkSource().pollTask(); i++) { }
    }

    /**
     * Loads the ground within 8 blocks of a place (at most four chunks) and waits until an entity put there can be found: the last step of loading runs on another thread, so a
     * marker is put in each chunk and the waiting ends when the level shows it (two seconds at most, normally none).
     */
    public static void ready(ServerLevel level, double x, double z) {
        for (int cx = ((int) Math.floor(x) - 8) >> 4; cx <= ((int) Math.floor(x) + 8) >> 4; cx++)
            for (int cz = ((int) Math.floor(z) - 8) >> 4; cz <= ((int) Math.floor(z) + 8) >> 4; cz++) {
                level.getChunk(cx, cz);
                net.minecraft.world.entity.Marker probe = new net.minecraft.world.entity.Marker(net.minecraft.world.entity.EntityType.MARKER, level);
                probe.setPos((cx << 4) + 8.5, level.getMaxBuildHeight() - 8.5, (cz << 4) + 8.5);
                level.addFreshEntity(probe);
                long until = System.nanoTime() + 2_000_000_000L;
                settle(level);
                while (level.getEntity(probe.getUUID()) == null && System.nanoTime() < until) {
                    java.util.concurrent.locks.LockSupport.parkNanos(200_000L);
                    settle(level);
                }
                probe.discard();
            }
    }

    /**
     * A fake player (a real {@code ServerPlayer} with no connection, survival, at the given position) with a STABLE profile per name, in the given
     * level. It is the stand-in for a person in a self-test. It cannot change dimension (no connection): create it IN the level the test needs.
     */
    public static FakePlayer player(ServerLevel level, String name, double x, double y, double z) {
        UUID id = UUID.nameUUIDFromBytes(("nusmp-selftest:" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ready(level, x, z);
        FakePlayer p = FakePlayerFactory.get(level, new GameProfile(id, name));
        p.setPos(x, y, z);
        faceSouth(p);
        p.setHealth(p.getMaxHealth());
        return p;
    }

    /**
     * 1.62.0: like {@link #player} but a {@link StandIn}: it answers {@code position()}, {@code blockPosition()} and the bounding box with the place it was put at, where a plain
     * {@code FakePlayer} answers with the origin. Use it when the test asks something about the neighbourhood of the stand-in (a technique's circle, a shop's reach, a rewind).
     */
    public static FakePlayer standIn(ServerLevel level, String name, double x, double y, double z) {
        UUID id = UUID.nameUUIDFromBytes(("nusmp-selftest:" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ready(level, x, z);
        StandIn p = StandIn.get(level, new GameProfile(id, name));
        p.setPos(x, y, z);
        faceSouth(p);
        p.setHealth(p.getMaxHealth());
        return p;
    }

    /** A new player starts turned by a random 0 to 6.28 degrees, and the aim follows the head: a test that only calls {@code setYRot} would still look a little to the side, another way every run. */
    private static void faceSouth(FakePlayer p) {
        p.setXRot(0);
        p.setYRot(0);
        p.setYBodyRot(0);
        p.setYHeadRot(0);
        p.setOldPosAndRot();
        p.yHeadRotO = p.yBodyRotO = 0;
    }
}

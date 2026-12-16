package com.newuniverse.nusmp.multiverse.sections;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import com.newuniverse.nusmp.realm.RealmService;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Why (6.30.0): builds the anime sections of the Sanctuary ({@link SectionRules}) when a player first walks near one, and runs their hidden doors. Server only.
 *
 * <p>Build: one job at a time, at most {@link #BLOCKS_PER_TICK} blocks and {@link #NANOS} ns a tick, only while a player is in the Sanctuary; a column whose chunk is
 * not loaded pauses the job (nothing is ever force-loaded). The job is idempotent (it computes the ground under a column from what stands there) and a finished
 * section is marked by one buried block, so a restart in the middle simply rebuilds the rest. Nothing outside the Sanctuary dimension is touched.
 *
 * <p>Doors: the Witches' Woods hide a root-ringed pit; sneak on it and the Witches' Forest realm opens (the realm's own EP gate still applies). The Seabed Shore's door is
 * the middle of a lake; it opens on a full-moon night (Overworld clock), otherwise the currents push you out. Cost: the second loop touches only the players in the
 * Sanctuary, a few distance checks each; the worst case is one job of {@value #BLOCKS_PER_TICK} blocks a tick while one is being built, then nothing.
 */
public final class SectionService {
    private SectionService() {}

    private static final org.slf4j.Logger LOG = LogUtils.getLogger();
    public static final int BLOCKS_PER_TICK = 1800;
    public static final long NANOS = 4_000_000L;

    private static final class Job {
        final ServerLevel level; final Section sec; int idx; int centreY = Integer.MIN_VALUE;
        Job(ServerLevel l, Section s) { level = l; sec = s; }
    }

    private static final Map<String, Job> JOBS = new HashMap<>();
    private static final Set<String> BUILT = new HashSet<>();
    private static final Map<UUID, Long> LAST_ENTER = new HashMap<>();

    public static void register(IEventBus game) {
        game.addListener(SectionService::onTick);
        game.addListener(SectionService::onLogout);
        game.addListener((ServerStoppedEvent e) -> { JOBS.clear(); BUILT.clear(); LAST_ENTER.clear(); });
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { LAST_ENTER.remove(e.getEntity().getUUID()); }

    private static void onTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        ServerLevel san = server.getLevel(Labyrinth.SANCTUARY_DIMENSION);
        if (san == null || san.players().isEmpty()) return;
        long t = server.getTickCount();
        try {
            if (!JOBS.isEmpty()) build(san);
            if (t % 10 == 0) doors(server, san, t);
            if (t % 20 == 0) wake(san);
            if (t % 100 == 0) TownFolk.pass(san);
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] The Sanctuary sections skipped a tick: {}", ex.toString());
        }
    }

    // ---------------------------------------------------------------- waking a build
    private static void wake(ServerLevel san) {
        for (ServerPlayer p : san.players()) {
            Section s = SectionRules.nearest(p.getX(), p.getZ(), SectionRules.WAKE);
            if (s == null || BUILT.contains(s.id()) || JOBS.containsKey(s.id())) continue;
            if (!san.hasChunk(s.cx() >> 4, s.cz() >> 4)) continue;
            if (marked(san, s)) { BUILT.add(s.id()); continue; }
            JOBS.put(s.id(), new Job(san, s));
        }
    }

    private static BlockPos markerPos(ServerLevel l, Section s) {
        return new BlockPos(s.cx(), l.getMinBuildHeight() + 8, s.cz());
    }

    private static boolean marked(ServerLevel l, Section s) { return l.getBlockState(markerPos(l, s)).is(Blocks.CRYING_OBSIDIAN); }

    // ---------------------------------------------------------------- building
    private static void build(ServerLevel san) {
        long t0 = System.nanoTime();
        var it = JOBS.values().iterator();
        while (it.hasNext()) {
            Job j = it.next();
            try {
                if (step(j, t0)) { BUILT.add(j.sec.id()); it.remove(); }
            } catch (RuntimeException ex) {
                it.remove();
                LOG.error("[anime_multiverse] Building section " + j.sec.id() + " failed; it stays as far as it got.", ex);
            }
            if (System.nanoTime() - t0 > NANOS) break;
        }
    }

    private static int ground(ServerLevel l, int x, int z) {
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        while (y > l.getMinBuildHeight() + 10 && l.getBlockState(new BlockPos(x, y, z)).is(Blocks.DARK_OAK_LOG)) y--;   // a restart must not build on a tree it already built
        return y;
    }

    private static boolean step(Job j, long t0) {
        ServerLevel l = j.level;
        Section s = j.sec;
        int w = s.radius() * 2 + 1;
        if (j.centreY == Integer.MIN_VALUE) {
            if (!l.hasChunk(s.cx() >> 4, s.cz() >> 4)) return false;
            j.centreY = ground(l, s.cx(), s.cz());
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int blocks = 0;
        while (j.idx < w * w) {
            int x = s.cx() - s.radius() + j.idx % w, z = s.cz() - s.radius() + j.idx / w;
            if (!SectionRules.inside(s, x, z, 0)) { j.idx++; continue; }
            if (!l.hasChunk(x >> 4, z >> 4)) return false;                                  // wait for the chunk: nothing is force-loaded
            blocks += column(l, s, j.centreY, x, z, m);
            j.idx++;
            if (blocks >= BLOCKS_PER_TICK || System.nanoTime() - t0 > NANOS) return false;
        }
        finish(l, s, j.centreY);
        return true;
    }

    private static int column(ServerLevel l, Section s, int centreY, int x, int z, BlockPos.MutableBlockPos m) {
        int n = 0;
        int g = ground(l, x, z);
        if (s.town()) return s.id().equals("hage_village") ? HageBuilder.column(l, s, centreY, x, z, g, m) : TownBuilder.column(l, s, centreY, x, z, g, m);
        if (s.moonGated()) {
            if (!SectionRules.lake(s, x, z)) return 0;
            if (Math.abs(g - centreY) > 12) return 0;                                       // a cliff edge: leave it as the land made it
            int top = Math.max(g, centreY);
            for (int y = centreY - 6; y <= top; y++) {
                BlockState st = y == centreY - 6 ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : y <= centreY ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                l.setBlock(m.set(x, y, z), st, 2);
                n++;
            }
            return n;
        }
        if (SectionRules.moss(x, z)) { l.setBlock(m.set(x, g, z), Blocks.MOSS_BLOCK.defaultBlockState(), 2); n++; }
        if (SectionRules.tree(s, x, z)) {
            int h = SectionRules.treeHeight(x, z);
            for (int y = 1; y <= h; y++) { l.setBlock(m.set(x, g + y, z), Blocks.DARK_OAK_LOG.defaultBlockState(), 2); n++; }
            BlockState leaf = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            for (int dy = h - 2; dy <= h + 1; dy++) {
                int r = dy >= h ? 1 : 2;
                for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > r + 1 || (dx == 0 && dz == 0 && dy <= h)) continue;
                    if (!l.getBlockState(m.set(x + dx, g + dy, z + dz)).isAir()) continue;   // never overwrite a neighbour's trunk or a leaf
                    l.setBlock(m, leaf, 2);
                    n++;
                }
            }
        }
        return n;
    }

    /** The door itself, then the buried marker that says "built". */
    private static void finish(ServerLevel l, Section s, int centreY) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int[] d = SectionRules.door(s);
        if (s.town()) {
            // the town has no door: its streets are the section
        } else if (s.moonGated()) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean ring = Math.max(Math.abs(dx), Math.abs(dz)) == 2;
                l.setBlock(m.set(d[0] + dx, centreY - 6, d[1] + dz), (ring ? Blocks.SEA_LANTERN : Blocks.DARK_PRISMARINE).defaultBlockState(), 2);
            }
        } else {
            int g = ground(l, d[0], d[1]);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                int dd = dx * dx + dz * dz;
                for (int y = g + 1; y <= g + 8; y++) if (!l.getBlockState(m.set(d[0] + dx, y, d[1] + dz)).isAir() && dd <= 5) l.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
                if (dd <= 2) { for (int y = g - 2; y <= g; y++) l.setBlock(m.set(d[0] + dx, y, d[1] + dz), Blocks.AIR.defaultBlockState(), 2); l.setBlock(m.set(d[0] + dx, g - 3, d[1] + dz), Blocks.MOSS_BLOCK.defaultBlockState(), 2); }
                else if (dd <= 5) l.setBlock(m.set(d[0] + dx, g, d[1] + dz), Blocks.MANGROVE_ROOTS.defaultBlockState(), 2);
            }
        }
        l.setBlock(markerPos(l, s), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
    }

    // ---------------------------------------------------------------- the doors
    private static void doors(MinecraftServer server, ServerLevel san, long now) {
        for (ServerPlayer p : san.players()) {
            Section s = SectionRules.nearest(p.getX(), p.getZ(), 4);
            if (s == null || s.town() || !BUILT.contains(s.id())) continue;
            int[] d = SectionRules.door(s);
            double dx = p.getX() - (d[0] + 0.5), dz = p.getZ() - (d[1] + 0.5);
            double near2 = dx * dx + dz * dz;
            if (near2 <= 100 && now % 20 == 0) Fx.spray(san, FxThemes.WORLD, FxOld.HAPPY_VILLAGER, d[0] + 0.5, p.getY() + 0.5, d[1] + 0.5, 2, 0.6, 0.4, 0.6, 0.0);   // the only hint: a few sparks within ten blocks
            if (!SectionRules.atDoor(s, p.getX(), p.getZ())) continue;
            boolean ready = s.moonGated() ? p.isInWater() : p.isShiftKeyDown() && p.onGround();
            if (!ready) continue;
            Long last = LAST_ENTER.get(p.getUUID());
            if (last != null && !SectionRules.cooledDown(now, last)) continue;
            LAST_ENTER.put(p.getUUID(), now);
            if (!SectionRules.doorOpens(s, server.overworld().getDayTime(), p.isCreative())) {
                p.displayClientMessage(Component.literal("The sea is still. The currents push you back; return on a full-moon night.").withStyle(ChatFormatting.AQUA), true);
                Vec3 away = new Vec3(dx, 0, dz).normalize().scale(0.9);
                p.setDeltaMovement(away.x, 0.35, away.z);
                p.hurtMarked = true;
                continue;
            }
            Realm r = Realm.byId(s.realm());
            if (r != null) RealmService.enter(p, r);
        }
    }

    public static boolean built(String id) { return BUILT.contains(id); }

    /** The sections built so far this session (for the town's folk). */
    static boolean isBuilt(Section s) { return BUILT.contains(s.id()); }
}

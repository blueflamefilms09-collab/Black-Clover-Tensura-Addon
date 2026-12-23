package com.newuniverse.nusmp.labyrinth.mega;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Why: the Mega-Dungeon is a flat void, yet the game saves every half-made air chunk around each floor at 4 KB each (about 90 % of the dimension on disk,
 * docs/owner/handoff/dungeon_storage.md). An empty chunk is rebuilt identically when asked for, so it need not be stored. {@link #isDroppable} is the one
 * definition of "empty", used by the save hook ({@code mixin/ChunkMapEmptyMixin}) and by the one-time compaction of files saved before it
 * ({@code /multiverse mega prune}). It is a whitelist: anything it does not recognise keeps the chunk.
 */
public final class EmptyChunks {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String MARKER = "nusmp_prune_pending";
    private static final Set<String> KNOWN = Set.of("DataVersion", "xPos", "yPos", "zPos", "Status", "LastUpdate", "InhabitedTime", "isLightOn",
            "sections", "Heightmaps", "PostProcessing", "structures", "block_entities", "block_ticks", "fluid_ticks", "entities", "CarvingMasks", "ManasCoreStorage");
    /** Chunk saves turned into "do not store" since the server started (shown by the prune command). */
    public static final AtomicLong DROPPED = new AtomicLong();
    private static final AtomicBoolean SCANNING = new AtomicBoolean();

    private EmptyChunks() {}

    /** Would this saved chunk come back exactly the same if it were never stored? */
    public static boolean isDroppable(CompoundTag t) {
        if (t == null || !KNOWN.containsAll(t.getAllKeys())) return false;
        for (String key : new String[]{"block_entities", "block_ticks", "fluid_ticks", "entities"}) {
            if (t.get(key) instanceof ListTag l && !l.isEmpty()) return false;
        }
        if (!t.getCompound("CarvingMasks").isEmpty()) return false;
        if (t.get("PostProcessing") instanceof ListTag post) {
            for (Tag p : post) if (!(p instanceof ListTag l) || !l.isEmpty()) return false;
        }
        CompoundTag structures = t.getCompound("structures");
        if (!structures.getCompound("starts").isEmpty() || !structures.getCompound("References").isEmpty()) return false;
        for (Tag s : t.getList("sections", Tag.TAG_COMPOUND)) {
            for (Tag block : ((CompoundTag) s).getCompound("block_states").getList("palette", Tag.TAG_COMPOUND)) {
                if (!"minecraft:air".equals(((CompoundTag) block).getString("Name"))) return false;
            }
        }
        // Tensura keeps ambient magicules on every full chunk. A full store is what a new chunk gets; a drained one has to be kept.
        CompoundTag storage = t.getCompound("ManasCoreStorage");
        for (String key : storage.getAllKeys()) {
            if (!"manascore_registry_storage".equals(key)) return false;
            for (Tag e : storage.getList(key, Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) e;
                if (!"tensura:chunk_storage".equals(c.getString("manascore_registry_storage_id"))) return false;
                if (!c.contains("magicule") || !c.contains("maxMagicule") || c.getDouble("magicule") < c.getDouble("maxMagicule")) return false;
            }
        }
        return true;
    }

    /** The save hook: the tag to store, or null, which removes the chunk from disk. Never throws. */
    public static CompoundTag filter(ServerLevel level, CompoundTag tag) {
        try {
            if (level.dimension() != Labyrinth.MEGA_DIMENSION || !MegaConfig.get(MegaConfig.SKIP_EMPTY_CHUNKS) || !isDroppable(tag)) return tag;
            DROPPED.incrementAndGet();
            return null;
        } catch (RuntimeException e) {
            LOG.warn("[anime_multiverse] A dungeon chunk could not be checked for emptiness; it is saved as usual: {}", e.toString());
            return tag;
        }
    }

    // ---------------------------------------------------------------- compaction of files already on disk

    public record Report(int files, int chunks, int empty, long before, long after, int failed) {
        public String text() {
            return String.format("%d region files, %d chunks, %d empty; %.1f MB -> %.1f MB%s", files, chunks, empty, before / 1e6, after / 1e6,
                    failed == 0 ? "" : "; " + failed + " files left alone (unreadable or not writable, see the log)");
        }
    }

    /** Rewrites every region file of {@code dir} without its empty chunks; {@code write = false} only counts. A file with anything odd is left as it is. */
    public static Report compact(Path dir, boolean write) {
        int files = 0, chunks = 0, empty = 0, failed = 0;
        long before = 0, after = 0;
        if (!Files.isDirectory(dir)) return new Report(0, 0, 0, 0, 0, 0);
        List<Path> list;
        try (Stream<Path> s = Files.list(dir)) {
            list = s.filter(f -> f.getFileName().toString().endsWith(".mca")).toList();
        } catch (IOException e) {
            LOG.warn("[anime_multiverse] {} could not be listed: {}", dir, e.toString());
            return new Report(0, 0, 0, 0, 0, 1);
        }
        for (Path f : list) {
            files++;
            long size = 0;
            try {
                size = Files.size(f);
                before += size;
                if (size < 8192) {                                   // no header: holds nothing
                    if (write) Files.delete(f);
                    continue;
                }
                byte[] in = Files.readAllBytes(f);
                ByteBuffer head = ByteBuffer.wrap(in);
                ByteBuffer header = ByteBuffer.allocate(8192);
                List<int[]> keep = new ArrayList<>();                // {from byte, length}
                int sector = 2, dropped = 0;
                for (int i = 0; i < 1024; i++) {
                    int entry = head.getInt(i * 4);
                    if (entry == 0) continue;
                    int from = (entry >>> 8) * 4096, length = (entry & 255) * 4096;
                    if (from < 8192 || length == 0 || from + 5 > in.length) throw new IOException("bad header entry " + i);
                    chunks++;
                    if (droppable(in, from, length)) {
                        dropped++;
                        continue;
                    }
                    header.putInt(i * 4, sector << 8 | entry & 255);
                    header.putInt(4096 + i * 4, head.getInt(4096 + i * 4));
                    keep.add(new int[]{from, length});
                    sector += entry & 255;
                }
                empty += dropped;
                long newSize = keep.isEmpty() ? 0 : sector * 4096L;
                if (write) {
                    if (keep.isEmpty()) Files.delete(f);
                    else if (dropped > 0) rewrite(f, header, in, keep);
                    else newSize = size;
                }
                after += dropped == 0 && !keep.isEmpty() ? size : newSize;
            } catch (IOException | RuntimeException e) {
                failed++;
                after += size;
                LOG.warn("[anime_multiverse] {} was left as it is: {}", f.getFileName(), e.toString());
            }
        }
        return new Report(files, chunks, empty, before, after, failed);
    }

    private static boolean droppable(byte[] in, int from, int sectorBytes) throws IOException {
        ByteBuffer b = ByteBuffer.wrap(in);
        int length = b.getInt(from), version = in[from + 4] & 255;
        if ((version & 128) != 0) return false;                      // stored in its own .mcc file: a big chunk, never empty
        if (length < 1 || length > sectorBytes - 4 || from + 4 + length > in.length) throw new IOException("bad chunk length");
        RegionFileVersion codec = RegionFileVersion.fromId(version);
        if (codec == null) return false;
        try (DataInputStream data = new DataInputStream(codec.wrap(new ByteArrayInputStream(in, from + 5, length - 1)))) {
            return isDroppable(NbtIo.read(data));
        }
    }

    /** New file beside the old one, flushed, then swapped in: a full disk or a crash leaves the old file whole. */
    private static void rewrite(Path file, ByteBuffer header, byte[] in, List<int[]> keep) throws IOException {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (FileChannel out = FileChannel.open(tmp, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                write(out, ByteBuffer.wrap(header.array()));
                for (int[] c : keep) {
                    ByteBuffer sectors = ByteBuffer.allocate(c[1]);  // zero padded: the last chunk of a file may be shorter than its sectors
                    sectors.put(in, c[0], Math.min(c[1], in.length - c[0])).rewind();
                    write(out, sectors);
                }
                out.force(true);
            }
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static void write(FileChannel out, ByteBuffer b) throws IOException {
        while (b.hasRemaining()) out.write(b);
    }

    private static Path regionDir(Path worldRoot) { return DimensionType.getStorageFolder(Labyrinth.MEGA_DIMENSION, worldRoot).resolve("region"); }

    // ---------------------------------------------------------------- server start, command, self-test

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EmptyChunks::onAboutToStart);
        SelfTests.register("prune.empty_chunk", EmptyChunks::selfTest);
    }

    /** Runs the compaction an admin asked for, before the dungeon dimension opens its files. */
    private static void onAboutToStart(ServerAboutToStartEvent e) {
        try {
            Path root = e.getServer().getWorldPath(LevelResource.ROOT);
            Path marker = root.resolve(MARKER);
            if (!Files.exists(marker)) return;
            LOG.info("[anime_multiverse] Compacting the dungeon's region files (asked for with /multiverse mega prune confirm) ...");
            Report r = compact(regionDir(root), true);
            LOG.info("[anime_multiverse] Dungeon compacted: {}", r.text());
            Files.delete(marker);
        } catch (IOException | RuntimeException ex) {
            LOG.warn("[anime_multiverse] The dungeon could not be compacted: {}", ex.toString());
        }
    }

    /** {@code /multiverse mega prune [confirm|cancel]} (the mega node already needs permission 2). */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("prune").executes(c -> report(c.getSource()))
                .then(Commands.literal("confirm").executes(c -> mark(c.getSource(), true)))
                .then(Commands.literal("cancel").executes(c -> mark(c.getSource(), false)));
    }

    private static int report(CommandSourceStack src) {
        MinecraftServer server = src.getServer();
        if (!SCANNING.compareAndSet(false, true)) {
            src.sendFailure(Component.literal("A scan is already running."));
            return 0;
        }
        Path dir = regionDir(server.getWorldPath(LevelResource.ROOT));
        src.sendSuccess(() -> Component.literal("Scanning the dungeon's region files ..."), false);
        Util.ioPool().execute(() -> {                                 // read only, off the server thread: thousands of chunks are decompressed
            try {
                Report r = compact(dir, false);
                server.execute(() -> src.sendSuccess(() -> Component.literal("Dungeon on disk: " + r.text() + ". Not saved since start: " + DROPPED.get()
                        + ". To free it: back up the world, /multiverse mega prune confirm, restart."), false));
            } finally {
                SCANNING.set(false);
            }
        });
        return 1;
    }

    private static int mark(CommandSourceStack src, boolean on) {
        Path marker = src.getServer().getWorldPath(LevelResource.ROOT).resolve(MARKER);
        try {
            if (on) Files.writeString(marker, "compact the Mega-Dungeon's region files at the next start\n");
            else Files.deleteIfExists(marker);
        } catch (IOException e) {
            src.sendFailure(Component.literal("Could not " + (on ? "set" : "clear") + " the request: " + e));
            return 0;
        }
        src.sendSuccess(() -> Component.literal(on ? "The dungeon's empty chunks are removed at the next server start. Back up the world first."
                : "Cancelled: nothing is compacted at the next start."), true);
        return 1;
    }

    /** On the real game's own chunk format (with every installed mod's data): an untouched void chunk is empty, one block makes it not. */
    private static SelfTests.Result selfTest(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return SelfTests.Result.fail("no mega dimension");
        ChunkPos at = new ChunkPos(-6000, -6000);                    // far from every floor, lane and pocket
        var chunk = level.getChunk(at.x, at.z);
        CompoundTag clean = ChunkSerializer.write(level, chunk);
        if (!isDroppable(clean)) return SelfTests.Result.fail("an untouched void chunk is not droppable, keys " + clean.getAllKeys());
        var pos = at.getMiddleBlockPosition(70);
        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        boolean kept = !isDroppable(ChunkSerializer.write(level, chunk));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        return kept ? SelfTests.Result.ok("empty chunk dropped, built chunk kept; " + DROPPED.get() + " saves skipped so far")
                : SelfTests.Result.fail("a chunk with a block would be dropped");
    }
}

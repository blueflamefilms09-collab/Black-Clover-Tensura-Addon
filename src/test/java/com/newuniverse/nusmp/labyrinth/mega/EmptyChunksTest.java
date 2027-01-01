package com.newuniverse.nusmp.labyrinth.mega;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class EmptyChunksTest {

    private static CompoundTag chunk(String block) {
        CompoundTag state = new CompoundTag();
        state.putString("Name", block);
        ListTag palette = new ListTag();
        palette.add(state);
        CompoundTag states = new CompoundTag();
        states.put("palette", palette);
        CompoundTag section = new CompoundTag();
        section.put("block_states", states);
        ListTag sections = new ListTag();
        sections.add(section);
        CompoundTag t = new CompoundTag();
        t.putString("Status", "minecraft:full");
        t.put("sections", sections);
        return t;
    }

    private static CompoundTag magicules(double now) {
        CompoundTag store = new CompoundTag();
        store.putString("manascore_registry_storage_id", "tensura:chunk_storage");
        store.putDouble("magicule", now);
        store.putDouble("maxMagicule", 500);
        ListTag list = new ListTag();
        list.add(store);
        CompoundTag all = new CompoundTag();
        all.put("manascore_registry_storage", list);
        CompoundTag t = chunk("minecraft:air");
        t.put("ManasCoreStorage", all);
        return t;
    }

    @Test
    void onlyChunksWithNothingOfTheirOwnAreDropped() {
        assertTrue(EmptyChunks.isDroppable(chunk("minecraft:air")));
        assertTrue(EmptyChunks.isDroppable(magicules(500)));
        assertFalse(EmptyChunks.isDroppable(chunk("minecraft:stone")));
        assertFalse(EmptyChunks.isDroppable(magicules(100)), "drained magicules");
        CompoundTag modData = chunk("minecraft:air");
        modData.put("neoforge:attachments", new CompoundTag());
        assertFalse(EmptyChunks.isDroppable(modData), "unknown data");
        CompoundTag chest = chunk("minecraft:air");
        ListTag entities = new ListTag();
        entities.add(new CompoundTag());
        chest.put("block_entities", entities);
        assertFalse(EmptyChunks.isDroppable(chest));
        assertFalse(EmptyChunks.isDroppable(null));
    }

    /** A region file with the given chunks, one sector each, zlib, in header slots 0, 1, 2 ... */
    private static byte[] region(CompoundTag... chunks) throws Exception {
        ByteBuffer file = ByteBuffer.allocate((2 + chunks.length) * 4096);
        for (int i = 0; i < chunks.length; i++) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(RegionFileVersion.VERSION_DEFLATE.wrap(bytes))) {
                NbtIo.write(chunks[i], out);
            }
            file.putInt(i * 4, (2 + i) << 8 | 1);
            file.putInt(4096 + i * 4, 1000 + i);
            file.position((2 + i) * 4096);
            file.putInt(bytes.size() + 1).put((byte) 2).put(bytes.toByteArray());
        }
        return file.array();
    }

    @Test
    void compactionKeepsBuiltChunksByteForByte(@TempDir Path dir) throws Exception {
        Path mixed = dir.resolve("r.0.0.mca"), empty = dir.resolve("r.1.0.mca"), broken = dir.resolve("r.2.0.mca");
        byte[] in = region(chunk("minecraft:air"), chunk("minecraft:stone"));
        Files.write(mixed, in);
        Files.write(empty, region(chunk("minecraft:air")));
        byte[] bad = region(chunk("minecraft:air"));
        bad[2 * 4096 + 6] ^= 0x55;                                   // damaged data: the file must not be touched
        Files.write(broken, bad);

        EmptyChunks.Report dry = EmptyChunks.compact(dir, false);
        assertArrayEquals(in, Files.readAllBytes(mixed), "a report changes nothing");
        assertTrue(Files.exists(empty));

        EmptyChunks.Report done = EmptyChunks.compact(dir, true);
        assertEquals(dry.empty(), done.empty());
        assertEquals(2, done.empty());
        assertEquals(1, done.failed());
        assertFalse(Files.exists(empty));
        assertArrayEquals(bad, Files.readAllBytes(broken));
        ByteBuffer out = ByteBuffer.wrap(Files.readAllBytes(mixed));
        assertEquals(3 * 4096, out.capacity());
        assertEquals(0, out.getInt(0));
        assertEquals(2 << 8 | 1, out.getInt(4));
        assertEquals(1001, out.getInt(4096 + 4), "timestamp");
        assertArrayEquals(Arrays.copyOfRange(in, 3 * 4096, 4 * 4096), Arrays.copyOfRange(out.array(), 2 * 4096, 3 * 4096));
    }
}

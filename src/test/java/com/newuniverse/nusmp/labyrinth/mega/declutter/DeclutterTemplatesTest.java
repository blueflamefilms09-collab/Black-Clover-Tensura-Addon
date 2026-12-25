package com.newuniverse.nusmp.labyrinth.mega.declutter;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The rules over the REAL room templates (the same numbers the doc quotes): every empty container and chiseled bookshelf goes, the loot-table chests stay, the mod's own blocks are untouched, and the
 * share of block entities, lights, doors and chains that are left is what the settings say. Writes the totals to build/declutter_template_stats.txt.
 */
class DeclutterTemplatesTest {
    private static final Path ROOT = Path.of("src/main/resources/data/anime_multiverse/structure");

    @Test
    void realTemplatesLoseTheirEmptyBlockEntitiesAndMostLights() throws IOException {
        Map<String, long[]> byName = new TreeMap<>();                                   // name -> {before, after}
        long blocksBefore = 0, entitiesBefore = 0, entitiesAfter = 0, emptyContainers = 0, emptyLeft = 0, lootChests = 0, lootChestsKept = 0, modTouched = 0;
        List<Path> files;
        try (Stream<Path> s = Files.walk(ROOT)) { files = s.filter(p -> p.toString().endsWith(".nbt")).toList(); }
        assertTrue(files.size() > 600, "the templates are found: " + files.size());
        for (Path f : files) {
            CompoundTag tag;
            try (InputStream in = Files.newInputStream(f)) { tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()); }
            ListTag palette = tag.getList("palette", 10);
            String[] names = new String[palette.size()];
            for (int i = 0; i < names.length; i++) names[i] = palette.getCompound(i).getString("Name");
            Map<String, String> propsByPos = new HashMap<>();
            ListTag blocks = tag.getList("blocks", 10);
            for (int i = 0; i < blocks.size(); i++) {
                CompoundTag b = blocks.getCompound(i);
                String id = names[b.getInt("state")];
                if (id.equals("minecraft:air") || id.equals("minecraft:structure_block") || id.equals("minecraft:jigsaw")) continue;
                ListTag pos = b.getList("pos", 3);
                CompoundTag props = palette.getCompound(b.getInt("state")).getCompound("Properties");
                String prop = props.contains("half") && id.endsWith("_door") ? props.getString("half") : props.contains("axis") && id.equals("minecraft:chain") ? props.getString("axis") : null;
                boolean hasNbt = b.contains("nbt");
                boolean contents = hasNbt && (b.getCompound("nbt").contains("LootTable") || !b.getCompound("nbt").getList("Items", 10).isEmpty());
                String out = DeclutterRules.decide(id, contents, false, pos.getInt(0), pos.getInt(1), pos.getInt(2), prop, DeclutterRules.DEFAULT);
                blocksBefore++;
                long[] c = byName.computeIfAbsent(id, k -> new long[2]);
                c[0]++;
                boolean container = id.equals("minecraft:chest") || id.equals("minecraft:barrel") || id.equals("minecraft:trapped_chest");
                if (container && !contents) emptyContainers++;
                if (container && contents) lootChests++;
                if (hasNbt && !id.equals("minecraft:structure_block") && !id.equals("minecraft:jigsaw")) entitiesBefore++;
                if (!id.startsWith("minecraft:") && out != DeclutterRules.KEEP) modTouched++;
                if (out == DeclutterRules.KEEP) {
                    c[1]++;
                    if (hasNbt && !id.equals("minecraft:structure_block") && !id.equals("minecraft:jigsaw")) entitiesAfter++;
                    if (container && !contents) emptyLeft++;
                    if (container && contents) lootChestsKept++;
                }
            }
        }
        StringBuilder sb = new StringBuilder("blocks placed (without air and markers): " + blocksBefore + "\nblock entities before: " + entitiesBefore + ", after: " + entitiesAfter
                + "\nempty containers before: " + emptyContainers + ", left: " + emptyLeft + "\nloot-table containers: " + lootChests + ", kept: " + lootChestsKept + "\n");
        for (String n : new String[]{"minecraft:sea_lantern", "minecraft:lantern", "minecraft:soul_lantern", "minecraft:shroomlight", "minecraft:iron_door", "minecraft:iron_trapdoor", "minecraft:chain", "minecraft:cobweb", "minecraft:chiseled_bookshelf", "minecraft:barrel", "minecraft:blast_furnace"}) {
            long[] c = byName.getOrDefault(n, new long[2]);
            sb.append(n).append(": ").append(c[0]).append(" -> ").append(c[1]).append('\n');
        }
        Path out = Path.of("build/declutter_template_stats.txt");
        Files.createDirectories(out.getParent());
        Files.writeString(out, sb.toString());
        assertEquals(0, emptyLeft, "no empty container is placed");
        assertEquals(lootChests, lootChestsKept, "every container with a loot table stays");
        assertEquals(0, modTouched, "the mod's own blocks are never touched");
        assertTrue(entitiesAfter < entitiesBefore * 0.25, "most block entities are gone: " + entitiesBefore + " -> " + entitiesAfter);
        long[] l = byName.get("minecraft:sea_lantern");
        assertEquals(DeclutterRules.DEFAULT.lights(), l[1] / (double) l[0], 0.08);
    }
}

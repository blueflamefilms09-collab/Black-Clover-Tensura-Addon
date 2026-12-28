package com.newuniverse.nusmp.labyrinth.mega.theme;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** 7.80.0: the dress of every shipped theme is usable and its own, and {@link ThemeDresser} keeps its rules in a plain test room. */
class ThemeDressTest {
    private static List<ThemeDef> themes() throws IOException {
        List<ThemeDef> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(Path.of("src/main/resources/data/anime_multiverse/mega/themes"))) {
            for (Path p : s.sorted().toList()) {
                ThemeDef.Parsed r = ThemeDef.parse(p.getFileName().toString().replace(".json", ""), MiniJson.parse(Files.readString(p)));
                assertEquals(List.of(), r.warnings(), p.toString());
                assertNotNull(r.def().dress(), p + " has no dress");
                out.add(r.def());
            }
        }
        assertEquals(27, out.size());
        return out;
    }

    @Test
    void everyDressIsRealSafeAndItsOwn() throws IOException {
        Predicate<String> vanilla = new HashSet<>(Files.readAllLines(Path.of("tools/labyrinth/vanilla_blocks_1_21_1.txt")).stream().map(l -> l.startsWith("minecraft:") ? l : "minecraft:" + l).toList())::contains;
        Set<List<String>> signs = new HashSet<>();
        Set<Integer> mists = new HashSet<>();
        for (ThemeDef d : themes()) {
            for (String b : d.dress().blocks()) assertTrue(vanilla.test(b), d.id() + ": " + b);
            for (String b : List.of(d.dress().ground(), d.dress().heapLow(), d.dress().heapTop()))      // what people walk on or into: no burn, no slip, no web
                assertFalse(b.contains("magma") || b.endsWith("ice") || b.contains("cobweb") || b.contains("soul_sand"), d.id() + ": " + b);
            for (String b : d.dress().blocks()) assertFalse(b.matches(".*(sand|gravel|powder|anvil|redstone.*|gold_block|diamond.*|emerald.*|iron_block)"), d.id() + ": " + b + " falls, powers or is worth money");
            assertNotEquals("minecraft:black_concrete", d.dress().ground(), d.id() + ": a pure black floor looks like a hole");
            assertTrue(d.dress().groundShare() > .05 && d.dress().veinShare() > .05, d.id());
            assertTrue(signs.add(d.dress().crest()), d.id() + " shares its sign");
            assertTrue(mists.add(d.dress().mist()), d.id() + " shares its mist");
            ThemeDef worn = d.dress().over(d);
            assertEquals(List.of(), ThemeSwap.problems(worn.families(), worn.explicit(), vanilla), d.id());
        }
    }

    @Test
    void theRoomKeepsItsWaysAndItsThings() throws IOException {
        for (ThemeDef def : themes()) {
            ThemeDresser r = new ThemeDresser(27, 48, 27, 8);
            for (int y = 0; y < 48; y++) for (int z = 0; z < 27; z++) for (int x = 0; x < 27; x++)
                r.cells[r.at(x, y, z)] = x < 2 || z < 2 || x > 24 || z > 24 || y <= 8 || y > 36 ? ThemeDresser.WALL : ThemeDresser.AIR;
            int chest = r.at(13, 9, 2), light = r.at(13, 20, 2);
            r.cells[chest] = ThemeDresser.OTHER;
            r.cells[light] = ThemeDresser.LIGHT;
            Map<Integer, String> out = r.dress(def.dress(), List.of(new int[] {13, 9, 25}, new int[] {13, 9, 24}), List.of(new int[] {3, 9, 13}), 1000, 56, -3000, 7);
            assertFalse(out.containsKey(chest), def.id());
            assertFalse(out.containsKey(light), def.id());
            assertTrue(out.containsValue(def.dress().crestGlow()) && out.containsValue(def.dress().crestBody()), def.id() + " shows no sign");
            for (int at : out.keySet()) {
                int x = at % 27, z = at / 27 % 27, y = at / (27 * 27);
                if (r.cells[at] == ThemeDresser.WALL || y >= ThemeDresser.LANE) continue;
                assertTrue(x == 2 || z == 2 || x == 24 || z == 24, def.id() + " stands in the way at " + x + " " + y + " " + z);
                assertFalse(Math.abs(x - 13) <= 5 && z >= 20, def.id() + " blocks the door");
                assertFalse(Math.abs(x - 3) <= 3 && Math.abs(z - 13) <= 3, def.id() + " crowds a marker");
            }
            assertEquals(out, copy(r).dress(def.dress(), List.of(new int[] {13, 9, 25}, new int[] {13, 9, 24}), List.of(new int[] {3, 9, 13}), 1000, 56, -3000, 7), "the same room twice");
        }
    }

    private static ThemeDresser copy(ThemeDresser r) {
        ThemeDresser c = new ThemeDresser(r.sx, r.sy, r.sz, r.floor);
        System.arraycopy(r.cells, 0, c.cells, 0, r.cells.length);
        return c;
    }

    @Test
    void aBrokenDressIsLeftOff() {
        List<String> warn = new ArrayList<>();
        assertNull(ThemeDress.parse(Map.of("cloth", "red"), warn));
        assertEquals(1, warn.size());
        assertNull(ThemeDress.parse(null, warn));
        assertEquals(1, warn.size());
    }
}

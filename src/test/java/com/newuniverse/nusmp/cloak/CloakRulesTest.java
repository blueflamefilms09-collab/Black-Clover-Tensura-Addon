package com.newuniverse.nusmp.cloak;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import static com.newuniverse.nusmp.cloak.CloakRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** A cloak from a client can never be anything the table does not offer, and every choice has its model, its words and its picture. */
class CloakRulesTest {
    private static final Path A = Path.of("src/main/resources/assets/anime_multiverse"), D = Path.of("src/main/resources/data");

    @Test void anyNumberBecomesACloak() {
        Random r = new Random(1);
        for (int i = 0; i < 20000; i++) {
            int c = clean(r.nextInt());
            for (int f = 0; f <= UP; f++) assertTrue(get(c, f) < count(f));
            assertEquals(c, clean(c)); assertTrue(hooded(c) || get(c, UP) == 0);
        }
        for (int i = 0; i < SAMPLE_COUNT; i++) assertEquals(sampleCut(i), clean(sampleCut(i)));
        assertEquals(PLAIN, with(with(PLAIN, CLOTH, 3), CLOTH, get(PLAIN, CLOTH)));
    }

    @Test void onlyColoursInTheCloakAreAskedFor() {
        int c = with(with(with(with(0, CLOTH, 15), TRIM, 14), LINING, 14), THREAD, 1);
        assertEquals(new TreeSet<>(List.of(14, 15)), dyes(c, 0)); assertEquals(new TreeSet<>(List.of(1, 14, 15)), dyes(c, READY[4]));
        for (long b : READY) { assertNotEquals(0, b); assertEquals(b, flip(flip(b))); }
        assertEquals(1L << 7, flip(1));
    }

    @Test void threeCoresAtMostAndEachEffectOnce() {
        String a = "anime_multiverse:spirit_core_earth", b = "anime_multiverse:devil_core_lucifero", c = "anime_multiverse:spirit_core_fire", d = "anime_multiverse:shadow_core", e = "anime_multiverse:core_aegis";
        assertEquals(CloakCores.of(a).bonus(), CloakCores.of(b).bonus()); assertEquals(List.of(a, c, d), CloakCores.clean(List.of(a, b, "minecraft:dirt", c, c, d, e), 9)); assertEquals(List.of(), CloakCores.clean(List.of(a), 0));
        var m = CloakCores.shares(List.of(a, c), 3, .5); assertEquals(2, m.size()); assertEquals(.175, m.get(CloakCores.of(a).bonus()), 1e-9); assertTrue(CloakCores.shares(List.of(a), 3, 0).isEmpty());
        CloakCores.all().forEach((id, k) -> assertTrue(k.percent() > 0 && k.percent() <= 50, id));                    // never more than half of a full armour set
        var n = need(PLAIN, READY[0], List.of(a, c), true, PLAIN, READY[0], List.of(c, e), 8, 4); assertEquals(0, n.wool()); assertEquals(4, n.string()); assertTrue(n.dyes().isEmpty()); assertEquals(List.of(a), n.cores()); assertEquals(List.of(e), n.back());
    }

    @Test void theLongCapeClearsTheLegBehind() {
        assertEquals(0, lift(3, 0));
        for (float amount = .2f; amount <= 1; amount += .1f) for (float s = 0; s < 10; s += .1f) {
            double leg = 1.4 * amount * Math.abs(Math.cos(s * .6662)), z = 13 * Math.sin(leg) + 3 * Math.cos(leg), down = 12 + 13 * Math.cos(leg) - 3 * Math.sin(leg), up = lift(s, amount);
            assertTrue(2.4 + down * Math.tan(up) >= z - .01, "the heel is behind the cape at " + s + ", " + amount); assertTrue(up < 1, "the cape does not fly");
        }
    }

    @Test void everyChoiceHasItsFiles() throws Exception {
        JsonObject all = JsonParser.parseString(Files.readString(A.resolve("cloak/parts.json"))).getAsJsonObject(), parts = all.getAsJsonObject("parts"), lang = JsonParser.parseString(Files.readString(A.resolve("lang/en_us.json"))).getAsJsonObject();
        String[] kind = {"shape", "pattern", "collar", "clasp"}; int most = 0;
        for (int f = 0; f < 4; f++) for (String n : NAMES[f]) {
            assertTrue(lang.has("cloak.anime_multiverse." + kind[f] + "." + n), n);
            if (f == PATTERN || n.equals("none")) continue;
            for (String up : n.endsWith("hood") ? List.of("", "_up") : List.of("")) {
                JsonObject p = parts.getAsJsonObject(kind[f] + "/" + n + up); assertNotNull(p, n);
                assertTrue(p.get("dst").getAsInt() + p.get("h").getAsInt() <= all.get("h").getAsInt());
                for (var b : p.getAsJsonObject("geo").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) most = Math.max(most, b.getAsJsonObject().getAsJsonArray("cubes").size());
            }
        }
        assertTrue(most <= 12, "boxes in one part: " + most);
        for (String f : List.of("models/block/cloak_table.json", "models/item/cloak_table.json", "models/item/cloak.json", "blockstates/cloak_table.json", "textures/entity/cloak/parts.png", "textures/entity/cloak/palette.png", "textures/block/cloak_table.png")) assertTrue(Files.exists(A.resolve(f)), f);
        for (String f : List.of("anime_multiverse/recipe/cloak_table.json", "anime_multiverse/loot_table/blocks/cloak_table.json", "anime_multiverse/curios/slots/cloak.json", "curios/tags/item/cloak.json", "anime_multiverse/advancement/squads/cloak_sewn.json")) assertTrue(Files.exists(D.resolve(f)), f);
        for (String k : List.of("item.anime_multiverse.cloak", "block.anime_multiverse.cloak_table", "curios.identifier.cloak")) assertTrue(lang.has(k), k);
    }
}

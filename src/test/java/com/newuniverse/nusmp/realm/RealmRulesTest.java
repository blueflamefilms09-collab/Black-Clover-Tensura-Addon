package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmPlan.Fill;
import com.newuniverse.nusmp.realm.RealmPlan.Plan;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RealmRulesTest {
    private static final Path RES = Path.of("src/main/resources");

    @Test
    void realmsAreFoundByIdSigilAndNickname() {
        assertEquals(Realm.WITCHES, Realm.byId("witches_forest"));
        assertEquals(Realm.WITCHES, Realm.byId("Witch"));
        assertEquals(Realm.SEA, Realm.byId("tide_gate_sigil"));
        assertEquals(Realm.SEA, Realm.byId(" SEA "));
        assertNull(Realm.byId("moon"));
        assertNull(Realm.byId(null));
    }

    @Test
    void aTearOpensOnlyWithRoomAndNoNeighbour() {
        assertTrue(RealmRules.opens(0.1, 0, 0));
        assertFalse(RealmRules.opens(0.9, 0, 0));
        assertFalse(RealmRules.opens(0.1, RealmRules.MAX_TEARS, 0));
        assertFalse(RealmRules.opens(0.1, 0, 1));
        assertTrue(RealmRules.opens(0.5, 0.6, 3, 0));
        assertFalse(RealmRules.opens(0.5, 0.0, 3, 0));
    }

    @Test
    void theRollComesOncePerWindow() {
        assertFalse(RealmRules.attemptDue(1000, 1000 - RealmRules.ATTEMPT_EVERY + 1));
        assertTrue(RealmRules.attemptDue(1000, 1000 - RealmRules.ATTEMPT_EVERY));
    }

    @Test
    void gatesLastLongerThanTearsAndBothRunOut() {
        assertTrue(RealmRules.expiry(100, true) > RealmRules.expiry(100, false));
        assertTrue(RealmRules.alive(100, RealmRules.expiry(100, false) - 1));
        assertFalse(RealmRules.alive(RealmRules.expiry(100, false), RealmRules.expiry(100, false)));
    }

    @Test
    void biomesChooseTheRealm() {
        assertEquals(Realm.WITCHES, RealmRules.realmFor(true, false, 0.9));
        assertEquals(Realm.SEA, RealmRules.realmFor(false, true, 0.1));
        assertNull(RealmRules.realmFor(false, false, 0.1));
        assertEquals(Realm.WITCHES, RealmRules.realmFor(true, true, 0.1));
        assertEquals(Realm.SEA, RealmRules.realmFor(true, true, 0.9));
    }

    @Test
    void theRingNeedsAllEightBlocksAndNotTheCentre() {
        assertEquals(8, RealmRules.RING.size());
        Set<String> seen = new HashSet<>();
        for (int[] o : RealmRules.RING) {
            assertFalse(o[0] == 0 && o[1] == 0, "the centre is not part of the ring");
            assertTrue(seen.add(o[0] + "," + o[1]), "no ring block twice");
        }
        assertTrue(RealmRules.ringComplete((dx, dz) -> true));
        assertFalse(RealmRules.ringComplete((dx, dz) -> !(dx == 1 && dz == 1)));
        int[] asked = {0};
        RealmRules.ringComplete((dx, dz) -> { asked[0]++; return true; });
        assertEquals(8, asked[0]);
    }

    @Test
    void flatnessIsAboutSpreadAndBand() {
        assertTrue(RealmRules.flatEnough(new int[]{70, 71, 72, 70, 71}, 66, 100, 5));
        assertFalse(RealmRules.flatEnough(new int[]{70, 80}, 66, 100, 5));
        assertFalse(RealmRules.flatEnough(new int[]{60, 61}, 66, 100, 5));
        assertFalse(RealmRules.flatEnough(new int[]{}, 0, 10, 5));
    }

    @Test
    void theSpiralNeverRepeatsAPlaceAndStaysNearby() {
        Set<String> seen = new HashSet<>();
        for (int k = 0; k < RealmBuilder.SEARCH; k++) {
            int[] p = RealmRules.spiral(k, 16);
            assertTrue(seen.add(p[0] + "," + p[1]), "spiral repeated at " + k);
            assertTrue(Math.abs(p[0]) <= 16 * 11 && Math.abs(p[1]) <= 16 * 11, "400 steps stay within 11 rings");
        }
        assertArrayEquals(new int[]{0, 0}, RealmRules.spiral(0, 16));
    }

    @Test
    void theCapsAreSmall() {
        assertTrue(RealmRules.MAX_TEARS <= 32);
        assertTrue(RealmRules.TEAR_LIFE < RealmRules.GATE_LIFE);
        assertTrue(RealmRules.ENTER_RADIUS < RealmRules.NEAR_MIN);
    }

    @Test
    void bothPlansAreBoundedAndTheirSpotsAreInsideThem() {
        for (Plan p : new Plan[]{RealmPlan.witches(), RealmPlan.seaTemple()}) {
            assertTrue(p.blocks() <= RealmPlan.MAX_BLOCKS, "plan writes " + p.blocks());
            assertTrue(p.blocks() > 1000);
            for (Fill f : p.fills()) {
                assertTrue(f.x1() <= f.x2() && f.y1() <= f.y2() && f.z1() <= f.z2(), "fill is normalised");
                assertTrue(f.x1() >= -60 && f.x2() <= 60 && f.z1() >= -60 && f.z2() <= 60 && f.y1() >= -12 && f.y2() <= 24, "fill inside the realm's box: " + f);
                assertTrue(f.block().matches("[a-z0-9_]+:[a-z0-9_/]+"), "block id " + f.block());
            }
            assertTrue(p.arrival().y() >= 1 && p.home().y() >= 1 && p.boss().y() >= 1);
            assertNotEquals(p.arrival(), p.home(), "the way home is not where you arrive");
            for (var c : p.chests()) assertTrue(c.loot().startsWith("minecraft:chests/"), c.loot());
        }
    }

    @Test
    void theWitchesPlanKeepsItsDoorsAndLairOpen() {
        Plan p = RealmPlan.witches();
        // the last fill that touches the hall's doorway cell is air, and the boss stands over the hall's floor
        Fill last = null;
        for (Fill f : p.fills()) if (f.x1() <= 0 && f.x2() >= 0 && f.z1() <= -20 && f.z2() >= -20 && f.y1() <= 2 && f.y2() >= 2) last = f;
        assertNotNull(last);
        assertEquals("minecraft:air", last.block(), "the doorway of the Queen's hall is open");
        assertTrue(p.boss().z() < -20, "the Queen stands inside her hall");
        for (var c : p.chests()) assertFalse(c.x() == p.boss().x() && c.z() == p.boss().z());
    }

    @Test
    void theSeaPlanNeverWritesAir() {
        for (Fill f : RealmPlan.seaTemple().fills()) assertNotEquals("minecraft:air", f.block(), "the temple stands in water: air would drain it");
    }

    @Test
    void theDimensionsTheirTypesTheRecipesAndTheBossFilesExist() throws IOException {
        for (String n : new String[]{"witches_forest", "sea_temple"}) {
            assertTrue(Files.exists(RES.resolve("data/anime_multiverse/dimension/" + n + ".json")));
            assertTrue(Files.exists(RES.resolve("data/anime_multiverse/dimension_type/" + n + ".json")));
            assertTrue(Files.readString(RES.resolve("data/anime_multiverse/dimension/" + n + ".json")).contains("anime_multiverse:" + n));
        }
        for (Realm r : Realm.values()) {
            assertTrue(Files.exists(RES.resolve("data/anime_multiverse/recipe/" + r.sigil() + ".json")), r.sigil() + " recipe");
            assertTrue(Files.exists(RES.resolve("assets/anime_multiverse/models/item/" + r.sigil() + ".json")), r.sigil() + " model");
            assertTrue(Files.exists(RES.resolve("assets/anime_multiverse/textures/item/" + r.sigil() + ".png")), r.sigil() + " texture");
            String lang = Files.readString(RES.resolve("assets/anime_multiverse/lang/en_us.json"));
            assertTrue(lang.contains("\"item.anime_multiverse." + r.sigil() + "\""), r.sigil() + " name");
        }
        assertTrue(Files.exists(RES.resolve("data/anime_multiverse/mega/pockets/bosses/witch_queen.json")));
        // the quest book's placeholder advancements these realms grant exist
        for (Realm r : Realm.values())
            assertTrue(Files.exists(RES.resolve("data/anime_multiverse/advancement/future/" + r.arc() + "_" + r.boss() + ".json")), r.arc() + " future boss advancement");
    }

    @Test
    void theServiceStaysOnTheServerAndBoundsItsState() throws IOException {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/realm/RealmService.java"));
        assertFalse(s.contains("net.minecraft.client") || s.contains("Minecraft.getInstance") || s.contains("com.mojang.blaze3d"), "common code never touches client classes");
        assertTrue(s.contains("removeEldestEntry"), "per-player maps are capped");
        assertTrue(s.contains("PlayerLoggedOutEvent"), "per-player state is dropped on logout");
        assertFalse(s.contains("static ServerPlayer"), "no static current player");
        String b = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/realm/RealmBuilder.java"));
        assertTrue(b.contains("// saved first"), "the build is recorded before it starts");
    }

    @Test
    void theGrandPlansAreBoundedVanillaAndLeaveTheBaseAlone() {
        for (RealmRules.Realm r : RealmRules.Realm.values()) {
            Plan base = r == RealmRules.Realm.WITCHES ? RealmPlan.witches() : RealmPlan.seaTemple();
            Plan g = RealmGrand.of(r);
            assertTrue(g.blocks() <= RealmGrand.MAX_BLOCKS && g.blocks() > 10_000, r + " grand writes " + g.blocks());
            for (Fill f : g.fills()) {
                assertTrue(f.block().startsWith("minecraft:"), "vanilla only: " + f.block());
                assertTrue(f.x1() >= -100 && f.x2() <= 100 && f.z1() >= -100 && f.z2() <= 100 && f.y1() >= -12 && f.y2() <= 40, "inside the box: " + f);
                if (r == RealmRules.Realm.SEA) assertNotEquals("minecraft:air", f.block(), "the sea never writes air");
                // the way-home pad (3 x 3 at y 0 around home) and the arrival and boss columns are never overwritten
                for (var sp : new RealmPlan.Spot[]{base.home(), base.arrival(), base.boss()}) {
                    boolean hits = f.x1() <= sp.x() + 1 && f.x2() >= sp.x() - 1 && f.z1() <= sp.z() + 1 && f.z2() >= sp.z() - 1 && f.y1() <= sp.y() + 1 && f.y2() >= sp.y() - 1;
                    assertFalse(hits, r + ": a grand fill covers a key spot " + sp + ": " + f);
                }
            }
        }
    }

    @Test
    void theEpGateLetsOnlyEnoughEpThrough() {
        assertTrue(RealmRules.epOk(250_000, 250_000, true));
        assertFalse(RealmRules.epOk(249_999, 250_000, true));
        assertTrue(RealmRules.epOk(0, 250_000, false), "gate off");
        assertTrue(RealmRules.epOk(0, 0, true), "need zero");
        assertFalse(RealmRules.epOk(Double.NaN, 1, true));
    }
}

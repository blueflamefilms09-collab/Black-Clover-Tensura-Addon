package com.newuniverse.nusmp.shishou.linked;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LinkedWorldsTest {
    @Test void islandIsARoundedConeThatEndsInAPoint() {
        assertEquals(LinkedIsland.RADIUS, LinkedIsland.radius(0), 1e-9);
        assertEquals(0.0, LinkedIsland.radius(LinkedIsland.DEPTH), 1e-9);
        for (int d = 1; d <= LinkedIsland.DEPTH; d++) assertTrue(LinkedIsland.radius(d) < LinkedIsland.radius(d - 1));
        assertEquals(0.0, LinkedIsland.radius(-1));
        assertTrue(LinkedIsland.ARENA_RADIUS < LinkedIsland.RADIUS);
        assertTrue(LinkedIsland.ARRIVAL.getZ() * LinkedIsland.ARRIVAL.getZ() < LinkedIsland.RADIUS * LinkedIsland.RADIUS, "visitors arrive on the island");
    }

    @Test void layerCostIsBounded() {
        long worst = Math.round(Math.PI * LinkedIsland.RADIUS * LinkedIsland.RADIUS) + 200;
        assertTrue(worst < 3200, "one layer must stay under about 3,200 blocks");
    }

    @Test void armyTableIsCompleteAndFallsBackToVanilla() {
        assertEquals(100, LinkedMobs.totalWeight());
        for (String[] r : LinkedMobs.TABLE) { assertTrue(r[1].startsWith("tensura:")); assertTrue(r[2].startsWith("minecraft:")); }
        assertEquals("tensura:zombie", LinkedMobs.row(0)[1]);
        assertEquals("tensura:greater_demon", LinkedMobs.row(99)[1]);
    }

    @Test void bossIsBoundedServerSideAndNeverSaved() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/linked/LichBossEntity.java"));
        assertTrue(s.contains("shouldBeSaved() { return false; }"));
        assertTrue(LichBossEntity.MINION_CAP <= 14 && LichBossEntity.TARGET_CAP <= 12);
        for (String f : new String[]{"LichBossEntity", "LinkedWorlds", "LinkedIsland", "LinkedMobs"})
            assertFalse(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/linked/" + f + ".java")).contains("net.minecraft.client"), f);
    }

    @Test void dimensionFilesExist() {
        assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/dimension/linked_worlds.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/dimension_type/linked_worlds.json")));
    }

    @Test void portalBlockHasItsFilesAndTravelsThroughTheServerEntry() throws Exception {
        String r = "src/main/resources/assets/anime_multiverse/";
        for (String f : new String[]{"blockstates/linked_portal.json", "models/block/linked_portal.json", "models/item/linked_portal.json", "textures/block/linked_portal.png"})
            assertTrue(Files.exists(Path.of(r + f)), f);
        String b = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/labyrinth/gate/LinkedPortalBlock.java"));
        assertTrue(b.contains("LinkedWorlds.enter(p)") && b.contains("LinkedWorlds.leave(p)"));
        assertFalse(b.contains("net.minecraft.client"));
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/labyrinth/gate/GateRegistry.java")).contains("\"linked_portal\""));
    }
}

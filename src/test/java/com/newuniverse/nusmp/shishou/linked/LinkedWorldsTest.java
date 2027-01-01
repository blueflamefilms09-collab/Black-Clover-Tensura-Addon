package com.newuniverse.nusmp.shishou.linked;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** 6.88: the Linked Worlds dimension and the Dungeon Master are replaced by Nameless's island; the old ids and doors stay as inert / rerouted stubs. */
class LinkedWorldsTest {
    private static String src(String f) throws Exception { return Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/linked/" + f + ".java")); }

    @Test void theOldDimensionAndIslandBuilderAreGone() {
        assertFalse(Files.exists(Path.of("src/main/resources/data/anime_multiverse/dimension/linked_worlds.json")));
        assertFalse(Files.exists(Path.of("src/main/resources/data/anime_multiverse/dimension_type/linked_worlds.json")));
        assertFalse(Files.exists(Path.of("src/main/java/com/newuniverse/nusmp/shishou/linked/LinkedIsland.java")));
        assertFalse(Files.exists(Path.of("src/main/java/com/newuniverse/nusmp/shishou/linked/LinkedData.java")));
    }

    @Test void theDungeonMasterTypeStaysRegisteredButIsInertAndNeverSaved() throws Exception {
        String s = src("LichBossEntity");
        assertTrue(s.contains("public static final boolean INERT = true;") && s.contains("if (INERT) { discard(); return; }"));
        assertTrue(s.contains("shouldBeSaved() { return false; }"));
        assertTrue(src("LinkedEntities").contains("\"dungeon_lich\""), "the entity id stays registered so nothing that names it breaks");
        for (String f : new String[]{"LichBossEntity", "LinkedWorlds", "LinkedMobs", "LinkedEntities"}) assertFalse(src(f).contains("net.minecraft.client"), f);
    }

    @Test void theOldDoorsLeadToNamelessIslandNotToAMissingDimension() throws Exception {
        String w = src("LinkedWorlds");
        assertTrue(w.contains("JeanQuest.ascend") && w.contains("ArcArenaTravel.leave"));
        assertFalse(w.contains("linked_worlds\"") && w.contains("ResourceKey.create"), "no reference to the removed dimension key");
        String r = "src/main/resources/assets/anime_multiverse/";
        for (String f : new String[]{"blockstates/linked_portal.json", "models/block/linked_portal.json", "models/item/linked_portal.json", "textures/block/linked_portal.png"})
            assertTrue(Files.exists(Path.of(r + f)), f);
        String b = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/labyrinth/gate/LinkedPortalBlock.java"));
        assertTrue(b.contains("LinkedWorlds.enter(p)") && b.contains("LinkedWorlds.leave(p)"));
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/labyrinth/gate/GateRegistry.java")).contains("\"linked_portal\""));
    }

    @Test void theSkillTakerBreaksNamelessLockNotTheOldWard() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/SystemService.java"));
        assertTrue(s.contains("NamelessBoss") && s.contains("Cause.STEAL"));
        assertFalse(s.contains("lich.breakWard()"));
    }

    @Test void armyTableIsCompleteAndFallsBackToVanilla() {
        assertEquals(100, LinkedMobs.totalWeight());
        for (String[] r : LinkedMobs.TABLE) { assertTrue(r[1].startsWith("tensura:")); assertTrue(r[2].startsWith("minecraft:")); }
    }
}

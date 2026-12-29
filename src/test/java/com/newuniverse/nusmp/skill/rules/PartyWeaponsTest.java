package com.newuniverse.nusmp.skill.rules;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static com.newuniverse.nusmp.skill.rules.PartyWeapons.Weapon.*;
import static org.junit.jupiter.api.Assertions.*;

class PartyWeaponsTest {
    @Test
    void everyListedMoveExists() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/PartyTable.java")) + Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/KrenaKit.java"))
            + Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/DogoraKit.java"))
            + Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/CecileKit.java"));
        for (String hero : new String[]{"krena", "dogora", "cecile", "keel", "sophie", "formar", "igunomas"})
            for (String move : PartyWeapons.listed(hero)) assertTrue(src.contains("new Move(\"" + move + "\""), hero + ": no move " + move);
    }

    @Test
    void weaponNames() {
        assertTrue(PartyWeapons.named(SWORD, "demon_slayer_sword"));
        assertTrue(PartyWeapons.named(AXE, "netherite_axe"));
        assertFalse(PartyWeapons.named(AXE, "diamond_pickaxe"));
        assertTrue(PartyWeapons.named(STAFF, "cantors_cinderstaff"));
        assertTrue(PartyWeapons.named(STAFF, "wand_of_bubbles"));
        assertTrue(PartyWeapons.named(STAFF, "wand_o_wisp"));
        assertFalse(PartyWeapons.named(STAFF, "megumins_staff_charm"));
        assertTrue(PartyWeapons.named(BOW, "veilbow"));
        assertFalse(PartyWeapons.named(BOW, "rainbow_dye"));
        assertNull(PartyWeapons.needed("dogora", "war_roar"));
        assertNull(PartyWeapons.needed("shia", "tiger"));
        assertEquals(SWORD, PartyWeapons.needed("krena", "slash"));
    }
}

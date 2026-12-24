package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** A skill with several moves must turn its own mode wheel, or only the first move is ever reachable. */
class PartyWheelTest {
    @Test
    void partySkillsTurnTheirWheel() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/PartyHeroSkill.java"));
        assertTrue(src.contains("public int nextMode("), "PartyHeroSkill must override nextMode");
    }

    @Test
    void everySkillOfTheModTurnsItsWheelByDefault() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/NUSkill.java"));
        assertTrue(src.contains("public int nextMode("), "NUSkill must not fall back to Tensura's nextMode, which always answers 0");
    }
}

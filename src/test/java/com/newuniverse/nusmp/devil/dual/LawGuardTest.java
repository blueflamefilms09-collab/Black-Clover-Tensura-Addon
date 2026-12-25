package com.newuniverse.nusmp.devil.dual;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.*;
import org.junit.jupiter.api.Test;

class LawGuardTest {
    @Test void rules() {
        assertTrue(LawGuardRules.ownEffect("anime_multiverse:kneeling"));
        assertFalse(LawGuardRules.ownEffect("tensura:curse"));
        assertTrue(LawGuardRules.fromLawManipulation("io.github.manasmods.tensura.ability.skill.extra.LawManipulationSkill"));
        assertFalse(LawGuardRules.fromLawManipulation("net.minecraft.world.item.MilkBucketItem"));
        assertTrue(LawGuardRules.blocks(true, true, true));
        assertFalse(LawGuardRules.blocks(false, true, true));
        assertFalse(LawGuardRules.blocks(true, true, false));
    }

    /** No data file may put one of this mod's effects into Tensura's Law Manipulation tag. */
    @Test void noOwnEffectInLawTag() throws IOException {
        Path dir = Path.of("src/main/resources/data/tensura/tags/mob_effect");
        if (!Files.isDirectory(dir)) return;
        try (Stream<Path> s = Files.walk(dir)) {
            for (Path p : s.filter(Files::isRegularFile).collect(Collectors.toList()))
                assertFalse(Files.readString(p).contains("anime_multiverse:"), p + " lists a mod effect");
        }
    }
}

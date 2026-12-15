package com.newuniverse.nusmp.shishou.system;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SystemRulesTest {
    @Test void canonRankNumbers() {
        assertEquals(10, SystemRules.rankFor(5500));
        assertEquals(11, SystemRules.rankFor(6600));
        assertEquals(SystemRules.BASE_RANK, SystemRules.rankFor(0));
        assertEquals(SystemRules.MAX_RANK, SystemRules.rankFor(Long.MAX_VALUE / 2));
        assertEquals(55, SystemRules.pointsFor(10, 11));
    }

    @Test void theAnimeStoryPointsAddUp() {
        // canon: 25 + 55 - (5 + 5 + 6 + 18 + 10 + 8 + 10) = 18 left
        SystemState s = new SystemState();
        for (SystemRules.Node n : SystemRules.STORY_ORDER) s.storyBuy(n);
        s.givePoints(SystemRules.POINTS_PER_RANK);
        assertEquals(18, s.points());
    }

    @Test void nodeCostsAreTheCanonOnes() {
        assertEquals(5, SystemRules.Node.FORM_TRANSFORMATION.cost);
        assertEquals(18, SystemRules.Node.DOPPELGANGER_MAX.cost);
        assertEquals(10, SystemRules.Node.SKILL_TAKER_SP.cost);
        assertEquals(SystemRules.Node.DOPPELGANGER_MAX.ordinal(), SystemRules.Node.DOPPELGANGER_SP.requires);
        assertEquals(SystemRules.Node.SPACE_TIME.ordinal(), SystemRules.Node.FINISHING_FLASH.requires);
        assertEquals(SystemRules.Node.PARALLEL_THOUGHT.ordinal(), SystemRules.Node.HIGH_SPEED_THOUGHT.requires);
    }

    @Test void releaseAndAuthorityAreBounded() {
        SystemState s = new SystemState();
        long t = 5000;
        assertTrue(s.canRelease(t));
        s.startRelease(t);
        assertFalse(s.canRelease(t + 1));
        assertTrue(s.durability(t) <= SystemRules.DURABILITY_MAX - SystemRules.RELEASE_DURABILITY);
        assertFalse(s.canAuthority(t));                                            // the System Lady has not come
        s.setStage(SystemState.STAGE_LADY);
        assertTrue(s.canAuthority(t));
        s.startAuthority(t);
        assertFalse(s.canAuthority(t + SystemRules.AUTHORITY_TICKS + 1));         // once a day
        assertTrue(s.canAuthority(t + SystemRules.AUTHORITY_DAY_TICKS + 1));
        assertTrue(SystemRules.AUTHORITY_TARGET_CAP <= 16 && SystemRules.AUTHORITY_RANGE <= 25 && SystemRules.AUTHORITY_TICKS <= 1200);
    }

    @Test void theLogIsBounded() {
        SystemState s = new SystemState();
        for (int i = 0; i < 500; i++) s.announce("line " + i);
        assertEquals(SystemRules.LOG_MAX, s.logAll().size());
        assertEquals("line 499", s.recent(1).get(0));
    }

    @Test void theSceneBeatsMatchOnBothSides() throws Exception {
        String svc = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/SystemService.java"));
        String cl = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/shishou/system/SystemScene.java"));
        assertTrue(svc.contains("B_ANGEL = 6, B_FIGHT = 7, B_FAREWELL = 8, B_DISSOLVE = 9, B_END = 10"));
        assertTrue(cl.contains("ANGEL = 6, FIGHT = 7, FAREWELL = 8, DISSOLVE = 9, END = 10"));
    }

    @Test void theSystemNamesNoClientClass() throws Exception {
        for (String f : new String[]{"SystemService", "SystemNet", "SystemState", "SystemData", "SystemRules", "SystemBoot"}) {
            String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/" + f + ".java"));
            assertFalse(src.contains("net.minecraft.client") || src.contains("com.newuniverse.nusmp.client"), f + " must stay server safe");
            assertFalse(src.contains("ParticleTypes."), f + " uses no vanilla particle");
        }
    }

    @org.junit.jupiter.api.Test
    void ladyBodyIsBoundedAndNeverSaved() throws Exception {
        String src = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/SystemLadyEntity.java"));
        org.junit.jupiter.api.Assertions.assertTrue(src.contains("shouldBeSaved() { return false; }"), "the Lady must never be saved");
        org.junit.jupiter.api.Assertions.assertTrue(src.contains("tickCount > MAX_AGE"), "the Lady needs a hard lifetime");
        org.junit.jupiter.api.Assertions.assertTrue(SystemLadyEntity.MAX_AGE <= 6000);
        String svc = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/SystemLadyService.java"));
        org.junit.jupiter.api.Assertions.assertFalse(svc.contains("net.minecraft.client"), "server class must not touch client code");
    }
}

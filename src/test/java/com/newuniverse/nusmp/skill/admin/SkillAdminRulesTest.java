package com.newuniverse.nusmp.skill.admin;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SkillAdminRulesTest {
    @Test void bareIdsGetTheNamespace() {
        assertEquals("anime_multiverse:shinso_system", SkillAdminRules.full(" Shinso_System "));
        assertEquals("tensura:foo", SkillAdminRules.full("tensura:foo"));
        assertEquals("", SkillAdminRules.full(null));
    }
    @Test void filterAndPaging() {
        List<String> ids = List.of("a:fire", "a:ice", "a:fireball");
        assertEquals(List.of("a:fire", "a:fireball"), SkillAdminRules.page(ids, "fire", 10));
        assertEquals(3, SkillAdminRules.page(ids, "", 2).size());
        assertTrue(SkillAdminRules.page(ids, "", 2).get(2).startsWith("+1"));
    }
    @Test void masteryIsClamped() {
        assertEquals(50, SkillAdminRules.mastery("max", 50));
        assertEquals(50, SkillAdminRules.mastery("999", 50));
        assertEquals(0, SkillAdminRules.mastery("-3", 50));
        assertEquals(0, SkillAdminRules.mastery("x", 50));
    }
    @Test void oncePerSecond() { assertTrue(SkillAdminRules.due(40)); assertFalse(SkillAdminRules.due(41)); }
}

package com.newuniverse.nusmp.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GameRuleListTest {
    @Test
    void onlyTheModsRulesAreListedSortedAndFiltered() {
        Map<String, String> all = Map.of("doDaylightCycle", "true", "nusmpZagredBoss", "false", "nusmpAdminSkillTest", "true", "keepInventory", "false");
        assertEquals(java.util.List.of("nusmpAdminSkillTest = true", "nusmpZagredBoss = false"), GameRuleList.lines(all, ""));
        assertEquals(java.util.List.of("nusmpZagredBoss = false"), GameRuleList.lines(all, "BOSS"));
        assertEquals(java.util.List.of(), GameRuleList.lines(all, "nothing"));
    }
}

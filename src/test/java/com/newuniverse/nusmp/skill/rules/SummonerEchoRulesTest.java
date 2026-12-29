package com.newuniverse.nusmp.skill.rules;

import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SummonerEchoRulesTest {
    @Test void bossesAndTheAllowList() {
        assertTrue(SummonerEchoRules.isBoss(true, 20f, false, "a:b", ""));
        assertTrue(SummonerEchoRules.isBoss(false, 300f, false, "a:b", ""));
        assertFalse(SummonerEchoRules.isBoss(false, 40f, false, "a:b", ""));
        assertFalse(SummonerEchoRules.isBoss(true, 900f, true, "a:b", ""));              // never a player or follower
        assertTrue(SummonerEchoRules.isBoss(false, 1f, false, "a:b", "x:y, a:b"));        // the list decides
        assertFalse(SummonerEchoRules.isBoss(true, 900f, false, "c:d", "a:b"));
    }
    @Test void windowWaitAndPick() {
        assertTrue(SummonerEchoRules.inWindow(1200, 100));
        assertFalse(SummonerEchoRules.inWindow(1301, 100));
        assertFalse(SummonerEchoRules.inWindow(50, 0));
        assertTrue(SummonerEchoRules.mayCall(100, 50, 1, false));
        assertFalse(SummonerEchoRules.mayCall(100, 500, 1, false));
        assertFalse(SummonerEchoRules.mayCall(100, 0, 0, false));
        assertFalse(SummonerEchoRules.mayCall(100, 0, 1, true));
        assertEquals(SummonerEchoRules.pick("minecraft:wither", 7), SummonerEchoRules.pick("minecraft:wither", 7));
        assertTrue(SummonerEchoRules.pick("minecraft:wither", 7) < 7 && SummonerEchoRules.pick("x", 3) >= 0);
        assertEquals(-1, SummonerEchoRules.pick("x", 0));
    }
    @Test void astrelNeedsAllTypesAndFiveWorlds() {
        boolean[] all = new boolean[10]; java.util.Arrays.fill(all, true);
        Set<String> five = Set.of("a", "b", "c", "d", "e");
        assertTrue(SummonerEchoRules.astrelReady(all, five));
        assertFalse(SummonerEchoRules.astrelReady(all, Set.of("a", "b")));
        all[9] = false; assertFalse(SummonerEchoRules.astrelReady(all, five));
    }
    @Test void everyTypeHasARankACardSoAstrelCanBeFound() {
        boolean[] has = new boolean[10];
        int[] need = SummonerEchoRules.neededRanks(GrimoireCatalog.TYPE, GrimoireCatalog.RANK);
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) if (GrimoireCatalog.RANK[i] >= need[GrimoireCatalog.TYPE[i]]) has[GrimoireCatalog.TYPE[i]] = true;
        for (int t = 0; t < 10; t++) assertTrue(has[t], "type " + t + " has no card of the needed rank " + need[t]);
    }
}

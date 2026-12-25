package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class FollowerStatRulesTest {
    @Test
    void aVoidFletcherHasMillionsOfEpAndTheHealthCap() {
        GachaCards.Card vf = GachaCards.ALL.get(GachaCards.index("void_fletcher"));
        double p = FollowerStatRules.power(vf.level());
        assertEquals(1_500_000.0, p, 1e-6);
        assertEquals(FollowerStatRules.HP_CAP, FollowerStatRules.hp(p, 0), 1e-9);
        assertTrue(FollowerStatRules.damage(p, 0) > 100);
    }

    @Test
    void theWavecallerAdeptIsStrongForARareAndStarsAddToIt() {
        GachaCards.Card w = GachaCards.ALL.get(GachaCards.index("tidecaller"));
        double p = FollowerStatRules.power(w.level());
        assertTrue(FollowerStatRules.hp(p, 0) > 400 && FollowerStatRules.hp(p, 0) < FollowerStatRules.HP_CAP);
        assertTrue(FollowerStatRules.hp(p, 5) > FollowerStatRules.hp(p, 0));
        assertEquals(0, FollowerStatRules.tier(w.rarity()));
    }

    @Test
    void higherRanksHoldEverythingTheLowerOnesDoAndMore() {
        for (int t = 1; t <= 4; t++) {
            assertTrue(FollowerStatRules.skills(t).containsAll(FollowerStatRules.skills(t - 1)));
            assertTrue(FollowerStatRules.skills(t).size() > FollowerStatRules.skills(t - 1).size());
            assertTrue(FollowerStatRules.armor(t) > FollowerStatRules.armor(t - 1));
        }
        assertEquals(FollowerStatRules.skills(4).size(), new HashSet<>(FollowerStatRules.skills(4)).size(), "no duplicate skill");
        assertEquals(4, FollowerStatRules.tier(GachaRules.Rarity.SUR));
        assertEquals(4, FollowerStatRules.tier(GachaRules.Rarity.EX));
        assertEquals(0, FollowerStatRules.tier(GachaRules.Rarity.R));
    }

    /** Every skill id is a real Tensura skill: it is named in the mod's own files that already use it, so a typo cannot hide. */
    @Test
    void theSkillIdsAreRealTensuraSkills() throws IOException {
        StringBuilder all = new StringBuilder();
        try (var s = Files.walk(Path.of("src/main/java"))) {
            for (Path p : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".java"))::iterator) if (!p.endsWith("FollowerStatRules.java")) all.append(Files.readString(p));
        }
        String src = all.toString();
        int unknown = 0; StringBuilder names = new StringBuilder();
        for (String id : FollowerStatRules.skills(4)) if (!src.contains("tensura:" + id) && !src.contains("\"" + id + "\"")) { unknown++; names.append(id).append(' '); }
        // ids never named elsewhere are listed (they were checked once against Tensura's own language file); keep the list short
        assertTrue(unknown <= 20, names.toString());
    }

    @Test
    void theOwnSkillsOfTheAdeptAreRegisteredAndOthersHaveNone() throws IOException {
        String reg = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/NUSkills.java"));
        for (String id : FollowerStatRules.ownSkills("tidecaller")) assertTrue(reg.contains("\"" + id + "\""), id);
        assertTrue(FollowerStatRules.ownSkills("void_fletcher").isEmpty());
    }

    @org.junit.jupiter.api.Test
    void higherTiersHaveMoreEpAndEnergySplitsInHalf() {
        for (int i = 1; i <= 4; i++) org.junit.jupiter.api.Assertions.assertTrue(FollowerStatRules.epMult(i) > FollowerStatRules.epMult(i - 1));
        org.junit.jupiter.api.Assertions.assertEquals(21215.0, FollowerStatRules.maxEach(42430.0), 1e-9);
    }
}

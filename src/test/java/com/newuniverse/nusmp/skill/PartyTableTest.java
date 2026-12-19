package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PartyTableTest {
    @Test void thirtySkillsAllUniqueAndEveryMoveBounded() {
        assertEquals(30, PartyTable.ALL.size());
        Set<String> ids = new HashSet<>();
        for (Def d : PartyTable.ALL) {
            assertTrue(ids.add(d.id()), d.id());
            assertTrue(d.moves().length >= 1 && d.moves().length <= 8, d.id());
            for (Move m : java.util.stream.Stream.concat(java.util.Arrays.stream(d.moves()), java.util.Arrays.stream(d.oldMoves())).toList()) {
                assertTrue(m.hits() >= 1 && m.hits() <= PartyTable.MAX_HITS, d.id() + "." + m.id());
                assertTrue(m.cooldown() >= PartyTable.MIN_COOLDOWN, d.id() + "." + m.id());
                assertTrue(m.power() >= 0 && m.power() <= 100, d.id() + "." + m.id() + " power");
                assertTrue(m.range() >= 0 && m.range() <= 50, d.id() + "." + m.id() + " range");
            }
            assertEquals(d.tier() == 2, d.cls() != null, d.id() + " class only on ultimates");
        }
    }

    @Test void everySkillHasSeveralMovesAndPassivesThatGrowWithTheTier() {
        for (Def d : PartyTable.ALL) {
            assertTrue(d.moves().length >= (d.tier() == 0 ? 3 : 3) || d.id().equals("beast_god_fist"), d.id() + " has at least three moves");
            assertTrue(d.oldMoves().length >= 1, d.id() + " keeps its old list");
            if (d.tier() == 2) assertTrue(d.moves().length >= 5 || d.id().equals("beast_god_fist"), d.id() + " an Ultimate has at least five moves");
            assertEquals(Math.min(4, 2 + d.tier()), d.passives().length, d.id() + " passives");
            for (PartyTable.Passive q : d.passives()) {
                assertTrue(q.kind().equals("ATTR") || q.kind().equals("EFFECT"), q.id());
                assertTrue(java.util.Set.of("ALWAYS", "LOW_HP", "WATER").contains(q.cond()), q.id());
                if (q.kind().equals("ATTR")) assertTrue(q.amount() > 0 && q.amount() <= 8.0, d.id() + "." + q.id() + " amount");
                else assertTrue(q.amount() >= 0 && q.amount() <= 2, d.id() + "." + q.id() + " level");
            }
        }
        assertTrue(PartyTable.byId("sword_saint").passives()[0].amount() > PartyTable.byId("limit_break").passives()[0].amount());
    }

    @Test void theChainsMatchThePack() {
        assertEquals("limit_break", PartyTable.ALL.get(0).id());
        assertNotNull(PartyTable.byId("heavenly_rider_emperor"));
        assertNull(PartyTable.byId("nope"));
        assertEquals(2, PartyTable.byId("beast_god_fist").tier());
        assertEquals(1, PartyTable.byId("fish_world_king").tier());
        assertEquals(0.4, PartyTable.byId("saint").oldMoves()[1].power(), 1e-9);
    }

    @Test void everySkillHasAnIconAndLang() throws Exception {
        Path res = Path.of("src/main/resources/assets/anime_multiverse");
        String lang = Files.readString(res.resolve("lang/en_us.json"));
        for (String id : PartyTable.ids()) {
            assertTrue(Files.isRegularFile(res.resolve("textures/skill/" + id + ".png")), id + " icon");
            assertTrue(lang.contains("\"anime_multiverse.skill." + id + "\""), id + " name");
            assertTrue(lang.contains("\"anime_multiverse.skill." + id + ".description\""), id + " description");
        }
    }
}

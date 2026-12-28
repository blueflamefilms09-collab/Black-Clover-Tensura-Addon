package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class SkillSeriesTest {
    @Test
    void everySkillHasOneSeries() throws Exception {
        Set<String> seen = new HashSet<>();
        for (SkillSeries s : SkillSeries.values()) for (String k : s.skills) assertTrue(seen.add(k), k + " is listed twice");
        for (String f : List.of("NUSkills", "ProdigySkills")) {
            var m = Pattern.compile("register\\(\"([a-z0-9_]+)\"").matcher(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/" + f + ".java")));
            while (m.find()) if (!m.group(1).matches("(book_(?!maker)|grimoire|page_|merged_).*")) assertTrue(SkillSeries.known(m.group(1)), "give " + m.group(1) + " a series in SkillSeries");
        }
    }

    @Test
    void theBlackCatArtsHaveOneToo() throws Exception {
        var m = Pattern.compile("art\\(\\d, false, [^\"]*\"([a-z_]+)\"").matcher(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/BlackCatSkills.java")));
        int n = 0;
        for (; m.find(); n++) assertEquals(SkillSeries.REINCARNATED_AS_A_SWORD, SkillSeries.of(m.group(1)), m.group(1));
        assertTrue(n >= 5, "found only " + n);
    }

    @Test
    void theSaiyanMovesHaveOneToo() throws Exception {
        int n = 0;
        for (var e : java.util.Map.of("saiyan/SaiyanMoves", "new Move\\(\"\\w+\", *\"(\\w+)\"", "skill/SaiyanSignatureSkill", "\"(sig_\\w+)\"").entrySet()) {
            var m = Pattern.compile(e.getValue()).matcher(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/" + e.getKey() + ".java")));
            for (; m.find(); n++) assertEquals(SkillSeries.DRAGON_BALL, SkillSeries.of(m.group(1)), m.group(1));
        }
        assertTrue(n >= 24, "found only " + n);
    }

    @Test
    void theListTakesSkillsAndSeries() {
        assertFalse(SkillSeries.listed(List.of(), "sharingan"));
        assertTrue(SkillSeries.listed(List.of("sharingan"), "sharingan"));
        assertTrue(SkillSeries.listed(List.of("naruto"), "kamui"));
        assertFalse(SkillSeries.listed(List.of("naruto", "other"), "ki"));
        assertFalse(SkillSeries.listed(List.of("other"), "book_time"), "a grimoire has no series");
        assertEquals("animeMultiverseSkillsBlackClover", SkillSeries.BLACK_CLOVER.rule());
    }

    @Test
    void theRulesHaveNames() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (SkillSeries s : SkillSeries.values()) assertTrue(lang.contains("\"gamerule." + s.rule() + "\""), s.rule());
    }
}

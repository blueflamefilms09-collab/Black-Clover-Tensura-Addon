package com.newuniverse.nusmp.client.hub;

import org.junit.jupiter.api.Test;

import static com.newuniverse.nusmp.client.hub.SkillSeries.Series.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillSeriesTest {
    private static void is(SkillSeries.Series s, String path, String type) { assertEquals(s, SkillSeries.of("anime_multiverse", path, type), path); }

    @Test
    void skillsLandInTheirAnime() {
        is(BLACK_CLOVER, "time_magic", "Grimoire");
        is(BLACK_CLOVER, "page_stolen_time", "StolenTime");
        is(DANMACHI, "firebolt", "FireboltSkill");
        is(DRAGON_BALL, "ki", "KiSkill");
        is(HELL_MODE, "summoner", "SummonerSkill");
        is(HELL_MODE, "sword_saint", "PartyHeroSkill");
        is(MAGI, "ws_djinn", "WeaponSkill");
        is(BEAST_WILL, "ws_beast_will", "WeaponSkill");
        is(OTHER, "silver_tongue", "SilverTongueSkill");
        assertEquals(TENSURA, SkillSeries.of("tensura", "great_sage", "GreatSageSkill"));
    }
}

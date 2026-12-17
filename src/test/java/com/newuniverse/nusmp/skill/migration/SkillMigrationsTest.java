package com.newuniverse.nusmp.skill.migration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillMigrationsTest {
    @Test void theTeacherUltimateIsListed() {
        var e = SkillMigrations.byOldId("shishou").orElseThrow();
        assertTrue(e.newPlace().contains("Shinso System"));
        assertTrue(e.command().startsWith("/"), "the click runs a command");
        assertTrue(SkillMigrations.line(e).contains("newest version of Anime Multiverse"));
        assertTrue(SkillMigrations.byOldId("nothing_here").isEmpty());
    }
    @Test void everyEntryIsComplete() {
        for (var e : SkillMigrations.all()) assertFalse(e.oldId().isBlank() || e.oldName().isBlank() || e.newPlace().isBlank() || e.how().isBlank() || e.command().isBlank(), e.oldId());
    }
}

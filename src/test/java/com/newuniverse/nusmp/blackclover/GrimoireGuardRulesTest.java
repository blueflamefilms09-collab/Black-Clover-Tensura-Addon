package com.newuniverse.nusmp.blackclover;

import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.55.0: only this mod and an operator's command teach a grimoire. */
class GrimoireGuardRulesTest {
    private static boolean given(String... teacher) {
        return GrimoireGuardRules.given(Stream.concat(Stream.of("com.newuniverse.nusmp.blackclover.GrimoireGuard", "dev.architectury.event.EventFactory$2", "com.google.common.reflect.AbstractInvocationHandler", "jdk.proxy2.$Proxy9",
                "io.github.manasmods.manascore.skill.impl.SkillStorage"), Stream.of(teacher)));
    }

    @Test
    void copySkillsAreRefusedAndOurOwnGiftsPass() {
        assertTrue(given("com.newuniverse.nusmp.blackclover.GrimoireAcceptance", "net.minecraft.server.MinecraftServer"));
        assertTrue(given("io.github.manasmods.tensura.ability.SkillHelper", "io.github.manasmods.tensura.command.AbilityCommand"), "an operator's Tensura command");
        assertFalse(given("io.github.manasmods.tensura.ability.SkillHelper", "io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile"), "Predator");
        assertFalse(given("com.github.other.imitator.ImitatorSkillGrantHelper", "net.minecraft.server.level.ServerPlayer"), "another mod's copy skill");
        assertFalse(given("io.github.manasmods.tensura.ability.SkillHelper", "io.github.manasmods.tensura.ability.skill.unique.UsurperSkill", "com.newuniverse.nusmp.avatar.cast.AvatarCast"),
                "a copy skill cast through this mod");
        assertFalse(given("com.japaeditor.tensuraevolution.core.ShopAcquisition", "com.japaeditor.tensuraevolution.network.ShopNetwork"), "a skill shop");
        assertFalse(given("com.japaeditor.tensuraevolution.core.MobShopAcquisition", "com.newuniverse.nusmp.skillshop.SkillScrollItem"), "a skill shop, whoever stands behind it");
        assertFalse(given());
        assertTrue(GrimoireGuardRules.given(Stream.of("com.newuniverse.nusmp.blackclover.GrimoireGuard", "some.other.eventbus.Carrier", "io.github.manasmods.manascore.skill.impl.SkillStorage", "com.newuniverse.nusmp.blackclover.GrimoireAcceptance")),
                "7.55.0: a class that only carries the event is not the teacher");
    }

    /** 7.67.0: next to a mod that sells skills, only what this mod's own code gives passes; not Tensura's commands, races or copy skills. */
    @Test
    void whatThisModGives() {
        String api = "io.github.manasmods.manascore.skill.impl.SkillStorage", permit = "com.newuniverse.nusmp.blackclover.SkillShopPermit";
        assertTrue(GrimoireGuardRules.taughtHere(Stream.of(permit, api, "com.newuniverse.nusmp.arc.nameless.NamelessReward")));
        assertFalse(GrimoireGuardRules.taughtHere(Stream.of(permit, api, "io.github.manasmods.tensura.ability.SkillHelper", "com.newuniverse.nusmp.avatar.cast.AvatarCast")));
        assertFalse(GrimoireGuardRules.taughtHere(Stream.of(permit, api, "io.github.manasmods.tensura.command.AbilityCommand")));
    }

    @Test
    void theOneGrimoireAndItsPagesCount() {
        for (String id : new String[]{"grimoire", "grimoire_magic", "book_fire", "page_stolen_time", "forbidden_magic"}) assertTrue(GrimoireGuardRules.ours("anime_multiverse", id), id);
        assertFalse(GrimoireGuardRules.ours("anime_multiverse", "hercules"));
        assertFalse(GrimoireGuardRules.ours("tensura", "grimoire"));
        for (String id : new String[]{"one_for_all", "one_for_all_plus_ultra", "last_embers", "half_cold_half_hot"}) assertTrue(GrimoireGuardRules.quirk("anime_multiverse", id), id);
        assertFalse(GrimoireGuardRules.quirk("anime_multiverse", "new_order"));
    }

    /** 7.57.0: a Black Cat skill also comes with the race itself, and from nobody else. */
    @Test
    void aRaceBringsItsOwnSkills() {
        assertTrue(GrimoireGuardRules.byRace(Stream.of("io.github.manasmods.manascore.skill.impl.SkillStorage", "io.github.manasmods.tensura.race.RaceHelper")));
        assertFalse(GrimoireGuardRules.byRace(Stream.of("io.github.manasmods.manascore.skill.impl.SkillStorage", "io.github.manasmods.tensura.ability.SkillHelper", "io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile")));
    }

    /** 7.93.1: a marked gift passes whatever the stack looks like, and only that skill, only while it is made. */
    @Test
    void ourOwnGiftIsMarked() {
        assertTrue(GrimoireGuardRules.teach("a:book_game", () -> GrimoireGuardRules.teaching("a:book_game") && !GrimoireGuardRules.teaching("a:book_fire")));
        assertFalse(GrimoireGuardRules.teaching("a:book_game"));
    }
}

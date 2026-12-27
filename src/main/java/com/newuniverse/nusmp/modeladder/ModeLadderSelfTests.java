package com.newuniverse.nusmp.modeladder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import com.newuniverse.nusmp.skill.SkillSeries;
import com.newuniverse.nusmp.skill.FreeLearn;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;

/**
 * Why: the CI server smoke test checks the ladder in the real game ({@code /multiverse mega selftest}, keys {@code modeladder.*}): the step numbers rise as the design says, the settings are in
 * range, and the describe line works for every step. It touches no player and spawns nothing; the cost is a loop over five steps.
 */
public final class ModeLadderSelfTests {
    private ModeLadderSelfTests() {}

    public static void register() {
        SelfTests.register("modeladder.rules", ModeLadderSelfTests::rules);
        SelfTests.register("modeladder.config", ModeLadderSelfTests::config);
        SelfTests.register("modeladder.push", ModeLadderSelfTests::push);
    }

    private static SelfTests.Result rules(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (int s = 1; s <= LadderRules.TOP; s++) {
            if (!(LadderRules.taken(s) > LadderRules.taken(s - 1)) || !(LadderRules.dealt(s) < LadderRules.dealt(s - 1))) bad.add("step " + s + " is not harder");
            if (!(LadderRules.dropChance(s) > LadderRules.dropChance(s - 1))) bad.add("step " + s + " pays no more");
            LadderRules.State st = new LadderRules.State(s, 1, 0, false, 0);
            if (!(LadderRules.growth(st) < 1)) bad.add("step " + s + " has no slow start");
            if (ModeLadder.describe(st).isEmpty()) bad.add("step " + s + " has no text");
        }
        if (LadderRules.growth(LadderRules.State.FRESH) != 1 || LadderRules.taken(0) != 1 || LadderRules.dealt(0) != 1) bad.add("Normal is not the old game");
        return bad.isEmpty() ? SelfTests.Result.ok("five old steps, each harder and paying more; Normal is the old game")
                : SelfTests.Result.fail(String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
    }

    /** A skill of a higher difficulty moves its owner there; a skill the server switched off moves nobody, and its series rule stops it. */
    private static SelfTests.Result push(MinecraftServer server) {
        if (!ModeLadderConfig.three() || !NUGameRules.modeSkillPush(server.overworld())) return SelfTests.Result.ok("three difficulties or the push are switched off");
        ServerPlayer p = SelfTests.standIn(server.overworld(), "mode_tester", 0.5, 80.0, 0.5);
        var skills = SkillAPI.getSkillsFrom(p);
        var kamui = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "kamui");
        var rule = SkillSeries.NARUTO;
        var key = NUGameRules.skillSwitches().stream().filter(k -> k.getId().equals(rule.rule())).findFirst().orElseThrow();
        boolean was = NUGameRules.seriesOn(server.overworld(), rule);
        try {
            server.getGameRules().getRule(key).set(true, server);
            if (ModeLadder.wanted(p, LadderRules.NORMAL) != LadderRules.NORMAL) return SelfTests.Result.fail("a player without skills is pushed");
            if (!skills.learnSkill(FreeLearn.of(SkillAPI.getSkillRegistry().get(kamui)))) return SelfTests.Result.fail("the test player could not learn kamui");
            if (ModeLadder.wanted(p, LadderRules.NORMAL) != LadderRules.EXTRA) return SelfTests.Result.fail("Kamui does not lift its owner to Extra");
            server.getGameRules().getRule(key).set(false, server);
            if (NUGameRules.skillOn(server.overworld(), kamui)) return SelfTests.Result.fail("the Naruto rule does not switch Kamui off");
            if (ModeLadder.wanted(p, LadderRules.NORMAL) != LadderRules.NORMAL) return SelfTests.Result.fail("a skill that is switched off still pushes");
            return SelfTests.Result.ok("Kamui lifts to Extra; the Naruto rule switches it off");
        } finally {
            server.getGameRules().getRule(key).set(was, server);
            skills.forgetSkill(kamui);
        }
    }

    private static SelfTests.Result config(MinecraftServer server) {
        int max = ModeLadderConfig.maxStep();
        if (max < LadderRules.NORMAL || max > LadderRules.TOP) return SelfTests.Result.fail("maxStep out of range: " + max);
        return SelfTests.Result.ok("ladder " + (ModeLadderConfig.enabled() ? "on" : "off") + ", highest step " + LadderRules.name(max) + ", " + ModeLadder.cached() + " players cached");
    }
}

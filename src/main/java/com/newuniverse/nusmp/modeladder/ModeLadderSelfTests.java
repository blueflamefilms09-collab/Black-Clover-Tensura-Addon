package com.newuniverse.nusmp.modeladder;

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
        return bad.isEmpty() ? SelfTests.Result.ok("five steps, each harder and paying more; Normal is the old game")
                : SelfTests.Result.fail(String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
    }

    private static SelfTests.Result config(MinecraftServer server) {
        int max = ModeLadderConfig.maxStep();
        if (max < LadderRules.NORMAL || max > LadderRules.TOP) return SelfTests.Result.fail("maxStep out of range: " + max);
        return SelfTests.Result.ok("ladder " + (ModeLadderConfig.enabled() ? "on" : "off") + ", highest step " + LadderRules.name(max) + ", " + ModeLadder.cached() + " players cached");
    }
}

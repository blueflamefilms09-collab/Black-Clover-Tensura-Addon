package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/**
 * Why: the Wavecaller Adept's skills cannot be cast in the CI server, so the smoke test checks what it can: key {@code skill.tidecaller} - both skills are registered as the right classes, the Dominion can
 * be toggled and ticks, its wheel has exactly the six modes of {@link TidecallerRules} with unique ids, and every mode id/name resolves. Stand-in instances that never belong to a player: no world, no tick work.
 */
public final class TidecallerSelfTests {
    private TidecallerSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("skill.tidecaller", TidecallerSelfTests::run);
    }

    private static Result run(MinecraftServer server) {
        ManasSkill ward = SkillAPI.getSkillRegistry().get(NUSkills.PEARL_WARD.getId());
        ManasSkill dom = SkillAPI.getSkillRegistry().get(NUSkills.TIDECALLERS_DOMINION.getId());
        if (!(ward instanceof PearlWardSkill)) return Result.fail("pearl_ward is not registered as a PearlWardSkill");
        if (!(dom instanceof TidecallerDominionSkill d)) return Result.fail("tidecallers_dominion is not registered as a TidecallerDominionSkill");
        ManasSkillInstance i = d.createDefaultInstance();
        if (!d.canBeToggled(i, null) || !d.canTick(i, null)) return Result.fail("the Dominion must be toggleable and ticking");
        if (d.getModes(i) != TidecallerRules.MODES) return Result.fail("the Dominion wheel has " + d.getModes(i) + " modes, not " + TidecallerRules.MODES);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int m = 0; m < d.getModes(i); m++) {
            String id = d.getModeId(i, m);
            if (id == null || !seen.add(id)) return Result.fail("mode " + m + " has a missing or repeated id: " + id);
            if (d.getModeName(i, m) == null) return Result.fail("mode " + m + " has no name");
        }
        if (d.nextMode(null, i, TidecallerRules.MODES - 1, false) != 0) return Result.fail("the wheel does not wrap");
        return Result.ok("pearl_ward + dominion registered, " + d.getModes(i) + " unique modes, wheel wraps");
    }
}

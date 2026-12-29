package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/** CI self-test {@code skill.krena}: Krena's three skills are registered as KrenaSkill under their old ids, and her kit has 4 / 6 / 8 bounded moves. Registry reads only. */
public final class KrenaSelfTests {
    private KrenaSelfTests() {}

    public static void register() { SelfTests.register("skill.krena", KrenaSelfTests::check); }

    private static Result check(MinecraftServer server) {
        var holders = java.util.List.of(NUSkills.LIMIT_BREAK, NUSkills.SWORD_SAINT, NUSkills.HEAVENLY_RIDER_EMPEROR);
        int[] want = {4, 6, 8};
        for (int t = 0; t < 3; t++) {
            ManasSkill s = SkillAPI.getSkillRegistry().get(holders.get(t).getId());
            if (!(s instanceof KrenaSkill)) return Result.fail(holders.get(t).getId() + " is not a KrenaSkill");
            Move[] kit = KrenaKit.forTier(t);
            if (kit.length != want[t]) return Result.fail("tier " + t + " has " + kit.length + " moves, want " + want[t]);
            for (Move m : kit) if (m.cooldown() < PartyTable.MIN_COOLDOWN || m.hits() > PartyTable.MAX_HITS) return Result.fail(m.id() + " is not bounded");
        }
        return Result.ok("Krena: 3 skills as KrenaSkill, 4/6/8 moves; server setting krenaKit=" + com.newuniverse.nusmp.NUConfig.krenaKit());
    }
}

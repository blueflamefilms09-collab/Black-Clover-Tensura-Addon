package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/** CI self-test {@code skill.keel}: his three skills are registered as KeelSkill under their old ids, and the kit has 4 / 6 / 7 bounded moves. Registry reads only. */
public final class KeelSelfTests {
    private KeelSelfTests() {}

    public static void register() { SelfTests.register("skill.keel", KeelSelfTests::check); }

    private static Result check(MinecraftServer server) {
        var holders = java.util.List.of(NUSkills.DROPS_OF_GOD, NUSkills.SAINT, NUSkills.HOLY_EMPEROR);
        int[] want = {4, 6, 7};
        for (int t = 0; t < 3; t++) {
            ManasSkill s = SkillAPI.getSkillRegistry().get(holders.get(t).getId());
            if (!(s instanceof KeelSkill)) return Result.fail(holders.get(t).getId() + " is not a KeelSkill");
            Move[] kit = KeelKit.forTier(t);
            if (kit.length != want[t]) return Result.fail("tier " + t + " has " + kit.length + " moves, want " + want[t]);
            for (Move m : kit) if (m.cooldown() < PartyTable.MIN_COOLDOWN || m.hits() > PartyTable.MAX_HITS) return Result.fail(m.id() + " is not bounded");
        }
        return Result.ok("Keel: 3 skills as KeelSkill, 4/6/7 moves; server setting keelKit=" + com.newuniverse.nusmp.NUConfig.keelKit());
    }
}

package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/** CI self-test {@code skill.cecile}: her three skills are registered as CecileSkill under their old ids, and the kit has 4 / 7 / 8 bounded moves. Registry reads only. */
public final class CecileSelfTests {
    private CecileSelfTests() {}

    public static void register() { SelfTests.register("skill.cecile", CecileSelfTests::check); }

    private static Result check(MinecraftServer server) {
        var holders = java.util.List.of(NUSkills.SMALL_METEOR, NUSkills.GREAT_MAGE, NUSkills.MAGIC_EMPEROR);
        int[] want = {4, 7, 8};
        for (int t = 0; t < 3; t++) {
            ManasSkill s = SkillAPI.getSkillRegistry().get(holders.get(t).getId());
            if (!(s instanceof CecileSkill)) return Result.fail(holders.get(t).getId() + " is not a CecileSkill");
            Move[] kit = CecileKit.forTier(t);
            if (kit.length != want[t]) return Result.fail("tier " + t + " has " + kit.length + " moves, want " + want[t]);
            for (Move m : kit) if (m.cooldown() < PartyTable.MIN_COOLDOWN || m.hits() > PartyTable.MAX_HITS) return Result.fail(m.id() + " is not bounded");
        }
        return Result.ok("Cecile: 3 skills as CecileSkill, 4/7/8 moves; server setting cecileKit=" + com.newuniverse.nusmp.NUConfig.cecileKit());
    }
}

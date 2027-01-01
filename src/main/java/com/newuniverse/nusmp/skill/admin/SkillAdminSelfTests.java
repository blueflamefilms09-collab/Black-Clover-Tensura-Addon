package com.newuniverse.nusmp.skill.admin;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * 6.28.0: the admin tool covers EVERY registered skill of the mod (so a future skill is tested automatically): each can be looked up by the typed id and makes a default instance, and the
 * game rule exists. Prefix skill.admin (listed in the smoke workflow).
 */
public final class SkillAdminSelfTests {
    private SkillAdminSelfTests() {}
    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("skill.admin", SkillAdminSelfTests::run);
    }

    private static Result run(MinecraftServer server) {
        if (com.newuniverse.nusmp.NUGameRules.ADMIN_SKILL_TEST == null) return Result.fail("the game rule animeMultiverseAdminSkillTest is not registered");
        int n = 0;
        for (ResourceLocation id : SkillAPI.getSkillRegistry().getIds()) {
            if (!id.getNamespace().equals(SkillAdminRules.NAMESPACE)) continue;
            ManasSkill sk = SkillAPI.getSkillRegistry().get(ResourceLocation.parse(SkillAdminRules.full(id.getPath())));
            if (sk == null) return Result.fail("typed id does not find " + id);
            if (sk.createDefaultInstance() == null) return Result.fail("no default instance for " + id);
            n++;
        }
        if (n < 50) return Result.fail("only " + n + " skills of the mod are registered");
        return Result.ok(n + " skills can be granted and tested by /skilltest");
    }
}

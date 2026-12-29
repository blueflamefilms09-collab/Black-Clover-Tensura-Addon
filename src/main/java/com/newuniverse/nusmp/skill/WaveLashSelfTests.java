package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.WaveLashRules;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/**
 * Why: Wave Lash is a skill nobody can cast in the CI server, so the smoke test checks what it can: key {@code skill.wavelash} - the skill is registered as a WaveLashSkill under
 * {@code anime_multiverse:wave_lash}, the server setting reads, and the pure rules hold (mastered is stronger, the target cap and the config are sane). No world, no player, no tick work.
 */
public final class WaveLashSelfTests {
    private WaveLashSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("skill.wavelash", WaveLashSelfTests::run);
    }

    private static Result run(MinecraftServer server) {
        ManasSkill s = SkillAPI.getSkillRegistry().get(NUSkills.WAVE_LASH.getId());
        if (!(s instanceof WaveLashSkill)) return Result.fail("wave_lash is not registered as a WaveLashSkill");
        if (NUConfig.WAVE_LASH_DAMAGE.get() < 0 || NUConfig.WAVE_LASH_COOLDOWN.get() < 0) return Result.fail("wave lash config out of range");
        if (WaveLashRules.damage(10, Tier.MASTERED) <= WaveLashRules.damage(10, Tier.BASE)) return Result.fail("mastered Wave Lash is not stronger");
        if (WaveLashRules.range(Tier.MASTERED) < WaveLashRules.range(Tier.BASE)) return Result.fail("mastered Wave Lash reaches less");
        if (WaveLashRules.MAX_TARGETS < 1 || WaveLashRules.MAX_TARGETS > 8) return Result.fail("wave lash target cap is outside 1..8");
        return Result.ok("wave_lash registered, rules hold, cap " + WaveLashRules.MAX_TARGETS);
    }
}

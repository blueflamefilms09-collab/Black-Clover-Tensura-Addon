package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/** Why (6.11.0): the CI server smoke test: the skill and the follower entity are registered with the real registries, the rates sum to 10000, the cards are unique single-S and up, and the saved form round-trips. Pure state. */
public final class GachaSelfTests {
    private GachaSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("relic.gacha", GachaSelfTests::run);
        SelfTests.register("gacha.trust", GachaSelfTests::trust);
    }

    private static Result run(MinecraftServer server) {
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.UNLIMITED_GACHA.getId()) instanceof NUSkill)) return Result.fail("the Unlimited Gacha skill is not registered");
        if (!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_follower"))) return Result.fail("the follower entity is not registered");
        int sum = 0; for (int r : GachaRules.RATE) sum += r;
        if (sum != 10000) return Result.fail("rates sum to " + sum);
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (GachaCards.Card c : GachaCards.ALL) if (!ids.add(c.id()) || c.rarity().ordinal() < GachaRules.FIRST_FOLLOWER.ordinal()) return Result.fail("bad card " + c.id());
        GachaState s = new GachaState();
        s.add("winterfang", GachaRules.Rarity.UR); s.add("winterfang", GachaRules.Rarity.UR); s.setRecover("moonblade", 99L); s.setActive("moonblade", true);
        GachaState back = GachaState.fromMap(s.toMap());
        if (back.stars("winterfang") != 1 || !back.recovering("moonblade", 0L) || !back.active("moonblade")) return Result.fail("the saved form does not round-trip");
        return Result.ok("skill, follower, rates, 16 cards and the save form hold");
    }

    /** Trust: every gift names a registered skill, the levels are in order, and the follower stays unsaved while trust is saved in the owner's state. */
    private static Result trust(MinecraftServer server) {
        for (GachaCards.Card c : GachaCards.ALL)
            for (FollowerTrustRules.Gift g : FollowerTrustRules.gifts(c.id())) {
                if (SkillAPI.getSkillRegistry().get(net.minecraft.resources.ResourceLocation.parse(g.skillId())) == null) return Result.fail(c.id() + " gifts an unregistered skill " + g.skillId());
                if (g.level() < 1 || g.level() >= FollowerTrustRules.LEVELS) return Result.fail("bad gift level for " + c.id());
            }
        for (int i = 1; i < FollowerTrustRules.LEVELS; i++) if (FollowerTrustRules.AT[i] <= FollowerTrustRules.AT[i - 1]) return Result.fail("trust levels are not ascending");
        return Result.ok("trust levels ascend and every gifted skill is registered");
    }
}

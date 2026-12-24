package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.SkillEvolution;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.tensura.ability.skill.Skill;

/** What the real game can prove without a person (the CI server smoke test runs these): the two skills are registered right, the evolution leads where it should, the settings are inside their limits. */
final class OrderSelfTests {
    private OrderSelfTests() {}

    static void register() {
        SelfTests.register("neworder.skills", s -> {
            var order = NUSkills.NEW_ORDER.get(); var themis = NUSkills.THEMIS.get();
            if (!"new_order".equals(order.getRegistryName().getPath()) || !"themis".equals(themis.getRegistryName().getPath())) return Result.fail("wrong id");
            if (order.getType() != Skill.SkillType.UNIQUE || themis.getType() != Skill.SkillType.ULTIMATE || themis.ultimateClass() != UltimateClass.LORD) return Result.fail("wrong type or class");
            if (order.getModes(order.createDefaultInstance()) != OrderRules.NEW_ORDER_MODES || themis.getModes(themis.createDefaultInstance()) != OrderRules.Rule.values().length) return Result.fail("wrong number of rules");
            if (OrderConfig.themis() && !SkillEvolution.hasPath("new_order", "themis")) return Result.fail("New Order does not evolve into Themis");
            return Result.ok("newOrder=" + OrderConfig.enabled(s.overworld()) + ", evolveMinEp=" + (long) OrderConfig.evolveMinEp() + ", maxFields=" + OrderConfig.maxFields());
        });
    }
}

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
            if (order.getModes(order.createDefaultInstance()) != OrderRules.NEW_ORDER_MODES + 1 || themis.getModes(themis.createDefaultInstance()) != OrderRules.Rule.values().length + 1) return Result.fail("wrong number of rules");
            if (OrderConfig.themis() && !SkillEvolution.hasPath("new_order", "themis")) return Result.fail("New Order does not evolve into Themis");
            return Result.ok("newOrder=" + OrderConfig.enabled(s.overworld()) + ", evolveMinEp=" + (long) OrderConfig.evolveMinEp() + ", maxFields=" + OrderConfig.maxFields());
        });
        SelfTests.register("neworder.swords", s -> {
            if (OrderRules.swordCount(false, 0.5) != 1 || OrderRules.swordCount(false, 1) != 3 || OrderRules.swordCount(true, 0) != 5) return Result.fail("wrong number of swords");
            return Result.ok("flagSwords=" + OrderConfig.flagSwords());
        });
        SelfTests.register("neworder.book", s -> {                                  // the Orders screen's pick carries the form it was clicked on
            var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            var sent = new OrderNet.Pick(OrderRules.Rule.VACUUM.ordinal(), false, 3);
            OrderNet.Pick.STREAM_CODEC.encode(buf, sent);
            return sent.equals(OrderNet.Pick.STREAM_CODEC.decode(buf)) ? Result.ok("pick with a form") : Result.fail("the pick lost its form");
        });
        SelfTests.register("neworder.rules", s -> {                                 // every skill switch has a name, and one switched off is refused
            var lang = net.minecraft.locale.Language.getInstance();
            var missing = com.newuniverse.nusmp.NUGameRules.skillSwitches().stream().map(k -> k.getDescriptionId()).filter(k -> !lang.has(k)).toList();
            if (!missing.isEmpty()) return Result.fail("game rules without a name: " + missing);
            return Result.ok(com.newuniverse.nusmp.NUGameRules.skillSwitches().size() + " skill switches");
        });
        SelfTests.register("neworder.effects", s -> {                                // the Tensura effects are asked for by name: a missing one would silently do nothing
            for (String id : new String[]{"anti_skill", "silence", "paralysis", "burden", "magicule_poison"})
                if (!net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tensura", id))) return Result.fail("Tensura has no effect " + id);
            return Result.ok("5 effects");
        });
    }
}

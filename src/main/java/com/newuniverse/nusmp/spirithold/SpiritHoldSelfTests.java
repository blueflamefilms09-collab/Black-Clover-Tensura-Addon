package com.newuniverse.nusmp.spirithold;

import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.magic.Element;
import net.minecraft.server.MinecraftServer;

/** Why: the CI server proves that every page of the list exists in its real book and that a shut spirit really shuts it. */
final class SpiritHoldSelfTests {
    private SpiritHoldSelfTests() {}

    private static GrimoireBook book(Spirit s) {
        for (var id : NUSkills.allGrimoireSkillIds()) if (id.getPath().equals(s.book) && SkillAPI.getSkillRegistry().get(id) instanceof GrimoireBook b) return b;
        return null;
    }

    static Result pages(MinecraftServer server) {
        int n = 0;
        for (Spirit s : Spirit.values()) {
            GrimoireBook b = book(s);
            if (b == null) return Result.fail("no book " + s.book);
            if (!s.title.equals(b.spiritName()) || b.spiritElement() != Element.valueOf(s.element)) return Result.fail(s.book + " answers to " + b.spiritName());
            for (String id : s.pages) {
                boolean found = false;
                for (int m = 1; m < b.familyCount(); m++) found |= b.page(m).id().equals(id);
                if (!found) return Result.fail(s.book + " has no page " + id);
                n++;
            }
            if (SpiritScrolls.stack(s).isEmpty()) return Result.fail("no scroll of " + s.title);
        }
        return Result.ok(n + " spirit pages, four scrolls");
    }

    static Result gate(MinecraftServer server) {
        if (!SpiritHoldConfig.gate()) return Result.fail("spirits.needTheSpirit does not default to true");
        GrimoireBook b = book(Spirit.SYLPH);
        ManasSkillInstance i = b.createDefaultInstance();
        i.getOrCreateTag().putString("Canon", "yuno");
        int m = -1, plain = -1;
        for (int k = 1; k < b.familyCount(); k++) {
            if (b.page(k).id().equals("sylphs_breath")) m = k;
            if (b.page(k).id().equals("tornado_fang")) plain = k;
        }
        GrimoireBook.unlock(i, m);
        GrimoireBook.unlock(i, plain);
        if (!GrimoireBook.isUnlocked(i, m)) return Result.fail("an open spirit page is shut before anybody asked");
        i.getOrCreateTag().putInt("SpiritGate", 2);
        if (GrimoireBook.isUnlocked(i, m) || !GrimoireBook.isUnlocked(i, plain)) return Result.fail("without Sylph the wrong pages are open");
        i.getOrCreateTag().putInt("SpiritGate", 1);
        if (!GrimoireBook.isUnlocked(i, m)) return Result.fail("the page did not come back with Sylph");
        return Result.ok("shut without the spirit, back with it, the unlock is kept");
    }
}

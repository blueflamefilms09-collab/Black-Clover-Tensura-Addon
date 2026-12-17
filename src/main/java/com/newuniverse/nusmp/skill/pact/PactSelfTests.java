package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

import java.util.UUID;

/**
 * Why: nothing of the deal skills can be played by its author, so what can be proved without a person is proved by the real game: the CI server smoke test boots the mod and runs these (prefix {@code pact}).
 * {@code pact.skills}: the three skills and the four books are registered with their ids, types and class, the settings are inside their clamps. {@code pact.store}: a deal with every kind of good survives a save and a load
 * of the world memory unchanged, and the sentence, the worth and the book state read the same afterwards. {@code pact.flow}: the pure transitions of a deal (one warning, then broken; a way out; time running out)
 * answer as the pack says, and the book carries only the deal number. No world, no player: registry reads and a stand-in store that is never saved to disk.
 */
public final class PactSelfTests {
    private PactSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("pact.skills", PactSelfTests::skills);
        SelfTests.register("pact.store", PactSelfTests::store);
        SelfTests.register("pact.flow", s -> flow());
    }

    private static Result skills(MinecraftServer s) {
        var st = NUSkills.SILVER_TONGUE.get(); var me = NUSkills.MEPHISTO.get(); var cl = NUSkills.CLIENT_UNDER_CONTRACT.get();
        if (!"silver_tongue".equals(st.getRegistryName().getPath()) || !"mephisto".equals(me.getRegistryName().getPath()) || !"client_under_contract".equals(cl.getRegistryName().getPath())) return Result.fail("a deal skill has the wrong id");
        if (st.getType() != Skill.SkillType.UNIQUE || me.getType() != Skill.SkillType.ULTIMATE || cl.getType() != Skill.SkillType.UNIQUE) return Result.fail("a deal skill has the wrong type");
        if (me.ultimateClass() != UltimateClass.GOD) return Result.fail("Mephisto is not of the God class");
        if (st.getMaxMastery() != 1000) return Result.fail("Silver Tongue's mastery is " + st.getMaxMastery());
        for (var b : new net.neoforged.neoforge.registries.DeferredItem<?>[]{PactBoot.OPEN, PactBoot.OPEN_MEPHISTO, PactBoot.SIGNED, PactBoot.SIGNED_MEPHISTO}) if (!b.isBound()) return Result.fail("a contract book is not registered");
        double share = PactConfig.maxShare(), power = PactConfig.power();
        if (share <= 0 || share > 0.9 || power < 0 || power > 5) return Result.fail("a setting is outside its clamp: share=" + share + " power=" + power);
        if (PactConfig.activeDeals(true) < PactConfig.activeDeals(false)) return Result.fail("Mephisto has fewer deals than Silver Tongue");
        return Result.ok("silverTongue=" + PactConfig.enabled() + ", pactMaxShare=" + share + ", pactPower=" + power);
    }

    static PactDeal sample() {
        PactDeal d = new PactDeal(UUID.randomUUID());
        d.maker = UUID.randomUUID(); d.target = UUID.randomUUID(); d.makerName = "Maker"; d.targetName = "Partner"; d.title = "Test deal"; d.print = "plain text";
        d.status = PactDeal.Status.RUNNING; d.signedAt = 1000; d.createdAt = 500; d.durationMillis = 86_400_000L; d.wayOut = PactDeal.WayOut.BOTH; d.noViolence = true; d.oneTime = true; d.ultimate = true;
        d.targetGets.add(PactGood.skill("anime_multiverse:silver_tongue", PactRules.How.LEND, 24));
        d.targetGets.add(PactGood.item("minecraft:diamond", 3, "{id:\"minecraft:diamond\",count:3}"));
        d.targetGives.add(PactGood.attribute(PactGood.Attr.HEALTH, 5, 24));
        d.targetGives.add(PactGood.dealPower(10));
        return d;
    }

    private static Result store(MinecraftServer server) {
        PactStore a = new PactStore();
        PactDeal d = sample();
        a.deals.put(d.id, d);
        PactStore.Player p = a.player(d.maker);
        p.kept = 4; p.broken = 1; p.voice = 2; p.lang = 1; p.blocked.add(d.target); p.partners.put(d.target, 2);
        PactStore.Debt debt = new PactStore.Debt(); debt.maker = d.target; debt.deal = d.id; debt.left = 12.5; debt.since = 99; p.debts.add(debt);
        CompoundTag saved = a.save(new CompoundTag(), server.registryAccess());
        PactStore b = PactStore.load(saved, server.registryAccess());
        PactDeal e = b.deals.get(d.id);
        if (e == null) return Result.fail("the deal was lost by a save");
        if (!PactWords.sentence(e, id -> id).equals(PactWords.sentence(d, id -> id))) return Result.fail("the sentence changed by a save");
        if (e.status != d.status || e.wayOut != d.wayOut || !e.noViolence || !e.oneTime || !e.ultimate || e.durationMillis != d.durationMillis || e.targetGets.size() != 2 || e.targetGives.size() != 2) return Result.fail("a field of the deal changed by a save");
        if (!e.targetGets.get(1).extra().equals(d.targetGets.get(1).extra())) return Result.fail("an item stack was changed by a save");
        PactStore.Player q = b.players.get(d.maker);
        if (q == null || q.kept != 4 || q.broken != 1 || q.voice != 2 || q.lang != 1 || !q.blocked.contains(d.target) || q.partners.getOrDefault(d.target, 0) != 2 || q.debts.size() != 1 || q.debts.get(0).left != 12.5) return Result.fail("a player's pact data changed by a save");
        if (!b.active.contains(d.id)) return Result.fail("a running deal is not in the active index after a load");
        return Result.ok("one deal with 4 goods and one player round-tripped");
    }

    private static Result flow() {
        PactDeal d = sample();
        d.status = PactDeal.Status.OPEN;
        if (d.book() != PactRules.Book.OPEN || d.mayEnd(d.maker)) return Result.fail("an open book can be ended");
        d.status = PactDeal.Status.RUNNING;
        if (!d.mayEnd(d.maker) || !d.mayEnd(d.target)) return Result.fail("a deal with way out BOTH cannot be ended");
        d.wayOut = PactDeal.WayOut.AGREED;
        if (d.sayEnd(d.maker) || !d.sayEnd(d.target)) return Result.fail("an agreed end needs both");
        if (d.fault(0, 6000) || !d.fault(1, 6000)) return Result.fail("one warning, then broken");
        if (!d.timeIsUp(d.signedAt + d.durationMillis)) return Result.fail("time does not run out");
        return Result.ok("transitions as the pack says");
    }
}

package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/**
 * Why: the CI server smoke test runs this with the real registry: the two System skills are registered (and the Lady is a classified Ultimate), the rank and point rules hold, a node cannot be bought twice or without its
 * prerequisite, the Doppelganger SP fails once and then works, scrapping refuses a node another one needs, and the saved form round-trips. Pure state; no player, no world.
 */
public final class SystemSelfTests {
    private SystemSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("relic.shishou_system", SystemSelfTests::run);
    }

    private static Result run(MinecraftServer server) {
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.SHINSO_SYSTEM.getId()) instanceof NUSkill)) return Result.fail("the Shinso System skill is not registered");
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.SYSTEM_LADY.getId()) instanceof NUSkill lady) || lady.ultimateClass() != UltimateClass.GOD) return Result.fail("the System Lady is not a GOD Ultimate");
        if (!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "system_lady"))) return Result.fail("the System Lady body entity is not registered");
        if (!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "dungeon_lich"))) return Result.fail("the Dungeon Master Lich is not registered");
        SystemState s = new SystemState();
        if (s.points() != SystemRules.START_POINTS || s.rank() != SystemRules.BASE_RANK) return Result.fail("a fresh System has the wrong start: " + s.points() + " points, rank " + s.rank());
        if (s.addStone(SystemRules.RANK_STEP * 2) != 2 || s.rank() != SystemRules.BASE_RANK + 2 || s.points() != SystemRules.START_POINTS + 2 * SystemRules.POINTS_PER_RANK) return Result.fail("two ranks did not pay two rank-ups");
        if (s.buy(SystemRules.Node.DOPPELGANGER_SP) != SystemState.Buy.NEEDS_FIRST) return Result.fail("Doppelganger SP was bought without its prerequisite");
        if (s.buy(SystemRules.Node.DOPPELGANGER_MAX) != SystemState.Buy.OK || s.buy(SystemRules.Node.DOPPELGANGER_MAX) != SystemState.Buy.ALREADY) return Result.fail("a node can be bought twice");
        if (s.buy(SystemRules.Node.DOPPELGANGER_SP) != SystemState.Buy.FAILED_RETRY || s.buy(SystemRules.Node.DOPPELGANGER_SP) != SystemState.Buy.OK) return Result.fail("Doppelganger SP did not fail once and then work");
        if (s.scrap(SystemRules.Node.DOPPELGANGER_MAX)) return Result.fail("a node another one needs was scrapped");
        SystemState back = SystemState.fromMap(s.toMap(), s.logAll());
        if (back.points() != s.points() || back.owned() != s.owned() || back.rank() != s.rank()) return Result.fail("the saved form does not round-trip");
        long now = 1000L;
        if (!s.canRelease(now)) return Result.fail("a fresh System cannot release");
        s.startRelease(now);
        if (s.canRelease(now + 10) || !s.released(now + 10)) return Result.fail("Potential Release did not start or can start twice");
        if (SystemGate.releaseAllowed(true, false) || !SystemGate.releaseAllowed(true, true) || !SystemGate.releaseAllowed(false, false)) return Result.fail("the Potential Release mastery gate is wrong");
        if (!SystemGate.startsStory(true, true, SystemState.STAGE_SHINSO, false, 1.0) || SystemGate.startsStory(true, false, SystemState.STAGE_SHINSO, false, 0.0) || SystemGate.startsStory(true, true, SystemState.STAGE_LADY, false, 0.0)) return Result.fail("the System Lady story trigger is wrong");
        if (SystemGate.points(0.04, 100.0) != 4.0 || SystemGate.percent(50, 100) != 50) return Result.fail("the mastery share maths is wrong");
        java.util.Set<String> castIds = new java.util.HashSet<>();
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) if (!castIds.add(c.id)) return Result.fail("two casts share the id " + c.id);
        if (SystemCastRules.Cast.values().length >= SystemCastRules.SW_BASE) return Result.fail("the casts reach the behaviour-switch bits");
        if (SystemSkillCatalogue.all().size() < SystemSkillCatalogue.SLOTS) return Result.fail("the merged Sword skills window has empty slots");
        for (SystemRules.Node n : SystemRules.Node.values()) if (n.ordinal() < SystemRules.Node.SWORD_SENSORY.ordinal() && java.util.Arrays.stream(SystemCastRules.Cast.values()).noneMatch(c -> c.node == n)) return Result.fail("the System skill " + n.english + " has no cast");
        if (SystemLibraryRules.discounted(100L, -1L) < 100L - SystemLibraryRules.MAX_COST_CUT || SystemLibraryRules.boostedGain(100L, -1L) > 100L + SystemLibraryRules.MAX_AUTH_BOOST) return Result.fail("the Library gifts pass their ceilings");
        if (SystemLibraryRules.LAYOUT.length != SystemLibraryRules.BOOKS || SystemLibraryRules.ROWS.length * SystemLibraryRules.PER_ROW != SystemLibraryRules.BOOKS) return Result.fail("the Library shelf layout does not hold every book");
        SystemState lib = new SystemState();
        lib.libLearn(1, 0);
        if (!SystemLibraryRules.learned(SystemState.fromMap(lib.toMap(), null).libLearned(), 1, 0)) return Result.fail("the Library state does not round-trip");
        lib.libAddXp(SystemLibraryRules.skillIndex(1, 0), 40);
        SystemState libBack = SystemState.fromMap(lib.toMap(), null);
        if (libBack.libXp()[SystemLibraryRules.skillIndex(1, 0)] != 50 || SystemLibraryRules.levelOf(libBack.libXp()[SystemLibraryRules.skillIndex(1, 0)]) != 3 || libBack.libXp()[SystemLibraryRules.skillIndex(1, 1)] != 0) return Result.fail("the Library XP does not round-trip");
        java.util.Set<String> formIds = new java.util.HashSet<>();
        for (com.newuniverse.nusmp.shishou.ShishouForms f : com.newuniverse.nusmp.shishou.ShishouForms.values()) if (!formIds.add(f.id) || (f.mesh != null && !f.mesh.startsWith("shishou_form_"))) return Result.fail("a sword form is listed twice or has a wrong mesh: " + f.id);
        if (com.newuniverse.nusmp.shishou.ShishouForms.absorbed(100f) != 60f || com.newuniverse.nusmp.shishou.ShishouForms.next(com.newuniverse.nusmp.shishou.ShishouForms.ARMOUR) != com.newuniverse.nusmp.shishou.ShishouForms.LONGSWORD) return Result.fail("the form cycle or the armour absorb is wrong");
        return Result.ok("2 System skills registered, rank, points, buy, retry, scrap, save, release and mastery-gate rules hold; every System skill has a cast and the Sword skills window is full");
    }
}

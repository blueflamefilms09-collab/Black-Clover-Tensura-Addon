package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.SaiyanMoveSkill;
import com.newuniverse.nusmp.skill.SaiyanSignatureSkill;
import com.newuniverse.nusmp.skill.SaiyanTraitSkills;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Why: the one piece of code behind the ways into the Saiyan race that are not the evolution screen: the Saiyan Blood Vial, the Dragon Ball wish and {@code /saiyan enter}. Server thread. */
public final class SaiyanEntry {
    private SaiyanEntry() {}

    public static SaiyanTree.Entry become(ServerPlayer p) {
        ResourceLocation race = SaiyanRaceLink.current(p);
        SaiyanTree.Entry e = SaiyanTree.entry(SaiyanStore.isSaiyan(p), SaiyanTreeConfig.get().humansOnly, SaiyanRaceLink.enabled(), race == null ? null : race.toString());
        if (e != SaiyanTree.Entry.OK) return e;
        SaiyanManager.setSaiyan(p, true);
        if (!SaiyanStore.isSaiyan(p)) return SaiyanTree.Entry.FAILED;
        NusmpEvents.fire(p, "saiyan.blood", "");          // the Dragon Ball tab advancement
        return SaiyanTree.Entry.OK;
    }

    /** The names of the paths a wish can move this Saiyan to ("" = none yet), or null for somebody the branch wish is not for. */
    public static String paths(ServerPlayer p) {
        ResourceLocation race = SaiyanRaceLink.current(p);
        if (!SaiyanRaceLink.enabled() || !SaiyanTreeConfig.enabled() || !SaiyanTreeConfig.get().branchWish || race == null || !SaiyanTree.isSaiyanRace(race.toString())) return null;
        return String.join(", ", SaiyanTree.paths(race.getPath()).stream().map(SaiyanTree.Node::name).toList());
    }

    /** The wish's other path: moves a Saiyan to another step of the same tier named in {@code text}. Returns the new step's name, or null (nothing changed). */
    public static String switchBranch(ServerPlayer p, String text) {
        ResourceLocation race = SaiyanRaceLink.current(p);
        if (!SaiyanRaceLink.enabled() || !SaiyanTreeConfig.enabled() || !SaiyanTreeConfig.get().branchWish || race == null || !SaiyanTree.isSaiyanRace(race.toString())) return null;
        SaiyanTree.Node to = SaiyanTree.switchTarget(race.getPath(), text);
        if (to == null || !RaceAPI.getRaceFrom(p).setRace(SaiyanRaces.get(to.id()), false)) return null;
        p.resetSentInfo();          // same max health on both steps: without this the screen keeps a stale health number
        SaiyanManager.Run r = SaiyanManager.peekRun(p);
        if (r != null) { SaiyanFormEngine.reset(r); SaiyanAttributes.clearForm(p); r.dirty = true; }      // a form of the old branch ends
        forgetOtherBranches(p, to.id());
        NusmpEvents.fire(p, "saiyan.path", to.id());
        return to.name();
    }

    /** The old branch's moves, signatures and passives go; the new step's chain stays. */
    private static void forgetOtherBranches(ServerPlayer p, String step) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return;
        Set<ManasSkill> keep = new HashSet<>(SaiyanMoveSkill.upTo(step));
        keep.addAll(SaiyanSignatureSkill.upTo(step));
        keep.addAll(SaiyanTraitSkills.upTo(step));
        for (var map : List.of(SaiyanMoveSkill.ALL, SaiyanSignatureSkill.ALL, SaiyanTraitSkills.ALL))
            for (var h : map.values()) if (!keep.contains(h.get()) && skills.getSkill(h.getId()).isPresent()) skills.forgetSkill(h.getId());
    }

    /** True if the race wish must refuse this race id: a Saiyan step past the first is earned, never wished. */
    public static boolean earnedOnly(String raceId) {
        return SaiyanTreeConfig.get().humansOnly && SaiyanTree.isSaiyanRace(raceId) && !raceId.equals(SaiyanRaces.id().toString());
    }
}

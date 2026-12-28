package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.quests.NusmpEvents;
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

    /** True if the race wish must refuse this race id: a Saiyan step past the first is earned, never wished. */
    public static boolean earnedOnly(String raceId) {
        return SaiyanTreeConfig.get().humansOnly && SaiyanTree.isSaiyanRace(raceId) && !raceId.equals(SaiyanRaces.id().toString());
    }
}

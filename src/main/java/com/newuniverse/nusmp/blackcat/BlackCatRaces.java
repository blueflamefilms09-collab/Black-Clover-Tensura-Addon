package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUSMP;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.RaceAPI;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Why: the three races in ManasCore's race registry. Always registered (a saved race id must stay readable); the master switch only closes the ways in. */
public final class BlackCatRaces {
    private BlackCatRaces() {}

    public static final DeferredRegister<ManasRace> RACES = DeferredRegister.create(RaceAPI.getRaceRegistryKey(), NUSMP.MODID);

    private static final List<DeferredHolder<ManasRace, ManasRace>> LINE = List.of(
            RACES.register(BlackCatRules.IDS[0], () -> new BlackCatRace(1)),
            RACES.register(BlackCatRules.IDS[1], () -> new BlackCatRace(2)),
            RACES.register(BlackCatRules.IDS[2], () -> new BlackCatRace(3)));

    public static ManasRace get(int step) { return LINE.get(step - 1).get(); }

    public static ResourceLocation id(int step) { return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, BlackCatRules.IDS[step - 1]); }
}

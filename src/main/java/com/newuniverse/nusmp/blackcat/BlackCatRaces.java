package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUSMP;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.RaceAPI;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Why: the six races in ManasCore's race registry. Always registered (a saved race id must stay readable); the master switch only closes the ways in. */
public final class BlackCatRaces {
    private BlackCatRaces() {}

    public static final DeferredRegister<ManasRace> RACES = DeferredRegister.create(RaceAPI.getRaceRegistryKey(), NUSMP.MODID);

    private static final List<DeferredHolder<ManasRace, ManasRace>> LINE = java.util.stream.IntStream.rangeClosed(1, BlackCatRules.RANKS)
            .mapToObj(rank -> RACES.<ManasRace>register(BlackCatRules.IDS[rank - 1], () -> new BlackCatRace(rank))).toList();

    public static ManasRace get(int rank) { return LINE.get(rank - 1).get(); }

    public static ResourceLocation id(int rank) { return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, BlackCatRules.IDS[rank - 1]); }
}

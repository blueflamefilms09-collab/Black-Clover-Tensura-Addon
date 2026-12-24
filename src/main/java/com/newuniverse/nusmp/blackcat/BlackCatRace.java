package com.newuniverse.nusmp.blackcat;

import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.config.race.RaceConfig;
import io.github.manasmods.tensura.race.template.DefaultRace;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;

/**
 * Why: one class for the six ranks, on Tensura's own {@link DefaultRace}, so each rank shows in Tensura's evolution screen with its own stats. The last rank is not set as Tensura's
 * Awakening evolution on purpose: Tensura would then evolve at once on Awakening and skip the EP need; the Awakening is one of the listed requirements instead.
 */
public class BlackCatRace extends DefaultRace {
    private final int rank;

    public BlackCatRace(int rank) {
        super(rank <= 2 ? ManasRace.Difficulty.INTERMEDIATE : ManasRace.Difficulty.HARD);
        this.rank = rank;
        applyDefaultAttributeModifiers();
    }

    public RaceConfig.Default getDefaultConfig() {
        // the rank field is still 0 while the super constructor runs
        BlackCatConfig c = BlackCatConfig.get();
        return switch (rank) { case 2 -> c.ShadowCat; case 3 -> c.BlackTiger; case 4 -> c.StormTiger; case 5 -> c.CelestialTiger; case 6 -> c.ThunderSovereign; default -> c.BlackCat; };
    }

    private ManasRace next() { return rank == BlackCatRules.RANKS ? null : BlackCatRaces.get(rank + 1); }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return next() == null || !BlackCatConfig.get().enabled ? List.of() : List.of(next());
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return next() == null || !BlackCatConfig.get().enabled ? null : next();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return rank == 1 ? List.of() : List.of(BlackCatRaces.get(rank - 1));
    }

    /** Tensura's Beastfolk intrinsic skills (Beast Transformation, Self-Regeneration) on every rank, and Black Thunder Awakening from the Celestial Tiger on, with the race skills of the rank. */
    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        ManasRace beastfolk = RaceAPI.getRaceRegistry().get(ResourceLocation.fromNamespaceAndPath("tensura", "beastfolk"));
        List<ManasSkill> out = new java.util.ArrayList<>(beastfolk == null ? List.of() : beastfolk.getIntrinsicSkills(beastfolk.createDefaultInstance(), entity));
        if (BlackCatRules.step(rank) == 3 && BlackCatConfig.get().awakening) out.add(com.newuniverse.nusmp.skill.BlackCatSkills.BLACK_THUNDER.get());
        out.addAll(BlackCatArts.skills(rank));
        return out;
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        return BlackCatDeeds.requirements(rank, entity);
    }
}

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
 * Why: one class for the three steps, on Tensura's own {@link DefaultRace}, so each step shows in Tensura's evolution screen with its own stats. Step 3 does not override the Awakening evolution on
 * purpose: Tensura would then evolve a Black Tiger on Awakening and skip the other needs; the Awakening is one of the listed requirements instead.
 */
public class BlackCatRace extends DefaultRace {
    private final int step;

    public BlackCatRace(int step) {
        super(step == 1 ? ManasRace.Difficulty.INTERMEDIATE : ManasRace.Difficulty.HARD);
        this.step = step;
        applyDefaultAttributeModifiers();
    }

    public int step() { return step; }

    public RaceConfig.Default getDefaultConfig() {
        // the step field is still 0 while the super constructor runs
        BlackCatConfig c = BlackCatConfig.get();
        return step == 2 ? c.BlackTiger : step == 3 ? c.CelestialTiger : c.BlackCat;
    }

    private ManasRace next() { return step == 3 ? null : BlackCatRaces.get(step + 1); }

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
        return step == 1 ? List.of() : List.of(BlackCatRaces.get(step - 1));
    }

    /** Tensura's Beastfolk intrinsic skills (Beast Transformation, Self-Regeneration) on every step, and Black Thunder Awakening on step 3. */
    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        ManasRace beastfolk = RaceAPI.getRaceRegistry().get(ResourceLocation.fromNamespaceAndPath("tensura", "beastfolk"));
        List<ManasSkill> out = new java.util.ArrayList<>(beastfolk == null ? List.of() : beastfolk.getIntrinsicSkills(beastfolk.createDefaultInstance(), entity));
        if (step == 3 && BlackCatConfig.get().awakening) out.add(com.newuniverse.nusmp.skill.BlackCatSkills.BLACK_THUNDER.get());
        return out;
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        return BlackCatDeeds.requirements(step, entity);
    }
}

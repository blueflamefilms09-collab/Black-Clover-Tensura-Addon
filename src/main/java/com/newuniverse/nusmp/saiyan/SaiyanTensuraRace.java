package com.newuniverse.nusmp.saiyan;

import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.config.race.RaceConfig;
import io.github.manasmods.tensura.race.template.DefaultRace;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;

/**
 * Why: one class for every step of {@link SaiyanTree}, on Tensura's own {@link DefaultRace}, so each step shows in Tensura's evolution screen with its own stats, next evolutions and requirements.
 * The last steps do not set Tensura's Awakening evolution (Tensura would evolve at once and skip the EP need); the Awakening is one of the listed requirements instead. Cost: nothing per tick.
 */
public class SaiyanTensuraRace extends DefaultRace {
    private final String node;

    public SaiyanTensuraRace(String node) {
        super(SaiyanTree.of(node).tier() >= 3 ? ManasRace.Difficulty.HARD : ManasRace.Difficulty.INTERMEDIATE);
        this.node = node;
        applyDefaultAttributeModifiers();
    }

    private SaiyanTree.Node node() { return SaiyanTree.of(node); }

    public RaceConfig.Default getDefaultConfig() {
        // the field is still null while the super constructor runs
        return SaiyanTreeConfig.get().stats(SaiyanTree.of(node == null ? "saiyan" : node));
    }

    private List<ManasRace> next() {
        return SaiyanTreeConfig.enabled() ? SaiyanTree.next(node).stream().map(n -> SaiyanRaces.get(n.id())).toList() : List.of();
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) { return next(); }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) { return next().isEmpty() ? null : next().get(0); }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        SaiyanTree.Node p = SaiyanTree.of(node().parent());
        return p == null ? List.of() : List.of(SaiyanRaces.get(p.id()));
    }

    /**
     * The Saiyan Prodigy is every Saiyan's intrinsic skill (docs/saiyan_prodigy.md): Tensura learns it when the race is set. Empty while the hub is off
     * ({@code prodigy.prodigyHub}), so the old behaviour (no intrinsic skills) is the fallback.
     */
    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        List<ManasSkill> out = new java.util.ArrayList<>(SaiyanProdigyHub.enabled() ? List.of(com.newuniverse.nusmp.skill.ProdigySkills.PRODIGY.get()) : super.getIntrinsicSkills(instance, entity));
        if (SaiyanTreeConfig.get().traits) out.addAll(com.newuniverse.nusmp.skill.SaiyanTraitSkills.upTo(node));
        if (SaiyanTreeConfig.get().moveSkills) out.addAll(com.newuniverse.nusmp.skill.SaiyanMoveSkill.upTo(node));
        if (SaiyanTreeConfig.get().signatureSkills) out.addAll(com.newuniverse.nusmp.skill.SaiyanSignatureSkill.upTo(node));
        return out;
    }

    /** What the step asks for (Tensura asks the TARGET race of the evolution). */
    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        return node.equals("saiyan") ? SaiyanBlood.requirements() : SaiyanDeeds.requirements(node());
    }
}

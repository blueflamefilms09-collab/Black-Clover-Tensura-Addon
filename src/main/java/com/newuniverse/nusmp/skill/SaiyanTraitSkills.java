package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.saiyan.SaiyanTree;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.ability.skill.Skill.SkillType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Why: one race skill per step of the Saiyan tree (what they do: {@code saiyan.SaiyanTraits}). The ids are permanent. */
public final class SaiyanTraitSkills {
    private SaiyanTraitSkills() {}

    /** Skill id to skill. */
    public static final Map<String, DeferredHolder<ManasSkill, BlackCatArtSkill>> ALL = new LinkedHashMap<>();
    private static final Map<String, String> BY_STEP = new LinkedHashMap<>();

    static {
        art("saiyan", "fighting_spirit", "Fighting Spirit", "Passive, always on. You deal 5% more damage.");
        art("elite_saiyan", "battle_hunger", "Battle Hunger", "Passive, always on. You deal 15% more damage to foes with more health than your own.");
        art("super_saiyan_blood", "rising_rage", "Rising Rage", "Passive, always on. Below half health you deal 20% more damage.");
        art("primal_saiyan", "ape_hide", "Ape Hide", "Passive, always on. You take 15% less damage.");
        art("primal_king", "kings_blow", "King's Blow", "Passive, always on. Your close hits deal 25% more damage.");
        art("legendary_saiyan", "endless_power", "Endless Power", "Passive, always on. Your damage grows 5% for every 10 seconds of a fight, up to 30%.");
        art("true_legendary", "no_limit", "No Limit", "Passive, always on. Endless Power now grows up to 60%.");
        art("divine_saiyan", "god_ki", "God Ki", "Passive, always on. You deal 10% more damage and take 10% less.");
        art("ultra_instinct_saiyan", "body_moves_alone", "Body Moves Alone", "Passive, always on. 25% chance to dodge a hit, at most once a second.");
        art("ultra_ego_saiyan", "pride_of_destruction", "Pride of Destruction", "Passive, always on. The more hurt you are, the harder you hit, up to 60% more.");
        art("half_saiyan", "guarded_heart", "Guarded Heart", "Passive, always on. You take 10% less damage.");
        art("hidden_potential_saiyan", "untapped_reserve", "Untapped Reserve", "Passive, always on. Below half health you take 25% less damage.");
        art("beast_saiyan", "beast_awakening", "Beast Awakening", "Passive, always on. Below 30% health you deal 50% more damage.");
    }

    private static void art(String step, String id, String name, String description) {
        SkillText text = SkillText.of(id, name, description);
        BY_STEP.put(step, id);
        ALL.put(id, NUSkills.SKILLS.register(id, () -> new BlackCatArtSkill(SkillType.INTRINSIC, text, null)));
    }

    /** The skills of this step and of every step before it on its branch. */
    public static List<ManasSkill> upTo(String step) {
        List<ManasSkill> out = new ArrayList<>();
        for (SaiyanTree.Node n = SaiyanTree.of(step); n != null; n = SaiyanTree.of(n.parent())) out.add(0, ALL.get(BY_STEP.get(n.id())).get());
        return out;
    }

    public static boolean ours(ResourceLocation id) { return ALL.values().stream().anyMatch(h -> h.getId().equals(id)); }

    /** Touches the class (and so the registration). */
    public static void init() { }
}

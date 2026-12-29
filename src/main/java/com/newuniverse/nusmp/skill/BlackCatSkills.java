package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.blackcat.BlackCatArts;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill.SkillType;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Registers the skills of the Black Cat race on the mod's skill register, like {@link ProdigySkills}. The ids are permanent. */
public final class BlackCatSkills {
    private BlackCatSkills() {}

    /** A skill and the rank (1 to 6) of the race that brings it; {@code trait} = it only names what {@code BlackCatTraits} does. */
    public record Art(int rank, boolean trait, DeferredHolder<ManasSkill, BlackCatArtSkill> skill) {}

    public static final List<Art> ARTS = new ArrayList<>();

    public static final DeferredHolder<ManasSkill, BlackThunderSkill> BLACK_THUNDER = NUSkills.SKILLS.register("black_thunder_awakening", BlackThunderSkill::new);

    public static final DeferredHolder<ManasSkill, BlackCatArtSkill>
            CAT_INSTINCT = art(1, true, SkillType.INTRINSIC, SkillText.of("cat_instinct", "Cat Instinct",
                    "Passive, always on. You see in the dark, take half fall damage, walk without a sound and regain aura 10% faster. 1 hit in 8 sparks black lightning for 2 more damage. Sneak for 2 seconds and foes within 12 blocks glow for you for 5 seconds (20 second wait)."), null),
            CAT_REFLEX = art(1, false, SkillType.INTRINSIC, SkillText.of("cat_reflex", "Cat Reflex",
                    "Passive, always on. 10% chance to slip out of a hit and take no damage, at most once every 2 seconds."), null),
            SHADOW_PROWL = art(2, false, SkillType.EXTRA, SkillText.of("shadow_prowl", "Shadow Prowl",
                    "Press: melt into the shadows for 8 seconds. Foes lose sight of you (bosses do not) and your first hit does 50% more damage, which ends it. 30 second wait."), BlackCatArts::prowl),
            TIGER_INSTINCT = art(3, true, SkillType.INTRINSIC, SkillText.of("tiger_instinct", "Tiger Instinct",
                    "Passive, always on. Lightning does half damage to you. Sprint jumps carry you 30% further and your first hit after landing does 20% more. 1 hit in 5 strikes with black lightning for 4 more damage."), null),
            PREDATORS_MARK = art(3, false, SkillType.INTRINSIC, SkillText.of("predators_mark", "Predator Mark",
                    "Passive, always on. Every hit in a row on the same foe adds 5% damage, up to 25%. Lost when you hit another foe or wait 10 seconds."), null),
            STORM_CHARGE = art(4, false, SkillType.INTRINSIC, SkillText.of("storm_charge", "Storm Charge",
                    "Passive, always on. Every 10 blocks you sprint store a charge, up to 3. Your next hit lets them all go for 6 lightning damage each. They fade 15 seconds after you stop."), null),
            CELESTIAL_INSTINCT = art(5, true, SkillType.INTRINSIC, SkillText.of("celestial_instinct", "Sky Instinct",
                    "Passive, always on. Lightning cannot hurt you. A killing blow leaves you at 1 health instead, once every 10 minutes."), null),
            CELESTIAL_ROAR = art(5, false, SkillType.EXTRA, SkillText.of("celestial_roar", "Celestial Roar",
                    "Press: the tiger roars. Every foe within 8 blocks is slowed and weakened for 5 seconds. 45 second wait."), BlackCatArts::roar),
            SOVEREIGNS_DOMAIN = art(6, false, SkillType.INTRINSIC, SkillText.of("sovereigns_domain", "Thunder Domain",
                    "Passive. While Black Thunder is on, lightning strikes the nearest foe within 10 blocks every second for 8 damage."), null);

    private static DeferredHolder<ManasSkill, BlackCatArtSkill> art(int rank, boolean trait, SkillType type, SkillText text, BiConsumer<ServerPlayer, ManasSkillInstance> press) {
        DeferredHolder<ManasSkill, BlackCatArtSkill> skill = NUSkills.SKILLS.register(text.id(), () -> new BlackCatArtSkill(type, text, press));
        ARTS.add(new Art(rank, trait, skill));
        return skill;
    }

    /** 7.57.0: one of the race's own skills (Black Thunder too). They belong to the blood: {@code GrimoireGuard} lets nobody copy, steal, trade or buy them. */
    public static boolean ours(net.minecraft.resources.ResourceLocation id) { return BLACK_THUNDER.getId().equals(id) || ARTS.stream().anyMatch(a -> a.skill().getId().equals(id)); }

    /** An entry that only names traits: pressing it does nothing, so a rule for it would do nothing either. */
    public static boolean namesTrait(String id) { return ARTS.stream().anyMatch(a -> a.trait() && a.skill().getId().getPath().equals(id)); }

    /** Touches the class (and so the registration). */
    public static void init() { }
}

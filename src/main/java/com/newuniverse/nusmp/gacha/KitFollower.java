package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.KitEngine;
import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.skill.kit.KitRules;
import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: a Gacha follower USES the skills of its own kit ({@link KitCatalog}) like a Tensura NPC would: it holds the skills for real (so Tensura's Analyze and Mob Info read them), its passives are switched on
 * by themselves, and in a fight it picks and casts its actives by itself ({@link KitRules#pick}). Same rows and same engine ({@link KitEngine}) as the player's copy; the damage is the follower's own hit
 * damage, there is no magicule price and each move is slower ({@link KitRules#SLOW}). Never touches players or other followers. Server decides everything; kill switches {@code kitEnabled} and {@code followerCasting}.
 * Worst case: one cast per {@link KitRules#GAP} ticks per follower (at most {@link KitRules#MAX_HITS} damage calls and {@link KitRules#MAX_PACKETS} packets), one passive pass a second; nothing is stored or spawned.
 */
final class KitFollower {
    private KitFollower() {}

    private record Entry(Row row, Active active) { }

    private static final Map<String, List<Entry>> ENTRIES = new HashMap<>();

    private static List<Entry> entries(Kit kit) {
        return ENTRIES.computeIfAbsent(kit.card(), c -> {
            List<Entry> l = new ArrayList<>();
            for (Row r : kit.rows()) for (Active a : r.actives()) l.add(new Entry(r, a));
            return List.copyOf(l);
        });
    }

    static Kit kit(GachaFollowerEntity f) { return KitCatalog.of(f.cardInfo().id()); }

    static boolean enabled(GachaFollowerEntity f) { return NUConfig.KIT_ENABLED.get() && NUConfig.FOLLOWER_CASTING.get() && kit(f) != null; }

    /** The follower takes its kit's skills as its own and switches the passives on (so Analyze shows them as active). Called once from setup; a skill the game refuses is skipped. */
    static void learn(GachaFollowerEntity f) {
        Kit kit = kit(f);
        if (kit == null) return;
        try {
            Skills skills = SkillAPI.getSkillsFrom(f);
            if (skills == null) return;
            for (Row r : kit.rows()) {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath("anime_multiverse", r.id());
                ManasSkill sk = SkillAPI.getSkillRegistry().get(id);
                if (sk == null) continue;
                if (skills.getSkill(id).isEmpty()) skills.learnSkill(sk.createDefaultInstance());
                if (!r.passives().isEmpty()) skills.getSkill(id).ifPresent(inst -> { inst.setToggled(true); inst.markDirty(); });
            }
            skills.markDirty();
        } catch (RuntimeException | LinkageError ignored) {
            // a follower without Tensura's skill storage still fights with its kit (the engine does not need it)
        }
    }


    /** 6.49.0: the rank set of Tensura resistance / nullification skills and the card's own hand-written skills, held for real (a skill the game refuses or does not know is skipped). */
    static void learnRank(GachaFollowerEntity f, int tier) {
        try {
            Skills skills = SkillAPI.getSkillsFrom(f);
            if (skills == null) return;
            for (String id : FollowerStatRules.skills(tier)) learnId(skills, ResourceLocation.fromNamespaceAndPath("tensura", id), true);                // passives are always on (owner)
            for (String id : FollowerStatRules.ownSkills(f.cardInfo().id())) learnId(skills, ResourceLocation.fromNamespaceAndPath("anime_multiverse", id), false);
            skills.markDirty();
        } catch (RuntimeException | LinkageError ignored) {
            // no Tensura skill storage: the armour, health and EP still apply
        }
    }

    private static void learnId(Skills skills, ResourceLocation id, boolean toggle) {
        ManasSkill sk = SkillAPI.getSkillRegistry().get(id);
        if (sk == null) return;
        if (skills.getSkill(id).isEmpty()) skills.learnSkill(sk.createDefaultInstance());
        if (toggle) skills.getSkill(id).ifPresent(inst -> {
            try { inst.setToggled(true); inst.markDirty(); } catch (RuntimeException ignored) { /* a skill that cannot be toggled stays as it is */ }
        });
    }

    /** One pass of every passive row of the kit on the follower (call once every {@link KitRules#PASSIVE_PERIOD} ticks). */
    static void passives(GachaFollowerEntity f, Player owner) {
        Kit kit = kit(f);
        if (kit == null) return;
        for (Row r : kit.passiveRows()) KitEngine.passives(f, owner, r, false);
    }

    static int pick(GachaFollowerEntity f, int[] cd, double dist, int foesNear, float ownerHp, int gapLeft) {
        Kit kit = kit(f);
        return kit == null ? -1 : KitRules.pick(kit.allActives(), cd, dist, foesNear, ownerHp, gapLeft);
    }

    /** As {@link #pick}, with its wits: a boost it still has is not cast again, and a fight opens with one. */
    static int pickWisely(GachaFollowerEntity f, int[] cd, double dist, int foesNear, float lowestHp, int gapLeft, boolean opening) {
        Kit kit = kit(f);
        if (kit == null || gapLeft > 0) return -1;
        List<Active> acts = kit.allActives();
        int[] wait = cd.clone();
        for (int i = 0; i < acts.size() && i < wait.length; i++) if (acts.get(i).arch() == Arch.BUFF && KitEngine.has(f, acts.get(i))) wait[i] = Math.max(wait[i], 1);
        int first = opening && lowestHp >= 0.5f ? FollowerWitsRules.opening(acts, wait) : -1;
        return first >= 0 ? first : KitRules.pick(acts, wait, dist, foesNear, lowestHp, gapLeft);
    }

    /** The healing move it can cast now, or -1. */
    static int healing(GachaFollowerEntity f, int[] cd) {
        Kit kit = kit(f);
        return kit == null ? -1 : FollowerWitsRules.ready(kit.allActives(), cd, Arch.HEAL);
    }

    static int cooldown(GachaFollowerEntity f, int index) { return KitRules.followerCooldown(entries(kit(f)).get(index).active()); }

    static int foesNear(GachaFollowerEntity f, net.minecraft.world.phys.Vec3 at, double r) { return KitEngine.foesNearPublic(f, at, r).size(); }

    static void cast(GachaFollowerEntity f, Player owner, LivingEntity target, int index) {
        Kit kit = kit(f);
        List<Entry> es = kit == null ? List.of() : entries(kit);
        if (index < 0 || index >= es.size()) return;
        Entry e = es.get(index);
        KitEngine.cast(e.active(), f, owner, target, f.hitDamage(), KitRules.rankMult(kit, e.row()), 0.0, null, false, kit.rgb());
    }
}

package com.newuniverse.nusmp.ceremony;

import io.github.manasmods.manascore.skill.api.*;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.skill.Skill;
import java.util.*;
import java.util.random.RandomGenerator;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Server side of the Appraisal Ceremony. The client only says "light number n"; the three lights are kept here, so nobody can ask for a skill that was not shown. */
public final class Ceremony {
    private Ceremony() {}
    private static final String MOD = "anime_multiverse", KEY = "anime_multiverse_ceremony";
    private static volatile CeremonyRules rules = new CeremonyRules(Set.of(), List.of(), Set.of(), Map.of());
    public static void load(CeremonyRules r) { rules = r; }

    /** Reads the registry each time: a skill that a later version adds is in here without a change. Ultimate 1, Unique 4, everything else 6. */
    public static List<CeremonyRules.Entry> pool(ServerPlayer p) {
        Map<String, Integer> all = new HashMap<>(); for (ResourceLocation id : SkillAPI.getSkillRegistry().getIds()) if (id.getNamespace().equals(MOD)) all.put(id.getPath(), weight(SkillAPI.getSkillRegistry().get(id)));
        Set<String> has = new HashSet<>(); for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) if (i.getSkillId().getNamespace().equals(MOD)) has.add(i.getSkillId().getPath());
        return rules.pool(all, has);
    }
    private static int weight(ManasSkill s) { return !(s instanceof Skill k) ? 6 : k.getType() == Skill.SkillType.ULTIMATE ? 1 : k.getType() == Skill.SkillType.UNIQUE ? 4 : 6; }

    private static CompoundTag data(ServerPlayer p) { CompoundTag root = p.getPersistentData(), all = root.getCompound(Player.PERSISTED_NBT_TAG); root.put(Player.PERSISTED_NBT_TAG, all); CompoundTag t = all.getCompound(KEY); all.put(KEY, t); return t; }
    /** The first ceremony is free. Later ones cost one Appraisal Stone, which the caller takes only if this gave lights. */
    public static boolean isFree(ServerPlayer p) { return data(p).getInt("done") == 0; }
    /** Lights that were not chosen yet come back the same: closing the screen is no way to roll again. From the 10th ceremony on: everything that is left. */
    public static List<String> begin(ServerPlayer p, RandomGenerator r) {
        CompoundTag t = data(p); List<CeremonyRules.Entry> pool = pool(p); Set<String> can = new HashSet<>(); pool.forEach(e -> can.add(e.id()));
        List<String> open = new ArrayList<>(); for (Tag x : t.getList("lights", Tag.TAG_STRING)) if (can.contains(x.getAsString())) open.add(x.getAsString());
        if (!open.isEmpty()) return open;
        open = t.getInt("done") >= CeremonyRules.FREE_CHOICE ? pool.stream().map(CeremonyRules.Entry::id).toList() : CeremonyRules.lights(pool, 3, r);
        ListTag l = new ListTag(); open.forEach(s -> l.add(StringTag.valueOf(s))); t.put("lights", l); return open;
    }
    public static boolean waiting(ServerPlayer p) { return !data(p).getList("lights", Tag.TAG_STRING).isEmpty(); }
    /** The player touched light n. true = learned. */
    public static boolean choose(ServerPlayer p, int n) {
        CompoundTag t = data(p); ListTag l = t.getList("lights", Tag.TAG_STRING); if (n < 0 || n >= l.size()) return false; String id = l.getString(n);
        if (pool(p).stream().noneMatch(e -> e.id().equals(id))) return false; ManasSkill s = SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath(MOD, id));
        if (s == null || !SkillHelper.learnSkill(p, s)) return false; t.remove("lights"); t.putInt("done", t.getInt("done") + 1); return true;
    }
}

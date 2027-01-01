package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.race.TensuraRace;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** What an avatar and its maker grow into: Karma and the ladder, shared skills, own traits, races and evolution. Server side; runs on a button, a kill or a 5 s body tick. */
public final class AvatarGrowth {
    private AvatarGrowth() {}

    private static final String SHARED = "nusmpShared";
    static final ResourceLocation TENSURA_HUMAN = ResourceLocation.fromNamespaceAndPath("tensura", "human");

    // ------------------------------------------------------------------ Karma
    /** Adds the points of a deed to the maker, smaller for each repeat, never past the hour cap. */
    public static long deed(AvatarRoster.Owner o, AvatarRoster.Individual i, AvatarRules.Deed d, String thing, long now) {
        if (now - o.hourStart >= 3_600_000L) {
            o.hourStart = now;
            o.hourEarned = 0;
        }
        String key = d.name() + ":" + thing;
        int before = i.deeds.getOrDefault(key, 0);
        long points = AvatarRules.karma(d, before, o.hourEarned, AvatarRules.KARMA_HOUR_CAP);
        i.deeds.put(key, before + 1);
        o.karma += points;
        o.hourEarned += points;
        return points;
    }

    /** Buys the next step of the ladder. */
    static void buy(ServerPlayer p) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        AvatarRules.Unlock u = AvatarRules.next(o.bought);
        if (u == null) { AvatarPathService.say(p, "ladder_done", "You have bought the whole ladder."); return; }
        long price = AvatarPathConfig.price(u);
        if (o.karma < price) { AvatarPathService.say(p, "karma_short", "You need %s Karma (you have %s).", price, o.karma); return; }
        o.karma -= price;
        o.bought.add(u);
        AvatarRoster.get(p.server).setDirty();
        NusmpEvents.fire(p, "avatarpath.unlock", u.name().toLowerCase(Locale.ROOT));
        AvatarPathService.say(p, "bought", "Unlocked: %s", u.name().toLowerCase(Locale.ROOT).replace('_', ' '));
    }

    /** The 5 s look at a body: new places it has walked into are deeds. */
    static void travel(CloneEntity c, AvatarRoster.Owner o, AvatarRoster.Individual i) {
        String dimension = c.level().dimension().location().toString();
        String biome = c.level().getBiome(c.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("");
        long now = System.currentTimeMillis();
        if (!dimension.equals(i.lastDimension)) {
            if (!i.lastDimension.isEmpty()) deed(o, i, AvatarRules.Deed.DIMENSION, dimension, now);
            i.lastDimension = dimension;
        }
        if (!biome.equals(i.lastBiome)) {
            if (!i.lastBiome.isEmpty()) deed(o, i, AvatarRules.Deed.BIOME, biome, now);
            i.lastBiome = biome;
        }
    }

    /** An avatar's kill: Karma for the maker, and a tenth of the victim's existence for the avatar, up to half its maker's. */
    static void kill(MinecraftServer server, CloneEntity c, LivingEntity victim) {
        CompoundTag t = c.getPersistentData().getCompound(AvatarPathService.TAG);
        AvatarRoster roster = AvatarRoster.get(server);
        AvatarRoster.Owner o = roster.owner(t.getUUID("owner"), System.currentTimeMillis());
        AvatarRoster.Individual i = o.avatars.get(t.getUUID("id"));
        if (i == null) return;
        boolean boss = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(victim);
        deed(o, i, boss ? AvatarRules.Deed.BOSS : AvatarRules.Deed.KILL, victim.getType().builtInRegistryHolder().key().location().toString(), System.currentTimeMillis());
        ServerPlayer owner = server.getPlayerList().getPlayer(t.getUUID("owner"));
        if (owner != null) {
            grow(c, EnergyHelper.getMaxEP(victim) * 0.1, AvatarRules.avatarEpCap(EnergyHelper.getMaxEP(owner), o.god));
        }
        roster.setDirty();
    }

    /** Raises the body's own maximum, which is what Tensura's evolutions ask for. Its current energy fills up by itself. */
    static void grow(CloneEntity c, double gain, double cap) {
        double add = Math.min(gain, cap - EnergyHelper.getBaseMaxEP(c));
        if (add > 0) EnergyHelper.increaseMaxEP(c, add / 2);                    // Tensura adds the number to magicule and to aura
    }

    /** A kill made by its maker's own hand from inside it: the deed is the avatar's. */
    static void possessedKill(ServerPlayer p, AvatarRoster.Individual i, LivingEntity victim) {
        boolean boss = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(victim);
        deed(AvatarPathService.owner(p), i, boss ? AvatarRules.Deed.BOSS : AvatarRules.Deed.KILL, victim.getType().builtInRegistryHolder().key().location().toString(), System.currentTimeMillis());
        i.gain += EnergyHelper.getMaxEP(victim) * 0.1;
        AvatarRoster.get(p.server).setDirty();
    }

    // ------------------------------------------------------------------ skills
    static ManasSkill skill(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id);
        return r == null ? null : SkillAPI.getSkillRegistry().get(r);
    }

    static boolean learn(LivingEntity e, String id) {
        return learn(e, id, false);
    }

    /** What the maker borrows while it wears this avatar: every skill of the body it does not have itself. Never the ones that make bodies. The ids to take back afterwards. */
    static List<String> lend(ServerPlayer p, AvatarRoster.Individual i, io.github.manasmods.tensura.entity.human.CloneEntity body) {
        var ids = new java.util.LinkedHashSet<>(i.traits);
        if (AvatarPathConfig.lendAll()) for (var s : SkillAPI.getSkillsFrom(body).getLearnedSkills()) ids.add(s.getSkillId().toString());
        ids.removeIf(id -> !lendable(skill(id)));
        return gained(p, () -> ids.forEach(id -> learn(p, id, true)));
    }

    /** Runs this and tells which skills it added: some hand out another one as they are learned (Seeker gives Law Manipulation), and what is only lent has to go back whole. */
    static List<String> gained(LivingEntity e, Runnable learning) {
        var had = held(e);
        learning.run();
        var now = held(e);
        now.removeAll(had);
        return List.copyOf(now);
    }

    private static java.util.Set<String> held(LivingEntity e) {
        var ids = new java.util.LinkedHashSet<String>();
        for (var s : SkillAPI.getSkillsFrom(e).getLearnedSkills()) ids.add(s.getSkillId().toString());
        return ids;
    }

    private static boolean lendable(ManasSkill s) {
        if (s == null || s instanceof com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill) return false;
        String id = s.getRegistryName().getPath();
        return !id.equals("body_double") && !id.equals("possession");
    }

    private static boolean learn(LivingEntity e, String id, boolean lent) {
        ManasSkill s = skill(id);
        if (s == null || SkillAPI.getSkillsFrom(e).getSkill(s.getRegistryName()).isPresent()) return false;
        var instance = s.createDefaultInstance();
        instance.getOrCreateTag().putBoolean("NoMagiculeCost", true);      // Tensura would else take the learner's maximum magicule for good
        if (lent) instance.getOrCreateTag().putBoolean(com.newuniverse.nusmp.skill.SkillAcquire.LENT, true);
        return SkillAPI.getSkillsFrom(e).learnSkill(instance, (net.minecraft.network.chat.MutableComponent) null);
    }

    static void forgetSkill(LivingEntity e, String id) {
        ResourceLocation r = ResourceLocation.tryParse(id);
        if (r != null) SkillAPI.getSkillsFrom(e).forgetSkill(r);
    }

    private static List<String> strings(CompoundTag t, String key) {
        ListTag l = t.getList(key, Tag.TAG_STRING);
        List<String> out = new ArrayList<>();
        for (int n = 0; n < l.size(); n++) out.add(l.getString(n));
        return out;
    }

    /** May this skill be given to avatars? The server's list, plus the maker's Common, Extra and Resistance skills. Never the two that make bodies. */
    static boolean shareable(ManasSkill s) {
        if (!lendable(s)) return false;
        ResourceLocation id = s.getRegistryName();
        if (AvatarPathConfig.shared().contains(id.toString())) return true;
        if (!(s instanceof io.github.manasmods.tensura.ability.skill.Skill t)) return false;
        var type = t.getType();
        if (unique(s)) return AvatarPathConfig.pickUnique();
        if (!AvatarPathConfig.pickAny()) return false;
        return type == io.github.manasmods.tensura.ability.skill.Skill.SkillType.COMMON || type == io.github.manasmods.tensura.ability.skill.Skill.SkillType.EXTRA
                || type == io.github.manasmods.tensura.ability.skill.Skill.SkillType.RESISTANCE;
    }

    static boolean unique(ManasSkill s) {
        return s instanceof io.github.manasmods.tensura.ability.skill.Skill t && t.getType() == io.github.manasmods.tensura.ability.skill.Skill.SkillType.UNIQUE;
    }

    /** How many Unique Skills this avatar has: its own and those lent to it. */
    static int uniques(AvatarRoster.Individual i) {
        return (int) java.util.stream.Stream.concat(i.traits.stream(), i.skills.stream()).filter(id -> unique(skill(id))).count();
    }

    /** May this one be lent as well? Only Unique Skills are counted. */
    static boolean roomFor(AvatarRoster.Individual i, String id) {
        return !unique(skill(id)) || uniques(i) < AvatarPathConfig.uniqueLimit();
    }

    /** The ids the maker owns and may give. */
    static List<String> pickable(ServerPlayer p) {
        return SkillAPI.getSkillsFrom(p).getLearnedSkills().stream().filter(s -> shareable(s.getSkill())).map(s -> s.getSkillId().toString()).sorted().limit(64).toList();
    }

    /** What this avatar gets: its picks, or until any are made the server's default list. */
    static boolean wants(AvatarRoster.Individual i, String id) {
        return i.chosen ? i.skills.contains(id) : AvatarPathConfig.shared().contains(id);
    }

    /** Turns one skill on or off for an avatar. The first change starts from what it has now. */
    static void toggle(ServerPlayer p, AvatarRoster.Individual i, String id) {
        List<String> mine = pickable(p);
        if (!mine.contains(id)) return;
        if (!i.chosen) {
            mine.stream().filter(s -> wants(i, s)).forEach(i.skills::add);
            i.chosen = true;
        }
        if (!i.skills.remove(id)) {
            if (!roomFor(i, id)) { AvatarPathService.say(p, "unique_full", "%s can hold no more than %s Unique Skills.", i.name, AvatarPathConfig.uniqueLimit()); return; }
            i.skills.add(id);
        }
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c != null) {
            share(p, c, i);
            AvatarPathService.snapshot(c, i);
        }
        AvatarRoster.get(p.server).setDirty();
    }

    /** The maker's wanted skills are lent to the body; ones no longer wanted or no longer the maker's are taken back. */
    static void share(ServerPlayer p, CloneEntity c, AvatarRoster.Individual i) {
        List<String> had = strings(c.getPersistentData(), SHARED), now = new ArrayList<>();
        for (String id : pickable(p)) if (wants(i, id) && (learn(c, id) || had.contains(id))) now.add(id);
        had.stream().filter(id -> !now.contains(id)).forEach(id -> forgetSkill(c, id));
        ListTag out = new ListTag();
        now.forEach(id -> out.add(StringTag.valueOf(id)));
        c.getPersistentData().put(SHARED, out);
    }

    /** What a new body of this family knows by birth, for the creation screen. */
    static List<String> raceSkills(ServerPlayer p, String key) {
        var race = RaceAPI.getRaceRegistry().get(ResourceLocation.parse(AvatarRaces.id(key)));
        if (race == null) return List.of();
        try {
            return race.getIntrinsicSkills(race.createDefaultInstance(), p).stream().map(s -> s.getRegistryName().toString()).toList();
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    // ------------------------------------------------------------------ traits
    /** A new avatar's own trait: one at random (with avatarBirthTraits off only from the 500,000 step), perhaps a Unique Skill too; from 1,100,000 three are offered and the offer stays until one is taken. */
    static void birthTrait(ServerPlayer p, CloneEntity c, AvatarRoster.Owner o, AvatarRoster.Individual i) {
        AvatarEssence.awaken(p, c, i);
        rollUnique(p, c, i, Math.min(1, AvatarPathConfig.birthUnique() * (i.essence.isEmpty() ? 1 : 1 + i.essenceStrength)));       // a beast's heart makes one likelier
        if (!AvatarPathConfig.birthTraits() && !o.bought.contains(AvatarRules.Unlock.SECOND)) return;
        List<String> pool = new ArrayList<>(AvatarPathConfig.traits().stream().filter(id -> skill(id) != null).map(String::valueOf).toList());
        java.util.Collections.shuffle(pool, new java.util.Random(p.getRandom().nextLong()));
        if (pool.isEmpty()) return;
        if (o.bought.contains(AvatarRules.Unlock.TRAIT_CHOICE)) {
            i.offer.addAll(pool.subList(0, Math.min(3, pool.size())));
            AvatarPathService.say(p, "offer", "%s waits for a trait: choose one of three in the Avatar Menu.", i.name);
        } else pool.stream().filter(id -> learn(c, id)).findFirst().ifPresent(i.traits::add);       // the first its race does not already have
    }

    /** Perhaps a random Unique Skill of its own, from the list Tensura reincarnates players with. */
    static boolean rollUnique(ServerPlayer p, CloneEntity c, AvatarRoster.Individual i, double chance) {
        if (p.getRandom().nextDouble() >= chance || uniques(i) >= AvatarPathConfig.uniqueLimit()) return false;
        List<String> pool;
        try {
            pool = new ArrayList<>(io.github.manasmods.manascore.config.ConfigRegistry.getConfig(io.github.manasmods.tensura.config.ReincarnationConfig.class).Skills.startingSkills);
        } catch (RuntimeException e) {
            return false;
        }
        boolean once = p.level().getGameRules().getBoolean(io.github.manasmods.tensura.world.TensuraGameRules.TRULY_UNIQUE);
        java.util.Collections.shuffle(pool, new java.util.Random(p.getRandom().nextLong()));
        for (String id : pool) {
            ManasSkill s = skill(id);
            if (once || !unique(s) || s instanceof com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill || !learn(c, id)) continue;      // one of each per world: those stay for players
            i.traits.add(id);
            AvatarPathService.say(p, "own_unique", "%s has awakened a Unique Skill of its own: %s", i.name, s.getName());
            return true;
        }
        return false;
    }

    /** Takes one of the three offered traits (1 to 3). The body must be out. */
    static void takeTrait(ServerPlayer p, AvatarRoster.Individual i, int number) {
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (number < 1 || number > i.offer.size()) return;
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        String id = i.offer.get(number - 1);
        learn(c, id);
        i.traits.add(id);
        i.offer.clear();
        AvatarPathService.snapshot(c, i);
        AvatarRoster.get(p.server).setDirty();
    }

    // ------------------------------------------------------------------ races
    public static TagKey<Item> medium(AvatarRules.Family f) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "avatar_medium/" + f.name().toLowerCase(Locale.ROOT)));
    }

    /** The name of one item of a tag, for a message. */
    static Component example(TagKey<Item> tag) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(tag).flatMap(set -> set.stream().findFirst()).map(h -> h.value().getDescription()).orElse(Component.literal("-"));
    }

    /** Why this family cannot be made now, or null. Uses nothing up. */
    static Component refusal(ServerPlayer p, AvatarRoster.Owner o, String key) {
        if (AvatarPathConfig.free()) return null;
        AvatarRules.Family f = AvatarRaces.family(key);
        if (f == AvatarRules.Family.HUMAN && key.equals("HUMAN")) return null;
        if (!o.bought.contains(AvatarRules.Unlock.CUSTOMIZE)) return com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.need_customize_race", "Other races need the Customize step.");
        double ep = AvatarRules.makeNeedsEp(f, o.god);
        if (EnergyHelper.getMaxEP(p) < ep) return com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.need_ep", "That race needs %s existence points.", (long) ep);
        int need = AvatarRules.mediumCount(f, o.god);
        ItemStack held = p.getItemInHand(InteractionHand.OFF_HAND);
        if (!held.is(medium(f)) || held.getCount() < need) return com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.need_medium", "Hold its medium in your off hand: %s x %s.", need, example(medium(f)));
        return null;
    }

    static void useMedium(ServerPlayer p, AvatarRules.Family f, boolean god) {
        if (!AvatarPathConfig.free() && f != AvatarRules.Family.HUMAN && !p.hasInfiniteMaterials()) p.getItemInHand(InteractionHand.OFF_HAND).shrink(AvatarRules.mediumCount(f, god));
    }

    /** Sets a body's race. An unknown race id leaves it as it was. */
    static void race(CloneEntity c, ResourceLocation id) {
        RaceAPI.getRaceFrom(c).setRace(id, false);
        try {
            RaceAPI.getRaceFrom(c).getRace().ifPresent(r -> r.learnIntrinsicSkills(c));
        } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(AvatarGrowth.class).warn("Avatar race skills of {} could not be learned", id, e);
        }
    }

    /**
     * Evolves along Tensura's own line and its live requirements, 1.5 times the numbers (2 times for the last step). {@code force} is the admin's skip.
     * The body must be out.
     */
    static void evolve(ServerPlayer p, AvatarRoster.Individual i, boolean force) {
        evolve(p, i, force, "");
    }

    /** The races this body could become next. */
    static List<String> next(CloneEntity c) {
        var now = RaceAPI.getRaceFrom(c).getRace().orElse(null);
        if (now == null) return List.of();
        try {
            return now.getNextEvolutions(c).stream().map(r -> String.valueOf(RaceAPI.getRaceRegistry().getId(r))).limit(6).toList();
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    static void evolve(ServerPlayer p, AvatarRoster.Individual i, boolean force, String wanted) {
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        ManasRaceInstance now = RaceAPI.getRaceFrom(c).getRace().orElse(null);
        var next = now == null ? null : now.getDefaultEvolution(c);
        if (next == null && now != null) next = now.getNextEvolutions(c).stream().findFirst().orElse(null);
        if (now != null && !wanted.isEmpty())                             // a chosen branch, only if the race really leads there
            next = now.getNextEvolutions(c).stream().filter(r -> wanted.equals(String.valueOf(RaceAPI.getRaceRegistry().getId(r)))).findFirst().orElse(null);
        if (!(next instanceof TensuraRace target)) { AvatarPathService.say(p, "no_evolution", "%s has no further evolution.", i.name); return; }
        boolean last = target.getNextEvolutions(target.createDefaultInstance(), c).isEmpty();
        Component missing = force ? null : missing(p, i, c, now, target, AvatarRules.evolveFactor(AvatarRules.stage(i.evolutions + 1), last, AvatarPathService.owner(p).god));
        if (missing != null) {
            AvatarPathService.say(p, "not_ready", "%s is not ready to evolve: %s", i.name, missing);
            return;
        }
        if (!force) for (var r : target.getEvolutionRequirements(now, c).keySet())
            if (r instanceof EvolutionRequirement.ItemConsumeRequirement eat && r.getProgress(now, p) < 1)
                AvatarKit.use(c, eat.getRequirementItem(), eat.getRequirement() - i.deeds.getOrDefault(eaten(eat.getRequirementItem()), 0));
        ResourceLocation id = RaceAPI.getRaceRegistry().getId(target);
        race(c, id);
        i.evolutions++;
        AvatarPathService.body(c, p, AvatarRules.stage(i.evolutions));
        deed(AvatarPathService.owner(p), i, AvatarRules.Deed.STAGE_UP, id.toString(), System.currentTimeMillis());
        AvatarPathService.snapshot(c, i);
        AvatarPathService.dress(c, i);
        AvatarRoster.get(p.server).setDirty();
        AvatarPathService.say(p, "evolved", "%s evolved.", i.name);
        if (rollUnique(p, c, i, AvatarPathConfig.evolveUnique())) AvatarPathService.snapshot(c, i);
    }

    /** The first requirement still open, with how far it is, or null when the avatar may evolve. */
    static Component missing(ServerPlayer p, AvatarRoster.Individual i, CloneEntity c, ManasRaceInstance now, TensuraRace target, double factor) {
        try {
            for (var r : target.getEvolutionRequirements(now, c).keySet()) {
                boolean number = r instanceof EvolutionRequirement.EPRequirement;
                double done = progress(p, i, c, now, r), need = number ? factor : 1;
                if (!AvatarRecords.evolutionMet(new double[]{done}, new boolean[]{number}, factor))
                    return Component.empty().append(r.getRequirementComponent(now, c)).append(number && factor != 1 ? " x" + factor : "")
                            .append(r instanceof EvolutionRequirement.ItemConsumeRequirement ? com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.eat_how", " - put them in its bag (right-click it)") : Component.empty())
                            .append(" (" + (int) Math.floor(Math.max(0, Math.min(0.99, done / need)) * 100) + "%)");
            }
            return null;
        } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(AvatarGrowth.class).warn("Evolution of avatar {} could not be checked", i.id, e);
            return Component.literal("?");
        }
    }

    /**
     * How far one requirement is met. Tensura asks some of them of players only and answers 0 for any other body, so an avatar answers in its own way: the bosses it has
     * killed, the name it has from birth, the items its maker carries or has used, and its maker's awakening.
     */
    static double progress(ServerPlayer p, AvatarRoster.Individual i, CloneEntity c, ManasRaceInstance now, EvolutionRequirement r) {
        if (r instanceof EvolutionRequirement.NamedRequirement) return 1;
        if (r instanceof EvolutionRequirement.ItemConsumeRequirement eat)       // drunk by it, waiting in its bag, or drunk by its maker
            return Math.max(r.getProgress(now, p), (i.deeds.getOrDefault(eaten(eat.getRequirementItem()), 0) + AvatarKit.count(c, eat.getRequirementItem())) / (double) Math.max(1, eat.getRequirement()));
        if (r instanceof EvolutionRequirement.ItemCarryingRequirement carry && AvatarKit.count(c, carry.getRequirementItem()) >= carry.getRequirement()) return 1;
        if (r instanceof EvolutionRequirement.BossRequirement boss) return bosses(i) / (double) Math.max(1, boss.getRequirement());
        double own = r.getProgress(now, c);
        return r instanceof EvolutionRequirement.ItemCarryingRequirement || r instanceof EvolutionRequirement.AwakenRequirement
                ? Math.max(own, r.getProgress(now, p)) : own;
    }

    /** What its possible next races want consumed and it has not consumed enough of. */
    static List<Item> wanted(CloneEntity c, AvatarRoster.Individual i) {
        List<Item> out = new ArrayList<>();
        var now = RaceAPI.getRaceFrom(c).getRace().orElse(null);
        if (now == null) return out;
        try {
            for (var r : now.getNextEvolutions(c))
                if (r instanceof TensuraRace t) for (var q : t.getEvolutionRequirements(now, c).keySet())
                    if (q instanceof EvolutionRequirement.ItemConsumeRequirement eat && i.deeds.getOrDefault(eaten(eat.getRequirementItem()), 0) < eat.getRequirement()) out.add(eat.getRequirementItem());
        } catch (RuntimeException e) {
            return List.of();
        }
        return out;
    }

    static String eaten(Item item) {
        return "EAT:" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
    }

    static int bosses(AvatarRoster.Individual i) {
        return i.deeds.entrySet().stream().filter(e -> e.getKey().startsWith(AvatarRules.Deed.BOSS.name() + ":")).mapToInt(java.util.Map.Entry::getValue).sum();
    }
}

package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonRules;
import com.newuniverse.nusmp.skill.rules.SummonRules.Card;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.skill.summon.SummonEntities;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.rules.Tier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Why: Summoner and Lord of Summons call creatures that must obey four safety rules: never more than the cap, never lost track of (every
 * summon carries its owner, its card and the time it fades, in its own persistent data, so a restart cannot orphan one), cleaned up when
 * its owner dies or leaves or its time is up, and never able to be hurt or commanded by anyone but its owner (all skill area effects skip
 * summons through {@link SkillTargets#isFoe}). The creatures are plain vanilla ones (wolf, iron golem, vex) with boosted attributes, so no
 * new entity type or save format is needed; the tags {@code nusmp_summon} and {@code nusmp_owner} are the ones the first release used.
 */
final class Summons {
    private Summons() {}

    static final String UNTIL = "nusmp_summon_until", CARD = "nusmp_summon_card", RANK = "nusmp_summon_rank", COMMAND = "nusmp_summon_cmd";
    // the permanent boosts of Strengthening and of the command tiers (built once: a ResourceLocation from strings is not allowed per tick)
    private static final net.minecraft.resources.ResourceLocation STR_HP = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_strength_hp"),
            STR_ATK = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_strength_atk"),
            CMD_HP = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_command_hp"),
            CMD_ATK = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_command_atk");
    /** How far from a player a summon is still looked after. */
    private static final double SCAN = 64.0;

    // ---------------------------------------------------------------- lookup
    /**
     * Every summon an owner has called, by UUID, so the cap counts them wherever they stand (another dimension, far away), not just the
     * ones near the owner. In memory only: after a restart the ledger is empty and fills again from the entities found near the owner.
     */
    private static final java.util.Map<UUID, List<UUID>> LEDGER = new java.util.HashMap<>();

    /** All living summons of this player: the ledger's (any distance, any loaded dimension) plus any found near them (oldest first). */
    static List<Mob> owned(ServerPlayer player) {
        UUID id = player.getUUID();
        java.util.Map<UUID, Mob> found = new java.util.LinkedHashMap<>();
        List<UUID> ids = LEDGER.computeIfAbsent(id, k -> new ArrayList<>());
        MinecraftServer server = player.getServer();
        if (server != null) {
            for (java.util.Iterator<UUID> it = ids.iterator(); it.hasNext(); ) {
                UUID mobId = it.next();
                net.minecraft.world.entity.Entity e = null;
                for (ServerLevel lvl : server.getAllLevels()) {
                    e = lvl.getEntity(mobId);
                    if (e != null) break;
                }
                if (e instanceof Mob m && m.isAlive() && ownedBy(m, id)) found.put(mobId, m); else it.remove();
            }
        }
        // anything of theirs near them that the ledger does not know yet (after a restart) is adopted
        for (Mob m : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SCAN),
                m -> m.isAlive() && m.getTags().contains(SummonerSkill.SUMMON_TAG) && ownedBy(m, id))) {
            if (found.putIfAbsent(m.getUUID(), m) == null) ids.add(m.getUUID());
        }
        List<Mob> list = new ArrayList<>(found.values());
        list.sort(Comparator.comparingInt(Mob::getId));
        if (ids.isEmpty()) LEDGER.remove(id);
        return list;
    }

    static void clearLedger() { LEDGER.clear(); }

    private static void track(ServerPlayer owner, Mob mob) {
        MirenTrials.applySkin(owner, mob);   // the card skin the owner bought from Miren
        LEDGER.computeIfAbsent(owner.getUUID(), k -> new ArrayList<>()).add(mob.getUUID());
    }

    static boolean ownedBy(Mob m, UUID owner) {
        var data = m.getPersistentData();
        return data.hasUUID(SummonerSkill.OWNER_KEY) && owner.equals(data.getUUID(SummonerSkill.OWNER_KEY));
    }

    // ---------------------------------------------------------------- creation
    /** Builds (does not add) one creature of the card, or null if its entity type cannot be made. */
    static Mob create(ServerPlayer owner, Card card, Tier tier) { return create(owner, card, tier, 0); }

    /** The same with a Synthesis rank (0 = a plain card): health and damage grow by {@link SummonerRules#rankFactor}. */
    static Mob create(ServerPlayer owner, Card card, Tier tier, int rank) { return create(owner, card, tier, rank, null); }

    /** The same, but {@code only} (not null) fixes the species (6.76.0: a cast's follower such as Hatch or Dradra). */
    static Mob create(ServerPlayer owner, Card card, Tier tier, int rank, SummonSpecies only) {
        ServerLevel level = owner.serverLevel();
        SummonSpecies species = only != null ? only : NUConfig.summonerCreatures() ? SummonSpecies.forCard(card, rank) : null;   // 4.106.0: the Hell Mode creature of the card (docs/summoner_creatures.md); off = the vanilla one below
        Mob mob = species != null ? beast(level, species) : switch (card) {
            case BEAST, LEGION -> {
                Wolf wolf = EntityType.WOLF.create(level);
                if (wolf != null) wolf.tame(owner);
                yield wolf;
            }
            case STONE -> {
                IronGolem golem = EntityType.IRON_GOLEM.create(level);
                if (golem != null) golem.setPlayerCreated(true);   // a player's golem never attacks players
                yield golem;
            }
            case WRAITH -> {
                Vex vex = EntityType.VEX.create(level);
                if (vex != null) vex.setLimitedLife(SummonRules.lifetimeTicks(card, tier));
                yield vex;
            }
        };
        if (mob == null) return null;

        double factor = SummonerRules.rankFactor(rank);
        net.minecraft.network.chat.MutableComponent label = only != null ? null : canonLabel(card, rank);
        net.minecraft.network.chat.MutableComponent shown = label != null ? label : rank > 0 ? name(card).append(" +" + rank) : name(card);
        if (only != null) shown = Component.translatable("anime_multiverse.summoner.creatures." + species.id);
        else if (species != null) shown = Component.translatable("anime_multiverse.summoner.creatures." + species.id).append(" · ").append(shown);   // "Hayate · Beast H"
        mob.setCustomName(shown.withStyle(color(card)));
        mob.setCustomNameVisible(false);
        double hpMul = species == null ? 1.0 : species.hpMul * SummonSpecies.power(tier), dmgMul = species == null ? 1.0 : species.dmgMul * SummonSpecies.power(tier);
        setBase(mob, Attributes.MAX_HEALTH, SummonRules.health(card, tier) * factor * hpMul);
        setBase(mob, Attributes.ATTACK_DAMAGE, SummonRules.damage(card, tier) * factor * dmgMul);
        double scale = SummonRules.scale(card, tier);
        if (scale != 1.0) setBase(mob, Attributes.SCALE, scale);
        mob.setHealth(mob.getMaxHealth());
        double summonEp = Math.max(1.0, mob.getMaxHealth()) * 1000.0;      // 6.77.0 (owner: same stat bug for the Summoner's summons): Tensura reads a real EP, max magicule = max aura = EP / 2, both full
        com.newuniverse.nusmp.avatar.TensuraBridge.setEnergy(mob, summonEp, summonEp / 2.0, summonEp / 2.0);

        long now = level.getGameTime();
        mob.addTag(SummonerSkill.SUMMON_TAG);
        var data = mob.getPersistentData();
        data.putUUID(SummonerSkill.OWNER_KEY, owner.getUUID());
        data.putLong(UNTIL, now + SummonRules.lifetimeTicks(card, tier));
        data.putInt(CARD, card.ordinal());
        if (rank > 0) data.putInt(RANK, rank);
        mob.setPersistenceRequired();
        if (species != null && isGrassSpecies(species)) {        // plant creatures: small, never attack, stay behind the owner and make magic items (see support)
            setBase(mob, Attributes.SCALE, plantScale(species));
            data.putBoolean(SUPPORT, true);
            data.putLong(NEXT_ITEM, now + 600L);
        }
        SummonerPower.stamp(owner, mob, species, tier, rank);   // 6.76.0: the pack's power (rank, EP health), only with summonerRealFighters
        return mob;
    }

    /** One Hell Mode creature of the species (not yet added to the world), or null if its entity type could not be made. */
    private static Mob beast(ServerLevel level, SummonSpecies species) {
        SummonBeast b = SummonEntities.BEAST.get().create(level);
        if (b != null) b.setSpecies(species);
        return b;
    }

    // ---------------------------------------------------------------- performers: the creature a cast shows
    /** The performer of each owner (at most one, a new cast replaces it), by UUID; entries are tiny and removed when the performer is. */
    private static final java.util.Map<UUID, UUID> PERFORMERS = new java.util.HashMap<>();

    static void clearPerformers() { PERFORMERS.clear(); }

    /**
     * Shows the creature of a cast in front of the caster for a few seconds (Hatch for Insect, Genbu for Fish, Ellie for Spirit, Dradra for Dragon, Merus for the Angel, Tsubame and Solarin for the
     * Bird and Grass pulses): harmless, invulnerable, outside the summon cap, gone after {@link SummonSpecies#performerTicks}. One per owner: a new one replaces the old. Does nothing with the setting off.
     */
    static void perform(ServerPlayer owner, SummonSpecies species, Tier tier) {
        if (!NUConfig.summonerCreatures()) return;
        if (NUConfig.summonerRealFighters()) { guest(owner, species, tier); return; }   // 6.76.0: the creature of a cast stays and fights
        ServerLevel level = owner.serverLevel();
        UUID old = PERFORMERS.remove(owner.getUUID());
        if (old != null) {
            net.minecraft.world.entity.Entity e = level.getEntity(old);
            if (e != null) e.discard();
        }
        SummonBeast b = SummonEntities.BEAST.get().create(level);
        if (b == null) return;
        b.setSpecies(species);
        float scale = SummonSpecies.performerScale(tier);
        if (scale != 1.0f && !isGrassSpecies(species)) setBase(b, Attributes.SCALE, scale);
        b.makePerformer(owner.getUUID(), SummonSpecies.performerTicks(tier));
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        double out = 2.4 + species.width * 0.8 * scale;
        Vec3 spot = owner.position().add(fwd.scale(out));
        b.moveTo(spot.x, owner.getY() + (species.flying ? 1.0 : 0.0), spot.z, owner.getYRot(), 0.0F);
        if (!level.noCollision(b)) b.moveTo(owner.getX() - fwd.x * 1.5, owner.getY() + (species.flying ? 1.0 : 0.0), owner.getZ() - fwd.z * 1.5, owner.getYRot(), 0.0F);
        if (level.addFreshEntity(b)) {
            PERFORMERS.put(owner.getUUID(), b.getUUID());
            SkillFx.burst(level, b.position().add(0, b.getBbHeight() * 0.5, 0), tier.ultimate(), 8, 0.4);
        }
    }


    // ---------------------------------------------------------------- guests: the follower a cast calls (6.76.0)
    /** How long a cast's follower fights, in ticks: 45 s, 60 s for a mastered Unique, 90 s for the Ultimate. */
    static int guestTicks(Tier tier) { return tier.pick(900, 1200, 1800); }

    /**
     * The creature of a cast (Hatch for Insect, Genbu for Fish, Ellie for Spirit, Dradra for Dragon, Merus for the Angel, Tsubame and Solarin for the Bird and Grass pulses) as a real follower: it has
     * the pack's fight numbers, is steered with the other followers, takes no card slot, and is gone after {@link #guestTicks}. One guest per owner: a new cast replaces the old one.
     * Worst case: one extra follower per owner for at most 90 s.
     */
    static Mob guest(ServerPlayer owner, SummonSpecies species, Tier tier) {
        ServerLevel level = owner.serverLevel();
        UUID old = PERFORMERS.remove(owner.getUUID());
        if (old != null) {
            for (ServerLevel lvl : level.getServer().getAllLevels()) {
                net.minecraft.world.entity.Entity e = lvl.getEntity(old);
                if (e != null) { e.discard(); break; }
            }
        }
        Card card = SummonerPower.cardOf(species);
        Mob b = create(owner, card, tier, 0, species);
        if (b == null) return null;
        b.getPersistentData().putLong(UNTIL, level.getGameTime() + guestTicks(tier));
        b.getPersistentData().putBoolean(SummonerPower.K_GUEST, true);
        float scale = SummonSpecies.performerScale(tier);
        if (scale != 1.0f && !isGrassSpecies(species)) setBase(b, Attributes.SCALE, scale);
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        double out = 2.4 + species.width * 0.8 * scale;
        Vec3 spot = owner.position().add(fwd.scale(out));
        double y = owner.getY() + (species.flying ? 1.0 : 0.0);
        b.moveTo(spot.x, y, spot.z, owner.getYRot() + 180.0F, 0.0F);
        if (!level.noCollision(b)) b.moveTo(owner.getX() - fwd.x * 1.5, y, owner.getZ() - fwd.z * 1.5, owner.getYRot(), 0.0F);
        if (!level.addFreshEntity(b)) return null;
        track(owner, b);
        PERFORMERS.put(owner.getUUID(), b.getUUID());
        SkillFx.burst(level, b.position().add(0, b.getBbHeight() * 0.5, 0), tier.ultimate(), 8, 0.4);
        return b;
    }

    /** True when one of the owner's followers carries this tag in its persistent data (the Blank Card's echo). */
    static boolean hasMarked(ServerPlayer owner, String key) {
        for (Mob m : owned(owner)) if (m.getPersistentData().getBoolean(key)) return true;
        return false;
    }

    /**
     * The Blank Card's echo: a Rank A creature (the same one every time for the same boss, from the Rank A creatures of the mod) that carries the boss's name, fights for {@code life} ticks outside the card cap
     * and is marked so nothing else treats it as a boss. It drops nothing. Worst case: one extra follower per owner for 90 s.
     */
    static Mob echo(ServerPlayer owner, String bossType, String bossName, Tier tier, int life) {
        List<SummonSpecies> pool = new java.util.ArrayList<>();
        for (SummonSpecies s : SummonSpecies.values()) if (com.newuniverse.nusmp.skill.rules.SummonerFightRules.speciesRank(s) == com.newuniverse.nusmp.skill.rules.SummonerEchoRules.RANK_A) pool.add(s);
        int i = com.newuniverse.nusmp.skill.rules.SummonerEchoRules.pick(bossType, pool.size());
        if (i < 0) return null;
        SummonSpecies species = pool.get(i);
        ServerLevel level = owner.serverLevel();
        Mob b = create(owner, SummonerPower.cardOf(species), tier, 0, species);
        if (b == null) return null;
        b.getPersistentData().putLong(UNTIL, level.getGameTime() + life);
        b.getPersistentData().putBoolean(SummonerPower.K_GUEST, true);
        b.getPersistentData().putBoolean(SummonerEchoMarks.ECHO, true);
        b.setCustomName(net.minecraft.network.chat.Component.literal("Echo of " + bossName));
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 spot = owner.position().add(fwd.scale(2.6 + species.width));
        double y = owner.getY() + (species.flying ? 1.0 : 0.0);
        b.moveTo(spot.x, y, spot.z, owner.getYRot() + 180.0F, 0.0F);
        if (!level.noCollision(b)) b.moveTo(owner.getX() - fwd.x * 1.5, y, owner.getZ() - fwd.z * 1.5, owner.getYRot(), 0.0F);
        if (!level.addFreshEntity(b)) return null;
        track(owner, b);
        SkillFx.burst(level, b.position().add(0, b.getBbHeight() * 0.5, 0), tier.ultimate(), 8, 0.4);
        return b;
    }

    /** Grand Muster: one follower of each Hell Mode creature around {@code center}, at most {@code count}, fighting for {@link com.newuniverse.nusmp.skill.rules.SummonerArtRules#MUSTER_TICKS} ticks, outside the card cap. Returns how many appeared. */
    static int muster(ServerPlayer owner, Tier tier, int count, Vec3 center) {
        ServerLevel level = owner.serverLevel();
        SummonSpecies[] all = SummonSpecies.values();
        int made = 0;
        for (int i = 0; i < all.length && made < count; i++) {
            Mob b = create(owner, SummonerPower.cardOf(all[i]), tier, 0, all[i]);
            if (b == null) continue;
            b.getPersistentData().putLong(UNTIL, level.getGameTime() + com.newuniverse.nusmp.skill.rules.SummonerArtRules.MUSTER_TICKS);
            b.getPersistentData().putBoolean(SummonerPower.K_GUEST, true);
            double ang = Math.PI * 2.0 * i / all.length;
            double y = center.y + (all[i].flying ? 1.0 : 0.0);
            b.moveTo(center.x + Math.cos(ang) * 3.0, y, center.z + Math.sin(ang) * 3.0, (float) Math.toDegrees(ang) + 90.0f, 0.0F);
            if (!level.noCollision(b)) b.moveTo(center.x, y, center.z, owner.getYRot(), 0.0F);
            if (level.addFreshEntity(b)) { track(owner, b); made++; }
        }
        if (made > 0) SkillFx.ring(level, center, 3.0, 0xFFE860);
        return made;
    }

    /** Hatch's Throne: a second Hatch next to {@code from} for {@code ticks}, outside the card cap, that can never make another. Null when it could not be made. */
    static Mob throne(ServerPlayer owner, Mob from, int ticks) {
        ServerLevel level = owner.serverLevel();
        int ord = from.getPersistentData().getInt(SummonerPower.K_TIER);
        Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, ord))];
        Mob twin = create(owner, Card.BEAST, tier, 0, SummonSpecies.HATCH);
        if (twin == null) return null;
        twin.getPersistentData().putLong(UNTIL, level.getGameTime() + ticks);
        twin.getPersistentData().putBoolean(SummonerPower.K_GUEST, true);
        twin.getPersistentData().putBoolean(SummonerSpecialRunner.K_CLONE, true);
        twin.moveTo(from.getX() + 1.5, from.getY(), from.getZ(), from.getYRot(), 0.0F);
        if (!level.noCollision(twin)) twin.moveTo(from.getX(), from.getY() + 1.0, from.getZ(), from.getYRot(), 0.0F);
        if (!level.addFreshEntity(twin)) return null;
        track(owner, twin);
        return twin;
    }

    /** Hatch's Egg Laying: up to {@link SummonerSpecials#EGGS} small young beside {@code mother} (half size, weaker, 30 s), outside the card cap and never above the server's limit. */
    static int eggs(ServerPlayer owner, Mob mother) { return eggs(owner, mother, com.newuniverse.nusmp.skill.rules.SummonerSpecials.EGGS, com.newuniverse.nusmp.skill.rules.SummonerSpecials.EGGS); }

    static int eggs(ServerPlayer owner, Mob mother, int most, int cap) {
        ServerLevel level = owner.serverLevel();
        int young = 0, total = 0;
        for (Mob m : owned(owner)) { total++; if (m.getPersistentData().getBoolean(SummonerSpecialRunner.K_YOUNG)) young++; }
        int room = Math.min(Math.min(most, cap - young), NUConfig.summonerMaxActive() - total);   // a King's young may reach twelve
        int tierOrd = mother.getPersistentData().getInt(SummonerPower.K_TIER);
        Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, tierOrd))];
        int made = 0;
        for (int i = 0; i < room; i++) {
            Mob y = create(owner, Card.BEAST, tier, 0, SummonSpecies.HATCH);
            if (y == null) break;
            var d = y.getPersistentData();
            d.putLong(UNTIL, level.getGameTime() + com.newuniverse.nusmp.skill.rules.SummonerSpecials.EGG_TICKS / 2);
            d.putBoolean(SummonerPower.K_GUEST, true);
            d.putBoolean(SummonerSpecialRunner.K_YOUNG, true);
            d.putBoolean(SummonerSpecialRunner.K_CLONE, true);
            d.putInt(SummonerPower.K_RANK, Math.max(0, d.getInt(SummonerPower.K_RANK) - 2));
            setBase(y, Attributes.SCALE, 0.5);
            setBase(y, Attributes.MAX_HEALTH, Math.max(1.0, y.getMaxHealth() * 0.5));
            y.setHealth(y.getMaxHealth());
            double ang = Math.PI * 2.0 * i / Math.max(1, room);
            y.moveTo(mother.getX() + Math.cos(ang) * 1.5, mother.getY(), mother.getZ() + Math.sin(ang) * 1.5, mother.getYRot(), 0.0F);
            if (!level.noCollision(y)) y.moveTo(mother.getX(), mother.getY(), mother.getZ(), mother.getYRot(), 0.0F);
            if (level.addFreshEntity(y)) { track(owner, y); made++; }
        }
        return made;
    }

    /** Descent of Rion: the old God (his own model) for 45 s, with God S numbers. Null when there is no room. */
    static Mob rion(ServerPlayer owner, Tier tier) {
        ServerLevel level = owner.serverLevel();
        List<Mob> all = owned(owner);
        for (Mob m : all) if (m.getPersistentData().contains(SummonerSpecialRunner.K_RION)) m.discard();
        if (all.size() >= NUConfig.summonerMaxActive()) return null;
        Mob b = create(owner, Card.BEAST, tier, 0, SummonSpecies.RION);   // Rion has his own model now (pack file 5)
        if (b == null) return null;
        var d = b.getPersistentData();
        d.putLong(UNTIL, level.getGameTime() + 900L);
        d.putBoolean(SummonerPower.K_GUEST, true);
        d.putBoolean(SummonerSpecialRunner.K_CLONE, true);
        d.putLong(SummonerSpecialRunner.K_RION, level.getGameTime());
        d.putInt(SummonerSpecialRunner.K_RION_DONE, 0);
        if (d.contains(SummonerPower.K_RANK)) d.putInt(SummonerPower.K_RANK, 8);   // God S numbers
        setBase(b, Attributes.SCALE, 2.0);
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 spot = owner.position().add(fwd.scale(5.0));
        b.moveTo(spot.x, owner.getY() + 1.0, spot.z, owner.getYRot() + 180.0F, 0.0F);
        if (!level.noCollision(b)) b.moveTo(owner.getX(), owner.getY() + 1.0, owner.getZ(), owner.getYRot(), 0.0F);
        if (!level.addFreshEntity(b)) return null;
        track(owner, b);
        SkillFx.ring(level, b.position(), 8.0, 0xFFE860);
        return b;
    }

    /** The grimoire's Summon click: {@code n} followers of the creature in a fan in front of the owner, as card followers (they take card slots like any card). Returns how many appeared. */
    static int call(ServerPlayer owner, SummonSpecies sp, Tier tier, int n) {
        ServerLevel level = owner.serverLevel();
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        int made = 0;
        for (int i = 0; i < n; i++) {
            Mob mob = create(owner, SummonerPower.cardOf(sp), tier, 0, sp);
            if (mob == null) continue;
            double spread = n == 1 ? 0.0 : (i - (n - 1) / 2.0) * 0.55, cos = Math.cos(spread), sin = Math.sin(spread);
            Vec3 dir = new Vec3(fwd.x * cos - fwd.z * sin, 0, fwd.x * sin + fwd.z * cos);
            Vec3 spot = owner.position().add(dir.scale(2.4));
            double y = owner.getY() + (sp.flying ? 1.0 : 0.0);
            mob.moveTo(spot.x, y, spot.z, owner.getYRot() + 180.0F, 0.0F);
            if (!level.noCollision(mob)) mob.moveTo(owner.getX(), y, owner.getZ(), owner.getYRot(), 0.0F);
            String nick = GrimoireServer.nickOf(owner, sp.id);
            if (!nick.isEmpty() && NUConfig.summonerNames()) { mob.setCustomName(Component.literal(nick)); mob.setCustomNameVisible(true); }   // the card's own name, over the head
            if (com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(sp.id) >= com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.FUSIONS_FROM) {   // a named fusion: 1.6 times as strong
                mob.getPersistentData().putDouble(SummonerMoveRunner.K_POWER, 1.6);
                setBase(mob, Attributes.MAX_HEALTH, Math.min(1024.0, mob.getMaxHealth() * 1.6));
                mob.setHealth(mob.getMaxHealth());
            }
            int stars = SummonerPassives.stars(owner, sp.id);
            if (stars > 0 && mob.getCustomName() != null) mob.setCustomName(mob.getCustomName().copy().append(" " + "\u2605".repeat(stars)));   // Veteran Cards: a small mark in the name
            int plus = Math.max(0, Math.min(6, owner.getPersistentData().getCompound(GrimoireServer.K_PLUS).getInt(sp.id)));
            if (plus > 0) boostBoth(mob, STR_HP, STR_ATK, SummonerRules.strengthenBonus(plus));   // the card's own Strengthening level
            if (level.addFreshEntity(mob)) { made++; track(owner, mob); SkillFx.burst(level, mob.position().add(0, mob.getBbHeight() * 0.5, 0), false, 6, 0.4); }
        }
        return made;
    }

    /** Per-card Strengthening: every follower of this creature in the field gets the bonus of the card's new level (it stays while the follower lives). */
    static int strengthenSpecies(ServerPlayer owner, SummonSpecies sp, int level) {
        int n = 0;
        for (Mob m : owned(owner)) {
            if (m instanceof SummonBeast b && b.species() == sp && !SummonerPower.isGuest(m)) { boostBoth(m, STR_HP, STR_ATK, SummonerRules.strengthenBonus(level)); n++; }
        }
        return n;
    }

    /**
     * Young of a follower (Alipon's eggs, Twinfang's second wolf, Vespergriff's young, Rook's pawns): {@code n} of the same creature, smaller, {@code power} times as strong, outside the card cap, for {@code ticks};
     * never more than eight young per owner and never above summonerMaxActive. Returns how many appeared.
     */
    static int young(ServerPlayer owner, Mob parent, boolean pawns, int n, double power, int ticks) {
        if (!(parent instanceof SummonBeast pb)) return 0;
        ServerLevel level = owner.serverLevel();
        int young = 0, total = 0;
        for (Mob m : owned(owner)) { total++; if (m.getPersistentData().getBoolean(SummonerSpecialRunner.K_YOUNG)) young++; }
        if (parent.getPersistentData().getBoolean(SummonerSpecialRunner.K_YOUNG)) return 0;   // a young one never makes young
        int room = Math.min(Math.min(n, 8 - young), NUConfig.summonerMaxActive() - total);
        Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, parent.getPersistentData().getInt(SummonerPower.K_TIER)))];
        int made = 0;
        for (int i = 0; i < room; i++) {
            Mob y = create(owner, SummonerPower.cardOf(pb.species()), tier, 0, pb.species());
            if (y == null) break;
            var d = y.getPersistentData();
            d.putLong(UNTIL, level.getGameTime() + Math.max(100, ticks));
            d.putBoolean(SummonerPower.K_GUEST, true);
            d.putBoolean(SummonerSpecialRunner.K_YOUNG, true);
            d.putBoolean(SummonerSpecialRunner.K_CLONE, true);
            d.putDouble(SummonerMoveRunner.K_POWER, Math.max(0.1, Math.min(1.0, power)));
            if (pawns) d.putBoolean(SummonerMoveRunner.K_PAWN, true);
            setBase(y, Attributes.SCALE, pawns ? 0.4 : power < 0.8 ? Math.max(0.4, power) : 1.0);
            setBase(y, Attributes.MAX_HEALTH, Math.max(1.0, y.getMaxHealth() * Math.max(0.1, power)));
            y.setHealth(y.getMaxHealth());
            double ang = Math.PI * 2.0 * i / Math.max(1, room);
            y.moveTo(parent.getX() + Math.cos(ang) * 2.0, parent.getY(), parent.getZ() + Math.sin(ang) * 2.0, parent.getYRot(), 0.0F);
            if (!level.noCollision(y)) y.moveTo(parent.getX(), parent.getY(), parent.getZ(), parent.getYRot(), 0.0F);
            if (level.addFreshEntity(y)) { track(owner, y); made++; }
        }
        return made;
    }

    /** Followers that take a card slot (a cast's guest does not). */
    static List<Mob> cards(ServerPlayer player) {
        List<Mob> all = owned(player);
        all.removeIf(SummonerPower::isGuest);
        return all;
    }

    private static void setBase(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, double value) {
        AttributeInstance inst = mob.getAttribute(attr);
        if (inst != null) inst.setBaseValue(value);
    }

    /** Canon names (docs/summoner_rework.md): a Beast Card is "Beast H" (a letter further per Synthesis), a Stone Card is Wally (Stone E), then Stone D, Steely (C), Mira (B); null = keep the old name. */
    static net.minecraft.network.chat.MutableComponent canonLabel(Card card, int rank) {
        if (!NUConfig.summonerCanon()) return null;
        return switch (card) {
            case BEAST -> Component.literal(SummonerRules.cardLabel(SummonerRules.Family.BEAST, rank, false));
            case STONE -> Component.literal(SummonerRules.cardLabel(SummonerRules.Family.STONE, rank, true));
            default -> null;
        };
    }

    static net.minecraft.network.chat.MutableComponent name(Card card) {
        return switch (card) {
            case BEAST -> SkillMsg.t("summoner.name.beast", "Beast Card");
            case STONE -> SkillMsg.t("summoner.name.stone", "Stone Card");
            case LEGION -> SkillMsg.t("summoner.name.legion", "Legion Card");
            case WRAITH -> SkillMsg.t("summoner.name.wraith", "Wraith Card");
        };
    }

    private static ChatFormatting color(Card card) {
        return switch (card) {
            case BEAST -> ChatFormatting.GOLD;
            case STONE -> ChatFormatting.GRAY;
            case LEGION -> ChatFormatting.RED;
            case WRAITH -> ChatFormatting.LIGHT_PURPLE;
        };
    }

    /** Adds {@code count} creatures of the card around the player; returns how many really appeared. */
    static int spawn(ServerPlayer owner, Card card, Tier tier, int count) {
        ServerLevel level = owner.serverLevel();
        int made = 0;
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        Vec3 fwd = flat.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        for (int i = 0; i < count; i++) {
            Mob mob = create(owner, card, tier);
            if (mob == null) continue;
            // a fan in front of the caster, 2.2 blocks out
            double spread = count == 1 ? 0.0 : (i - (count - 1) / 2.0) * 0.55;
            double cos = Math.cos(spread), sin = Math.sin(spread);
            Vec3 dir = new Vec3(fwd.x * cos - fwd.z * sin, 0, fwd.x * sin + fwd.z * cos);
            Vec3 spot = owner.position().add(dir.scale(2.2));
            mob.moveTo(spot.x, owner.getY(), spot.z, owner.getYRot() + 180.0F, 0.0F);
            if (!level.noCollision(mob)) mob.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), 0.0F);
            if (level.addFreshEntity(mob)) {
                made++;
                track(owner, mob);
                SkillFx.burst(level, mob.position().add(0, mob.getBbHeight() * 0.5, 0), card == Card.WRAITH, 8, 0.4);
            }
        }
        return made;
    }

    /** Strengthening: every summon of the owner within range gets strength and resistance for a while. At most the cap's worth of creatures. Returns how many. */
    static int strengthen(ServerPlayer owner, Tier tier) {
        int ticks = SummonerRules.strengthenSeconds(tier) * 20, amp = SummonerRules.strengthenAmplifier(tier), n = 0;
        double range2 = SummonerRules.STRENGTHEN_RANGE * SummonerRules.STRENGTHEN_RANGE;
        for (Mob m : owned(owner)) {
            if (m.level() != owner.level() || m.distanceToSqr(owner) > range2) continue;
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, ticks, amp, true, true));
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, ticks, amp, true, true));
            SkillFx.burst(owner.serverLevel(), m.position().add(0, m.getBbHeight() * 0.5, 0), false, 4, 0.3);
            n++;
        }
        return n;
    }

    // ---------------------------------------------------------------- canon: Strengthening that stays, and the command tiers
    private static void boost(Mob m, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, net.minecraft.resources.ResourceLocation id, double share) {
        AttributeInstance inst = m.getAttribute(attr);
        if (inst == null) return;
        if (share <= 0) inst.removeModifier(id);
        else inst.addOrReplacePermanentModifier(new AttributeModifier(id, share, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void boostBoth(Mob m, net.minecraft.resources.ResourceLocation hp, net.minecraft.resources.ResourceLocation atk, double share) {
        float before = m.getMaxHealth();
        boost(m, Attributes.MAX_HEALTH, hp, share);
        boost(m, Attributes.ATTACK_DAMAGE, atk, share);
        float grown = m.getMaxHealth() - before;
        if (grown > 0) m.heal(grown);
    }

    /** Canon Strengthening: two stats of every summon within range grow for as long as the summon lives (a Synthesis makes a new, plain one, as in the wiki). At most the cap's worth. */
    static int strengthenCanon(ServerPlayer owner, int level) {
        double share = SummonerRules.strengthenBonus(level), range2 = SummonerRules.STRENGTHEN_RANGE * SummonerRules.STRENGTHEN_RANGE;
        int n = 0;
        for (Mob m : owned(owner)) {
            if (m.level() != owner.level() || m.distanceToSqr(owner) > range2) continue;
            boostBoth(m, STR_HP, STR_ATK, share);
            SkillFx.burst(owner.serverLevel(), m.position().add(0, m.getBbHeight() * 0.5, 0), false, 4, 0.3);
            n++;
        }
        return n;
    }

    static int commandOf(Mob m) { return Math.max(0, Math.min(SummonerRules.CMD_KING, m.getPersistentData().getInt(COMMAND))); }

    static void setCommand(Mob m, int cmd) {
        m.getPersistentData().putInt(COMMAND, cmd);
        boostBoth(m, CMD_HP, CMD_ATK, SummonerRules.commandBonus(cmd));
    }

    /** The highest command tier among the owner's summons (it shortens the wait of Awakening). */
    static int topCommand(ServerPlayer owner) {
        int top = 0;
        for (Mob m : owned(owner)) top = Math.max(top, commandOf(m));
        return top;
    }

    /**
     * Deputize on one summon: the next tier ({@link SummonerRules#nextCommand}); a new General turns the other summons of its card within range that have no tier into
     * Soldiers (the wiki's General does it for its kind). Returns the new tier, or -1 when refused.
     */
    static int deputize(ServerPlayer owner, Mob target, boolean kingnification) {
        int card = target.getPersistentData().getInt(CARD), generals = 0, kings = 0;
        List<Mob> kin = new ArrayList<>();
        for (Mob m : owned(owner)) {
            if (m.getPersistentData().getInt(CARD) != card) continue;
            kin.add(m);
            if (m != target) {
                int c = commandOf(m);
                if (c == SummonerRules.CMD_GENERAL) generals++;
                else if (c == SummonerRules.CMD_KING) kings++;
            }
        }
        int next = SummonerRules.nextCommand(commandOf(target), generals, kings, kingnification);
        if (next < 0) return -1;
        setCommand(target, next);
        if (next == SummonerRules.CMD_GENERAL || next == SummonerRules.CMD_KING) {
            double range2 = SummonerRules.STRENGTHEN_RANGE * SummonerRules.STRENGTHEN_RANGE;
            for (Mob m : kin) {
                if (m != target && commandOf(m) == SummonerRules.CMD_NONE && m.level() == owner.level() && m.distanceToSqr(owner) <= range2) setCommand(m, SummonerRules.CMD_SOLDIER);
            }
        }
        SkillFx.burst(owner.serverLevel(), target.position().add(0, target.getBbHeight() * 0.5, 0), next == SummonerRules.CMD_KING, 10, 0.5);
        return next;
    }

    static int rankOf(Mob m) { return Math.max(0, m.getPersistentData().getInt(RANK)); }

    /** Two summons of the same card and rank that Synthesis may combine (oldest first), or an empty list. */
    static List<Mob> pair(ServerPlayer owner, Tier tier) {
        java.util.Map<Integer, List<Mob>> groups = new java.util.TreeMap<>();
        for (Mob m : owned(owner)) {
            int rank = rankOf(m);
            if (m.level() != owner.level() || !SummonerRules.canSynthesize(rank, tier) || !m.getPersistentData().contains(CARD) || SummonerPower.isGuest(m)) continue;
            groups.computeIfAbsent(m.getPersistentData().getInt(CARD) * 8 + rank, k -> new ArrayList<>()).add(m);
        }
        for (List<Mob> g : groups.values()) if (g.size() >= 2) return new ArrayList<>(g.subList(0, 2));
        return List.of();
    }

    /** Synthesis: the two creatures go and one of the next rank stands where the first was. Returns it, or null if it could not be made. */
    static Mob merge(ServerPlayer owner, List<Mob> two, Tier tier) {
        if (two.size() != 2) return null;
        Mob a = two.get(0);
        Card[] cards = Card.values();
        int ordinal = a.getPersistentData().getInt(CARD);
        if (ordinal < 0 || ordinal >= cards.length) return null;
        Mob made = create(owner, cards[ordinal], tier, rankOf(a) + 1);
        if (made == null) return null;
        made.moveTo(a.getX(), a.getY(), a.getZ(), a.getYRot(), 0.0F);
        for (Mob m : two) m.discard();
        if (!owner.serverLevel().addFreshEntity(made)) return null;
        track(owner, made);
        SkillFx.burst(owner.serverLevel(), made.position().add(0, made.getBbHeight() * 0.5, 0), true, 10, 0.5);
        return made;
    }

    /** Discards every summon of the owner (Recall, death, logout). Returns how many were removed. */
    static int recall(ServerPlayer owner) {
        int removed = 0;
        for (Mob m : owned(owner)) {
            SkillFx.burst(owner.serverLevel(), m.position().add(0, m.getBbHeight() * 0.5, 0), false, 6, 0.3);
            m.discard();
            removed++;
        }
        return removed;
    }

    // ---------------------------------------------------------------- upkeep (called from the owner's tick, once a second)
    /** Expires, trims and steers the summons near this player. */
    static void tick(ServerPlayer player, MinecraftServer server, int max) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        List<Mob> near = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SCAN),
                m -> m.isAlive() && m.getTags().contains(SummonerSkill.SUMMON_TAG));
        if (near.isEmpty()) return;

        List<Mob> mine = new ArrayList<>();
        for (Mob m : near) {
            var data = m.getPersistentData();
            UUID ownerId = data.hasUUID(SummonerSkill.OWNER_KEY) ? data.getUUID(SummonerSkill.OWNER_KEY) : null;
            ServerPlayer owner = ownerId == null ? null : server.getPlayerList().getPlayer(ownerId);
            boolean ownerOk = owner != null && owner.isAlive();
            if (SummonRules.shouldVanish(now, data.getLong(UNTIL), owner != null, ownerOk)) {
                SkillFx.burst(level, m.position().add(0, m.getBbHeight() * 0.5, 0), true, 6, 0.3);
                m.discard();
                continue;
            }
            if (ownerId.equals(player.getUUID())) mine.add(m);
        }
        if (mine.isEmpty()) return;

        mine.sort(Comparator.comparingInt(Mob::getId));
        SummonerSkill.reflect(player, mine);
        List<Mob> core = new ArrayList<>(mine);
        core.removeIf(SummonerPower::isGuest);                                                                    // 6.76.0: a cast's guest takes no card slot
        for (int i = 0, drop = SummonRules.excess(core.size(), max); i < drop; i++) { Mob gone = core.remove(0); mine.remove(gone); gone.discard(); }   // oldest first
        if (NUConfig.summonerRealFighters()) for (int extra = mine.size() - NUConfig.summonerMaxActive(); extra > 0; extra--) mine.remove(0).discard();   // 6.76.0: the server's limit of followers out at once

        // summons pick fights with monsters on their own, never with players (a PvP server must not see wolves hunting strangers);
        // they still defend their owner against a player through the ordinary tamed-animal AI
        double engage = NUConfig.summonerRealFighters() ? com.newuniverse.nusmp.skill.summon.grimoire.GrimoireRules.engageRange(player.getPersistentData().getInt(GrimoireServer.K_ORDER)) : SummonRules.ENGAGE_RANGE;   // 6.76.0: the grimoire's order (Follow 16, Attack 28, Guard 8, Scout 16)
        List<LivingEntity> foes = new ArrayList<>(SkillTargets.foes(player, player.position(), engage));
        foes.removeIf(f -> f instanceof net.minecraft.world.entity.player.Player);
        for (Mob m : mine) steer(m, player, foes);
    }

    static final String SUPPORT = "nusmp_support", NEXT_ITEM = "nusmp_support_next";

    /** Grass-type creatures of the grimoire (the pack's plant cards). */
    static boolean isGrassSpecies(SummonSpecies s) {
        int i = com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(s.id);
        return i >= 0 && com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.TYPE[i] == 3;
    }

    /** The item a plant creature makes: herbs heal, fruit restores magicules, the leaf cleanses, the seed gives strength and speed. */
    private static net.minecraft.world.item.Item itemOf(String id) {
        return switch (id) {
            case "kinton", "appo", "tater" -> com.newuniverse.nusmp.item.NUItems.MANA_FRUIT.get();
            case "mapo" -> com.newuniverse.nusmp.item.NUItems.CLEANSING_LEAF.get();
            case "pectan", "solarin" -> com.newuniverse.nusmp.item.NUItems.VIGOR_SEED.get();
            default -> com.newuniverse.nusmp.item.NUItems.VERDANT_HERB.get();
        };
    }

    /**
     * A plant creature (owner: smaller, never attacks, stays behind the owner and makes the magic items of the anime): no target, a spot two blocks behind the owner, and once every 60 s (shorter for a higher rank)
     * one item (two from Rank B up) into the owner's inventory, never when the owner already carries 8 of it. Worst case: one item per plant creature per 10 to 60 s, at most 16 creatures.
     */
    private static void support(Mob m, ServerPlayer owner) {
        m.setTarget(null);
        m.setAggressive(false);
        net.minecraft.world.phys.Vec3 look = owner.getViewVector(1.0F), flat = new net.minecraft.world.phys.Vec3(look.x, 0, look.z);
        net.minecraft.world.phys.Vec3 spot = flat.lengthSqr() < 1.0e-4 ? owner.position() : owner.position().subtract(flat.normalize().scale(2.2));
        double dist = Math.sqrt(m.distanceToSqr(owner));
        if (dist > 16.0) m.teleportTo(spot.x, owner.getY(), spot.z);
        else if (m.position().distanceToSqr(spot) > 2.25) m.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.1);
        long now = m.level().getGameTime();
        var data = m.getPersistentData();
        if (now < data.getLong(NEXT_ITEM) || !(m instanceof SummonBeast b)) return;
        int idx = com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(b.species().id);
        int rank = idx < 0 ? 0 : com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.RANK[idx];
        data.putLong(NEXT_ITEM, now + Math.max(200L, 1200L - 80L * rank));
        var item = itemOf(b.species().id);
        int held = 0;
        for (var st : owner.getInventory().items) if (st.is(item)) held += st.getCount();
        if (held >= 8) return;
        var stack = new net.minecraft.world.item.ItemStack(item, rank >= 6 ? 2 : 1);
        if (!owner.getInventory().add(stack)) owner.drop(stack, false);
        owner.displayClientMessage(Component.literal(m.getDisplayName().getString() + " made " + stack.getHoverName().getString() + "."), true);
    }

    private static void steer(Mob m, ServerPlayer owner, List<LivingEntity> foes) {
        if (m.getPersistentData().getBoolean(SUPPORT)) { try { support(m, owner); } catch (RuntimeException ignored) { } return; }
        try {
            LivingEntity target = m.getTarget();
            if (target != null && (!target.isAlive() || target == owner || SkillTargets.isOwnedBy(target, owner.getUUID())
                    || !SkillTargets.isAimable(owner, target))) {
                m.setTarget(null);
                target = null;
            }
            if (target == null && !foes.isEmpty()) {
                LivingEntity best = null;
                double bestD = Double.MAX_VALUE;
                for (LivingEntity f : foes) {
                    double d = f.distanceToSqr(m);
                    if (d < bestD) { bestD = d; best = f; }
                }
                m.setTarget(best);
                target = best;
            }
            double dist = Math.sqrt(m.distanceToSqr(owner));
            int leash = SummonRules.leashAction(dist);
            if (leash == 2) {
                m.teleportTo(owner.getX() + (m.getRandom().nextDouble() - 0.5) * 3, owner.getY(), owner.getZ() + (m.getRandom().nextDouble() - 0.5) * 3);
                m.getNavigation().stop();
            } else if (leash == 1 && target == null) {
                m.getNavigation().moveTo(owner, 1.2);
            }
        } catch (RuntimeException ignored) {
            // a creature of an unexpected shape keeps its own mind
        }
    }

    static Component countMessage(int removed) {
        return SkillMsg.t("summoner.recalled", "Recalled %s summon(s).", removed).withStyle(ChatFormatting.AQUA);
    }

    /** Owner's rule: a plant creature stands between 0.65 and 0.9 block, whatever its rank: easy to see, never a monster's size. Heights are the models' own. */
    static double plantScale(SummonSpecies s) {
        double h = switch (s.id) {
            case "appo" -> 0.88; case "kinton" -> 0.69; case "mametaro" -> 1.15; case "tater" -> 1.51; case "mapo" -> 2.16; case "peachy" -> 2.32; case "solarin" -> 2.52; case "pectan" -> 2.39;
            default -> 1.3;
        };
        return Math.max(0.65, Math.min(0.9, h * 0.6)) / h;
    }
}

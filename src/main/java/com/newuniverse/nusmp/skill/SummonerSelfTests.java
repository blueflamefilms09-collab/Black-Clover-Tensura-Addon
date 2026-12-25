package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.rules.Tier;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/**
 * Why: the Summoner rework (docs/summoner_rework.md) folds Hawk Eye and Spirit Card into the Summoner, adds modes and a login-free migration, and renames the
 * Ultimate; nobody can watch that in a game here, so the CI server smoke test checks it: key {@code summoner.rules} (the live SERVER settings are inside their
 * clamps, the unlock order and the rank ceiling hold) and {@code summoner.skills} (the Summoner and the Summoner of Beginnings are registered with their ids, the
 * old mode numbers kept, the mode lists, the old Hawk Eye / Spirit Card ids still registered, the evolution path kept, the Ultimate's new name). Registry reads and a
 * stand-in instance that never belongs to a player: no world, no tick work.
 */
public final class SummonerSelfTests {
    private SummonerSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("summoner.rules", s -> rules());
        SelfTests.register("summoner.skills", SummonerSelfTests::skills);
        SelfTests.register("summoner.canon", s -> canon());
        SelfTests.register("summoner.power", s -> power());                                     // 6.76.0: the pack's power numbers on the followers (docs/owner/summoner_pack)
        SelfTests.register("summoner.miren", SummonerSelfTests::miren);                          // Miren, the Cardless: entity, rosters, moves, advancements, setting
        SelfTests.register("summoner.calm", SummonerSelfTests::calm);                            // 7.31.1: a reloaded follower is not driven insane by Tensura
        SelfTests.register("summoner.creatures", SummonerSelfTests::creatures);                  // 4.106.0: the Hell Mode creatures (docs/summoner_creatures.md)
    }

    private static Result rules() {
        double pct = NUConfig.summonerMasteryPercent();
        if (pct < 0.0 || pct > 5.0) return Result.fail("summonerMasteryPercent out of its clamp: " + pct);
        double prev = -1;
        for (int mode : new int[]{SummonerRules.BIRD, SummonerRules.STRENGTHEN, SummonerRules.SYNTHESIS, SummonerRules.SPIRIT}) {
            double at = SummonerRules.unlockAt(mode);
            if (at <= prev || at >= SummonerRules.REFLECT_AT) return Result.fail("the unlock order is broken at mode " + mode);
            prev = at;
        }
        if (SummonerRules.unlocked(SummonerRules.SPIRIT, 0.0, false, false)) return Result.fail("the Spirit Card is open at no mastery");
        if (!SummonerRules.unlocked(SummonerRules.SPIRIT, 0.0, true, false) || !SummonerRules.unlocked(SummonerRules.BIRD, 0.0, false, true)) return Result.fail("the Ultimate or a carried-over holder is locked out");
        if (SummonerRules.maxRank(Tier.ULTIMATE) <= SummonerRules.maxRank(Tier.BASE)) return Result.fail("the Ultimate's synthesis ceiling is not higher");
        if (SummonerRules.canSynthesize(SummonerRules.maxRank(Tier.BASE), Tier.BASE)) return Result.fail("synthesis passes its rank ceiling");
        double gain = SummonerRules.castGain(10_000, 1, pct, true);
        if (gain < 1.0 || gain > 10_000 * 0.05 + 1e-9) return Result.fail("a cast's mastery gain is out of bounds: " + gain);
        return Result.ok("rework=" + NUConfig.summonerRework() + ", masteryPercent=" + pct);
    }

    /** The canon pass (docs/summoner_rework.md): the type table follows the wiki's levels and ranks, the named summons sit on their ranks, the command ratios and limits hold. */
    private static Result canon() {
        int prevLevel = 0;
        for (SummonerRules.Family f : SummonerRules.Family.values()) {
            if (f.level < prevLevel) return Result.fail("the summon types are not in unlock order at " + f);
            prevLevel = f.level;
            if (f.firstRank() < 0 || f.firstRank() >= SummonerRules.RANKS.length()) return Result.fail("a type's first rank is off the rank list: " + f);
        }
        if (SummonerRules.rankLetter(SummonerRules.Family.STONE.firstRank()) != 'E' || SummonerRules.rankLetter(SummonerRules.Family.SPIRIT.firstRank()) != 'C'
                || SummonerRules.rankLetter(SummonerRules.Family.DRAGON.firstRank()) != 'B') return Result.fail("Stone must start at rank E, Spirit at C, Dragon at B");
        if (!"Wally".equals(SummonerRules.cardLabel(SummonerRules.Family.STONE, 0, true)) || !"Beast H".equals(SummonerRules.cardLabel(SummonerRules.Family.BEAST, 0, false))) return Result.fail("a card label is wrong");
        for (int mode = 0; mode < SummonerRules.MODES_CANON; mode++) {
            if (SummonerRules.canonLevel(mode) < 1 || SummonerRules.canonLevel(mode) > SummonerRules.MAX_LEVEL) return Result.fail("mode " + mode + " needs a Summoning level outside 1.." + SummonerRules.MAX_LEVEL);
        }
        if (SummonerRules.unlockedCanon(SummonerRules.DEPUTIZE, 0.5, false, false) || !SummonerRules.unlockedCanon(SummonerRules.DEPUTIZE, 1.0, false, false)) return Result.fail("Deputize opens at the wrong mastery");
        if (SummonerRules.commandBonus(SummonerRules.CMD_GENERAL) != 2 * SummonerRules.commandBonus(SummonerRules.CMD_SOLDIER)
                || SummonerRules.commandBonus(SummonerRules.CMD_KING) != 4 * SummonerRules.commandBonus(SummonerRules.CMD_SOLDIER)) return Result.fail("the command tiers are not 1 : 2 : 4");
        if (SummonerRules.nextCommand(SummonerRules.CMD_NONE, SummonerRules.MAX_GENERALS, 0, true) != -1) return Result.fail("a fourth General was allowed");
        if (SummonerRules.awakeningCooldown(SummonerRules.CMD_KING) >= SummonerRules.awakeningCooldown(SummonerRules.CMD_GENERAL)) return Result.fail("a King must wake faster than a General");
        return Result.ok("canon=" + NUConfig.summonerCanon() + ", modes " + SummonerRules.MODES_CANON);
    }

    /** 4.106.0: the creature type is registered, every species has its model files in the jar, a creature takes its species' box, and a performer is harmless, invulnerable and short-lived. */
    /** 6.76.0: the settings are inside their clamps and the pure fight rules hold (swarm share, the 40 % budget, health plan, the table is bounded). */
    private static Result power() {
        double army = NUConfig.summonerArmyPower();
        if (army < 0.0 || army > 5.0) return Result.fail("summonerArmyPower out of its clamp: " + army);
        int active = NUConfig.summonerMaxActive();
        if (active < 1 || active > 64) return Result.fail("summonerMaxActive out of its clamp: " + active);
        var swarm = new com.newuniverse.nusmp.skill.rules.SummonerFightRules.Swarm();
        java.util.UUID t = java.util.UUID.randomUUID();
        for (int i = 0; i < 6; i++) if (swarm.share(t, 100, Tier.BASE) != 1.0) return Result.fail("the first six followers must hit in full");
        if (swarm.share(t, 100, Tier.BASE) >= 1.0) return Result.fail("the seventh follower must hit for a share");
        if (swarm.share(t, 100 + com.newuniverse.nusmp.skill.rules.SummonerFightRules.WINDOW_TICKS, Tier.BASE) != 1.0) return Result.fail("a new window must start in full");
        if (swarm.take(t, 500, 100, 30) > 30.0 + 1e-9) return Result.fail("the army budget was passed");
        for (int i = 0; i < 2000; i++) swarm.share(java.util.UUID.randomUUID(), 1000, Tier.BASE);
        if (swarm.size() > com.newuniverse.nusmp.skill.rules.SummonerFightRules.Swarm.MAX_ENTRIES) return Result.fail("the swarm table grew past its bound: " + swarm.size());
        var plan = com.newuniverse.nusmp.skill.rules.SummonerFightRules.healthPlan(8, 3, 12.0, 100);
        if (plan.attribute() > 1024.0 || plan.reduction() < 0.0 || plan.reduction() > 0.8) return Result.fail("the health plan left its bounds");
        if (com.newuniverse.nusmp.skill.rules.SummonerFightRules.pierceScale(0.5, 1.0) != 2.0 || com.newuniverse.nusmp.skill.rules.SummonerPowerRules.spiritMax(4) != 5000) return Result.fail("the God step numbers are off");
        for (var art : com.newuniverse.nusmp.skill.rules.SummonerArtRules.Art.values())
            if (com.newuniverse.nusmp.skill.rules.SummonerPowerRules.spiritMax(art.requiredStep()) < art.cost) return Result.fail("the bar of step " + art.requiredStep() + " cannot hold " + art.id);
        for (var st : com.newuniverse.nusmp.skill.rules.SummonerBlessingRules.Stat.values())
            if (com.newuniverse.nusmp.skill.rules.SummonerBlessingRules.bonus(st, 1.0e9) > st.cap + 1.0e-9) return Result.fail("a blessing passed its top value: " + st);
        for (var sp : com.newuniverse.nusmp.skill.rules.SummonSpecies.values())
            if (com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(sp.id) < 0) return Result.fail("the grimoire catalogue lacks the creature " + sp.id);
        if (com.newuniverse.nusmp.skill.summon.grimoire.GrimoireRules.fuseResult("denka", "mousey") < 0) return Result.fail("the grimoire fuse table is broken");
        try (var in = SummonerSelfTests.class.getResourceAsStream("/data/anime_multiverse/summoner/follower_magic.json")) {
            if (in == null) return Result.fail("follower_magic.json is missing");
            var all = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            if (all.size() < 50) return Result.fail("follower_magic.json has only " + all.size() + " followers");
            for (String id : all.keySet()) if (com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(id) < 0 && !id.equals("teddy")) return Result.fail("follower_magic.json names an unknown card: " + id);
        } catch (java.io.IOException e) { return Result.fail("follower_magic.json cannot be read: " + e.getMessage()); }
        if (!(com.newuniverse.nusmp.skill.summon.hell.HellRules.growth(1) < com.newuniverse.nusmp.skill.summon.hell.HellRules.growth(100) && com.newuniverse.nusmp.skill.summon.hell.HellRules.power(1) < com.newuniverse.nusmp.skill.summon.hell.HellRules.power(100))) return Result.fail("Hell Mode does not rise");
        int newOnes = 0;
        for (var sp : com.newuniverse.nusmp.skill.rules.SummonSpecies.values()) {
            var pr = com.newuniverse.nusmp.skill.rules.SummonerMoves.of(sp);
            if (pr == null) continue;
            newOnes++;
            for (var st : pr.special()) if (!com.newuniverse.nusmp.skill.rules.SummonerMoves.bounded(st)) return Result.fail("a special step of " + sp.id + " is out of bounds");
            for (var st : pr.awakened()) if (!com.newuniverse.nusmp.skill.rules.SummonerMoves.bounded(st)) return Result.fail("an awakened step of " + sp.id + " is out of bounds");
        }
        if (newOnes != 91) return Result.fail("expected 91 followers on the move table, found " + newOnes);
        int moves = 0;
        for (var sp : com.newuniverse.nusmp.skill.rules.SummonSpecies.values()) {
            var mv = com.newuniverse.nusmp.skill.rules.SummonerSpecials.of(sp);
            if (mv == null) continue;
            moves++;
            if (mv.cooldown() < 100 || mv.range() > 32.0 || mv.mult() > 5.0) return Result.fail("the special of " + sp.id + " is out of its bounds");
        }
        int awakened = 0;
        for (var sp : com.newuniverse.nusmp.skill.rules.SummonSpecies.values()) if (com.newuniverse.nusmp.skill.rules.SummonerSpecials.awakenedOf(sp) != null) awakened++;
        if (awakened != moves) return Result.fail("awakened moves " + awakened + " do not match special moves " + moves);
        if (moves != 12) return Result.fail("expected 12 special moves, found " + moves);
        return Result.ok("specials=" + NUConfig.summonerSpecials() + ", moves=" + moves + ", realFighters=" + NUConfig.summonerRealFighters() + ", armyPower=" + army + ", maxActive=" + active);
    }

    /** Miren, the Cardless (pack file 4): her entity is registered and can be made with her numbers, every card she plays is a real creature with its files, her moves obey the fairness limits, the advancements exist. */
    private static Result miren(MinecraftServer server) {
        var type = com.newuniverse.nusmp.skill.summon.MirenEntities.MIREN;
        if (!type.isBound()) return Result.fail("anime_multiverse:miren is not registered");
        for (String f : new String[]{"geo/entity/summon_miren_new.geo.json", "animations/entity/summon_miren_new.animation.json", "textures/entity/summon_miren_new.png", "textures/entity/summon_miren_new_glowmask.png"})
            if (SummonerSelfTests.class.getResource("/assets/anime_multiverse/" + f) == null) return Result.fail("missing asset " + f);
        var level = server.overworld();
        var m = type.get().create(level);
        if (m == null) return Result.fail("Miren could not be made");
        if (m.busy() || m.challenger() != null) return Result.fail("a new Miren must not be in a fight");
        if (m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) == null) return Result.fail("Miren has no health attribute");
        if (m.hurt(level.damageSources().generic(), 5f)) return Result.fail("a wandering Miren was hurt");
        for (int t = 1; t <= com.newuniverse.nusmp.skill.rules.MirenRules.TRIALS; t++) {
            var roster = com.newuniverse.nusmp.skill.rules.MirenRules.roster(t);
            if (roster.length < 5) return Result.fail("trial " + t + " has only " + roster.length + " cards");
            for (var c : roster) {
                var sp = com.newuniverse.nusmp.skill.rules.SummonSpecies.byId(c.species());
                if (sp == null) return Result.fail("trial " + t + " names an unknown creature " + c.species());
                if (SummonerSelfTests.class.getResource("/assets/anime_multiverse/geo/entity/summon_" + sp.id + "_new.geo.json") == null) return Result.fail("no model for " + sp.id);
            }
            if (com.newuniverse.nusmp.skill.rules.MirenRules.field(t) > com.newuniverse.nusmp.skill.rules.MirenRules.MAX_FOES) return Result.fail("trial " + t + " fields too many creatures at once");
        }
        for (int i = 0; i < com.newuniverse.nusmp.skill.rules.MirenRules.MOVES; i++)
            if (!com.newuniverse.nusmp.skill.rules.MirenRules.fair(com.newuniverse.nusmp.skill.rules.MirenRules.move(i))) return Result.fail("card move " + i + " breaks the fairness limits");
        for (String adv : new String[]{"miren_meet", "miren_trial1", "miren_trial2", "miren_trial3", "miren_duel", "miren_skin"})
            if (SummonerSelfTests.class.getResource("/data/anime_multiverse/advancement/followers/" + adv + ".json") == null) return Result.fail("missing advancement " + adv);
        var b = com.newuniverse.nusmp.skill.summon.SummonEntities.BEAST.get().create(level);
        if (b == null) return Result.fail("the creature could not be made");
        b.setSkin(3);
        if (b.skin() != 3) return Result.fail("the card skin did not stick");
        return Result.ok("miren=" + NUConfig.summonerMiren() + ", wander=" + NUConfig.summonerMirenWander() + ", skins=" + com.newuniverse.nusmp.skill.rules.MirenRules.skinCount());
    }

    /** 7.31.1: a follower that got its owner's EP share and is saved and loaded again keeps its aura under its maximum, and soul damage without an attacker does nothing. */
    private static Result calm(MinecraftServer server) {
        var level = server.overworld();
        var type = com.newuniverse.nusmp.skill.summon.SummonEntities.BEAST.get();
        var owner = type.create(level); var first = type.create(level); var again = type.create(level);
        if (owner == null || first == null || again == null) return Result.fail("the creature could not be made");
        var at = level.getSharedSpawnPos();
        try {
            io.github.manasmods.tensura.util.EnergyHelper.setMaxAura(owner, 1_000_000); io.github.manasmods.tensura.util.EnergyHelper.setMaxMagicule(owner, 1_000_000);
            first.setPos(at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5);
            level.addFreshEntity(first);
            com.newuniverse.nusmp.skill.summon.hell.FollowerMagic.energy(first, owner, 0.25);
            var tag = first.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            first.discard();
            again.load(tag); again.setUUID(java.util.UUID.randomUUID());
            level.addFreshEntity(again);
            var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(again);
            double max = io.github.manasmods.tensura.util.EnergyHelper.getMaxAura(again);
            if (ex.getAura() < 1000) return Result.fail("the aura was not saved with the follower: " + ex.getAura());
            if (ex.getAura() > max) return Result.fail("a loaded follower has more aura (" + ex.getAura() + ") than its maximum (" + max + "): Tensura would make it insane");
            double soul = ex.getSpiritualHealth();
            io.github.manasmods.tensura.damage.TensuraDamageHelper.directSpiritualHurt(again, null, 5f);
            if (ex.getSpiritualHealth() < soul) return Result.fail("soul damage without an attacker hurt a follower");
            if (io.github.manasmods.tensura.util.EnergyHelper.getEPGain(again) > 0) return Result.fail("a follower is worth EP: the no_max_ep_plunder tag is missing");
            return Result.ok("aura " + Math.round(ex.getAura()) + " of " + Math.round(max));
        } finally { first.discard(); again.discard(); }
    }

    private static Result creatures(MinecraftServer server) {
        var type = com.newuniverse.nusmp.skill.summon.SummonEntities.BEAST;
        if (!type.isBound()) return Result.fail("anime_multiverse:summon_beast is not registered");
        for (com.newuniverse.nusmp.skill.rules.SummonSpecies sp : com.newuniverse.nusmp.skill.rules.SummonSpecies.values()) {
            for (String f : sp.ordinal() < 12 ? new String[]{"geo/entity/summon_" + sp.id + ".geo.json", "animations/entity/summon_" + sp.id + ".animation.json", "textures/entity/summon_" + sp.id + ".png", "textures/entity/summon_" + sp.id + "_glowmask.png",
                    "geo/entity/summon_" + sp.id + "_new.geo.json", "animations/entity/summon_" + sp.id + "_new.animation.json", "textures/entity/summon_" + sp.id + "_new.png", "textures/entity/summon_" + sp.id + "_new_glowmask.png"}
                    : new String[]{"geo/entity/summon_" + sp.id + "_new.geo.json", "animations/entity/summon_" + sp.id + "_new.animation.json", "textures/entity/summon_" + sp.id + "_new.png", "textures/entity/summon_" + sp.id + "_new_glowmask.png"}) {
                if (SummonerSelfTests.class.getResource("/assets/anime_multiverse/" + f) == null) return Result.fail("missing asset " + f);
            }
        }
        var level = server.overworld();
        var b = type.get().create(level);
        if (b == null) return Result.fail("the creature could not be made");
        b.setSpecies(com.newuniverse.nusmp.skill.rules.SummonSpecies.DRADRA);
        if (b.species() != com.newuniverse.nusmp.skill.rules.SummonSpecies.DRADRA) return Result.fail("the species did not stick");
        if (Math.abs(b.getBbWidth() - com.newuniverse.nusmp.skill.rules.SummonSpecies.DRADRA.width) > 0.01f) return Result.fail("the box did not follow the species: " + b.getBbWidth());
        b.makePerformer(java.util.UUID.randomUUID(), 60);
        if (!b.isPerformer() || !b.isInvulnerable()) return Result.fail("a performer must be invulnerable");
        if (b.hurt(level.damageSources().generic(), 5f)) return Result.fail("a performer was hurt");
        return Result.ok("creatures=" + NUConfig.summonerCreatures() + ", species " + com.newuniverse.nusmp.skill.rules.SummonSpecies.values().length);
    }

    private static Result skills(MinecraftServer server) {
        ManasSkill base = SkillAPI.getSkillRegistry().get(NUSkills.SUMMONER.getId());
        ManasSkill lord = SkillAPI.getSkillRegistry().get(NUSkills.LORD_OF_SUMMONS.getId());
        if (!(base instanceof SummonerSkill b)) return Result.fail("summoner is not registered as a SummonerSkill");
        if (!(lord instanceof LordOfSummonsSkill l)) return Result.fail("lord_of_summons is not registered as a LordOfSummonsSkill");
        if (!"lord_of_summons".equals(NUSkills.LORD_OF_SUMMONS.getId().getPath())) return Result.fail("the Ultimate's registry id changed");
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.HAWK_EYE.getId()) instanceof HawkEyeSkill)) return Result.fail("hawk_eye lost its registration");
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.SPIRIT_CARD.getId()) instanceof SpiritCardSkill)) return Result.fail("spirit_card lost its registration");
        if (!"Summoner of Beginnings".equals(LordOfSummonsSkill.LORD_TEXT.name())) return Result.fail("the Ultimate is not called Summoner of Beginnings");
        if (SummonerSkill.BEAST != 0 || SummonerSkill.STONE != 1 || SummonerSkill.RECALL != 2 || SummonerSkill.LEGION != 3 || SummonerSkill.WRAITH != 4) return Result.fail("an old mode index moved");

        ManasSkillInstance bi = b.createDefaultInstance(), li = l.createDefaultInstance();
        int baseModes = b.getModes(bi), lordModes = l.getModes(li);
        if (NUConfig.summonerGrimoire()) {                                        // the open grimoire replaces the wheel: one entry
            if (baseModes != 1 || lordModes != 1) return Result.fail("with the grimoire on the mode counts are " + baseModes + " / " + lordModes + ", not 1 / 1");
        } else if (NUConfig.summonerRework()) {
            int expect = NUConfig.summonerCanon() ? SummonerRules.MODES_CANON : SummonerRules.MODES;
            if (baseModes != expect || lordModes != expect) return Result.fail("mode counts " + baseModes + " / " + lordModes);
            int m = SummonerSkill.RECALL;
            for (int i = 0; i < baseModes; i++) {
                m = b.nextMode(null, bi, m, false);
                if (m == SummonerSkill.LEGION || m == SummonerSkill.WRAITH || (NUConfig.summonerCanon() && m == SummonerRules.ANGEL)) return Result.fail("the base Summoner lists an Ultimate-only card");
            }
            m = SummonerSkill.RECALL;
            if (l.nextMode(null, li, m, false) != SummonerSkill.LEGION) return Result.fail("the Ultimate does not go from Recall to Legion");
        } else if (baseModes != 3 || lordModes != 5) {
            return Result.fail("with the rework off the mode counts are " + baseModes + " / " + lordModes + ", not 3 / 5");
        }
        for (int mode = 0; mode < (NUConfig.summonerCanon() ? SummonerRules.MODES_CANON : SummonerRules.MODES); mode++) {
            if (b.getModeId(bi, mode).isEmpty() || l.getModeName(li, mode).getString().isEmpty()) return Result.fail("mode " + mode + " has no name");
        }
        return Result.ok("modes " + baseModes + " / " + lordModes);
    }
}

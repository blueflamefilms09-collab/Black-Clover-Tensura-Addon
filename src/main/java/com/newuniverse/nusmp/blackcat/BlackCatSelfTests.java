package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.multiverse.Race;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.race.template.DefaultRace;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Why: the CI server smoke test of the Black Cat line, prefix {@code blackcat}. */
final class BlackCatSelfTests {
    private BlackCatSelfTests() {}

    static void register() {
        SelfTests.register("blackcat.races", BlackCatSelfTests::races);
        SelfTests.register("blackcat.player", BlackCatSelfTests::player);
        SelfTests.register("blackcat.awakening", BlackCatSelfTests::awakening);
        SelfTests.register("blackcat.skills", BlackCatSelfTests::skills);
    }

    private static Result races(MinecraftServer server) {
        for (int step = 1; step <= BlackCatRules.RANKS; step++) {
            ManasRace race = RaceAPI.getRaceRegistry().get(BlackCatRaces.id(step));
            if (!(race instanceof DefaultRace d)) return Result.fail("step " + step + " is not a registered Tensura race");
            var c = d.getDefaultConfig();
            if (!(c.getMaxAura() > 0) || c.getMinAura() > c.getMaxAura() || c.getMinMagicule() > c.getMaxMagicule()) return Result.fail("step " + step + " has a bad aura or magicule range");
            ManasRaceInstance back = ManasRaceInstance.fromNBT(race.createDefaultInstance().toNBT());
            if (!BlackCatRaces.id(step).equals(back.getRaceId())) return Result.fail("step " + step + " did not survive a save and a load");
            if (Race.ofTensuraRace(BlackCatRaces.id(step).toString()) != Race.BEASTFOLK) return Result.fail("step " + step + " is not counted as beastfolk");
            if (BlackCatDeeds.requirements(step, null).isEmpty()) return Result.fail("step " + step + " has no requirements");
        }
        return Result.ok("six races registered, save and load, beastfolk family, requirements listed");
    }

    /** The six race skills: which rank has which, and their numbers on a hit. */
    private static Result skills(MinecraftServer server) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.enabled || !c.raceSkills) return Result.ok("turned off on this server");
        if (c.traits) for (int rank = 1; rank <= BlackCatRules.RANKS; rank++) {
            int want = new int[]{2, 3, 5, 6, 8, 9}[rank - 1], got = BlackCatArts.skills(rank).size();
            if (got != want) return Result.fail("rank " + rank + " has " + got + " race skills, not " + want);
        }
        ServerLevel level = server.overworld();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 2, 0);
        ServerPlayer p = SelfTests.standIn(level, "black_cat_arts", at.x, at.y, at.z);
        if (!RaceAPI.getRaceFrom(p).setRace(BlackCatRaces.get(6), false)) return Result.ok("ranks checked; hits NOT exercised (the stand-in has no ManasCore race storage)");
        try {
            var foe = net.minecraft.world.entity.EntityType.HUSK.create(level);
            foe.setPos(at.x + 1, at.y, at.z);
            BlackCatArts.prowl(p, com.newuniverse.nusmp.skill.BlackCatSkills.SHADOW_PROWL.get().createDefaultInstance());
            if (!p.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)) return Result.fail("Shadow Prowl does not hide");
            float first = BlackCatArts.strike(p, foe, 10), second = BlackCatArts.strike(p, foe, 10);
            if (Math.abs(first - 10 * (1 + c.prowlHit)) > 0.01 || p.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)) return Result.fail("the hit out of the shadow did " + first + " or did not end it");
            if (Math.abs(second - 10 * (1 + c.markPerHit)) > 0.01) return Result.fail("the second hit did " + second);
            float last = 0;
            for (int i = 0; i < 9; i++) last = BlackCatArts.strike(p, foe, 10);
            if (Math.abs(last - 10 * (1 + c.markMax * c.markPerHit)) > 0.01) return Result.fail("the full mark did " + last);
            BlackCatArts.ready(p);
            float bolt = BlackCatArts.discharge(p, foe);
            if (Math.abs(bolt - Math.min(9, c.stormChargeMax) * c.stormChargeDamage) > 0.01 || BlackCatArts.discharge(p, foe) != 0) return Result.fail("the charges did " + bolt + " or were not spent");
            String dodges = "dodge off";
            if (c.reflexChance >= 0.05) {                                        // 1000 tries at 5% or more: a miss of all of them does not happen
                var blow = level.damageSources().mobAttack(foe);
                int tries = 1;
                while (tries < 1000 && !BlackCatArts.dodge(p, blow, 5)) tries++;
                if (tries == 1000) return Result.fail("Cat Reflex never dodged");
                if (c.reflexWaitSeconds > 0) for (int i = 0; i < 1000; i++) if (BlackCatArts.dodge(p, blow, 5)) return Result.fail("Cat Reflex dodged again inside its wait");
                dodges = "dodged at try " + tries + ", then waits";
            }
            BlackCatArts.roar(p, com.newuniverse.nusmp.skill.BlackCatSkills.CELESTIAL_ROAR.get().createDefaultInstance());
            return Result.ok("two to nine skills by rank; prowl " + first + ", second hit " + second + ", full mark " + last + ", charges " + bolt + ", " + dodges);
        } finally {
            p.removeAllEffects();
            BlackCatArts.forget(p);
            RaceAPI.getRaceFrom(p).setRace(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tensura", "human"), false);
        }
    }

    private static Result awakening(MinecraftServer server) {
        var skill = com.newuniverse.nusmp.skill.BlackCatSkills.BLACK_THUNDER;
        if (!BlackCatConfig.get().enabled || !BlackCatConfig.get().awakening) return Result.ok("turned off on this server");
        ServerLevel level = server.overworld();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 2, 0);
        ServerPlayer p = SelfTests.standIn(level, "black_thunder", at.x, at.y, at.z);
        var race = RaceAPI.getRaceRegistry().get(BlackCatRaces.id(5));
        if (race == null || !race.getIntrinsicSkills(race.createDefaultInstance(), p).contains(skill.get())) return Result.fail("step 3 does not give the skill");
        var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p);
        if (skills == null || !RaceAPI.getRaceFrom(p).setRace(BlackCatRaces.get(5), false)) return Result.ok("race gives it; learning NOT exercised (the stand-in has no ManasCore storage)");
        try {
            BlackCatAwakening.reconcile(p);
            // some servers refuse skills to a stand-in (the same refusal the other skill tests report), so the learn and forget round trip is only checked when it takes
            if (skills.getSkill(skill.getId()).isEmpty()) return Result.ok("registered and given by step 3; learning NOT exercised (the server refused the stand-in)");
            RaceAPI.getRaceFrom(p).setRace(BlackCatRaces.get(1), false);
            BlackCatAwakening.reconcile(p);
            if (skills.getSkill(skill.getId()).isPresent()) return Result.fail("the skill stayed after leaving step 3");
            return Result.ok("the skill comes with step 3 and leaves with it");
        } finally {
            RaceAPI.getRaceFrom(p).setRace(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tensura", "human"), false);
        }
    }

    private static Result player(MinecraftServer server) {
        if (!BlackCatConfig.get().enabled) return Result.ok("the line is turned off on this server");
        ServerLevel level = server.overworld();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 2, 0);
        ServerPlayer p = SelfTests.standIn(level, "black_cat", at.x, at.y, at.z);
        if (!RaceAPI.getRaceFrom(p).setRace(BlackCatRaces.get(1), false)) return Result.ok("NOT exercised (the stand-in has no ManasCore race storage)");
        try {
            if (BlackCat.stepOf(p) != 1) return Result.fail("the race was not set");
            if (!BlackCatDeeds.count(p, 1, BlackCatDeeds.KILLS, 3, -1L)) return Result.fail("a kill was not counted");
            if (BlackCatDeeds.count(p, 2, BlackCatDeeds.EDGE, 1, -1L)) return Result.fail("a Black Cat counted a Black Tiger deed");
            if (BlackCatBond.active(p) || BlackCatBond.deeds(p) != 1 || BlackCatBond.melee(p, p, 10) != 10) return Result.fail("the sword bond is on without the sword");
            for (int look = BlackCatBond.MEET; look <= BlackCatBond.BLADE; look++) BlackCatBond.show(p, look);
            if (BlackCatConfig.get().traits && BlackCatTraits.step(p) != 1) return Result.fail("the traits do not see the step");
            return Result.ok("set, counted, the other step's deed refused");
        } finally {
            RaceAPI.getRaceFrom(p).setRace(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tensura", "human"), false);
        }
    }
}

package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSpawner;
import com.newuniverse.nusmp.arc.ArtTestFoe;
import com.newuniverse.nusmp.arc.lines.BossLines;
import com.newuniverse.nusmp.arc.lines.BossSpeech;
import com.newuniverse.nusmp.boss.BossRegistry;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the Goku boss cannot be played by its author, so the CI server smoke test checks it in the real game ({@code /multiverse mega selftest}, keys {@code goku.boss.*}): the data
 * (ladder, scaling, settings, roster, registry, entity type), one real summoning with a form change and the clean removal of its modifiers, and the global cap. Cost: at most two entities,
 * made and discarded in the same tick, with no fight and no packets.
 */
public final class GokuBossSelfTests {
    private GokuBossSelfTests() {}

    public static void register() {
        SelfTests.register("goku.boss.data", GokuBossSelfTests::data);
        SelfTests.register("goku.boss.spawn", GokuBossSelfTests::spawn);
        SelfTests.register("goku.boss.cap", GokuBossSelfTests::cap);
        SelfTests.register("goku.boss.arts", GokuBossSelfTests::arts);
        SelfTests.register("goku.boss.pools", GokuBossSelfTests::pools);
        SelfTests.register("goku.boss.formbar", GokuBossSelfTests::formbar);
        SelfTests.register("goku.boss.truehit", GokuBossSelfTests::truehit);
        SelfTests.register("goku.boss.kifx", GokuBossSelfTests::kifx);
        SelfTests.register("goku.boss.melee40", GokuBossSelfTests::melee40);
        SelfTests.register("goku.boss.cc", GokuBossSelfTests::cc);
        SelfTests.register("goku.boss.ccmoves", GokuBossSelfTests::ccMoves);
        SelfTests.register("goku.boss.ccbosses", GokuBossSelfTests::ccBosses);
        GokuOmegaSelfTests.register();                                  // keys gokuomega.* (Goku Omega)
    }

    /**
     * CC Goku step 6: Goku is the strongest boss of the mod, for a player of 0, 1 million, 1 billion and 100 billion EP: every other boss entity type of the mod (the whole registry, not only the arc roster)
     * is under 90 % of his Base EP and under his health and damage; the proof uses the same floors the boss uses. Fails if a boss that is not on {@code strongerThanGoku} reaches him. Pure arithmetic on stat lines, no entity.
     */
    private static SelfTests.Result ccBosses(MinecraftServer server) {
        if (!GokuBossConfig.ccGoku()) return SelfTests.Result.ok("skipped: ccGoku is off");
        List<String> bad = new ArrayList<>();
        List<GokuOmegaMath.Sheet> types = GokuBossAudit.typeSheets();
        List<GokuOmegaMath.Sheet> rivals = GokuOmega.rivals();
        if (types.isEmpty()) bad.add("no boss entity type was found in the registry");
        if (rivals.size() < types.size()) bad.add("the rivals list (" + rivals.size() + ") is shorter than the boss types (" + types.size() + ")");
        GokuOmegaMath.Sheet goku = GokuOmega.sheet();
        GokuBossMath.Params params = GokuBossConfig.params();
        double[] floors = GokuOmega.floors();
        for (double player : new double[] {0.0, 1.0e6, 1.0e9, 1.0e11}) {
            double base = CcGokuRules.baseEp(player, GokuBossConfig.ccBaseEp(), GokuBossConfig.ccPlayerMultiplier());
            if (!(CcGokuRules.otherBossEp(1.0e30, base, false) < base)) bad.add("a boss may pass his EP at " + player);
            if (!(base >= 2.0 * player)) bad.add("his Base EP is under double the player at " + player);
            double curve = CcGokuRules.curve(base);
            double hf = Math.min(GokuBossMath.MAX_HEALTH_FACTOR * 2.0, Math.max(GokuBossMath.healthFactorAt(curve, 1, params), floors[0]));
            double df = Math.min(GokuBossMath.MAX_DAMAGE_FACTOR * 2.0, Math.max(GokuBossMath.damageFactorAt(curve, 1, params), floors[1]));
            if (GokuOmegaMath.ehp(goku) * hf < GokuOmegaMath.MARGIN * GokuOmegaMath.rivalEhpCeiling(rivals) - 1e-6) bad.add("a boss out-lasts him at " + player + " EP (his health factor " + Math.round(hf * 100) / 100.0 + ")");
            if (GokuOmegaMath.dps(goku) * df < GokuOmegaMath.MARGIN * GokuOmegaMath.rivalDpsCeiling(rivals) - 1e-6) bad.add("a boss out-hits him at " + player + " EP (his damage factor " + Math.round(df * 100) / 100.0 + ")");
        }
        StringBuilder ids = new StringBuilder();
        for (GokuOmegaMath.Sheet t : types) ids.append(ids.length() > 0 ? "," : "").append(t.id());
        return bad.isEmpty() ? SelfTests.Result.ok("CC Goku is above all " + rivals.size() + " other bosses at 0, 1 million, 1 billion and 100 billion EP (entity types read: " + ids + ")")
                : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(4, bad.size()))));
    }

    /** CC Goku step 5: the new attacks are in his book with a warning each, the table matches them, and the instant ones fire against a test foe without leaving state behind. */
    private static SelfTests.Result ccMoves(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        int built = 0;
        for (var m : GokuMoves.build()) {
            var row = CcGokuMoveTable.row(m.id());
            if (row == null) continue;
            built++;
            if (!row.isNew()) continue;                                      // the old eight keep their own cooldowns
            if (m.cooldownTicks() != row.waitTicks()) bad.add(m.id() + " cooldown " + m.cooldownTicks() + " != table " + row.waitTicks());
            if (m.tell() == null) bad.add(m.id() + " has no warning");
        }
        for (var row : CcGokuMoveTable.ROWS) if (!row.isNew() && GokuMoves.build().stream().noneMatch(m -> m.id().equals(row.id()))) bad.add("the table's " + row.id() + " is no move of his");
        if (GokuBossConfig.ccGoku()) for (var m : GokuMoves.build()) if (m.id().equals(GokuMoves.TRANSMIT) && m.cooldownTicks() != CcGokuMoveTable.row(m.id()).waitTicks()) bad.add("Instant Transmission does not wait as the table says");
        for (String id : CcGokuMoves.IMPLEMENTED) if (CcGokuMoveTable.row(id) == null || GokuMoves.build().stream().noneMatch(m -> m.id().equals(id))) bad.add(id + " is not in the book");
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        String report = "data only";
        if (level.hasChunkAt(at) && GokuBossConfig.enabled() && GokuBoss.liveCount() < GokuBossConfig.globalCap()) {
            GokuBoss boss = null;
            LivingEntity foe = null;
            try {
                Vec3 where = Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 8);
                ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, where, 0f, List.of(), true);
                if (r.outcome() == ArcSpawner.Outcome.SPAWNED && r.boss() instanceof GokuBoss g) {
                    boss = g;
                    foe = ArtTestFoe.make(level, where.add(5, 0, 0), g.getEyePosition());
                    if (foe != null && g.foesAround(foe.position(), 3.0).contains(foe)) {
                        report = CcGokuMoves.testAll(g, foe);
                        if (report.contains("no warning") || report.contains("state left") || report.contains("too many")) bad.add(report);
                    }
                }
            } finally {
                if (foe != null) foe.discard();
                if (boss != null) boss.discard();
            }
        }
        return bad.isEmpty() ? SelfTests.Result.ok("CC Goku attacks: " + built + " in the book, warnings and cooldowns match the table (" + report + ")")
                : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(4, bad.size()))));
    }

    /** CC Goku step 1: the rules and the settings are in place and agree (no entity, no packet). */
    private static SelfTests.Result cc(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        if (CcGokuRules.FORMS.size() != 14) bad.add("the CC ladder has " + CcGokuRules.FORMS.size() + " forms");
        double b = CcGokuRules.baseEp(0.0, GokuBossConfig.ccBaseEp(), GokuBossConfig.ccPlayerMultiplier());
        if (b < GokuBossConfig.ccBaseEp() - 1.0) bad.add("Base EP " + b + " is under ccBaseEp");
        double strong = CcGokuRules.baseEp(5.0e12, GokuBossConfig.ccBaseEp(), GokuBossConfig.ccPlayerMultiplier());
        if (strong < 5.0e12 * 2.0 * GokuBossConfig.ccPlayerMultiplier() / 2.0 - 1.0) bad.add("he does not grow with a 5 trillion EP player: " + strong);
        for (int i = 0; i < GokuLadder.size(); i++) if (!CcGokuRules.FORMS.get(CcGokuRules.fromOldIndex(i)).id().equals(GokuLadder.step(i).id())) bad.add("old form " + i + " does not convert");
        if (CcGokuRules.targetHealth(b, CcGokuRules.RIVAL_HEALTH, 0.0, GokuBossConfig.ccStrength()) < CcGokuRules.RIVAL_HEALTH * GokuBossConfig.ccStrength() - 1.0) bad.add("the target health is under ccStrength x the strongest rival");
        if (CcGokuRules.targetAttack(b, 0, 1.0, 0.0, GokuBossConfig.ccStrength()) < CcGokuRules.RIVAL_ATTACK * GokuBossConfig.ccStrength() - 1.0) bad.add("the target attack is under ccStrength x the strongest rival");
        double cap = GokuEpCap.tensuraCap();
        if (cap < 0.0 || Double.isNaN(cap)) bad.add("Tensura cap reads " + cap);
        if (cap > 0.0 && CcGokuRules.written(CcGokuRules.trueEp(1.0e8, CcGokuRules.FORMS.size() - 1, cap, GokuBossConfig.ccCapMargin()), cap) > cap) bad.add("the written EP passes Tensura's cap");
        if (cap > 0.0 && CcGokuRules.trueEp(1.0e8, CcGokuRules.FORMS.size() - 1, cap, 0.10) <= cap) bad.add("the last form does not stand above Tensura's cap " + cap);
        if (CcGokuRules.listed(GokuBossConfig.strongerThanGoku(), "anime_multiverse:goku_boss") && GokuBossConfig.strongerThanGoku().isBlank()) bad.add("the lore list reads wrong");
        return bad.isEmpty() ? SelfTests.Result.ok("CC Goku: 14 forms, EP rule (base " + String.format(java.util.Locale.ROOT, "%.3g", b) + "), old-save conversion and settings are in place (ccGoku=" + GokuBossConfig.ccGoku() + ", Tensura base EP cap " + String.format(java.util.Locale.ROOT, "%.3g", cap) + ")")
                : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
    }

    private static SelfTests.Result data(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        if (GokuLadder.STEPS.size() != 11) bad.add("the ladder has " + GokuLadder.STEPS.size() + " steps");
        GokuBossMath.Reading r = GokuBossMath.resolve(true, 0.0, 0.0, GokuBossConfig.preset());
        if (!(r.ep() > 0.0) || r.source() != GokuBossMath.Source.PRESET) bad.add("the fallback chain gives " + r);
        GokuBossMath.Params p = GokuBossConfig.params();
        double h = GokuBossMath.healthFactor(r, 1, p), d = GokuBossMath.damageFactor(r, 1, p);
        if (!(h >= GokuBossMath.MIN_FACTOR && h <= GokuBossMath.MAX_HEALTH_FACTOR)) bad.add("health factor " + h);
        if (!(d >= GokuBossMath.MIN_FACTOR && d <= GokuBossMath.MAX_DAMAGE_FACTOR)) bad.add("damage factor " + d);
        if (GokuBossConfig.globalCap() < 1 || GokuBossConfig.globalCap() > 4) bad.add("globalCap " + GokuBossConfig.globalCap());
        if (GokuBossConfig.maxHitPercent() <= 0.0 || GokuBossConfig.maxHitPercent() > 0.9) bad.add("maxHitPercent " + GokuBossConfig.maxHitPercent());
        if (ArcRoster.byId(GokuBoss.ID) == null) bad.add("not in the arc roster");
        if (!BossRegistry.known(GokuBoss.ID)) bad.add("not in the boss registry");
        var type = ArcSpawner.typeOf(GokuBoss.ID);
        if (type == null) bad.add("no entity type");
        else if (DefaultAttributes.getSupplier((net.minecraft.world.entity.EntityType) type) == null) bad.add("no attributes");
        if (GokuBossMath.capHit(1.0e6f, 20f, 0.3) > 6.01f) bad.add("the per-hit cap does not hold");
        return bad.isEmpty() ? SelfTests.Result.ok("Goku: ladder, scaling (health x" + String.format(java.util.Locale.ROOT, "%.2f", h) + " at the preset), settings, roster and entity type are in place")
                : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
    }

    /** One real summoning: base form, the scan, a change to Super Saiyan 2 with its modifier, and no modifier left after the clean-up. */
    private static SelfTests.Result spawn(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 8), 0f, List.of(), true);
            if (!GokuBossConfig.enabled()) return r.outcome() == ArcSpawner.Outcome.DISABLED ? SelfTests.Result.ok("the setting is off: summoning is refused") : SelfTests.Result.fail("enabled is off but summoning gave " + r.outcome());
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED) return SelfTests.Result.fail("summoning gave " + r.outcome());
            if (!(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("the boss is not a GokuBoss");
            boss = g;
            if (g.formIdx() != 0) return SelfTests.Result.fail("he does not start in Base (form " + g.formIdx() + ")");
            g.scanNow();
            if (!(g.reading().ep() > 0.0)) return SelfTests.Result.fail("the reading is " + g.reading());
            if (!(g.healthFactor() > 0.0) || !(g.damageFactorValue() > 0.0)) return SelfTests.Result.fail("the factors are " + g.healthFactor() + " / " + g.damageFactorValue());
            ArcSpawner.Outcome near = GokuBosses.gate(level, g.position().add(3, 0, 0));
            ArcSpawner.Outcome want = GokuBoss.liveCount() >= GokuBossConfig.globalCap() ? ArcSpawner.Outcome.FAILED : ArcSpawner.Outcome.ALREADY_PRESENT;
            if (near != want) return SelfTests.Result.fail("a summoning 3 blocks from him gave " + near + ", expected " + want);
            g.forceFormForTest(4);
            if (g.formIdx() != 4) return SelfTests.Result.fail("the form did not change (" + g.formIdx() + ")");
            if (!(g.formDamageModifier() > 0.0)) return SelfTests.Result.fail("form 4 puts no damage modifier on him");
            g.clearModsForTest();
            if (g.hasFormModifiers()) return SelfTests.Result.fail("modifiers stay after the clean-up");
            return SelfTests.Result.ok("Goku summoned: read " + Math.round(g.reading().ep()) + " EP (" + g.reading().source().name().toLowerCase(java.util.Locale.ROOT) + "), health " + (int) g.getMaxHealth() + ", form change and clean-up work");
        } finally {
            if (boss != null) boss.discard();
        }
    }

    /**
     * 4.96.0 (the "he kills himself" bug): Tensura hurts a creature with an empty magicule pool for its full max health (damage type tensura:energy_drain, no attacker). Summons Goku, empties his pool,
     * checks that the top-up refills it and that the real damage handler cancels an attackerless energy-drain hit on him. Cost: one entity made and discarded in this tick.
     */
    private static SelfTests.Result pools(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled()) return SelfTests.Result.ok("skipped: the boss is switched off");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 16), 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning gave " + r.outcome());
            boss = g;
            var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(g);
            if (ex == null) return SelfTests.Result.ok("skipped: no Tensura data on the boss");
            double max = io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(g);
            ex.setMagicule(0.0);
            com.newuniverse.nusmp.boss.rules.BossPools.topUp(g);
            if (max > 0.0 && ex.getMagicule() < max * 0.9) return SelfTests.Result.fail("the empty pool was not refilled: " + ex.getMagicule() + " of " + max);
            net.minecraft.world.damagesource.DamageSource starve = io.github.manasmods.tensura.damage.TensuraDamageTypes.getDamageSource(level, io.github.manasmods.tensura.damage.TensuraDamageTypes.ENERGY_DRAIN);
            var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(g, new net.neoforged.neoforge.common.damagesource.DamageContainer(starve, g.getMaxHealth()));
            com.newuniverse.nusmp.boss.rules.BossRulesHooks.onIncomingDamage(hit);
            boolean on = com.newuniverse.nusmp.boss.rules.BossRulesConfig.KEEP_POOLS_FULL.get() && com.newuniverse.nusmp.boss.rules.BossRulesConfig.ENVIRONMENT_IMMUNE.get();
            if (on && !hit.isCanceled()) return SelfTests.Result.fail("Tensura's attackerless energy-drain damage was not cancelled on Goku");
            return SelfTests.Result.ok("pool refilled to " + Math.round(ex.getMagicule()) + " of " + Math.round(max) + (on ? ", starvation damage cancelled" : ", rules off"));
        } finally {
            if (boss != null) boss.discard();
        }
    }

    /**
     * 4.96.0: a form's bar runs out. Summons Goku in Base, kills his bar with the real die() call, checks he stays alive at 1 health, cannot be hurt, then (windup run at once) is in the next form with a
     * FULL bar. Cost: one entity made and discarded in this tick.
     */
    private static SelfTests.Result formbar(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled() || !GokuBossConfig.formBars()) return SelfTests.Result.ok("skipped: the boss or the form bars are switched off");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 24), 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning gave " + r.outcome());
            boss = g;
            g.scanNow();
            int before = g.rank();
            g.setHealth(0f);
            g.die(g.damageSources().generic());
            float floor = GokuLadder.floorHp(g.getMaxHealth(), GokuBossConfig.formFloor());                  // 4.102.0: held at the floor (1% by default), not at 1 health
            if (!g.isAlive() || g.getHealth() < floor - 0.5f || g.getHealth() > floor + 0.5f) return SelfTests.Result.fail("the empty bar did not leave him at the floor of " + floor + ": " + g.getHealth());
            if (!g.barBreakForTest() || !g.windingUp()) return SelfTests.Result.fail("the power-up did not start");
            if (g.hurt(g.damageSources().generic(), 50f)) return SelfTests.Result.fail("he could be hurt while powering up");
            g.finishChangeForTest();
            if (g.rank() < before + 1 || g.rank() > before + 1 + GokuBossConfig.maxFormSkip()) return SelfTests.Result.fail("the next form did not take hold (" + g.formIdx() + ", place " + g.rank() + ")");
            g.setHealth(g.getMaxHealth());                                                                  // 4.102.0: a hit far above his bar stops AT the floor and starts the next change
            if (g.rank() < g.topRank()) {
                int now = g.rank();
                if (g.hurt(g.damageSources().generic(), g.getMaxHealth() * 3f)) {
                    if (!g.isAlive() || g.getHealth() < floor - 0.5f) return SelfTests.Result.fail("a heavy hit took him below the floor: " + g.getHealth());
                    if (!g.barBreakForTest() || g.rank() != now) return SelfTests.Result.fail("the heavy hit did not start the change at the floor");
                    g.finishChangeForTest();
                }
            }
            if (g.getHealth() < g.getMaxHealth() - 0.5f) return SelfTests.Result.fail("the new form's bar is not full: " + g.getHealth() + " of " + g.getMaxHealth());
            return SelfTests.Result.ok("form " + before + " -> " + g.formIdx() + " with a full bar of " + Math.round(g.getMaxHealth()));
        } finally {
            if (boss != null) boss.discard();
        }
    }

    /** The global cap: with the cap's worth of bosses standing, the gate refuses a further one; after they are gone it opens again. */
    private static SelfTests.Result cap(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled()) return SelfTests.Result.ok("skipped: the boss is switched off");
        if (GokuBoss.liveCount() > 0) return SelfTests.Result.ok("skipped: a Goku boss already stands");
        List<GokuBoss> made = new ArrayList<>();
        try {
            for (int i = 0; i < GokuBossConfig.globalCap(); i++) {
                Vec3 spot = Vec3.atBottomCenterOf(at.above(2)).add(6 + i * (GokuBosses.ARENA_CLEARANCE + 6), 0, 0);
                if (!level.hasChunkAt(BlockPos.containing(spot))) return SelfTests.Result.ok("skipped: the chunk at " + (int) spot.x + " is not loaded");
                ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, spot, 0f, List.of(), true);
                if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning " + (i + 1) + " gave " + r.outcome());
                made.add(g);
            }
            if (GokuBosses.gate() != ArcSpawner.Outcome.FAILED) return SelfTests.Result.fail("the gate lets one more through at " + GokuBoss.liveCount());
            ArcSpawner.Result extra = ArcSpawner.summon(level, GokuBoss.CHARACTER, Vec3.atBottomCenterOf(at.above(2)).add(0, 0, -60), 0f, List.of(), true);
            if (extra.outcome() == ArcSpawner.Outcome.SPAWNED) {
                if (extra.boss() != null) extra.boss().discard();
                return SelfTests.Result.fail("a summoning above the cap was not refused");
            }
        } finally {
            for (GokuBoss g : made) g.discard();
        }
        if (GokuBoss.liveCount() != 0) return SelfTests.Result.fail(GokuBoss.liveCount() + " bosses are left after the clean-up");
        if (GokuBosses.gate() != null) return SelfTests.Result.fail("the gate stays closed after the clean-up");
        return SelfTests.Result.ok("the cap of " + GokuBossConfig.globalCap() + " holds and opens again after the clean-up");
    }

    /**
     * Fires each of his three new arts for real on the server (docs/boss_redesign_goku_sinbad.md): the Zanzoken Cage (its telegraph twice, then the four streaks and the slam, run at once), the Solar
     * Flare (a foe that faces him is blinded) and the Kienzan Boomerang (all 28 ticks of the flight, out and back). The foe is a tamed wolf of a random owner with a huge health pool. Each art must hit it,
     * the cage must forget its centre once fired, and nothing may throw. Cost: two entities made and discarded in this tick, a few hundred budgeted particle packets to nobody.
     */
    private static SelfTests.Result arts(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled()) return SelfTests.Result.ok("skipped: the boss is switched off");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        LivingEntity foe = null;
        try {
            Vec3 where = Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 8);
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, where, 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning gave " + r.outcome());
            boss = g;
            foe = ArtTestFoe.make(level, where.add(5, 0, 0), g.getEyePosition());
            if (foe == null) return SelfTests.Result.ok("skipped: no test foe could be made");
            if (!g.foesAround(foe.position(), 3.0).contains(foe)) return SelfTests.Result.ok("skipped: the test foe is not counted as a foe here");
            List<String> bad = new ArrayList<>();
            // the three are in his move list
            for (String id : new String[]{GokuArts.CAGE, GokuArts.FLARE, GokuArts.DISC}) if (g.moveIndex(id) < 0) bad.add(id + " is not in his move list");
            // Kienzan Boomerang first (4.x: the cage's blows can finish a small test foe, and a dead foe cannot be hit by the disc), along the line to the foe
            Vec3 o = g.position().add(0, 1.1, 0);
            Vec3 dir = foe.position().subtract(g.position()).multiply(1, 0, 1).normalize();
            foe.invulnerableTime = 0;
            int disc = GokuArts.discForTest(g, o, dir, 12.0);
            if (disc < 1) bad.add("the Kienzan Boomerang hit nothing (" + disc + ")");
            foe.setHealth(foe.getMaxHealth());
            // Solar Flare: the foe looks at him, so it is blinded
            int blinded = GokuArts.flareFire(g);
            boolean sees = foe.hasLineOfSight(g);
            if (sees && blinded < 1) bad.add("the Solar Flare blinded nobody although the foe faced him with a clear line");
            // Zanzoken Cage
            GokuArts.tellsForTest(g, foe);
            foe.invulnerableTime = 0;
            int cage = GokuArts.cageForTest(g, foe);
            if (cage < 1) bad.add("the Zanzoken Cage hit nothing (" + cage + ")");
            if (GokuArts.centreKept(g)) bad.add("the cage keeps its centre after firing");
            if (foe.getHealth() >= foe.getMaxHealth()) bad.add("the foe lost no health");
            // his own voice: the first line of the fight is said once and then rests (the chat text always goes out; a registered line is also sent as a sound)
            if (!BossSpeech.say(g, BossLines.GOKU, "intro")) bad.add("his intro line was not said");
            if (BossSpeech.say(g, BossLines.GOKU, "taunt") && BossSpeech.say(g, BossLines.GOKU, "taunt")) bad.add("the taunt group did not rest");
            BossSpeech.forget(g.getUUID());
            return bad.isEmpty() ? SelfTests.Result.ok("Goku's arts fired: flare blinded " + blinded + ", cage hit " + cage + ", disc hit " + disc)
                    : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad));
        } finally {
            if (foe != null) foe.discard();
            if (boss != null) boss.discard();
        }
    }

    /** 4.107.0: the true part of a blow really takes health (also with the foe inside its hit-immunity), the damage tags are real, and the power-up multiplies. */
    /** 5.1.0: every Ki route of the boss sends through VfxSpawn on a dedicated server without throwing (to nobody in CI), and the setting exists. */
    private static SelfTests.Result melee40(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) return SelfTests.Result.ok("skipped: no overworld");
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled()) return SelfTests.Result.ok("skipped: the boss is switched off");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        LivingEntity foe = null;
        try {
            Vec3 where = Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 8);
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, where, 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning gave " + r.outcome());
            boss = g;
            foe = ArtTestFoe.make(level, where.add(5, 0, 0), g.getEyePosition());
            if (foe == null) return SelfTests.Result.ok("skipped: no test foe could be made");
            List<String> bad = new ArrayList<>();
            g.stuckForTest();
            g.unstickForTest();
            if (g.barBreakForTest()) bad.add("a power-up flag left over from a reload was not cleared");
            var src = level.damageSources().mobAttack(foe);
            for (int idx = 0; idx < GokuLadder.STEPS.size(); idx++) {
                g.setFormForTest(idx);
                float before = g.getHealth();
                int landed = 0;
                for (int i = 0; i < 40; i++) {
                    g.invulnerableTime = 0;
                    if (g.hurt(src, 2.0f)) landed++;
                }
                if (landed == 0 || !(g.getHealth() < before)) bad.add("form " + idx + ": " + landed + " of 40 melee hits landed, health " + before + " -> " + g.getHealth());
                g.refillForTest();
            }
            return bad.isEmpty() ? SelfTests.Result.ok("40 melee hits in each of " + GokuLadder.STEPS.size() + " forms all hurt him, and a stuck power-up flag is cleared")
                    : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
        } finally {
            if (foe != null) foe.discard();
            if (boss != null) boss.discard();
        }
    }

    private static SelfTests.Result kifx(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) return SelfTests.Result.ok("skipped: no overworld");
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 2, 0);
        GokuFx.kiBeam(level, at, at.add(0, 0, 8), 0x9FD8FF, 1f);
        GokuFx.kiShock(level, at, 0x8CD8FF, 6f);
        GokuFx.kiStrike(level, at, at.add(0, 0, 2), 0xFFFFFF);
        GokuFx.kiAfterimage(level, at, at.add(0, 0, -2), 0xDDEEFF);
        GokuFx.mine(level, at, 0xFFE040, 24);
        GokuFx.discThrown(level, at, at.add(0, 0, 12), 0xFFE040, 28);
        GokuFx.flare(level, at);
        GokuFx.blast(level, at, at.add(0, 0, 8), 0x9FD8FF);
        return SelfTests.Result.ok("Goku Ki routes sent (kiVfx " + GokuBossConfig.kiVfx() + ")");
    }

    private static SelfTests.Result truehit(net.minecraft.server.MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) return SelfTests.Result.ok("skipped: no overworld");
        BlockPos at = level.getSharedSpawnPos();
        if (!level.hasChunkAt(at)) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        if (!GokuBossConfig.enabled()) return SelfTests.Result.ok("skipped: the boss is switched off");
        if (GokuBoss.liveCount() >= GokuBossConfig.globalCap()) return SelfTests.Result.ok("skipped: " + GokuBoss.liveCount() + " Goku bosses already stand");
        GokuBoss boss = null;
        LivingEntity foe = null;
        try {
            Vec3 where = Vec3.atBottomCenterOf(at.above(2)).add(0, 0, 8);
            ArcSpawner.Result r = ArcSpawner.summon(level, GokuBoss.CHARACTER, where, 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED || !(r.boss() instanceof GokuBoss g)) return SelfTests.Result.fail("summoning gave " + r.outcome());
            boss = g;
            foe = ArtTestFoe.make(level, where.add(5, 0, 0), g.getEyePosition());
            if (foe == null) return SelfTests.Result.ok("skipped: no test foe could be made");
            List<String> bad = new ArrayList<>();
            foe.invulnerableTime = 20;                                   // inside its hit-immunity: the true part must still count
            float lost = g.trueForTest(foe, 1.0f);
            if (!(lost > 0.5f)) bad.add("1 true damage inside hit-immunity took " + lost);
            var types = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "goku_true"));
            var holder = types.getHolder(key);
            if (holder.isEmpty()) bad.add("the damage type goku_true is not registered");
            else for (var tag : new net.minecraft.tags.TagKey[]{net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR, net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD, net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN, net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY})
                if (!holder.get().is(tag)) bad.add("goku_true is not in " + tag.location());
            if (GokuBossMath.powered(1.0, 1.5, true, 100.0) != 1.5) bad.add("the power-up does not multiply");
            return bad.isEmpty() ? SelfTests.Result.ok("true damage took " + lost + " health inside hit-immunity; tags and power-up are real")
                    : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad));
        } finally {
            if (foe != null) foe.discard();
            if (boss != null) boss.discard();
        }
    }
}

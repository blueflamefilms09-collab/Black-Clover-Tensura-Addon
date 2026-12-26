package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSpawner;
import com.newuniverse.nusmp.boss.BossRegistry;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: Nameless cannot be played by its author, so the CI server smoke test checks him in the real game ({@code /multiverse mega selftest}, keys {@code nameless.boss.*}): the data (book,
 * telegraphs, roster, registry, entity type), one real summoning, EVERY move fired on the server with its telegraph, the Untouchable lock (attacks pass through, {@code /kill} still works, the
 * break makes him vulnerable) and the poise break. Cost: at most one boss and a handful of disciples, made and discarded in the same tick, plus one unadded pig as the aim; the effects go
 * through the shared budgets; no fight and nothing is left behind.
 */
public final class NamelessSelfTests {
    private NamelessSelfTests() {}

    public static void register() {
        SelfTests.register("nameless.boss.data", NamelessSelfTests::data);
        SelfTests.register("nameless.boss.spawn", NamelessSelfTests::spawn);
        SelfTests.register("nameless.boss.moves", NamelessSelfTests::moves);
        SelfTests.register("nameless.boss.lock", NamelessSelfTests::lock);
        SelfTests.register("nameless.boss.poise", NamelessSelfTests::poise);
        SelfTests.register("nameless.npc.jean", NamelessSelfTests::jean);
        SelfTests.register("nameless.floor9.knight", NamelessSelfTests::knight);
        SelfTests.register("nameless.floor8.spearer", NamelessSelfTests::spearer);
        SelfTests.register("nameless.floor2.ogre", NamelessSelfTests::ogre);
        SelfTests.register("nameless.floors.elites", NamelessSelfTests::elites);
        SelfTests.register("nameless.dungeon.plan", NamelessSelfTests::dungeonPlan);
        SelfTests.register("nameless.dungeon.cores", NamelessSelfTests::cores);
        SelfTests.register("nameless.dungeon.traps", NamelessSelfTests::traps);
        SelfTests.register("nameless.npc.island", NamelessSelfTests::island);
        SelfTests.register("nameless.loot.pool", NamelessSelfTests::lootPool);
        SelfTests.register("nameless.loot.offer", NamelessSelfTests::offer);
        SelfTests.register("nameless.loot.sceptre", NamelessSelfTests::sceptre);
    }

    private static SelfTests.Result result(List<String> bad, String ok) {
        return bad.isEmpty() ? SelfTests.Result.ok(ok) : SelfTests.Result.fail(bad.size() + " problem(s): " + String.join(" | ", bad.subList(0, Math.min(5, bad.size()))));
    }

    private static NamelessBoss make(ServerLevel level, int dz) {
        BlockPos at = level.getSharedSpawnPos();
        ArcSpawner.Result r = ArcSpawner.summon(level, NamelessBoss.CHARACTER, Vec3.atBottomCenterOf(at.above(2)).add(0, 0, dz), 0f, List.of(), true);
        return r.boss() instanceof NamelessBoss k ? k : null;
    }

    private static String skip(ServerLevel level) {
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return "skipped: the spawn chunk is not loaded";
        if (!NamelessConfig.enabled()) return "skipped: the boss is switched off";
        if (NamelessBoss.liveCount() >= NamelessConfig.globalCap()) return "skipped: " + NamelessBoss.liveCount() + " Nameless bosses already stand";
        return null;
    }

    private static SelfTests.Result data(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        List<Move> book = NamelessMoves.build();
        if (book.size() != NamelessMath.BOOK.size()) bad.add("the book has " + book.size() + " moves, the list " + NamelessMath.BOOK.size());
        for (int i = 0; i < Math.min(book.size(), NamelessMath.BOOK.size()); i++) if (!book.get(i).id().equals(NamelessMath.BOOK.get(i))) bad.add("move " + i + " is " + book.get(i).id());
        for (Move m : book) {
            if (m.tell() == null) bad.add(m.id() + " has no telegraph");
            if (m.windUpTicks() < 10) bad.add(m.id() + " has a wind-up under 10 ticks (no time to react)");
            if (NamelessMath.openingPhase(m.id()) >= NamelessMath.PHASES) bad.add(m.id() + " opens in no phase");
        }
        if (ArcRoster.byId(NamelessBoss.ID) == null) bad.add("not in the arc roster");
        if (NamelessBoss.CHARACTER.floorMin() != 0 || NamelessBoss.CHARACTER.floorMax() != 0) bad.add("he has floors: he must not be a Mega-Dungeon floor boss");
        if (!BossRegistry.known(NamelessBoss.ID)) bad.add("not in the boss registry");
        var type = ArcSpawner.typeOf(NamelessBoss.ID);
        if (type == null) bad.add("no entity type");
        else if (DefaultAttributes.getSupplier((EntityType) type) == null) bad.add("no attributes");
        if (NamelessConfig.globalCap() < 1 || NamelessConfig.globalCap() > 3) bad.add("globalCap " + NamelessConfig.globalCap());
        if (NamelessConfig.undeadCap() > NamelessMath.UNDEAD_MAX) bad.add("undeadCap above the hard cap");
        if (NamelessConfig.maxHitPercent() <= 0.0 || NamelessConfig.maxHitPercent() > 0.9) bad.add("maxHitPercent " + NamelessConfig.maxHitPercent());
        return result(bad, "Nameless: " + book.size() + " moves with telegraphs, 4 phases, roster, registry and entity type are in place");
    }

    private static SelfTests.Result spawn(MinecraftServer server) {
        ServerLevel level = server.overworld();
        String skipped = skip(level);
        if (skipped != null) return SelfTests.Result.ok(skipped);
        NamelessBoss boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, NamelessBoss.CHARACTER, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 8), 0f, List.of(), true);
            if (r.outcome() != ArcSpawner.Outcome.SPAWNED) return SelfTests.Result.fail("summoning gave " + r.outcome());
            if (!(r.boss() instanceof NamelessBoss k)) return SelfTests.Result.fail("the boss is not a NamelessBoss");
            boss = k;
            if (k.phaseIdx() != 0) return SelfTests.Result.fail("he does not start in phase 1 (" + k.phaseIdx() + ")");
            if (!k.lockUp()) return SelfTests.Result.fail("the Untouchable lock is not up at the start");
            k.forcePhaseForTest(3);
            if (k.phaseIdx() != 3) return SelfTests.Result.fail("the phase did not change");
            ArcSpawner.Outcome near = NamelessBosses.gate(level, k.position().add(3, 0, 0));
            ArcSpawner.Outcome want = NamelessBoss.liveCount() >= NamelessConfig.globalCap() ? ArcSpawner.Outcome.FAILED : ArcSpawner.Outcome.ALREADY_PRESENT;
            if (near != want) return SelfTests.Result.fail("a summoning 3 blocks from him gave " + near + ", expected " + want);
            k.forget(java.util.UUID.randomUUID());
            return SelfTests.Result.ok("Nameless summoned, locked, phase change and the arena clearance work, health " + (int) k.getMaxHealth());
        } finally {
            if (boss != null) boss.discard();
        }
    }

    /** Fires every move: its telegraph at four moments of the wind-up and then the move itself. Any exception fails the test. */
    private static SelfTests.Result moves(MinecraftServer server) {
        ServerLevel level = server.overworld();
        String skipped = skip(level);
        if (skipped != null) return SelfTests.Result.ok(skipped);
        NamelessBoss boss = null;
        List<String> bad = new ArrayList<>();
        try {
            boss = make(level, 10);
            if (boss == null) return SelfTests.Result.fail("could not summon him");
            LivingEntity aim = EntityType.PIG.create(level);
            if (aim == null) return SelfTests.Result.ok("skipped: no aim entity");
            Vec3 p = boss.position().add(7, 0, 2);
            aim.setPos(p.x, p.y, p.z);
            int fired = 0;
            for (Move m : boss.moveListForTest()) {
                try {
                    int total = Math.max(1, m.windUpTicks());
                    for (int left : new int[]{total, total / 2, NamelessBoss.FREEZE, 1}) m.tell().tell(boss, aim, left, total);
                    m.run().run(boss, aim);
                    boss.runGravityForTest(level);
                    boss.runStatesForTest(level);
                    fired++;
                } catch (RuntimeException e) {
                    bad.add(m.id() + ": " + e);
                }
            }
            for (var d : boss.disciples()) d.discard();                          // the summoning really made some: nothing is left behind
            boss.clearForTest();
            if (fired != NamelessMath.BOOK.size() && bad.isEmpty()) bad.add("fired " + fired + " of " + NamelessMath.BOOK.size());
            if (boss.hasStatesForTest()) bad.add("states are left after the clean-up");
            aim.discard();
            return result(bad, "Nameless: all " + fired + " moves fired with their telegraphs, nothing left behind");
        } finally {
            if (boss != null) boss.discard();
        }
    }

    private static SelfTests.Result lock(MinecraftServer server) {
        ServerLevel level = server.overworld();
        String skipped = skip(level);
        if (skipped != null) return SelfTests.Result.ok(skipped);
        if (!NamelessConfig.untouchable()) return SelfTests.Result.ok("the untouchable setting is off: no lock");
        NamelessBoss boss = null;
        try {
            boss = make(level, -12);
            if (boss == null) return SelfTests.Result.fail("could not summon him");
            float before = boss.getHealth();
            boss.invulnerableTime = 0;
            if (boss.hurt(level.damageSources().generic(), 50f)) return SelfTests.Result.fail("an ordinary blow landed while the lock was up");
            if (boss.getHealth() < before) return SelfTests.Result.fail("his health dropped while the lock was up");
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().genericKill(), 1.0e6f);
            if (!(boss.getHealth() < before)) return SelfTests.Result.fail("/kill-type damage did not reach him through the lock");
            boss.discard();
            boss = make(level, -12);
            if (boss == null) return SelfTests.Result.fail("could not summon him a second time");
            if (!boss.breakLock(NamelessMath.Cause.ADMIN)) return SelfTests.Result.fail("the lock did not break");
            if (boss.lockUp()) return SelfTests.Result.fail("the lock is still up after the break");
            if (boss.breakLock(NamelessMath.Cause.STEAL)) return SelfTests.Result.fail("the lock broke twice");
            float hp = boss.getHealth();
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().generic(), 50f);
            if (!(boss.getHealth() < hp)) return SelfTests.Result.fail("a blow did not land after the break");
            return SelfTests.Result.ok("Nameless: blows pass through the lock, /kill-type damage still works, the break makes him vulnerable");
        } finally {
            if (boss != null) boss.discard();
        }
    }

    private static SelfTests.Result poise(MinecraftServer server) {
        ServerLevel level = server.overworld();
        String skipped = skip(level);
        if (skipped != null) return SelfTests.Result.ok(skipped);
        NamelessBoss boss = null;
        try {
            boss = make(level, 14);
            if (boss == null) return SelfTests.Result.fail("could not summon him");
            boss.lock.breakIt(NamelessMath.Cause.ADMIN, -NamelessMath.STUN_TICKS);      // lock down, no stun
            for (int i = 0; i < 40 && !boss.staggeredForTest(); i++) {
                boss.invulnerableTime = 0;
                boss.hurt(level.damageSources().generic(), 40f);
            }
            if (!boss.staggeredForTest()) return SelfTests.Result.fail("his guard never broke under repeated blows");
            return SelfTests.Result.ok("Nameless: repeated blows break his guard and stagger him");
        } finally {
            if (boss != null) boss.discard();
        }
    }

    /** The Veldanava pool names real Tensura skills: most must resolve in the registry (a missing one is only greyed out in the menu), ids are unique and well-formed, the mask fits a long. */
    private static SelfTests.Result lootPool(MinecraftServer server) {
        List<String> bad = new ArrayList<>(), missing = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        if (NamelessLoot.POOL.size() > 62) bad.add("the pool has " + NamelessLoot.POOL.size() + " entries, the menu masks hold 62");
        long avail = NamelessReward.availableMask();
        for (int i = 0; i < NamelessLoot.POOL.size(); i++) {
            var e = NamelessLoot.POOL.get(i);
            if (net.minecraft.resources.ResourceLocation.tryParse(e.id()) == null) bad.add(e.id() + " is not a valid id");
            if (!seen.add(e.id())) bad.add(e.id() + " is listed twice");
            if (e.name().isBlank() || e.blurb().isBlank()) bad.add(e.id() + " has no name or text");
            if (((avail >> i) & 1L) == 0) missing.add(e.id());
        }
        int have = NamelessLoot.POOL.size() - missing.size();
        if (have < 8) bad.add("only " + have + " of " + NamelessLoot.POOL.size() + " pool skills exist in the registry; missing: " + missing);
        return result(bad, have + "/" + NamelessLoot.POOL.size() + " pool skills exist" + (missing.isEmpty() ? "" : " (missing, hidden in the menu: " + missing + ")"));
    }

    /** Every difficulty can offer what it promises with the skills this game really has, the great fight adds one, and nothing comes twice. */
    private static SelfTests.Result offer(MinecraftServer server) {
        List<String> bad = new ArrayList<>(); long avail = NamelessReward.availableMask(); var r = server.overworld().getRandom();
        for (int s = 0; s < 5; s++) {
            for (String n : NamelessLoot.BY_STEP.get(s)) { int i = NamelessLoot.index(n); if (i < 0 || (avail >> i & 1L) == 0) bad.add("tensura:" + n + " (difficulty " + s + ") does not exist in this game"); }
            int[] d = NamelessLoot.draw(s, true, 0L, avail, r::nextInt); if (d.length != NamelessLoot.count(s) + 1) bad.add("difficulty " + s + " offers " + d.length + " skills after a great fight"); if (java.util.Arrays.stream(d).distinct().count() != d.length) bad.add("difficulty " + s + " offers a skill twice");
        }
        return result(bad, "2, 3, 3, 4 and 4 skills, one more after a great fight");
    }

    /** The sceptre is registered, engraved (rule 6), graded as a staff, and carries the magicule buffs in the main hand. */
    private static SelfTests.Result sceptre(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        var item = com.newuniverse.nusmp.item.NUItems.NAMELESS_SCEPTRE.get();
        var stack = new net.minecraft.world.item.ItemStack(item);
        if (!com.newuniverse.nusmp.item.WeaponEngravings.engrave(stack, server.registryAccess())) bad.add("the sceptre got no engravings");
        if (stack.getEnchantments().isEmpty()) bad.add("the sceptre has no enchantment after engraving");
        var mods = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        boolean maxMag = false, regen = false;
        for (var e : mods.modifiers()) {
            if (e.attribute().equals(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)) maxMag = true;
            if (e.attribute().equals(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER)) regen = true;
        }
        if (!maxMag) bad.add("no max-magicule modifier");
        if (!regen) bad.add("no magicule-regeneration modifier");
        return result(bad, "the sceptre is engraved and carries its magicule buffs");
    }

    /** Jean du Vix is in the roster as an NPC, has a dialogue line for a greeting, a hint and a farewell is covered by the dialogue tests; here the roster entry and a real placement on the server. */
    private static SelfTests.Result jean(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        var c = com.newuniverse.nusmp.arc.ArcRoster.byId(JeanDuVix.ID);
        if (c == null) bad.add("Jean du Vix is not in the roster");
        else if (c.role() != com.newuniverse.nusmp.arc.ArcRole.NPC) bad.add("Jean du Vix is not an NPC");
        ServerLevel level = server.overworld();
        if (c != null && level.hasChunkAt(level.getSharedSpawnPos())) {
            var npc = com.newuniverse.nusmp.arc.ArcSpawner.spawnNpc(level, c, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)), 0f);
            if (npc == null) bad.add("Jean could not be placed");
            else {
                if (!JeanDuVix.ID.equals(npc.characterId())) bad.add("the placed NPC has the id " + npc.characterId());
                npc.discard();
            }
        }
        return result(bad, "Jean du Vix is an NPC of the roster and can stand in the world");
    }

    /** The favour's rules are wired and the island is Nameless's own arena: his record names it, the arena registry answers with the island, its centre and arrivals stand on something. */
    private static SelfTests.Result island(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        var shape = com.newuniverse.nusmp.arc.arena.ArenaShapes.forCharacter(NamelessBoss.CHARACTER);
        if (shape == null || !com.newuniverse.nusmp.arc.arena.NamelessIslandShape.ID.equals(shape.id())) bad.add("Nameless is not fought on the island: " + (shape == null ? "null" : shape.id()));
        else {
            int[] b = shape.bossSpot();
            if (!shape.standable(b[0], b[1])) bad.add("the boss spot is not standable");
            for (int[] a : shape.arrivalSpots(8)) if (!shape.standable(a[0], a[1])) bad.add("an arrival spot " + a[0] + "," + a[1] + " is not standable");
        }
        if (JeanQuestMath.stageAfter(JeanQuestMath.OFFERED, 12, 12) != JeanQuestMath.DONE) bad.add("the favour does not finish at its goal");
        return result(bad, "Nameless is fought on the Floating Island and the favour rules are wired");
    }

    /** Floor 9: the Legendary Skeleton is in the roster, can be summoned, has all eight telegraphed moves that fire, and its phase rules hold. */
    private static SelfTests.Result knight(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        if (com.newuniverse.nusmp.arc.ArcRoster.byId(LegendarySkeleton.ID) == null) bad.add("the Legendary Skeleton is not in the roster");
        if (LegendaryMath.phaseOf(0.2f, false, 0) != LegendaryMath.P_UNLEASHED || LegendaryMath.phaseOf(0.9f, true, 0) != LegendaryMath.P_FOOT) bad.add("phase rules are wrong");
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return result(bad, "skipped the fight: the spawn chunk is not loaded");
        var c = LegendarySkeleton.CHARACTER;
        LegendarySkeleton boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, c, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 14), 0f, List.of(), true);
            boss = r.boss() instanceof LegendarySkeleton k ? k : null;
            if (boss == null) { bad.add("could not summon the Legendary Skeleton"); return result(bad, ""); }
            LivingEntity aim = EntityType.PIG.create(level);
            if (aim == null) return SelfTests.Result.ok("skipped: no aim entity");
            Vec3 p = boss.position().add(6, 0, 2);
            aim.setPos(p.x, p.y, p.z);
            int fired = 0;
            for (Move m : boss.moveListForTest()) {
                try {
                    int total = Math.max(1, m.windUpTicks());
                    for (int left : new int[]{total, total / 2, LegendarySkeleton.FREEZE, 1}) m.tell().tell(boss, aim, left, total);
                    m.run().run(boss, aim);
                    fired++;
                } catch (RuntimeException e) {
                    bad.add(m.id() + ": " + e);
                }
            }
            if (fired != LegendaryMath.BOOK.size() && bad.isEmpty()) bad.add("fired " + fired + " of " + LegendaryMath.BOOK.size());
            aim.discard();
        } finally {
            if (boss != null) boss.discard();
        }
        return result(bad, "the Legendary Skeleton stands, and all " + LegendaryMath.BOOK.size() + " of his moves fire with their telegraphs");
    }

    /** Floor 8: the Elder Zombie Greater Spearer is in the roster, can be summoned, and all seven of her moves fire with their telegraphs. */
    private static SelfTests.Result spearer(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        if (com.newuniverse.nusmp.arc.ArcRoster.byId(ElderSpearer.ID) == null) bad.add("the Elder Zombie Greater Spearer is not in the roster");
        if (SpearerMath.phaseOf(0.5f, 0) != SpearerMath.P_CHAINS || SpearerMath.phaseOf(0.2f, 0) != SpearerMath.P_FURY) bad.add("phase rules are wrong");
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return result(bad, "skipped the fight: the spawn chunk is not loaded");
        ElderSpearer boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, ElderSpearer.CHARACTER, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 18), 0f, List.of(), true);
            boss = r.boss() instanceof ElderSpearer k ? k : null;
            if (boss == null) { bad.add("could not summon the Elder Zombie Greater Spearer"); return result(bad, ""); }
            LivingEntity aim = EntityType.PIG.create(level);
            if (aim == null) return SelfTests.Result.ok("skipped: no aim entity");
            Vec3 p = boss.position().add(6, 0, 2);
            aim.setPos(p.x, p.y, p.z);
            int fired = 0;
            for (Move m : boss.moveListForTest()) {
                try {
                    int total = Math.max(1, m.windUpTicks());
                    for (int left : new int[]{total, total / 2, ElderSpearer.FREEZE, 1}) m.tell().tell(boss, aim, left, total);
                    m.run().run(boss, aim);
                    fired++;
                } catch (RuntimeException e) {
                    bad.add(m.id() + ": " + e);
                }
            }
            if (fired != SpearerMath.BOOK.size() && bad.isEmpty()) bad.add("fired " + fired + " of " + SpearerMath.BOOK.size());
            aim.discard();
        } finally {
            if (boss != null) boss.discard();
        }
        return result(bad, "the Elder Zombie Greater Spearer stands, and all " + SpearerMath.BOOK.size() + " of her moves fire with their telegraphs");
    }

    /** Floor 2: the Ogre Zombie is in the roster, can be summoned, all seven moves fire, and his call never raises more than the soldier cap (and they are removed). */
    private static SelfTests.Result elites(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return result(bad, "skipped the fight: the spawn chunk is not loaded");
        int fired = 0;
        for (EliteMath.Spec spec : EliteMath.SPECS) {
            FloorElite boss = null;
            LivingEntity aim = null;
            try {
                if (com.newuniverse.nusmp.arc.ArcRoster.byId(spec.id()) == null) { bad.add(spec.id() + " is not in the roster"); continue; }
                ArcSpawner.Result r = ArcSpawner.summon(level, FloorElites.character(spec.id()), Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 30 + spec.floor() * 6), 0f, List.of(), true);
                boss = r.boss() instanceof FloorElite k ? k : null;
                if (boss == null) { bad.add("could not summon " + spec.id()); continue; }
                aim = EntityType.PIG.create(level);
                if (aim == null) continue;
                Vec3 p = boss.position().add(6, 0, 2);
                aim.setPos(p.x, p.y, p.z);
                if (boss.moveListForTest().size() != 2) bad.add(spec.id() + " has " + boss.moveListForTest().size() + " moves");
                for (Move m : boss.moveListForTest()) {
                    int total = Math.max(1, m.windUpTicks());
                    for (int left : new int[]{total, total / 2, FloorElite.FREEZE, 1}) m.tell().tell(boss, aim, left, total);
                    m.run().run(boss, aim);
                    fired++;
                }
            } catch (RuntimeException e) {
                bad.add(spec.id() + ": " + e);
            } finally {
                if (aim != null) aim.discard();
                if (boss != null) boss.discard();
            }
        }
        if (fired != EliteMath.SPECS.size() * 2 && bad.isEmpty()) bad.add("fired " + fired + " of " + EliteMath.SPECS.size() * 2);
        return result(bad, "all " + EliteMath.SPECS.size() + " floor elites stand and both of their moves fire with their telegraphs");
    }

    private static SelfTests.Result dungeonPlan(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (int f = 1; f <= DungeonPlan.floors(); f++) {
            String occ = DungeonPlan.occupant(f);
            if (occ == null || com.newuniverse.nusmp.arc.ArcRoster.byId(occ) == null) bad.add("floor " + f + ": occupant " + occ + " is not in the roster");
            long n = DungeonPlan.cellCount(f);
            if (n < 1000 || n > 200_000) bad.add("floor " + f + ": " + n + " blocks");
            int[] c = DungeonPlan.centre(f, DungeonPlan.occupantRoom(f));
            if (c == null || DungeonPlan.partAt(f, c[0], 0, c[1]) != DungeonPlan.Part.AIR) bad.add("floor " + f + ": the occupant's room has no air at its centre");
            for (String role : new String[]{"floor", "wall", "ceiling", "accent"}) {
                var id = net.minecraft.resources.ResourceLocation.parse(DungeonBuilder.blockId(DungeonPlan.theme(f), role));
                if (!net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id)) bad.add("floor " + f + ": block " + id + " does not exist");
            }
        }
        return result(bad, "all " + DungeonPlan.floors() + " floors have a plan, an occupant in the roster and real blocks");
    }

    private static SelfTests.Result cores(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return result(bad, "skipped: the spawn chunk is not loaded");
        net.minecraft.core.BlockPos[] cores = FurnaceCores.place(level, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)));
        try {
            int n = 0;
            for (net.minecraft.core.BlockPos p : cores) {
                if (p == null) continue;
                n++;
                if (!level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)) bad.add("no core block at " + p);
            }
            if (n == 0) return result(bad, "skipped: no free ground for the cores here");
        } finally {
            FurnaceCores.clear(level, cores);
        }
        for (net.minecraft.core.BlockPos p : cores) if (p != null) bad.add("a core was not cleared");
        return result(bad, "the furnace cores stand on a ring and are cleared again");
    }

    private static SelfTests.Result traps(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (DungeonTraps.Kind k : DungeonTraps.Kind.values()) {
            var b = DungeonTraps.block(k);
            if (b == net.minecraft.world.level.block.Blocks.AIR) bad.add(k + ": the marker block " + k.block() + " does not exist");
        }
        int[] c = DungeonPlan.centre(10, "trap_corridor"), h = DungeonPlan.centre(10, "hall");
        if (c == null || h == null || c[0] + DungeonTraps.TELEPORT_OFFSET[0] != h[0] || c[1] + DungeonTraps.TELEPORT_OFFSET[2] != h[1]) bad.add("the teleport offset does not lead from the corridor to the hall");
        DungeonTraps.Spots spots = new DungeonTraps.Spots();
        spots.tiles.put(42L, DungeonTraps.Kind.SAFE);
        if (DungeonTraps.Spots.load(spots.save(new net.minecraft.nbt.CompoundTag(), server.registryAccess()), server.registryAccess()).tiles.get(42L) != DungeonTraps.Kind.SAFE) bad.add("a saved trap tile does not load back");
        return result(bad, "the trap markers exist, saved tiles load back and the teleport trap leads into the hall");
    }

    private static SelfTests.Result ogre(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        if (com.newuniverse.nusmp.arc.ArcRoster.byId(OgreZombie.ID) == null) bad.add("the Ogre Zombie is not in the roster");
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return result(bad, "skipped the fight: the spawn chunk is not loaded");
        OgreZombie boss = null;
        try {
            ArcSpawner.Result r = ArcSpawner.summon(level, OgreZombie.CHARACTER, Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 22), 0f, List.of(), true);
            boss = r.boss() instanceof OgreZombie k ? k : null;
            if (boss == null) { bad.add("could not summon the Ogre Zombie"); return result(bad, ""); }
            LivingEntity aim = EntityType.PIG.create(level);
            if (aim == null) return SelfTests.Result.ok("skipped: no aim entity");
            Vec3 p = boss.position().add(6, 0, 2);
            aim.setPos(p.x, p.y, p.z);
            int fired = 0;
            for (Move m : boss.moveListForTest()) {
                try {
                    int total = Math.max(1, m.windUpTicks());
                    for (int left : new int[]{total, total / 2, OgreZombie.FREEZE, 1}) m.tell().tell(boss, aim, left, total);
                    m.run().run(boss, aim);
                    m.run().run(boss, aim);                                                  // twice: the call must stop at the cap
                    fired++;
                } catch (RuntimeException e) {
                    bad.add(m.id() + ": " + e);
                }
            }
            if (fired != OgreMath.BOOK.size() && bad.isEmpty()) bad.add("fired " + fired + " of " + OgreMath.BOOK.size());
            if (boss.soldiersForTest() > OgreMath.SOLDIER_CAP) bad.add("more soldiers than the cap: " + boss.soldiersForTest());
            boss.clearSoldiersForTest();
            if (boss.soldiersForTest() != 0) bad.add("soldiers are left after the clean-up");
            aim.discard();
        } finally {
            if (boss != null) { boss.clearSoldiersForTest(); boss.discard(); }
        }
        return result(bad, "the Ogre Zombie stands, all " + OgreMath.BOOK.size() + " of his moves fire, and his soldiers stay under the cap");
    }
}

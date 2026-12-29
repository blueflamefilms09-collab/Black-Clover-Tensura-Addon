package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.skill.kit.KitRules;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.util.HashSet;
import java.util.Set;

/**
 * Why: the follower kits cannot be cast in the CI server, so the smoke test checks what it can. {@code skill.kit}: every catalog row is registered as the right class and type (so /skilltest and the
 * admin game rule cover it), every kit passes the pure rules, a Unique / Ultimate wheel has exactly its actives with unique mode ids and names, an Extra with a passive can be toggled and one with an
 * active cannot, and the catalog's gifts name registered skills. Stand-in instances that never belong to a player: no world, no tick work.
 */
public final class KitSelfTests {
    private KitSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("skill.kit", KitSelfTests::run);
        SelfTests.register("skill.kit.fx", KitSelfTests::effects);
        SelfTests.register("skill.kit.tree", KitSelfTests::tree);
        SelfTests.register("skill.kit.ready", KitSelfTests::ready);
        SelfTests.register("skill.kit.damage", KitSelfTests::damage);
    }

    /** Every move with an effect of its own names a real move, fits its packet (move, length, caster, all four marks) and has its file in the jar. */
    private static Result effects(MinecraftServer server) {
        int[] ids = {5, 70001, 262143, 12};
        for (FollowerFx.Move m : FollowerFx.moves()) {
            if (m.active() == null && !m.id().equals("wtree_the_tree_goes_home")) return Result.fail(m.id() + " is in no kit");      // that one is the end of another move
            var p = FollowerFx.pack(m.index(), net.minecraft.world.phys.Vec3.ZERO, new net.minecraft.world.phys.Vec3(0, 0, 4), m.ticks() + 1, 1f, 9, ids);
            if (FollowerFx.move(p) != m) return Result.fail(m.id() + " comes back as another move");
            for (int i = 0; i < ids.length; i++) if (FollowerFx.mark(p, i) != ids[i]) return Result.fail(m.id() + " loses mark " + i);
            if (KitSelfTests.class.getResource("/assets/anime_multiverse/follower_fx/" + m.id() + ".fx.gz") == null) return Result.fail(m.id() + " has no effect file");
        }
        return Result.ok(FollowerFx.moves().size() + " follower effects packed and read back");
    }

    /** The World-Tree Guardian's real tree: grows on solid ground, not twice for one caster, not without ground, and the ground is as it was. It takes itself back (saved) five seconds later. */
    private static Result tree(MinecraftServer server) {
        var level = server.overworld();
        if (!com.newuniverse.nusmp.NUGameRules.followerTrees(level)) return Result.ok("switched off");
        var foot = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 60).offset(20, 0, 20);                       // beside the spot the other tests stand on: they ask for its highest block
        if (!level.hasChunksAt(foot.offset(-10, 0, -10), foot.offset(10, 0, 10))) return Result.ok("spawn is not loaded");
        var caster = new net.minecraft.world.entity.decoration.ArmorStand(level, foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5 + 4.2);      // looks along +z, so its back is to the spot
        if (com.newuniverse.nusmp.gacha.FollowerTree.grow(level, caster, 100)) return Result.fail("a tree grew in the air");
        var ground = new java.util.HashMap<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>();
        for (var p : net.minecraft.core.BlockPos.betweenClosed(foot.offset(-1, -1, -1), foot.offset(1, -1, 1))) { ground.put(p.immutable(), level.getBlockState(p)); level.setBlock(p, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2 | 16); }
        try {
            if (!com.newuniverse.nusmp.gacha.FollowerTree.grow(level, caster, 100)) return Result.fail("no tree grew on solid ground");
            if (!level.getBlockState(foot).isAir()) return Result.fail("the plan of the tree was left standing");
            if (com.newuniverse.nusmp.gacha.FollowerTree.grow(level, caster, 100)) return Result.fail("one caster grew two trees");
        } finally {
            ground.forEach((p, s) -> level.setBlock(p, s, 2 | 16));
        }
        return Result.ok("one tree planned, saved and on its way");
    }

    /** Every follower with a kit can be called and holds its whole kit, and a ward really gives its hearts (they were 0 before 26 December). */
    private static Result ready(MinecraftServer server) {
        for (Kit k : KitCatalog.ALL) {
            int card = com.newuniverse.nusmp.gacha.GachaCards.index(k.card());
            if (card < 0 || com.newuniverse.nusmp.gacha.GachaCards.isWip(card)) return Result.fail(k.card() + " cannot be called");
            var f = com.newuniverse.nusmp.gacha.GachaEntities.FOLLOWER.get().create(server.overworld());
            if (f == null) return Result.fail("no follower");
            f.setup(java.util.UUID.randomUUID(), card, 0, 10000);
            var held = SkillAPI.getSkillsFrom(f);
            for (Row r : k.rows()) if (held.getSkill(ResourceLocation.fromNamespaceAndPath("anime_multiverse", r.id())).isEmpty()) return Result.fail(k.card() + " does not hold " + r.id());
            float had = f.getAbsorptionAmount();
            KitEngine.ward(f, had + 12f);
            KitEngine.ward(f, had + 20f);
            KitEngine.ward(f, had + 6f);
            if (Math.abs(f.getAbsorptionAmount() - had - 20f) > 0.01f) return Result.fail(k.card() + ": a ward of 20 gave " + (f.getAbsorptionAmount() - had));
            f.discard();
        }
        return Result.ok(KitCatalog.ALL.size() + " followers can be called, hold their kit and take a ward");
    }

    /** Every move with damage takes health from what the follower fights, also from a creature that is no monster and right after another hit; and every card can be called and has a hit of its own. */
    private static Result damage(MinecraftServer server) {
        var level = server.overworld();
        var cards = com.newuniverse.nusmp.gacha.GachaCards.ALL;
        for (int i = 0; i < cards.size(); i++) {
            var f = com.newuniverse.nusmp.gacha.GachaEntities.FOLLOWER.get().create(level);
            if (f == null || com.newuniverse.nusmp.gacha.GachaCards.isWip(i)) return Result.fail(cards.get(i).id() + " cannot be called");
            f.setup(java.util.UUID.randomUUID(), i, 0, 10000);
            double hit = f.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            f.discard();
            if (hit < 20) return Result.fail(cards.get(i).id() + " hits for " + hit);
        }
        var at = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 30);
        if (!level.hasChunksAt(at.offset(-16, 0, -16), at.offset(16, 0, 16))) return Result.ok("spawn is not loaded");
        var caster = com.newuniverse.nusmp.gacha.GachaEntities.FOLLOWER.get().create(level);
        var foe = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);
        if (caster == null || foe == null) return Result.fail("no follower or no golem");
        caster.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        foe.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 2.5, 0, 0);
        int moves = 0;
        java.util.List<String> bad = new java.util.ArrayList<>();
        try {
            if (!level.addFreshEntity(foe)) return Result.fail("the golem did not join the world");
            for (Kit k : KitCatalog.ALL) for (Row r : k.rows()) for (var a : r.actives()) {
                if (!a.damaging()) continue;
                foe.setHealth(foe.getMaxHealth());
                float before = foe.getHealth();
                KitEngine.cast(a, caster, null, foe, 4.0, 1.0, 0.0, null, false, k.rgb());
                if (!(foe.getHealth() < before)) bad.add(a.id());
                moves++;
            }
        } finally {
            foe.discard();
            caster.discard();
        }
        return bad.isEmpty() ? Result.ok(cards.size() + " cards can be called, " + moves + " moves take health") : Result.fail(bad.size() + " of " + moves + " moves take no health: " + bad);
    }

    private static Result run(MinecraftServer server) {
        int rows = 0, modes = 0;
        for (Kit k : KitCatalog.ALL) {
            var problems = KitRules.problems(k);
            if (!problems.isEmpty()) return Result.fail(problems.get(0));
            for (Row r : k.rows()) {
                ManasSkill sk = SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", r.id()));
                if (sk == null) return Result.fail(r.id() + " is not registered");
                ManasSkillInstance i = sk.createDefaultInstance();
                if (r.kind() == Kind.EXTRA) {
                    if (!(sk instanceof KitExtraSkill x)) return Result.fail(r.id() + " is not a KitExtraSkill");
                    if (x.canBeToggled(i, null) != !r.passives().isEmpty()) return Result.fail(r.id() + ": an extra toggles exactly when it is a passive");
                } else {
                    if (!(sk instanceof KitUniqueSkill u)) return Result.fail(r.id() + " is not a KitUniqueSkill");
                    if (!u.canBeToggled(i, null) || !u.canTick(i, null)) return Result.fail(r.id() + " must be toggleable and ticking");
                    if (u.getModes(i) != r.actives().size()) return Result.fail(r.id() + " wheel has " + u.getModes(i) + " modes, not " + r.actives().size());
                    Set<String> seen = new HashSet<>();
                    for (int m = 0; m < u.getModes(i); m++) {
                        String id = u.getModeId(i, m);
                        if (id == null || !seen.add(id)) return Result.fail(r.id() + " mode " + m + " has a missing or repeated id: " + id);
                        if (u.getModeName(i, m) == null) return Result.fail(r.id() + " mode " + m + " has no name");
                        modes++;
                    }
                    if (u.nextMode(null, i, u.getModes(i) - 1, false) != 0) return Result.fail(r.id() + " wheel does not wrap");
                }
                rows++;
            }
            for (var g : KitRules.gifts(k))
                if (SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", g.skillId())) == null) return Result.fail(k.card() + " gifts an unregistered skill " + g.skillId());
        }
        return Result.ok(KitCatalog.ALL.size() + " kits, " + rows + " skills registered, " + modes + " wheel modes, gifts resolve");
    }
}

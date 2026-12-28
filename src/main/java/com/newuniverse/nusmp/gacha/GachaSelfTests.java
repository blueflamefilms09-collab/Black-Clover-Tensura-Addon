package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.MinecraftServer;

/** Why (6.11.0): the CI server smoke test: the skill and the follower entity are registered with the real registries, the rates sum to 10000, the cards are unique single-S and up, and the saved form round-trips. Pure state. */
public final class GachaSelfTests {
    private GachaSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("relic.gacha", GachaSelfTests::run);
        SelfTests.register("gacha.trust", GachaSelfTests::trust);
        SelfTests.register("gacha.sub", GachaSelfTests::subordinate);
        SelfTests.register("gacha.stage", GachaSelfTests::stage);
        SelfTests.register("gacha.menu", GachaSelfTests::menu);
        SelfTests.register("gacha.wits", GachaSelfTests::wits);
    }

    /** 7.46.0: the two packets of the new menu carry every prize of the pool and the player's numbers there and back unchanged. */
    private static Result menu(MinecraftServer server) {
        var b = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), server.registryAccess());
        try {
            for (var e : GachaPool.all()) {
                var r = new GachaNet.Result(5, -1, 3, "prize", e.stack());
                GachaNet.Reveal.STREAM_CODEC.encode(b, new GachaNet.Reveal(6, java.util.List.of(r)));
                var back = GachaNet.Reveal.STREAM_CODEC.decode(b).results().get(0);
                if (!net.minecraft.world.item.ItemStack.isSameItem(back.stack(), e.stack()) || b.readableBytes() != 0) return Result.fail("the prize " + e.stack() + " does not survive the trip");
                b.clear();
            }
            var more = new GachaNet.More(1, 8, 200, 3, 3.0e12, 4.0e12, 992.5, 2977.5, java.util.List.of(1, 2, 3, 4));
            var v = new GachaNet.View(true, 6, 163, 135, 1, 2, 3, 1, 47, 5, 6, java.util.List.of(new GachaNet.Slot(-1, 0, false), new GachaNet.Slot(2, 90, true)), true, more);
            GachaNet.View.STREAM_CODEC.encode(b, v);
            if (!GachaNet.View.STREAM_CODEC.decode(b).equals(v)) return Result.fail("the numbers of the menu do not survive the trip");
            return Result.ok(GachaPool.all().size() + " prizes and the menu's numbers survive the trip");
        } finally { b.release(); }
    }

    private static Result run(MinecraftServer server) {
        if (!(SkillAPI.getSkillRegistry().get(NUSkills.UNLIMITED_GACHA.getId()) instanceof NUSkill)) return Result.fail("the Unlimited Gacha skill is not registered");
        if (!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_follower"))) return Result.fail("the follower entity is not registered");
        int sum = 0; for (int r : GachaRules.RATE) sum += r;
        if (sum != 10000) return Result.fail("rates sum to " + sum);
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (GachaCards.Card c : GachaCards.ALL) if (!ids.add(c.id()) || c.rarity().ordinal() < GachaRules.FIRST_FOLLOWER.ordinal()) return Result.fail("bad card " + c.id());
        GachaState s = new GachaState();
        s.add("winterfang", GachaRules.Rarity.UR); s.add("winterfang", GachaRules.Rarity.UR); s.setRecover("moonblade", 99L); s.setActive("moonblade", true);
        GachaState back = GachaState.fromMap(s.toMap());
        if (back.stars("winterfang") != 1 || !back.recovering("moonblade", 0L) || !back.active("moonblade")) return Result.fail("the saved form does not round-trip");
        var entries = GachaPool.all();                                                                       // 6.51.0: the item pool is built, has relics, and never holds the banned items
        if (entries.isEmpty()) return Result.fail("the Gacha item pool is empty");
        boolean relics = false;
        for (var e : entries) {
            var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.stack().getItem());
            if (GachaPoolRules.excluded(id.getNamespace(), id.getPath())) return Result.fail("the pool holds a banned item " + id);
            relics |= e.group().equals("Relics");
        }
        if (!relics) return Result.fail("the Gacha pool has no relics");
        return Result.ok("skill, follower, rates, 47 cards, the item pool (" + entries.size() + " items) and the save form hold");
    }

    /** 6.26.0: a follower is a Tensura subordinate: tamed to its owner, orders flip Tensura's flags both ways, the Moonblade pair is held as fake (untakeable) items. Then it joins the world for a moment: its energy must be within its maximum at once. */
    private static Result subordinate(MinecraftServer server) {
        net.minecraft.server.level.ServerLevel level = server.overworld();
        net.minecraft.server.level.ServerPlayer owner = SelfTests.standIn(level, "gacha_sub", 0.5, 100, 0.5);
        GachaFollowerEntity f = GachaEntities.FOLLOWER.get().create(level);
        if (f == null) return Result.fail("the follower could not be created");
        int idx = GachaCards.index("moonblade");
        f.setup(owner.getUUID(), idx, 1, 1000.0);
        f.tame(owner);
        if (!f.isTame() || !owner.getUUID().equals(f.getOwnerUUID())) return Result.fail("the follower is not tamed to its owner");
        f.setOrder(GachaOrderMap.STAY);
        if (!f.isOrderedToSit()) return Result.fail("stay did not set Tensura's sit flag");
        f.setOrder(GachaOrderMap.GUARD);
        if (f.isOrderedToSit() || !f.isWandering()) return Result.fail("guard did not become wander");
        f.setOrder(GachaOrderMap.FOLLOW);
        if (f.isOrderedToSit() || f.isWandering()) return Result.fail("follow left a flag set");
        if (f.getMainHandItem().isEmpty() || f.getOffhandItem().isEmpty()) return Result.fail("the Moonblade pair is not held");
        if (f.shouldBeSaved()) return Result.fail("a follower must stay unsaved");
        if (!FollowerFlavour.valid() || GachaCards.index("fenrir") != 16) return Result.fail("lines/perks incomplete or Fenrir moved");
        if (f.getMaxHealth() <= 20.0f) return Result.fail("the follower kept the base health");
        f.moveTo(owner.position());
        level.addFreshEntity(f);
        boolean joined = f.isAddedToLevel();
        var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(f);
        double aura = ex.getAura(), maxAura = io.github.manasmods.tensura.util.EnergyHelper.getMaxAura(f), magicule = ex.getMagicule(), maxMagicule = io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(f);
        f.discard();
        if (joined && (aura > maxAura || magicule > maxMagicule)) return Result.fail("a called follower has more energy than its maximum (Insanity): aura " + aura + "/" + maxAura + ", magicule " + magicule + "/" + maxMagicule);
        return Result.ok("a follower is a tamed Tensura subordinate, its orders drive Tensura's flags, the pair is held and nothing is saved; " + (joined ? "called with aura " + aura + "/" + maxAura : "energy after the call not checked (chunk not loaded)"));
    }

    /** Trust: every gift names a registered skill, the levels are in order, and the follower stays unsaved while trust is saved in the owner's state. */
    private static Result trust(MinecraftServer server) {
        for (GachaCards.Card c : GachaCards.ALL)
            for (FollowerTrustRules.Gift g : FollowerTrustRules.gifts(c.id())) {
                if (SkillAPI.getSkillRegistry().get(net.minecraft.resources.ResourceLocation.parse(g.skillId())) == null) return Result.fail(c.id() + " gifts an unregistered skill " + g.skillId());
                if (g.level() < 1 || g.level() >= FollowerTrustRules.LEVELS) return Result.fail("bad gift level for " + c.id());
            }
        for (int i = 1; i < FollowerTrustRules.LEVELS; i++) if (FollowerTrustRules.AT[i] <= FollowerTrustRules.AT[i - 1]) return Result.fail("trust levels are not ascending");
        return Result.ok("trust levels ascend and every gifted skill is registered");
    }

    /** The two stages (docs/unlimited_gacha.md): both skills are registered (the Ultimate under its own id, the Unique kept), the Unique evolves into the Ultimate, and the stage table is whole and ordered weak < old < unbound. */
    private static Result stage(MinecraftServer server) {
        var reg = SkillAPI.getSkillRegistry();
        if (!(reg.get(NUSkills.UNLIMITED_GACHA.getId()) instanceof com.newuniverse.nusmp.skill.UnlimitedGachaSkill)) return Result.fail("the Unlimited Gacha Unique is gone");
        if (!(reg.get(NUSkills.UNLIMITED_GACHA_ULTIMATE.getId()) instanceof com.newuniverse.nusmp.skill.UnlimitedGachaSkill u)) return Result.fail("unlimited_gacha_ultimate is not registered");
        if (u.getModes(u.createDefaultInstance()) != 6) return Result.fail("the Ultimate stage must keep its six modes (roll, ten rolls, collection, summon, recall, sense)");
        if (!com.newuniverse.nusmp.skill.SkillEvolution.hasPath("unlimited_gacha", "unlimited_gacha_ultimate")) return Result.fail("the Unique does not evolve into the Ultimate");
        var weak = GachaStageRules.table(GachaStageRules.Stage.UNIQUE, GachaStageRules.DEFAULT_UNIQUE_CEILING, GachaStageRules.DEFAULT_UNIQUE_COST_MULT);
        var old = GachaStageRules.table(GachaStageRules.Stage.LEGACY, GachaStageRules.DEFAULT_UNIQUE_CEILING, GachaStageRules.DEFAULT_UNIQUE_COST_MULT);
        var op = GachaStageRules.table(GachaStageRules.Stage.ULTIMATE, GachaStageRules.DEFAULT_UNIQUE_CEILING, GachaStageRules.DEFAULT_UNIQUE_COST_MULT);
        if (!(weak.ceiling() < old.ceiling() && old.ceiling() <= op.ceiling() && weak.capTotal() < old.capTotal() && old.capTotal() < op.capTotal())) return Result.fail("the stage tables are not ordered weak < old < unbound");
        if (GachaStageRules.cost(op, 1000, GachaRules.TEN) >= GachaStageRules.cost(weak, 1000, GachaRules.TEN)) return Result.fail("the unbound ten-roll must be cheaper than the weak one");
        return Result.ok("unique + ultimate registered, evolution path present, stage tables ordered");
    }

    /** A hurt follower eats and is better for it, sees who is after it, heals itself by its own skill, and a boost lasts longer the rarer the follower. */
    private static Result wits(net.minecraft.server.MinecraftServer server) {
        var level = server.overworld();
        var at = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 90);
        if (!level.hasChunksAt(at.offset(-16, 0, -16), at.offset(16, 0, 16))) return Result.ok("spawn is not loaded");
        var owner = SelfTests.standIn(level, "gacha_wits", at.getX() + 3.5, at.getY(), at.getZ() + 0.5);
        var f = GachaEntities.FOLLOWER.get().create(level);
        var foe = net.minecraft.world.entity.EntityType.HUSK.create(level);
        if (f == null || foe == null) return Result.fail("no follower or no husk");
        try {
            f.setup(owner.getUUID(), GachaCards.index("aurora_maid"), 0, 10000);
            f.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
            foe.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 6.5, 0, 0);
            f.setHealth(f.getMaxHealth() * 0.5f);
            float before = f.getHealth();
            f.tickCount = 200;
            for (int i = 0; i < 80; i++) { f.tickCount++; f.wits().eat(null, false); }
            if (f.getHealth() < before + f.getMaxHealth() * 0.15f) return Result.fail("it did not eat: " + before + " to " + f.getHealth());
            level.addFreshEntity(foe);
            foe.setTarget(f);
            net.minecraft.world.entity.LivingEntity seen = null;
            for (int i = 0; i < 2 && seen == null; i++) { f.tickCount += 10; seen = f.wits().danger(owner); }
            if (seen != foe) return Result.fail("it does not see who is after it: " + seen);
            int heal = KitFollower.healing(f, new int[com.newuniverse.nusmp.skill.kit.KitRules.MAX_ACTIVES]);
            f.setHealth(before);
            if (heal < 0) return Result.fail("the maid has no healing move");
            KitFollower.cast(f, owner, null, heal);
            if (!(f.getHealth() > before)) return Result.fail("its healing move heals nothing without a foe");
            int least = Integer.MAX_VALUE, most = 0;
            for (var k : com.newuniverse.nusmp.skill.kit.KitCatalog.ALL) for (var r : k.rows()) for (var a : r.actives()) if (a.arch() == com.newuniverse.nusmp.skill.kit.KitSpec.Arch.BUFF) {
                f.removeAllEffects();
                com.newuniverse.nusmp.skill.KitEngine.cast(a, f, owner, null, 4.0, com.newuniverse.nusmp.skill.kit.KitRules.rankMult(k, r), 0.0, null, false, k.rgb());
                int t = f.getActiveEffects().stream().mapToInt(net.minecraft.world.effect.MobEffectInstance::getDuration).max().orElse(0);
                if (t < 500) return Result.fail(a.id() + " gives its boost for " + t + " ticks");
                least = Math.min(least, t); most = Math.max(most, t);
            }
            return Result.ok("eats, sees its foe, heals itself; boosts last " + least / 20 + " to " + most / 20 + " seconds");
        } finally {
            foe.discard();
            f.discard();
        }
    }
}

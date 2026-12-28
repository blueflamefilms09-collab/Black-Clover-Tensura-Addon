package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.UUID;

/**
 * Run by the CI server smoke test (prefix {@code avatarpath}): the skill is registered; a record survives a save and a load; a real Tensura clone body
 * keeps its wounds, gear and stamp through the store and restore used by dismiss and deploy. No player is needed, and nothing is added to the world.
 */
final class AvatarPathSelfTests {
    private AvatarPathSelfTests() {}

    static void register() {
        SelfTests.register("avatarpath.skill", AvatarPathSelfTests::skill);
        SelfTests.register("avatarpath.store", AvatarPathSelfTests::store);
        SelfTests.register("avatarpath.body", AvatarPathSelfTests::body);
        SelfTests.register("avatarpath.order", AvatarPathSelfTests::order);
        SelfTests.register("avatarpath.growth", AvatarPathSelfTests::growth);
        SelfTests.register("avatarpath.cloud", AvatarPathSelfTests::cloud);
        SelfTests.register("avatarpath.possess", AvatarPathSelfTests::possess);
        SelfTests.register("avatarpath.god", AvatarPathSelfTests::god);
        SelfTests.register("avatarpath.powers", AvatarPathSelfTests::powers);
        SelfTests.register("avatarpath.look", AvatarPathSelfTests::look);
        SelfTests.register("avatarpath.life", AvatarPathSelfTests::life);
        SelfTests.register("avatarpath.wear", AvatarPathSelfTests::wear);
        SelfTests.register("avatarpath.load", AvatarPathSelfTests::load);
        SelfTests.register("avatarpath.forge", AvatarPathSelfTests::forge);
        SelfTests.register("avatarpath.tune", AvatarPathSelfTests::tune);
        SelfTests.register("avatarpath.free", AvatarPathSelfTests::free);
        SelfTests.register("avatarpath.base", AvatarPathSelfTests::base);
        SelfTests.register("avatarpath.grudge", AvatarPathSelfTests::grudge);
        SelfTests.register("avatarpath.arms", AvatarPathSelfTests::arms);
        SelfTests.register("avatarpath.show", AvatarPathSelfTests::show);
    }

    private static Result skill(MinecraftServer s) {
        var sk = NUSkills.CREATOR_OF_AVATARS.get();
        if (!"creator_of_avatars".equals(sk.getRegistryName().getPath()) || sk.getType() != Skill.SkillType.UNIQUE) return Result.fail("wrong id or type");
        return Result.ok("avatarsPath=" + AvatarPathConfig.enabled());
    }

    private static Result store(MinecraftServer s) {
        AvatarRoster a = new AvatarRoster();
        UUID owner = UUID.randomUUID();
        AvatarRoster.Individual i = new AvatarRoster.Individual();
        i.id = UUID.randomUUID(); i.birth = 2; i.generation = 5; i.name = "Ash"; i.out = true; i.body.putInt("Health", 7);
        AvatarRoster.Owner o = a.owner(owner, 0);
        o.nextBirth = 3; o.selected = i.id; o.avatars.put(i.id, i);
        AvatarRoster.Owner b = AvatarRoster.load(a.save(new CompoundTag(), s.registryAccess()), s.registryAccess()).owner(owner, 0);
        AvatarRoster.Individual j = b.avatars.get(i.id);
        if (j == null || b.nextBirth != 3 || j.generation != 5 || !j.out || !"Ash".equals(j.name) || j.body.getInt("Health") != 7) return Result.fail("a record changed in a save and load");
        i.out = false; i.lostUntil = 10;
        if (a.owner(owner, 11).avatars.containsKey(i.id)) return Result.fail("a lost avatar's place did not open");
        return Result.ok("round trip and loss timer");
    }

    private static boolean has(net.minecraft.world.entity.LivingEntity c, String id) {
        return io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(c).getSkill(net.minecraft.resources.ResourceLocation.parse(id)).isPresent();
    }

    /** A clone keeps a race and a learned skill through the save used by dismiss; Karma and the ladder survive a restart. */
    private static Result growth(MinecraftServer s) {
        CloneEntity a = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        AvatarGrowth.race(a, net.minecraft.resources.ResourceLocation.parse(AvatarRules.Family.GOBLIN.baseRace));
        String skill = "tensura:water_breathing";                                 // no goblin is born with it
        boolean had = has(a, skill), ok = AvatarGrowth.learn(a, skill);
        if (!ok) return Result.fail("a body could not learn a skill: registered=" + (io.github.manasmods.manascore.skill.api.SkillAPI.getSkillRegistry().get(net.minecraft.resources.ResourceLocation.parse(skill)) != null) + " had=" + had);
        AvatarRoster.Individual record = new AvatarRoster.Individual();
        AvatarPathService.snapshot(a, record);
        CloneEntity b = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        b.load(record.body.copy());
        String race = io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(b).getRace().map(r -> r.getRaceId().toString()).orElse("none");
        if (!race.equals(AvatarRules.Family.GOBLIN.baseRace)) return Result.fail("the race did not survive storage: " + race);
        if (!has(b, skill)) return Result.fail("the learned skill did not survive storage");
        AvatarRoster roster = new AvatarRoster();
        UUID id = UUID.randomUUID();
        AvatarRoster.Owner o = roster.owner(id, 0);
        record.id = UUID.randomUUID();
        AvatarGrowth.deed(o, record, AvatarRules.Deed.KILL, "minecraft:zombie", 1);
        AvatarGrowth.deed(o, record, AvatarRules.Deed.KILL, "minecraft:zombie", 2);
        o.bought.add(AvatarRules.Unlock.CARRY);
        o.cloud.setItem(3, new ItemStack(Items.DIAMOND, 5));
        o.avatars.put(record.id, record);
        AvatarRoster.Owner back = AvatarRoster.load(roster.save(new CompoundTag(), s.registryAccess()), s.registryAccess()).owner(id, 3);
        if (back.karma != 3000 || !back.bought.contains(AvatarRules.Unlock.CARRY) || back.cloud.getItem(3).getCount() != 5) return Result.fail("karma, ladder or cloud lost in a save: " + back.karma);
        return Result.ok("race, skill, karma, ladder and cloud kept");
    }

    private static Result cloud(MinecraftServer s) {
        if (AvatarExtras.reject(new ItemStack(Items.SHULKER_BOX)) == null || AvatarExtras.reject(new ItemStack(Items.BUNDLE)) == null) return Result.fail("a container got into the Cloud");
        if (AvatarExtras.reject(new ItemStack(Items.IRON_SWORD)) != null) return Result.fail("a sword was refused");
        for (AvatarRules.Family f : AvatarRules.Family.values()) {
            if (f == AvatarRules.Family.HUMAN) continue;
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(AvatarGrowth.medium(f)).map(set -> set.size()).orElse(0) == 0) return Result.fail("no medium for " + f);
        }
        return Result.ok("refusals and 14 media tags");
    }

    /** Possess and return: while inside, you carry the avatar's gear and not your own; after, your own items are back, none lost, none doubled. */
    private static Result possess(MinecraftServer s) {
        var p = SelfTests.standIn(s.overworld(), "avatar_possess", 0.5, 100, 0.5);
        AvatarRoster roster = AvatarRoster.get(s);
        roster.clear(p.getUUID());
        p.getInventory().clearContent();
        p.getInventory().setItem(20, new ItemStack(Items.IRON_INGOT, 7));
        ItemStack plate = new ItemStack(Items.DIAMOND_CHESTPLATE);
        p.setItemSlot(EquipmentSlot.CHEST, plate);
        var armour = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        plate.forEachModifier(EquipmentSlot.CHEST, (a, m) -> { if (a.is(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)) armour.addOrUpdateTransientModifier(m); });
        CloneEntity body = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        body.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        AvatarRoster.Individual i = new AvatarRoster.Individual();
        i.id = UUID.randomUUID();
        i.name = "Ash";
        i.out = true;
        AvatarPathService.snapshot(body, i);
        roster.owner(p.getUUID(), 0).avatars.put(i.id, i);
        try {
            if (!AvatarPossession.start(p, NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance(), i)) return Result.fail("could not possess");
            if (!p.getMainHandItem().is(Items.IRON_SWORD) || p.getInventory().countItem(Items.IRON_INGOT) != 0) return Result.fail("inside the avatar the items are wrong");
            if (armour.getModifiers().stream().anyMatch(m -> m.amount() < 0)) return Result.fail("your own armour is held against the avatar: " + armour.getModifiers());
            AvatarPossession.end(p, false);
            if (p.getInventory().countItem(Items.IRON_INGOT) != 7 || p.getInventory().countItem(Items.IRON_SWORD) != 0) return Result.fail("after returning: ingots " + p.getInventory().countItem(Items.IRON_INGOT) + ", swords " + p.getInventory().countItem(Items.IRON_SWORD));
            if (AvatarPossession.possessing(p) || i.possessed) return Result.fail("still marked as possessing");
            CloneEntity after = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
            after.load(i.body.copy());
            if (!after.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.IRON_SWORD)) return Result.fail("the avatar lost its sword");
            return Result.ok("own items back, the avatar kept its gear");
        } finally {
            AvatarPossession.end(p, false);
            List.copyOf(armour.getModifiers()).forEach(armour::removeModifier);
            p.getInventory().clearContent();
            roster.clear(p.getUUID());
        }
    }

    /** Evolving swaps the skill, keeps the avatars and gives the God's numbers. */
    private static Result god(MinecraftServer s) {
        var p = SelfTests.standIn(s.overworld(), "avatar_god", 0.5, 100, 0.5);
        var skills = SkillAPI.getSkillsFrom(p);
        AvatarRoster roster = AvatarRoster.get(s);
        roster.clear(p.getUUID());
        var creator = NUSkills.CREATOR_OF_AVATARS.get().getRegistryName();
        var god = NUSkills.GOD_OF_AVATARS.get().getRegistryName();
        try {
            skills.forgetSkill(god);
            var instance = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            instance.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(instance);
            AvatarRoster.Individual i = new AvatarRoster.Individual();
            i.id = UUID.randomUUID();
            i.name = "Ash";
            roster.owner(p.getUUID(), 0).avatars.put(i.id, i);
            if (!AvatarGod.evolve(p)) return Result.fail("could not evolve");
            if (skills.getSkill(god).isEmpty() || skills.getSkill(creator).isPresent()) return Result.fail("the skills did not swap");
            var o = AvatarPathService.owner(p);
            if (!o.god || o.avatars.size() != 1) return Result.fail("god=" + o.god + " avatars=" + o.avatars.size());
            int places = AvatarRecords.places(java.util.EnumSet.allOf(AvatarRules.Unlock.class), 1, true, 0, false);
            if (places != 12) return Result.fail("places " + places);
            return Result.ok("evolved, avatar kept, 12 places");
        } finally {
            skills.forgetSkill(god);
            skills.forgetSkill(creator);
            roster.clear(p.getUUID());
        }
    }

    /** The God's powers on real bodies: Legion and back, Barrage, Body Swap, Two Faces, Power Lending, Mind Fortress. */
    private static Result powers(MinecraftServer s) {
        var level = s.overworld();
        var spawn = level.getSharedSpawnPos();
        var base = new net.minecraft.core.BlockPos(spawn.getX(), 200, spawn.getZ());
        var floor = net.minecraft.core.BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, -1, 6));
        floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()));
        var p = SelfTests.standIn(level, "avatar_powers", base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        AvatarRoster roster = AvatarRoster.get(s);
        roster.clear(p.getUUID());
        var skills = SkillAPI.getSkillsFrom(p);
        net.minecraft.world.entity.monster.Zombie zombie = null;
        try {
            var creator = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(creator);
            if (!AvatarGod.evolve(p)) return Result.fail("could not evolve");
            var held = AvatarPathService.held(p).orElse(null);
            if (held == null) return Result.fail("no God skill held");
            EnergyHelper.setMaxMagicule(p, 1_000_000);
            var existence = TensuraStorages.getExistenceFrom(p);
            existence.setMagicule(1_000_000);
            var o = AvatarPathService.owner(p);
            o.bought.addAll(java.util.EnumSet.allOf(AvatarRules.Unlock.class));
            var one = AvatarPathService.make(p, held, p.position().add(2, 0, 0), 1000);
            var two = AvatarPathService.make(p, held, p.position().add(-2, 0, 0), 1000);
            var three = AvatarPathService.make(p, held, p.position().add(0, 0, 2), 1000);
            AvatarActions.choices(p, three, new AvatarPathNet.Create("HUMAN", "Chosen Name", 1, 1, 92, 7, 0, "", java.util.List.of("tensura:not_owned"), AvatarLooks.Style.of(3, 7, 4, 1, 0)), true);
            if (!"Chosen Name".equals(three.name) || three.size != 92 || three.build != 100 || !three.skills.isEmpty()) return Result.fail("creation choices not checked");
            String given = two.name;
            AvatarActions.choices(p, two, new AvatarPathNet.Create("HUMAN", "  ", 0, 0, 100, 100, 0, "", java.util.List.of(), AvatarLooks.Style.NONE), true);
            if (!given.equals(two.name)) return Result.fail("a blank name must keep the given one");
            if (AvatarPathService.body(s, p.getUUID(), one) == null) return Result.fail("no body in the world");

            AvatarPathService.dismiss(s, p.getUUID(), three);
            var far = base.offset(600, 0, 0);                              // asleep in a place that is not loaded, as a far avatar is
            AvatarPathService.dismiss(s, p.getUUID(), two);
            two.out = true;
            two.generation++;
            two.pos = far.asLong();
            if (level.isLoaded(far)) return Result.fail("the far place is already loaded, the test says nothing");
            if (!AvatarGod.legion(p, held, o, () -> true)) return Result.fail("Legion refused");
            if (!one.out || !two.out || !three.out) return Result.fail("Legion did not call everyone");
            if (!wait(level, 15, () -> level.isLoaded(far))) return Result.fail("the far home was not kept for the legion");
            AvatarGod.endLegion(p);
            if (!one.out || !two.out || three.out) return Result.fail("after Legion: " + one.out + " " + two.out + " " + three.out);
            if (!net.minecraft.core.BlockPos.of(two.pos).closerThan(far, 3)) return Result.fail("the far avatar went to " + net.minecraft.core.BlockPos.of(two.pos).toShortString());
            AvatarPathService.dismiss(s, p.getUUID(), two);
            if (!AvatarPathService.deploy(p, held, two, p.position().add(-2, 0, 0))) return Result.fail("the far avatar cannot be called");

            two.order = AvatarRecords.Order.HOLD;
            if (!AvatarGod.converge(p, held, o, one, () -> true)) return Result.fail("Convergence refused");
            CloneEntity to = AvatarPathService.body(s, p.getUUID(), one), came = AvatarPathService.body(s, p.getUUID(), two);
            if (to == null || came == null || came.distanceToSqr(to) > 25) return Result.fail("Convergence did not gather them");

            CloneEntity a = AvatarPathService.body(s, p.getUUID(), one), b = AvatarPathService.body(s, p.getUUID(), two);
            if (a == null || b == null) return Result.fail("bodies gone after Legion");
            if (!AvatarGod.twoFaces(p, o, one, () -> true)) return Result.fail("Two Faces refused");
            if (Math.abs(AvatarGod.facing(null, a, 10) - 7) > 0.01) return Result.fail("the Hero takes " + AvatarGod.facing(null, a, 10));
            if (Math.abs(AvatarGod.facing(b, p, 10) - 13) > 0.01) return Result.fail("the Demon King hits " + AvatarGod.facing(b, p, 10));

            two.family = AvatarRules.Family.ORC.name();
            AvatarGod.lend(p, held, one, two);
            if (AvatarGod.family(a, one) != AvatarRules.Family.ORC) return Result.fail("nothing was lent");

            var mind = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.MIND_CONTROL);
            a.addEffect(new net.minecraft.world.effect.MobEffectInstance(mind, 100));
            if (a.hasEffect(mind)) return Result.fail("Mind Fortress let mind control through");

            zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
            zombie.setNoAi(true);
            zombie.moveTo(p.getX(), p.getY(), p.getZ() + 4, 0, 0);
            level.addFreshEntity(zombie);
            p.setYRot(0);
            p.setXRot(0);
            p.setYHeadRot(0);
            zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
            zombie.setHealth(1000);
            AvatarCombat.strike(b, two, zombie);
            float single = 1000 - zombie.getHealth();
            zombie.setHealth(1000);
            zombie.invulnerableTime = 0;
            float before = zombie.getHealth();
            if (!AvatarGod.barrage(p, o, () -> true)) return Result.fail("Barrage refused");
            if (zombie.getHealth() >= before) return Result.fail("Barrage did no damage");
            if (before - zombie.getHealth() < single * 1.5) return Result.fail("Barrage of several avatars did " + (before - zombie.getHealth()) + ", one alone does " + single);

            a.moveTo(p.getX() + 4, p.getY(), p.getZ(), 0, 0);
            if (!AvatarGod.swap(p, held, one, () -> true)) return Result.fail("Body Swap refused");
            CloneEntity swapped = AvatarPathService.body(s, p.getUUID(), one);
            if (swapped == null || swapped.distanceToSqr(base.getX() + 0.5, base.getY(), base.getZ() + 0.5) > 4) return Result.fail("the avatar did not take your place");
            return Result.ok("Legion, Two Faces, Lending, Fortress, Barrage and Body Swap work");
        } finally {
            if (zombie != null) zombie.discard();
            AvatarGod.endLegion(p);
            AvatarGod.forget(s, p.getUUID());
            AvatarPathService.clear(s, p.getUUID());
            skills.forgetSkill(NUSkills.GOD_OF_AVATARS.get().getRegistryName());
            skills.forgetSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
            floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        }
    }

    /** Lets chunks load as they would between ticks. */
    private static boolean wait(net.minecraft.server.level.ServerLevel level, int seconds, java.util.function.BooleanSupplier until) {
        long end = System.nanoTime() + seconds * 1_000_000_000L;
        while (!until.getAsBoolean()) {
            if (System.nanoTime() > end) return false;
            if (!level.getChunkSource().pollTask()) java.util.concurrent.locks.LockSupport.parkNanos(1_000_000);
        }
        return true;
    }

    /** What the maker borrows (Possession, Projection), the jobs Train and Work, and a journey to a far landing place. */
    private static Result wear(MinecraftServer s) {
        var level = s.overworld();
        var spawn = level.getSharedSpawnPos();
        var base = new net.minecraft.core.BlockPos(spawn.getX() + 40, 200, spawn.getZ() + 40);
        var floor = net.minecraft.core.BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, -1, 6));
        floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState()));
        var p = SelfTests.standIn(level, "avatar_wear", base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        AvatarRoster.get(s).clear(p.getUUID());
        var skills = SkillAPI.getSkillsFrom(p);
        net.minecraft.world.entity.monster.Zombie zombie = null;
        try {
            var creator = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(creator);
            var held = AvatarPathService.held(p).orElse(null);
            if (held == null) return Result.fail("no skill held");
            EnergyHelper.setMaxMagicule(p, 1_000_000);
            var o = AvatarPathService.owner(p);
            o.bought.addAll(java.util.EnumSet.allOf(AvatarRules.Unlock.class));
            var i = AvatarPathService.make(p, held, p.position().add(1, 0, 0), 1000);
            CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body");

            String own = "tensura:flame_breath";                            // of the body only: neither a trait nor picked
            skills.forgetSkill(net.minecraft.resources.ResourceLocation.parse(own));
            i.traits.remove(own);
            if (!AvatarGrowth.learn(c, own)) return Result.fail("the avatar could not learn " + own);
            AvatarGrowth.learn(c, "tensura:seeker");                        // it hands out Law Manipulation when learned: that one has to go back as well
            var before = skills.getLearnedSkills().stream().map(k -> k.getSkillId().toString()).collect(java.util.stream.Collectors.toSet());
            AvatarExtras.project(p, i, 0);
            if (!has(p, own)) return Result.fail("Projection does not lend " + own);
            if (AvatarExtras.worn(p) != i) return Result.fail("Projection does not show the avatar's form");
            AvatarExtras.drop(p);
            if (AvatarExtras.worn(p) != null || !before.equals(skills.getLearnedSkills().stream().map(k -> k.getSkillId().toString()).collect(java.util.stream.Collectors.toSet())))
                return Result.fail("Projection did not take everything back");
            if (!AvatarPossession.start(p, held, i)) return Result.fail("could not possess");
            if (!has(p, own)) return Result.fail("Possession does not lend " + own);
            AvatarPossession.end(p, false);
            if (!before.equals(skills.getLearnedSkills().stream().map(k -> k.getSkillId().toString()).collect(java.util.stream.Collectors.toSet()))) return Result.fail("Possession did not take everything back");

            c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body after possession");
            c.setTarget(null);
            c.setHealth(c.getMaxHealth());
            var wheat = net.minecraft.world.level.block.Blocks.WHEAT;
            var ripe = c.blockPosition().offset(1, 0, 0);
            var green = c.blockPosition().offset(-1, 0, 0);
            level.setBlockAndUpdate(ripe, ((net.minecraft.world.level.block.CropBlock) wheat).getStateForAge(7));
            level.setBlockAndUpdate(green, ((net.minecraft.world.level.block.CropBlock) wheat).getStateForAge(3));
            AvatarPathService.order(s, p.getUUID(), i, AvatarRecords.Order.WORK);
            int corn = AvatarKit.count(c, Items.WHEAT);
            AvatarJobs.tick(c, o, i, p);
            if (AvatarKit.count(c, Items.WHEAT) <= corn) return Result.fail("Work brought in no wheat");
            if (!level.getBlockState(ripe).is(wheat) || level.getBlockState(ripe).getValue(net.minecraft.world.level.block.CropBlock.AGE) != 0) return Result.fail("Work did not replant: " + level.getBlockState(ripe));
            if (level.getBlockState(green).getValue(net.minecraft.world.level.block.CropBlock.AGE) != 3) return Result.fail("Work cut a green crop");

            AvatarPathService.order(s, p.getUUID(), i, AvatarRecords.Order.TRAIN);
            double ep = EnergyHelper.getBaseMaxEP(c);
            AvatarJobs.tick(c, o, i, p);
            if (c.getTarget() == null && EnergyHelper.getBaseMaxEP(c) <= ep) return Result.fail("Train without a monster gave nothing");
            c.setTarget(null);
            zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
            zombie.setNoAi(true);
            zombie.moveTo(c.getX(), c.getY(), c.getZ() + 3, 0, 0);
            level.addFreshEntity(zombie);
            AvatarJobs.tick(c, o, i, p);
            if (c.getTarget() == null) return Result.fail("Train does not look for a monster");
            c.setTarget(null);

            if (AvatarPathConfig.spawnDistance() < 300) return Result.ok("borrowed skills, form, field and training work; far landing is off");
            AvatarLanding.dryMisses = 0;
            AvatarLanding.send(p, i);
            long[] next = {0};
            if (!wait(level, 40, () -> {
                if (System.nanoTime() > next[0]) { AvatarLanding.tick(s, id -> id.equals(p.getUUID()) ? p : s.getPlayerList().getPlayer(id)); next[0] = System.nanoTime() + 1_000_000_000L; }
                return i.out;
            })) return Result.fail("it never arrived: " + AvatarLanding.waiting());
            double way = Math.sqrt(net.minecraft.core.BlockPos.of(i.pos).distSqr(p.blockPosition()));
            // four chunks of open water in a row: it stands beside its maker, as designed (a chunk that does not load takes 60 s a try here, longer than this test waits)
            if (way < 300) return AvatarLanding.dryMisses == 0 ? Result.ok("borrowed skills, form, field and training work; only water far off, so it stands beside its maker")
                    : Result.fail("it landed only " + (int) way + " blocks away, " + AvatarLanding.dryMisses + " dry places were turned down");
            return Result.ok("borrowed skills, form, field, training and a landing " + (int) way + " blocks away work");
        } finally {
            if (zombie != null) zombie.discard();
            AvatarPossession.end(p, false);
            AvatarExtras.drop(p);
            AvatarPathService.clear(s, p.getUUID());
            skills.forgetSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
            p.getInventory().clearContent();
            net.minecraft.core.BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, 0, 6)).forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        }
    }

    /** A new avatar's own things: weapon, traits, essence, food, quest, target sense, and possession that leaves no second body. */
    private static Result life(MinecraftServer s) {
        var level = s.overworld();
        var spawn = level.getSharedSpawnPos();
        var base = new net.minecraft.core.BlockPos(spawn.getX() + 40, 200, spawn.getZ());
        var floor = net.minecraft.core.BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, -1, 6));
        floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()));
        var p = SelfTests.standIn(level, "avatar_life", base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        AvatarRoster roster = AvatarRoster.get(s);
        roster.clear(p.getUUID());
        var skills = SkillAPI.getSkillsFrom(p);
        net.minecraft.world.entity.monster.Zombie zombie = null;
        try {
            var creator = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(creator);
            var held = AvatarPathService.held(p).orElse(null);
            if (held == null) return Result.fail("no skill held");
            var i = AvatarPathService.make(p, held, p.position().add(2, 0, 0), 1000, "HUMAN", x -> { x.essence = "ICE"; x.essenceStrength = 2; x.weapon = 1; });
            CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body");
            if (!AvatarKit.own(c.getMainHandItem()) || AvatarKit.count(c, Items.BREAD) != 16) return Result.fail("born without its gear: " + c.getMainHandItem());
            long ice = AvatarEssence.ICE.attacks.stream().filter(i.traits::contains).count();
            if (ice != AvatarEssence.FROM_HEART || !has(c, "tensura:cold_resistance")) return Result.fail("an ice heart gave " + i.traits);
            if (AvatarGrowth.uniques(i) > AvatarPathConfig.uniqueLimit()) return Result.fail("too many unique skills");
            for (AvatarEssence e : AvatarEssence.values()) if (e.attacks.stream().filter(id -> AvatarGrowth.skill(id) != null).count() < AvatarEssence.FROM_HEART) return Result.fail("too few skills exist for " + e);

            ItemStack apple = new ItemStack(Items.APPLE, 3);
            AvatarKit.eat(c, i, apple);
            if (apple.getCount() != 2 || i.deeds.getOrDefault(AvatarGrowth.eaten(Items.APPLE), 0) != 1) return Result.fail("eating did not count");

            zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
            zombie.setNoAi(true);
            zombie.moveTo(c.getX(), c.getY(), c.getZ() + 3, 0, 0);
            level.addFreshEntity(zombie);
            c.setTarget(zombie);
            AvatarBrain.tick(c, i);
            if (c.getTarget() != zombie) return Result.fail("it let go of a real enemy");
            zombie.discard();
            c.setTarget(zombie);
            AvatarBrain.tick(c, i);
            if (c.getTarget() != null) return Result.fail("it keeps a dead target");

            for (AvatarQuests.Quest q : AvatarQuests.ALL) AvatarQuests.here(level, p.blockPosition(), q);           // every place id parses
            var nether = s.getLevel(net.minecraft.world.level.Level.NETHER);
            if (nether != null && !AvatarQuests.here(nether, net.minecraft.core.BlockPos.ZERO, AvatarQuests.of("nether"))) return Result.fail("the Nether is not the Nether");
            i.quest = "nether";
            if (AvatarQuests.check(p, i, c, level, c.blockPosition())) return Result.fail("a quest came true in the wrong world");
            long karma = AvatarPathService.owner(p).karma;
            if (nether != null && (!AvatarQuests.check(p, i, c, nether, c.blockPosition()) || i.questsDone != 1 || AvatarPathService.owner(p).karma <= karma)) return Result.fail("a quest did not come true");

            CompoundTag seen = new CompoundTag();
            AvatarMap.add(p, i, seen);
            if (java.util.Arrays.stream(seen.getIntArray("map")).allMatch(v -> v == 0)) return Result.fail("the map is empty");

            if (!AvatarPossession.start(p, held, i)) return Result.fail("could not possess");
            if (!c.isRemoved() || AvatarPathService.body(s, p.getUUID(), i) != null) return Result.fail("a second body stayed behind");
            AvatarPathSkillOps.press(p, held, 0, cost -> true, wait -> { }, () -> { });
            if (AvatarPossession.possessing(p)) return Result.fail("a press did not bring you back");
            CloneEntity back = AvatarPathService.body(s, p.getUUID(), i);
            if (back == null || AvatarKit.count(back, Items.BREAD) != 16) return Result.fail("after returning its body or bag is gone");

            AvatarLanding.send(p, i);
            if (i.out || !i.landing || !back.isRemoved()) return Result.fail("it did not set out");
            AvatarLanding.stop();
            i.landing = false;
            if (!AvatarPathService.deploy(p, held, i, p.position().add(2, 0, 0))) return Result.fail("an avatar whose journey was cut short cannot be called");
            return Result.ok("gear, ice heart, food, targets, quests, map, possession and journey work");
        } finally {
            if (zombie != null) zombie.discard();
            AvatarPossession.end(p, false);
            AvatarPathService.clear(s, p.getUUID());
            skills.forgetSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
            p.getInventory().clearContent();
            floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        }
    }

    /** A maker with one avatar on a meadow in the sky; everything is taken away again afterwards. */
    private static Result meadow(MinecraftServer s, String name, int half, java.util.function.BiFunction<net.minecraft.server.level.ServerPlayer, AvatarRoster.Individual, Result> what) {
        var level = s.overworld();
        var spawn = level.getSharedSpawnPos();
        var base = new net.minecraft.core.BlockPos(spawn.getX() + 96, 220, spawn.getZ() + 40);
        var p = SelfTests.standIn(level, name, base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        var skills = SkillAPI.getSkillsFrom(p);
        AvatarRoster.get(s).clear(p.getUUID());
        var all = new net.minecraft.world.phys.AABB(base).inflate(half + 8, 30, half + 8);
        var forced = new java.util.ArrayList<net.minecraft.world.level.ChunkPos>();
        try {
            for (int x = base.getX() - half - 2 >> 4; x <= base.getX() + half + 2 >> 4; x++) for (int z = base.getZ() - half - 2 >> 4; z <= base.getZ() + half + 2 >> 4; z++) if (level.setChunkForced(x, z, true)) forced.add(new net.minecraft.world.level.ChunkPos(x, z));
            awake(level, base, half + 2);
            for (var b : net.minecraft.core.BlockPos.betweenClosed(base.offset(-half, -10, -half), base.offset(half, -1, half)))
                level.setBlock(b, (b.getY() == base.getY() - 1 ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2);
            var creator = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(creator);
            var held = AvatarPathService.held(p).orElse(null);
            if (held == null) return Result.fail("no skill held");
            var at = AvatarPathService.birth(p);
            if (at == null || at.distanceTo(p.position()) > 6) return Result.fail("it would be born at " + at + ", not beside its maker");
            return what.apply(p, AvatarPathService.make(p, held, at, 1000, "HUMAN", x -> { }));
        } finally {
            AvatarPathService.clear(s, p.getUUID());
            skills.forgetSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
            p.getInventory().clearContent();
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, all).forEach(net.minecraft.world.entity.Entity::discard);
            for (var b : net.minecraft.core.BlockPos.betweenClosed(base.offset(-half - 2, -12, -half - 2), base.offset(half + 2, 24, half + 2))) if (!level.getBlockState(b).isAir()) level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            forced.forEach(q -> level.setChunkForced(q.x, q.z, false));
        }
    }

    /** Waits (20 s at most) until the creatures of these chunks can be seen: a chunk that has only just been loaded hides them, and a self-test lives inside one tick. */
    private static void awake(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos base, int half) {
        net.minecraft.world.level.entity.PersistentEntitySectionManager<?> all = net.neoforged.fml.util.ObfuscationReflectionHelper.getPrivateValue(net.minecraft.server.level.ServerLevel.class, level, "entityManager");
        long until = System.nanoTime() + 20_000_000_000L;
        level.getServer().managedBlock(() -> {
            all.tick();
            if (System.nanoTime() > until) return true;
            for (int x = base.getX() - half >> 4; x <= base.getX() + half >> 4; x++) for (int z = base.getZ() - half >> 4; z <= base.getZ() + half >> 4; z++)
                if (!level.isPositionEntityTicking(new net.minecraft.core.BlockPos(x << 4, base.getY(), z << 4))) return false;
            return true;
        });
    }

    /** A free avatar really builds a whole house and furnishes it, and every other thing it does alone runs without a fault. */
    private static Result free(MinecraftServer s) {
        return meadow(s, "avatar_free", 44, (p, i) -> {
            CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body");
            AvatarLife.stock(c);
            i.order = AvatarRecords.Order.FREE;
            AvatarPathService.applyOrder(c, i);
            long t0 = System.nanoTime();
            var m = i.mind;
            AvatarLife.trial(c, i, p, AvatarMind.Goal.BUILD, 400, m::hasHome);
            if (!m.hasHome()) return Result.fail("it found no place on an empty meadow");
            var plan = AvatarHouse.plan(m.homeStyle);
            for (int more = 0; more < 16 && m.built < plan.size(); more++) {
                AvatarLife.trial(c, i, p, AvatarMind.Goal.BUILD, 300, () -> m.built >= plan.size());
                if (m.built < plan.size()) AvatarLife.stock(c);
            }
            if (m.built < plan.size()) return Result.fail("its " + AvatarHouse.NAMES[m.homeStyle] + " stopped at " + m.built + " of " + plan.size() + " at " + plan.get(m.built) + ", " + AvatarLife.stuck(c, i));
            int stands = 0, walls = 0;
            for (var part : plan) if (!AvatarHouse.late(part.role()) && part.role() != AvatarHouse.Role.CLEAR) { walls++; if (!c.level().getBlockState(AvatarLife.world(m, part.x(), part.y(), part.z())).isAir()) stands++; }
            if (stands < walls * 0.9) return Result.fail("only " + stands + " of " + walls + " parts of the house stand");
            for (AvatarMind.Goal g : AvatarMind.Goal.values()) {
                if (g == AvatarMind.Goal.NETHER || g == AvatarMind.Goal.EXPLORE) continue;                        // both leave the meadow
                try { AvatarLife.trial(c, i, p, g, 40, () -> false); } catch (RuntimeException e) { return Result.fail(g + " threw " + e + " at " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : "?")); }
                if (!c.isAlive()) return Result.fail("it died of " + g);
            }
            String idle = work(c, i, p);
            if (!idle.isEmpty()) return Result.fail("nothing came of: " + idle);
            i.name = "Free";
            return Result.ok(AvatarHouse.NAMES[m.homeStyle] + " of " + plan.size() + " parts, " + stands + "/" + walls + " standing; every job came to something; in " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        });
    }

    /** Every base can be asked for: a hilly plot is levelled, it notices what it lacks and goes for it, builds with what it is given and leaves whole houses, watered fields, a pen and light. */
    private static Result base(MinecraftServer s) {
        StringBuilder all = new StringBuilder();
        for (int style = 0; style < AvatarHouse.KINDS; style++) {
            int kind = style;
            Result one = meadow(s, "avatar_base", kind == 0 ? 48 : 30, (p, i) -> {
                var level = s.overworld();
                CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
                if (c == null) return Result.fail("no body");
                var m = i.mind;
                var mid = p.blockPosition();
                for (var b : net.minecraft.core.BlockPos.betweenClosed(mid.offset(-30, 0, 4), mid.offset(30, 0, 30))) level.setBlock(b, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);      // a step in the ground
                for (var b : net.minecraft.core.BlockPos.betweenClosed(mid.offset(-30, -1, -30), mid.offset(30, -1, -6))) level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null) c.inventory.setItem(n, ItemStack.EMPTY);
                boolean mixed = kind % 2 == 1;                                          // half of them out of other blocks than oak and cobblestone
                net.minecraft.world.item.Item[] with = mixed ? new net.minecraft.world.item.Item[]{Items.SPRUCE_LOG, Items.BRICKS, Items.STONE_BRICKS, Items.WHITE_TERRACOTTA} : new net.minecraft.world.item.Item[]{Items.OAK_LOG, Items.COBBLESTONE, Items.OAK_LOG, Items.COBBLESTONE};
                for (net.minecraft.world.item.Item it : with) AvatarKit.store(c, new ItemStack(it, 64));
                String said = AvatarBase.request(p, c, i, kind, mid);
                if (i.order != AvatarRecords.Order.BASE || !m.hasHome() || m.homeStyle != AvatarHouse.HOMESTEAD + kind) return Result.fail("it did not set out: " + said);
                var plan = AvatarHouse.plan(m.homeStyle);
                var j = AvatarLife.job(i);
                boolean wood = false, stone = false;
                long t0 = System.nanoTime();
                if (kind == 0) {                                                       // the first one goes and gets it all by itself, for a while: trees round about, stone below
                    AvatarKit.use(c, Items.COBBLESTONE, AvatarKit.count(c, Items.COBBLESTONE) - 60);      // short of both
                    for (int x = -28; x <= 28; x += 8) for (int z : new int[]{-40, -26, 26, 40}) {
                        int y = AvatarHands.surface(level, mid.getX() + x, mid.getZ() + z).getY() - mid.getY();
                        for (var b : net.minecraft.core.BlockPos.betweenClosed(mid.offset(x - 1, y + 3, z - 1), mid.offset(x + 1, y + 5, z + 1))) level.setBlock(b, net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState(), 2);
                        for (int up = 0; up < 5; up++) level.setBlock(mid.offset(x, y + up, z), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 2);
                    }
                    for (var b : net.minecraft.core.BlockPos.betweenClosed(mid.offset(-48, -40, -48), mid.offset(48, -11, 48))) level.setBlock(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                    int[] came = new int[2];
                    int after = 0;
                    var did = new StringBuilder();
                    for (int n = 0; n < 120 && j.step < 8; n++) {
                        j.tired.clear();                                                // the clock of the world stands still here
                        j.planAt = 0;
                        m.mineAt = -1;                                                  // a new shaft each time: the ground of the test is only 40 deep
                        var g = AvatarBase.next(c, level, i, m, j, p);
                        if (g == null) continue;
                        int[] had = AvatarBase.have(c);
                        var lack = j.lack;
                        int was = m.built;
                        j.fails = AvatarLife.trial(c, i, p, g, 400, () -> g == AvatarMind.Goal.BUILD && j.lack != null) > 0 ? 0 : j.fails + 1;
                        int[] got = AvatarBase.have(c);
                        did.append(g).append(' ').append(got[0] - had[0]).append('/').append(got[1] - had[1]).append(' ').append(m.built).append(", ");
                        if (g == AvatarMind.Goal.WOOD) came[0] += Math.max(0, got[0] - had[0]);
                        if (g == AvatarMind.Goal.MINE) came[1] += Math.max(0, got[1] - had[1]);
                        if (g == AvatarMind.Goal.BUILD && lack == null && came[0] + came[1] > 0) after += m.built - was;
                    }
                    for (var b : net.minecraft.core.BlockPos.betweenClosed(mid.offset(-50, -42, -50), mid.offset(50, -13, 50))) if (!level.getBlockState(b).isAir()) level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                    if (came[0] < 16 || came[1] < 16 || after == 0 || m.built < plan.size()) return Result.fail("it fetched only " + came[0] + " planks of wood and " + came[1] + " stone, then built " + after + " parts: " + did + AvatarLife.stuck(c, i));
                    all.append("fetched ").append(came[0]).append(" wood, ").append(came[1]).append(" stone and built it all by itself; ");
                    j.lack = null;
                }
                for (int n = 0; n < 60 && m.built < plan.size(); n++) {
                    var g = AvatarBase.next(c, level, i, m, j, p);
                    if (j.lack == AvatarBase.Kind.WOOD) wood |= g == AvatarMind.Goal.WOOD || g == AvatarMind.Goal.CRAFT;
                    if (j.lack == AvatarBase.Kind.STONE) stone |= g == AvatarMind.Goal.MINE || g == AvatarMind.Goal.CRAFT || g == AvatarMind.Goal.WOOD;
                    if (j.lack == null) AvatarLife.trial(c, i, p, AvatarMind.Goal.BUILD, 400, () -> j.lack != null || m.built >= plan.size());
                    else for (net.minecraft.world.item.Item it : with) AvatarKit.store(c, new ItemStack(it, 64));                    // as if it had been out for it
                }
                String name = AvatarHouse.NAMES[m.homeStyle];
                if (m.built < plan.size()) return Result.fail("the " + name + " stopped at " + m.built + " of " + plan.size() + " at " + plan.get(m.built) + " lacking " + j.lack + ", " + AvatarLife.stuck(c, i));
                if (kind > 0 && !wood && !stone) return Result.fail("it never went for what it lacked");
                if (AvatarBase.have(c)[0] < 32) AvatarKit.store(c, new ItemStack(with[0], 32));      // its last trip for wood, see AvatarBase.next
                for (Object[] x : new Object[][]{{Items.WATER_BUCKET, 1}, {Items.WATER_BUCKET, 1}, {Items.GLASS, 24}, {Items.WHITE_WOOL, 3}, {Items.COAL, 16}, {Items.IRON_HOE, 1}, {Items.WHEAT_SEEDS, 64}, {Items.BEETROOT_SEEDS, 32}, {Items.HAY_BLOCK, 1}}) AvatarKit.store(c, new ItemStack((net.minecraft.world.item.Item) x[0], (int) x[1]));
                AvatarLife.trial(c, i, p, AvatarMind.Goal.BUILD, 700, () -> plan.stream().noneMatch(x -> x.role() == AvatarHouse.Role.LAMP && !AvatarBase.right(x.role(), level.getBlockState(AvatarLife.world(m, x.x(), x.y(), x.z())))));
                var order = i.order;
                i.order = AvatarRecords.Order.BASE;                                    // the admin's "hurry" while its own head is on: the two must not take the work from each other
                try { for (int n = 0; n < 3; n++) AvatarLife.hurry(c, i, p); } finally { i.order = order; }
                var beast = net.minecraft.world.entity.EntityType.SHEEP.create(level);
                var by = AvatarLife.world(m, 0, 1, -10);
                beast.moveTo(by.getX() + 0.5, AvatarHands.surface(level, by.getX(), by.getZ()).getY(), by.getZ() + 0.5);
                level.addFreshEntity(beast);
                AvatarLife.trial(c, i, p, AvatarMind.Goal.HERD, 200, beast::isPersistenceRequired);
                boolean penned = beast.isPersistenceRequired() && beast.blockPosition().closerThan(AvatarLife.world(m, AvatarHouse.PEN_X, 1, AvatarHouse.PEN_Z), 4);
                beast.discard();
                var wrong = new java.util.TreeMap<AvatarHouse.Role, Integer>();
                var kinds = new java.util.HashSet<net.minecraft.world.level.block.Block>();
                int crops = 0, cells = 0;
                var bare = new StringBuilder();
                for (var part : plan) {
                    var at = AvatarLife.world(m, part.x(), part.y(), part.z());
                    if (part.role() == AvatarHouse.Role.CLEAR || part.role() == AvatarHouse.Role.BREW || part.role() == AvatarHouse.Role.ENCHANT) continue;
                    if (!AvatarBase.right(part.role(), level.getBlockState(at))) wrong.merge(part.role(), 1, Integer::sum);
                    if (part.role() == AvatarHouse.Role.FIELD) { cells++; if (level.getBlockState(at.above()).getBlock() instanceof net.minecraft.world.level.block.CropBlock crop) { crops++; kinds.add(crop); } else bare.append(part.x()).append(',').append(part.z()).append(level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.FARMLAND) ? "f " : "d "); }
                }
                int off = wrong.values().stream().mapToInt(Integer::intValue).sum();
                if (off > plan.size() / 50 || wrong.getOrDefault(AvatarHouse.Role.LAMP, 0) > 1) return Result.fail("the " + name + " has " + off + " parts missing: " + wrong + ", lacks " + AvatarBase.lacks(level, m) + " " + AvatarLife.stuck(c, i));
                if (crops < cells * 0.8 || kinds.size() < 2) return Result.fail("only " + crops + " of " + cells + " cells are sown, bare " + bare + ", kinds " + kinds + " " + AvatarLife.stuck(c, i));
                if (!penned) return Result.fail("no sheep in the pen of the " + name + " " + AvatarLife.stuck(c, i));
                AvatarMind kept = AvatarMind.load(m.save());
                if (!kept.wished || !java.util.Arrays.equals(kept.palette, m.palette) || kept.then != m.then) return Result.fail("the base is lost in a save");
                all.append(name).append(' ').append(plan.size()).append(" parts of ").append(String.join("/", m.palette).replace("minecraft:", "")).append(off > 0 ? " missing " + wrong : "").append(", ").append(crops).append(" crops, ").append((System.nanoTime() - t0) / 1_000_000).append(" ms; ");
                return Result.ok("");
            });
            if (!one.ok()) return one;
        }
        return Result.ok(all.toString());
    }

    /** Gives it what each job needs and looks at what came of it in the world and in its bag. Returns the jobs that came to nothing. */
    private static String work(CloneEntity c, AvatarRoster.Individual i, net.minecraft.server.level.ServerPlayer p) {
        var level = (net.minecraft.server.level.ServerLevel) c.level();
        var m = i.mind;
        var home = net.minecraft.core.BlockPos.of(m.home);
        var mid = p.blockPosition();
        var far = mid.offset(home.getX() > mid.getX() ? -34 : 34, 0, home.getZ() > mid.getZ() ? -34 : 34);            // the corner away from the house
        for (var part : AvatarHouse.plan(m.homeStyle)) {
            var block = switch (part.role()) { case BREW -> net.minecraft.world.level.block.Blocks.BREWING_STAND; case ENCHANT -> net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE; case CHEST -> net.minecraft.world.level.block.Blocks.CHEST; case FURNACE -> net.minecraft.world.level.block.Blocks.FURNACE; case TABLE -> net.minecraft.world.level.block.Blocks.CRAFTING_TABLE; default -> null; };
            if (block != null) level.setBlock(AvatarLife.world(m, part.x(), part.y(), part.z()), block.defaultBlockState(), 2);
        }
        StringBuilder idle = new StringBuilder();
        java.util.function.BiConsumer<AvatarMind.Goal, java.util.function.BooleanSupplier> job = (g, done) -> {
            AvatarLife.trial(c, i, p, g, g == AvatarMind.Goal.MINE ? 500 : 260, done);                // the mine lies outside the fence of its homestead
            if (!done.getAsBoolean()) idle.append(g).append(" [").append(c.isAlive() ? "alive" : "dead").append(", last hurt by ").append(c.getLastDamageSource()).append(", house ").append(home.subtract(mid).toShortString()).append(" turned ").append(m.homeTurn)
                    .append(", mine ").append(net.minecraft.core.BlockPos.of(m.mine).subtract(mid).toShortString()).append(", stands ").append(c.blockPosition().subtract(mid).toShortString()).append(' ').append(AvatarLife.stuck(c, i).replaceAll("0 minecraft:air, ", "")).append("] ");
        };
        java.util.function.Consumer<Object[]> bag = all -> {
            for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null) c.inventory.setItem(n, ItemStack.EMPTY);
            for (int n = 0; n < all.length; n += 2) AvatarKit.store(c, new ItemStack((net.minecraft.world.item.Item) all[n], (int) all[n + 1]));
            AvatarPathService.syncGear(c);
        };
        java.util.function.Predicate<java.util.function.Predicate<ItemStack>> has = t -> { for (int n = 0; n < c.inventory.getContainerSize(); n++) if (t.test(c.inventory.getItem(n))) return true; return false; };

        bag.accept(new Object[]{Items.COOKED_BEEF, 8});
        m.run(AvatarMind.Need.FOOD, -80);
        job.accept(AvatarMind.Goal.EAT, () -> m.need(AvatarMind.Need.FOOD) > 50);
        m.run(AvatarMind.Need.REST, -90);
        job.accept(AvatarMind.Goal.SLEEP, () -> m.need(AvatarMind.Need.REST) > 40);
        c.stopSleeping();
        AvatarPathService.applyOrder(c, i);
        bag.accept(new Object[]{Items.OAK_LOG, 32, Items.COBBLESTONE, 64, Items.IRON_INGOT, 16, Items.COAL, 8});
        job.accept(AvatarMind.Goal.CRAFT, () -> has.test(s -> s.getItem() instanceof net.minecraft.world.item.PickaxeItem) && has.test(s -> s.is(Items.BUCKET)));
        bag.accept(new Object[]{Items.BEEF, 8, Items.COAL, 8});
        job.accept(AvatarMind.Goal.COOK, () -> has.test(s -> s.is(Items.COOKED_BEEF)));
        bag.accept(new Object[]{Items.LAPIS_LAZULI, 16, Items.IRON_PICKAXE, 1});
        m.xp = 6000;
        job.accept(AvatarMind.Goal.ENCHANT, () -> has.test(ItemStack::isEnchanted));
        bag.accept(new Object[]{Items.WATER_BUCKET, 1, Items.GLASS_BOTTLE, 3, Items.NETHER_WART, 4, Items.SUGAR, 4, Items.BLAZE_POWDER, 4});
        job.accept(AvatarMind.Goal.BREW, () -> has.test(s -> s.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.SWIFTNESS)));
        bag.accept(new Object[]{Items.ROTTEN_FLESH, 64, Items.FEATHER, 64, Items.FEATHER, 64});
        int full = 0;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) full += c.inventory.getItem(n).getCount();
        int before = full;
        job.accept(AvatarMind.Goal.STORE, () -> { int now = 0; for (int n = 0; n < c.inventory.getContainerSize(); n++) now += c.inventory.getItem(n).getCount(); return now < before; });
        bag.accept(new Object[]{Items.WATER_BUCKET, 1, Items.IRON_HOE, 1, Items.WHEAT_SEEDS, 32, Items.IRON_SHOVEL, 1});
        job.accept(AvatarMind.Goal.FARM, () -> { int n = 0; for (var b : net.minecraft.core.BlockPos.betweenClosed(home.offset(-20, -2, -20), home.offset(20, 3, 20))) if (level.getBlockState(b).is(net.minecraft.world.level.block.Blocks.WHEAT)) n++; return n > 4; });
        bag.accept(new Object[]{Items.IRON_PICKAXE, 1, Items.TORCH, 16});
        job.accept(AvatarMind.Goal.MINE, () -> AvatarKit.count(c, Items.COBBLESTONE) > 5);

        bag.accept(new Object[]{Items.IRON_AXE, 1});
        c.teleportTo(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
        var tree = far.offset(0, 0, 3);
        for (var b : net.minecraft.core.BlockPos.betweenClosed(tree.offset(-1, 3, -1), tree.offset(1, 5, 1))) level.setBlock(b, net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState(), 2);
        for (int y = 0; y < 5; y++) level.setBlock(tree.above(y), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 2);
        job.accept(AvatarMind.Goal.WOOD, () -> level.getBlockState(tree.above(4)).isAir() && AvatarKit.count(c, Items.OAK_LOG) > 3);
        for (int x = 0; x < 3; x++) level.setBlock(far.offset(x, 0, -3), net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE, 3), 2);
        job.accept(AvatarMind.Goal.FORAGE, () -> AvatarKit.count(c, Items.SWEET_BERRIES) > 1);
        for (var b : net.minecraft.core.BlockPos.betweenClosed(far.offset(-4, -3, -2), far.offset(-1, -1, 2))) level.setBlock(b, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2);
        bag.accept(new Object[]{Items.FISHING_ROD, 1});
        float knew = m.xp;
        job.accept(AvatarMind.Goal.FISH, () -> m.xp > knew);
        for (int n = 0; n < 5; n++) { var cow = net.minecraft.world.entity.EntityType.COW.create(level); cow.moveTo(far.getX() + 3, far.getY(), far.getZ() - 1 + n * 0.4); level.addFreshEntity(cow); }
        bag.accept(new Object[]{Items.IRON_SWORD, 1});
        job.accept(AvatarMind.Goal.HUNT, () -> c.getTarget() instanceof net.minecraft.world.entity.animal.Cow);
        c.setTarget(null);
        level.getEntitiesOfClass(net.minecraft.world.entity.animal.Cow.class, c.getBoundingBox().inflate(40)).forEach(net.minecraft.world.entity.Entity::discard);
        return idle.toString();
    }

    /** Hunting cuts the bond, peace ties it again, and nobody takes an avatar's skills. */
    private static Result grudge(MinecraftServer s) {
        return meadow(s, "avatar_grudge", 6, (p, i) -> {
            CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body");
            if (AvatarPathConfig.skillGuard() && (!AvatarGrudge.guarded(c) || AvatarGrudge.guarded(p))) return Result.fail("the wrong one is guarded");
            i.mind.grudge = AvatarMind.Grudge.PRIDE;
            i.mind.bond = -80;
            i.mind.neglect = AvatarPathConfig.grudgeMinutes() * 60 + 60;
            if (!i.mind.turns(AvatarPathConfig.grudgeMinutes())) return Result.fail("left alone for so long, it still does not mind");
            AvatarGrudge.start(s, p, i);
            if (!i.mind.hunting || p.getUUID().equals(c.getOwnerUUID())) return Result.fail("it is still its maker's");
            AvatarRoster.Individual kept = AvatarRoster.load(AvatarRoster.get(s).save(new CompoundTag(), s.registryAccess()), s.registryAccess()).find(p.getUUID(), i.id);
            if (kept == null || !kept.mind.hunting || kept.mind.grudge != AvatarMind.Grudge.PRIDE) return Result.fail("the grudge is lost in a save");
            AvatarGrudge.end(s, p, i, "pleased");
            if (i.mind.hunting || !p.getUUID().equals(c.getOwnerUUID()) || i.mind.grudge != AvatarMind.Grudge.NONE) return Result.fail("no peace");
            AvatarRoster.Individual quiet = new AvatarRoster.Individual();
            quiet.mind.neglect = 1_000_000;
            if (quiet.mind.turns(1)) return Result.fail("one without a grudge would hunt");
            return Result.ok("hunts, is kept in a save, makes peace, skills guarded");
        });
    }

    /** Every weapon at every quality exists, better costs more, and every art and summon is a real Tensura skill. */
    private static Result arms(MinecraftServer s) {
        StringBuilder list = new StringBuilder();
        for (int t = 1; t < AvatarLooks.WEAPONS.length; t++) {
            var kinds = new java.util.HashSet<net.minecraft.world.item.Item>();
            for (int q = 0; q < AvatarLooks.QUALITIES.length; q++) {
                ItemStack w = AvatarKit.weapon("HUMAN", AvatarLooks.weapon(t, q));
                if (w.isEmpty()) return Result.fail("no " + AvatarLooks.WEAPONS[t] + " of quality " + q);
                kinds.add(w.getItem());
                if (q > 0 && AvatarPathConfig.weaponPrice(AvatarLooks.weapon(t, q)) <= AvatarPathConfig.weaponPrice(AvatarLooks.weapon(t, q - 1))) return Result.fail("better does not cost more");
            }
            if (kinds.size() < 3) return Result.fail(AvatarLooks.WEAPONS[t] + " has only " + kinds);
            list.append(AvatarLooks.WEAPONS[t]).append(' ').append(kinds.size()).append(", ");
        }
        var arts = new java.util.HashSet<String>();
        for (var l : java.util.List.of(AvatarArts.BLADE, AvatarArts.FIST, AvatarArts.FAR, AvatarArts.RAISE)) arts.addAll(l);
        for (String o : java.util.List.of("Necromancer", "Sorcerer", "Druid")) for (int stage = 1; stage < 6; stage++) for (String f : java.util.List.of("HUMAN", "ELF", "LIZARDMAN")) arts.add(AvatarArts.summon(UUID.randomUUID(), f, o, stage));
        for (String a : arts) if (AvatarGrowth.skill("tensura:" + a) == null) return Result.fail("Tensura has no " + a);
        return Result.ok(list + "" + arts.size() + " arts and summons");
    }

    /** Each effect finds its bodies and goes out (nobody is near to see it). */
    private static Result show(MinecraftServer s) {
        return meadow(s, "avatar_show", 6, (p, i) -> {
            for (int k = 0; k < AvatarShow.NAMES.size(); k++) if (!AvatarShow.test(p, k)) return Result.fail(AvatarShow.NAMES.get(k) + " found no body");
            return Result.ok("seven effects sent");
        });
    }

    /** What one fighting avatar costs the server per tick, everything included (Tensura's brain, its skills, ours). The limit is far above the usual so a busy test machine does not fail it. */
    private static Result load(MinecraftServer s) {
        var level = s.overworld();
        var spawn = level.getSharedSpawnPos();
        var base = new net.minecraft.core.BlockPos(spawn.getX() + 40, 220, spawn.getZ() + 20);
        var floor = net.minecraft.core.BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, -1, 6));
        floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()));
        var p = SelfTests.standIn(level, "avatar_load", base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        AvatarRoster.get(s).clear(p.getUUID());
        var skills = SkillAPI.getSkillsFrom(p);
        var zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        try {
            var creator = NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
            creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            skills.learnSkill(creator);
            var held = AvatarPathService.held(p).orElse(null);
            if (held == null) return Result.fail("no skill held");
            var i = AvatarPathService.make(p, held, p.position().add(2, 0, 0), 1000, "HUMAN", x -> { x.essence = "ICE"; x.essenceStrength = 2; x.weapon = 1; });
            CloneEntity c = AvatarPathService.body(s, p.getUUID(), i);
            if (c == null) return Result.fail("no body");
            zombie.setNoAi(true);
            zombie.setInvulnerable(true);
            zombie.moveTo(c.getX(), c.getY(), c.getZ() + 3, 0, 0);
            level.addFreshEntity(zombie);
            c.setTarget(zombie);
            long took = 0;
            int warm = 100, ticks = 400;
            for (int n = 0; n < warm + ticks && c.isAlive(); n++) {
                long t0 = System.nanoTime();
                c.tickCount++;
                c.tick();
                if (n >= warm) took += System.nanoTime() - t0;
            }
            if (!c.isAlive()) return Result.fail("it died while it was measured");
            String cost = String.format(java.util.Locale.ROOT, "%.3f ms per tick", took / 1e6 / ticks);
            return took / 1e6 / ticks > 3 ? Result.fail("one avatar costs " + cost) : Result.ok("one fighting avatar costs " + cost);
        } finally {
            if (zombie != null) zombie.discard();
            AvatarPathService.clear(s, p.getUUID());
            skills.forgetSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
            floor.forEach(b -> level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        }
    }

    /** The Soul Forge: nothing without the price, another player's soul is refused, and the price is taken once. */
    private static Result forge(MinecraftServer s) {
        if (!com.newuniverse.nusmp.avatar.AvatarSoulForgeConfig.evolveAtForge()) return Result.ok("skipped: evolveAtForge is off");
        if (com.newuniverse.nusmp.avatar.AvatarConfig.enabled() && !com.newuniverse.nusmp.avatar.item.GenesisCoreDrops.dropping()) return Result.fail("no boss drops the cores the forge asks for");
        var p = SelfTests.standIn(s.overworld(), "avatar_forge", 0.5, 100, 0.5);
        var skills = SkillAPI.getSkillsFrom(p);
        var base = NUSkills.BOOK_MAKER.get();
        var ult = NUSkills.ALL_FICTION.get();
        var core = com.newuniverse.nusmp.avatar.item.AvatarItems.coreStack();
        try {
            p.getInventory().clearContent();
            skills.forgetSkill(ult.getRegistryName());
            var mine = base.createDefaultInstance();
            mine.getOrCreateTag().putBoolean("NoMagiculeCost", true);
            mine.setMastery(mine.getMaxMastery());
            skills.learnSkill(mine);
            EnergyHelper.setMaxMagicule(p, 50_000_000);
            TensuraStorages.getExistenceFrom(p).setMagicule(50_000_000);
            if (com.newuniverse.nusmp.skill.SoulForgeEvolution.ready(p, base, ult)) return Result.fail("it evolves away from the forge");
            com.newuniverse.nusmp.skill.SoulForgeEvolution.use(p, p.blockPosition());
            if (skills.getSkill(ult.getRegistryName()).isPresent()) return Result.fail("it evolved for nothing");
            p.setHealth(p.getMaxHealth());
            p.getInventory().add(core.copy());
            if (!com.newuniverse.nusmp.skill.SoulForgeEvolution.imbue(p, p.getInventory().getItem(0)) || p.getHealth() >= p.getMaxHealth()) return Result.fail("no soul was given");
            com.newuniverse.nusmp.skill.SoulForgeEvolution.use(p, p.blockPosition());
            if (skills.getSkill(ult.getRegistryName()).isPresent()) return Result.fail("it evolved without the offering");
            com.newuniverse.nusmp.skill.SoulForgeEvolution.supply(p);
            com.newuniverse.nusmp.skill.SoulForgeEvolution.use(p, p.blockPosition());
            if (skills.getSkill(ult.getRegistryName()).isEmpty()) return Result.fail("it did not evolve: " + com.newuniverse.nusmp.skill.SoulForgeEvolution.waiting(p));
            int cores = p.getInventory().countItem(core.getItem());
            if (cores != 1) return Result.fail("cores left: " + cores);
            String wrong = screen(s, p, skills);
            return wrong != null ? Result.fail(wrong) : Result.ok("refused, imbued, evolved, price taken once; the screen forges the chosen skill; God of Avatars only with its conditions");
        } finally {
            skills.forgetSkill(ult.getRegistryName());
            skills.forgetSkill(base.getRegistryName());
            p.getInventory().clearContent();
        }
    }

    /** The Soul Forge screen: what it shows, the soul given on it, the chosen skill (not the first), nothing away from a forge. Then God of Avatars: refused without its conditions, reached with them. Null = all right. */
    private static String screen(MinecraftServer s, net.minecraft.server.level.ServerPlayer p, io.github.manasmods.manascore.skill.api.Skills skills) {
        var level = s.overworld(); var at = new net.minecraft.core.BlockPos(1, 100, 1); var before = level.getBlockState(at);
        var first = NUSkills.ARGONAUT.get(); var chosen = NUSkills.BOOK_MAKER.get(); var creator = NUSkills.CREATOR_OF_AVATARS.get(); var god = NUSkills.GOD_OF_AVATARS.get();
        var menu = new Object() { void press(int kind, ManasSkill k, net.minecraft.core.BlockPos where) { p.tickCount += 10; com.newuniverse.nusmp.skill.SoulForgeMenu.act(p, new com.newuniverse.nusmp.skill.SoulForgeMenu.Act(kind, where, k.getRegistryName())); } };
        try {
            p.getInventory().clearContent();
            skills.forgetSkill(NUSkills.ALL_FICTION.get().getRegistryName());
            for (ManasSkill k : java.util.List.of(first, chosen)) { var i = k.createDefaultInstance(); i.getOrCreateTag().putBoolean("NoMagiculeCost", true); i.setMastery(i.getMaxMastery()); skills.learnSkill(i); }
            level.setBlockAndUpdate(at, com.newuniverse.nusmp.avatar.item.SoulForgeBlocks.SOUL_FORGE.get().defaultBlockState());
            p.getInventory().add(com.newuniverse.nusmp.avatar.item.AvatarItems.coreStack());
            p.setHealth(p.getMaxHealth());
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.GIVE, chosen, at);
            var v = com.newuniverse.nusmp.skill.SoulForgeMenu.view(p, at, true, null);
            if (v.cores() != 1 || v.empty() != 0) return "the screen did not give the soul: " + v;
            var row = v.rows().stream().filter(r -> r.from().equals(chosen.getRegistryName())).findFirst().orElse(null);
            if (row == null || row.mastery() != 100 || row.have() != 0 || v.rows().stream().noneMatch(r -> r.from().equals(first.getRegistryName()))) return "wrong rows: " + v.rows();
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.FORGE, chosen, at);
            if (skills.getSkill(chosen.getRegistryName()).isEmpty()) return "the screen forged without the offering";
            com.newuniverse.nusmp.skill.SoulForgeEvolution.supply(p);
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.FORGE, chosen, at.offset(40, 0, 0));
            if (skills.getSkill(NUSkills.ALL_FICTION.get().getRegistryName()).isPresent()) return "the screen forged away from a forge";
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.FORGE, chosen, at);
            if (skills.getSkill(NUSkills.ALL_FICTION.get().getRegistryName()).isEmpty()) return "the chosen skill did not evolve";
            if (skills.getSkill(first.getRegistryName()).isEmpty()) return "another skill evolved instead";

            var i = creator.createDefaultInstance(); i.getOrCreateTag().putBoolean("NoMagiculeCost", true); i.setMastery(i.getMaxMastery()); skills.learnSkill(i);
            com.newuniverse.nusmp.skill.SoulForgeEvolution.supply(p);
            var o = AvatarRoster.get(s).owner(p.getUUID(), 0);
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.FORGE, creator, at);
            if (skills.getSkill(god.getRegistryName()).isPresent()) return "God of Avatars without the ladder and the avatar";
            o.bought.addAll(java.util.EnumSet.allOf(AvatarRules.Unlock.class));
            AvatarRoster.Individual a = new AvatarRoster.Individual(); a.id = UUID.randomUUID(); a.name = "Ash"; a.evolutions = 2; o.avatars.put(a.id, a);
            menu.press(com.newuniverse.nusmp.skill.SoulForgeMenu.FORGE, creator, at);
            return skills.getSkill(god.getRegistryName()).isEmpty() ? "God of Avatars refused with every condition met" : null;
        } finally {
            level.setBlockAndUpdate(at, before);
            for (ManasSkill k : java.util.List.of(first, NUSkills.HEROS_ARGONAUT.get(), creator, god)) skills.forgetSkill(k.getRegistryName());
            AvatarPathService.clear(s, p.getUUID());
        }
    }

    /** Growth that counts for evolution, requirements an avatar can meet, and an order that comes back after healing. */
    private static Result tune(MinecraftServer s) {
        var p = SelfTests.standIn(s.overworld(), "avatar_tune", 0.5, 100, 0.5);
        AvatarRoster roster = AvatarRoster.get(s);
        roster.clear(p.getUUID());
        try {
            CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
            EnergyHelper.setBaseMaxEP(c, 1000);
            AvatarGrowth.grow(c, 400, 5000);
            if (Math.abs(EnergyHelper.getBaseMaxEP(c) - 1400) > 1) return Result.fail("a kill gave " + (EnergyHelper.getBaseMaxEP(c) - 1000) + " of 400 EP");
            AvatarGrowth.grow(c, 9000, 5000);
            if (Math.abs(EnergyHelper.getBaseMaxEP(c) - 5000) > 1) return Result.fail("growth went to " + EnergyHelper.getBaseMaxEP(c) + ", the cap is 5000");

            AvatarRoster.Individual i = new AvatarRoster.Individual();
            i.id = UUID.randomUUID();
            i.name = "Ash";
            i.order = AvatarRecords.Order.GUARD;
            var o = roster.owner(p.getUUID(), 0);
            o.avatars.put(i.id, i);
            AvatarGrowth.deed(o, i, AvatarRules.Deed.BOSS, "minecraft:wither", 1);
            AvatarGrowth.deed(o, i, AvatarRules.Deed.BOSS, "minecraft:ender_dragon", 1);
            var boss = new io.github.manasmods.tensura.race.template.EvolutionRequirement.BossRequirement(2);
            if (AvatarGrowth.progress(p, i, c, null, boss) < 1) return Result.fail("two boss kills are " + AvatarGrowth.progress(p, i, c, null, boss) + " of two");

            AvatarPathService.wounds(s, p.getUUID(), i, 0.2);
            if (i.order != AvatarRecords.Order.RETREAT || i.resume != AvatarRecords.Order.GUARD) return Result.fail("hurt: " + i.order + " then " + i.resume);
            AvatarPathService.wounds(s, p.getUUID(), i, 0.5);
            AvatarRoster.Individual kept = AvatarRoster.load(roster.save(new CompoundTag(), s.registryAccess()), s.registryAccess()).find(p.getUUID(), i.id);
            if (kept.order != AvatarRecords.Order.RETREAT || kept.resume != AvatarRecords.Order.GUARD) return Result.fail("half healed and saved: " + kept.order + " then " + kept.resume);
            AvatarPathService.wounds(s, p.getUUID(), i, 0.9);
            if (i.order != AvatarRecords.Order.GUARD || i.resume != null) return Result.fail("healed: " + i.order + " then " + i.resume);

            i.persona = AvatarRecords.Persona.FIERCE;
            AvatarPathService.applyOrder(c, AvatarRecords.Order.FOLLOW);
            int plain = c.getBehaviour();
            i.order = AvatarRecords.Order.FOLLOW;
            AvatarPathService.applyOrder(c, i);
            if (c.getBehaviour() == plain) return Result.fail("a fierce avatar loses its temper when deployed");

            var long_ = new AvatarPathNet.Act("skill", 1, "tensura:abnormal_condition_resistance");
            var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            AvatarPathNet.Act.STREAM_CODEC.encode(buf, long_);
            if (!long_.equals(AvatarPathNet.Act.STREAM_CODEC.decode(buf))) return Result.fail("a long skill id does not fit the button packet");
            return Result.ok("growth, bosses, wounds, temper and long ids");
        } finally {
            roster.clear(p.getUUID());
        }
    }

    private static Result look(MinecraftServer s) {
        CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        AvatarRoster.Individual i = new AvatarRoster.Individual();
        i.family = AvatarRules.Family.ELF.name();
        i.hair = 2;
        i.size = 115;
        AvatarPathService.dress(c, i);
        if (Math.abs(c.getHeight() - 1.15f) > 0.001) return Result.fail("height " + c.getHeight());
        if (!"ELF".equals(AvatarPathService.look(c, i).family())) return Result.fail("an elf is not painted");
        i.style = AvatarLooks.Style.of(-1, 999, 4, 2, 1);          // out of range on purpose
        var sent = AvatarPathService.look(c, i);
        var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        AvatarPathNet.Look.STREAM_CODEC.encode(buf, sent);
        if (!sent.equals(AvatarPathNet.Look.STREAM_CODEC.decode(buf))) return Result.fail("the style does not survive the look packet");
        i.family = "NONE";
        if (!AvatarPathService.look(c, i).family().isEmpty()) return Result.fail("a race with no painted body must keep your skin");
        return Result.ok("height set, style sent, painted races only");
    }

    private static Result order(MinecraftServer s) {
        CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        for (var job : java.util.List.of(AvatarRecords.Order.TRAIN, AvatarRecords.Order.WORK)) {
            AvatarPathService.applyOrder(c, job);
            if (c.isOrderedToSit() || !c.isWandering()) return Result.fail(job + " does not stay around its spot");
        }
        AvatarPathService.applyOrder(c, AvatarRecords.Order.HOLD);
        if (!c.isOrderedToSit()) return Result.fail("hold did not stop the body");
        AvatarPathService.applyOrder(c, AvatarRecords.Order.GUARD);
        if (c.isOrderedToSit() || !c.isWandering() || c.getBehaviour() != 3) return Result.fail("guard: sit=" + c.isOrderedToSit() + " wander=" + c.isWandering() + " behaviour=" + c.getBehaviour());
        AvatarPathService.applyOrder(c, AvatarRecords.Order.RETREAT);
        if (c.isWandering() || c.getBehaviour() != 1) return Result.fail("retreat: wander=" + c.isWandering() + " behaviour=" + c.getBehaviour());
        AvatarPathService.applyOrder(c, AvatarRecords.Order.FOLLOW);
        if (c.isWandering() || c.isOrderedToSit() || c.getBehaviour() != 0) return Result.fail("follow did not reset the body");
        return Result.ok("hold, guard, retreat, follow");
    }

    private static Result body(MinecraftServer s) {
        CloneEntity a = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        a.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        a.setHealth(a.getMaxHealth() - 3);
        a.getPersistentData().putString(AvatarPathService.TAG, "stamp");
        a.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        AvatarRoster.Individual record = new AvatarRoster.Individual();
        AvatarPathService.snapshot(a, record);
        CompoundTag saved = record.body.copy();
        CloneEntity b = new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld());
        b.load(saved);
        if (!b.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.IRON_SWORD)) return Result.fail("the body lost its held item");
        if (!b.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)) return Result.fail("the body lost its worn armour");
        if (Math.abs(b.getHealth() - a.getHealth()) > 0.01) return Result.fail("the body healed in storage: " + b.getHealth() + " vs " + a.getHealth());
        if (!"stamp".equals(b.getPersistentData().getString(AvatarPathService.TAG))) return Result.fail("the body lost its stamp");
        return Result.ok("gear, wounds and stamp kept");
    }
}

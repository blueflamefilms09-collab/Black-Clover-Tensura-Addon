package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.SkillMsg;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.extra.BodyDoubleSkill;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Why: every change to an avatar goes through here, on the server only. The record ({@link AvatarRoster}) is the truth; the body is a Tensura {@link CloneEntity}
 * stamped with the record's generation, so an old copy left in an unloaded chunk is refused when it loads and one avatar never has two bodies.
 * Cost: nothing per tick beyond one body save per avatar per 5 seconds; every other call is one look up per loaded level.
 */
public final class AvatarPathService {
    private AvatarPathService() {}

    static final String TAG = "nusmpAvatar";
    static final int SNAPSHOT_EVERY = 100;

    public static boolean isAvatar(Entity e) {
        return e instanceof CloneEntity && e.getPersistentData().contains(TAG);
    }

    static void say(ServerPlayer p, String key, String fallback, Object... args) {
        tell(p, SkillMsg.t("avatarpath." + key, fallback, args));
    }

    /** On the action bar and, when a menu button caused it, on that menu too: the action bar is hidden behind an open screen. */
    static void tell(ServerPlayer p, Component what) {
        p.displayClientMessage(what, true);
        AvatarActions.note(p, what);
    }

    static AvatarRoster.Owner owner(ServerPlayer p) {
        AvatarRoster.Owner o = AvatarRoster.get(p.server).owner(p.getUUID(), System.currentTimeMillis());
        boolean god = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.GOD_OF_AVATARS.get().getRegistryName()).isPresent();
        if (god != o.god) {
            o.god = god;
            AvatarRoster.get(p.server).setDirty();
        }
        return o;
    }

    /** The avatar skill this entity holds: the God's, else the Creator's. */
    public static java.util.Optional<ManasSkillInstance> held(LivingEntity e) {
        var skills = SkillAPI.getSkillsFrom(e);
        var god = skills.getSkill(NUSkills.GOD_OF_AVATARS.get().getRegistryName());
        return god.isPresent() ? god : skills.getSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
    }

    private static double mastery(ManasSkillInstance instance) {
        return instance.getMaxMastery() <= 0 ? 0 : instance.getMastery() / instance.getMaxMastery();
    }

    /** How many avatars this player may own right now. */
    public static int places(ManasSkillInstance instance) {
        return AvatarRecords.places(mastery(instance), AvatarPathConfig.maxSlots(), AvatarPathConfig.fastTest());
    }

    public static int places(ManasSkillInstance instance, AvatarRoster.Owner o) {
        return AvatarRecords.places(o.bought, mastery(instance), o.god, AvatarPathConfig.maxSlots(), AvatarPathConfig.fastTest());
    }

    /** Health and attack of a body at a stage: a share of its maker's. */
    static void body(CloneEntity c, ServerPlayer p, int stage) {
        double share = AvatarRules.bodyShare(stage);
        share(c, p, Attributes.MAX_HEALTH, share);
        share(c, p, Attributes.ATTACK_DAMAGE, share);
        c.setHealth(c.getMaxHealth());
        c.getPersistentData().getCompound(TAG).putInt("stage", stage);
    }

    // ------------------------------------------------------------------ make
    /** A free spot for a body within 3 blocks of the owner, or null. */
    static Vec3 spot(ServerPlayer p) { return spot(p, 0); }

    /** The free spot after {@code skip} others, so a group does not stand in one block; the last one found when there are fewer. */
    static Vec3 spot(ServerPlayer p, int skip) {
        Vec3 last = null;
        AABB box = p.getType().getDimensions().makeBoundingBox(Vec3.ZERO);
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        BlockPos at = p.blockPosition();
        for (int r = 1; r <= 3; r++) {
            for (int step = 0; step < 8; step++) {
                Vec3 dir = look.yRot((float) (Math.PI / 4 * step));
                for (int dy : new int[]{0, 1, -1}) {
                    BlockPos b = BlockPos.containing(p.getX() + dir.x * r, at.getY() + dy, p.getZ() + dir.z * r);
                    Vec3 v = Vec3.atBottomCenterOf(b);
                    if (!p.level().getBlockState(b.below()).getCollisionShape(p.level(), b.below()).isEmpty()
                            && p.level().getFluidState(b).isEmpty() && p.level().noCollision(box.move(v))) {
                        last = v;
                        if (skip-- <= 0) return v;
                    }
                }
            }
        }
        return last;
    }

    /** A place to stand {@code far} blocks from {@code from} along the flat direction {@code way}, up to two blocks higher or lower; null when there is none. At most 5 look ups. */
    static Vec3 stand(ServerPlayer p, net.minecraft.server.level.ServerLevel level, Vec3 from, Vec3 way, double far) {
        AABB box = p.getType().getDimensions().makeBoundingBox(Vec3.ZERO);
        for (int dy : new int[]{0, 1, -1, 2, -2}) {
            BlockPos b = BlockPos.containing(from.x + way.x * far, from.y + 0.1 + dy, from.z + way.z * far);
            Vec3 v = Vec3.atBottomCenterOf(b);
            if (level.isLoaded(b) && !level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty() && level.getFluidState(b).isEmpty() && level.noCollision(box.move(v))) return v;
        }
        return null;
    }

    /** Where a new avatar is born: a few steps in front of its maker, so that they see it happen; else any free spot beside them. */
    static Vec3 birth(ServerPlayer p) {
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        for (int far = 4; far >= 2; far--) for (int turn : new int[]{0, 1, -1}) {
            Vec3 at = stand(p, p.serverLevel(), p.position(), look.yRot(turn * 0.6f), far);
            if (at != null && p.level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), at.add(0, 1.4, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) return at;
        }
        return spot(p);
    }

    /** For the admin's eyes and the screenshot run. */
    public static String lifeOf(AvatarRoster.Individual i) { return AvatarLife.describe(i); }
    public static BlockPos homeOf(AvatarRoster.Individual i) { return i.mind.hasHome() ? BlockPos.of(i.mind.home) : null; }

    static void face(CloneEntity c, Vec3 to) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(to.x - c.getX()), to.z - c.getZ()));
        c.setYRot(yaw);
        c.setYBodyRot(yaw);
        c.setYHeadRot(yaw);
    }

    /** Makes the body and its record. The magicule price is already paid; it becomes the avatar's own. */
    public static AvatarRoster.Individual make(ServerPlayer p, ManasSkillInstance instance, Vec3 at, double magicule) {
        return make(p, instance, at, magicule, AvatarRules.Family.HUMAN);
    }

    static AvatarRoster.Individual make(ServerPlayer p, ManasSkillInstance instance, Vec3 at, double magicule, AvatarRules.Family family) {
        return make(p, instance, at, magicule, family.name(), i -> { });
    }

    /** {@code setup} carries the creation screen's choices; it runs before anything is shown, shared or saved. */
    static AvatarRoster.Individual make(ServerPlayer p, ManasSkillInstance instance, Vec3 at, double magicule, String key,
                                        java.util.function.Consumer<AvatarRoster.Individual> setup) {
        AvatarRules.Family family = AvatarRaces.builtIn(key);
        AvatarRoster roster = AvatarRoster.get(p.server);
        AvatarRoster.Owner o = owner(p);
        AvatarRoster.Individual i = new AvatarRoster.Individual();
        i.id = UUID.randomUUID();
        i.birth = o.nextBirth++;
        i.name = AvatarMind.name(new java.util.Random(p.getRandom().nextLong()), AvatarRaces.family(key).name(), o.avatars.values().stream().map(a -> a.name).toList());
        CloneEntity c = BodyDoubleSkill.summonClone(instance, p, p.level(), magicule, magicule, CloneEntity.CopySkill.NONE, at);
        c.removeAllEffects();
        i.family = key;
        i.size = family == AvatarRules.Family.GOBLIN ? 85 : family == AvatarRules.Family.DWARF ? 92 : family == AvatarRules.Family.GIANT ? 115 : 100;
        setup.accept(i);
        AvatarGrowth.race(c, ResourceLocation.parse(AvatarRaces.id(key)));
        // plain clothes of its own; the owner's inventory is never copied
        c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
        c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        if (AvatarPathConfig.kit()) AvatarKit.give(c, key, i.weapon);
        var existence = TensuraStorages.getExistenceFrom(c);
        existence.setSkippingEPDrop(true);                       // killing an avatar is not an EP farm
        existence.markDirty();
        c.setCustomName(Component.literal(i.name));
        stamp(c, p.getUUID(), i);
        body(c, p, 1);
        c.getPersistentData().getCompound(TAG).putDouble("mastery", mastery(instance));
        i.out = true;
        AvatarGrowth.share(p, c, i);
        AvatarGrowth.birthTrait(p, c, o, i);
        List<String> gifts = new java.util.ArrayList<>(i.traits);
        gifts.addAll(i.skills);
        i.mind = AvatarMind.roll(new java.util.Random(p.getRandom().nextLong()), AvatarRaces.family(key).name(), AvatarLooks.OUTFITS[Math.floorMod(i.style.outfit(), AvatarLooks.OUTFITS.length)], gifts,
                AvatarLooks.WEAPONS[AvatarLooks.weaponType(i.weapon)], AvatarPathConfig.grudgeChance());
        AvatarArts.learn(c, i);
        dress(c, i);
        applyOrder(c, i);
        o.avatars.put(i.id, i);
        o.selected = i.id;
        snapshot(c, i);
        roster.setDirty();
        if (awake(o) > AvatarPathConfig.awake(o.god)) dismiss(p.server, p.getUUID(), i);   // born, and waiting its turn
        return i;
    }

    private static void share(CloneEntity c, ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double share) {
        AttributeInstance inst = c.getAttribute(a);
        if (inst == null) return;
        List.copyOf(inst.getModifiers()).forEach(inst::removeModifier);
        inst.setBaseValue((p.getAttributeValue(a) - AvatarExtras.lent(p, a)) * share);      // what an avatar lent you is not yours to share
    }

    private static void stamp(CloneEntity c, UUID owner, AvatarRoster.Individual i) {
        CompoundTag t = new CompoundTag();
        t.putUUID("owner", owner);
        t.putUUID("id", i.id);
        t.putInt("gen", i.generation);
        c.getPersistentData().put(TAG, t);
    }

    /**
     * Tensura saves a humanoid's gear from its inventory container and, on load, overwrites the equipment slots from it. Gear set straight into a slot would be lost, so it is
     * copied into the container. All slots are read first: every write to the container pushes the whole container back into the slots.
     */
    public static void syncGear(CloneEntity c) {
        var worn = new java.util.EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
        for (EquipmentSlot slot : c.getAvailableSlots()) worn.put(slot, c.getItemBySlot(slot));
        worn.forEach((slot, stack) -> c.inventory.setItem(c.getSlotId(slot), stack));
    }

    static void snapshot(CloneEntity c, AvatarRoster.Individual i) {
        syncGear(c);
        i.body = c.saveWithoutId(new CompoundTag());
        i.entity = c.getUUID();
        i.dimension = c.level().dimension().location().toString();
        i.pos = c.blockPosition().asLong();
        i.race = RaceAPI.getRaceFrom(c).getRace().map(r -> r.getRaceId().toString()).orElse(i.race);
    }

    // ------------------------------------------------------------------ deploy / dismiss
    /** The same avatar back beside its owner, with its wounds and gear. */
    public static boolean deploy(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual i, Vec3 at) {
        return deploy(p, instance, i, p.serverLevel(), at);
    }

    static boolean deploy(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual i, ServerLevel level, Vec3 at) {
        if (i.possessed || i.out && i.mind.hunting) return false;
        CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), level);
        c.load(i.body.copy());
        c.setUUID(UUID.randomUUID());
        c.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        c.setDeltaMovement(Vec3.ZERO);
        c.fallDistance = 0;
        c.setSkill(instance);
        i.generation++;
        i.out = true;
        i.landing = false;
        stamp(c, p.getUUID(), i);
        CompoundTag t = c.getPersistentData().getCompound(TAG);
        t.putInt("stage", AvatarRules.stage(i.evolutions));
        t.putDouble("mastery", mastery(instance));
        if (!level.addFreshEntity(c)) {
            i.out = false;
            return false;
        }
        AvatarGrudge.own(c, i, p);
        AvatarGrowth.share(p, c, i);
        AvatarArts.learn(c, i);
        applyOrder(c, i);
        dress(c, i);
        snapshot(c, i);
        AvatarRoster.get(p.server).setDirty();
        return true;
    }

    static AvatarPathNet.Look look(CloneEntity c, AvatarRoster.Individual i) {
        return look(c.getId(), i);
    }

    /** The same for a player who is inside the avatar. */
    static AvatarPathNet.Look look(int entity, AvatarRoster.Individual i) {
        return new AvatarPathNet.Look(entity, AvatarPathConfig.painted() && AvatarLooks.BODIES.containsKey(i.family) ? i.family : "", i.hair, i.eyes, i.race.isEmpty() ? AvatarRaces.id(i.family) : i.race, i.style);
    }

    /** Gives the body its height and tells whoever can see it how to draw it. */
    public static void dress(CloneEntity c, AvatarRoster.Individual i) {
        c.setHeight(i.size / 100f);
        c.setWidth(i.size * i.build / 10000f);
        c.refreshDimensions();
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(c, look(c, i));
    }

    /** The loaded body of a record, or null (stored, or in an unloaded chunk). One index look up per level. */
    public static CloneEntity body(MinecraftServer server, UUID owner, AvatarRoster.Individual i) {
        return i.mind.hunting ? null : loaded(server, owner, i);                    // one that hunts its maker answers to nobody
    }

    static CloneEntity loaded(MinecraftServer server, UUID owner, AvatarRoster.Individual i) {
        if (i.entity == null) return null;
        for (ServerLevel level : server.getAllLevels())
            if (level.getEntity(i.entity) instanceof CloneEntity c && matches(c, owner, i)) return c;
        return null;
    }

    /** A player's avatar by its number in the list, if it stands in the world; else null. */
    public static CloneEntity body(ServerPlayer p, int number) {
        var all = AvatarRoster.list(owner(p));
        return number < 1 || number > all.size() ? null : body(p.server, p.getUUID(), all.get(number - 1));
    }

    private static boolean matches(CloneEntity c, UUID owner, AvatarRoster.Individual i) {
        CompoundTag t = c.getPersistentData().getCompound(TAG);
        return t.hasUUID("id") && t.getUUID("id").equals(i.id) && t.getUUID("owner").equals(owner)
                && AvatarRecords.bodyIsCurrent(i.out, i.generation, t.getInt("gen"));
    }

    /** Stores the avatar whole, wherever it is. An unloaded body is stored from its last save; the copy left behind is refused when it loads. */
    public static void dismiss(MinecraftServer server, UUID owner, AvatarRoster.Individual i) {
        if (i.mind.hunting) return;
        CloneEntity c = body(server, owner, i);
        if (c != null) {
            AvatarFocus.leaving(server, c);
            ServerPlayer maker = server.getPlayerList().getPlayer(owner);
            if (maker != null) AvatarQuests.check(maker, i, c, (ServerLevel) c.level(), c.blockPosition());      // what it has just seen still counts
            if (!AvatarRoster.get(server).owner(owner, System.currentTimeMillis()).bought.contains(AvatarRules.Unlock.CARRY)) leaveBelongings(c);
            snapshot(c, i);
        }
        i.out = false;
        i.generation++;
        AvatarRoster.get(server).setDirty();
        if (c != null) c.discard();
    }

    /** Before the Carry step only the plain clothes go along: everything else stays where the body stood. */
    private static void leaveBelongings(CloneEntity c) {
        for (EquipmentSlot slot : c.getAvailableSlots()) {
            ItemStack s = c.getItemBySlot(slot);
            if (s.isEmpty() || s.is(Items.LEATHER_CHESTPLATE) || s.is(Items.LEATHER_LEGGINGS) || s.is(Items.LEATHER_BOOTS) || AvatarKit.own(s)) continue;
            c.spawnAtLocation(s.copy());
            c.setItemSlot(slot, ItemStack.EMPTY);
        }
        syncGear(c);
        for (ItemStack s : AvatarKit.empty(c)) if (!AvatarKit.own(s) || !AvatarKit.store(c, s)) c.spawnAtLocation(s);
    }

    /** The 30 s are over: the avatar is gone, its gear drops once (where it fell if that is loaded, else beside its maker) and the place closes for a while. */
    static void destroy(ServerPlayer p, AvatarRoster.Individual i) {
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition();
        ServerLevel fell = p.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, ResourceLocation.parse(i.dimension)));
        if (fell != null && fell.isLoaded(BlockPos.of(i.pos))) {
            level = fell;
            at = BlockPos.of(i.pos);
        }
        if (!i.body.isEmpty()) {
            CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), level);
            c.load(i.body.copy());
            for (ItemStack s : AvatarKit.empty(c)) net.minecraft.world.Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, s);
            for (EquipmentSlot slot : c.getAvailableSlots()) {
                ItemStack s = c.getItemBySlot(slot);
                if (!s.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, s.copy());
            }
        }
        i.pendingUntil = 0;
        i.body = new CompoundTag();
        i.lostUntil = System.currentTimeMillis() + AvatarPathConfig.lossMillis(owner(p).god);
        AvatarRoster.get(p.server).setDirty();
        say(p, "destroyed", "%s was destroyed. Its place opens again later.", i.name);
    }

    /** A killed avatar's remains become a vessel: the same one returns as a Wight. Uses one item of the vessel tag from the off hand. */
    static void vessel(ServerPlayer p, AvatarRoster.Individual i) {
        ItemStack held = p.getOffhandItem();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "avatar_vessel"));
        if (i.pendingUntil <= 0 || i.body.isEmpty()) return;
        if (!held.is(tag)) { say(p, "need_vessel", "Hold a vessel in your off hand: %s.", AvatarGrowth.example(tag)); return; }
        CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), p.level());
        c.load(i.body.copy());
        c.moveTo(p.position());
        AvatarGrowth.race(c, ResourceLocation.parse(AvatarRules.Family.WIGHT.baseRace));
        c.setHealth(c.getMaxHealth() / 2);
        i.family = AvatarRules.Family.WIGHT.name();
        i.evolutions = 0;
        syncGear(c);
        i.body = c.saveWithoutId(new CompoundTag());
        i.pendingUntil = 0;
        if (!p.hasInfiniteMaterials()) held.shrink(1);
        AvatarRoster.get(p.server).setDirty();
        say(p, "vessel", "%s returns in a new vessel.", i.name);
    }

    /** How many of this owner's avatars are out in the world (loaded or not). */
    public static int awake(AvatarRoster.Owner o) {
        return (int) o.avatars.values().stream().filter(i -> i.out).count();
    }

    /** Tensura's own subordinate commands. Guard watches the spot it was given and fights what attacks its side; Retreat comes to you and does not fight. */
    public static void applyOrder(CloneEntity c, AvatarRecords.Order order) {
        SubordinateHelper.setNeutral(c);
        switch (order) {
            case FOLLOW -> SubordinateHelper.setFollow(c);
            case HOLD -> SubordinateHelper.setStay(c);
            case GUARD, TRAIN, WORK -> {
                SubordinateHelper.setWander(c);
                c.setWanderPos(c.blockPosition());
                SubordinateHelper.setProtect(c);
            }
            case FREE, BASE -> {
                SubordinateHelper.setWander(c);
                c.setWanderPos(c.blockPosition());
                SubordinateHelper.setProtect(c);
            }
            case RETREAT -> {
                SubordinateHelper.setFollow(c);
                SubordinateHelper.setPassive(c);
            }
        }
    }

    /** Its order the way its persona carries it out: a fierce one attacks on its own, unless it was told to come home. */
    static void applyOrder(CloneEntity c, AvatarRoster.Individual i) {
        applyOrder(c, i.order);
        if (i.persona == AvatarRecords.Persona.FIERCE && i.order != AvatarRecords.Order.RETREAT) SubordinateHelper.setAggressive(c);
    }

    /** The 5 s look at its wounds: a calm one comes home when badly hurt and takes its order up again once healed. */
    static void wounds(MinecraftServer server, UUID owner, AvatarRoster.Individual i, double health) {
        ServerPlayer p = server.getPlayerList().getPlayer(owner);
        if (i.order != AvatarRecords.Order.RETREAT && i.persona.retreats(health)) {
            AvatarRecords.Order was = i.order;
            order(server, owner, i, AvatarRecords.Order.RETREAT);
            i.resume = was;
            if (p != null) say(p, "hurt_home", "%s is badly hurt and comes back to you.", i.name);
        } else if (i.resume != null && health >= AvatarRecords.HEALED) {
            order(server, owner, i, i.resume);
            if (p != null) say(p, "healed", "%s has recovered: %s", i.name, AvatarPathSkillOps.orderName(i.order));
        }
    }

    /** Renames an avatar, out or stored. False when the name is empty after cleaning. */
    static boolean rename(ServerPlayer p, AvatarRoster.Individual i, String raw) {
        String name = AvatarRecords.cleanName(raw);
        if (name == null) return false;
        var body = body(p.server, p.getUUID(), i);
        i.name = name;
        if (body != null) body.setCustomName(Component.literal(name));
        else if (!i.body.isEmpty()) i.body.putString("CustomName", Component.Serializer.toJson(Component.literal(name), p.registryAccess()));
        AvatarRoster.get(p.server).setDirty();
        return true;
    }

    /** Gives the order and applies it to the body if it is loaded (not while its owner steers it: it applies when they return). */
    public static void order(MinecraftServer server, UUID owner, AvatarRoster.Individual i, AvatarRecords.Order order) {
        i.order = order;
        i.resume = null;
        CloneEntity c = body(server, owner, i);
        if (c != null && !c.isStatic()) {
            if (c.isSleeping()) c.stopSleeping();
            applyOrder(c, i);
        }
        AvatarRoster.get(server).setDirty();
    }

    /** Removes every record and loaded body of an owner (admin). */
    public static int clear(MinecraftServer server, UUID owner) {
        AvatarRoster roster = AvatarRoster.get(server);
        ServerPlayer in = server.getPlayerList().getPlayer(owner);
        if (in != null) AvatarPossession.end(in, false);
        AvatarGod.forget(server, owner);
        int n = 0;
        for (AvatarRoster.Individual i : AvatarRoster.list(roster.owner(owner, System.currentTimeMillis()))) {
            i.mind.hunting = false;
            if (i.out) dismiss(server, owner, i);
            AvatarLife.forget(i.id);
            n++;
        }
        roster.clear(owner);
        return n;
    }

    public static String state(AvatarRoster.Individual i, long now) {
        if (i.possessed) return "possessed";
        if (i.pendingUntil > 0) return "dying, " + Math.max(1, (i.pendingUntil - now) / 1000) + " s";
        if (i.lost()) {
            long s = Math.max(1, (i.lostUntil - now) / 1000);
            return s >= 86_400 ? String.format(Locale.ROOT, "lost, %.1f days", s / 86_400.0) : "lost, " + s + " s";
        }
        if (i.landing) return "on its way";
        return i.out ? "out" : "stored";
    }

    /** The avatar the owner is looking at (within 8 blocks), or null. */
    static AvatarRoster.Individual lookedAt(ServerPlayer p, AvatarRoster.Owner o) {
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(8));
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.level(), p, eye, to, new AABB(eye, to).inflate(1), e -> isAvatar(e) && e.isAlive());
        if (hit == null) return null;
        CompoundTag t = hit.getEntity().getPersistentData().getCompound(TAG);
        return t.hasUUID("id") && t.getUUID("owner").equals(p.getUUID()) ? o.avatars.get(t.getUUID("id")) : null;
    }

    public static boolean eligible(ServerPlayer p) {
        if (SkillAPI.getSkillsFrom(p).getSkill(NUSkills.GOD_OF_AVATARS.get().getRegistryName()).isPresent()) return false;   // never both
        var bodyDouble = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath("tensura", "body_double"));
        return AvatarRules.canGetUnique(bodyDouble.isPresent() && bodyDouble.get().isMastered(p), EnergyHelper.getMaxEP(p));
    }

    static boolean has(LivingEntity e) {
        return held(e).isPresent();
    }
}

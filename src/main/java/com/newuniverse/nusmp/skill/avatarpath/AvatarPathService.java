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
        p.displayClientMessage(SkillMsg.t("avatarpath." + key, fallback, args), true);
    }

    static AvatarRoster.Owner owner(ServerPlayer p) {
        return AvatarRoster.get(p.server).owner(p.getUUID(), System.currentTimeMillis());
    }

    private static double mastery(ManasSkillInstance instance) {
        return instance.getMaxMastery() <= 0 ? 0 : instance.getMastery() / instance.getMaxMastery();
    }

    /** How many avatars this player may own right now. */
    public static int places(ManasSkillInstance instance) {
        return AvatarRecords.places(mastery(instance), AvatarPathConfig.maxSlots(), AvatarPathConfig.fastTest());
    }

    // ------------------------------------------------------------------ make
    /** A free spot for a body within 3 blocks of the owner, or null. */
    static Vec3 spot(ServerPlayer p) {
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
                            && p.level().getFluidState(b).isEmpty() && p.level().noCollision(box.move(v))) return v;
                }
            }
        }
        return null;
    }

    /** Makes the body and its record. The magicule price is already paid; it becomes the avatar's own. */
    public static AvatarRoster.Individual make(ServerPlayer p, ManasSkillInstance instance, Vec3 at, double magicule) {
        AvatarRoster roster = AvatarRoster.get(p.server);
        AvatarRoster.Owner o = owner(p);
        AvatarRoster.Individual i = new AvatarRoster.Individual();
        i.id = UUID.randomUUID();
        i.birth = o.nextBirth++;
        i.name = AvatarRecords.cleanName(p.getGameProfile().getName() + " " + i.birth);
        CloneEntity c = BodyDoubleSkill.summonClone(instance, p, p.level(), magicule, magicule, CloneEntity.CopySkill.NONE, at);
        c.removeAllEffects();
        RaceAPI.getRaceFrom(c).setRace(ResourceLocation.fromNamespaceAndPath("tensura", "human"), false);   // other races arrive with Customize (slice 4)
        double share = AvatarRules.bodyShare(1);
        share(c, p, Attributes.MAX_HEALTH, share);
        share(c, p, Attributes.ATTACK_DAMAGE, share);
        c.setHealth(c.getMaxHealth());
        // plain clothes of its own; the owner's inventory is never copied
        c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
        c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        var existence = TensuraStorages.getExistenceFrom(c);
        existence.setSkippingEPDrop(true);                       // killing an avatar is not an EP farm
        existence.markDirty();
        c.setCustomName(Component.literal(i.name));
        stamp(c, p.getUUID(), i);
        i.out = true;
        applyOrder(c, i.order);
        o.avatars.put(i.id, i);
        o.selected = i.id;
        snapshot(c, i);
        roster.setDirty();
        if (awake(o) > AvatarPathConfig.awake()) dismiss(p.server, p.getUUID(), i);   // born, and waiting its turn
        return i;
    }

    private static void share(CloneEntity c, ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double share) {
        AttributeInstance inst = c.getAttribute(a);
        if (inst == null) return;
        List.copyOf(inst.getModifiers()).forEach(inst::removeModifier);
        inst.setBaseValue(p.getAttributeValue(a) * share);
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
    static void syncGear(CloneEntity c) {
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
    }

    // ------------------------------------------------------------------ deploy / dismiss
    /** The same avatar back beside its owner, with its wounds and gear. */
    public static boolean deploy(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual i, Vec3 at) {
        CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), p.level());
        c.load(i.body.copy());
        c.setUUID(UUID.randomUUID());
        c.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        c.setDeltaMovement(Vec3.ZERO);
        c.fallDistance = 0;
        c.setSkill(instance);
        i.generation++;
        i.out = true;
        stamp(c, p.getUUID(), i);
        if (!p.level().addFreshEntity(c)) {
            i.out = false;
            return false;
        }
        applyOrder(c, i.order);
        snapshot(c, i);
        AvatarRoster.get(p.server).setDirty();
        return true;
    }

    /** The loaded body of a record, or null (stored, or in an unloaded chunk). One index look up per level. */
    public static CloneEntity body(MinecraftServer server, UUID owner, AvatarRoster.Individual i) {
        if (i.entity == null) return null;
        for (ServerLevel level : server.getAllLevels())
            if (level.getEntity(i.entity) instanceof CloneEntity c && matches(c, owner, i)) return c;
        return null;
    }

    private static boolean matches(CloneEntity c, UUID owner, AvatarRoster.Individual i) {
        CompoundTag t = c.getPersistentData().getCompound(TAG);
        return t.hasUUID("id") && t.getUUID("id").equals(i.id) && t.getUUID("owner").equals(owner)
                && AvatarRecords.bodyIsCurrent(i.out, i.generation, t.getInt("gen"));
    }

    /** Stores the avatar whole, wherever it is. An unloaded body is stored from its last save; the copy left behind is refused when it loads. */
    public static void dismiss(MinecraftServer server, UUID owner, AvatarRoster.Individual i) {
        CloneEntity c = body(server, owner, i);
        if (c != null) {
            AvatarFocus.leaving(server, c);
            snapshot(c, i);
        }
        i.out = false;
        i.generation++;
        AvatarRoster.get(server).setDirty();
        if (c != null) c.discard();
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
            case GUARD -> {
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

    /** Gives the order and applies it to the body if it is loaded (not while its owner steers it: it applies when they return). */
    public static void order(MinecraftServer server, UUID owner, AvatarRoster.Individual i, AvatarRecords.Order order) {
        i.order = order;
        CloneEntity c = body(server, owner, i);
        if (c != null && !c.isStatic()) applyOrder(c, order);
        AvatarRoster.get(server).setDirty();
    }

    /** Removes every record and loaded body of an owner (admin). */
    public static int clear(MinecraftServer server, UUID owner) {
        AvatarRoster roster = AvatarRoster.get(server);
        int n = 0;
        for (AvatarRoster.Individual i : AvatarRoster.list(roster.owner(owner, System.currentTimeMillis()))) {
            if (i.out) dismiss(server, owner, i);
            n++;
        }
        roster.clear(owner);
        return n;
    }

    public static String state(AvatarRoster.Individual i, long now) {
        if (i.lost()) {
            long s = Math.max(1, (i.lostUntil - now) / 1000);
            return s >= 86_400 ? String.format(Locale.ROOT, "lost, %.1f days", s / 86_400.0) : "lost, " + s + " s";
        }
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
        var bodyDouble = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath("tensura", "body_double"));
        return AvatarRules.canGetUnique(bodyDouble.isPresent() && bodyDouble.get().isMastered(p), EnergyHelper.getMaxEP(p));
    }

    static boolean has(LivingEntity e) {
        return SkillAPI.getSkillsFrom(e).getSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName()).isPresent();
    }
}

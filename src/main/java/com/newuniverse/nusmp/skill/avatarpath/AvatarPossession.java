package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.subclass.ICloning;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

/**
 * Possession: Body Double plus Tensura's Possession, on your own avatar. Your body stays where it is (a still clone), you stand in the avatar's place with its gear,
 * health, strength and skills, and come back to your own inventory and spot. Everything needed to come back is kept in the player's own saved data, so it is
 * written in the same file as the inventory it replaces. Death of the possessed body kills the avatar, not you.
 */
public final class AvatarPossession {
    private AvatarPossession() {}

    private static final String KEY = "nusmpPossess", VESSEL = "nusmpVessel";
    private static final ResourceLocation MOD = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "avatar_possession");
    private static final List<Holder<Attribute>> STATS = List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.MOVEMENT_SPEED);

    /** Set while possession itself moves a player between dimensions: nobody follows that. Server thread only. */
    static boolean moving;

    /** The 5 s look at makers who are inside an avatar: what they see with its eyes is seen by it. */
    static void look(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            AvatarRoster.Individual i = inside(p);
            if (i != null) AvatarQuests.check(p, i, null, p.serverLevel(), p.blockPosition());
        }
    }

    private static CompoundTag record(Player p) {
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return persisted.contains(KEY, Tag.TAG_COMPOUND) ? persisted.getCompound(KEY) : null;
    }

    private static void write(Player p, CompoundTag r) {
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (r == null) persisted.remove(KEY);
        else persisted.put(KEY, r);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    public static boolean possessing(Player p) {
        return record(p) != null;
    }

    /** The avatar this player is inside, or null. */
    static AvatarRoster.Individual inside(ServerPlayer p) {
        CompoundTag r = record(p);
        return r == null ? null : AvatarRoster.get(p.server).find(p.getUUID(), r.getUUID("avatar"));
    }

    /** What your worn items add goes off at once (the game would do it a tick later), so the avatar's numbers are measured against your bare ones. */
    private static void bare(ServerPlayer p) {
        for (EquipmentSlot slot : EquipmentSlot.values())
            p.getItemBySlot(slot).forEachModifier(slot, (a, m) -> {
                AttributeInstance mine = p.getAttribute(a);
                if (mine != null) mine.removeModifier(m);
            });
    }

    // ------------------------------------------------------------------ in
    public static boolean start(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual i) {
        AvatarRoster roster = AvatarRoster.get(p.server);
        if (possessing(p) || !p.isAlive() || p.isSpectator()) return false;
        if (!i.out) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return false; }
        if (i.mind.hunting) { AvatarPathService.say(p, "refuses", "%s does not listen to you any more.", i.name); return false; }
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        if (o.projectUntil > 0) AvatarExtras.end(p, o);
        AvatarFocus.end(p.server, p.getUUID(), null);
        p.stopRiding();
        p.closeContainer();

        // the avatar leaves the world; from here its record holds it
        CloneEntity live = AvatarPathService.body(p.server, p.getUUID(), i);
        if (live != null) AvatarPathService.snapshot(live, i);
        ServerLevel there = level(p.server, i.dimension);
        if (there == null || i.body.isEmpty()) return false;
        CloneEntity body = new CloneEntity(HumanEntityTypes.CLONE.get(), there);
        body.load(i.body.copy());
        BlockPos at = BlockPos.of(i.pos);
        i.generation++;                                        // any copy still in an unloaded chunk is refused when it loads
        i.out = false;
        i.possessed = true;
        roster.setDirty();
        if (live != null) live.discard();                      // you are it now: nothing stays standing in its place
        List<ItemStack> bag = AvatarKit.empty(body);
        i.body = body.saveWithoutId(new CompoundTag());

        CloneEntity vessel = new CloneEntity(HumanEntityTypes.CLONE.get(), p.level());
        vessel.tame(p);
        vessel.setSkill(instance);
        vessel.setStatic(true);
        vessel.setCustomName(p.getName());
        vessel.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        vessel.getPersistentData().putUUID(VESSEL, p.getUUID());
        for (EquipmentSlot slot : vessel.getAvailableSlots()) {        // to be seen only: never in its bag, never dropped
            vessel.setItemSlot(slot, p.getItemBySlot(slot).copy());
            vessel.setDropChance(slot, 0);
        }

        CompoundTag r = new CompoundTag();
        r.putUUID("avatar", i.id);
        r.putUUID("vessel", vessel.getUUID());
        r.put("inventory", p.getInventory().save(new ListTag()));
        r.putInt("slot", p.getInventory().selected);
        r.putString("dimension", p.level().dimension().location().toString());
        r.putDouble("x", p.getX());
        r.putDouble("y", p.getY());
        r.putDouble("z", p.getZ());
        r.putFloat("yaw", p.getYRot());
        r.putFloat("pitch", p.getXRot());
        r.putFloat("health", p.getHealth());
        write(p, r);
        p.level().addFreshEntity(vessel);

        float share = body.getHealth() / Math.max(1, body.getMaxHealth());
        bare(p);
        for (Holder<Attribute> a : STATS) {
            AttributeInstance mine = p.getAttribute(a);
            // a clone needs twice a player's speed number to walk as fast as one
            double its = a == Attributes.MOVEMENT_SPEED ? ICloning.getConvertedMovementSpeed(body.getAttributeValue(a), false) : body.getAttributeValue(a);
            if (mine != null) mine.addOrUpdateTransientModifier(new AttributeModifier(MOD, its - p.getAttributeValue(a), AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance scale = p.getAttribute(Attributes.SCALE);
        if (scale != null) scale.addOrUpdateTransientModifier(new AttributeModifier(MOD, i.size / 100.0 - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        p.getInventory().clearContent();
        for (EquipmentSlot slot : body.getAvailableSlots())
            if (p.canUseSlot(slot)) p.setItemSlot(slot, body.getItemBySlot(slot).copy());
        for (ItemStack s : bag) if (!p.getInventory().add(s)) p.drop(s, false);
        land(p, there, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), p.getXRot());
        p.setHealth(Math.max(1, share * p.getMaxHealth()));
        ListTag lent = new ListTag();
        for (String id : AvatarGrowth.lend(p, i, body)) lent.add(StringTag.valueOf(id));
        r.put("lent", lent);
        write(p, r);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, AvatarPathService.look(p.getId(), i));
        AvatarShow.possess(p, vessel);
        AvatarPathService.say(p, "possessed", "You are %s. Press %s to return to your own body.", i.name, Component.keybind("key.anime_multiverse.avatar_return"));
        return true;
    }

    /** A teleport that carries no speed and no fall along. */
    private static void land(ServerPlayer p, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
        p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        moving = true;
        try { p.teleportTo(level, x, y, z, yaw, pitch); } finally { moving = false; }
        p.resetFallDistance();
        p.hurtMarked = true;
    }

    private static ServerLevel level(MinecraftServer server, String dimension) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimension)));
    }

    // ------------------------------------------------------------------ out
    /** Back into your own body. {@code killed} = the possessed body was struck down: the avatar goes to its 30 s of pending death. */
    public static void end(ServerPlayer p, boolean killed) {
        CompoundTag r = record(p);
        if (r == null) return;
        AvatarRoster roster = AvatarRoster.get(p.server);
        AvatarRoster.Individual i = roster.find(p.getUUID(), r.getUUID("avatar"));
        p.closeContainer();
        p.stopRiding();

        // what the body wears and holds goes back with the avatar; anything else goes into its bag, and what does not fit stays where it stands
        CloneEntity body = null;
        if (i != null && !i.body.isEmpty()) {
            body = new CloneEntity(HumanEntityTypes.CLONE.get(), p.serverLevel());
            body.load(i.body.copy());
            for (EquipmentSlot slot : body.getAvailableSlots()) {
                ItemStack s = p.canUseSlot(slot) ? p.getItemBySlot(slot) : ItemStack.EMPTY;
                body.setItemSlot(slot, s.copy());
                if (!s.isEmpty()) p.setItemSlot(slot, ItemStack.EMPTY);
            }
            body.setHealth(Math.max(1, p.getHealth() / Math.max(1, p.getMaxHealth()) * body.getMaxHealth()));
            AvatarPathService.syncGear(body);
            AvatarGrowth.grow(body, i.gain, AvatarRules.avatarEpCap(io.github.manasmods.tensura.util.EnergyHelper.getMaxEP(p), AvatarPathService.owner(p).god));
            i.gain = 0;
            body.moveTo(p.position());
            i.dimension = p.level().dimension().location().toString();
            i.pos = p.blockPosition().asLong();
        }
        for (int n = 0; n < p.getInventory().getContainerSize(); n++) {
            ItemStack s = p.getInventory().removeItemNoUpdate(n);
            if (!s.isEmpty() && (body == null || !AvatarKit.store(body, s))) net.minecraft.world.Containers.dropItemStack(p.level(), p.getX(), p.getY(), p.getZ(), s);
        }
        if (body != null) i.body = body.saveWithoutId(new CompoundTag());
        for (Holder<Attribute> a : STATS) {
            AttributeInstance mine = p.getAttribute(a);
            if (mine != null) mine.removeModifier(MOD);
        }
        AttributeInstance scale = p.getAttribute(Attributes.SCALE);
        if (scale != null) scale.removeModifier(MOD);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new AvatarPathNet.Look(p.getId(), "", 0, 0, "", AvatarLooks.Style.NONE));
        ListTag lent = r.getList("lent", Tag.TAG_STRING);
        for (int n = 0; n < lent.size(); n++) AvatarGrowth.forgetSkill(p, lent.getString(n));

        if (i != null) {
            i.possessed = false;
            if (killed) i.pendingUntil = System.currentTimeMillis() + AvatarRules.PENDING_DEATH_SECONDS * 1000L;
            else {
                var held = AvatarPathService.held(p);
                if (held.isPresent() && !i.body.isEmpty()) AvatarPathService.deploy(p, held.get(), i, p.position());    // it stays where you left it
            }
            roster.setDirty();
        }

        ServerLevel home = level(p.server, r.getString("dimension"));
        if (home == null) home = p.server.overworld();
        Entity vessel = home.getEntity(r.getUUID("vessel"));
        p.getInventory().load(r.getList("inventory", Tag.TAG_COMPOUND));
        p.getInventory().selected = r.getInt("slot");
        float health = r.getFloat("health");
        write(p, null);
        if (vessel != null) vessel.discard();                  // an unloaded one is refused when it loads
        land(p, home, r.getDouble("x"), r.getDouble("y"), r.getDouble("z"), r.getFloat("yaw"), r.getFloat("pitch"));
        p.setHealth(Math.max(1, Math.min(health, p.getMaxHealth())));
        p.inventoryMenu.broadcastChanges();
        if (killed && i != null) AvatarPathService.say(p, "dying", "%s has fallen. You have %s seconds to give it a vessel.", i.name, AvatarRules.PENDING_DEATH_SECONDS);
        else AvatarPathService.say(p, "focus_off", "You are back in your own body.");
    }

    // ------------------------------------------------------------------ events
    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.bus.api.EventPriority.LOW, (LivingDeathEvent e) -> {
            if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p) || !possessing(p)) return;
            e.setCanceled(true);
            p.setHealth(1);
            end(p, true);
        });
        // a blow to the body you left behind pulls you back into it
        bus.addListener((LivingIncomingDamageEvent e) -> {
            Entity v = e.getEntity();
            if (!v.getPersistentData().hasUUID(VESSEL) || v.getServer() == null) return;
            e.setCanceled(true);
            ServerPlayer p = v.getServer().getPlayerList().getPlayer(v.getPersistentData().getUUID(VESSEL));
            if (p == null || !possessing(p)) return;
            var source = e.getSource();
            // it was left standing: a drop, a tight spot or your own blow does not count as an attack on it
            if (source.is(DamageTypes.FALL) || source.is(DamageTypes.IN_WALL) || source.getEntity() == p) return;
            float amount = e.getAmount();
            end(p, false);
            AvatarPathService.say(p, "focus_hurt", "Your real body is being hurt!");
            p.hurt(source, amount);
        });
        bus.addListener((EntityJoinLevelEvent e) -> {
            Entity v = e.getEntity();
            if (e.getLevel().isClientSide() || !v.getPersistentData().hasUUID(VESSEL) || v.getServer() == null) return;
            ServerPlayer p = v.getServer().getPlayerList().getPlayer(v.getPersistentData().getUUID(VESSEL));
            CompoundTag r = p == null ? null : record(p);
            if (r == null || !r.getUUID("vessel").equals(v.getUUID())) e.setCanceled(true);
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) end(p, false); });
        // after a crash: come home, and free any avatar the roster still thinks you are inside
        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            end(p, false);
            AvatarRoster roster = AvatarRoster.get(p.server);
            for (AvatarRoster.Individual i : AvatarRoster.list(roster.owner(p.getUUID(), System.currentTimeMillis())))
                if (i.possessed) { i.possessed = false; roster.setDirty(); }
        });
        // the waiting body is not an inventory: anything handed to it would vanish with it
        bus.addListener((PlayerInteractEvent.EntityInteract e) -> { if (e.getTarget().getPersistentData().hasUUID(VESSEL)) e.setCanceled(true); });
        bus.addListener((PlayerInteractEvent.EntityInteractSpecific e) -> { if (e.getTarget().getPersistentData().hasUUID(VESSEL)) e.setCanceled(true); });
        bus.addListener((ServerStoppingEvent e) -> { for (ServerPlayer p : List.copyOf(e.getServer().getPlayerList().getPlayers())) end(p, false); });
    }
}

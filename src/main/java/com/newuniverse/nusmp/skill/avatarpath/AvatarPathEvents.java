package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.UUID;

/** What the world does to a body: loading, unloading, dying, the server stopping. All reads are of one record; nothing runs per tick. */
final class AvatarPathEvents {
    private AvatarPathEvents() {}

    private record Ref(MinecraftServer server, UUID owner, AvatarRoster.Individual avatar, int generation) {
        boolean current() { return AvatarRecords.bodyIsCurrent(avatar.out, avatar.generation, generation); }
    }

    private static Ref ref(Entity e) {
        if (!(e.level() instanceof ServerLevel level) || !AvatarPathService.isAvatar(e)) return null;
        CompoundTag t = e.getPersistentData().getCompound(AvatarPathService.TAG);
        if (!t.hasUUID("id") || !t.hasUUID("owner")) return null;
        AvatarRoster.Individual i = AvatarRoster.get(level.getServer()).find(t.getUUID("owner"), t.getUUID("id"));
        return i == null ? new Ref(level.getServer(), t.getUUID("owner"), new AvatarRoster.Individual(), -1) : new Ref(level.getServer(), t.getUUID("owner"), i, t.getInt("gen"));
    }

    /** Whoever starts to see an avatar is told how to draw it. */
    static void onTrack(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e) {
        Ref r = ref(e.getTarget());
        if (r != null && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, AvatarPathService.look(e.getTarget().getId(), r.avatar));
        if (e.getTarget() instanceof net.minecraft.server.level.ServerPlayer other && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) {
            AvatarRoster.Individual i = AvatarPossession.inside(other);
            if (i == null) i = AvatarExtras.worn(other);
            if (i != null) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, AvatarPathService.look(other.getId(), i));
        }
    }

    /** Its maker hands it something to eat or drink: it consumes it there and then. Sneak to do anything else with it in hand. */
    static void onFeed(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        Ref r = ref(e.getTarget());
        if (r == null || !r.current() || !r.owner.equals(e.getEntity().getUUID()) || e.getEntity().isSecondaryUseActive() || !AvatarKit.edible(e.getItemStack())) return;
        net.minecraft.world.item.ItemStack held = e.getItemStack();
        var food = e.getItemStack().get(net.minecraft.core.component.DataComponents.FOOD);
        if (food != null) r.avatar.mind.run(AvatarMind.Need.FOOD, food.nutrition() * 6);
        boolean hunts = r.avatar.mind.hunting;
        r.avatar.mind.please(food == null ? 2 : hunts ? 8 : 1);
        AvatarKit.eat((CloneEntity) e.getTarget(), r.avatar, e.getEntity().hasInfiniteMaterials() ? held.copy() : held);
        if (hunts && !r.avatar.mind.hunting) AvatarGrudge.end(r.server, (net.minecraft.server.level.ServerPlayer) e.getEntity(), r.avatar, "pleased");
        e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    /** Bodies on Follow come along when their maker goes to another dimension: they were at your heels, so they step through too. */
    static void onPortal(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || !AvatarPathConfig.enabled() || !AvatarPathConfig.followPortals() || AvatarPossession.moving || AvatarPossession.possessing(p)
                || !AvatarRoster.get(p.server).knows(p.getUUID())) return;
        com.newuniverse.nusmp.book.SpellRuntime.later(p.serverLevel(), 5, () -> follow(p, e.getFrom()));
    }

    private static void follow(net.minecraft.server.level.ServerPlayer p, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> from) {
        var held = AvatarPathService.held(p);
        if (held.isEmpty() || p.hasDisconnected() || !p.isAlive()) return;
        int n = 0;
        for (AvatarRoster.Individual i : AvatarRoster.list(AvatarPathService.owner(p))) {
            CloneEntity c = i.out && i.order == AvatarRecords.Order.FOLLOW ? AvatarPathService.body(p.server, p.getUUID(), i) : null;
            if (c == null || c.isStatic() || c.level().dimension() != from || c.level() == p.level()) continue;
            net.minecraft.world.phys.Vec3 at = AvatarPathService.spot(p, n++);
            AvatarPathService.snapshot(c, i);
            i.out = false;
            i.generation++;
            c.discard();
            AvatarPathService.deploy(p, held.get(), i, at == null ? p.position() : at);
        }
    }

    /** What an avatar eats or drinks counts for its evolution. */
    static void onEat(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) {
        Ref r = ref(e.getEntity());
        if (r == null || !r.current()) return;
        r.avatar.deeds.merge(AvatarGrowth.eaten(e.getItem().getItem()), 1, Integer::sum);
        AvatarRoster.get(r.server).setDirty();
    }

    /** A body that is not the record's current one (dismissed or replaced while unloaded) never comes back. */
    static void onJoin(EntityJoinLevelEvent e) {
        Ref r = ref(e.getEntity());
        if (r == null) return;
        if (!r.current()) e.setCanceled(true);
        else ((CloneEntity) e.getEntity()).setStatic(false);            // a body saved while it was being steered thinks for itself again
    }

    static void onLeave(EntityLeaveLevelEvent e) {
        Ref r = ref(e.getEntity());
        if (r == null || !r.current()) return;
        Entity.RemovalReason why = e.getEntity().getRemovalReason();
        if (why == Entity.RemovalReason.KILLED) return;                 // the death event did it
        AvatarPathService.snapshot((CloneEntity) e.getEntity(), r.avatar);
        if (why == Entity.RemovalReason.DISCARDED) {                    // Tensura removes a clone whose owner lost the skill: keep the avatar, stored
            r.avatar.out = false;
            r.avatar.generation++;
        }
        AvatarRoster.get(r.server).setDirty();
    }

    /** Killed: not gone yet. The body is kept for 30 s, in which its maker can give it a vessel; then it is destroyed ({@link AvatarPathService#destroy}). */
    static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled()) return;
        if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer fallen) AvatarGrudge.fell(fallen);
        if (e.getSource().getEntity() instanceof CloneEntity killer && AvatarPathService.isAvatar(killer) && killer.getServer() != null
                && !(e.getEntity() instanceof net.minecraft.world.entity.player.Player) && !(e.getEntity() instanceof net.minecraft.world.entity.OwnableEntity pet && pet.getOwnerUUID() != null)
                && !AvatarPathService.isAvatar(e.getEntity()))
            AvatarGrowth.kill(killer.getServer(), killer, e.getEntity());
        if (e.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p && e.getEntity() instanceof net.minecraft.world.entity.Mob mob
                && !AvatarPathService.isAvatar(mob) && !(mob instanceof net.minecraft.world.entity.OwnableEntity pet && pet.getOwnerUUID() != null)) {
            AvatarRoster.Individual inside = AvatarPossession.inside(p);
            if (inside != null) AvatarGrowth.possessedKill(p, inside, mob);
        }
        Ref r = ref(e.getEntity());
        if (r == null || !r.current()) return;
        CloneEntity c = (CloneEntity) e.getEntity();
        e.setCanceled(true);
        c.setHealth(1);
        AvatarFocus.leaving(r.server, c);
        var maker = r.server.getPlayerList().getPlayer(r.owner);
        if (r.avatar.mind.hunting || r.avatar.order == AvatarRecords.Order.FREE && AvatarPathConfig.life()) {      // beaten, or caught out by the world on its own: it lives, but what it carried lies there
            boolean beaten = r.avatar.mind.hunting;
            if (!beaten) for (var s : AvatarKit.empty(c)) if (!AvatarKit.own(s) || !AvatarKit.store(c, s)) c.spawnAtLocation(s);
            r.avatar.mind.hunting = false;
            c.removeAllEffects();
            c.setHealth(c.getMaxHealth() / 2);
            c.clearFire();
            r.avatar.order = AvatarRecords.Order.FOLLOW;
            r.avatar.mind.before = null;
            AvatarPathService.snapshot(c, r.avatar);
            r.avatar.out = false;
            r.avatar.generation++;
            AvatarLife.forget(r.avatar.id);
            AvatarRoster.get(r.server).setDirty();
            c.discard();
            if (maker != null && beaten) AvatarGrudge.end(r.server, maker, r.avatar, "yields");
            else if (maker != null) AvatarPathService.say(maker, "fell_free", "%s fell at %s %s %s and lost what it carried. It is stored: call it when you want it back.", r.avatar.name, c.getBlockX(), c.getBlockY(), c.getBlockZ());
            return;
        }
        AvatarPathService.snapshot(c, r.avatar);
        r.avatar.out = false;
        r.avatar.generation++;
        r.avatar.pendingUntil = System.currentTimeMillis() + AvatarRules.PENDING_DEATH_SECONDS * 1000L;
        AvatarRoster.get(r.server).setDirty();
        c.discard();
        var p = r.server.getPlayerList().getPlayer(r.owner);
        if (p != null) AvatarPathService.say(p, "dying", "%s has fallen. You have %s seconds to give it a vessel.", r.avatar.name, AvatarRules.PENDING_DEATH_SECONDS);
    }

    /** A stop may not fire leave events: save every loaded body into its record first. */
    static void onStopping(ServerStoppingEvent e) {
        AvatarLanding.stop();
        AvatarLife.stop();
        AvatarGrudge.stop();
        for (ServerLevel level : e.getServer().getAllLevels())
            for (Entity entity : level.getAllEntities()) {
                Ref r = ref(entity);
                if (r != null && r.current()) {
                    AvatarPathService.snapshot((CloneEntity) entity, r.avatar);
                    AvatarRoster.get(e.getServer()).setDirty();
                }
            }
    }
}

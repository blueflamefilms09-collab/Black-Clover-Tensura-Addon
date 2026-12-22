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

    /** Destroyed: gone for good (its gear drops once, by Tensura's own death), the place opens later. Pending death and the vessel change are slice 5. */
    static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled()) return;
        Ref r = ref(e.getEntity());
        if (r == null || !r.current()) return;
        AvatarPathService.syncGear((CloneEntity) e.getEntity());   // so that all of it drops
        r.avatar.out = false;
        r.avatar.generation++;
        r.avatar.lostUntil = AvatarRecords.lostUntil(System.currentTimeMillis(), AvatarPathConfig.fastTest());
        r.avatar.body = new CompoundTag();
        AvatarRoster.get(r.server).setDirty();
        var p = r.server.getPlayerList().getPlayer(r.owner);
        if (p != null) AvatarPathService.say(p, "destroyed", "%s was destroyed. Its place opens again later.", r.avatar.name);
    }

    /** A stop may not fire leave events: save every loaded body into its record first. */
    static void onStopping(ServerStoppingEvent e) {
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

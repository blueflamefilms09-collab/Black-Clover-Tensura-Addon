package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Focus: the owner sees through one avatar and steers it, without any swap. The server moves the body from the owner's keys; only the client's camera is pointed at it, so the
 * real body stays where it stands and can be hurt. Its AI is off meanwhile and its order resumes on return. Cost: one look up per focused player per tick; one short ray per swing
 * (at most one a second). Server thread only.
 */
public final class AvatarFocus {
    private AvatarFocus() {}

    private static final class Session {
        UUID avatar, body;
        ResourceKey<Level> dimension;
        AvatarPathNet.Input input;
        long inputAt, swingAt, hurtAt;
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    /** When the last focus started, so the key cannot be hammered. */
    private static final Map<UUID, Long> STARTED = new HashMap<>();
    private static final double REACH = 3.5, WALK = 0.25, RUN = 0.33;

    public static boolean focused(UUID player) { return SESSIONS.containsKey(player); }

    public static boolean start(ServerPlayer p, AvatarRoster.Individual i) {
        long now = p.server.getTickCount();
        Long last = STARTED.get(p.getUUID());
        if (p.isSpectator() || !p.isAlive() || (last != null && now - last < AvatarRules.FOCUS_GUARD_TICKS)) return false;
        end(p.server, p.getUUID(), null);
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        int range = AvatarPathConfig.focusRange();
        if (c == null || c.level() != p.level() || c.distanceToSqr(p) > (double) range * range) {
            AvatarPathService.say(p, "focus_far", "%s is too far to focus on (%s blocks at most).", i.name, range);
            return false;
        }
        Session s = new Session();
        s.avatar = i.id;
        s.body = c.getUUID();
        s.dimension = c.level().dimension();
        SESSIONS.put(p.getUUID(), s);
        STARTED.put(p.getUUID(), now);
        c.getNavigation().stop();
        c.setTarget(null);
        c.setOrderedToSit(false);
        c.setInSittingPose(false);
        c.setStatic(true);
        p.connection.send(new ClientboundSetCameraPacket(c));
        PacketDistributor.sendToPlayer(p, new AvatarPathNet.Focus(c.getId()));
        AvatarPathService.say(p, "focus_on", "You see through %s. Press %s to return.", i.name, Component.keybind("key.anime_multiverse.avatar_return"));
        return true;
    }

    /** Ends a session: the body thinks again and takes its order up, the camera goes home. {@code why} null = the owner asked. */
    public static void end(MinecraftServer server, UUID player, String why) {
        Session s = SESSIONS.remove(player);
        if (s == null) return;
        CloneEntity c = find(server, s);
        if (c != null) {
            c.setStatic(false);
            AvatarRoster.Individual i = AvatarRoster.get(server).find(player, s.avatar);
            if (i != null && c.isAlive()) AvatarPathService.applyOrder(c, i.order);
        }
        ServerPlayer p = server.getPlayerList().getPlayer(player);
        if (p == null || p.connection == null) return;
        p.connection.send(new ClientboundSetCameraPacket(p));
        PacketDistributor.sendToPlayer(p, new AvatarPathNet.Focus(-1));
        if ("lost".equals(why)) AvatarPathService.say(p, "focus_lost", "The link broke. You are back in your own body.");
        else AvatarPathService.say(p, "focus_off", "You are back in your own body.");
    }

    /** A body is about to be removed: whoever steers it comes back first. */
    static void leaving(MinecraftServer server, CloneEntity c) {
        for (var e : new ArrayList<>(SESSIONS.entrySet()))
            if (e.getValue().body.equals(c.getUUID())) end(server, e.getKey(), "lost");
    }

    static void input(ServerPlayer p, AvatarPathNet.Input in) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || !Float.isFinite(in.yaw()) || !Float.isFinite(in.pitch())) return;
        s.input = in;
        s.inputAt = p.server.getTickCount();
    }

    private static CloneEntity find(MinecraftServer server, Session s) {
        var level = server.getLevel(s.dimension);
        return level != null && level.getEntity(s.body) instanceof CloneEntity c ? c : null;
    }

    private static void tick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty()) return;
        MinecraftServer server = e.getServer();
        double leash = AvatarPathConfig.focusRange() + 8.0;
        for (var entry : new ArrayList<>(SESSIONS.entrySet())) {
            Session s = entry.getValue();
            ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
            CloneEntity c = find(server, s);
            if (p == null || !p.isAlive() || p.isSpectator() || c == null || !c.isAlive() || p.level() != c.level() || p.distanceToSqr(c) > leash * leash || !AvatarPathConfig.enabled()) {
                end(server, entry.getKey(), "lost");
                continue;
            }
            if (s.input != null && server.getTickCount() - s.inputAt <= 10) drive(p, c, s, server.getTickCount());
        }
    }

    private static void drive(ServerPlayer p, CloneEntity c, Session s, long now) {
        float yaw = Mth.wrapDegrees(s.input.yaw()), pitch = Mth.clamp(s.input.pitch(), -90, 90);
        int keys = s.input.keys();
        int ahead = ((keys & AvatarPathNet.FORWARD) != 0 ? 1 : 0) - ((keys & AvatarPathNet.BACK) != 0 ? 1 : 0);
        int side = ((keys & AvatarPathNet.LEFT) != 0 ? 1 : 0) - ((keys & AvatarPathNet.RIGHT) != 0 ? 1 : 0);
        c.setYHeadRot(yaw);
        c.setXRot(pitch);
        if (ahead != 0 || side != 0) {
            Vec3 dir = new Vec3(side, 0, ahead).normalize().yRot(-yaw * Mth.DEG_TO_RAD);
            double speed = ((keys & AvatarPathNet.SPRINT) != 0 ? RUN : WALK) / Math.max(0.05, c.getAttributeValue(Attributes.MOVEMENT_SPEED));
            c.getMoveControl().setWantedPosition(c.getX() + dir.x, c.getY(), c.getZ() + dir.z, speed);
        } else {
            c.setYRot(yaw);
            c.setYBodyRot(yaw);
        }
        if ((keys & AvatarPathNet.JUMP) != 0) c.getJumpControl().jump();
        if ((keys & AvatarPathNet.ATTACK) != 0 && now - s.swingAt >= 20) {
            s.swingAt = now;
            swing(p, c, Vec3.directionFromRotation(pitch, yaw));
        }
    }

    /** The avatar's own blow, checked at its place: its reach and its eyes. */
    private static void swing(ServerPlayer owner, CloneEntity c, Vec3 look) {
        c.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        Vec3 eye = c.getEyePosition(), to = eye.add(look.scale(REACH));
        var hit = ProjectileUtil.getEntityHitResult(c.level(), c, eye, to, new AABB(eye, to).inflate(1), t -> mayHit(owner, t));
        if (hit != null && c.hasLineOfSight(hit.getEntity())) c.doHurtTarget(hit.getEntity());
    }

    private static boolean mayHit(ServerPlayer owner, Entity t) {
        if (!(t instanceof LivingEntity l) || !l.isAlive() || t == owner) return false;
        if (t instanceof Player other) return owner.server.isPvpAllowed() && owner.canHarmPlayer(other);
        return !(t instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID()));   // never your own avatars or pets
    }

    // ------------------------------------------------------------------ the real body does nothing through the far camera
    private static <E extends ICancellableEvent> void block(E event, Player player) {
        if (player instanceof ServerPlayer && SESSIONS.containsKey(player.getUUID())) event.setCanceled(true);
    }

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(AvatarFocus::tick);
        bus.addListener((AttackEntityEvent e) -> block(e, e.getEntity()));
        bus.addListener((PlayerInteractEvent.EntityInteract e) -> block(e, e.getEntity()));
        bus.addListener((PlayerInteractEvent.EntityInteractSpecific e) -> block(e, e.getEntity()));
        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> block(e, e.getEntity()));
        bus.addListener((PlayerInteractEvent.RightClickItem e) -> block(e, e.getEntity()));
        bus.addListener((PlayerInteractEvent.LeftClickBlock e) -> block(e, e.getEntity()));
        bus.addListener((BlockEvent.BreakEvent e) -> block(e, e.getPlayer()));
        bus.addListener((LivingDamageEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            Session s = SESSIONS.get(p.getUUID());
            if (s == null || p.server.getTickCount() - s.hurtAt < 20) return;
            s.hurtAt = p.server.getTickCount();
            AvatarPathService.say(p, "focus_hurt", "Your real body is being hurt!");
        });
        // without Mind Hub, what the steered body suffers reaches your mind as a short sickness
        bus.addListener((LivingDamageEvent.Post e) -> {
            if (!AvatarPathService.isAvatar(e.getEntity()) || e.getEntity().getServer() == null) return;
            for (var entry : SESSIONS.entrySet()) {
                if (!entry.getValue().body.equals(e.getEntity().getUUID())) continue;
                ServerPlayer p = e.getEntity().getServer().getPlayerList().getPlayer(entry.getKey());
                if (p != null && !AvatarPathService.owner(p).bought.contains(AvatarRules.Unlock.MIND_HUB))
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 60, 0, false, false));
            }
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) end(p.server, p.getUUID(), null);
            STARTED.remove(e.getEntity().getUUID());
        });
        bus.addListener((ServerStoppingEvent e) -> {
            for (UUID id : new ArrayList<>(SESSIONS.keySet())) end(e.getServer(), id, null);
            STARTED.clear();
        });
    }
}

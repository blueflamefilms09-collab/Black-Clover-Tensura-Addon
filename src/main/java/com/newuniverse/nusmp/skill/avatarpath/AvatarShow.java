package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.perf.PerfBudgets;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The seven effects of the avatar skill, server side: which bodies take part and where. One packet for each use of a power (two when its ends are far apart), to the players within {@link #RANGE} blocks,
 * through the effect budget of the tick. Looks only: the power has already done its work, and each client draws it or not (its own setting avatarEffects).
 */
public final class AvatarShow {
    private AvatarShow() {}

    public static final int CREATE = 0, POSSESS = 1, PROJECT = 2, SWAP = 3, LEGION = 4, CONVERGE = 5, GOD = 6, MOST = 5;
    public static final List<String> NAMES = List.of("create", "possess", "project", "swap", "legion", "converge", "god");
    /** How long each one was filmed, and how long it plays in the game (ticks): what moves a player is quicker, for the player already stands at the other end. */
    public static final int[] FILMED = {112, 92, 84, 92, 112, 124, 170}, TICKS = {112, 60, 72, 60, 112, 124, 170};
    static final double RANGE = 72, APART = 20;

    static void create(ServerPlayer p, CloneEntity c) { send(p.serverLevel(), CREATE, p, p.position(), c.position(), List.of(c), List.of()); }

    static void project(ServerPlayer p) { send(p.serverLevel(), PROJECT, p, p.position(), p.position().add(ahead(p)), List.of(), List.of()); }

    /** {@code vessel} is the body the player left behind. */
    static void possess(ServerPlayer p, Entity vessel) { ends(POSSESS, vessel, p, vessel, p); }

    /** The player stands at the far end already, and the avatar where the player was. */
    static void swap(ServerPlayer p, CloneEntity c) { ends(SWAP, p, c, c, p); }

    /** {@code from} and {@code to} are the bodies that stand at the two ends now. */
    private static void ends(int kind, Entity main, Entity other, Entity from, Entity to) {
        Vec3 a = from.position(), b = to.position();
        if (from.level() == to.level() && a.distanceToSqr(b) < APART * APART) { send((ServerLevel) from.level(), kind, main, a, b, List.of(other), List.of()); return; }
        Vec3 way = from.level() == to.level() ? b.subtract(a).multiply(1, 0, 1).normalize().scale(6) : ahead(from).scale(6);
        if (way.lengthSqr() < 1) way = new Vec3(0, 0, 6);
        send((ServerLevel) from.level(), kind, main, a, a.add(way), List.of(other), List.of());
        send((ServerLevel) to.level(), kind, main, b.subtract(way), b, List.of(other), List.of());
    }

    static void legion(ServerPlayer p, List<CloneEntity> all) { if (!all.isEmpty()) send(p.serverLevel(), LEGION, p, p.position(), p.position().add(ahead(p)), all, List.of()); }

    static void converge(CloneEntity to, List<CloneEntity> all) { send((ServerLevel) to.level(), CONVERGE, to, to.position(), to.position().add(ahead(to)), all, List.of()); }

    /** Every self the player ever made stands round them, out in the world or not. */
    static void god(ServerPlayer p) {
        List<AvatarPathNet.Look> looks = new ArrayList<>();
        for (AvatarRoster.Individual i : AvatarRoster.list(AvatarPathService.owner(p))) if (looks.size() < MOST) looks.add(AvatarPathService.look(-1, i));
        send(p.serverLevel(), GOD, p, p.position(), p.position().add(ahead(p)), List.of(), looks);
    }

    private static Vec3 ahead(Entity e) { return Vec3.directionFromRotation(0, e.getYRot()); }

    private static void send(ServerLevel level, int kind, Entity main, Vec3 from, Vec3 to, List<? extends Entity> others, List<AvatarPathNet.Look> looks) {
        if (!PerfBudgets.effectPacket(level.getGameTime())) return;
        int[] ids = others.stream().limit(MOST).mapToInt(Entity::getId).toArray();
        Vec3 mid = from.add(to).scale(0.5);
        PacketDistributor.sendToPlayersNear(level, null, mid.x, mid.y, mid.z, RANGE, new AvatarPathNet.Show(kind, main.getId(), from, to, ids, looks, level.random.nextLong()));
    }

    /** Plays one where the player stands and changes nothing: for the admin command and the screenshot run. False when it needs a body that is not there. */
    static boolean test(ServerPlayer p, int kind) {
        List<CloneEntity> near = new ArrayList<>();
        for (AvatarRoster.Individual i : AvatarRoster.list(AvatarPathService.owner(p))) {
            CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
            if (c != null && c.level() == p.level() && c.distanceToSqr(p) < 32 * 32) near.add(c);
        }
        if (kind != PROJECT && kind != GOD && near.isEmpty()) return false;
        switch (kind) {
            case CREATE -> create(p, near.getFirst());
            case POSSESS -> possess(p, near.getFirst());
            case PROJECT -> project(p);
            case SWAP -> swap(p, near.getFirst());
            case LEGION -> legion(p, near);
            case CONVERGE -> converge(near.getFirst(), near.subList(1, near.size()));
            default -> god(p);
        }
        return true;
    }
}

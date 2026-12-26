package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Why: the Juggernaut (7.36.0) comes out of a wall far from the party and crawls through the walls to a prey that got away. Both need the Dungeon Master's own rules for a place a body can stand
 * (loaded chunk, floor, no wall, no fire, never a Sanctuary room), which live in this package. Bounded: at most 24 tries far, 48 near; false (and the mob where it was) when none fits.
 */
public final class HuntSpots {
    private HuntSpots() {}

    /** Stands the mob in a room about {@code far} blocks from everybody, out of their sight when there is such a place. */
    public static boolean far(ServerLevel level, Mob mob, Sector s, List<? extends Player> party, double far, Random rnd) {
        PatrolGraph g = WandererDirector.graphOf(s);
        if (g.size() == 0) return false;
        List<double[]> points = new ArrayList<>();
        List<SpawnPicker.Eye> eyes = eyes(party);
        for (Player p : party) points.add(new double[] {p.getX(), p.getY(), p.getZ()});
        Vec3 was = mob.position();
        for (int i = 0; i < 4; i++) {
            int n = g.spawnNode(points, far, rnd);
            if (n < 0) break;
            SpawnPicker.LineOfSight sight = i > 1 || party.isEmpty() ? null : new LevelSight(level, party.get(0));
            if (EncounterSpawner.placeNear(level, mob, BlockPos.containing(g.node(n).x(), g.node(n).y(), g.node(n).z()), new EncounterSpawner.Rules(eyes, 16.0, Double.MAX_VALUE, sight, new int[] {6}), rnd)) return true;
        }
        mob.moveTo(was);
        return false;
    }

    /** Stands the mob 9 to 18 blocks from its prey, in any room of the floor a monster may enter. */
    public static boolean near(ServerLevel level, Mob mob, Sector s, Player prey, Random rnd) {
        Vec3 was = mob.position();
        for (int i = 0; i < 8; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 9 + rnd.nextDouble() * 9;
            BlockPos cell = BlockPos.containing(prey.getX() + Math.cos(a) * r, prey.getY(), prey.getZ() + Math.sin(a) * r);
            Room room = s.roomAt(cell);
            if (room != null && !Sanctuary.is(room.kind) && EncounterSpawner.placeNear(level, mob, cell, new EncounterSpawner.Rules(eyes(List.of(prey)), 7.0, 24.0, null, new int[] {6}), rnd)) return true;
        }
        mob.moveTo(was);
        return false;
    }

    private static List<SpawnPicker.Eye> eyes(List<? extends Player> party) {
        List<SpawnPicker.Eye> out = new ArrayList<>();
        for (Player p : party) out.add(new SpawnPicker.Eye(p.getX(), p.getEyeY(), p.getZ()));
        return out;
    }
}

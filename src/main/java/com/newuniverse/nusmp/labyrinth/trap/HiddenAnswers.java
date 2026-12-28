package com.newuniverse.nusmp.labyrinth.trap;

import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.labyrinth.dnd.DndConfig;
import com.newuniverse.nusmp.labyrinth.mega.Marker;
import com.newuniverse.nusmp.labyrinth.mega.MarkerKind;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.RoomKind;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Why (owner): reading the answer off the stone beside the plates is too easy. In the Mega-Dungeon the stone of a puzzle room is blank and its answer is carved, in two parts, on stones that stand
 * in other rooms of the same floor. They are placed on the first look at the blank stone and removed when the puzzle is solved. Never behind a puzzle door (no treasure rooms), and a floor
 * with no fitting place keeps the old readable stone, so a puzzle can always be solved. Cost: at most two blocks a puzzle, and at most {@link #TRIES} places looked at on a click.
 */
public final class HiddenAnswers {
    private HiddenAnswers() {}

    static final int PARTS = 2, TRIES = 8;

    /** The places of the answer stones of the puzzle at {@code home}, placing what is missing; empty when the answer stays on the stone itself. */
    static List<BlockPos> place(ServerLevel level, RiddleStoneBlockEntity home) {
        BlockPos at = home.getBlockPos();
        if (!DndConfig.get(DndConfig.HIDDEN_ANSWERS) || !MegaDungeon.in(level)) return List.of();
        Sector s = MegaDungeon.sectorAt(level, at);
        if (s == null) return List.of();
        List<BlockPos> places = spots(s, s.roomAt(at), at.asLong(), r -> true);
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos p : places.subList(0, Math.min(TRIES, places.size()))) {
            if (out.size() >= PARTS) break;
            if (isAnswerOf(level, p, at) || fits(level, p)) out.add(p);
        }
        for (int i = 0; i < out.size(); i++) {
            BlockPos p = out.get(i);
            if (!isAnswerOf(level, p, at)) DungeonGuard.internal(() -> level.setBlock(p, TrapRegistry.RIDDLE_STONE.get().defaultBlockState(), 3));
            if (level.getBlockEntity(p) instanceof RiddleStoneBlockEntity be) be.carve(at, home.state().sequence(), i, out.size());
        }
        return out;
    }

    /** One place in every other open room of the floor, in an order that is always the same for the same salt. Never a treasure room: those may lie behind a puzzle door. */
    public static List<BlockPos> spots(Sector s, Room own, long salt, Predicate<Room> ok) {
        Map<Integer, BlockPos> byRoom = new TreeMap<>();
        for (Marker m : s.markers) {
            if (m.kind() != MarkerKind.SPAWN) continue;
            Room r = s.roomAt(m.pos());
            if (r == null || r == own || r.kind != RoomKind.HALL && r.kind != RoomKind.SET_PIECE && r.kind != RoomKind.CAVERN || !ok.test(r)) continue;
            byRoom.put(r.id, m.pos());                                                          // the last one of a room: the floor key takes the first
        }
        List<BlockPos> places = new ArrayList<>(byRoom.values());
        Collections.shuffle(places, new Random(s.seed ^ salt));                                 // the same places every time, so a look never adds a second set
        return places;
    }

    /** Can a block stand here: air on solid ground? */
    public static boolean fits(ServerLevel level, BlockPos p) { return level.getBlockState(p).isAir() && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP); }

    private static boolean isAnswerOf(ServerLevel level, BlockPos p, BlockPos home) {
        return level.getBlockEntity(p) instanceof RiddleStoneBlockEntity be && home.equals(be.answers());
    }

    static void remove(ServerLevel level, BlockPos home, List<BlockPos> stones) {
        for (BlockPos p : stones) if (isAnswerOf(level, p, home)) DungeonGuard.internal(() -> level.setBlock(p, Blocks.AIR.defaultBlockState(), 3));
    }

    /** For the admin command and the self-test: where the answers of the nearest puzzle stone are ({@code null} = no puzzle stone near). */
    public static List<BlockPos> near(ServerLevel level, BlockPos from) {
        RiddleStoneBlockEntity be = RiddleStones.nearest(level, from);
        return be == null ? null : be.answerStones(level);
    }

    /** For the self-test: takes the answer stones of the puzzle at {@code home} away again. */
    public static void clear(ServerLevel level, BlockPos home) {
        if (level.getBlockEntity(home) instanceof RiddleStoneBlockEntity be) remove(level, home, be.answerStones(level));
    }
}

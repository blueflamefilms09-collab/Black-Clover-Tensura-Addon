package com.newuniverse.nusmp.labyrinth.mega.puzzle.rules;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.Act;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Fx;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Layout;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Params;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Why: the portal maze. Small chambers of three by three tiles, each with a floor stone of its own and four coloured portals. One portal of a chamber leads on, the others lead back to a chamber
 * already passed; the last chamber has the gold floor. Which portal is right is carved elsewhere on the floor ({@link #clues}); without the carvings the maze can still be explored, since
 * every portal always leads to the same place. Each delver walks their own way through it.
 */
public final class PortalMaze extends PuzzleBase {
    static final String[] DOORS = {"red", "blue", "green", "yellow"};
    static final String[] FLOORS = {"amethyst", "lapis", "emerald", "quartz", "copper", "prismarine"};
    private static final int CENTRE = 4, GOLD = 10, AIR = 11, CORNER = 12;
    /** The door at each tile of a chamber (north, west, east, south), -1 for the centre and the corners. */
    private static final int[] DOOR = {-1, 0, -1, 1, -1, 2, -1, 3, -1}, TILE = {1, 3, 5, 7};
    private final int cx, cz, k;
    private int[] way, floor, right;
    private int[][] leads;
    private final int[] room = new int[8];

    public PortalMaze(Params p) {
        super("portal_maze", p);
        cx = p.lvl() >= 2 || p.party() >= 4 ? 3 : 2;
        cz = 2;
        k = cx * cz;
    }

    @Override protected Layout makeLayout() { return Layout.of(Layout.Group.grid("maze", Layout.Role.PLATE, cx * 3, cz * 3, "portal").tall(2)); }

    @Override protected void init() {
        way = iota(k);
        shuffle(way, rng);
        floor = iota(FLOORS.length);
        shuffle(floor, rng);
        right = new int[k];
        leads = new int[k][4];
        for (int i = 0; i < k; i++) {
            right[way[i]] = rng.nextInt(4);
            for (int d = 0; d < 4; d++) leads[way[i]][d] = way[rng.nextInt(i + 1)];
            if (i < k - 1) leads[way[i]][right[way[i]]] = way[i + 1];
        }
        Arrays.fill(room, -1);
    }

    private int chamber(int cell) { return cell / (cx * 3) / 3 * cx + cell % (cx * 3) / 3; }

    private int spot(int cell) { return cell / (cx * 3) % 3 * 3 + cell % (cx * 3) % 3; }

    private int cell(int chamber, int spot) { return (chamber / cx * 3 + spot / 3) * cx * 3 + chamber % cx * 3 + spot % 3; }

    @Override protected int failLimit() { return 0; }

    @Override protected void handle(Act a) {
        int c = a.cell(), who = a.actor();
        if (!a.stepsOn() || c >= k * 9 || who < 0 || who >= room.length || spot(c) != CENTRE && DOOR[spot(c)] < 0) return;
        int was = room[who];
        if (was != chamber(c)) {                                      // a newcomer starts in the first chamber, anybody else is put back into their own
            if (was < 0) { room[who] = way[0]; say(who, "start", 0); }
            if (c != cell(room[who], CENTRE)) emit(Fx.slide(who, cell(room[who], CENTRE), List.of()));
            return;
        }
        int d = DOOR[spot(c)];
        if (d < 0) return;
        room[who] = leads[was][d];
        emit(Fx.slide(who, cell(room[who], CENTRE), List.of()));
        if (room[who] == way[k - 1]) win();
        else if (d != right[was]) fail(who, 1, "dark", "back");
    }

    @Override public List<Fx> clues() {
        List<Fx> out = new ArrayList<>();
        for (int i = 0; i < k - 1; i++) out.add(Fx.say(-1, "clue", 0, "$portal_maze.floor." + FLOORS[floor[way[i]]], "$colour." + DOORS[right[way[i]]]));
        return out;
    }

    @Override public int face(int cell, int layer) { return layer == 0 ? face(cell) : spot(cell) != CENTRE && DOOR[spot(cell)] < 0 ? CORNER : AIR; }

    @Override protected int face(int cell) {
        int s = spot(cell);
        if (s == CENTRE) return chamber(cell) == way[k - 1] ? GOLD : 4 + floor[chamber(cell)];
        return DOOR[s] < 0 ? CORNER : DOOR[s];
    }

    @Override protected Act next(long tick) { return Act.stepOn(0, room[0] < 0 ? cell(way[0], CENTRE) : cell(room[0], TILE[right[room[0]]]), tick, 0); }
}

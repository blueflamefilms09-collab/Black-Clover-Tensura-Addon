package com.newuniverse.nusmp.labyrinth.mega.puzzle.rules;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.Act;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Layout;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Params;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleBase;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: the boulder room. Walls and boulders stand in a field between the green row and the gold tile; a right click pushes the boulder in front of the delver one tile on, when that tile is free. The
 * way must be walked tile by tile from the green row (jumping over a boulder does not count), and the lever puts every boulder back, so a bad push never ends the puzzle. Boards are dealt until a
 * search finds a way that needs enough pushes; that way is also the hint. Boulders are one block high: a delver between them can always jump out.
 */
public final class BoulderRoom extends PuzzleBase {
    private static final int PATH = 0, GREEN = 1, GOLD = 2, AIR = 3, BOULDER = 4, WALL = 5, SEARCH = 1500;
    private final int cols, rows, count;
    private boolean[] wall;
    private long first, boulders;
    private int goal, pushes;
    /** The shortest way: {tile walked to, -1} or {tile stood on, boulder pushed}, and the boulders before each step. */
    private List<int[]> way;
    private List<Long> expected;
    /** The last tile each delver came to by foot, and the tile they stand on now. */
    private final int[] at = new int[8], on = new int[8];

    public BoulderRoom(Params p) {
        super("boulder_room", p);
        cols = 5 + (p.lvl() >= 2 ? 1 : 0) + (p.party() >= 4 ? 1 : 0);
        rows = 6 + (p.lvl() >= 3 ? 1 : 0);
        count = 4 + (p.lvl() >= 2 ? 1 : 0);
    }

    @Override protected Layout makeLayout() {
        return Layout.of(Layout.Group.grid("field", Layout.Role.PLATE, cols, rows, "boulder").tall(2), Layout.Group.row("lever", Layout.Role.PILLAR, 1, "altar"));
    }

    @Override protected void init() {
        int want = 2 + p.lvl() / 2;
        for (int tries = 0; ; tries++) {
            wall = new boolean[cols * rows];
            first = 0;
            goal = rng.nextInt(cols);
            for (int i = cols; i < cols * (rows - 1); i++) wall[i] = rng.nextInt(100) < 30;
            for (int i = 0; i < cols; i++) wall[i] = i != goal;                               // the gold tile lies in a gap of the far wall
            for (int k = 0; k < count; k++) {
                int c = cols + rng.nextInt(cols * (rows - 2));
                wall[c] = false;
                first |= 1L << c;
            }
            solve();
            if (way != null && pushes >= Math.max(1, want - tries / 120)) break;
        }
        boulders = first;
        Arrays.fill(at, -1);
        Arrays.fill(on, -1);
        jamBudget = 12 + pushes * 4;
    }

    private boolean free(int c, long b) { return !wall[c] && (b >> c & 1) == 0; }

    /** The tile {@code d} steps to from {@code c}, or -1 off the field. */
    private int step(int c, int d) {
        int x = c % cols + (d == 1 ? 1 : d == 3 ? -1 : 0), z = c / cols + (d == 0 ? -1 : d == 2 ? 1 : 0);
        return x < 0 || z < 0 || x >= cols || z >= rows ? -1 : z * cols + x;
    }

    /** A search over (tile, boulders) from the green row; sets the shortest way, or null when there is none within {@link #SEARCH} states. */
    private void solve() {
        way = null;
        Map<Long, long[]> came = new HashMap<>();
        ArrayDeque<Long> open = new ArrayDeque<>();
        long root = first * 64 + (long) (rows - 1) * cols;
        came.put(root, null);
        open.add(root);
        while (!open.isEmpty() && came.size() < SEARCH) {
            long s = open.poll();
            int c = (int) (s & 63);
            long b = s >> 6;
            if (c == goal) { trace(s, came); return; }
            for (int d = 0; d < 4; d++) {
                int t = step(c, d);
                if (t < 0 || wall[t]) continue;
                long next;
                int pushed = -1;
                if ((b >> t & 1) == 0) next = b * 64 + t;
                else {
                    int u = step(t, d);
                    if (u < 0 || !free(u, b)) continue;
                    pushed = t;
                    next = (b & ~(1L << t) | 1L << u) * 64 + c;
                }
                if (came.containsKey(next)) continue;
                came.put(next, new long[] {s, pushed});
                open.add(next);
            }
        }
    }

    private void trace(long end, Map<Long, long[]> came) {
        way = new ArrayList<>();
        expected = new ArrayList<>();
        pushes = 0;
        for (long s = end; came.get(s) != null; s = came.get(s)[0]) {
            int pushed = (int) came.get(s)[1];
            way.add(0, new int[] {(int) (s & 63), pushed});
            expected.add(0, came.get(s)[0] >> 6);
            if (pushed >= 0) pushes++;
        }
    }

    private boolean next(int from, int to) {
        if (from < 0) return false;
        int dx = to % cols - from % cols, dz = to / cols - from / cols;
        if (Math.abs(dx) > 1 || Math.abs(dz) > 1) return false;
        return dx == 0 || dz == 0 || free(from + dx, boulders) || free(from + dz * cols, boulders);   // a corner may be cut only round a free tile
    }

    @Override protected void handle(Act a) {
        int c = a.cell(), who = a.actor();
        if (a.kind() == Act.Kind.CHOOSE || who < 0 || who >= at.length) return;
        if (c == cols * rows) {
            if (a.kind() == Act.Kind.CLICK) { tone(c, 5, "bass"); restart("again"); }
            return;
        }
        if (a.kind() == Act.Kind.STEP) {
            if (!a.stepsOn()) { if (on[who] == c) on[who] = -1; return; }
            if (!free(c, boulders)) return;
            on[who] = c;
            if (c >= cols * (rows - 1) || next(at[who], c)) at[who] = c;
            else if (at[who] != c) say(who, "fromGreen", 0);
            if (c == goal && at[who] == goal) win();
            return;
        }
        if ((boulders >> c & 1) == 0) return;
        for (int d = 0; d < 4; d++) {
            if (at[who] < 0 || step(at[who], d) != c) continue;
            int to = step(c, d);
            boolean blocked = to < 0 || !free(to, boulders);
            for (int o : on) blocked |= o == to;
            if (blocked) { say(who, "stuck", 0); return; }
            boulders = boulders & ~(1L << c) | 1L << to;
            tone(to, 2, "bass");
            return;
        }
        say(who, "standBefore", 0);
    }

    @Override protected boolean countsAsMove(Act a) { return a.kind() == Act.Kind.CLICK && a.cell() < cols * rows; }

    @Override public int face(int cell, int layer) { return layer == 0 || cell >= cols * rows ? face(cell) : wall[cell] ? WALL : (boulders >> cell & 1) != 0 ? BOULDER : AIR; }

    @Override protected int face(int cell) { return cell >= cols * rows ? 0 : cell == goal ? GOLD : cell >= cols * (rows - 1) ? GREEN : PATH; }

    @Override protected Act next(long tick) {
        int corner = cols * (rows - 1);
        if (at[0] < 0) return Act.stepOn(0, corner, tick, 0);
        int from = -1;
        for (int i = 0; i <= way.size(); i++) {                                               // where on the shortest way are we now?
            int tile = i == 0 ? corner : way.get(i - 1)[0];
            long before = i < way.size() ? expected.get(i) : -1L;
            if (tile == at[0] && before == boulders) from = i;
        }
        if (from >= 0) {
            int[] s = way.get(from);
            return s[1] >= 0 ? Act.click(0, s[1], tick) : Act.stepOn(0, s[0], tick, 0);
        }
        if (boulders != first) return Act.click(0, cols * rows, tick);                        // off the way: the lever puts it all back
        return Act.stepOn(0, corner, tick, 0);
    }

    /** For the tests: how often a boulder must be pushed. */
    public int pushes() { return pushes; }
}

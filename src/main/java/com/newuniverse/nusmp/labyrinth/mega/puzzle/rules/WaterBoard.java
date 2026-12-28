package com.newuniverse.nusmp.labyrinth.mega.puzzle.rules;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.Act;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Layout;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Params;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleBase;

import java.util.Arrays;

/**
 * Why: the water board. Water runs down a board of channels; each lever flips every gate of its colour at once, and a shut gate turns the water one channel aside (east in the first row, west in the
 * second, and so on). The party sets the levers, opens the spring and must send the water into the gold drain, then into the next one. Boards are dealt until the levers can reach at least
 * three drains, checked by trying every setting, and each drain asked for is one of those.
 */
public final class WaterBoard extends PuzzleBase {
    private static final int COLS = 5, DRY = 0, WET = 1, SHUT = 2, OPEN = 7, DRAIN = 12, WANTED = 13, FILLED = 14;
    private final int rows, levers, goals;
    /** The lever of each gate (-1: plain channel) and whether it starts shut. */
    private int[] gate, goal;
    private boolean[] shut, wet;
    private int thrown, done;
    private long wetUntil;

    public WaterBoard(Params p) {
        super("water_board", p);
        rows = 4 + (p.lvl() + 1) / 2;
        levers = 3 + (p.lvl() >= 1 ? 1 : 0) + (p.lvl() >= 3 ? 1 : 0);
        goals = 2 + p.lvl() / 2 + (p.party() >= 4 ? 1 : 0);
    }

    @Override protected Layout makeLayout() {
        return Layout.of(Layout.Group.grid("board", Layout.Role.DISPLAY, COLS, rows + 1, "waterboard"), Layout.Group.row("levers", Layout.Role.PILLAR, levers, "colour"),
                Layout.Group.row("spring", Layout.Role.PILLAR, 1, "altar"));
    }

    @Override protected void init() {
        thrown = 0;
        done = 0;
        wetUntil = Long.MIN_VALUE;
        wet = new boolean[COLS * (rows + 1)];
        int[] drains;
        do {
            gate = new int[COLS * rows];
            shut = new boolean[COLS * rows];
            for (int i = 0; i < gate.length; i++) {
                gate[i] = rng.nextInt(10) < 7 ? rng.nextInt(levers) : -1;
                shut[i] = rng.nextBoolean();
            }
            drains = java.util.stream.IntStream.range(0, 1 << levers).map(m -> run(m, null)).distinct().toArray();
        } while (drains.length < 3);
        goal = new int[goals];
        for (int i = 0, last = run(0, null); i < goals; last = goal[i++]) {
            do goal[i] = drains[rng.nextInt(drains.length)]; while (goal[i] == last);
        }
    }

    /** The drain the water reaches with these levers thrown; marks the wet channels when asked. */
    private int run(int levers, boolean[] mark) {
        int x = COLS / 2;
        for (int z = 0; z < rows; z++) {
            int c = z * COLS + x;
            if (mark != null) mark[c] = true;
            if (gate[c] < 0 || shut[c] == ((levers >> gate[c] & 1) != 0)) continue;
            x = Math.max(0, Math.min(COLS - 1, x + (z % 2 == 0 ? 1 : -1)));
            if (mark != null) mark[z * COLS + x] = true;
        }
        if (mark != null) mark[rows * COLS + x] = true;
        return x;
    }

    @Override protected void handle(Act a) {
        int c = a.cell() - COLS * (rows + 1);
        if (a.kind() != Act.Kind.CLICK || c < 0) return;
        if (c < levers) {
            thrown ^= 1 << c;
            tone(a.cell(), 4 + c * 2, "bass");
            return;
        }
        Arrays.fill(wet, false);
        int x = run(thrown, wet);
        wetUntil = now + 60;
        if (x != goal[done]) { fail(a.actor(), 1, "slow", "wrongDrain"); return; }
        spark(rows * COLS + x, true);
        tone(a.cell(), 8 + done * 3, "bell");
        if (++done == goals) win();
        else say(-1, "nextDrain", 0, Integer.toString(goals - done));
    }

    @Override protected int face(int cell) {
        if (cell >= COLS * (rows + 1)) {
            int l = cell - COLS * (rows + 1);
            return l < levers ? l + ((thrown >> l & 1) != 0 ? 8 : 0) : 0;
        }
        boolean w = now < wetUntil && wet[cell];
        if (cell >= COLS * rows) return w ? FILLED : done < goals && cell - COLS * rows == goal[done] ? WANTED : DRAIN;
        if (w) return WET;
        if (gate[cell] < 0) return DRY;
        return (shut[cell] != ((thrown >> gate[cell] & 1) != 0) ? SHUT : OPEN) + gate[cell];
    }

    @Override protected Act next(long tick) {
        int best = -1;
        for (int m = 0; m < 1 << levers; m++) if (run(m, null) == goal[done] && (best < 0 || Integer.bitCount(m ^ thrown) < Integer.bitCount(best ^ thrown))) best = m;
        int spring = COLS * (rows + 1) + levers;
        return Act.click(0, best == thrown ? spring : spring - levers + Integer.numberOfTrailingZeros(best ^ thrown), tick);
    }
}

package com.newuniverse.nusmp.labyrinth.mega.puzzle.rules;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.Act;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Fx;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Layout;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Params;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleBase;

/**
 * Why: the three spirits. A red, a blue and a yellow spirit each say one thing about the three chests or about one another; exactly one of them tells the truth, and exactly one chest is real. The
 * sayings are dealt until only one chest fits them, checked by trying every case. A wrong chest bites and the spirits think of something new, so guessing twice does not help.
 */
public final class ThreeSpirits extends PuzzleBase {
    static final String[] NAMES = {"red", "blue", "yellow"};
    /** What each spirit says: 0 the chest is {@code v}, 1 it is not {@code v}, 2 spirit {@code v} lies, 3 spirit {@code v} tells the truth. */
    private final int[] kind = new int[3], v = new int[3];
    private final int rounds;
    private int chest, round;

    public ThreeSpirits(Params p) {
        super("three_spirits", p);
        rounds = 1 + (p.lvl() + 1) / 2 + (p.party() >= 4 ? 1 : 0);
        reshuffleOnRestart = true;
    }

    @Override protected Layout makeLayout() {
        return Layout.of(Layout.Group.row("spirits", Layout.Role.PILLAR, 3, "wisp").tall(2), Layout.Group.row("chests", Layout.Role.CHEST, 3, "chest"));
    }

    private boolean says(int spirit, int honest, int where) {
        return switch (kind[spirit]) {
            case 0 -> where == v[spirit];
            case 1 -> where != v[spirit];
            case 2 -> honest != v[spirit];
            default -> honest == v[spirit];
        };
    }

    /** The chests that fit what the spirits say, as bits. */
    private int fits() {
        int out = 0;
        for (int honest = 0; honest < 3; honest++) for (int where = 0; where < 3; where++) {
            boolean ok = true;
            for (int s = 0; s < 3; s++) ok &= says(s, honest, where) == (s == honest);
            if (ok) out |= 1 << where;
        }
        return out;
    }

    private void riddle() {
        do {
            for (int s = 0; s < 3; s++) {
                kind[s] = rng.nextInt(4);
                v[s] = kind[s] < 2 ? rng.nextInt(3) : (s + 1 + rng.nextInt(2)) % 3;
            }
        } while (Integer.bitCount(fits()) != 1);
        chest = Integer.numberOfTrailingZeros(fits());
    }

    @Override protected void init() {
        round = 0;
        riddle();
    }

    @Override protected int failLimit() { return 0; }

    @Override protected void handle(Act a) {
        if (a.kind() != Act.Kind.CLICK) return;
        int c = a.cell();
        if (c < 3) {
            tone(c, 6 + c * 4, "chime");
            say(a.actor(), "clue." + kind[c], 0, "$colour." + NAMES[c], kind[c] < 2 ? Integer.toString(v[c] + 1) : "$colour." + NAMES[v[c]]);
            return;
        }
        if (!a.sneaking()) { say(a.actor(), "chest", 0, Integer.toString(c - 2)); return; }
        if (c - 3 != chest) {
            emit(Fx.mimic(a.actor(), c));
            fail(a.actor(), 1, "hurt", "bite");
            restart("newRiddle");
            return;
        }
        spark(c, true);
        if (++round == rounds) { win(); return; }
        riddle();
        say(-1, "more", 0, Integer.toString(rounds - round));
    }

    @Override public int face(int cell, int layer) { return cell < 3 ? layer == 0 ? cell : 3 : face(cell); }

    @Override protected int face(int cell) { return cell < 3 ? cell : solved && cell - 3 == chest ? 2 : 0; }

    @Override protected Act next(long tick) { return Act.sneakClick(0, 3 + chest, tick); }

    /** For the tests: how many chests fit the sayings (always 1). */
    public int solutions() { return Integer.bitCount(fits()); }
}

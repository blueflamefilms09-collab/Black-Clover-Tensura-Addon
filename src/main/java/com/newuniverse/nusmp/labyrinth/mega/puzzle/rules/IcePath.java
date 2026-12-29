package com.newuniverse.nusmp.labyrinth.mega.puzzle.rules;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.Act;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Fx;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Layout;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.Params;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleBase;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Why: the ice path. A delver who steps from the snow onto the ice slides on until a rock or the rim stops them, and has to find the slides that end on the gold tile. Each delver has a place of
 * their own on the ice; stepping on the snow tile always starts over from there, so nobody is ever stuck. Boards are dealt until the shortest way needs enough slides (checked by a search).
 */
public final class IcePath extends PuzzleBase {
    private static final int ICE = 0, SNOW = 1, GOLD = 2, AIR = 3, ROCK = 4;
    private static final int[] DX = {0, 1, 0, -1}, DZ = {-1, 0, 1, 0};
    private final int n;
    private boolean[] rock;
    private int start, exit, shortest;
    private final int[] pos = new int[8], slides = new int[8];

    public IcePath(Params p) {
        super("ice_path", p);
        n = Math.min(9, 6 + p.lvl() / 2 + (p.party() >= 4 ? 1 : 0));
    }

    @Override protected Layout makeLayout() { return Layout.of(Layout.Group.grid("ice", Layout.Role.PLATE, n, n, "ice").tall(2)); }

    @Override protected void init() {
        int want = 3 + (p.lvl() + 1) / 2;
        for (int tries = 0; ; tries++) {
            rock = new boolean[n * n];
            for (int i = 0; i < rock.length; i++) rock[i] = rng.nextInt(100) < 20;
            start = (n - 1) * n + rng.nextInt(n);
            exit = rng.nextInt(n);
            rock[start] = rock[exit] = false;
            shortest = search(start).size();
            if (shortest >= want - tries / 60) break;
        }
        Arrays.fill(pos, -1);
        Arrays.fill(slides, 0);
    }

    /** The cells passed when sliding from {@code from} in direction {@code d}; the last one is where the slide ends. */
    private List<Integer> slide(int from, int d) {
        List<Integer> way = new ArrayList<>();
        int x = from % n, z = from / n;
        while (true) {
            x += DX[d];
            z += DZ[d];
            if (x < 0 || z < 0 || x >= n || z >= n || rock[z * n + x]) return way;
            way.add(z * n + x);
            if (z * n + x == exit) return way;
        }
    }

    /** The directions of the shortest way from {@code from} to the gold tile; empty when there is none. */
    private List<Integer> search(int from) {
        int[] came = new int[n * n], dir = new int[n * n];
        Arrays.fill(came, -1);
        came[from] = from;
        ArrayDeque<Integer> open = new ArrayDeque<>(List.of(from));
        while (!open.isEmpty() && came[exit] < 0) {
            int c = open.poll();
            for (int d = 0; d < 4; d++) {
                List<Integer> way = slide(c, d);
                if (way.isEmpty()) continue;
                int to = way.get(way.size() - 1);
                if (came[to] >= 0) continue;
                came[to] = c;
                dir[to] = d;
                open.add(to);
            }
        }
        List<Integer> out = new ArrayList<>();
        if (came[exit] >= 0) for (int c = exit; c != from; c = came[c]) out.add(0, dir[c]);
        return out;
    }

    @Override protected void handle(Act a) {
        int c = a.cell(), who = a.actor();
        if (!a.stepsOn() || c >= n * n || who < 0 || who >= pos.length || c == pos[who]) return;
        if (c == start) { pos[who] = start; return; }
        if (++slides[who] > shortest * 3 + 6) {
            slides[who] = 0;
            pos[who] = start;
            emit(Fx.slide(who, start, List.of()));
            fail(who, 1, "slow", "cold");
            return;
        }
        int d = -1;
        if (pos[who] >= 0) for (int k = 0; k < 4; k++) if (pos[who] % n + DX[k] == c % n && pos[who] / n + DZ[k] == c / n) d = k;
        if (d < 0) {                                                  // not a slide from where they stood: back to their place, or to the snow for a newcomer
            if (pos[who] < 0) { pos[who] = start; say(who, "start", 0); }
            emit(Fx.slide(who, pos[who], List.of()));
            return;
        }
        List<Integer> way = slide(pos[who], d);
        if (way.isEmpty()) return;
        pos[who] = way.get(way.size() - 1);
        emit(Fx.slide(who, pos[who], way));
        if (pos[who] == exit) win();
    }

    @Override public int face(int cell, int layer) { return layer == 0 ? face(cell) : rock[cell] ? ROCK : AIR; }

    @Override protected int face(int cell) { return cell == start ? SNOW : cell == exit ? GOLD : ICE; }

    @Override protected Act next(long tick) {
        List<Integer> way = pos[0] < 0 ? List.of() : search(pos[0]);
        if (way.isEmpty()) return Act.stepOn(0, start, tick, 0);
        return Act.stepOn(0, slide(pos[0], way.get(0)).get(0), tick, 0);
    }

    /** For the tests: the slides the shortest way needs. */
    public int shortest() { return shortest; }
}

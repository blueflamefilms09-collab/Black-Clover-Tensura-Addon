package com.newuniverse.nusmp.client.gacha.menu;

import java.util.ArrayList;
import java.util.List;

/**
 * The show after a roll the server has already decided: the gate spins, a star falls and turns into the colour of the best win, then every win steps out one after the other, then all of them together. Characters, relics, weapons
 * and every other modded prize get the whole show; basic Minecraft items do not (owner): they are only in the last picture. A click ends the running step, a held click or Esc goes to the last picture. Pure and unit tested:
 * the caller gives the time in seconds and plays the sounds it is told to.
 */
final class GachaWish {
    enum Step { SPIN, FALL, REVEAL, SUMMARY }

    /** One win. {@code card} -1 = an item; {@code got} 0 new, 1 star, 2 shards, 3 item; {@code kind}: the small line under the name; {@code item}: the stack, drawn by the canvas; {@code plain}: a basic Minecraft item. */
    record Win(int rarity, int card, int got, String name, String kind, Object item, int count, boolean plain) { }
    /** A sound to play now. */
    record Cue(String name, float pitch) { }

    static final float SPIN = 1.15f, FALL = 3.3f, HOLD = .5f;
    static final int SR = 3, EX = 8, UR = 6;

    final List<Win> wins, grand = new ArrayList<>();
    final int best;                 // the best rarity of the show (or of the plain items when there is no show)
    private final boolean calm;     // reduced motion: straight to the last picture
    private Step step;
    private int at;
    private double start;
    private final List<Cue> cues = new ArrayList<>();
    private int played;             // how many of this step's own sounds are out

    GachaWish(List<Win> wins, boolean calm, double now) {
        this.wins = List.copyOf(wins); this.calm = calm; int b = 0;
        for (Win w : wins) if (!w.plain()) grand.add(w);
        for (Win w : grand.isEmpty() ? wins : grand) b = Math.max(b, w.rarity());
        best = b;
        if (calm) { go(Step.SUMMARY, now); cues.add(win(best)); } else go(Step.SPIN, now);
    }

    Step step() { return step; }
    int index() { return at; }
    Win win() { return grand.get(at); }
    float time(double now) { return (float) Math.max(0, now - start); }
    boolean over() { return step == Step.SUMMARY; }

    /** The colours the star goes through: SR up to the best win; below SR it keeps one plain colour. */
    static int[] ladder(int best) { if (best < SR) return new int[]{best}; int[] l = new int[best - SR + 1]; for (int i = 0; i < l.length; i++) l[i] = SR + i; return l; }
    /** Which colour of the ladder the star has at {@code k} (0 to 1) of its fall; the last change is at 80 per cent. */
    static int rung(int best, float k) { int n = ladder(best).length; return Math.min(n - 1, (int) (k * n / .8f)); }
    /** How long a win stays before the next one comes by itself: the rare ones longer. */
    static float stay(int rarity) { return rarity >= UR ? 5.2f : 3.6f; }
    static Cue win(int rarity) { return new Cue("win_" + new String[]{"low", "low", "low", "sr", "ssr", "sssr", "ur", "sur", "ex"}[Math.max(0, Math.min(EX, rarity))], 1); }

    private void go(Step s, double now) { step = s; start = now; played = 0; }
    private void next(double now) {
        switch (step) {
            case SPIN -> { if (grand.isEmpty()) { go(Step.SUMMARY, now); cues.add(win(best)); } else go(Step.FALL, now); }
            case FALL -> { at = 0; go(Step.REVEAL, now); }
            case REVEAL -> { if (++at < grand.size()) go(Step.REVEAL, now); else go(Step.SUMMARY, now); }
            default -> { }
        }
    }

    /** Moves on by itself and collects the sounds that are due. Call it once per frame. */
    List<Cue> tick(double now) {
        if (step != Step.SUMMARY && time(now) >= length()) next(now);
        float t = time(now);
        while (played < own() && t >= due(played)) cues.add(cue(played++));
        List<Cue> out = List.copyOf(cues); cues.clear(); return out;
    }
    private float length() { return step == Step.SPIN ? SPIN : step == Step.FALL ? FALL : stay(win().rarity()); }
    private int own() { return switch (step) { case SPIN -> 1; case FALL -> 1 + ladder(best).length; case REVEAL -> 2; default -> 0; }; }
    private float due(int i) {
        if (step == Step.REVEAL) return i == 0 ? .45f : 1.05f;
        int n = ladder(best).length;
        return i == 0 ? 0 : i < n ? FALL * i * .8f / n : FALL - .1f;
    }
    private static final float[] PITCH = {1, 1.122f, 1.26f, 1.498f, 1.682f, 2};
    private Cue cue(int i) {
        if (step == Step.SPIN) return new Cue("spin", 1);
        if (step == Step.REVEAL) return i == 0 ? new Cue("flip", 1) : win(win().rarity());
        return i == 0 ? new Cue("star", 1) : i < ladder(best).length ? new Cue("step", PITCH[Math.min(5, i)]) : new Cue("land", 1);
    }

    void click(double now) { next(now); }
    void skip(double now) { if (step != Step.SUMMARY) { go(Step.SUMMARY, now); cues.add(win(best)); } }
}

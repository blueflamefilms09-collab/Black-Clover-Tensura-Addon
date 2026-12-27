package com.newuniverse.nusmp.grimoire;

/**
 * The turning pages of one open book and what is written on them. A page belongs to a spell; "" is any other page of the book. What a leaf uncovers when it lifts and what it shows when it lands is the
 * next page of the pile, so the old spell goes over with the first leaf, the new one comes with the last, and nothing on the paper ever jumps. Pure: no game classes, nothing allocated per frame.
 */
public final class CloverLeaves {
    private static final int N = CloverPose.MAX_LEAVES;
    private final long[] at = new long[N];
    /** Ticks since each leaf began to turn, below 0 = not yet; {@link #back}: it turns from the left to the right. */
    public final float[] age = new float[N];
    public final boolean[] back = new boolean[N];
    /** The spell on the side of a leaf that is read on the right, and on the one read on the left. */
    public final String[] front = new String[N], rear = new String[N];
    /** The spells the open book shows now. */
    public String left = "", right = "";
    private final String[] to = new String[N];
    private final int[] done = new int[N];                      // 0 lies still, 1 has lifted, 2 has landed
    private final int[] turn = new int[N];                      // the how-manieth leaf of this book: one that lands late does not cover what a later one has shown
    private int next, turns, leftTurn, rightTurn;

    public CloverLeaves() {
        java.util.Arrays.fill(at, Long.MIN_VALUE / 2);
        java.util.Arrays.fill(done, 2);
        java.util.Arrays.fill(front, ""); java.util.Arrays.fill(rear, ""); java.util.Arrays.fill(to, "");
    }

    /** Sets {@code n} pages turning one after the other, the last one to the page of {@code spell}; pages still in the air are left alone, so nothing ever jumps. */
    public void turn(long now, int n, boolean backwards, String spell) {
        settle(now);
        int last = (next + N - 1) % N;
        long after = at[last] + (long) CloverPose.NEXT;
        for (int k = 0; k < n && now - at[next] >= CloverPose.LEAF; k++) {
            at[next] = Math.max(now, after) + (long) (k * CloverPose.NEXT);
            back[next] = backwards; done[next] = 0; turn[next] = ++turns; to[next] = front[next] = rear[next] = "";
            last = next;
            next = (next + 1) % N;
        }
        to[last] = spell;                                       // every leaf in the air already: the last of them brings the spell
        if (done[last] == 2) { left = right = spell; return; }
        if (done[last] == 1) { uncover(last); land(last, false); }
    }

    /** Everything that has lifted or landed by now. {@code start} = when the book was taken out: older leaves are none of its own. */
    public void at(long tick, float partial, long start) {
        settle(tick);
        for (int k = 0; k < N; k++) age[k] = at[k] < start ? -1 : tick - at[k] + partial;
    }

    private void settle(long now) {
        for (int i = 0; i < N; i++) {
            int k = (next + i) % N;
            if (done[k] == 0 && now >= at[k]) {
                if (back[k]) rear[k] = left; else front[k] = right;
                uncover(k); land(k, false);
                done[k] = 1;
            }
            if (done[k] == 1 && now >= at[k] + CloverPose.LEAF) { land(k, true); done[k] = 2; }
        }
    }

    private void uncover(int k) { show(k, back[k]); }

    private void show(int k, boolean onLeft) {
        if (turn[k] < (onLeft ? leftTurn : rightTurn)) return;
        if (onLeft) { left = to[k]; leftTurn = turn[k]; } else { right = to[k]; rightTurn = turn[k]; }
    }

    private void land(int k, boolean down) {
        if (back[k]) front[k] = to[k]; else rear[k] = to[k];
        if (down) show(k, !back[k]);
    }
}

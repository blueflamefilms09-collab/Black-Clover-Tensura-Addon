package com.newuniverse.nusmp.souls;

/** What the fighter has learnt about ONE target. Recent behaviour counts more than old behaviour. It only holds what the fighter could have seen. */
public final class TargetHabits {
    private final double rate;
    private double dodge, guard, trade, far, close;
    private double early = 0;                 // mean ticks a dodge came BEFORE the strike
    private int samples;

    public TargetHabits(double learn) { rate = .10 + .25 * Math.max(0, Math.min(1, learn)); }

    public enum Answer { DODGED, GUARDED, TRADED, NOTHING }

    /** Call once per attack, when it is over: how did the target answer, and how many ticks before the strike did the dodge start (0 when it did not dodge). */
    public void answered(Answer a, int ticksBeforeStrike) {
        samples++;
        dodge = mix(dodge, a == Answer.DODGED); guard = mix(guard, a == Answer.GUARDED); trade = mix(trade, a == Answer.TRADED);
        if (a == Answer.DODGED) early += (Math.max(0, ticksBeforeStrike) - early) * Math.max(rate, 1.0 / Math.max(1, samples));
    }
    /** Call about once a second with the distance to the target. */
    public void distance(double d) { far = mix(far, d > 9); close = mix(close, d < 3.5); }

    public boolean known() { return samples >= 3; }
    public double dodgeRate() { return known() ? dodge : 0; }
    public double guardRate() { return known() ? guard : 0; }
    public double tradeRate() { return known() ? trade : 0; }
    public double farRate() { return far; }
    public double closeRate() { return close; }
    /** Extra ticks to hold a blow so that it lands when an early dodge has ended. 0 for a target that waits for the blow. */
    public int delay() { return known() && dodge > .45 && early > 4 ? (int) Math.min(12, Math.round(early * .8 + 2)) : 0; }
    private double mix(double old, boolean now) { return old + ((now ? 1 : 0) - old) * rate; }
}

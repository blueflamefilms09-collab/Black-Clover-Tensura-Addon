package com.newuniverse.nusmp.skill.pact;

import java.util.List;
import java.util.function.Function;

/** The scale of the desk and the "bad deal" warning, for whole sides of a deal. Pure; only informs, never forbids ({@link PactRules#needsSecondYes}). */
public final class PactWorth {
    private PactWorth() {}

    public static final double ITEM_POINT = 0.5, DEAL_POWER_POINT = 2.0;

    /** Points of one good. rankOf says how rare a skill is (null = COMMON); giverEp is the EP of the one who gives it. */
    public static double of(PactGood g, Function<String, PactRules.Rank> rankOf, double giverEp) {
        return switch (g.kind()) {
            case ITEM -> g.amount() * ITEM_POINT;
            case ATTRIBUTE -> PactRules.attributeWorth(g.amount(), giverEp) * PactRules.timeShare(g.hours());
            case SKILL -> {
                PactRules.Rank r = rankOf == null ? null : rankOf.apply(g.id());
                yield PactRules.skillWorth(r == null ? PactRules.Rank.COMMON : r, g.how(), 0.0) * (g.how() == PactRules.How.GIVE ? 1.0 : PactRules.timeShare(g.hours()));
            }
            case DEAL_POWER -> g.amount() * DEAL_POWER_POINT;
        };
    }

    public static double side(List<PactGood> goods, Function<String, PactRules.Rank> rankOf, double giverEp) {
        double sum = 0;
        for (PactGood g : goods) sum += of(g, rankOf, giverEp);
        return sum;
    }

    /** The worst loss of a side, for the page that comes before Sign on a red deal: the good that is worth most. Null for an empty side. */
    public static PactGood worst(List<PactGood> goods, Function<String, PactRules.Rank> rankOf, double giverEp) {
        PactGood best = null;
        double w = -1;
        for (PactGood g : goods) { double v = of(g, rankOf, giverEp); if (v > w) { w = v; best = g; } }
        return best;
    }
}

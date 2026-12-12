package com.newuniverse.nusmp.arc.goku;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GokuEpRewardTest {
    @Test void aHugePayoutIsCutToBeforePlusCap() { assertEquals(100_500_000.0, GokuEpReward.limited(100_000_000.0, 700_000_000.0, 500_000.0), 1e-6); }
    @Test void aSmallGainIsLeftAlone() { assertEquals(100_200_000.0, GokuEpReward.limited(100_000_000.0, 100_200_000.0, 500_000.0), 1e-6); }
    @Test void capZeroOrBadMeansNoLimit() {
        assertEquals(7.0e8, GokuEpReward.limited(1.0e8, 7.0e8, 0.0), 0.0);
        assertEquals(7.0e8, GokuEpReward.limited(1.0e8, 7.0e8, Double.NaN), 0.0);
        assertEquals(7.0e8, GokuEpReward.limited(Double.NaN, 7.0e8, 5.0e5), 0.0);
    }
    @Test void aLossIsLeftAlone() { assertEquals(90.0, GokuEpReward.limited(100.0, 90.0, 10.0), 0.0); }
}

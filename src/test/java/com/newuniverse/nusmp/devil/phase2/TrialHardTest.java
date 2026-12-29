package com.newuniverse.nusmp.devil.phase2;

import com.newuniverse.nusmp.devil.DevilTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrialHardTest {
    @Test
    void higherRanksCapBlowsHarderAndCastFaster() {
        assertEquals(1.0, Phase2Rules.blowCap(DevilTier.LOW));
        assertTrue(Phase2Rules.blowCap(DevilTier.MID) > Phase2Rules.blowCap(DevilTier.HIGH));
        assertTrue(Phase2Rules.blowCap(DevilTier.HIGH) > Phase2Rules.blowCap(DevilTier.SUPREME));
        assertEquals(0, Phase2Rules.castInterval(DevilTier.LOW));
        assertTrue(Phase2Rules.castInterval(DevilTier.SUPREME) < Phase2Rules.castInterval(DevilTier.HIGH));
    }
}

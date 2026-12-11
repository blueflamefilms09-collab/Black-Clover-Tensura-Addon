package com.newuniverse.nusmp.devil;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DevilCapacityTest {
    @Test void ownersExamples() {
        assertNull(DevilCapacity.refusal(DevilTier.LOW, 0, 0, 0, 10));
        assertNotNull(DevilCapacity.refusal(DevilTier.LOW, 6, 0, 6, 10), "at most 6 Low");
        assertNotNull(DevilCapacity.refusal(DevilTier.MID, 0, 3, 6, 10), "at most 3 Mid");
        assertNull(DevilCapacity.refusal(DevilTier.LOW, 0, 2, 4, 10), "2 Mid still leave room for Low");
        assertNotNull(DevilCapacity.refusal(DevilTier.HIGH, 6, 0, 6, 10), "a full set of Low blocks a High");
        assertNotNull(DevilCapacity.refusal(DevilTier.SUPREME, 6, 0, 6, 10));
        assertNull(DevilCapacity.refusal(DevilTier.HIGH, 0, 0, 0, 10));
        assertNotNull(DevilCapacity.refusal(DevilTier.SUPREME, 0, 0, 5, 10), "a High and a Supreme go past 10");
    }
}

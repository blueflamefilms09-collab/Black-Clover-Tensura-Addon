package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** 6.43.0: the wedge layout and the flowing motion stay inside their limits (the plain-main SaiyanHairCheck does the work; a failed check throws). */
class SaiyanHairSpikesTest {
    @Test
    void limitsHold() {
        SaiyanHairCheck.main(new String[0]);
    }

    @Test
    void layoutIsOnByDefaultAndSwitchable() {
        assertTrue(StrandHair.spikes());
        StrandHair.setSpikes(false);
        try {
            assertTrue(!StrandHair.layout("ss", false).equals(SaiyanSpikes.layout("ss", false)), "off = the old strands");
        } finally {
            StrandHair.setSpikes(true);
        }
    }
}

package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.book.AstaUnionRules.Stage;
import com.newuniverse.nusmp.book.AstaUnionRules.Training;
import org.junit.jupiter.api.Test;

import static com.newuniverse.nusmp.book.AstaUnionRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** Black Asta, half and full: who has which form, Nacht's steps, the hand. */
class AstaUnionRulesTest {
    @Test
    void theFormOpensAtHalfMasteryAndTheFullOneOnlyWithNachtsQuest() {
        assertEquals(Stage.LOCKED, stage(true, 0.499, false, false, false));
        assertEquals(Stage.HALF, stage(true, 0.5, false, false, false));
        assertEquals(Stage.HALF, stage(true, 1, true, false, false), "full mastery alone is still the half form");
        assertEquals(Stage.FULL, stage(true, 1, true, false, true));
        assertEquals(Stage.HALF, stage(true, 0, false, false, true), "a new grimoire has to grow again");
        assertEquals(Stage.HALF, stage(true, 0.31, false, true, false), "who had the form before the rule keeps it");
        for (double m : new double[]{0, 0.5, 1}) assertEquals(Stage.CLASSIC, stage(false, m, m == 1, false, false));
    }

    @Test
    void nachtOnlySpeaksOfItToAMasterWithoutTheFullForm() {
        assertTrue(nachtHelps(Stage.HALF, true));
        assertFalse(nachtHelps(Stage.HALF, false));
        assertFalse(nachtHelps(Stage.FULL, true));
        assertFalse(nachtHelps(Stage.CLASSIC, true));
    }

    @Test
    void theStepsCannotBeSkippedOrTakenTwice() {
        assertEquals(NONE, won(NONE, BINDING));
        assertEquals(BINDING, won(BINDING, TRAINING));
        assertEquals(TRAINING, won(BINDING, BINDING));
        assertEquals(TRAINING, won(TRAINING, BINDING));
        assertEquals(DONE, won(TRAINING, TRAINING));
        assertEquals(DONE, won(DONE, DONE));
    }

    @Test
    void theTrainingEndsAtItsGoalOrWhenTheFormIsLetGo() {
        assertEquals(Training.RUN, training(1199, 1200, 0));
        assertEquals(Training.WON, training(1200, 1200, 0));
        assertEquals(Training.RUN, training(100, 1200, FORM_GRACE_TICKS));
        assertEquals(Training.LET_GO, training(1200, 1200, FORM_GRACE_TICKS + 1));
    }

    @Test
    void theHandTurnsAtHalfMasteryAndStays() {
        assertFalse(hand(false, 0.49, false));
        assertTrue(hand(false, 0.5, false));
        assertTrue(hand(true, 0, false));
        assertTrue(hand(false, 0, true));
    }

    @Test
    void whatTheClientIsToldComesBackWhole() {
        for (int step = NONE; step <= DONE; step++) for (int b = 0; b < 4; b++) {
            int bits = pack((b & 1) != 0, (b & 2) != 0, step);
            assertEquals((b & 1) != 0, packedHalf(bits));
            assertEquals((b & 2) != 0, packedFull(bits));
            assertEquals(step, packedStep(bits));
        }
    }
}

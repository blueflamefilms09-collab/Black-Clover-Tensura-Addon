package com.newuniverse.nusmp.grimoireone;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

class OneGrimoireRulesTest {
    /** A 5-page book whose pages 0, 2 and 3 are open. */
    private static final IntUnaryOperator FWD = m -> m < 2 ? 2 : m < 3 ? 3 : 0;
    private static final IntUnaryOperator BACK = m -> m > 3 ? 3 : m > 2 ? 2 : m > 0 ? 0 : 3;

    @Test void forwardPassesNextBookBeforeWrapping() {
        assertEquals(2, OneGrimoireRules.next(0, 5, true, false, FWD));
        assertEquals(5, OneGrimoireRules.next(3, 5, true, false, FWD));
        assertEquals(0, OneGrimoireRules.next(5, 5, true, false, FWD));
    }

    @Test void backwardPassesNextBookToo() {
        assertEquals(5, OneGrimoireRules.next(0, 5, true, true, BACK));
        assertEquals(3, OneGrimoireRules.next(5, 5, true, true, BACK));
        assertEquals(2, OneGrimoireRules.next(3, 5, true, true, BACK));
    }

    @Test void oneBookHasNoExtraEntry() {
        assertEquals(0, OneGrimoireRules.next(3, 5, false, false, FWD));
        assertEquals(2, OneGrimoireRules.next(9, 5, false, false, FWD));
    }
}

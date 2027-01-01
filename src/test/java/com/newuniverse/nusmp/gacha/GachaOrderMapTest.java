package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GachaOrderMapTest {
    @Test void everyOrderMapsToATensuraStateAndStaysPutWhenNothingChanged() {
        for (int o = 0; o <= 3; o++) {
            int st = GachaOrderMap.stateOf(o);
            boolean sit = st == 2, wander = st == 1;
            assertEquals(st, GachaOrderMap.stateFrom(sit, wander));
            assertEquals(o, GachaOrderMap.orderAfter(o, sit, wander), "order " + o + " survives its own state");
        }
    }

    @Test void tensuraClickChangesTheOrder() {
        assertEquals(GachaOrderMap.GUARD, GachaOrderMap.orderAfter(GachaOrderMap.FOLLOW, false, true), "follow -> wander is guard");
        assertEquals(GachaOrderMap.STAY, GachaOrderMap.orderAfter(GachaOrderMap.GUARD, true, false), "wander -> stay");
        assertEquals(GachaOrderMap.FOLLOW, GachaOrderMap.orderAfter(GachaOrderMap.STAY, false, false), "stay -> follow");
        assertEquals(GachaOrderMap.ASSIST, GachaOrderMap.orderAfter(GachaOrderMap.ASSIST, false, false), "assist stays assist while the state is follow");
        assertEquals(GachaOrderMap.STAY, GachaOrderMap.orderAfter(GachaOrderMap.ASSIST, true, true), "sitting wins over wandering");
    }
}

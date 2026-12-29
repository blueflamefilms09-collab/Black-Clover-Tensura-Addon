package com.newuniverse.nusmp.devil;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class DevilSwitchTest {
    @Test void cyclesAndWraps() {
        assertEquals("b", DevilSwitch.next(List.of("a", "b", "c"), "a"));
        assertEquals("a", DevilSwitch.next(List.of("a", "b", "c"), "c"));
        assertEquals("a", DevilSwitch.next(List.of("a", "b"), "zzz"));
    }
    @Test void nothingToSwitchToWithOneDevil() { assertNull(DevilSwitch.next(List.of("a"), "a")); assertNull(DevilSwitch.next(List.of(), "")); }
}

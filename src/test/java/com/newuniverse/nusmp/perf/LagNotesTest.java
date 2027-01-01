package com.newuniverse.nusmp.perf;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LagNotesTest {
    private static LagNotes.Cost cost(long ms, int calls) {
        LagNotes.Cost c = new LagNotes.Cost();
        c.nanos = ms * 1_000_000;
        c.calls = calls;
        return c;
    }

    @Test
    void theSlowestComesFirstAndTheRestIsCounted() {
        Map<String, LagNotes.Cost> types = new HashMap<>(Map.of("a:dragon", cost(20_000, 100), "minecraft:item", cost(5_000, 90_000)));
        for (int i = 0; i < 9; i++) types.put("b:mob" + i, cost(1, 100));
        List<String> out = LagNotes.lines(types, Map.of("minecraft:overworld", cost(29_000, 100)), 30_000L * 1_000_000, 100);
        assertTrue(out.get(0).contains("300 ms per tick"), out.get(0));
        assertTrue(out.get(0).contains("entities 250 ms") && out.get(0).contains("events) 50 ms"), out.get(0));
        assertEquals("  world minecraft:overworld: 290.0 ms per tick", out.get(1));
        assertEquals("  a:dragon: 200.0 ms per tick, about 1 of them", out.get(2));
        assertEquals("  minecraft:item: 50.0 ms per tick, about 900 of them", out.get(3));
        assertEquals(1 + 1 + 6, out.size());
    }
}

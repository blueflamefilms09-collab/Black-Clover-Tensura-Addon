package com.newuniverse.nusmp.vfx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.Test;

class SpellLooksTest {
    @Test void aTagSaysItsSpellAndPart() {
        for (int look = 0; look < SpellLooks.COUNT; look++) for (int part = SpellLooks.CAST; part <= SpellLooks.HIDE; part++) {
            long seed = SpellLooks.tag(look, part, -1L);
            assertEquals(look, SpellLooks.look(seed));
            assertEquals(part, SpellLooks.part(seed));
        }
    }

    @Test void ordinarySeedsCarryNoTag() {
        Random r = new Random(7);
        for (int i = 0; i < 100_000; i++) assertEquals(-1, SpellLooks.look(r.nextLong()));
        assertEquals(-1, SpellLooks.look(0));
        assertEquals(-1, SpellLooks.look(3));
    }
}

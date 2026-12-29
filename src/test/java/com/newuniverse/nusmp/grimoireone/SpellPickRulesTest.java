package com.newuniverse.nusmp.grimoireone;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpellPickRulesTest {
    @Test
    void theBookAndTheWheelCountRight() {
        assertEquals(1, SpellPickRules.spreads(0));
        assertEquals(1, SpellPickRules.spreads(16));
        assertEquals(3, SpellPickRules.spreads(36));
        List<String> s = List.of();
        for (int i = 0; i < 9; i++) s = SpellPickRules.toggle(s, "book_fire/" + i);
        assertEquals(8, s.size(), "a ninth star is refused");
        assertEquals(9, SpellPickRules.toggle(s, "book_wind/a").size(), "each book has its own eight");
        assertEquals(7, SpellPickRules.toggle(s, "book_fire/0").size());
        assertEquals(0, SpellPickRules.sector(0, -50, 20, 8));
        assertEquals(2, SpellPickRules.sector(50, 0, 20, 8));
        assertEquals(6, SpellPickRules.sector(-50, 0, 20, 8));
        assertEquals(-1, SpellPickRules.sector(5, 5, 20, 8));
    }
}

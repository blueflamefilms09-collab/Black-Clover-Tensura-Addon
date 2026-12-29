package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BorrowWideMaskTest {
    @Test void bitsLiveInTheRightWord() {
        long[] m = new long[ShishouBorrowTable.WORDS];
        assertTrue(ShishouBorrowTable.set(m, 3));
        assertTrue(ShishouBorrowTable.set(m, 64));
        assertTrue(ShishouBorrowTable.set(m, 255));
        assertFalse(ShishouBorrowTable.set(m, 64), "twice");
        assertFalse(ShishouBorrowTable.set(m, 256), "out of range");
        assertEquals(8L, m[0]);
        assertEquals(1L, m[1]);
        assertEquals(1L << 63, m[3]);
        assertTrue(ShishouBorrowTable.has(m, 255) && ShishouBorrowTable.has(m, 3) && !ShishouBorrowTable.has(m, 4));
    }

    @Test void theWideTableParsesAndKeepsOldIdx() {
        String json = "{\"skills\":[{\"idx\":5,\"source\":\"tensura\",\"kind\":\"SKILL\",\"id\":\"tensura:a\",\"label\":\"A\",\"level\":1,\"mana\":5,\"cooldown\":40},"
                + "{\"idx\":200,\"source\":\"tensura\",\"kind\":\"SKILL\",\"id\":\"tensura:b\",\"label\":\"B\",\"level\":1,\"mana\":5,\"cooldown\":40},"
                + "{\"idx\":200,\"source\":\"tensura\",\"kind\":\"SKILL\",\"id\":\"tensura:c\",\"label\":\"C\",\"level\":1,\"mana\":5,\"cooldown\":40},"
                + "{\"idx\":256,\"source\":\"tensura\",\"kind\":\"SKILL\",\"id\":\"tensura:d\",\"label\":\"D\",\"level\":1,\"mana\":5,\"cooldown\":40}]}";
        var t = ShishouBorrowTable.parse(json);
        assertEquals(java.util.List.of(5, 200), t.stream().map(ShishouBorrowTable.Entry::idx).toList(), "a repeated idx and an idx past 255 are skipped");
    }

    @Test void recordKeepsHighBitsAndOldSavesLoad() {
        ShishouRecord r = new ShishouRecord();
        var hi = new ShishouBorrowTable.Entry(130, "tensura", ShishouBorrowTable.Kind.SKILL, "tensura:x", "X", 0, 10, 100, 0, java.util.List.of("crystalonly"), 5);
        var lo = new ShishouBorrowTable.Entry(7, "tensura", ShishouBorrowTable.Kind.SKILL, "tensura:y", "Y", 0, 10, 100, 0, java.util.List.of("crystalonly"), 5);
        assertTrue(r.learnBorrowed(hi));
        assertFalse(r.learnBorrowed(hi));
        assertTrue(r.learnBorrowed(lo));
        ShishouRecord back = ShishouRecord.fromMap(r.toMap());
        assertTrue(ShishouBorrowTable.has(back.borrowedMask(), 130) && ShishouBorrowTable.has(back.borrowedMask(), 7));
        assertEquals(1L << 7, back.borrowed(), "word 0 is saved exactly as before");
        Map<String, Long> old = Map.of("bmask", 1L << 7);
        assertTrue(ShishouBorrowTable.has(ShishouRecord.fromMap(old).borrowedMask(), 7), "an old save loads");
    }
}

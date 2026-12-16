package com.newuniverse.nusmp.client.ui.codex;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WikiSearchTest {
    private static final List<WikiSearch.Entry> ALL = List.of(
            new WikiSearch.Entry("wiki", "Relics", "Items of the labyrinth"),
            new WikiSearch.Entry("wiki", "Gacha", "Roll followers with a relic"),
            new WikiSearch.Entry("wiki", "Shinso", "The system lady"));

    @Test void titleHitsRankFirst() {
        List<WikiSearch.Entry> r = WikiSearch.search(ALL, "relic");
        assertEquals("Relics", r.get(0).title());
        assertEquals(2, r.size());
    }

    @Test void everyWordMustMatchAndCaseIsIgnored() {
        assertEquals(1, WikiSearch.search(ALL, "SYSTEM lady").size());
        assertTrue(WikiSearch.search(ALL, "system dragon").isEmpty());
    }

    @Test void emptyQueryListsAll() { assertEquals(3, WikiSearch.search(ALL, "  ").size()); }

    @Test void wrapAndPages() {
        List<String> lines = WikiSearch.wrap("aa bb cc dd ee", 5, String::length);
        assertEquals(List.of("aa bb", "cc dd", "ee"), lines);
        assertEquals(2, WikiSearch.pages(lines, 2).size());
        assertEquals(1, WikiSearch.pages(List.of(), 4).size());
    }
}

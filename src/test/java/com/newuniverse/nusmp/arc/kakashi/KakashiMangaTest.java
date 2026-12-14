package com.newuniverse.nusmp.arc.kakashi;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KakashiMangaTest {
    @Test
    void threeVolumesWithShortPagesAndCovers() throws Exception {
        assertEquals(3, KakashiManga.VOLUMES);
        assertEquals(3, KakashiManga.TITLES.length);
        for (int v = 1; v <= 3; v++) {
            assertTrue(KakashiManga.shortTitle(KakashiManga.TITLES[v - 1]).length() <= 32, "a written-book title is at most 32 characters (a longer one crashed the client)");
            assertTrue(KakashiManga.pages(v).size() >= 6, "volume " + v + " has its pages");
            for (String p : KakashiManga.pages(v)) assertTrue(p.length() <= 260, "a page fits a book page: " + p.length());
            assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/item/manga/kakashi_" + v + ".png")), "cover " + v);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/models/item/manga/kakashi_" + v + ".json")), "model " + v);
        }
    }
}

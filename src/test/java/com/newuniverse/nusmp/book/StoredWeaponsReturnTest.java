package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Losing a grimoire must not delete the weapons in it: every book passes the one hook, and a book's data is not copied with the weapons still in it. */
class StoredWeaponsReturnTest {
    private static final Path MAIN = Path.of("src/main/java/com/newuniverse/nusmp");

    @Test
    void everyGrimoireRunsTheHook() throws Exception {
        assertTrue(Files.readString(MAIN.resolve("book/GrimoireBook.java")).contains("WeaponStore.giveBack(p, instance)"));
        try (var files = Files.walk(MAIN)) {
            for (Path f : files.filter(x -> x.toString().endsWith("Book.java")).toList()) {
                String s = Files.readString(f);
                int at = s.indexOf("void onForgetSkill(");
                if (at >= 0) assertTrue(s.indexOf("super.onForgetSkill(", at) > at, f + " swallows the hook that returns the stored weapons");
            }
        }
    }

    @Test
    void aRemovedMagicReturnsThemBeforeItsDataIsCopied() throws Exception {
        String s = Files.readString(MAIN.resolve("core/magic/profile/RetiredMagic.java"));
        int give = s.indexOf("WeaponStore.giveBack(p, from)");
        assertTrue(give > 0 && give < s.indexOf("if (takeOver("));
    }
}

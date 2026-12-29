package com.newuniverse.nusmp.grimoire;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.book.ArmourPolicy;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every grimoire page says what it does: none is left with "a page of X Magic. Summon the grimoire, chant, and release." */
class GrimoirePageTextTest {
    private static JsonObject json(String p) throws Exception { return JsonParser.parseString(Files.readString(Path.of(p))).getAsJsonObject(); }

    @Test void noPageHasThePlaceholderText() throws Exception {
        JsonObject lang = json("src/main/resources/assets/anime_multiverse/lang/en_us.json");
        for (String k : lang.keySet()) if (k.startsWith("anime_multiverse.page.book_"))
            assertFalse(lang.get(k).getAsString().contains("chant, and release"), k);
        JsonObject frag = json("tools/lang/element.pages.json");
        for (String k : frag.keySet()) assertEquals(frag.get(k), lang.get(k), k + " is merged into en_us.json");
    }

    /** Words that promise something worn: a suit that forges, grows or closes on the player, comes piece by piece, or is worn. */
    private static final Pattern SUIT = Pattern.compile("piece by piece|(two|eleven) pieces|\\bforg(e|es|ed|ing) (it|them)?(self|selves)? ?(on|over)\\b"
            + "|\\b(armou?r|plates?|mail|garb|suit|dress|raiment|regalia|frame|coat|shroud|mantle)\\b[^.;:]{0,40}\\b(forges?|forms?|grows?|drops|lunges|spreads|drifts|closes|assembles)\\b"
            + "|\\byou wear the [^.]*(armou?r|mantle|suit|coat)|\\b(is|be) worn\\b|worn as armour|wraps you like armour|armou?r's hand|breastplate|clad in|dress and crown|climbs over the mage", Pattern.CASE_INSENSITIVE);

    @Test void onlyAPageThatDressesThePlayerPromisesASuit() throws Exception {
        JsonObject lang = json("src/main/resources/assets/anime_multiverse/lang/en_us.json");
        ArmourPolicy policy = ArmourPolicy.parse(Files.readString(Path.of("src/main/resources/data/anime_multiverse/armour_policy.json")));
        List<String> bad = new ArrayList<>();
        int suits = 0;
        for (String k : lang.keySet()) {
            Matcher m = Pattern.compile("anime_multiverse\\.page\\.book_([a-z_]+)\\.([a-z0-9_]+)").matcher(k);
            if (!m.matches() || !SUIT.matcher(lang.get(k).getAsString()).find()) continue;
            String magic = m.group(1).equals("fire") ? "FLAME" : m.group(1).toUpperCase(Locale.ROOT);
            if (policy.dresses(magic, m.group(2))) suits++;
            else bad.add(k.substring(22) + ": " + lang.get(k).getAsString());
        }
        assertEquals(List.of(), bad, "these pages draw no suit: say what the spell does, or give the page one in armour_policy.json");
        assertTrue(suits >= 15, "the words to look for no longer find the real suits: " + suits);
    }
}

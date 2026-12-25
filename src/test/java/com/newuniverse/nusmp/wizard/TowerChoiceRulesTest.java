package com.newuniverse.nusmp.wizard;

import com.newuniverse.nusmp.blackclover.Kingdom;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.multiverse.Race;
import com.newuniverse.nusmp.multiverse.SocialClass;
import com.newuniverse.nusmp.wizard.TowerChoice.Gift;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The screen promises numbers (3 leaves: 78 in 100, gift: 70 small, 25 good, 5 big): these hold the roads to them, and the shelves to every magic a player can have. */
class TowerChoiceRulesTest {
    private static final int ROLLS = 60_000;
    private static final List<MagicType> POOL = List.of(MagicType.FLAME, MagicType.WATER, MagicType.SONG);
    private static final Path SHELVES = Path.of("src/main/resources/data/anime_multiverse/tower/magic_tabs.json");

    private static void share(double percent, int count, String what) { assertEquals(percent, 100.0 * count / ROLLS, 1.0, what); }

    @Test
    void theRolledRoadsKeepThePromisedOdds() {
        Map<Kingdom, Integer> kingdoms = new EnumMap<>(Kingdom.class);
        Map<SocialClass, Integer> classes = new EnumMap<>(SocialClass.class);
        Map<MagicType, Integer> magics = new EnumMap<>(MagicType.class);
        int four = 0;
        RandomSource rng = RandomSource.create(7);
        for (int i = 0; i < ROLLS; i++) {
            Questionnaire.Result r = TowerChoice.result(null, POOL, rng);
            assertTrue(r.leaves() == 3 || r.leaves() == 4);
            assertEquals(r.leaves(), r.kingdom().coverFor(r.leaves()).tier, "the cover has the leaves that were rolled");
            assertNotEquals(Race.DEVIL, r.blood());
            if (r.leaves() == 4) four++;
            kingdoms.merge(r.kingdom(), 1, Integer::sum);
            classes.merge(r.social(), 1, Integer::sum);
            magics.merge(r.primary(), 1, Integer::sum);
        }
        share(TowerChoice.FOUR_LEAVES, four, "four leaves");
        for (Kingdom k : Kingdom.values()) share(100.0 / Kingdom.values().length, kingdoms.get(k), k.name());
        for (MagicType m : POOL) share(100.0 / 3, magics.get(m), m.name());
        share(5, classes.get(SocialClass.ROYALTY), "royalty");
        share(20, classes.get(SocialClass.NOBLE), "noble");
        share(45, classes.get(SocialClass.COMMONER), "commoner");
        share(30, classes.get(SocialClass.PEASANT), "peasant");
    }

    @Test
    void aWishIsKeptAndOnlyWhatWasOfferedCanBeWished() {
        RandomSource rng = RandomSource.create(1);
        for (int i = 0; i < 100; i++) assertEquals(MagicType.SONG, TowerChoice.result(MagicType.SONG, POOL, rng).primary());
        assertNull(TowerChoice.result(MagicType.ANTI_MAGIC, POOL, rng));
        assertNull(TowerChoice.result(null, List.of(), rng));
    }

    @Test
    void theBigGiftComesOnce() {
        int[] first = new int[3], later = new int[3];
        for (int roll = 0; roll < 100; roll++) {
            first[TowerChoice.gift(roll, false).ordinal()]++;
            later[TowerChoice.gift(roll, true).ordinal()]++;
        }
        assertEquals(List.of(70, 25, 5), List.of(first[Gift.SMALL.ordinal()], first[Gift.MEDIUM.ordinal()], first[Gift.BIG.ordinal()]));
        assertEquals(List.of(70, 30, 0), List.of(later[Gift.SMALL.ordinal()], later[Gift.MEDIUM.ordinal()], later[Gift.BIG.ordinal()]));
    }

    @Test
    void everyMagicStandsOnOneShelfAndNoForbiddenOne() throws IOException {
        List<MagicType> named = new ArrayList<>();
        for (MagicShelves.Shelf s : MagicShelves.parse(Files.readString(SHELVES))) named.addAll(s.magics());
        for (MagicType m : MagicType.values()) assertEquals(m.restricted() ? 0 : 1, named.stream().filter(m::equals).count(), m.name());
        assertThrows(IllegalArgumentException.class, () -> MagicShelves.parse("{\"shelves\": [{\"tab\": \"fire\", \"magics\": [\"FLAME\", \"FLAME\"]}]}"));
        assertThrows(IllegalArgumentException.class, () -> MagicShelves.parse("{\"shelves\": [{\"tab\": \"moon\", \"magics\": [\"FLAME\"]}]}"));
    }

    @Test
    void withoutTheFileNoMagicIsLost() throws IOException {
        List<MagicType> pool = List.of(MagicType.values()).stream().filter(m -> !m.restricted()).toList();
        try {
            for (String json : List.of("{\"shelves\": []}", "{\"shelves\": [{\"tab\": \"fire\", \"magics\": [\"FLAME\", \"SONG\"]}]}", Files.readString(SHELVES))) {
                MagicShelves.install(MagicShelves.parse(json));
                List<MagicType> shown = MagicShelves.of(pool).stream().flatMap(s -> s.magics().stream()).toList();
                assertEquals(pool.size(), shown.size());
                assertTrue(shown.containsAll(pool));
            }
            assertEquals(List.of("fire", "misc"), MagicShelves.of(POOL.stream().filter(m -> m != MagicType.WATER).toList()).stream().map(MagicShelves.Shelf::tab).toList(), "an empty bookmark is not shown");
        } finally {
            MagicShelves.install(List.of());
        }
    }
}

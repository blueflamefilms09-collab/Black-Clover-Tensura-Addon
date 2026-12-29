package com.newuniverse.nusmp.npcquest;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every contract names a real character, real items of this mod, and has its advancement; the states follow in order. */
class NpcContractsTest {
    @Test
    void contractsPointAtRealThings() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        assertTrue(NpcContracts.all().size() >= 30);
        for (NpcContracts.Contract c : NpcContracts.all().values()) {
            assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/advancement/arc/met_" + c.id() + ".json")), "no such character " + c.id());
            assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/advancement/arc/contract_" + c.id() + ".json")), "no advancement for " + c.id());
            java.util.List<String> items = new java.util.ArrayList<>();
            c.rewards().forEach(r -> items.add(r.item()));
            c.needs().stream().filter(n -> n.kind().equals("item")).forEach(n -> items.add(n.id()));
            if (c.goal().give()) items.add(c.goal().arg());
            for (String i : items) {
                if (!i.startsWith("anime_multiverse:")) continue;
                assertTrue(lang.contains("\"item.anime_multiverse." + i.substring(17) + "\"") || lang.contains("\"block.anime_multiverse." + i.substring(17) + "\""), c.id() + ": no item " + i);
            }
            assertTrue(c.quote().length() <= 120 && c.title().length() <= 40 && c.task().length() <= 70, c.id() + " does not fit the window");
            assertTrue(c.needs().size() <= 3, c.id() + " has more needs than the window shows");
        }
    }

    @Test
    void statesFollowInOrder() {
        assertEquals(NpcContracts.LOCKED, NpcContracts.state(false, false, false, 0, 1));
        assertEquals(NpcContracts.OFFER, NpcContracts.state(false, false, true, 0, 1));
        assertEquals(NpcContracts.ACTIVE, NpcContracts.state(false, true, false, 0, 1));
        assertEquals(NpcContracts.READY, NpcContracts.state(false, true, false, 1, 1));
        assertEquals(NpcContracts.DONE, NpcContracts.state(true, false, true, 0, 1));
    }
}

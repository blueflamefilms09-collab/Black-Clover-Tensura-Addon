package com.newuniverse.nusmp.grimoire;

import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.rebirth.AffinitySigilItem;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** 5.27.0: no two quads of a grimoire share a plane (the flicker), every magic has a sigil texture, and the Sigil of Affinity cycles. */
class GrimoireFlickerAndSigilTest {
    @Test
    void everyMagicHasASigilTexture() {
        Path dir = Path.of("src/main/resources/assets/anime_multiverse/textures/item/grimoire_book");
        for (MagicType m : MagicType.values())
            assertTrue(m.removed() || Files.exists(dir.resolve("magic_sigil_" + m.name().toLowerCase(java.util.Locale.ROOT) + ".png")), "sigil for " + m);
    }

    @Test
    void coverLayersAreFarEnoughApartToNotFlicker() {
        assertTrue(GrimoireBookPlan.Z1 >= 0.1f && GrimoireBookPlan.Z2 - GrimoireBookPlan.Z1 >= 0.1f && GrimoireBookPlan.Z3 - GrimoireBookPlan.Z2 >= 0.1f && GrimoireBookPlan.EMB_LIFT >= 0.1f);
    }

    @Test
    void theAffinityPickCycles() {
        assertEquals(0, AffinitySigilItem.next(-1, 5));
        assertEquals(3, AffinitySigilItem.next(2, 5));
        assertEquals(0, AffinitySigilItem.next(4, 5));
        assertEquals(0, AffinitySigilItem.next(0, 0));
    }
}

package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShishouFormsTest {
    @Test void cycleWrapsAndOrdinalsAreStable() {
        ShishouForms f = ShishouForms.LONGSWORD;
        for (int i = 0; i < ShishouForms.values().length; i++) f = ShishouForms.next(f);
        assertEquals(ShishouForms.LONGSWORD, f);
        assertEquals(ShishouForms.KATANA, ShishouForms.byOrdinal(1), "saved ordinals: append only");
        assertEquals(ShishouForms.DAGGERS, ShishouForms.byOrdinal(3));
        assertEquals(ShishouForms.ARMOUR, ShishouForms.byOrdinal(4));
        assertEquals(ShishouForms.LONGSWORD, ShishouForms.byOrdinal(99), "unknown = longsword");
        assertNull(ShishouForms.byId("nope"));
    }

    @Test void armourAbsorbsFortyPercent() { assertEquals(60f, ShishouForms.absorbed(100f), 1e-4); }

    @Test void everyFormMeshAndSkinIsShipped() {
        for (ShishouForms f : ShishouForms.values()) {
            if (f.mesh == null) continue;
            assertNotNull(getClass().getResource("/assets/anime_multiverse/weapon_meshes/" + f.mesh + ".txt"), f.mesh + " mesh");
            assertNotNull(getClass().getResource("/assets/anime_multiverse/textures/entity/weapon/" + f.mesh + ".png"), f.mesh + " skin");
        }
    }

    @Test void formsDifferInNumbers() {
        assertTrue(ShishouForms.SPEAR.reach > ShishouForms.LONGSWORD.reach, "the spear reaches further");
        assertTrue(ShishouForms.KATANA.speed > ShishouForms.LONGSWORD.speed, "the katana is quicker");
        assertTrue(ShishouForms.DAGGERS.speed > ShishouForms.KATANA.speed && ShishouForms.DAGGERS.damageShare < ShishouForms.KATANA.damageShare, "the daggers are fastest and lightest");
        assertTrue(ShishouForms.GREATSWORD.damageShare > 0 && ShishouForms.SHIELD.absorb > 0 && ShishouForms.ARMOUR.absorb > ShishouForms.SHIELD.absorb, "greatsword hits hardest, armour guards more than the shield"));
    }
}

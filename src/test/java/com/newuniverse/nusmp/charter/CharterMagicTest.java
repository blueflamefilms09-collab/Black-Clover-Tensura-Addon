package com.newuniverse.nusmp.charter;

import com.newuniverse.nusmp.blackclover.MagicType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CharterMagicTest {
    @Test
    void zogratisBooksGiveTheirCanonMagic() {
        assertEquals(MagicType.GRAVITY, CharterMagic.magicOf(CharterTable.byId("dante")));
        assertEquals(MagicType.BLOOD, CharterMagic.magicOf(CharterTable.byId("vanica")));
        assertEquals(MagicType.BONE, CharterMagic.magicOf(CharterTable.byId("zenon")));
        assertEquals(MagicType.SOUL, CharterMagic.magicOf(CharterTable.byId("lucius")));
    }

    @Test
    void floorBossesWithoutABookGetAFixedMagic() {
        assertEquals(MagicType.EARTH, CharterMagic.magicOf(CharterTable.byId("goliath")));
        assertEquals(MagicType.WATER, CharterMagic.magicOf(CharterTable.byId("charybdis_spawn")));
    }
}

package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.DbRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DbAnimeFxTest {
    @Test void everyActiveMoveHasAnAnimeLook() {
        for (DbRules.Spec s : DbRules.SPECS)
            for (DbRules.Mode m : s.modes())
                if (!m.passive()) assertNotEquals(DbAnimeFx.Look.NONE, DbAnimeFx.look(m.id(), m.move().prim()), s.id() + "." + m.id());
    }

    @Test void signatureMovesLookLikeTheAnime() {
        assertEquals(DbAnimeFx.Look.KAMEHAMEHA, DbAnimeFx.look("god_kamehameha", DbRules.Prim.BEAM));
        assertEquals(DbAnimeFx.Look.KAMEHAMEHA, DbAnimeFx.look("father_son_kamehameha", DbRules.Prim.BEAM));
        assertEquals(DbAnimeFx.Look.SPIRIT_BOMB, DbAnimeFx.look("spirit_bomb", DbRules.Prim.BLAST));
        assertEquals(DbAnimeFx.Look.FLASH, DbAnimeFx.look("solar_flare_krillin", DbRules.Prim.STOP));
        assertEquals(DbAnimeFx.Look.AFTERIMAGE, DbAnimeFx.look("instant_transmission", DbRules.Prim.RUSH));
        assertEquals(DbAnimeFx.Look.DRAGON, DbAnimeFx.look("dragon_fist", DbRules.Prim.RUSH));
        assertEquals(DbAnimeFx.Look.BIND, DbAnimeFx.look("god_bind", DbRules.Prim.BIND));
        assertEquals(DbAnimeFx.Look.BEAM, DbAnimeFx.look("masenko", DbRules.Prim.STOP));
        assertTrue(DbAnimeFx.orbSize(8) < DbAnimeFx.orbSize(9) && DbAnimeFx.orbSize(14) > 2f && DbAnimeFx.orbSize(100) <= 2.8f);
        assertEquals(DbAnimeFx.Look.BEAM, DbAnimeFx.look("galick_gun", DbRules.Prim.BEAM));
        assertEquals(DbAnimeFx.Look.EXPLOSION, DbAnimeFx.look("final_explosion", DbRules.Prim.DETONATE));
    }
}

package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Goal;
import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Need;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The mind, houses, arts and weapon grades of a free avatar. */
class AvatarMindTest {
    private static AvatarMind roll(long seed, String family, String outfit) { return AvatarMind.roll(new Random(seed), family, outfit, List.of("tensura:magic_sense"), "Staff", 0.2); }

    @Test
    void noTwoMindsAreAlike() {
        Set<String> seen = new HashSet<>();
        int angry = 0;
        for (int k = 0; k < 500; k++) {
            AvatarMind m = roll(k, "ELF", "Druid");
            assertNotEquals(m.first, m.second);
            seen.add(m.first + "/" + m.second + java.util.Arrays.toString(m.drives));
            if (m.grudge != AvatarMind.Grudge.NONE) angry++;
            for (int d : m.drives) assertTrue(d >= 5 && d <= 95);
        }
        assertTrue(seen.size() > 490, "" + seen.size());
        assertTrue(angry > 30 && angry < 200, "" + angry);
        double orc = 0, wight = 0;
        for (int k = 0; k < 300; k++) { orc += roll(k, "ORC", "Berserker").drive(AvatarMind.Drive.BOLD); wight += roll(k, "ELF", "Cleric").drive(AvatarMind.Drive.BOLD); }
        assertTrue(orc > wight, "race and class shape it");
    }

    @Test
    void aNeedDecidesWhatComesNext() {
        Map<Goal, Double> can = new EnumMap<>(Goal.class);
        for (Goal g : Goal.values()) can.put(g, 1.0);
        int fed = 0, slept = 0;
        for (int k = 0; k < 200; k++) {
            AvatarMind m = roll(k, "HUMAN", "Knight");
            m.needs[Need.FOOD.ordinal()] = 5;
            assertEquals(Need.FOOD, m.lacking());
            if (EnumSet.of(Goal.EAT, Goal.COOK, Goal.HUNT, Goal.FARM, Goal.FISH, Goal.FORAGE).contains(m.choose(can, new Random(k)))) fed++;
            m = roll(k, "HUMAN", "Knight");
            m.needs[Need.REST.ordinal()] = 2;
            if (m.choose(can, new Random(k)) == Goal.SLEEP) slept++;
        }
        assertTrue(fed > 180 && slept > 130, fed + " " + slept);
        AvatarMind m = roll(1, "HUMAN", "Knight");
        for (int minute = 0; minute < 60; minute++) m.live(60, "HUMAN", true, true);
        assertNotNull(m.lacking());
    }

    @Test
    void aLonelyGrudgeGrows() {
        AvatarMind m = roll(3, "HUMAN", "Knight");
        m.grudge = AvatarMind.Grudge.COPY; m.bond = 0;
        for (int k = 0; k < 120 * 12; k++) m.together(5, false);
        assertEquals(120 * 60, m.neglect);
        assertTrue(m.bond < -50, "" + m.bond);
        for (int k = 0; k < 1000; k++) m.together(5, true);
        assertEquals(0, m.neglect);
    }

    @Test
    void aMindSurvivesASave() {
        AvatarMind m = roll(9, "DWARF", "Knight");
        m.homeStyle = 2; m.built = 40; m.mineAt = 3; m.neglect = 77; m.grudge = AvatarMind.Grudge.PRIDE; m.count(Goal.MINE);
        AvatarMind n = AvatarMind.load(m.save());
        assertEquals(m.first, n.first); assertEquals(m.second, n.second); assertArrayEquals(m.drives, n.drives);
        assertEquals(2, n.homeStyle); assertEquals(40, n.built); assertEquals(3, n.mineAt); assertEquals(77, n.neglect); assertEquals(m.grudge, n.grudge); assertEquals(m.done, n.done);
    }

    @Test
    void namesAreNewAndShort() {
        Set<String> taken = new HashSet<>();
        for (String f : List.of("HUMAN", "ORC", "ELF", "DAEMON")) for (int k = 0; k < 60; k++) {
            String n = AvatarMind.name(new Random(k), f, taken);
            assertTrue(n.length() >= 3 && n.length() <= 16 && taken.add(n), n);
        }
    }

    @Test
    void housesAreBoundedAndComplete() {
        for (int s = 0; s < AvatarHouse.STYLES; s++) {
            var plan = AvatarHouse.plan(s);
            assertTrue(plan.size() <= AvatarHouse.MOST, AvatarHouse.NAMES[s] + " " + plan.size());
            Set<List<Integer>> at = new HashSet<>();
            Set<AvatarHouse.Role> has = EnumSet.noneOf(AvatarHouse.Role.class);
            for (var p : plan) { assertTrue(at.add(List.of(p.x(), p.y(), p.z())), "two parts in one place"); has.add(p.role()); }
            assertTrue(has.containsAll(EnumSet.of(AvatarHouse.Role.DOOR, AvatarHouse.Role.BED, AvatarHouse.Role.CHEST, AvatarHouse.Role.TABLE, AvatarHouse.Role.FURNACE, AvatarHouse.Role.TORCH)), AvatarHouse.NAMES[s] + has);
        }
    }

    @Test
    void homesteadsAreOneCompactPlot() {
        for (int s = AvatarHouse.HOMESTEAD; s < AvatarHouse.HOMESTEAD + AvatarHouse.KINDS; s++) {
            var plan = AvatarHouse.plan(s);
            String name = AvatarHouse.NAMES[s];
            assertTrue(plan.size() <= AvatarHouse.MOST_HOMESTEAD, name + " " + plan.size());
            java.util.Map<List<Integer>, AvatarHouse.Role> at = new java.util.HashMap<>();
            for (var p : plan) {
                assertTrue(Math.abs(p.x()) <= AvatarHouse.half(s) && p.z() >= -AvatarHouse.front(s) && p.z() <= AvatarHouse.depth(s) && p.y() >= 0, name + " reaches out of its plot: " + p);
                if (p.role() != AvatarHouse.Role.CLEAR) assertNull(at.put(List.of(p.x(), p.y(), p.z()), p.role()), name + " two parts in one place " + p);
            }
            for (int x = -10; x <= 10; x++) for (int z = -7; z <= 10; z++) assertTrue(at.containsKey(List.of(x, 0, z)), name + " has a hole in the ground at " + x + " " + z);
            var fields = AvatarHouse.fields(s);
            var water = fields.stream().filter(p -> p.role() == AvatarHouse.Role.WATER).toList();
            assertTrue(fields.size() - water.size() >= 55, name + " fields " + fields.size());
            for (var p : fields) assertTrue(water.stream().anyMatch(w -> Math.abs(w.x() - p.x()) <= 4 && Math.abs(w.z() - p.z()) <= 4), name + " dry field " + p);
            for (var p : fields) assertNull(at.get(List.of(p.x(), 1, p.z())), name + " something stands on the field " + p);
            if (s != AvatarHouse.HOMESTEAD + AvatarHouse.STILTS) for (int z = -6; z < 0; z++) assertNull(at.get(List.of(0, 1, z)), name + " the way to the door is blocked at " + z);
            for (var p : plan) if (p.role() == AvatarHouse.Role.LADDER) assertNotNull(at.get(List.of(p.x(), p.y(), p.z() + 1)), name + " a ladder on nothing " + p);
            assertEquals(AvatarHouse.Role.GATE, at.get(List.of(0, 1, -7)));
            assertTrue(plan.stream().limit(AvatarHouse.core(s)).anyMatch(p -> p.role() == AvatarHouse.Role.BED), name + " cannot be lived in when its house stands");
            for (int x = -9; x <= 9; x++) for (int z = -6; z <= 9; z++) if (Math.abs(x) == 9 || z == -6 || z == 9 || x <= -1 && z <= -1) {      // nothing to step on beside a fence, but under the roof of the store
                var here = at.get(List.of(x, 1, z));
                assertTrue(here == null || here == AvatarHouse.Role.RAIL || here == AvatarHouse.Role.GATE || here == AvatarHouse.Role.LAMP || here == AvatarHouse.Role.FENCE || at.get(List.of(x, 2, z)) != null || at.get(List.of(x, 3, z)) != null, name + " a step over the fence at " + x + " " + z + " " + here);
            }
            for (var p : plan) if (p.role() == AvatarHouse.Role.LAMP) assertNotNull(at.get(List.of(p.x(), p.y() - 1, p.z())), name + " a lamp in the air " + p);
        }
    }

    @Test
    void artsFitTheFighter() {
        UUID id = new UUID(5, 9);
        assertEquals(3, AvatarArts.pick(id, "Knight", "Katana", 1).size());
        assertTrue(AvatarArts.pick(id, "Knight", "Katana", 5).size() > 3);
        assertEquals(AvatarArts.pick(id, "Knight", "Katana", 3), AvatarArts.pick(id, "Knight", "Katana", 3));
        assertEquals("summon_hound_dog", AvatarArts.summon(id, "HUMAN", "Necromancer", 1));
        assertEquals("summon_daemon", AvatarArts.summon(id, "HUMAN", "Warlock", 3));
        assertTrue(AvatarArts.summon(id, "HUMAN", "Sorcerer", 1).contains("elemental"));
    }

    @Test
    void weaponsCarryTheirQuality() {
        for (int t = 0; t < AvatarLooks.WEAPONS.length; t++) for (int q = 0; q < AvatarLooks.QUALITIES.length; q++) {
            int w = AvatarLooks.weapon(t, q);
            assertEquals(t, AvatarLooks.weaponType(w)); assertEquals(q, AvatarLooks.weaponTier(w));
        }
        assertEquals(2, AvatarLooks.weaponType(2));                                 // what was saved before there were qualities
        assertEquals(0, AvatarLooks.weaponTier(2));
    }
}

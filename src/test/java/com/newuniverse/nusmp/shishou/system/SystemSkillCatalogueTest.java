package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.shishou.ShishouModes;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Lane shinso-ui: the merged "Sword skills" list has every node, every cast and every routed sword ability exactly once, fills the 45 slots and scrolls by rows; the cast rules of the five new casts. */
class SystemSkillCatalogueTest {
    @Test
    void everythingIsListedOnceAndTheSlotsAreFull() {
        List<SystemSkillCatalogue.Entry> all = SystemSkillCatalogue.all();
        assertTrue(all.size() >= SystemSkillCatalogue.SLOTS, "at least the 45 slots are filled, got " + all.size());
        Set<String> seen = new HashSet<>();
        for (SystemSkillCatalogue.Entry e : all) assertTrue(seen.add(e.kind() + ":" + e.ref()), "listed twice: " + e.name());
        for (SystemRules.Node n : SystemRules.Node.values()) assertTrue(seen.contains((n.ordinal() >= SystemRules.Node.SWORD_SENSORY.ordinal() ? "MODE_NODE:" : "NODE:") + n.ordinal()), "node missing: " + n.english);
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) if (!c.passive()) assertTrue(seen.contains("CAST:" + c.ordinal()), "cast missing: " + c.english);
        for (var s : ShishouModes.routed()) assertTrue(seen.contains("SWORD:" + s.bit()), "sword ability missing: " + s.english());
        assertEquals(0, SystemSkillCatalogue.maxScroll(45));
        assertEquals(1, SystemSkillCatalogue.maxScroll(53));
    }

    @Test
    void everySectionIsUsedAndTagsAreThreeLetters() {
        boolean[] used = new boolean[SystemSkillCatalogue.SECTIONS.length];
        for (SystemSkillCatalogue.Entry e : SystemSkillCatalogue.all()) {
            used[e.section()] = true;
            assertEquals(3, e.tag().length(), "tag of " + e.name() + " is " + e.tag());
        }
        for (int i = 0; i < used.length; i++) assertTrue(used[i], "empty section " + SystemSkillCatalogue.SECTIONS[i]);
        assertEquals(SystemSkillCatalogue.SECTIONS.length, SystemSkillCatalogue.COLOURS.length);
    }

    @Test
    void openFollowsTheNodeAndTheLevel() {
        long none = 0L;
        for (SystemSkillCatalogue.Entry e : SystemSkillCatalogue.all()) {
            if (e.kind() == SystemSkillCatalogue.Kind.CAST) assertFalse(SystemSkillCatalogue.open(e, none, 100, -1L), "a cast is shut without its node: " + e.name());
            if (e.kind() == SystemSkillCatalogue.Kind.CAST) assertTrue(SystemSkillCatalogue.open(e, SystemCastRules.Cast.byIndex(e.ref()).node.bit(), 1, 0L), "a cast opens with its node: " + e.name());
        }
    }

    @Test
    void theFiveNewCastsBelongToTheFiveNodesThatHadNone() {
        assertEquals(SystemRules.Node.PARALLEL_THOUGHT, SystemCastRules.Cast.PARALLEL_THOUGHT.node);
        assertEquals(SystemRules.Node.FORM_TRANSFORMATION, SystemCastRules.Cast.FORM_CHANGE.node);
        assertEquals(SystemRules.Node.DOPPELGANGER_MAX, SystemCastRules.Cast.MANA_DOPPELGANGER.node);
        assertEquals(SystemRules.Node.SKILL_TAKER_SP, SystemCastRules.Cast.SKILL_TAKER.node);
        assertEquals(SystemRules.Node.HIGH_SPEED_THOUGHT, SystemCastRules.Cast.HIGH_SPEED_THOUGHT.node);
        assertTrue(SystemCastRules.Cast.values().length < SystemCastRules.SW_BASE, "cast bits stay below the switch bits");
        assertEquals(1.0, SystemCastRules.thoughtFactor(false, false), 1e-9);
        assertEquals(0.5, SystemCastRules.thoughtFactor(true, false), 1e-9);
        assertEquals(0.375, SystemCastRules.thoughtFactor(true, true), 1e-9);
        assertEquals(0, SystemCastRules.nextForm(-1));
        assertEquals(1, SystemCastRules.nextForm(0));
        assertEquals(0, SystemCastRules.nextForm(SystemCastRules.FORMS.length - 1));
    }
}

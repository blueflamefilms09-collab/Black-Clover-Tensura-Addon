package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Lane shinso-ui: the Evolve window's lines: every System skill is in exactly one line, a second form's prerequisite is the first, and the steps and reasons read right. */
class SystemEvolutionLinesTest {
    @Test
    void everySystemSkillIsInExactlyOneLine() {
        Set<SystemRules.Node> seen = new HashSet<>();
        for (SystemEvolutionLines.Line l : SystemEvolutionLines.lines()) {
            assertTrue(l.size() >= 1 && l.size() <= 2);
            for (int i = 0; i < l.size(); i++) {
                assertTrue(seen.add(l.form(i)), "in two lines: " + l.form(i).english);
                if (i > 0) assertEquals(l.form(i - 1).ordinal(), l.form(i).requires, "a later form needs the one before it: " + l.form(i).english);
                else assertEquals(-1, l.form(i).requires);
            }
        }
        for (SystemRules.Node n : SystemRules.Node.values()) if (n.ordinal() < SystemRules.Node.SWORD_SENSORY.ordinal()) assertTrue(seen.contains(n), "not in any line: " + n.english);
    }

    @Test
    void stepsAndReasons() {
        SystemEvolutionLines.Line thought = SystemEvolutionLines.lines().stream().filter(l -> l.form(0) == SystemRules.Node.PARALLEL_THOUGHT).findFirst().orElseThrow();
        assertEquals(2, thought.size());
        assertEquals(0, SystemEvolutionLines.nextForm(thought, 0L));
        assertEquals("Awaken", SystemEvolutionLines.verb(thought, 0));
        assertEquals("Evolve", SystemEvolutionLines.verb(thought, 1));
        assertNull(SystemEvolutionLines.blocked(thought, 0L, 100));
        assertTrue(SystemEvolutionLines.blocked(thought, 0L, 1).contains("Evolution points"));
        long owned = SystemRules.Node.PARALLEL_THOUGHT.bit();
        assertEquals(1, SystemEvolutionLines.nextForm(thought, owned));
        assertNull(SystemEvolutionLines.blocked(thought, owned, 100));
        assertEquals(-1, SystemEvolutionLines.nextForm(thought, owned | SystemRules.Node.HIGH_SPEED_THOUGHT.bit()));
        assertEquals("Fully evolved.", SystemEvolutionLines.blocked(thought, owned | SystemRules.Node.HIGH_SPEED_THOUGHT.bit(), 0));
        assertTrue(SystemEvolutionLines.result(SystemRules.Node.HIGH_SPEED_THOUGHT).startsWith("Unlocks High-Speed Thought"));
    }
}

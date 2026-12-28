package com.newuniverse.nusmp.labyrinth.mega.puzzle;

import com.newuniverse.nusmp.labyrinth.mega.puzzle.rules.BoulderRoom;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.rules.IcePath;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.rules.ThreeSpirits;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why (owner): the answer may not stand in the room of its puzzle. The hidden board must play the same game, say nothing of the answer itself, and its clues must name all of it. */
class HiddenCluesTest {
    private static final List<String> HIDDEN = List.of("plate_sequence", "rune_copy", "torch_order", "pit_jump", "number_lock", "portal_maze");

    private static PuzzleRule rule(String id, long seed, int tier, boolean hidden) { return PuzzleCatalog.create(id, new Params(seed, 1, tier, hidden)); }

    @Test
    void theseKindsHaveCluesAndATextForThem() {
        List<String> with = new ArrayList<>();
        for (String id : PuzzleCatalog.ids()) if (!rule(id, 5, 3, true).clues().isEmpty()) with.add(id);
        assertEquals(HIDDEN, with);
        for (String id : HIDDEN) {
            assertNotNull(PuzzleText.en(id + ".away"), id);
            for (int tier = 1; tier <= 5; tier++) for (Fx f : rule(id, tier, tier, true).clues()) {
                assertNotNull(PuzzleText.resolve(id, f.key()), id + " " + f.key());
                for (String m : f.more()) if (m.startsWith("$")) assertNotNull(PuzzleText.en(m.substring(1)), m);
            }
        }
    }

    @Test
    void aHiddenBoardIsTheSameGameAndIsSolvable() {
        for (String id : HIDDEN) for (int tier = 1; tier <= 5; tier++) for (long seed = 0; seed < 20; seed++) {
            PuzzleRule a = rule(id, seed, tier, false), b = rule(id, seed, tier, true);
            assertEquals(a.clues(), b.clues(), id + ": the carvings must belong to this board");
            PuzzleSim sim = new PuzzleSim(b);
            sim.garbage(new SplittableRandom(seed), 40);
            assertTrue(b.solved() || sim.solve(1500), id);
        }
    }

    /** Boards that differ only in the answer must look alike and say the same things when clicked. */
    @Test
    void theRoomItselfNeverTellsTheAnswer() {
        for (String id : List.of("rune_copy", "number_lock", "pit_jump")) {
            PuzzleRule r = rule(id, 7, 3, true);
            Layout lay = r.layout();
            int last = lay.groups().size() - 1;
            if (id.equals("pit_jump")) for (int c : lay.cellsOf(last)) assertEquals(c == lay.start(last) ? 6 : 4, r.face(c, 0));
            if (id.equals("rune_copy")) for (int c : lay.cellsOf(0)) assertEquals(6, r.face(c, 0));
            if (id.equals("number_lock")) assertEquals(2, lay.groups().size());
        }
        assertEquals(1, rule("plate_sequence", 7, 3, true).layout().groups().size());
        PuzzleRule torch = rule("torch_order", 7, 3, true);
        List<Fx> read = torch.act(Act.click(0, torch.layout().total() - 1, 1));
        assertEquals(List.of("torn"), read.stream().map(Fx::key).toList());
    }

    @Test
    void theNewBoardsAskForRealWork() {
        for (int tier = 1; tier <= 5; tier++) for (long seed = 0; seed < 60; seed++) {
            assertTrue(((IcePath) rule("ice_path", seed, tier, false)).shortest() >= 3, "ice " + seed);
            assertTrue(((BoulderRoom) rule("boulder_room", seed, tier, false)).pushes() >= 2, "boulders " + seed + " tier " + tier);
            assertEquals(1, ((ThreeSpirits) rule("three_spirits", seed, tier, false)).solutions());
        }
    }

    @Test
    void theWayOverTheIceIsOneSlideAndNeverStopsOnARock() {
        PuzzleRule r = rule("ice_path", 3, 4, false);
        for (int i = 0; i < 60 && !r.solved(); i++) {
            for (Fx f : r.act(r.suggest(i))) if (f.kind() == Fx.Kind.SLIDE) {
                assertEquals(3, r.face(f.cell(), 1), "the end of a slide is free");
                assertEquals(Integer.toString(f.cell()), f.more().get(f.more().size() - 1));
            }
        }
        assertTrue(r.solved());
    }

    @Test
    void aBoulderCannotBeJumpedAndNobodyIsPushedInto() {
        PuzzleRule r = rule("boulder_room", 11, 1, false);
        int goal = -1;
        for (int c = 0; c < 6; c++) if (r.face(c, 0) == 2) goal = c;
        r.act(Act.stepOn(0, goal, 1, 0));
        assertFalse(r.solved(), "the gold tile only counts when it was walked to");
        assertNull(rule("boulder_room", 11, 1, false).suggest(1).item());
        assertNotEquals(-1, goal);
    }
}

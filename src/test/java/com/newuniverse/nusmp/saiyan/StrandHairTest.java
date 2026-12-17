package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The strand layout of the 5.9.0 Saiyan hair, headless: every shape is inside the budgets, sits on the scalp, leans the way it should and sways within bounds. */
class StrandHairTest {
    /** 6.43.0: these tests are about the 5.9.0 strand layout, which stays behind the switch; the wedge layout is checked by SaiyanHairCheck. */
    @BeforeEach void oldLayout() { StrandHair.setSpikes(false); }
    @AfterEach void newLayout() { StrandHair.setSpikes(true); }

    @Test
    void everyShapeIsInsideTheBudgets() {
        for (String shape : SaiyanHair.SHAPES) {
            List<StrandHair.Strand> full = StrandHair.layout(shape, false), far = StrandHair.layout(shape, true);
            assertFalse(full.isEmpty(), shape);
            assertTrue(full.size() <= StrandHair.MAX_STRANDS, shape + " strands " + full.size());
            assertTrue(StrandHair.cubeCount(full) <= StrandHair.MAX_CUBES, shape + " cubes " + StrandHair.cubeCount(full));
            assertTrue(StrandHair.cubeCount(far) <= StrandHair.MAX_FAR_CUBES, shape + " far cubes " + StrandHair.cubeCount(far));
            assertTrue(StrandHair.cubeCount(far) < StrandHair.cubeCount(full), shape + " far copy is lighter");
            for (StrandHair.Strand s : full) {
                assertTrue(s.segs() >= 1 && s.segs() <= StrandHair.MAX_SEGS, shape + " segs");
                assertTrue(s.len0() > 0 && s.w0() > 0 && s.taper() > 0.5f && s.taper() < 1f && s.lenDecay() > 0.5f && s.lenDecay() <= 1f, shape + " proportions");
            }
        }
    }

    @Test
    void anchorsSitOnTheScalpInsideTheHeadBox() {
        for (String shape : SaiyanHair.SHAPES)
            for (StrandHair.Strand s : StrandHair.layout(shape, false)) {
                assertTrue(Math.abs(s.x()) <= 4f && Math.abs(s.z()) <= 4f, shape + " anchor outside the head box " + s);
                assertTrue(s.y() >= -8f && s.y() <= 0f, shape + " anchor above or below the head " + s);
            }
    }

    @Test
    void crownStrandsLeanOutwardAndRiseAboveTheHead() {
        for (String shape : new String[] {"ss", "ss2", "god", "ui", "base"}) {
            float top = 0f;
            for (StrandHair.Strand s : StrandHair.layout(shape, false)) {
                float[] tip = StrandHair.tip(s);
                top = Math.min(top, tip[1]);                                      // y is down: the smallest y is the highest point
                if (!s.region().equals("crown") || (Math.abs(s.x()) < 0.1f && Math.abs(s.z()) < 0.1f)) continue;
                double outAnchor = Math.hypot(s.x(), s.z()), outTip = Math.hypot(tip[0], tip[2]);
                assertTrue(outTip > outAnchor, shape + ": a crown strand leans outward " + s);
            }
            assertTrue(top < -8f - 3f, shape + ": the hair rises at least 3 px above the head, top " + top);
        }
    }

    @Test
    void theLongManeHangsBelowTheHead() {
        float low = -100f;
        for (StrandHair.Strand s : StrandHair.layout("ss3", false)) low = Math.max(low, StrandHair.tip(s)[1]);
        assertTrue(low > 12f, "the Super Saiyan 3 mane reaches well below the neck, lowest tip y " + low);
        float ss = -100f;
        for (StrandHair.Strand s : StrandHair.layout("ss", false)) ss = Math.max(ss, StrandHair.tip(s)[1]);
        assertTrue(low > ss + 8f, "the mane is much longer than the plain Super Saiyan hair");
    }

    @Test
    void cubesWalkTheSameChainAsTheTip() {
        for (String shape : SaiyanHair.SHAPES)
            for (StrandHair.Strand s : StrandHair.layout(shape, false)) {
                List<float[]> cubes = StrandHair.cubes(s);
                assertEquals(s.segs(), cubes.size());
                float[] tip = StrandHair.tip(s);
                // the last cube's top face is centred on the tip
                float[] c = cubes.get(cubes.size() - 1);
                float cx = 0, cy = 0, cz = 0;
                for (int i = 0; i < 24; i += 3) { cx += c[i]; cy += c[i + 1]; cz += c[i + 2]; }
                float dist = (float) Math.sqrt(Math.pow(cx / 8 - tip[0], 2) + Math.pow(cy / 8 - tip[1], 2) + Math.pow(cz / 8 - tip[2], 2));
                assertTrue(dist <= s.lenAt(s.segs() - 1) + 1f, shape + ": the last cube ends at the tip, off by " + dist);
                for (float v : c) assertFalse(Float.isNaN(v) || Float.isInfinite(v));
            }
    }

    @Test
    void swayIsSmallBoundedAndStreamsBackWhenRunning() {
        for (float age = 0; age < 400; age += 3.7f)
            for (int i = 0; i < 20; i++)
                for (int k = 0; k < StrandHair.MAX_SEGS; k++) {
                    assertTrue(Math.abs(StrandHair.swayX(i, k, age, 0f, 1f)) <= 0.101f);
                    assertTrue(Math.abs(StrandHair.swayZ(i, k, age, 1f)) <= 0.071f);
                    assertTrue(Math.abs(StrandHair.swayX(i, k, age, 1f, 3f)) <= 0.101f * 3f + 0.05f * 5);
                }
        assertTrue(StrandHair.swayX(0, 3, 0f, 1f, 1f) < StrandHair.swayX(0, 3, 0f, 0f, 1f), "running bends the tips back (negative x)");
        assertTrue(StrandHair.swayX(0, 4, 10f, 0f, 3f) != StrandHair.swayX(0, 4, 10f, 0f, 1f), "loose hair swings more");
    }

    @Test
    void unknownShapeIsTheBaseHairAndFarCopyKeepsEveryOtherStrand() {
        assertEquals(StrandHair.layout("base", false), StrandHair.layout("nope", false));
        assertEquals(StrandHair.layout("base", false), StrandHair.layout(null, false));
        List<StrandHair.Strand> full = StrandHair.layout("ss", false), far = StrandHair.layout("ss", true);
        assertEquals((full.size() + 1) / 2, far.size());
        assertEquals(full.get(0).x(), far.get(0).x());
        for (StrandHair.Strand s : far) assertTrue(s.segs() <= 3);
    }
}

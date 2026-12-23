package com.newuniverse.nusmp.client.ui.kit;

import com.newuniverse.nusmp.client.hub.HubLayout;
import com.newuniverse.nusmp.client.hub.HubNodes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why: the World Seal look's shapes and tab hit boxes are pure maths; a wrong number is a broken frame or a tab that cannot be clicked. */
class SealLookTest {
    @Test
    void theRowsOfAPlateStayInsideItAndOnlyTwoCornersAreDeep() {
        for (int h : new int[]{14, 19, 60, 240})
            for (int c : new int[]{5, 8, 17}) {
                if (c > h / 2) continue;
                for (int y = 0; y < h; y++) {
                    int l = SealGeom.insetLeft(y, h, c), r = SealGeom.insetRight(y, h, c);
                    assertTrue(l >= 0 && l <= c && r >= 0 && r <= c, "row " + y + " of " + h + " cut " + c);
                }
                assertEquals(c, SealGeom.insetLeft(0, h, c));
                assertEquals(SealGeom.small(c), SealGeom.insetRight(0, h, c));
                assertEquals(c, SealGeom.insetRight(h - 1, h, c));
                assertEquals(SealGeom.small(c), SealGeom.insetLeft(h - 1, h, c));
            }
        assertEquals(0, SealGeom.tail(0, 19));
        assertTrue(SealGeom.tail(9, 19) > 0);
    }

    @Test
    void theWiderStageFitsTheWindowAndEveryRibbonCanBeClicked() {
        for (int[] win : new int[][]{{427, 240}, {480, 270}, {640, 360}, {960, 540}, {1920, 1080}})
            for (int pct : HubLayout.SIZE_STEPS) {
                HubLayout.View v = HubLayout.sealView(win[0], win[1], pct);
                assertTrue(v.wx(-HubLayout.SIDE) >= 0 && v.wx(HubLayout.STAGE_W) <= win[0] && v.wy(0) >= 0 && v.wy(HubLayout.STAGE_H) <= win[1], win[0] + "x" + win[1] + " at " + pct);
            }
        for (int i = 0; i < HubNodes.COUNT; i++) {
            assertEquals(i, HubLayout.ribbonAt(HubLayout.RIBBON_X + 5, HubLayout.ribbonY(i) + 3));
            assertTrue(HubLayout.ribbonY(i) + HubLayout.RIBBON_H <= HubLayout.STAGE_H);
        }
        assertTrue(HubLayout.RIBBON_X + HubLayout.RIBBON_W + HubLayout.RIBBON_OUT <= HubLayout.PANEL2.x(), "a ribbon must not cover the page");
    }
}

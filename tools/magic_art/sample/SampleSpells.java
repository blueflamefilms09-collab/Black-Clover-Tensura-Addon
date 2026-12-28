package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Example: a lion that runs, a ring of flames, an impact. */
final class SampleSpells extends MagicArt {
    private static final String[] PAGES = {"lion", "ring", "hit"};
    private static final int KIT = NAMES.length - 1;                       // the magic's own solid picture (magic_kit_draft.png)
    private static final PaintFigure LION = new PaintFigure("testlion", KIT);
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell != 0) return false;
        PaintFigure.rest(); PaintFigure.bend(1, 0.3f * sin(t * 0.5f), 0, 0);
        LION.draw(m, len * ease(t / (0.65f * dur)), -1.5f, 0, 0.08f * p, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);   // its front is +z; yaw PI/2 looks along +x
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell != 1) return false;
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float a = i * 2 * PI / n; tongue(m, cos(a) * r, sin(a) * r, 1.6f * span(t, i * 0.3f, 6 + i * 0.3f, dur - 8, dur), 0.4f, t, i, 0xFFC2400C, 0xFFFFB02E); }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell != 2) return false;
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.5f * p, t / dur, 0xFFFFB02E); sparks(m, 0, 0, 0, 2.5f * p, t / dur, m.some(20, 8), 3, 0xFFFFF0C0, 0xFFC2400C); return true;
    }
}

package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** The {@link MagicArt} behind every row of {@link SpellArts}. Render thread only. */
final class MagicArts {
    private MagicArts() {}

    /** The name after the {@code @} in spell_arts.txt. */
    static final Map<String, MagicArt> ALL = Map.ofEntries();
    private static final MagicArt[] ART = new MagicArt[SpellArts.ROWS.size()];
    private static final int[] SPELL = new int[ART.length];
    static {
        List<SpellArts.Row> rows = SpellArts.ROWS;
        for (int i = 0; i < ART.length; i++) { ART[i] = ALL.get(rows.get(i).art()); SPELL[i] = ART[i] == null ? -1 : Arrays.asList(ART[i].pages()).indexOf(rows.get(i).page()); }
    }

    static void draw(MagicMesh m, int row, int part, float t, float dur, float len, float size, int tint) {
        MagicArt a = ART[row]; int s = SPELL[row];
        if (s < 0) return;
        a.tint = tint;
        if (part == SpellLooks.CAST) a.cast(m, s, t, dur, len, size); else if (part == SpellLooks.ZONE) a.zone(m, s, t, dur, size); else a.burst(m, s, t, dur, size);
    }
}

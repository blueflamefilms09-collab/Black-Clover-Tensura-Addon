package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The {@link MagicArt} behind every row of {@link SpellArts}. Render thread only. */
final class MagicArts {
    private MagicArts() {}

    /** The name after the {@code @} in spell_arts.txt; its figures are read when the first of its spells is seen. */
    static final Map<String, Supplier<MagicArt>> ALL = Map.ofEntries();
    private static final Map<String, MagicArt> READY = new HashMap<>();
    private static final MagicArt[] ART = new MagicArt[SpellArts.ROWS.size()];
    private static final int[] SPELL = new int[ART.length];

    static MagicArt art(String name) { return READY.computeIfAbsent(name, n -> ALL.get(n).get()); }

    static void draw(MagicMesh m, int row, int part, float t, float dur, float len, float size, int tint) {
        MagicArt a = ART[row];
        if (a == null) {
            SpellArts.Row r = SpellArts.ROWS.get(row);
            a = ART[row] = art(r.art());
            SPELL[row] = Arrays.asList(a.pages()).indexOf(r.page());
        }
        int s = SPELL[row];
        if (s < 0) return;
        a.tint = tint;
        if (part == SpellLooks.CAST) a.cast(m, s, t, dur, len, size); else if (part == SpellLooks.ZONE) a.zone(m, s, t, dur, size); else a.burst(m, s, t, dur, size);
    }
}

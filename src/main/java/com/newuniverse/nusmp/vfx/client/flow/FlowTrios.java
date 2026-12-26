package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * Which shapes a {@link FlowTrio} draws, how large, and what is done with the ones that last: a chain that holds somebody for eight seconds flies as fast as any other and then stays. Approved by the owner as films first.
 * No Minecraft class is named: the tests run it. Render thread only.
 */
final class FlowTrios {
    private FlowTrios() {}

    static final int CAST = 0, ZONE = 1, BURST = 2;
    private static final int CHAIN = 0, DARK = 1, LIGHTNING = 2, MERCURY = 3, CRYSTAL = 4;
    private static final FlowTrio[] ALL = {new ChainFlow(), new DarkFlow(), new LightningFlow(), new MercuryFlow(), new CrystalFlow()};
    static final int COUNT = ALL.length * 3;

    /** The grimoire's colour and those of the bosses with the same magic. Gold chains, pink chains and white bolts of other skills keep their look. */
    private static final int[][] COLORS = {{0xC0C8E0, 0x6E7A8C, 0xD4DCE8}, {0x5B3A8A}, {0xFFE14A}, {0xC8E8FF, 0xC9D1DB}, {0xA0E0FF, 0xA48CE8, 0xE6F4FF}};

    /** Magic * 3 + part, or -1. */
    static int of(VfxShape s) {
        return switch (s) {
            case CHAIN_FX1 -> 0; case CHAIN_FX2 -> 1; case CHAIN_FX3 -> 2;
            case DARKFX_CAST -> 3; case DARKFX_ZONE -> 4; case DARKFX_BURST -> 5;
            case LIGHTNINGFX_CAST -> 6; case LIGHTNINGFX_ZONE -> 7; case LIGHTNINGFX_BURST -> 8;
            case MERCURY_FX1 -> 9; case MERCURY_FX2 -> 10; case MERCURY_FX3 -> 11;
            case CRYSTAL_FX1 -> 12; case CRYSTAL_FX2 -> 13; case CRYSTAL_FX3 -> 14;
            default -> -1;
        };
    }

    static boolean takes(int id, int color, boolean worn) {
        if (worn && id % 3 == CAST) return false;                                          // Gloom Cloak: something that flies, worn as a cloak
        if (color == 0) return true;
        for (int c : COLORS[id / 3]) if (c == (color & 0xFFFFFF)) return true;
        return false;
    }

    /** Longer than a flight or an impact: it stays until its time is over. */
    static boolean stays(int id, float dur) { int g = id / 3, part = id % 3; return part == CAST ? dur > 34 && (g == CHAIN || g == MERCURY) : part == BURST && dur > 60 && (g == CHAIN || g == CRYSTAL); }

    /** The size the drawing is asked for. {@code power}: as the server sent it. These three magics are shown larger than they are sent since 0.57 (VfxInstance.scaleFor). */
    static float size(int id, float power, float dur, float len) {
        int g = id / 3; boolean large = g == CHAIN || g == MERCURY || g == CRYSTAL; if (power <= 0) power = 1;
        return switch (id % 3) {
            case CAST -> Math.max(0.3f, Math.min(Math.min(3, power * (large ? 1.5f : 1)), 0.3f * len + 0.5f));
            case ZONE -> Math.max(0.7f, Math.min(14, power * (g == MERCURY ? 1.5f : 1)));     // the true radius: mercury is sent as two thirds of it
            default -> stays(id, dur) ? power * (g == CRYSTAL ? 0.6f : 1) : Math.max(0.25f, Math.min(3.5f, power * (large ? 2 : 1)));
        };
    }

    static void draw(MagicMesh m, int id, float t, float dur, float len, float size, int kind) {
        FlowTrio f = ALL[id / 3]; int part = id % 3;
        if (part == ZONE) { f.zone(m, t, dur, size); return; }
        if (id == CRYSTAL * 3 + BURST && stays(id, dur)) { ((CrystalFlow) f).armour(m, t, dur, size); return; }
        if (stays(id, dur)) {
            float full = part == CAST ? 16 : 26, hold = full * (part == CAST ? (id / 3 == CHAIN ? 0.80f : 0.64f) : id / 3 == CHAIN ? 0.78f : 0.46f), end = full - (dur - t);
            t = Math.max(Math.min(t, hold), end); dur = full;
        }
        if (part == CAST) f.cast(m, t, dur, len, size, kind); else f.burst(m, t, dur, size);
    }
}

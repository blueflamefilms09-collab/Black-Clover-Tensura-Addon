package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** The named spells of mixed grimoires as flowing magic. The middle of the area lies at 0,0,0, the ground at y 0. Ticks; the server hurts at 8, 20 and 32. */
public final class FlowSpells {
    private FlowSpells() {}
    public static void draw(String spell, MagicMesh m, float t) {
        switch (spell) { case "starfall" -> BurningStarfall.draw(m, t); case "garden" -> WatchingGarden.draw(m, t); case "front" -> HeavyFront.draw(m, t); case "stasis" -> TimeFlow.stasis(m, t, 70, 1.42f); case "clock" -> TimeFlow.clock(m, t, 80, 12, 12); case "rewind" -> TimeFlow.rewind(m, t, 40, 1.6f); case "accel" -> TimeFlow.accel(m, t, 40, false); case "accelarm" -> TimeFlow.accel(m, t, 40, true);
            case "chains" -> SealFlow.chains(m, t, 80, 1f); case "trinity" -> SealFlow.trinity(m, t, 40, 1.13f);
            default -> throw new IllegalArgumentException(spell); }
    }
}

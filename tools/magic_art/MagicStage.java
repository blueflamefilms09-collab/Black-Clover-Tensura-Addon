package com.newuniverse.nusmp.vfx.client.flow;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
/** Lets the film tool reach a draft. */
public class MagicStage {
    final MagicArt art; MagicStage(MagicArt a) { art = a; }
    public static MagicStage of(String c) throws Exception { var k = Class.forName("com.newuniverse.nusmp.vfx.client.flow." + c).getDeclaredConstructor(); k.setAccessible(true); return new MagicStage((MagicArt) k.newInstance()); }
    public String[] pages() { return art.pages(); }
    public boolean draw(MagicMesh m, String page, String part, float t, float dur, float size, float len, int tint) {
        int s = java.util.Arrays.asList(art.pages()).indexOf(page); if (s < 0) throw new IllegalArgumentException("no page " + page);
        art.tint = tint; FlowSoft.floor = part.equals("zone") ? 0 : FlowSoft.AIR;
        return switch (part) { case "cast" -> art.cast(m, s, t, dur, len, size); case "zone" -> art.zone(m, s, t, dur, size); default -> art.burst(m, s, t, dur, size); };
    }
}

package com.newuniverse.nusmp.multiverse.sections;

import java.util.List;

/**
 * Why (6.30.0, owner: "sections for each anime I have introduced ... go to the witch's forest to locate the portal"): the pure layout and rules of the anime
 * sections in the Sanctuary dimension. A section is a circle of the Sanctuary's open land, built the first time a player comes near (see {@link SectionService}).
 * No Minecraft types here, so SectionRulesTest checks every rule without a game.
 *
 * <p>shortcut: the section list is Java constants, not JSON; move it to data/anime_multiverse/multiverse/sections/*.json when the third franchise is added.
 */
public final class SectionRules {
    private SectionRules() {}

    /** {@code realm}: the realm id the hidden door leads to (a RealmRules.Realm id); {@code moonGated}: the door only opens on a full-moon night. */
    public record Section(String id, String franchise, String title, int cx, int cz, int radius, String realm, boolean moonGated, boolean town) {}

    /** Both Black Clover sections lie 420 blocks from the plaza on the z axis; the Holy Spire (x+176) and the Abyssal Chasm (x-176) are far from them. */
    public static final List<Section> ALL = List.of(
            new Section("witches_woods", "black_clover", "The Witches' Woods", 0, -420, 56, "witches_forest", false, false),
            new Section("seabed_shore", "black_clover", "The Seabed Shore", 0, 420, 56, "sea_temple", true, false),
            new Section("clover_town", "black_clover", "Clover Town", 420, 0, 72, "", false, true),
            new Section("hage_village", "black_clover", "Hage Village", -420, 0, 48, "", false, true));

    /** How far from a section's edge a player wakes its build. */
    public static final int WAKE = 48;
    /** The hidden door answers within this many blocks (horizontal). */
    public static final double DOOR_REACH_WOODS = 1.3, DOOR_REACH_SEA = 2.5;
    public static final int ENTER_COOLDOWN = 100;

    public static boolean inside(Section s, double x, double z, double extra) {
        double dx = x - s.cx(), dz = z - s.cz(), r = s.radius() + extra;
        return dx * dx + dz * dz <= r * r;
    }

    /** The section whose circle (plus {@code extra}) holds the point, or null. */
    public static Section nearest(double x, double z, double extra) {
        for (Section s : ALL) if (inside(s, x, z, extra)) return s;
        return null;
    }

    public static Section byId(String id) {
        for (Section s : ALL) if (s.id().equals(id)) return s;
        return null;
    }

    private static int hash(int a, int b, int c) {
        int h = a * 374761393 + b * 668265263 + c * 2147483647;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }

    /** Where the hidden door of a section is (x, z): half way out, in a direction that depends on the section's id. */
    public static int[] door(Section s) {
        if (s.moonGated() || s.town()) return new int[]{s.cx(), s.cz()};                       // the sea door is the middle of the lake
        double a = (hash(s.id().hashCode(), 7, 3) & 0xFFFF) / 65536.0 * Math.PI * 2;
        double d = s.radius() * 0.5;
        return new int[]{s.cx() + (int) Math.round(Math.cos(a) * d), s.cz() + (int) Math.round(Math.sin(a) * d)};
    }

    /** A tree stands here: about one column in 22 of the woods, never near the middle or the door. */
    public static boolean tree(Section s, int x, int z) {
        if (s.moonGated() || s.town() || !inside(s, x, z, -3)) return false;
        int[] d = door(s);
        if (dist2(x, z, d[0], d[1]) <= 36 || dist2(x, z, s.cx(), s.cz()) <= 36) return false;
        return Math.floorMod(hash(x, z, 91), 22) == 0;
    }

    public static int treeHeight(int x, int z) { return 6 + Math.floorMod(hash(x, z, 5), 4); }

    /** Moss on the ground: one column in five of the woods. */
    public static boolean moss(int x, int z) { return Math.floorMod(hash(x, z, 17), 5) == 0; }

    /** The lake of the sea section: columns within 0.6 of the radius. */
    public static boolean lake(Section s, int x, int z) {
        return s.moonGated() && inside(s, x, z, -s.radius() * 0.4);
    }

    /** A full-moon night on the Overworld clock: the 8-day moon cycle at its full day, between dusk and dawn. */
    public static boolean fullMoon(long dayTime) {
        long day = Math.floorDiv(dayTime, 24000L), t = Math.floorMod(dayTime, 24000L);
        return Math.floorMod(day, 8L) == 0 && t >= 13000L && t <= 23000L;
    }

    public static boolean doorOpens(Section s, long overworldDayTime, boolean creative) {
        return !s.moonGated() || creative || fullMoon(overworldDayTime);
    }

    /** The horizontal reach of a section's hidden door. */
    public static double reach(Section s) { return s.moonGated() ? DOOR_REACH_SEA : DOOR_REACH_WOODS; }

    public static boolean atDoor(Section s, double x, double z) {
        int[] d = door(s);
        double dx = x - (d[0] + 0.5), dz = z - (d[1] + 0.5), r = reach(s);
        return dx * dx + dz * dz <= r * r;
    }

    public static boolean cooledDown(long now, long last) { return now - last >= ENTER_COOLDOWN; }

    private static double dist2(int x, int z, int ox, int oz) { double dx = x - ox, dz = z - oz; return dx * dx + dz * dz; }
}

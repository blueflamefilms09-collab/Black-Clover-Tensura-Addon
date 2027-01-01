package com.newuniverse.nusmp.guide;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (5.38.0): players said they played 24 hours and had no idea how to progress. This is the one place that turns "where the player is" (soul EP, grimoire, dungeon, realms) into a short ordered list of
 * what to do next. Pure (no Minecraft types), so it is unit tested; the command and the login hint only read the player's state and print this.
 */
public final class PathGuide {
    private PathGuide() {}

    /** The EP a grimoire calls a soul at (multiverse.minEp default). */
    public static final double GRIMOIRE_EP = 20_000;

    /** One step: done or not, a title and one plain line saying how. */
    public record Step(boolean done, String title, String how) {}

    /** The whole road, in order, for a player with these facts. witchesEp / seaEp are the realm gates (0 = no gate). */
    public static List<Step> steps(double ep, boolean hasGrimoire, boolean enteredDungeon, double witchesEp, double seaEp) {
        List<Step> s = new ArrayList<>();
        s.add(new Step(ep >= 1_000, "Grow your soul (EP)",
                "Everything is gated by EP, your Tensura energy. Hunt, evolve and use your skills to raise it; the Multiverse menu (F7) Status tab shows it."));
        s.add(new Step(enteredDungeon, "Find the Gateway and enter the Mega-Dungeon",
                "Find a Labyrinth Gateway in the Overworld and step through. Not sure where? Type /multiverse path gateway: it tells you which way and about how far. Floor 0 is the Sanctuary Hub: talk to the people there, they explain the dungeon and sell things."));
        s.add(new Step(hasGrimoire, "Get your grimoire",
                "A grimoire calls a soul of " + (long) GRIMOIRE_EP + " EP or more. Then a letter finds you: walk to the Grimoire Tower (/multiverse path tower tells you the way), go in, and the Tower Wizard calls you."));
        s.add(new Step(ep >= 100_000 && enteredDungeon, "Delve: go down the floors",
                "Each floor boss drops a floor-themed keepsake and rare loot; deeper floors are harder and pay better. Vaults hold relics behind two seals."));
        if (witchesEp > 0) s.add(new Step(ep >= witchesEp, "Witches' Forest (" + (long) witchesEp + " EP)",
                "A realm reached through a gate sigil or a tear in the world. The Witch Queen's boss drops the Magic Room Key (a private room)."));
        if (seaEp > 0) s.add(new Step(ep >= seaEp, "Hidden Sea Temple (" + (long) seaEp + " EP)",
                "The deepest realm reached by a gate sigil. Its boss drops the Tide Gate Sigil."));
        return s;
    }

    /** 5.42.0: the questline and the long goals, always shown under the road (static text, no new facts to sync). */
    public static List<String> beyond() {
        return List.of(
                "Quests: open FTB Quests (default key J). Arcs 1 to 13 follow the anime in order; each arc's boss is a quest, and a boss you killed ticks it by itself.",
                "Ranks: your Magic Knight rank grows with stars from bosses and quests. Grand Magic Knight plus 100 net stars lets you /multiverse wizardking claim.",
                "Wishes: gather the seven Dragon Balls for Shenron. A server can switch the rank wish off with the game rule animeMultiverseDragonBallRankWish.",
                "Stuck? Ask Genos at the Hub, press F7 and read the Wiki (START HERE), or run /multiverse path again: it always names the next step.");
    }

    /** The first step not done, or null when every step is done. */
    public static Step next(List<Step> steps) {
        for (Step st : steps) if (!st.done()) return st;
        return null;
    }

    /** 7.19.0: the eight compass words, from an offset (x east, z south, as in Minecraft). */
    public static String compass(int dx, int dz) {
        double deg = Math.toDegrees(Math.atan2(dx, -dz));   // 0 = north, 90 = east
        if (deg < 0) deg += 360;
        String[] names = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};
        return names[(int) Math.floor((deg + 22.5) / 45) % 8];
    }

    /** 7.19.0: a distance a player can use without exact coordinates: rounded to 50 blocks (below 50: "less than 50"). */
    public static String roughDistance(double blocks) {
        if (blocks < 50) return "less than 50";
        return "about " + (Math.round(blocks / 50.0) * 50);
    }

    /** 7.26.0: the way to the great Grimoire Tower at this offset from the player. At its foot there is nothing left to tell. */
    public static String towerHint(int dx, int dz) {
        double d = Math.sqrt((double) dx * dx + (double) dz * dz);
        return d < 100 ? "You are at the Grimoire Tower. Walk in through the gate." : "The Grimoire Tower is " + roughDistance(d) + " blocks to the " + compass(dx, dz) + ".";
    }

    /** The way to the coliseum of the entrance exam. */
    public static String coliseumHint(int dx, int dz) {
        double d = Math.sqrt((double) dx * dx + (double) dz * dz);
        return d < 110 ? "You are at the coliseum. The gate is in the south: walk in to take the exam." : "The coliseum is " + roughDistance(d) + " blocks to the " + compass(dx, dz) + ".";
    }

    /** The one-line pointer to a Gateway at this offset from the player. */
    public static String gatewayHint(int dx, int dz) {
        return "The nearest Gateway is " + roughDistance(Math.sqrt((double) dx * dx + (double) dz * dz)) + " blocks to the " + compass(dx, dz) + ".";
    }
}

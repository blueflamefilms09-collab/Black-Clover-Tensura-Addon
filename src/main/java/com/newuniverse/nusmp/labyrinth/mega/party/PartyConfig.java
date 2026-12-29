package com.newuniverse.nusmp.labyrinth.mega.party;

import com.newuniverse.nusmp.labyrinth.mega.MegaGrid;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: server config of the dungeon parties (1.58.0), {@code world/serverconfig/anime_multiverse/labyrinth-mega-party-server.toml}, section {@code [party]}. Its own file (the pattern of
 * {@code DndConfig}, {@code HubConfig} and {@code MegaConfig}) so no two builders edit one spec and a server owner who wants the dungeon as it was before parties flips one
 * word: {@code mode = "shared"}. Every value is a plain {@code define} / {@code defineInRange} (never {@code defineInList}: a list-validated value throws while the server is
 * still loading, so the mode is a string that {@link PartyPolicy.Mode#parse} reads leniently) and every reader goes through {@link #get}, which answers the default while the
 * spec is not loaded yet (a chunk or a self-test can ask before the server config is read).
 */
public final class PartyConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<String> MODE;
    public static final ModConfigSpec.IntValue MAX_PARTIES;
    public static final ModConfigSpec.BooleanValue USE_FTB_TEAMS, GUARD, OPS_BYPASS, TEAM_INHERITS_LANE, LEADER_LEVEL, SHARE_LOOT;
    public static final ModConfigSpec.IntValue SHARE_RADIUS, LANE_IDLE_HOURS, FLOORS;
    public static final ModConfigSpec.BooleanValue ONE_DUNGEON;
    public static final ModConfigSpec.ConfigValue<String> LANE_CLEANUP;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("party");
        ONE_DUNGEON = b.comment("7.50.0: true (default) = ONE dungeon for the whole server. Everybody walks the same floors, so the world folder stops growing with every new player. A floor nobody has stood on for",
                        "a while (game rule animeMultiverseFloorRenewMinutes, 30) is fresh again (rooms, chests, puzzles, stairs goals, boss, vault); a floor's relic, its boss item and its Metal Vessel go to each player once. It wins over \"mode\" below.",
                        "false = the \"mode\" below decides: a private copy of the floors for every team and every solo player, as before.")
                .define("oneDungeon", true);
        FLOORS = b.comment("7.50.0: with oneDungeon, the most floors each of the two roads gets (a floor is about 0.5 MB in the world folder, so 200 floors on both roads are about 200 MB, for any number of players).")
                .defineInRange("oneDungeonFloors", 200, 10, 5000);
        MODE = b.comment("\"party\" (default): the Mega-Dungeon is instanced. Every party (an FTB Team, or a single player without one) gets its own Holy and Abyssal chain of floors on its own lane,",
                        "and only that party ever stands in it; the Hub stays one shared town. \"shared\": everybody is party 0 and walks the same floors, the way the dungeon worked before 1.58.0.",
                        "Parties are only separated in the floor model (floors.perSector = 1); with the old ten-floor sectors the dungeon stays shared whatever this says.")
                .define("mode", "party");
        MAX_PARTIES = b.comment("The most parties the dungeon gives lanes to (a lane is 4096 blocks from the next; with the default 64 the farthest lane is at z = 558 048 and the nearest at z = -258 048,",
                        "far inside the vanilla world border; 256 is the most the lane maths knows). A party that finds the book full is told so and cannot enter until an admin raises this or frees a lane.")
                .defineInRange("maxParties", 64, 1, 256);
        USE_FTB_TEAMS = b.comment("Teammates share a party: the FTB Team of a player is their party (through the same soft bridge the squads use; the mod works without FTB Teams installed).",
                        "false (or no FTB Teams): every player is a party of one.")
                .define("useFtbTeams", true);
        GUARD = b.comment("A player whose party is not the party of the floor they stand in is sent out of the dungeon (to the Hub) within a second. The backstop for teleports and bugs, like the Directional Lock's hard guard.")
                .define("guard", true);
        OPS_BYPASS = b.comment("Operators (permission level 2) and spectators are never sent out of a floor of another party, so an admin can look at any party's floors.")
                .define("opsBypass", true);
        TEAM_INHERITS_LANE = b.comment("A new team takes over the lane of one of its members who explored alone before (the owner first), so founding a party does not leave the floors of the founder behind.",
                        "false: a new team always starts on a fresh lane.")
                .define("teamInheritsLane", true);
        LEADER_LEVEL = b.comment("5.0.0: a party member who goes through a gate (and does not sneak) arrives at the Landing the FTB team's LEADER (the team owner) would arrive at, so the whole party starts on the leader's",
                        "floor, deeper or shallower than the member's own record. The leader's own record is read while the leader is online; without an online leader the member's own record is used.",
                        "false = every player arrives at their own deepest Landing, as before 5.0.0.")
                .define("leaderLevel", true);
        SHARE_LOOT = b.comment("5.0.0: what a monster of the dungeon drops when a player of an FTB team kills it is split EVENLY between the team members who are alive, in the same dimension and near the kill",
                        "(every stack is divided as equally as it can be and the remainders rotate, so over many kills everybody gets the same). Each member gets a chat line with the split.",
                        "false = the loot falls where the monster died, as before 5.0.0. A player without a team (or alone near the kill) is not affected.")
                .define("shareLoot", true);
        SHARE_RADIUS = b.comment("Blocks round the kill within which a team member takes part in the loot split (5.0.0).").defineInRange("shareRadius", 48, 8, 128);
        LANE_CLEANUP = b.comment("5.2.0: what happens to the lane of a party that has not been in the dungeon for laneIdleHours (party 0, the shared lane, is never touched).",
                        "\"OFF\" (default): nothing, lanes are kept for ever as before. \"ARCHIVE\": the party is taken out of the book, its floors are forgotten and its region, entities and poi files are MOVED to",
                        "<world>/dungeon_archive/lane-<n>/ at the next server start, before the dungeon dimension loads. \"DELETE\": the same, but the files are deleted (frees the disk). The lane number stays reserved until the files are gone.",
                        "The player keeps their deepest-Landing record; their floors are built again from the first Landing as they walk.")
                .define("laneCleanup", "OFF");
        LANE_IDLE_HOURS = b.comment("5.2.0: hours of server running time without anyone of the party in the dungeon before laneCleanup takes the lane (168 = a week of uptime; a stopped server does not count).")
                .defineInRange("laneIdleHours", 168, 1, 8760);
        b.pop();
        SPEC = b.build();
    }

    private PartyConfig() {}

    /** The value, or its default while the config is not loaded yet. */
    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** The configured mode ({@code party} unless the file says {@code shared}). */
    public static PartyPolicy.Mode mode() { return get(ONE_DUNGEON) ? PartyPolicy.Mode.SHARED : PartyPolicy.Mode.parse(get(MODE)); }

    public static LaneReclaim.Mode laneCleanup() { return LaneReclaim.Mode.parse(get(LANE_CLEANUP)); }

    /** The most parties, kept inside the range the lane maths knows. */
    public static int maxParties() { return Math.max(1, Math.min(MegaGrid.MAX_PARTIES, get(MAX_PARTIES))); }
}

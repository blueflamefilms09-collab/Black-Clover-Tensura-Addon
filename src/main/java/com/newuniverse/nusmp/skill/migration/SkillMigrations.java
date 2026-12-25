package com.newuniverse.nusmp.skill.migration;

import java.util.List;
import java.util.Optional;

/**
 * Why (owner, 7.x): whenever a skill is removed, replaced or moved in a new version, a player who still holds the old one is told in chat, once, what happened and where it went, with a click that shows how it is set up now.
 * This is the pure table (no game classes): add one entry here for every future removal or move. The old skill id is the registry path in {@code anime_multiverse}. The notice itself is built by {@link SkillMigrationNotice}.
 */
public final class SkillMigrations {
    private SkillMigrations() {}

    /** One moved skill: its old id and name, where it lives now, how to get it back, and the command the chat click runs. */
    public record Entry(String oldId, String oldName, String newPlace, String how, String command) {}

    private static final List<Entry> ALL = List.of(
            new Entry("shishou", "Shishou, the Teacher (Ultimate)", "the Shinso System (Unique) and the Shishou sword itself",
                    "Hold or claim the Shishou sword again to get the Shinso System. The sword's abilities (except Telekinesis) are now unlocked with Evolution points in the System screen; the Magic, Akashic and Borrowed abilities then appear on the sword and on the skill wheel. The old Ultimate no longer takes a skill slot.",
                    "/multiverse shishou skills"));

    public static List<Entry> all() { return ALL; }

    public static Optional<Entry> byOldId(String oldId) { return ALL.stream().filter(e -> e.oldId().equals(oldId)).findFirst(); }

    /** The one-line chat text of a notice (the hover text is {@link Entry#how()}). */
    public static String line(Entry e) {
        return "You have downloaded the newest version of Anime Multiverse. You had " + e.oldName() + " from an old version; it was moved into " + e.newPlace() + ". Click to see how it is set up now.";
    }
}

package com.newuniverse.nusmp.migrate;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 7.50.0: the mod's first id, "nusmp", is gone from everything a player or admin sees (game rules, settings files, commands). This class carries what a server already has over to the new
 * names once: {@code config/nusmp/nusmp-x-server.toml} becomes {@code config/anime_multiverse/x-server.toml} (the same in a world's {@code serverconfig} and in {@code defaultconfigs}), and an
 * old game rule in a saved world is read under its new name. A file that already exists under the new name is never overwritten. Pure files and strings, tested.
 */
public final class OldNames {
    private OldNames() {}

    public static final String OLD = "nusmp", NEW = "anime_multiverse", RULE = "animeMultiverse";

    /** "animeMultiverseNewOrder" -> "nusmpNewOrder"; the one rule that never had the prefix keeps its own old name; null for a rule of somebody else. */
    public static String oldRule(String now) {
        if (now == null || !now.startsWith(RULE)) return null;
        return now.equals(RULE + "DevilSeverOnKill") ? "devilSeverOnKill" : OLD + now.substring(RULE.length());
    }

    /** "nusmp-damage-server.toml" -> "damage-server.toml". */
    static String fileName(String old) { return old.startsWith(OLD + "-") ? old.substring(OLD.length() + 1) : old; }

    /** Everything of a game folder: its config folders and every world in it (or in its saves folder). Returns what could not be moved. */
    public static List<String> run(Path game, Path config) {
        List<String> failed = new ArrayList<>();
        List<Path> settings = new ArrayList<>(List.of(config, game.resolve("defaultconfigs")));
        for (Path worlds : new Path[]{game, game.resolve("saves")}) {
            for (Path world : children(worlds, failed)) {
                if (!Files.isRegularFile(world.resolve("level.dat"))) continue;
                settings.add(world.resolve("serverconfig"));
                moveAll(world.resolve(OLD), world.resolve(NEW), failed);        // the balance log
            }
        }
        for (Path dir : settings) {
            for (Path f : children(dir, failed)) {                                // before 5.21.0 the files lay loose in the config folder
                String n = f.getFileName().toString();
                if (n.startsWith(OLD + "-") && n.endsWith(".toml")) move(f, dir.resolve(NEW).resolve(fileName(n)), failed);
            }
            moveAll(dir.resolve(OLD), dir.resolve(NEW), failed);
        }
        return failed;
    }

    private static void moveAll(Path from, Path to, List<String> failed) {
        if (!Files.isDirectory(from)) return;
        for (Path f : children(from, failed)) move(f, to.resolve(fileName(f.getFileName().toString())), failed);
        try {
            if (children(from, failed).isEmpty()) Files.delete(from);
        } catch (IOException e) { failed.add(from + ": " + e); }
    }

    private static void move(Path from, Path to, List<String> failed) {
        try {
            if (Files.exists(to)) return;
            Files.createDirectories(to.getParent());
            Files.move(from, to);
            if (!to.toString().endsWith(".toml")) return;
            String text = Files.readString(to), now = text.replace(OLD + "/" + OLD + "-", NEW + "/").replace("config/" + OLD, "config/" + NEW);   // a folder written in a setting moved too
            if (!now.equals(text)) Files.writeString(to, now);
        } catch (IOException e) { failed.add(from + ": " + e); }
    }

    private static List<Path> children(Path dir, List<String> failed) {
        List<Path> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        try (DirectoryStream<Path> st = Files.newDirectoryStream(dir)) {
            for (Path p : st) out.add(p);
        } catch (IOException e) { failed.add(dir + ": " + e); }
        return out;
    }
}

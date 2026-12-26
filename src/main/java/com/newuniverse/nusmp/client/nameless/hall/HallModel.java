package com.newuniverse.nusmp.client.nameless.hall;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the Veldanava hall shows, as the server sent it. No game class, so the preview and the test use it too. */
final class HallModel {
    /** One stand. {@code index}: its place in NamelessLoot.POOL; {@code great}: the extra one for a great fight. */
    record Skill(int index, String name, String text, String icon, boolean great) { }

    /** Every fixed text; its key is anime_multiverse.veldanava.(name in small letters). */
    enum Word {
        TITLE("Veldanava"), DIFFICULTY("Your difficulty"), CHOOSE("Choose 1 skill"), MORE("%s choices left"), GREAT("Great fight!"), TAKE("Take it"), YOURS("%s is yours"), ASK("Look at the skills, then choose one."), LATER("Esc: choose later"), REFUSED("You cannot hold this skill yet. You need more magicules."),
        NORMAL("Normal"), TRIAL("Trial"), PURGATORY("Purgatory"), ABYSS("Abyss"), HELL("Hell");
        final String english;
        Word(String english) { this.english = english; }
        String key() { return "anime_multiverse.veldanava." + name().toLowerCase(Locale.ROOT); }
    }
    static final Word[] STEP = {Word.NORMAL, Word.TRIAL, Word.PURGATORY, Word.ABYSS, Word.HELL};
    final Map<Word, String> words = new EnumMap<>(Word.class);
    String say(Word w, Object... args) { String s = words.getOrDefault(w, w.english); return args.length == 0 ? s : String.format(Locale.ROOT, s, args); }

    List<Skill> skills = List.of();
    int step, picks = 1, pick = -1;
    /** The server could not give the chosen skill (Tensura asks magicules for learning): the hall says so until another one is chosen. */
    boolean refused;
    /** Music and sounds of the hall: 0 off, 1 quiet, 2 on. */
    int music = 2, sounds = 2;
    Skill chosen() { return pick >= 0 && pick < skills.size() ? skills.get(pick) : null; }
}

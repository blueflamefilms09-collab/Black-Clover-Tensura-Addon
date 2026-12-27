package com.newuniverse.nusmp.client.nameless.hall;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the Veldanava hall shows, as the server sent it. No game class, so the preview and the test use it too. */
final class HallModel {
    /** One stand. {@code item}: the real item, drawn instead of the icon; {@code side}: what the left corner says about it (the road of a relic, the kingdom of a grimoire). {@code index}: its place in NamelessLoot.POOL; {@code great}: the extra one for a great fight. */
    record Skill(int index, String name, String text, String icon, boolean great, Object item, String side) {
        Skill(int index, String name, String text, String icon, boolean great) { this(index, name, text, icon, great, null, null); }
    }
    /** Who waits in the hall (the numbers of hall.HallRules): the dragon, or a guest with the parts guests.bin holds under this name. */
    static final String[] HOST = {null, "miren", "asta", "noelle"};
    static final int SKILLS = 0, GRIMOIRES = 1, RELICS = 2;
    int host, kind;
    String guest() { return host > 0 && host < HOST.length ? HOST[host] : null; }

    /** Every fixed text; its key is anime_multiverse.veldanava.(name in small letters). */
    enum Word {
        TITLE("Veldanava"), DIFFICULTY("Your difficulty"), CHOOSE("Choose 1 skill"), MORE("%s choices left"), GREAT("Great fight!"), TAKE("Take it"), YOURS("%s is yours"), ASK("Look at the skills, then choose one."), LATER("Esc: choose later"), REFUSED("You cannot hold this skill yet. You need more magicules."),
        CHOOSE_GRIMOIRE("Choose 1 grimoire"), CHOOSE_RELIC("Choose 1 relic"), ASK_GRIMOIRE("Look at the grimoires, then choose one."), ASK_RELIC("Look at the relics, then choose one. Your team takes only one."), NO_GRIMOIRE("This grimoire does not answer you. Choose another one."), NO_RELIC("You cannot take this relic now."), KINGDOM("Its kingdom"), ROAD("The next ten floors"),
        NORMAL("Normal"), TRIAL("Trial"), PURGATORY("Extra"), ABYSS("Abyss"), HELL("Hell / Heaven");
        final String english;
        Word(String english) { this.english = english; }
        String key() { return "anime_multiverse.veldanava." + name().toLowerCase(Locale.ROOT); }
    }
    private Word of(Word skill, Word grimoire, Word relic) { return kind == GRIMOIRES ? grimoire : kind == RELICS ? relic : skill; }
    Word choose() { return of(Word.CHOOSE, Word.CHOOSE_GRIMOIRE, Word.CHOOSE_RELIC); }
    Word ask() { return of(Word.ASK, Word.ASK_GRIMOIRE, Word.ASK_RELIC); }
    Word no() { return of(Word.REFUSED, Word.NO_GRIMOIRE, Word.NO_RELIC); }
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

package com.newuniverse.nusmp.client.nameless.hall;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the Veldanava hall shows, as the server sent it. No game class, so the preview and the test use it too. */
final class HallModel {
    /** One stand. {@code item}: the real item, drawn instead of the icon; {@code side}: what the left corner says about it (the road of a relic, the kingdom of a grimoire). {@code index}: its place in NamelessLoot.POOL; {@code great}: the extra one for a great fight. */
    record Skill(int index, String name, String text, String icon, boolean great, Object item, String side, Word why) {
        Skill(int index, String name, String text, String icon, boolean great, Object item, String side) { this(index, name, text, icon, great, item, side, null); }
        Skill(int index, String name, String text, String icon, boolean great) { this(index, name, text, icon, great, null, null); }
    }
    /** Who waits in the hall (the numbers of hall.HallRules): the dragon, or a guest with the parts guests.bin holds under this name. */
    static final String[] HOST = {null, "miren", "asta", "noelle"};
    static final int SKILLS = 0, GRIMOIRES = 1, RELICS = 2, PATHS = 3, MODES = 4;
    int host, kind;
    String guest() { return host > 0 && host < HOST.length ? HOST[host] : null; }

    /** Every fixed text; its key is anime_multiverse.veldanava.(name in small letters). */
    enum Word {
        TITLE("Veldanava"), DIFFICULTY("Your difficulty"), CHOOSE("Choose 1 skill"), MORE("%s choices left"), GREAT("Great fight!"), TAKE("Take it"), YOURS("%s is yours"), ASK("Look at the skills, then choose one."), LATER("Esc: choose later"), REFUSED("You cannot hold this skill yet. You need more magicules."),
        CHOOSE_GRIMOIRE("Choose 1 grimoire"), CHOOSE_RELIC("Choose 1 relic"), ASK_GRIMOIRE("Look at the grimoires, then choose one."), ASK_RELIC("Look at the relics, then choose one. Your team takes only one."), NO_GRIMOIRE("This grimoire does not answer you. Choose another one."), NO_RELIC("You cannot take this relic now."), KINGDOM("Its kingdom"), ROAD("The next ten floors"),
        CHOOSE_PATH("Add a modification"), ASK_PATH("Would you like to add a modification up to the next boss?"), NO_PATH("You must stand on the stairs to choose."), TAKE_PATH("Go down"), LATER_PATH("Esc: stay on this floor"), YOURS_PATH("You take the %s"),
        PRICE("The price"), PRICE_UNTIL("Price until floor %s"), NONE("None"), PATH_SAFE("Safe Path"), PATH_HARD("Hard Path"), PATH_CURSED("Cursed Path"),
        ABOUT_SAFE("The floors as they always were."), ABOUT_HARD("Luck, strength and armour. An elite in every squad."), ABOUT_CURSED("Twice the gifts and treasure chests, but a curse."),
        PRICE_HARD("%s %% weaker healing"), PRICE_WOUNDS("Wounds stay open"), PRICE_DRAINED("Half the magicules"), PRICE_WATCHED("Seen from far away"),
        CHOOSE_MODE("Choose your difficulty"), ASK_MODE("How hard shall this world be for you?"), NO_MODE("This difficulty is not open to you now."), TAKE_MODE("Begin"), LATER_MODE("Esc: decide later"), YOURS_MODE("You are on %s now"), DROPS("Extra drops"),
        MODE_EXTRA("Extra"), MODE_HELL("Hell"), MODE_HEAVEN("Heaven"), ABOUT_NORMAL("The world as it always was."), ABOUT_EXTRA("Foes hit harder, and drop more."), ABOUT_HELL("Foes hit more than twice as hard. Power without end."), ABOUT_HEAVEN("You grow fast, but a death costs half your bar."),
        WHY_HERE("You are here."), WHY_SEAL("Closed: beat a boss with at least half your EP first."), WHY_STEP("Closed: only one step at a time."), WHY_WAIT("Closed: you can step down only once a day."), WHY_SKILL("Closed: a skill you hold is too strong for it."), WHY_TOP("Closed: this server does not allow it."),
        NORMAL("Normal"), TRIAL("Trial"), PURGATORY("Extra"), ABYSS("Abyss"), HELL("Hell / Heaven");
        final String english;
        Word(String english) { this.english = english; }
        String key() { return "anime_multiverse.veldanava." + name().toLowerCase(Locale.ROOT); }
    }
    private Word of(Word skill, Word grimoire, Word relic) { return kind == GRIMOIRES ? grimoire : kind == RELICS ? relic : skill; }
    private Word or(Word path, Word mode, Word other) { return kind == PATHS ? path : kind == MODES ? mode : other; }
    Word choose() { return or(Word.CHOOSE_PATH, Word.CHOOSE_MODE, of(Word.CHOOSE, Word.CHOOSE_GRIMOIRE, Word.CHOOSE_RELIC)); }
    Word ask() { return or(Word.ASK_PATH, Word.ASK_MODE, of(Word.ASK, Word.ASK_GRIMOIRE, Word.ASK_RELIC)); }
    Word no() { return or(Word.NO_PATH, Word.NO_MODE, of(Word.REFUSED, Word.NO_GRIMOIRE, Word.NO_RELIC)); }
    Word taking() { return or(Word.TAKE_PATH, Word.TAKE_MODE, Word.TAKE); }
    Word later() { return or(Word.LATER_PATH, Word.LATER_MODE, Word.LATER); }
    Word yours() { return or(Word.YOURS_PATH, Word.YOURS_MODE, Word.YOURS); }
    /** The small line over the left corner of this stand. */
    String corner(Skill s) { return kind == PATHS ? s.index() == 0 ? say(Word.PRICE) : say(Word.PRICE_UNTIL, until) : say(kind == MODES ? Word.DROPS : kind == RELICS ? Word.ROAD : Word.KINGDOM); }
    /** The boss floor a path's price lasts to. */
    String until = "";
    /** A chosen stand that is open: the only one that can be taken. */
    Skill open() { Skill s = chosen(); return s == null || s.why() != null ? null : s; }
    private static final Word[] PATH = {Word.PATH_SAFE, Word.ABOUT_SAFE, Word.PATH_HARD, Word.ABOUT_HARD, Word.PATH_CURSED, Word.ABOUT_CURSED}, MODE = {Word.NORMAL, Word.ABOUT_NORMAL, Word.MODE_EXTRA, Word.ABOUT_EXTRA, Word.MODE_HELL, Word.ABOUT_HELL, Word.MODE_HEAVEN, Word.ABOUT_HEAVEN};
    static final String[] PATH_ITEM = {"delvers_lantern", "demon_slayer_sword", "skull_mask_of_the_undead_king"}, MODE_ITEM = {"gale_feather", "prides_crown", "the_mad_kings_crown", "cardinal_halo_chakram"};
    /** Stand {@code i} of the paths or difficulties; {@code id}: name:detail as HallServer sends it. */
    Skill way(int i, String id, String side, Object item) {
        String d = id.substring(id.indexOf(':') + 1); Word[] w = kind == PATHS ? PATH : MODE; if (i * 2 + 1 >= w.length) return null;
        if (kind == PATHS) { until = side; return new Skill(i, say(w[i * 2]), say(w[i * 2 + 1]), "", false, item, i == 0 ? say(Word.NONE) : i == 1 ? say(Word.PRICE_HARD, d) : say(word("PRICE_" + d, Word.NONE))); }
        return new Skill(i, say(w[i * 2]), say(w[i * 2 + 1]), "", false, item, side.equals("0") ? say(Word.NONE) : "+" + side + " %", d.equals("open") ? null : word("WHY_" + d, Word.NO_MODE));
    }
    private static Word word(String name, Word none) { try { return Word.valueOf(name.toUpperCase(Locale.ROOT)); } catch (IllegalArgumentException e) { return none; } }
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

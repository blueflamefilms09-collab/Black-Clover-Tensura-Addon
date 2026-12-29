package com.newuniverse.nusmp.client.soulforge;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** What the Soul Forge screen shows, as the server sent it. No game class, so the preview and the test use it too. */
final class ForgeModel {
    /** One Unique Skill that has an Ultimate. {@code from}, {@code to}: their pictures; {@code offering}: the item itself; {@code needEp}: 0 = the soul is strong enough; {@code special}: Creator of Avatars still misses one of its own conditions. */
    record Row(String id, String from, String to, String fromName, String toName, int mastery, Object offering, String offeringName, int need, int have, long needEp, boolean special) { }

    /** Every fixed text; its key is anime_multiverse.soulforge.(name in small letters). */
    enum Word {
        TITLE("Soul Forge"), LIST("Your Unique Skills"), UNIQUE("Unique Skill"), ULTIMATE("Ultimate Skill"), READY("Ready"), CHANGED("Changed"), WAITS("Not all here yet"), MASTERY_AT("Mastery %s%%"),
        MASTERY("Mastery"), FULL("full"), TOO_LOW("not full"), SOUL("Your Soul"), CORE("Genesis Core"), OFFERING("offering"), USED("used"), FREE("free"), GIVE("Give %s hearts"), GIVE_FREE("Give your soul"), NO_CORE("no Genesis Core"), WEAK("too few hearts"),
        SAY_READY("This skill is ready to change"), SAY_MASTERY("Master this skill to 100% first"), SAY_MISSING("Something is still missing"), SAY_EP("Your soul needs %s EP"), SAY_AVATARS("Your Avatars are not ready yet"),
        SAY_CHANGED("The skill has changed"), SAY_NONE("None of your skills can change here yet"), FORGE("Forge the Ultimate"), NOT_YET("Not ready yet"), DONE("Done"),
        TIP_SOUL("A Genesis Core that carries a part of your own soul."), TIP_SOUL_HOW("Giving it costs %s hearts. They heal again."), TIP_CORE("Genesis Cores drop from the great beasts of the dungeons and can be crafted."),
        TIP_AVATARS("Needs every unlock of the Avatar Cloud, 2,000,000 maximum magicules and one avatar that has evolved twice."), TIP_NONE("A Unique Skill that has an Ultimate form appears here as soon as you own it.");
        final String english;
        Word(String english) { this.english = english; }
        String key() { return "anime_multiverse.soulforge." + name().toLowerCase(java.util.Locale.ROOT); }
    }
    final Map<Word, String> words = new EnumMap<>(Word.class);
    String say(Word w, Object... args) { String s = words.getOrDefault(w, w.english); return args.length == 0 ? s : String.format(java.util.Locale.ROOT, s, args); }

    List<Row> rows = List.of();
    int cores, empty, hearts = 5, pick, scroll;       // cores: with this player's soul; empty: without a soul
    Object core = "genesis_core";                      // the item itself, for its picture
    boolean free, strong = true;                      // free: creative; strong: enough health to give a part of the soul

    static final int SHOWN = 5;
    Row row() { return pick >= 0 && pick < rows.size() ? rows.get(pick) : null; }
    boolean mastered(Row r) { return r.mastery >= 100; }
    boolean soul() { return free || cores > 0; }
    boolean paid(Row r) { return free || r.have >= r.need; }
    boolean ready(Row r) { return r != null && mastered(r) && soul() && paid(r) && r.needEp == 0 && !r.special; }
    /** The soul can be given from the screen now. */
    boolean canGive() { return !free && cores == 0 && empty > 0 && strong; }
    String status(Row r) { return mastered(r) ? say(ready(r) ? Word.READY : Word.WAITS) : say(Word.MASTERY_AT, r.mastery); }
    String headline() {
        Row r = row();
        return r == null ? say(Word.SAY_NONE) : !mastered(r) ? say(Word.SAY_MASTERY) : r.special ? say(Word.SAY_AVATARS) : r.needEp > 0 ? say(Word.SAY_EP, String.format(java.util.Locale.ROOT, "%,d", r.needEp)) : say(ready(r) ? Word.SAY_READY : Word.SAY_MISSING);
    }
    /** Chooses a row and keeps it in sight. */
    void pick(int i) { pick = Math.max(0, Math.min(rows.size() - 1, i)); scroll(Math.max(pick - SHOWN + 1, Math.min(pick, scroll))); }
    void scroll(int to) { scroll = Math.max(0, Math.min(rows.size() - SHOWN, to)); }
    /** New numbers from the server: the chosen skill stays chosen. The first time, the first skill that is ready is chosen. */
    void rows(List<Row> l) {
        Row old = row(); boolean first = rows.isEmpty(); rows = List.copyOf(l); int at = first ? 0 : Math.min(pick, Math.max(0, l.size() - 1));
        for (int i = l.size() - 1; i >= 0; i--) if (first ? ready(l.get(i)) : old != null && old.id.equals(l.get(i).id)) at = i;
        pick = 0; pick(at);
    }
}

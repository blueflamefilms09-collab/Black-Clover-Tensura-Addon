package com.newuniverse.nusmp.labyrinth.mega.system;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: every word the System shows (the overlay's labels, the pop-up lines, the chat lines, the item tooltip, the command output) goes through a lang key
 * {@code message.anime_multiverse.mega.system.*}, so it can be translated; but the lead merges the lang file after the code, and a datapack quest may have no lang entry,
 * so every consumer also needs the English text to fall back on. Keeping the English in ONE pure map, next to the keys, means the server (chat, command), the
 * client (overlay, toasts) and the tooltip all read the same fallback, a test can pin that no key is empty, and the lang fragment the lead merges is written
 * from this very map (so the file and the code cannot drift). The sync payload never carries a translated string: it carries keys and numbers, and the
 * receiving side resolves them in ITS language. Pure.
 */
public final class SystemText {
    private SystemText() {}

    /** The prefix of every key of this module (the contract: {@code message.anime_multiverse.mega.<key>.*}). */
    public static final String PREFIX = "message.anime_multiverse.mega.system.";

    private static final Map<String, String> EN = new LinkedHashMap<>();

    private static String put(String shortKey, String english) {
        String full = PREFIX + shortKey;
        EN.put(full, english);
        return full;
    }

    // ---- overlay labels
    public static final String HEADER = put("ui.header", "[ DUNGEON ]");
    public static final String TAG = put("ui.tag", "[DUNGEON]");

    // ---- pop-up lines (the "[DUNGEON]" header is drawn by the overlay)
    public static final String TOAST_EXTRACTION_READY = put("toast.extraction_ready", "EXTRACTION READY");
    /** 1.94.0: a dimensional rift opened near the player / the vault of a hidden realm was opened (the pop-ups of the rifts, labyrinth/mega/rift). */
    public static final String TOAST_RIFT_NEAR = put("toast.rift_near", "A RIFT HAS OPENED NEARBY");
    public static final String TOAST_RIFT_CLEARED = put("toast.rift_cleared", "HIDDEN REALM CLEARED: THE VAULT IS OPEN");
    public static final String TOAST_EXTRACTED = put("toast.extracted", "SHADOW EXTRACTED: %1$s");
    public static final String TOAST_CORE_SPENT = put("toast.core_spent", "THE SHADOW CORE CRUMBLES");
    public static final String TOAST_MINION_LOST = put("toast.minion_lost", "A SHADOW HAS FALLEN: %1$s");
    public static final String TOAST_MINION_RELEASED = put("toast.minion_released", "THE OLDEST SHADOW IS RELEASED: %1$s");

    // ---- chat and action-bar lines
    public static final String MSG_CHARGES_LEFT = put("msg.charges_left", "Shadow Core: %1$s charge(s) left.");
    public static final String MSG_BAD_TARGET = put("msg.bad_target", "That creature cannot be made a shadow: %1$s.");
    public static final String MSG_MINION_NAME = put("msg.minion_name", "Shadow %1$s");
    public static final String MSG_SYSTEM_OFF = put("msg.system_off", "Shadow Cores are switched off on this server.");

    // ---- the item
    public static final String TIP_CHARGES = put("tip.charges", "Charges: %1$s / %2$s");
    public static final String TIP_LIMIT = put("tip.limit", "At most %1$s shadows follow you; raising another releases the oldest.");
    public static final String TIP_LORE = put("tip.lore", "The dungeon keeps what it is owed.");

    // ---- the admin command (permission 2)
    public static final String CMD_CORE_GIVEN = put("cmd.core.given", "Gave a Shadow Core to %1$s.");
    public static final String CMD_MINIONS_CLEARED = put("cmd.minions.cleared", "Released %1$s shadow(s) of %2$s.");

    // ---- 1.58.0: the System for every road, the Hub window and the extraction texts that no longer say "Holy" (new keys: the old ones stay in the lang file, unused)
    public static final String MSG_NOTHING_TO_EXTRACT_ANY = put("msg.nothing_to_extract_any",
            "Nothing to extract here. Slay a hostile creature in the dungeon, then use the core within %1$s seconds, close to where it fell.");
    public static final String TIP_USE_ANY = put("tip.use_any",
            "Use it within %1$s seconds of slaying a hostile creature in the dungeon, close to where it fell, to raise it as your shadow.");

    // ---- the key bindings and the item name (the lang fragment carries them too)
    public static final String ITEM_NAME = "item.anime_multiverse.shadow_core";
    /** The Controls category of every key of the System (1.58.0): "Multiverse: Dungeon". */
    public static final String KEY_CATEGORY = "key.categories.anime_multiverse.system";

    static {
        EN.put(ITEM_NAME, "Shadow Core");
        EN.put(KEY_CATEGORY, "Multiverse: Dungeon");
    }

    /** The English text of a key, or the key itself when it is not one of ours (never null, so a missing entry shows as the key, not as a crash). */
    public static String english(String key) {
        String s = EN.get(key);
        if (s == null) s = FloorInfoText.englishOrNull(key);                    // the floor report's texts (theme, mechanics, depth) live in their own map and lang fragment
        if (s == null) s = com.newuniverse.nusmp.labyrinth.mega.lock.LockText.englishOrNull(key);   // so do the texts of the escape rules (rune, rescue, unstuck)
        return s == null ? String.valueOf(key) : s;
    }

    /** Every key with its English text, in declaration order (the lang fragment is written from this). */
    public static Map<String, String> all() { return Collections.unmodifiableMap(EN); }
}

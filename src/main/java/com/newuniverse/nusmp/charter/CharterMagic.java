package com.newuniverse.nusmp.charter;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.grimoire.CanonBook;

import java.util.Locale;
import java.util.Map;

/**
 * Why (5.69.0): a Canon Grimoire is the book of a character, so it gives that character's MAGIC (a real grimoire bound to the holder), not the boss's Tensura skills.
 * Which magic: the character's own canon book when there is one ({@link CanonBook}: Dante = Gravity, Vanica = Blood, Zenon = Bone, Lucius = Soul, ...), else the magic the arc roster
 * gives the character, else a fixed one for the three floor bosses with no canon book. Pure lookup, no game state.
 */
public final class CharterMagic {
    private CharterMagic() {}

    /** The floor bosses that have no canon book or arc row. */
    private static final Map<String, String> CORE = Map.of("devil_avatar", "DEMON_FIRE", "goliath", "EARTH", "charybdis_spawn", "WATER");

    /** The character's canon book (its cover and look), or null. */
    public static CanonBook canonOf(CharterTable.Boss b) {
        if (b == null) return null;
        CanonBook c = CanonBook.byId(b.id());
        if (c == null) c = CanonBook.byId(b.entityPath());
        return c;
    }

    /** The magic the grimoire gives, or null when the character has none (the grimoire then keeps the old skill lending). */
    public static MagicType magicOf(CharterTable.Boss b) {
        if (b == null) return null;
        CanonBook c = canonOf(b);
        if (c != null) return MagicType.lookup(c.magic);
        String core = CORE.get(b.id());
        if (core != null) return MagicType.lookup(core);
        ArcCharacter a = ArcRoster.byId(b.entityPath());
        if (a == null) a = ArcRoster.byId(b.id());
        return a == null || a.magic().isEmpty() ? null : MagicType.lookup(a.magic().toUpperCase(Locale.ROOT));
    }
}

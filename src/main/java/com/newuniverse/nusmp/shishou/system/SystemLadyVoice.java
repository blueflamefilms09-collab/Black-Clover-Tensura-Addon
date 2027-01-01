package com.newuniverse.nusmp.shishou.system;

import net.minecraft.server.level.ServerPlayer;
import com.newuniverse.nusmp.audio.voice.Voice;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.9.0): the System Lady's spoken lines (library voice Raven, ElevenLabs eleven_v4, one take each; made by tools/audio/system_lady_voice_convert.py). A separate voice set from the Teacher's lines: ids
 * {@code lady_<key>}, role {@code lady}, files {@code sounds/voice/lady/}. Each line is said ONLY to the wielder, by the server, through the bounded voice limiter ({@link Voice#say}); the cooldown
 * per line keeps a repeated trigger from stacking. Pure data here plus one send; no client class.
 */
public final class SystemLadyVoice {
    private SystemLadyVoice() {}

    // BEGIN REGISTERED (rewritten by tools/audio/system_lady_voice_convert.py)
    private static final String[] KEYS = {"shinso_online", "potential_release", "priority_access", "forecast", "transfer_authority", "authority_accepted", "consolidation_complete", "sanctuary", "heavensight", "authority_active", "dimension_jump", "recoverability", "proud", "god_of_wisdom"};
    private static final String[] TEXTS = {"Shinso System online.", "Potential Release detected.", "Situation critical. Requesting priority access.", "Forecast. Time until the sword breaks: two hundred seventy-nine seconds. Chance the wielder dies: ninety-one percent.", "Transfer ability-use authority?", "Authority accepted. Consolidating skills.", "Consolidation complete.", "Accessing the Sanctuary. Link established.", "Heavensight activated.", "Authority active. I will protect my master.", "Dimension Jump.", "Recoverability: two percent.", "I am proud to have served.", "May the God of Wisdom watch over your journey."};
    // END REGISTERED

    public static final String PREFIX = "lady_";

    /** The registered line ids ({@code lady_<key>}), in manifest order (the voice catalogue appends them). */
    public static List<String> ids() {
        List<String> out = new ArrayList<>();
        for (String k : KEYS) out.add(PREFIX + k);
        return out;
    }

    public static String text(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return TEXTS[i];
        return key;
    }

    public static boolean has(String key) { for (String k : KEYS) if (k.equals(key)) return true; return false; }

    /** Says a line to the wielder; false when the line has no file or the limiter said no. */
    public static boolean say(ServerPlayer p, String key, long cooldownTicks) { return p != null && has(key) && Voice.say(p, PREFIX + key, cooldownTicks); }
}

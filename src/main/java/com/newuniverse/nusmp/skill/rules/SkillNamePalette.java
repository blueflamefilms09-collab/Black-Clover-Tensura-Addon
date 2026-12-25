package com.newuniverse.nusmp.skill.rules;

import java.util.Locale;

/**
 * Why: every skill used to wear the colours of its class (all Uniques cyan and violet, all Ultimates gold and red). This gives each skill its own
 * colours from its id: a themed palette when the id names an element or theme, else a hue taken from the id hash, so two skills never share a look
 * by accident. Pure (no Minecraft classes). Extras get one solid colour, Uniques a two-colour drift, Ultimates a three-colour drift with a bright
 * highlight, which {@code NUSkill} animates.
 */
public final class SkillNamePalette {
    private SkillNamePalette() {}

    private static final Object[][] THEMES = {
            // 6.94.0 (owner): the deal skills are silver, Unlimited Gacha is blue and purple (these come first so they win over the plain "gacha" gold/pink)
            {"silver_tongue", 0xD8DEE8, 0x9AA6B8}, {"mephisto", 0xE4E8F0, 0x8E9AB0}, {"client_under_contract", 0xB8C0CC, 0x7C879A}, {"creator_of_avatars", 0x9FB6FF, 0xD5DEEE}, {"god_of_avatars", 0xC9A0FF, 0xFFD97A}, {"new_order", 0xFFC74A, 0xFFE6A8}, {"one_for_all", 0x5CF08A, 0xFFE27A}, {"themis", 0xB98CFF, 0xFFD98A},
            {"unlimited_gacha", 0x4A8CFF, 0xB05CFF},
            {"gacha", 0xFFD54A, 0xFF5FD2}, {"shinso", 0x5FE8FF, 0xBFF6FF}, {"system", 0x5FE8FF, 0xBFF6FF},
            {"fire", 0xFF7A2A, 0xFFD04A}, {"flame", 0xFF7A2A, 0xFFD04A}, {"inferno", 0xFF5A2A, 0xFFC04A}, {"ember", 0xFF6A2A, 0xFFB84A},
            {"ice", 0x7AE0FF, 0xE8FAFF}, {"frost", 0x7AE0FF, 0xE8FAFF}, {"winter", 0x8AD8FF, 0xF2FCFF},
            {"water", 0x3A9BFF, 0x7AF0E0}, {"wind", 0x7AF0B0, 0xE6FFF2}, {"gale", 0x7AF0B0, 0xE6FFF2},
            {"earth", 0xB8874A, 0xE8C27A}, {"stone", 0xB8874A, 0xE8C27A}, {"light", 0xFFF0A0, 0xFFFFFF}, {"holy", 0xFFF0A0, 0xFFFFFF},
            {"dark", 0x8A4AC8, 0xD08AFF}, {"shadow", 0x7A4AB8, 0xC08AFF}, {"devil", 0xFF3050, 0xFF8A9A}, {"blood", 0xC01830, 0xFF5A6A},
            {"time", 0xE8D8A0, 0x8AD0FF}, {"space", 0x6A7AFF, 0xC0A0FF}, {"thunder", 0xFFE84A, 0xFFFFC0}, {"lightning", 0xFFE84A, 0xFFFFC0},
            {"forge", 0xFFD04A, 0xFF8A2A}, {"kamui", 0x9A6BFF, 0x4FD8FF}, {"beast", 0x8AD04A, 0xE8F08A}, {"dragon", 0xFF5A3A, 0xFFB04A},
    };

    /** The base colours (2) of a skill id: a theme when the id contains a theme word, else a hash hue. */
    public static int[] base(String id) {
        String s = id == null ? "" : id.toLowerCase(Locale.ROOT);
        for (Object[] t : THEMES) if (s.contains((String) t[0])) return new int[]{(Integer) t[1], (Integer) t[2]};
        float h = (float) (((s.hashCode() & 0xFFFFF) * 0.61803398875) % 1.0);
        return new int[]{hsv(h, 0.62f, 1f), hsv((h + 0.09f) % 1f, 0.38f, 1f)};
    }

    /** kind = "EXTRA", "UNIQUE" or "ULTIMATE" (anything else gets no custom colours: null). */
    public static int[] forSkill(String id, String kind, boolean ultimate) {
        int[] b = base(id);
        if (ultimate || "ULTIMATE".equals(kind)) return new int[]{b[0], b[1], 0xFFFFFF, b[1], b[0]};
        if ("UNIQUE".equals(kind)) return new int[]{b[0], b[1], b[0]};
        if ("EXTRA".equals(kind)) return new int[]{b[0], b[0]};
        return null;
    }

    private static int hsv(float h, float s, float v) {
        float r = 0, g = 0, b = 0, f = h * 6f; int i = (int) Math.floor(f); f -= i;
        float p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        switch (i % 6) { case 0 -> { r = v; g = t; b = p; } case 1 -> { r = q; g = v; b = p; } case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; } case 4 -> { r = t; g = p; b = v; } default -> { r = v; g = p; b = q; } }
        return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }
}

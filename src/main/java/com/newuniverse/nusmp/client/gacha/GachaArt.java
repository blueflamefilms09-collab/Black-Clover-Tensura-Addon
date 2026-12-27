package com.newuniverse.nusmp.client.gacha;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Why (6.20.0): the owner's card art for the Unlimited Gacha. A card face is the visible 640 x 896 rectangle of a 1024 x 1024 texture (5:7); the rest is transparent padding that must never be sampled.
 * The card ids stay the saved ones (the Moonblade Fencer is still "moonblade"); only the art key differs. Client only, no state, textures are looked up by id once.
 */
public final class GachaArt {
    private GachaArt() {}

    private static final Map<String, String> KEY = Map.ofEntries(
            Map.entry("stonehide", "stonehide_brute"), Map.entry("moonblade", "moonblade_dancer"), Map.entry("tidecaller", "wavecaller_adept"), Map.entry("cinder_sage", "cinder_sage"),
            Map.entry("gale_lancer", "gale_lancer"), Map.entry("aurora_maid", "aurora_maid"), Map.entry("void_fletcher", "void_fletcher"), Map.entry("war_doll", "war_doll_seraph"),
            Map.entry("clockwork", "clockwork_golem"), Map.entry("dawnbreaker", "dawnbreaker_knight"), Map.entry("ember_archmage", "archmage_of_embers"), Map.entry("winterfang", "winterfang"),
            Map.entry("hollow_star", "sovereign_of_hollow_stars"), Map.entry("last_bulwark", "the_last_bulwark"), Map.entry("crimson_sovereign", "crimson_sovereign"), Map.entry("veil_empress", "veil_dancer_empress"), Map.entry("fenrir", "fenrir"));
    private static final Map<String, ResourceLocation> FACE = new HashMap<>();
    public static final ResourceLocation BACK = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/gacha/card_back.png");

    private static final String[] BACK_KEY = {"card_back", "card_back", "card_back_r", "card_back", "card_back_ssr", "card_back_sssr", "card_back_ur", "card_back_sur", "card_back_ex"};
    private static final ResourceLocation[] BACKS = new ResourceLocation[BACK_KEY.length];

    /** 6.40.0: the back of a card by rarity ordinal (E N R SR SSR SSSR UR SUR EX): each tier has its own colours; the original blue back stays the SR one. */
    public static ResourceLocation back(int rarity) {
        int i = Math.max(0, Math.min(BACK_KEY.length - 1, rarity));
        if (BACKS[i] == null) BACKS[i] = i == 1 || i == 0 || i == 3 ? BACK : ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/gacha/" + BACK_KEY[i] + ".png");
        return BACKS[i];
    }

    /** The face of a card, or the shared back when the card has no art. */
    public static ResourceLocation face(String cardId) {
        String k = KEY.getOrDefault(cardId, cardId);                         // 6.51.0: the 30 newer cards carry their own id as the art key (tools/gacha_card_faces.py)
        if (cardId == null) return BACK;
        return FACE.computeIfAbsent(k, x -> ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/gacha/" + x + ".png"));
    }

    /** Draws a face (or the back) at height h, width h * 5 / 7. Only the visible 640 x 896 of the 1024 square is sampled. */
    public static void draw(GuiGraphics g, ResourceLocation tex, int x, int y, int h) {
        int w = h * 5 / 7;
        g.blit(tex, x, y, w, h, 0f, 0f, 640, 896, 1024, 1024);
    }

    public static int width(int h) { return h * 5 / 7; }
}

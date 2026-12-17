package com.newuniverse.nusmp.client.gacha;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/**
 * Why (lane ART-2): the owner's approved base skins for the seven UR / SUR followers (ember_archmage, winterfang, hollow_star, last_bulwark, crimson_sovereign, veil_empress, fenrir): plain 64 x 64 player skins
 * (tools/npc_skin_kit/make_gacha_bases.py), drawn on the vanilla player model (slim arms for the three women). Client only, no state but one switch: {@code visual.gachaNpcSkins} in the client flat-props
 * config (default true); false = the old rarity-and-role skins exactly as before. Cost: nothing extra per follower, one texture lookup per frame.
 */
public final class GachaNpcLook {
    private GachaNpcLook() {}

    private static final Set<String> IDS = Set.of("ember_archmage", "winterfang", "hollow_star", "last_bulwark", "crimson_sovereign", "veil_empress", "fenrir",
            "stonehide", "cinder_sage", "gale_lancer", "aurora_maid", "void_fletcher", "war_doll", "clockwork", "dawnbreaker");
    private static final Set<String> SLIM = Set.of("ember_archmage", "hollow_star", "veil_empress", "gale_lancer", "aurora_maid", "void_fletcher", "war_doll");
    private static volatile boolean on = true, armourOn = true;

    public static void setOn(boolean v) { on = v; }
    public static void setArmourOn(boolean v) { armourOn = v; }
    public static boolean armourOn() { return armourOn; }
    public static boolean on() { return on; }
    public static boolean has(String id) { return IDS.contains(id); }
    public static boolean slim(String id) { return SLIM.contains(id); }
    public static ResourceLocation texture(String id) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + id + ".png"); }
}

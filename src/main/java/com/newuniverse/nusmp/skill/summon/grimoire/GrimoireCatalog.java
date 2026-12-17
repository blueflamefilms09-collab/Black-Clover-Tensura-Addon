package com.newuniverse.nusmp.skill.summon.grimoire;

/**
 * Why: the grimoire (pack file 8) lists every card of the story. This is the catalogue of the 80 cards of the story (generated from docs/owner/summoner_pack/data/summons.json; the owner's own followers and
 * the named fusions come with their own steps): id, type (0 insect .. 8 angel, 9 god, as in {@link GrimoireView#TYPES}) and rank (0 H .. 8 S). Pure data, no Minecraft classes. Append-only.
 */
public final class GrimoireCatalog {
    private GrimoireCatalog() {}

    public static final String[] IDS = {"denka","hopper","sucker","ageha","spidey","pion","alipon","hatch","mousey","moley","pochi","tama","teddy","bacon","cerorin","hayate","luvanka","kokko","chappy","poppo","hawk","horo","fran","griff","tsubame","quatro","kabuko","kinton","appo","mametaro","tater","mapo","peachy","solarin","pectan","marusu","sando","neba","wally","bron","steely","mira","rocanel","onuba","amaebi","kanikama","kabayaki","shrimp_e","belly","finny","genbu","tacos","macris","obahiko","deku_doll","jack","dogu","matsuhime","maria","ellie","okiyosan","gurahan","dragon_h","kanahebi","melon","upa","uwabami","kodon","dradra","orochi","magra","ring_d","armor_c","weapon_b","merus","merus_s","gaisei","haori","hagun","rion"};
    public static final int[] TYPE = {0,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,4,4,4,4,4,4,4,4,4,5,5,5,5,5,5,5,5,5,6,6,6,6,6,6,6,6,6,7,7,7,7,7,7,7,7,7,8,8,8,8,8,8,9,9,9};
    public static final int[] RANK = {0,1,2,3,4,5,6,7,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,4,5,6,7,8,7,6,5,8};

    public static int index(String id) {
        if (id == null) return -1;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return -1;
    }

    /** The first card of this type and rank, or -1 (what two cards make when they fuse). */
    public static int first(int type, int rank) {
        for (int i = 0; i < IDS.length; i++) if (TYPE[i] == type && RANK[i] == rank) return i;
        return -1;
    }
}

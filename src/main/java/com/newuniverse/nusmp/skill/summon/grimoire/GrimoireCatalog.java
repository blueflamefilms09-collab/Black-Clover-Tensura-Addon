package com.newuniverse.nusmp.skill.summon.grimoire;

/**
 * Why: the grimoire (pack file 8) lists every card of the story. This is the catalogue of the 103 cards (the 80 of the story, the 15 followers of file 4 and the 8 named fusions of file 9, whose ids come last) (generated from docs/owner/summoner_pack/data/summons.json; the owner's own followers and
 * the named fusions come with their own steps): id, type (0 insect .. 8 angel, 9 god, as in {@link GrimoireView#TYPES}) and rank (0 H .. 8 S). Pure data, no Minecraft classes. Append-only.
 */
public final class GrimoireCatalog {
    private GrimoireCatalog() {}

    public static final String[] IDS = {"denka","hopper","sucker","ageha","spidey","pion","alipon","hatch","mousey","moley","pochi","tama","teddy","bacon","cerorin","hayate","luvanka","kokko","chappy","poppo","hawk","horo","fran","griff","tsubame","quatro","kabuko","kinton","appo","mametaro","tater","mapo","peachy","solarin","pectan","marusu","sando","neba","wally","bron","steely","mira","rocanel","onuba","amaebi","kanikama","kabayaki","shrimp_e","belly","finny","genbu","tacos","macris","obahiko","deku_doll","jack","dogu","matsuhime","maria","ellie","okiyosan","gurahan","dragon_h","kanahebi","melon","upa","uwabami","kodon","dradra","orochi","magra","ring_d","armor_c","weapon_b","merus","merus_s","gaisei","haori","hagun","rion","kiriha","cinderjaw","tidebell","rook","twinfang","veyra","folio","nettle","astrel","solenne","ashkar","skarn","vaelith","zephyrine","gildmantle","ignivael","lilien","fenrath","genrochi","cinder_seraph","miracanel","solwing","vespergriff"};
    public static final int[] TYPE = {0,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,4,4,4,4,4,4,4,4,4,5,5,5,5,5,5,5,5,5,6,6,6,6,6,6,6,6,6,7,7,7,7,7,7,7,7,7,8,8,8,8,8,8,9,9,9,0,7,5,4,1,6,6,3,7,8,6,4,7,2,5,7,6,1,5,8,4,2,1};
    public static final int[] RANK = {0,1,2,3,4,5,6,7,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,0,1,2,3,4,5,6,7,8,4,5,6,7,8,7,6,5,8,8,7,7,7,7,7,6,6,8,8,8,8,8,7,8,8,7,7,7,8,7,8,7};

    /** The first 80 entries are the story's cards; 80 to 94 are the owner's own followers (file 4), 95 to 102 the named fusions (file 9). */
    public static final int STORY = 80, FUSIONS_FROM = 95;

    /** Whether a card can be made with a Create click: the story's cards and the own followers, not the fusions (they come from fusing) and not Astrel (found by a quest). */
    public static boolean creatable(int index) { return index >= 0 && index < FUSIONS_FROM && !"astrel".equals(IDS[index]); }

    public static int index(String id) {
        if (id == null) return -1;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return -1;
    }

    /** The first card of this type and rank, or -1 (what two cards make when they fuse). */
    public static int first(int type, int rank) {
        for (int i = 0; i < STORY; i++) if (TYPE[i] == type && RANK[i] == rank) return i;   // only the story's cards: a fusion never makes an own follower
        return -1;
    }
}

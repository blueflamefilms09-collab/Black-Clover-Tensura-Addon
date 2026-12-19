package com.newuniverse.nusmp.arc.npc;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSaga;

/**
 * Why (5.38.0): a CurseForge player asked for Genos (One Punch Man). He is the Demon Cyborg, a disciple who explains things, so here he is a friendly Hub NPC whose lines walk a new player through the road
 * (words in {@code data/anime_multiverse/arc/dialogue/genos.json}). One record for the shared NPC entity; no custom model (the default NPC look, tinted by his colours: cyborg gold and steel).
 */
public final class GenosNpc {
    private GenosNpc() {}

    public static final ArcCharacter GENOS = ArcCharacter.npc("genos", "Genos").title("Demon Cyborg, Disciple of Saitama").source("One Punch Man")
            .saga(ArcSaga.ALLIES).colors(0xE0B84A, 0xC8CCD4).stats(0, 0, 0, 0).build();

    public static void registerAll() { ArcRoster.register(GENOS); }
}

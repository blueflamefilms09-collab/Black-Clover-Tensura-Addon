package com.newuniverse.nusmp.realm.village;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.arc.ArcSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why (5.39.0): the people of the Seabed Temple (Black Clover): High Priest Gifso, his granddaughter Kahono, his grandson Kianto and his son Zio. Same shape as {@link WitchVillage}: arc-NPC records, words in
 * {@code data/anime_multiverse/arc/dialogue/<id>.json}, listed in {@link #IDS} so the Hub skips them, put back every 200 ticks while a player is in the realm (one box query, at most 4 spawns). Made invulnerable
 * because the realm is under water.
 */
public final class SeabedTemple {
    private SeabedTemple() {}

    public static final String TAG = "nusmp_seabed", SOURCE = "Black Clover";

    public static final ArcCharacter GIFSO = npc("seabed_gifso", "Gifso", "High Priest of the Seabed Temple", 0x78C8D8, 0xF0E0A0, "");
    public static final ArcCharacter KAHONO = npc("seabed_kahono", "Kahono", "Song Mage of the Temple", 0xF0A0C8, 0xFFE0F0, "");
    public static final ArcCharacter KIANTO = npc("seabed_kianto", "Kianto", "Dance Mage of the Temple", 0xA0C8F0, 0xE0F0FF, "");
    public static final ArcCharacter ZIO = npc("seabed_zio", "Zio", "Strongest Mage of the Temple", 0x6898D8, 0xD0E4FF, "water");

    /** 5.43.0 (design pack): a citizen who greets arrivals at the Barrier Gate. */
    public static final ArcCharacter CITIZEN = npc("seabed_citizen", "Seabed Citizen", "Resident of the Temple City", 0x88C8E0, 0xE0F4FF, "water");

    public static final List<ArcCharacter> CAST = List.of(GIFSO, KAHONO, KIANTO, ZIO, CITIZEN);
    public static final List<String> IDS = CAST.stream().map(ArcCharacter::id).toList();

    /** Where each stands relative to the realm origin: Gifso on the dais of his arena, the others in the cells of the maze. */
    private static final int[][] SPOTS = {{0, 5, 65}, {-30, 2, 64}, {30, 2, 64}, {0, 3, 92}, {-104, 1, 0}};

    private static ArcCharacter npc(String id, String name, String title, int c, int a, String magic) {
        return ArcCharacter.npc(id, name).title(title).source(SOURCE).saga(ArcSaga.ALLIES).colors(c, a).magic(magic).stats(0, 0, 0, 0).build();
    }

    public static void registerAll() { for (ArcCharacter c : CAST) ArcRoster.register(c); }

    public static boolean isResident(String id) { return IDS.contains(id); }

    public static void ensure(ServerLevel lvl, int ox, int oy, int oz) {
        AABB box = new AABB(ox - 125, oy - 5, oz - 10, ox + 50, oy + 30, oz + 105);
        List<ArcNpcEntity> there = lvl.getEntitiesOfClass(ArcNpcEntity.class, box, n -> n.getTags().contains(TAG));
        for (int i = 0; i < CAST.size(); i++) {
            String id = CAST.get(i).id();
            if (there.stream().anyMatch(n -> id.equals(n.characterId()))) continue;
            BlockPos at = new BlockPos(ox + SPOTS[i][0], oy + SPOTS[i][1], oz + SPOTS[i][2]);
            if (!lvl.isLoaded(at)) continue;
            ArcNpcEntity n = ArcSpawner.spawnNpc(lvl, CAST.get(i), Vec3.atBottomCenterOf(at), 180f);
            if (n != null) { n.addTag(TAG); n.setInvulnerable(true); }
        }
    }
}

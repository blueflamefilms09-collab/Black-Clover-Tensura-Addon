package com.newuniverse.nusmp.realm.village;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.arc.ArcSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why (5.34.0): the Witches' Forest village is lived in. Four talking witches (the existing arc-NPC entity, words in {@code data/.../arc/dialogue/<id>.json}) and Rouge, the village cat, stand in the huts
 * of the plan. The source gives the village folk no names, so they carry plain titles (like the Old Witch of the Black Market). They are listed in {@link #IDS} so the Sanctuary Hub skips them.
 * Rouge here is a named, unhurtable village cat; the Thread Magic Rouge ({@code thread.RougeEntity}) is a caster's summon and is left alone.
 * Cost: every 200 ticks while a player is in the realm, one box query (radius 40) and at most 5 spawns, only for what is missing.
 */
public final class WitchVillage {
    private WitchVillage() {}

    public static final String TAG = "nusmp_village", CAT_TAG = "nusmp_village_cat", SOURCE = "Black Clover";

    public static final ArcCharacter ELDER = npc("village_elder", "Elder Witch", "Keeper of the Village", 0xB890D0, 0xE8D8F0, "curse");
    public static final ArcCharacter HERBALIST = npc("village_herbalist", "Herb Witch", "Gatherer of the Forest", 0x78B878, 0xD8F0C0, "plant");
    public static final ArcCharacter BROOMWRIGHT = npc("village_broomwright", "Broom Witch", "Maker of Brooms", 0xC89868, 0xF0D8B0, "wind");
    public static final ArcCharacter APPRENTICE = npc("village_apprentice", "Young Witch", "Apprentice of the Village", 0xE890B0, 0xFFD8E8, "mana_skin");

    // 5.43.0 (design pack): named witches of the canon forest. Domina waits at the secret passage OUTSIDE the wall, the others live in the market and the golem yard.
    public static final ArcCharacter AKIMO = npc("village_akimo", "Akimo", "Shopkeeper of the Witch Market", 0xF0A0C0, 0xFFE0EC, "");
    public static final ArcCharacter ELVIRA = npc("village_elvira", "Elvira Aguirre", "Illusion Witch", 0xA070D0, 0xE0D0F8, "illusion");
    public static final ArcCharacter SAMANTHA = npc("village_samantha", "Samantha Kravitz", "Voice Witch", 0x70B0D0, 0xD0ECF8, "");
    public static final ArcCharacter DOMINA = npc("village_domina", "Dominante Code", "Witch of the Secret Passage", 0x6A78D8, 0xD8DCFF, "mana_skin");

    public static final List<ArcCharacter> CAST = List.of(ELDER, HERBALIST, BROOMWRIGHT, APPRENTICE, AKIMO, ELVIRA, SAMANTHA, DOMINA);
    public static final List<String> IDS = CAST.stream().map(ArcCharacter::id).toList();

    /** Where each stands, relative to the realm origin (inside the huts of RealmPlan.witches, on floor y=1), and the cat by the plaza. */
    private static final int[][] SPOTS = {{-11, 1, -1}, {11, 1, -1}, {-11, 1, 11}, {1, 1, 15}, {42, 1, -13}, {-46, 1, -22}, {-43, 1, -20}, {-108, 1, 21}};
    private static final int[] CAT = {3, 1, 6};

    private static ArcCharacter npc(String id, String name, String title, int c, int a, String magic) {
        return ArcCharacter.npc(id, name).title(title).source(SOURCE).saga(ArcSaga.ALLIES).colors(c, a).magic(magic).stats(0, 0, 0, 0).build();
    }

    public static void registerAll() { for (ArcCharacter c : CAST) ArcRoster.register(c); }

    public static boolean isVillager(String id) { return IDS.contains(id); }

    /** Puts back whoever is missing near the origin. */
    public static void ensure(ServerLevel lvl, int ox, int oy, int oz) {
        AABB box = new AABB(ox - 120, oy - 5, oz - 40, ox + 60, oy + 20, oz + 40);
        List<ArcNpcEntity> there = lvl.getEntitiesOfClass(ArcNpcEntity.class, box, n -> n.getTags().contains(TAG));
        for (int i = 0; i < CAST.size(); i++) {
            String id = CAST.get(i).id();
            if (there.stream().anyMatch(n -> id.equals(n.characterId()))) continue;
            BlockPos at = new BlockPos(ox + SPOTS[i][0], oy + SPOTS[i][1], oz + SPOTS[i][2]);
            if (!lvl.isLoaded(at)) continue;
            ArcNpcEntity n = ArcSpawner.spawnNpc(lvl, CAST.get(i), Vec3.atBottomCenterOf(at), 0f);
            if (n != null) n.addTag(TAG);
        }
        if (lvl.getEntitiesOfClass(Cat.class, box, c -> c.getTags().contains(CAT_TAG)).isEmpty()) {
            BlockPos at = new BlockPos(ox + CAT[0], oy + CAT[1], oz + CAT[2]);
            if (!lvl.isLoaded(at)) return;
            Cat cat = EntityType.CAT.create(lvl);
            if (cat == null) return;
            cat.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f);
            cat.setCustomName(Component.literal("Rouge"));
            cat.setCustomNameVisible(true);
            cat.setInvulnerable(true);
            cat.setPersistenceRequired();
            cat.addTag(CAT_TAG);
            lvl.addFreshEntity(cat);
        }
    }
}

package com.newuniverse.nusmp.skill.rules;

import java.util.HashMap;
import java.util.Map;

/** Which of the mod's creature voice sets ({@code audio.MobSoundSet}) each summon speaks with. Pure, tested by SummonVoicesTest; a species not named is a beast. */
public final class SummonVoices {
    private SummonVoices() {}

    private static final Map<String, String> BY_SPECIES = new HashMap<>();

    static {
        put("dragon", "dradra ignivael");
        put("drake", "genbu alipon dragon_h kodon melon upa kanahebi orochi uwabami vaelith");
        put("celestial", "merus merus_s cinder_seraph solenne solarin ring_d weapon_b gaisei haori");
        put("harpy", "tsubame hawk griff vespergriff solwing kokko poppo");
        put("insect", "hatch ageha spidey denka hopper pion sucker");
        put("golem", "mira magra onuba rion skarn wally sando marusu neba dogu kinton");
        put("armor", "armor_c bron hagun steely gildmantle rook");
        put("aquatic", "finny tidebell amaebi shrimp_e kabayaki kanikama macris");
        put("wraith", "ellie okiyosan astrel obahiko veyra");
        put("imp", "deku_doll jack maria matsuhime kabuko lilien");
        put("slime", "appo mametaro peachy tater mapo");
        put("elemental", "cinderjaw gurahan zephyrine");
    }

    private static void put(String family, String species) { for (String s : species.split(" ")) BY_SPECIES.put(s, family); }

    public static String family(String speciesId) { return BY_SPECIES.getOrDefault(speciesId, "beast"); }

    /** Every species the table names (for the test). */
    public static java.util.Set<String> named() { return BY_SPECIES.keySet(); }
}

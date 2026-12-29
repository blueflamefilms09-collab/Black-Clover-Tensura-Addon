package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Whole magics in the CI screenshot run (commit token [shot-trio]): attack, area and impact from the side, beside their older looks, at night, and real pages cast from the caster's own eyes. CI only, client only. */
final class TrioShots {
    private TrioShots() {}

    /** magic.part[.kind] = the picture alone, seen from the side; cast:magic:page = the real page, seen by its caster ("back" / "front" = from behind / in front). Then the ticks at which a picture is taken. */
    private static final String[] TAKES = withNewLooks(new String[]{
            "chain.1 6 12", "chain.2 30", "chain.3 6 16", "chain.1.1 4 8", "chain.1.2 6 11", "chain.1.3 5 9",
            "dark.1 6 11", "dark.2 30", "dark.3 3 9", "lightning.1 4 7", "lightning.2 20 31", "lightning.3 4 9",
            "mercury.1 7 11", "mercury.2 30", "mercury.3 5 12", "crystal.1 6 11", "crystal.2 30", "crystal.3 5 14",
            "old_chain.1 12", "old_chain.2 30", "old_chain.3 6", "old_dark.1 11", "old_dark.2 30", "old_dark.3 9", "old_lightning.1 7", "old_lightning.2 31", "old_lightning.3 9",
            "old_mercury.1 7", "old_mercury.2 30", "old_mercury.3 12", "old_crystal.1 6", "old_crystal.2 30", "old_crystal.3 5",
            "night_chain.2 30", "night_dark.2 30", "night_lightning.2 31", "night_mercury.2 30", "night_crystal.2 30",
            "cast:chain:kunai_chains 6 10", "cast:chain:scorpio_chain 5 10", "cast:chain:pitless_viper 9 14", "cast:chain:heavy_chain 6 14", "back:chain:chain_cage 30", "front:chain:chain_armament 12 70",
            "cast:dark:abyssal_pit 40", "back:dark:shadow_embrace 40", "cast:lightning:thunder_lance 3 6", "back:lightning:thunder_boots 3 8",
            "cast:mercury:silver_spear 6 11", "cast:mercury:silver_blade 8 13", "cast:crystal:crystal_shards 6 11", "front:crystal:crystal_armor 12 70", "back:crystal:crystal_garden 40",
            // groups 2 and 3
            "memory.1 6 11", "memory.2 30", "memory.3 5 14", "old_memory.1 11", "old_memory.2 30", "old_memory.3 14", "soul.1 6 12", "soul.2 30", "soul.3 7 15", "old_soul.1 12",
            "old_soul.2 30", "old_soul.3 15", "soul_corpse.1 6 12", "soul_corpse.2 30", "soul_corpse.3 7 14", "old_soul_corpse.1 12", "old_soul_corpse.2 30", "old_soul_corpse.3 14",
            "song.1 6 12", "song.2 30", "song.3 7 14", "old_song.1 12", "old_song.2 30", "old_song.3 14", "sound.1 6 11", "sound.2 30", "sound.3 4 10", "old_sound.1 11", "old_sound.2 30",
            "old_sound.3 10", "transmutation.1 6 12", "transmutation.2 30", "transmutation.3 7 15", "old_transmutation.1 12", "old_transmutation.2 30", "old_transmutation.3 15",
            "modification.1 5 11", "modification.2 30", "modification.3 6 14", "old_modification.1 11", "old_modification.2 30", "old_modification.3 14", "mud.1 6 12", "mud.2 30",
            "mud.3 7 15", "old_mud.1 12", "old_mud.2 30", "old_mud.3 15", "nail.1 5 10", "nail.2 30", "nail.3 6 15", "old_nail.1 10", "old_nail.2 30", "old_nail.3 15", "shakudo.1 6 12",
            "shakudo.2 30", "shakudo.3 5 13", "old_shakudo.1 12", "old_shakudo.2 30", "old_shakudo.3 13", "transmutation.2.1 30", "transmutation.3.1 7 15", "transmutation.2.2 30",
            "cast:memory:attribute_cut 5 10", "cast:memory:attribute_field 30", "back:memory:attribute_guard 6 14", "cast:soul:attribute_cut 6 12", "cast:soul:attribute_field 30",
            "back:soul:soul_harvest 30", "cast:soul:soul_bind 5 12 30", "cast:soul_corpse:attribute_cut 6 12", "cast:soul_corpse:attribute_field 30", "cast:soul_corpse:corpse_legion 20",
            "cast:song:attribute_cut 6 12", "cast:song:attribute_field 30", "back:song:song_harmony 15", "cast:sound:attribute_cut 5 10", "cast:sound:attribute_field 30",
            "back:sound:sound_boom 6", "cast:mud:attribute_field 40", "cast:mud:mud_spout 8 16", "front:mud:attribute_guard 8 16", "cast:nail:nail_barrage 5 10", "cast:nail:nail_storm 40", "back:nail:nail_storm 6 12",
            "front:nail:nail_mail 12 30", "cast:nail:nail_pin 8 14", "cast:shakudo:shakudo_lance 3 6 12", "back:shakudo:shakudo_lance 6 12", "front:shakudo:shakudo_plate_armor 12 30", "back:shakudo:shakudo_bulwark 14",
            // group 4
            "scale.1 6 11", "scale.2 40", "scale.3 6 12", "old_scale.1 11", "old_scale.2 40", "old_scale.3 12", "spike.1 6 11", "spike.2 40", "spike.3 6 14", "old_spike.1 11",
            "old_spike.2 40", "old_spike.3 14", "gravity.1 5 9", "gravity.2 30", "gravity.3 8 14", "old_gravity.1 9", "old_gravity.2 30", "old_gravity.3 14", "slash.1 5 9", "slash.2 40",
            "slash.3 6 14", "old_slash.1 9", "old_slash.2 40", "old_slash.3 14", "spatial.1 5 10", "spatial.2 40", "spatial.3 8 14", "old_spatial.1 10", "old_spatial.2 40",
            "old_spatial.3 14", "cast:scale:scale_volley 5 10", "cast:scale:scale_dragon_tail 6 12", "cast:scale:scale_reef 40", "front:scale:scale_mail 8 20 34",
            "back:scale:scale_tide 10 20", "cast:spike:spike_lance 6 12", "cast:spike:spike_garden 40", "back:spike:spike_impaling_field 30", "front:spike:spike_armor 8 20 36",
            "cast:spike:spike_snare 20", "cast:gravity:gravity_sphere 4 8 16", "cast:gravity:gravity_well 40", "cast:gravity:crushing_weight 10 18", "back:gravity:demon_king 40",
            "back:gravity:weightless_burst 12", "cast:slash:slash_wave 4 8", "back:slash:death_scythe 8 20", "back:slash:lunatic_slash 10", "cast:slash:adaptive_edge 6 16",
            "back:slash:reaper_field 30", "cast:spatial:space_cut 5 10", "cast:spatial:unopening_red_room 30", "cast:spatial:gate_strike 5 14", "back:spatial:dimensional_armour 8 16",
            "cast:spatial:dimension_collapse 30 56",
            // group 5
            "blood.1 6 11", "blood.2 40", "blood.3 7 14", "old_blood.1 11", "old_blood.2 40", "old_blood.3 12", "air.1 6 11", "air.2 40", "air.3 7 14", "old_air.1 11", "old_air.2 40",
            "old_air.3 12", "black_oil.1 6 11", "black_oil.2 40", "black_oil.3 7 14", "old_black_oil.1 11", "old_black_oil.2 40", "old_black_oil.3 12", "briar.1 6 11", "briar.2 40",
            "briar.3 7 14", "old_briar.1 11", "old_briar.2 40", "old_briar.3 12", "bubble.1 6 11", "bubble.2 40", "bubble.3 7 14", "old_bubble.1 11", "old_bubble.2 40", "old_bubble.3 12",
            "copper.1 6 11", "copper.2 40", "copper.3 7 14", "old_copper.1 11", "old_copper.2 40", "old_copper.3 12", "painting.1 6 11", "painting.2 40", "painting.3 7 14",
            "old_painting.1 11", "old_painting.2 40", "old_painting.3 12", "cast:blood:blood_whip 5 10", "cast:blood:crimson_rain 40", "cast:air:attribute_bolt 5 10",
            "cast:air:attribute_field 40", "cast:black_oil:tar_pit 40", "back:black_oil:oil_slide 8 16", "cast:bubble:bubble_strike 5 12", "cast:bubble:bubble_trap 20",
            "back:bubble:bubble_barrier 20", "cast:copper:copper_strike 5 11", "cast:copper:conduction_field 40", "back:copper:copper_plating 12", "cast:painting:brushstroke 5 12",
            "cast:painting:deux_tempetes 8 20",
            // Sand, Mist, Magma, Explosion, Storm
            "sand.1 6 11", "sand.2 40", "sand.3 7 14", "old_sand.1 9", "old_sand.2 40", "old_sand.3 12", "mist.1 6 11", "mist.2 40", "mist.3 7 14", "old_mist.1 9", "old_mist.2 40", "old_mist.3 12",
            "magma.1 6 11", "magma.2 40", "magma.3 7 14", "old_magma.1 9", "old_magma.2 40", "old_magma.3 12", "explosion.1 6 11", "explosion.2 26 40", "explosion.3 5 9 16", "old_explosion.1 9",
            "old_explosion.2 40", "old_explosion.3 12", "storm.1 6 11", "storm.2 40", "storm.3 8 15", "old_storm.1 9", "old_storm.2 40", "old_storm.3 12",
            "cast:sand:sand_bullets 5 10", "cast:sand:sandstorm 40", "cast:sand:quicksand_tomb 12 26 44", "back:sand:dust_veil 20",
            "cast:mist:vapor_lance 6 12", "cast:mist:mist_prison 12 26", "back:mist:concealing_fog 40", "cast:mist:concealing_fog 40", "back:mist:mist_doubles 20",
            "cast:magma:lava_whip 6 11", "cast:magma:magma_pool 40", "cast:magma:eruption 8 15", "cast:magma:supervolcano 12", "back:magma:supervolcano 12",
            "cast:explosion:cluster_bomb 6 11", "cast:explosion:chain_detonation 20", "cast:explosion:megaton_crater 6 11", "back:explosion:carpet_blast 14 24", "cast:explosion:shockwave_ring 8",
            "cast:storm:squall_front 6 12", "back:storm:thundercloud 40", "cast:storm:storm_maelstrom 8 16", "back:storm:tempest_ring 10", "cast:storm:tempest_ring 10", "back:sand:sand_wall 20",
            // Ice, Plant, Steel, Smoke, Snow
            "ice.1 6 11", "ice.2 40", "ice.3 7 14", "old_ice.1 9", "old_ice.2 40", "old_ice.3 12",
            "plant.1 6 11", "plant.2 40", "plant.3 7 14", "old_plant.1 9", "old_plant.2 40", "old_plant.3 12",
            "steel.1 6 11", "steel.2 40", "steel.3 7 14", "old_steel.1 9", "old_steel.2 40", "old_steel.3 12",
            "smoke.1 6 11", "smoke.2 40", "smoke.3 7 14", "old_smoke.1 9", "old_smoke.2 40", "old_smoke.3 12",
            "snow.1 6 11", "snow.2 40", "snow.3 7 14", "old_snow.1 9", "old_snow.2 40", "old_snow.3 12",
            "cast:ice:ice_needle 5 10", "cast:ice:cage_of_infinite_hail 40", "back:ice:ice_funeral 10 24", "cast:ice:ice_prison 12 40", "cast:ice:jotunns_ice_floe 14 30", "back:ice:frozen_ground 40", "cast:ice:endless_ice_fangs 8",
            "cast:plant:seed_bloom 6 12", "back:plant:petal_storm 10 60", "cast:plant:healing_bloom 6 14", "back:plant:blossom_dress 10", "back:plant:hundred_flowers 60", "cast:plant:ivy_barrier 40",
            "cast:steel:steel_needle 5 10", "cast:steel:lance_downpour 40", "cast:steel:steel_coffin 12 26", "back:steel:steel_plating 30", "cast:steel:returning_lance 6 12", "back:steel:lance_vault 26",
            "cast:smoke:attribute_bolt 6 12", "cast:smoke:attribute_field 40", "back:smoke:attribute_guard 10", "cast:smoke:degenerate_kings_smoke_prison 14 40", "cast:smoke:coiling_serpent 14 40", "back:smoke:smoke_wave 14",
            "cast:snow:attribute_bolt 6 12", "cast:snow:attribute_field 40", "back:snow:attribute_guard 10", "back:snow:whiteout 12 30", "cast:snow:frost_crystal 50",
            // Glass, Fungus, Key, Gel, Iron, Sword, Mirror, Earth, Poison, Shadow
            "glass.1 6 11", "glass.2 40", "glass.3 7 14", "old_glass.1 9", "old_glass.2 40", "old_glass.3 12",
            "fungus.1 6 11", "fungus.2 40", "fungus.3 7 14", "old_fungus.1 9", "old_fungus.2 40", "old_fungus.3 12",
            "key.1 6 11", "key.2 40", "key.3 7 14", "old_key.1 9", "old_key.2 40", "old_key.3 12",
            "gel.1 6 11", "gel.2 40", "gel.3 7 14", "old_gel.1 9", "old_gel.2 40", "old_gel.3 12",
            "iron.1 6 11", "iron.2 40", "iron.3 7 14", "old_iron.1 9", "old_iron.2 40", "old_iron.3 12",
            "sword.1 6 11", "sword.2 40", "sword.3 7 14", "old_sword.1 9", "old_sword.2 40", "old_sword.3 12",
            "mirror.1 6 11", "mirror.2 40", "mirror.3 7 14", "old_mirror.1 9", "old_mirror.2 40", "old_mirror.3 12",
            "earth.1 6 11", "earth.2 40", "earth.3 7 14", "old_earth.1 9", "old_earth.2 40", "old_earth.3 12",
            "poison.1 6 11", "poison.2 40", "poison.3 7 14", "old_poison.1 9", "old_poison.2 40", "old_poison.3 12",
            "shadow.1 6 11", "shadow.2 40", "shadow.3 7 14", "old_shadow.1 9", "old_shadow.2 40", "old_shadow.3 12",
            "cast:glass:verre_epee 6 11", "cast:glass:le_chateau_de_verre 40", "back:glass:verre_fleur 12", "back:glass:crystal_carapace 40",
            "cast:fungus:running_mr_mushroom 8 20", "cast:fungus:spore_cloud 40", "back:fungus:spore_armor 40", "cast:fungus:towering_mr_mushroom 14 30",
            "cast:key:key_strike 6 11", "back:key:gate_of_keys 24", "back:key:janus_abigail 14 24", "cast:key:doom_s_gate 14 34 54", "back:key:key_guard 40", "cast:key:keyhole_prison 16",
            "cast:gel:sticky_salamander 8 16", "cast:gel:gel_mire 40", "cast:gel:huge_sticky_salamander 12 30", "back:gel:gel_skin 40",
            "cast:iron:iron_bullet 5 10", "back:iron:immovable_guardian_deity 40", "back:iron:iron_god_of_war 14", "cast:iron:rust_field 40",
            "cast:sword:flying_blade 5 10", "back:sword:thousand_swords 6 14", "cast:sword:blade_domain 6 12", "back:sword:sword_storm 40", "cast:sword:skyfall_blades 12 24",
            "cast:mirror:reflect_ray 5 10", "back:mirror:reflect_ray 5 10", "cast:mirror:hall_of_mirrors 40", "back:mirror:glint_flash 8",
            "cast:earth:spike_line 8 20", "cast:earth:mother_earth_split 8 16", "cast:earth:witch_hunter_claws 5 9 14", "cast:earth:rampaging_mother_earth 10 20 28", "back:earth:sinkhole 40",
            "cast:poison:plague_nova 6 12", "cast:poison:toxic_cloud 40", "cast:poison:poison_fog_bomb 14", "cast:shadow:shadow_eruption 14", "cast:shadow:grasping_hands 20", "back:shadow:walpurgis_night 40",
            // the thirteen redrawn (slice 53; [trio:fresh_])
            "fresh_light.1 6 11", "fresh_light.2 40", "fresh_light.3 7 14", "fresh_dice.1 6 11", "fresh_dice.2 40", "fresh_dice.3 7 14", "fresh_compass.1 6 11", "fresh_compass.2 40", "fresh_compass.3 7 14", "fresh_cherry_blossom.1 6 11", "fresh_cherry_blossom.2 40", "fresh_cherry_blossom.3 7 14", "fresh_world_tree.1 6 11", "fresh_world_tree.2 40", "fresh_world_tree.3 7 14", "fresh_bone.1 6 11", "fresh_bone.2 40", "fresh_bone.3 7 14", "fresh_barrier.1 6 11", "fresh_barrier.2 40", "fresh_barrier.3 7 14", "fresh_ash.1 6 11", "fresh_ash.2 40", "fresh_ash.3 7 14", "fresh_beast.1 6 11", "fresh_beast.2 40", "fresh_beast.3 7 14", "fresh_bronze.1 6 11", "fresh_bronze.2 40", "fresh_bronze.3 7 14", "fresh_butoh.1 6 11", "fresh_butoh.2 40", "fresh_butoh.3 7 14", "fresh_body.1 6 11", "fresh_body.2 40", "fresh_body.3 7 14", "fresh_imitation.1 6 11", "fresh_imitation.2 40", "fresh_imitation.3 7 14", "fresh_cast:light:judgment 6 12", "fresh_cast:dice:dice_cup_shake 8 16", "fresh_cast:compass:compass_rose 10 30", "fresh_cast:cherry_blossom:magic_cherry_blossom_blizzard 30", "fresh_cast:world_tree:william_great_tree_mistilteinn 12 30", "fresh_cast:bone:bone_rain 40", "fresh_cast:barrier:barrier_cannon 6 12", "fresh_cast:ash:ash_soldiers 30", "fresh_cast:beast:beast_charge 6 12", "fresh_cast:bronze:sekke_magnum_cannonball 8 16", "fresh_cast:butoh:butoh_heel_stamp 8 16", "fresh_cast:body:body_compression 8 16"});
    private static int step = -1, take, pic, at;

    /** Every page of spell_arts.txt, cast for real, in its new look, from the eyes and from behind, and the same page in the old look right after it. Only with [trio:new_|was_]. A new magic needs no line here. */
    private static String[] withNewLooks(String[] all) {
        var takes = new java.util.ArrayList<>(java.util.Arrays.asList(all));
        for (String form : new String[]{"spirit_of_zephyr", "spirit_of_boreas", "spirit_of_euros", "spirit_of_notos", "saint_spirit_of_zephyr"}) for (String view : new String[]{"front:", "back:", "cast:"}) takes.add(view + "wind:" + form + " 40");      // the five worn forms of the wind spirit, and the arms before your own eyes: [trio:spirit_of]
        for (var row : com.newuniverse.nusmp.vfx.SpellArts.ROWS) if (row.page().indexOf('/') < 0)              // the look of one character needs that grimoire in the hand
            for (String view : new String[]{"new_cast:", "new_back:", "was_back:"}) takes.add(view + row.book().replaceFirst("^book_", "") + ":" + row.page() + (row.page().startsWith("ultimate_") ? " 40 74 92 101 112 122 135" : view.startsWith("was_") ? " 8 14 40" : " 3 8 14 26 40 90"));
        return takes.toArray(String[]::new);
    }

    /** Several games may share the takes ([shards:8]): this one's share. */
    private static boolean mine() {
        String part = System.getenv("CLIENTSHOT_PART"), parts = System.getenv("CLIENTSHOT_PARTS");
        return part == null || parts == null || part.isEmpty() || parts.isEmpty() || take % Integer.parseInt(parts) == Integer.parseInt(part);
    }

    private static void run(Minecraft mc, String... commands) { for (String c : commands) mc.player.connection.sendCommand(c); }

    /** A fresh target on its spot; the last real page may have thrown it away. */
    private static void target(Minecraft mc, boolean foe) { run(mc, "kill @e[type=!minecraft:player]", "summon minecraft:" + (foe ? "husk" : "villager") + " 200 -60 207 {NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Rotation:[180f,0f]}"); }

    private static void cast(Minecraft mc, String what) {
        if (what.contains(":")) { String[] w = what.split(":"); run(mc, w[2].contains("spirit_of_") ? "multiverse armour dress @s " + w[2] + " 5" : w[2].startsWith("ultimate_") ? "multiverse ultimatetest " + w[2] + " 100" : "anime_multiverse grimoire show @s " + w[1] + " " + w[2]); return; }
        String[] w = what.split("\\.");
        int part = w[1].charAt(0) - '0';
        VfxShape s = VfxShape.valueOf(switch (w[0]) { case "dark", "lightning" -> w[0].toUpperCase() + "FX_" + (part == 1 ? "CAST" : part == 2 ? "ZONE" : "BURST"); 
            case "earth" -> part == 1 ? "EARTH_CLAWS" : part == 2 ? "EARTHFAM_ZONE" : "EARTH_RAMPAGE"; case "poison" -> part == 2 ? "POISON_CURTAIN" : "POISON_BREATH"; case "shadow" -> "SHADOW_POOL";
            default -> w[0].toUpperCase() + "_FX" + part; });
        Vec3 foot = new Vec3(200, -60, 207), mid = foot.add(0, 0.98, 0);
        if (s == VfxShape.EARTH_CLAWS) { play(s, foot, foot.add(6.5, 1.6, 0), 36, 2.2f, 0); return; }                  // sent from the target to the caster's eye
        if (s == VfxShape.EARTH_RAMPAGE) { play(s, foot.add(9, 0, 0), foot.add(-3, 0, 0), 40, 1.2f, 0); return; }
        if (s == VfxShape.SHADOW_POOL && part == 3) { play(s, foot, foot.add(0, 1, 0), 40, 1.5f, 0); return; }
        switch (part) {
            case 1 -> play(s, foot.add(6.5, 1.35, 0), mid, 14, 1, w[0].equals("light") ? color(w) : 0, w.length > 2 ? w[2].charAt(0) - '0' : 77);
            case 2 -> play(s, foot, foot.add(0, 1, 0), 80, SolidSpells.wide(s, 3.4), color(w));
            default -> play(s, mid, mid, 24, 1, color(w));
        }
    }

    /** Transmutation's Flowering (1) and Quagmire (2) are told apart by their colour; Light's drawing is only for the Light book's own. */
    private static int color(String[] w) { return w[0].equals("light") ? 0xFFFFF2A8 : w.length < 3 ? 0 : w[2].equals("1") ? 0xFFFF9AD0 : 0xFFE0C080; }

    private static void play(VfxShape s, Vec3 from, Vec3 to, int ticks, float power, int color) { play(s, from, to, ticks, power, color, 77); }
    private static void play(VfxShape s, Vec3 from, Vec3 to, int ticks, float power, int color, long seed) { VfxManager.get().spawn(new VfxPayload(s.ordinal(), from, to, color, ticks, power, -1, seed)); }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s < 0) {
            run(mc, "clear @s", "effect clear @s", "kill @e[type=!minecraft:player]", "gamerule doMobSpawning false", "difficulty easy", "gamerule doDaylightCycle false", "gamerule animeMultiverseAdminSkillTest true", "tp @s 200 -60 200 0 4", "time set noon");
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1600, 900);
            mc.resizeDisplay();
            return 80;
        }
        if (s == 0) { target(mc, false); return 40; }
        String only = System.getenv("CLIENTSHOT_ONLY");
        while (pic == 0 && take < TAKES.length && (!mine() || (only == null ? TAKES[take].startsWith("new_") || TAKES[take].startsWith("was_") : !java.util.regex.Pattern.compile(only).matcher(TAKES[take]).find()))) take++;      // the new looks only when asked for: they alone fill the time
        if (take >= TAKES.length) { SolidSpells.setFlowing(true); com.newuniverse.nusmp.vfx.client.NewLooks.apply(); mc.options.setCameraType(CameraType.FIRST_PERSON); return 0; }
        String[] f = TAKES[take].split(" ");
        String what = f[0].replaceFirst("^((old|night|fresh|new|was)_)+", "");
        boolean real = what.contains(":"), zone = !real && what.split("\\.")[1].equals("2");
        if (pic == 0) {                                                                          // set the scene
            VfxManager.get().clear();
            SolidSpells.setFlowing(!f[0].startsWith("old_"));
            com.newuniverse.nusmp.vfx.SpellArts.show(f[0].startsWith("new_") ? com.newuniverse.nusmp.vfx.SpellArts.arts() : java.util.Set.of());
            if (p.isDeadOrDying()) { p.respawn(); ClientShot.closeScreen(mc); return 30; }                  // the page before killed the camera: back first, then the scene
            run(mc, f[0].startsWith("night_") ? "time set midnight" : "time set noon", "effect clear @s", "multiverse functions aim true", "execute in minecraft:overworld run tp @s " + (real ? "200 -60 200 0 " + (what.matches(".*:(frozen_ground|cage_of_infinite_hail|jotunns_ice_floe|thunderstorm_field|rising_salim)") ? 13 : 5)      // a field lies at the foe's feet, not behind it
                     : zone ? "200 -58 199.5 0 18" : "202.5 -60 201 0 4"));
            if (real) target(mc, what.endsWith(":soul_bind") || what.endsWith(":spike_snare") || what.endsWith(":unopening_red_room") || what.endsWith(":bubble_trap") || what.endsWith(":quicksand_tomb") || what.endsWith(":mist_prison") || what.endsWith(":ice_prison") || what.endsWith(":steel_coffin") || what.endsWith(":keyhole_prison") || what.endsWith(":grasping_hands") || what.endsWith("_smoke_prison") || what.endsWith(":coiling_serpent"));                                  // a binding is refused on a villager
            if (what.matches(".*:(permeating_strike|infinite_slash_equinox|demon_ice_shatter|sound_resonance|shadow_travel|imagination_manifestation|unite_gallus_call|curse_breaking_blood_cocoon|bone_regrowth|trap_squares|temple_shuffle|titan_form|rapid_barrage|pressure_point_jab|key_guard|gate_of_keys|door_step|sight_step|curse_transfer|curse_cleanse|grand_reversal|foe_swap|ailment_swap|aggro_switch)|.*cast:kotodama:.*")) {      // these want a foe close by, a full pool, a curse to lift or the board
                target(mc, true);
                run(mc, "gamemode creative @s", "skilltest refill @s", "execute as @e[type=minecraft:husk] run tp @s 200 -60 204 180 0", "summon minecraft:husk 203 -60 206 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]}", "execute in minecraft:overworld run tp @s 200 -60 200 0 " + (what.endsWith("_step") ? -4 : 5));
                if (what.matches(".*:(curse_transfer|curse_cleanse|ailment_swap|curse_breaking_blood_cocoon)")) run(mc, "effect give @s minecraft:weakness 30", "effect give @s minecraft:slowness 30");
                if (what.matches(".*:(trap_squares|temple_shuffle)")) run(mc, "anime_multiverse grimoire show @s game game_board");
            } else if (real) run(mc, "gamemode survival @s");
            mc.options.setCameraType(what.startsWith("back:") ? CameraType.THIRD_PERSON_BACK : what.startsWith("front:") ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
            if (zone) { run(mc, "gamemode creative @s"); p.getAbilities().flying = true; p.onUpdateAbilities(); }
            pic = 1; at = 0;
            return 25;
        }
        if (at == 0) cast(mc, what);
        else {
            ClientShot.shot(mc, "system_trio_" + (take < 10 ? "0" : "") + take + "_" + f[0].replace(':', '_').replace('.', '_') + "_t" + at);
            ClientShot.say("trio: " + f[0] + " at " + at + ", " + mc.getFps() + " frames a second");
            pic++;
        }
        if (pic >= f.length) { take++; pic = 0; return real ? 80 : 5; }      // a real page goes on working on the server
        int to = Integer.parseInt(f[pic]), wait = to - at;
        at = to;
        return wait;
    }
}

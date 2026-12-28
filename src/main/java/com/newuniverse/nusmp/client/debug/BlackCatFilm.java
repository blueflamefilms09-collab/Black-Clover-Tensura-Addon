package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.blackcat.BlackCat;
import com.newuniverse.nusmp.blackcat.BlackCatAwakening;
import com.newuniverse.nusmp.skill.BlackCatSkills;
import com.newuniverse.nusmp.vfx.SolidSpells;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

import java.io.File;

/** The Black Thunder Awakening (commit token [shot-blackcat-film]) the Black Thunder Fang ([shot-blackcat-fang]) the Blackbolt Step ([shot-blackcat-step]) the jumping lightning ([shot-blackcat-pounce]) Thunder Domain ([shot-blackcat-domain]) Cat Reflex ([shot-blackcat-reflex]) Shadow Prowl ([shot-blackcat-prowl]) Predator Mark ([shot-blackcat-mark]) Storm Charge ([shot-blackcat-storm]) Celestial Roar ([shot-blackcat-roar]) or the sword bond ([shot-blackcat-bond]) in the real game, every tick a picture in clientshot/film/NAME; the workflow joins them into videos. The game runs at 4 ticks a second meanwhile. CI only, client only. */
final class BlackCatFilm {
    private BlackCatFilm() {}

    /** name; time of the day; the camera beside the player (left, up, ahead), or "own" eyes; commands first, separated by a bar. */
    private static final boolean BITE = "blackcatfang".equals(System.getenv("CLIENTSHOT_SCENE")), DASH = "blackcatstep".equals(System.getenv("CLIENTSHOT_SCENE")), JUMP = "blackcatpounce".equals(System.getenv("CLIENTSHOT_SCENE")), DOMAIN = "blackcatdomain".equals(System.getenv("CLIENTSHOT_SCENE")), DODGE = "blackcatreflex".equals(System.getenv("CLIENTSHOT_SCENE")), PROWL = "blackcatprowl".equals(System.getenv("CLIENTSHOT_SCENE")), MARK = "blackcatmark".equals(System.getenv("CLIENTSHOT_SCENE")), STORM = "blackcatstorm".equals(System.getenv("CLIENTSHOT_SCENE")), ROAR = "blackcatroar".equals(System.getenv("CLIENTSHOT_SCENE")), BOND = "blackcatbond".equals(System.getenv("CLIENTSHOT_SCENE")), QUIET = BOND || ROAR || DODGE || PROWL || MARK || STORM, FIGHT = BITE || DASH || JUMP || DOMAIN || QUIET;
    private static final String FOE = "summon minecraft:%s ~ ~ ~3 {NoAI:1b,Silent:1b,Rotation:[180f,0f],Tags:[\"shot\"],attributes:[{id:\"minecraft:generic.max_health\",base:500}],Health:500f}";
    private static final String[][] FANG = {
            {"1_fang_own_eyes", "noon", "own", foe("husk")},
            {"2_fang_side_noon", "noon", "4.6 2.3 0.4", foe("husk")},
            {"3_fang_behind_night", "midnight", "-3.2 2.8 -2.6", foe("husk")},
            {"4_fang_spider", "noon", "4.6 2.3 0.4", foe("spider"), "tp @s ~ ~ ~ 0 25"},
            {"5_fang_ravager", "noon", "6.4 3.2 -0.5", foe("ravager")},
            {"6_fang_foe_runs", "noon", "5.5 2.8 -0.5", foe("husk")},
            {"7_fang_older_look", "noon", "4.6 2.3 0.4", foe("husk")}};
    private static String foe(String kind) { return String.format(FOE, kind); }
    private static String foe(String kind, String at) { return foe(kind).replace("~ ~ ~3", at); }
    private static final String[][] DASHES = {
            {"1_step_own_eyes", "noon", "own", foe("husk", "~0.75 ~ ~4.2"), foe("husk", "~-0.85 ~ ~6")},
            {"2_step_side_noon", "noon", "8 3 0.5", foe("husk", "~0.75 ~ ~4.2"), foe("husk", "~-0.85 ~ ~6")},
            {"3_step_behind_night", "midnight", "-3.4 2.6 -7", foe("husk", "~0.75 ~ ~4.2"), foe("husk", "~-0.85 ~ ~6")},
            {"4_step_looking_down", "noon", "7 3 -2", foe("spider", "~0.5 ~ ~3.5"), "tp @s ~ ~ ~ 0 70"},
            {"5_step_climbs_a_block", "noon", "8 3 0.5", "fill ~-3 ~ ~4 ~3 ~ ~12 minecraft:smooth_stone"},
            {"6_step_to_a_wall_own_eyes", "noon", "own", "fill ~-3 ~ ~4 ~3 ~ ~12 minecraft:air", "fill ~-4 ~ ~6 ~4 ~4 ~6 minecraft:smooth_stone"},
            {"7_step_in_the_air", "noon", "9 3 -1", "fill ~-4 ~ ~6 ~4 ~4 ~6 minecraft:air", "tp @s ~ ~4 ~ 0 -25"},
            {"8_step_older_look", "noon", "8 3 0.5", foe("husk", "~0.75 ~ ~4.2"), foe("husk", "~-0.85 ~ ~6")}};
    private static final String SWORD = "item replace entity @s weapon.mainhand with anime_multiverse:shishou", RESET = "multiverse shishou reset", POCKET = "item replace entity @s hotbar.1 with anime_multiverse:shishou", TWO = "~ ~ ~2.2";      // a sword from a command becomes the player's own when the world has none
    private static final String[][] JUMPS = {
            {"1_jump_side_noon", "noon", "5 2 0", foe("husk", TWO), foe("husk", "~0.3 ~ ~4.9")},
            {"2_jump_own_eyes", "noon", "own", foe("husk", TWO), foe("husk", "~2.2 ~ ~3.6")},
            {"3_sword_three_jumps_noon", "noon", "4.5 3.4 5", RESET, SWORD, foe("husk", TWO), foe("husk", "~2.6 ~ ~3.4"), foe("husk", "~-2.6 ~ ~3.6"), foe("spider", "~0.3 ~ ~5.6")},
            {"4_sword_three_jumps_night", "midnight", "-3.2 3 -3.5", RESET, SWORD, foe("husk", TWO), foe("husk", "~2.6 ~ ~3.4"), foe("husk", "~-2.6 ~ ~3.6"), foe("husk", "~0.3 ~ ~5.6")},
            {"5_storm_charge_let_go", "noon", "4.5 2 -0.5", foe("husk", "~ ~ ~2.8")},
            {"6_storm_charge_own_eyes", "noon", "own", foe("husk", "~ ~ ~2.8")},
            {"7_jump_to_a_ravager", "noon", "6.5 3 0", foe("husk", TWO), foe("ravager", "~ ~ ~5")},
            {"8_jump_older_look", "noon", "5 2 0", foe("husk", TWO), foe("husk", "~0.3 ~ ~4.9")}};
    private static final String ONE = foe("husk", "~-0.8 ~ ~5"), OTHER = foe("husk", "~5.5 ~ ~2.5"), THIRD = foe("husk", "~-3 ~ ~-5.5");
    private static final String[][] DOMAINS = {
            {"1_domain_opens", "noon", "14 9 -6", ONE, OTHER, THIRD},
            {"2_domain_own_eyes", "noon", "own", ONE, foe("husk", "~3 ~ ~7")},
            {"3_domain_night", "midnight", "11 5 -9", ONE, OTHER, THIRD},
            {"4_domain_runs_over_a_hill", "noon", "16 9 -4", "fill ~-14 ~ ~8 ~14 ~ ~30 minecraft:grass_block", "fill ~-14 ~1 ~13 ~14 ~1 ~30 minecraft:grass_block", "fill ~-14 ~2 ~17 ~14 ~2 ~30 minecraft:grass_block"},
            {"5_domain_low_roof", "noon", "7 2 -5", "fill ~-14 ~ ~8 ~14 ~2 ~30 minecraft:air", "fill ~-13 ~4 ~-13 ~13 ~4 ~13 minecraft:smooth_stone", ONE},
            {"6_domain_ravager", "noon", "9 5 -5", "fill ~-13 ~4 ~-13 ~13 ~4 ~13 minecraft:air", foe("ravager", "~ ~ ~5")},
            {"7_storm_charge_own_eyes", "noon", "own", foe("husk", "~ ~ ~2.8")},
            {"8_domain_older_look", "noon", "14 9 -6", ONE, OTHER, THIRD}};
    private static final String NEAR = foe("husk", "~ ~ ~2.1"), BLADE = "item replace entity @e[tag=shot] weapon.mainhand with minecraft:iron_sword", CLEAR = "fill ~-6 ~ ~-6 ~6 ~4 ~6 minecraft:air";
    private static final String[][] DODGES = {
            {"1_reflex_side_noon", "noon", "4.6 2 0.6", NEAR, BLADE},
            {"2_reflex_own_eyes", "noon", "own", NEAR, BLADE},
            {"3_reflex_night", "midnight", "-3.6 2.2 -2.2", NEAR, BLADE},
            {"4_reflex_the_cat_walks_away", "noon", "5.5 2.6 0", NEAR, BLADE},
            {"5_reflex_in_a_corridor_own_eyes", "noon", "own", "fill ~-1 ~ ~-3 ~-1 ~2 ~5 minecraft:smooth_stone", "fill ~1 ~ ~-3 ~1 ~2 ~5 minecraft:smooth_stone", NEAR, BLADE},
            {"6_reflex_on_a_step", "noon", "4.6 2 0.6", CLEAR, "fill ~-3 ~ ~-3 ~3 ~ ~ minecraft:smooth_stone", "tp @s ~ ~1 ~", foe("husk", "~ ~ ~2.1"), BLADE},
            {"7_reflex_ravager_own_eyes", "noon", "own", CLEAR, foe("ravager", "~ ~ ~3")},
            {"8_reflex_older_look", "noon", "4.6 2 0.6", NEAR, BLADE}};
    private static final String[][] PROWLS = {
            {"1_prowl_side_noon", "noon", "4.6 2.6 -0.6", NEAR},
            {"2_prowl_own_eyes", "noon", "own", NEAR},
            {"3_prowl_night", "midnight", "-4.2 2.6 -2.6", NEAR},
            {"4_prowl_the_cat_walks_away", "noon", "5.5 2.6 0"},
            {"5_prowl_low_roof_and_wall", "noon", "4.2 1.7 -0.6", "fill ~-3 ~3 ~-3 ~3 ~3 ~3 minecraft:smooth_stone", "fill ~-3 ~ ~3 ~3 ~2 ~3 minecraft:smooth_stone", NEAR},
            {"6_prowl_on_a_step", "noon", "4.6 2 0.6", CLEAR, "fill ~-3 ~ ~-3 ~3 ~ ~ minecraft:smooth_stone", "tp @s ~ ~1 ~", foe("husk", "~ ~-1 ~2.1")},
            {"7_prowl_ravager", "noon", "6.4 3.2 -0.5", CLEAR, foe("ravager", "~ ~ ~2.9")},
            {"8_prowl_older_look", "noon", "4.6 2.6 -0.6", NEAR}};
    private static final String[][] MARKS = {
            {"1_mark_side_then_the_foe_dies", "noon", "4.2 2.2 -1.2", NEAR},
            {"2_mark_own_eyes", "noon", "own", NEAR},
            {"3_mark_night", "midnight", "-3.6 2.2 -1.6", NEAR},
            {"4_mark_lost_to_another_foe", "noon", "5 2.6 -2.6", NEAR, foe("husk", "~-3 ~ ~2.1")},
            {"5_mark_behind_a_low_wall", "noon", "4.4 2 0.6", "fill ~1 ~ ~-1 ~1 ~ ~4 minecraft:smooth_stone", NEAR},
            {"6_mark_spider_own_eyes", "noon", "own", CLEAR, foe("spider", "~ ~ ~2.1"), "tp @s ~ ~ ~ 0 25"},
            {"7_mark_ravager", "noon", "6.4 3.2 -2.5", foe("ravager", "~ ~ ~2.9")},
            {"8_mark_runs_out_own_eyes", "noon", "own", NEAR},
            {"9_mark_older_look", "noon", "4.2 2.2 -1.2", NEAR}};
    private static final String[][] STORMS = {
            {"1_storm_runs_from_behind", "noon", "behind"},
            {"2_storm_runs_own_eyes", "noon", "own"},
            {"3_storm_hit_side", "noon", "4.6 2.4 -2.2", NEAR},
            {"4_storm_hit_own_eyes", "noon", "own", NEAR},
            {"5_storm_hit_night", "midnight", "-4.2 2.4 -2.4", NEAR},
            {"6_storm_swims", "noon", "behind"},
            {"7_storm_glides", "noon", "behind", "item replace entity @s armor.chest with minecraft:elytra", "tp @s ~ ~60 ~ 0 0"},
            {"8_storm_hit_ravager", "noon", "6.4 3.2 -2.5", foe("ravager", "~ ~ ~2.9")},
            {"9_storm_older_look", "noon", "4.6 2.4 -2.2", NEAR}};
    private static final String LEFT = foe("husk", "~1.9 ~ ~4.8"), RIGHT = foe("husk", "~-1.7 ~ ~3.6"), FAR = foe("husk", "~0.2 ~ ~6.8"), BACK = foe("husk", "~-3.6 ~ ~-1.6");
    private static final String[][] ROARS = {
            {"1_roar_from_behind_noon", "noon", "4.5 3.6 -8", LEFT, RIGHT, FAR, BACK},
            {"2_roar_own_eyes", "noon", "own", LEFT, RIGHT, FAR, BACK},
            {"3_roar_front_night", "midnight", "-5 3 11", LEFT, RIGHT, FAR, BACK},
            {"4_roar_low_roof", "noon", "5 1.7 -4", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:smooth_stone", LEFT, RIGHT},
            {"5_roar_low_roof_own_eyes", "noon", "own", LEFT, RIGHT},
            {"6_roar_wall_ahead_own_eyes", "noon", "own", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:air", "fill ~-4 ~ ~5 ~4 ~5 ~5 minecraft:smooth_stone", foe("husk", "~1.2 ~ ~3")},
            {"7_roar_hill_and_the_foe_dies", "noon", "9 6 -7", "fill ~-4 ~ ~5 ~4 ~5 ~5 minecraft:air", "fill ~-14 ~ ~3 ~14 ~ ~14 minecraft:grass_block", "fill ~-14 ~1 ~6 ~14 ~1 ~14 minecraft:grass_block", foe("husk", "~1.5 ~1 ~4"), foe("husk", "~-1.5 ~2 ~7")},
            {"8_roar_looking_down_ravager_spider", "noon", "own", "fill ~-14 ~ ~3 ~14 ~1 ~14 minecraft:air", foe("ravager", "~2 ~ ~5.5"), foe("spider", "~-1.4 ~ ~3"), "tp @s ~ ~ ~ 0 25"},
            {"9_roar_older_look", "noon", "4.5 3.6 -8", LEFT, RIGHT, FAR, BACK}};
    private static final String[][] BONDS = {
            {"01_take_side", "noon", "-3 1.9 1.8", RESET, POCKET},
            {"02_take_own_eyes", "noon", "own", RESET, POCKET},
            {"03_twin_and_cross_side", "noon", "4.4 2.3 -1.6", RESET, SWORD, NEAR},
            {"04_twin_and_cross_own_eyes", "noon", "own", RESET, SWORD, NEAR},
            {"05_twin_and_cross_night", "midnight", "-4 2.4 -2.4", RESET, SWORD, NEAR},
            {"06_twin_called_back_spear", "noon", "3.4 2.2 4", RESET, "item replace entity @s weapon.mainhand with anime_multiverse:shishou[anime_multiverse:shishou_form=%SPEAR%]"},
            {"07_armour_front", "noon", "1.4 1.9 3.8", RESET, SWORD, "gamemode survival @s"},
            {"08_armour_own_eyes", "noon", "own", RESET, SWORD, "gamemode survival @s"},
            {"09_armour_swims", "noon", "3 1.9 1", RESET, SWORD, "gamemode survival @s"},
            {"10_blade_and_moons_side", "noon", "4.4 2.3 -1.6", RESET, SWORD, NEAR},
            {"11_blade_and_moons_own_eyes", "noon", "own", RESET, SWORD, NEAR},
            {"12_blade_and_moons_night", "midnight", "3 2.2 4.4", RESET, SWORD, NEAR},
            {"13_older_look", "noon", "4.4 2.3 -1.6", RESET, SWORD, NEAR},
            {"14_take_blade_awakened", "noon", "-3 1.9 1.8", RESET, POCKET}};
    private static final String[][] CLIPS = BOND ? BONDS : ROAR ? ROARS : STORM ? STORMS : MARK ? MARKS : PROWL ? PROWLS : DODGE ? DODGES : DOMAIN ? DOMAINS : JUMP ? JUMPS : DASH ? DASHES : BITE ? FANG : new String[][]{
            {"1_front_noon", "noon", "5.5 3.2 11"},
            {"2_behind_dusk", "13000", "4.5 3.4 -10"},
            {"3_own_eyes_noon", "noon", "own"},
            {"4_front_night", "midnight", "-5.5 3 11"},
            {"5_low_ceiling", "noon", "4 1.8 7", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:smooth_stone"},
            {"6_older_look", "noon", "5.5 3.2 11", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:air"}};
    private static final int BEFORE = 4, TICKS = DODGE ? 36 : PROWL ? 62 : MARK ? 104 : STORM ? 66 : ROAR ? 114 : BOND ? 70 : DASH || JUMP ? 56 : 116;
    private static int clip, t = -2;
    private static net.minecraft.world.phys.Vec3 stood;

    private static void run(Minecraft mc, Player p, String... commands) {
        ClientShot.onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); });
    }

    private static void press(Minecraft mc, Player p, int mode) {
        ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.BLACK_THUNDER.getId()).ifPresentOrElse(i -> BlackCatAwakening.press(sp, i, mode), () -> ClientShot.say("blackcatfilm: the player does NOT have the skill")));
    }

    /** A real blow at the nearest foe. The first one of a clip lets the Storm Charges go. */
    private static void blow(Minecraft mc, Player p) {
        ClientShot.onServer(mc, p, sp -> sp.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, sp.getBoundingBox().inflate(4), m -> m.getTags().contains("shot")).stream().min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(sp))).ifPresentOrElse(m -> {
            sp.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            sp.attack(m);
            ClientShot.say("blackcatfilm: blow with " + sp.getMainHandItem() + (com.newuniverse.nusmp.shishou.ShishouService.holding(sp) ? " (bonded)" : "") + ", hurt " + sp.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, sp.getBoundingBox().inflate(9), x -> x.hurtTime > 0).size());
        }, () -> ClientShot.say("blackcatfilm: HAS NO FOE")));
    }

    /** The scene [shot-blackcat-sounds]: every skill once at full speed, the second time round with the older look. The game writes what it plays into clientshot/heard.ogg; the log says what was asked for and what came of it. */
    private static final boolean LISTEN = "blackcatsounds".equals(System.getenv("CLIENTSHOT_SCENE"));
    private static final String[] HEAR = {"start", "run", "stop", "lash", "mark", "mark", "mark", "mark", "mark", "mark", "clear", "prowl", "ambush", "reflex", "roar", "awaken", "fight", "fight", "fight", "end",
            "sword", "take", "cast", "cross", "cast", "alone", "suit", "struck", "off", "sword", "take", "awaken", "fight", "fight", "end"};      // the second half: the sword bond
    private static int listen(Minecraft mc, Player p) {
        boolean old = clip >= HEAR.length;
        if (clip == 2 * HEAR.length) return -1;
        String what = HEAR[clip++ % HEAR.length];
        ClientShot.say("blackcatfilm: listen " + what + (old ? " (older look)" : ""));
        switch (what) {
            case "start" -> {
                if (!old) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.sound.PlaySoundEvent s) -> {
                    if (s.getOriginalSound().getLocation().getPath().startsWith("black_cat.")) ClientShot.say("blackcatfilm: sound " + s.getOriginalSound().getLocation().getPath() + " in the game " + SolidSpells.flowing());
                });
                ClientShot.closeScreen(mc);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                SolidSpells.setFlowing(!old);
                run(mc, p, "gamemode creative @s", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "difficulty normal", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 400 -60 400 0 0", "blackcat race @s 6");
                ClientShot.onServer(mc, p, BlackCat::calmForShot);
                return 160;
            }
            case "run", "stop" -> { boolean go = what.equals("run"); mc.options.keyUp.setDown(go); mc.options.keySprint.setDown(go); if (!go) run(mc, p, "tp @s ~ ~ ~ 0 0", NEAR); return go ? 130 : 20; }
            case "lash", "mark", "ambush", "fight" -> { blow(mc, p); return what.equals("mark") ? 20 : 40; }
            case "clear" -> { run(mc, p, "kill @e[tag=shot]"); return 40; }
            case "prowl" -> {
                run(mc, p, NEAR);
                ClientShot.onServer(mc, p, sp -> { BlackCat.readyForShot(sp); SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.SHADOW_PROWL.getId()).ifPresent(i -> com.newuniverse.nusmp.blackcat.BlackCatArts.prowl(sp, i)); });
                return 60;
            }
            case "reflex" -> { run(mc, p, "blackcat reflex @s"); return 50; }
            case "roar" -> { ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.CELESTIAL_ROAR.getId()).ifPresent(i -> com.newuniverse.nusmp.blackcat.BlackCatArts.roar(sp, i))); return 110; }
            case "sword" -> {
                p.getInventory().selected = 0;
                run(mc, p, "gamemode creative @s", RESET, POCKET, NEAR);
                ClientShot.onServer(mc, p, sp -> { BlackCat.calmForShot(sp); BlackCat.readyForShot(sp); });
                return 40;
            }
            case "take" -> { p.getInventory().selected = 1; return 60; }
            case "cast" -> { ClientShot.onServer(mc, p, sp -> { BlackCat.readyForShot(sp); com.newuniverse.nusmp.blackcat.BlackCatBond.swordCast(sp); }); return 40; }
            case "cross" -> { blow(mc, p); return 40; }
            case "alone", "off" -> { return 100; }
            case "suit" -> { run(mc, p, "kill @e[tag=shot]", "gamemode survival @s"); wound(mc, p); return 40; }
            case "struck" -> { run(mc, p, "damage @s 2 minecraft:mob_attack"); return 1; }
            case "awaken" -> { run(mc, p, foe("husk", "~2 ~ ~3.4")); press(mc, p, 0); return 130; }
            default -> { run(mc, p, "kill @e[tag=shot]"); if (clip == 2 * HEAR.length) SolidSpells.setFlowing(true); return 60; }
        }
    }

    /** A blow at a third of her health: the Sword Armour closes. */
    private static void wound(Minecraft mc, Player p) {
        ClientShot.onServer(mc, p, sp -> {
            sp.setInvulnerable(false);                                                       // the screenshot player is left immune; a real player is not
            sp.setHealth(sp.getMaxHealth() * 0.3f);
            float before = sp.getHealth();
            boolean hurt = sp.hurt(sp.damageSources().generic(), 2);
            ClientShot.say("blackcatfilm: armour " + (hurt ? "hurt" : "NOT hurt") + ", health " + before + " -> " + sp.getHealth() + " of " + sp.getMaxHealth() + ", " + sp.gameMode.getGameModeForPlayer() + ", invulnerable " + sp.getAbilities().invulnerable + " " + sp.isInvulnerable() + " " + sp.invulnerableTime);
        });
    }

    /** One step; returns the ticks to wait before the next one (0 = the very next tick), -1 when every clip is on disk. */
    static int next(Minecraft mc, Player p) {
        if (LISTEN) return listen(mc, p);
        if (clip >= CLIPS.length) { SolidSpells.setFlowing(true); mc.setCameraEntity(p); return -1; }
        String[] c = CLIPS[clip];
        if (t == -2) {
            ClientShot.closeScreen(mc);
            mc.setCameraEntity(p);
            mc.options.hideGui = !(BOND && c[2].equals("own"));                                        // without the gui the game does not draw the hand
            if (BOND) mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
            run(mc, p, "tick rate 20", "gamemode creative @s", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", FIGHT ? "difficulty normal" : "difficulty peaceful", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 400 -60 400 0 0", "blackcat race @s " + (DODGE ? 1 : PROWL ? 2 : MARK ? 3 : STORM ? 4 : ROAR ? 5 : 6), "time set " + c[1]);
            ClientShot.onServer(mc, p, BlackCat::calmForShot);
            if (!c[0].contains("storm_runs")) ClientShot.onServer(mc, p, BlackCat::readyForShot);                       // a run earns its own charges
            SolidSpells.setFlowing(!c[0].endsWith("older_look"));
            if (BOND) p.getInventory().selected = 0;
            boolean blade = c[0].contains("blade");
            if (blade || FIGHT && !QUIET && !c[0].endsWith("opens")) press(mc, p, 0);                                                       // the Fang needs the awakening; its storm is over before the clip begins
            t = -1;
            return clip == 0 ? 160 : blade || FIGHT && !QUIET ? 130 : 60;
        }
        if (t == -1) {
            for (int i = 3; i < c.length; i++) run(mc, p, c[i].replace("%SPEAR%", "" + com.newuniverse.nusmp.shishou.ShishouForms.SPEAR.ordinal()));
            if (BOND) run(mc, p, "kill @e[type=item]");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (c[2].equals("behind")) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            else if (!c[2].equals("own")) {
                String[] at = c[2].split(" ");
                double dx = Double.parseDouble(at[0]), dy = Double.parseDouble(at[1]), dz = Double.parseDouble(at[2]), look = FIGHT ? 1.4 : dy < 2 ? 1.5 : 2.9;
                double mid = BITE ? 2 : DASH ? 4 : JUMP ? 3 : QUIET ? 1 : 0;
                dz -= mid;                                                              // it looks at a place between the cat and the foe
                float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz)), pitch = (float) Math.toDegrees(Math.atan2(dy - look, Math.sqrt(dx * dx + dz * dz)));
                ArmorStand cam = new ArmorStand(mc.level, p.getX() + dx, p.getY() + dy - 1.7775, p.getZ() + dz + mid);
                cam.moveTo(cam.getX(), cam.getY(), cam.getZ(), yaw, pitch);
                cam.setYHeadRot(yaw);
                cam.yHeadRotO = yaw;
                cam.setOldPosAndRot();
                mc.setCameraEntity(cam);
            }
            run(mc, p, "tick rate 4");
            mc.gui.getChat().clearMessages(false);
            t = 0;
            return BOND ? 40 : JUMP ? 25 : 3;                                                              // time for the sword to know its wielder
        }
        if (DODGE && t == BEFORE - 2) ClientShot.onServer(mc, p, sp -> sp.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, sp.getBoundingBox().inflate(6)).forEach(m -> m.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true)));
        if (DODGE && t == BEFORE) run(mc, p, "blackcat reflex @s");
        if (c[0].endsWith("walks_away") && t > BEFORE + 6 && t < 30) run(mc, p, "tp @s ~0.06 ~ ~-0.13");
        if (PROWL && t == BEFORE) ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.SHADOW_PROWL.getId()).ifPresentOrElse(i -> com.newuniverse.nusmp.blackcat.BlackCatArts.prowl(sp, i), () -> ClientShot.say("blackcatfilm: the player does NOT have the skill")));
        if (PROWL && (t == 34 || t == 58)) ClientShot.say("blackcatfilm: " + c[0] + " at " + t + " invisible " + p.isInvisible());
        if (PROWL && t == 38 && !c[0].endsWith("walks_away")) blow(mc, p);
        if (ROAR && t == BEFORE) ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.CELESTIAL_ROAR.getId()).ifPresentOrElse(i -> com.newuniverse.nusmp.blackcat.BlackCatArts.roar(sp, i), () -> ClientShot.say("blackcatfilm: the player does NOT have the skill")));
        if (ROAR && t == BEFORE + 3) ClientShot.onServer(mc, p, sp -> ClientShot.say("blackcatfilm: " + c[0] + " held " + sp.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, sp.getBoundingBox().inflate(12), m -> m.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN) && m.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)).size()));
        if (ROAR && t == 60 && c[0].endsWith("foe_dies")) run(mc, p, "kill @e[tag=shot]");
        boolean suit = BOND && c[0].contains("armour");
        if (BOND && t == BEFORE) {
            if (c[0].contains("take")) p.getInventory().selected = 1;
            else if (c[0].contains("twin") || c[0].endsWith("older_look")) ClientShot.onServer(mc, p, com.newuniverse.nusmp.blackcat.BlackCatBond::swordCast);
            else if (suit) wound(mc, p);
        }
        if (suit && t == 50) run(mc, p, "damage @s 2 minecraft:mob_attack");
        if (BOND && (c[0].contains("cross") || c[0].endsWith("older_look")) && t == 40 || c[0].contains("blade") && !c[0].contains("take") && (t == 12 || t == 26 || t == 54)) blow(mc, p);
        boolean runs = c[0].contains("storm_runs");
        if (runs) { boolean go = t >= BEFORE && t < 124; mc.options.keyUp.setDown(go); mc.options.keySprint.setDown(go); }
        if (c[0].endsWith("swims") && t >= BEFORE) { p.setSprinting(true); p.setSwimming(true); p.setPose(net.minecraft.world.entity.Pose.SWIMMING); p.setDeltaMovement(0, 0, BOND ? 0 : 0.18); }
        if (c[0].endsWith("glides") && !p.isFallFlying()) { p.startFallFlying(); ClientShot.onServer(mc, p, sp -> sp.startFallFlying()); }
        if (STORM && t == 30 && c[0].contains("hit") || c[0].equals("9_storm_older_look") && t == 30) blow(mc, p);
        boolean runsOut = c[0].contains("runs_out");
        if (MARK && t >= BEFORE && t <= (runsOut ? 30 : 76) && (t - BEFORE) % 12 == 0) blow(mc, p);              // the first starts the count, the sixth closes the paw, the seventh only makes it flare
        if (MARK && t == 84 && c[0].endsWith("another_foe")) run(mc, p, "tp @s ~-3 ~ ~");
        if (MARK && t == 86 && c[0].endsWith("another_foe")) blow(mc, p);
        if (MARK && t == 88 && c[0].endsWith("foe_dies")) run(mc, p, "kill @e[tag=shot]");
        if (t == BEFORE && !QUIET) { stood = p.position(); if (JUMP || c[0].startsWith("7_storm")) blow(mc, p); else if (!DOMAIN || c[0].endsWith("opens")) press(mc, p, BITE ? 2 : DASH ? 1 : 0); }
        if (JUMP && t == BEFORE + 22) blow(mc, p);                                              // a second blow: the lightning of a real fight
        if (DASH && t == BEFORE + 3) ClientShot.say("blackcatfilm: " + c[0] + " moved " + p.position().subtract(stood) + ", hit " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(12), m -> m.hurtTime > 0).size());
        if (c[0].endsWith("over_a_hill") && t > BEFORE && t < 50) run(mc, p, "tp @s ~ " + (-60 + (p.getZ() > 416.7 ? 3 : p.getZ() > 412.7 ? 2 : p.getZ() > 407.7 ? 1 : 0)) + " ~0.3");
        if (DOMAIN && t == 60) ClientShot.say("blackcatfilm: " + c[0] + " struck " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(12)).stream().mapToInt(m -> Math.round(500 - m.getHealth())).sum());
        if (BITE && t == BEFORE + 2) {
            var foes = mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6));
            ClientShot.say("blackcatfilm: " + c[0] + (foes.isEmpty() ? " HAS NO FOE" : " foe " + foes.get(0).getType() + " health " + foes.get(0).getHealth()));
        }
        if (c[0].endsWith("foe_runs") && t > BEFORE + 6 && t < 70) run(mc, p, "execute as @e[tag=shot] at @s run tp @s ~0.09 ~ ~0.05 ~4 ~");
        File dir = new File(mc.gameDirectory, "clientshot/film/" + c[0]);
        dir.mkdirs();
        if ((!runsOut || t < 40 || t > 222) && (!suit || t < 70 || t > 196)) try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(new File(dir, String.format("f%04d.png", t)));
        } catch (java.io.IOException e) { ClientShot.say("blackcatfilm: frame failed " + e); }
        if (++t > (DOMAIN && !c[0].endsWith("opens") ? 60 : runsOut ? 250 : runs ? 150 : suit ? 224 : c[0].contains("called_back") ? 112 : TICKS)) { ClientShot.say("blackcatfilm: recorded " + c[0]); clip++; t = -2; }
        return 0;
    }
}

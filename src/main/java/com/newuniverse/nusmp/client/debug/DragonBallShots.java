package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.dragonballs.BallSet;
import com.newuniverse.nusmp.dragonballs.DbItems;
import com.newuniverse.nusmp.dragonballs.DbManager;
import com.newuniverse.nusmp.saiyan.SaiyanForms;
import com.newuniverse.nusmp.saiyan.SaiyanNet;
import com.newuniverse.nusmp.skill.DbSkill;
import com.newuniverse.nusmp.skill.rules.DbRules;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill.SkillType;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The Dragon Ball scene of the screenshot run (CLIENTSHOT_SCENE=dragonball, commit token [shot-dragonball]): Goku in all 14 forms and every attack, the Saiyan race, forms, techniques, armour and pages, the 15
 * character skills, both dragons. CLIENTSHOT_DB picks parts (goku, moves, saiyan, skills, dragon; default all). Debug only, client only.
 */
final class DragonBallShots {
    private DragonBallShots() {}

    /** True while a page of another mod is on purpose on the screen (the driver closes unknown screens). */
    static boolean keepScreen;

    private record Step(Consumer<Minecraft> run, int ticks) {}

    private static final List<Step> PLAN = new ArrayList<>();
    private static int at = -1;

    /** Where the player stands; he looks along +z. The ground of the flat test world is at y = -60. */
    private static final double X = 150.5, Y = -60, Z = 150.5;

    private static final String[] FORMS = {"base", "kaioken", "ss", "ss2", "ss3", "god", "blue", "blue_kaioken10", "blue_kaioken20", "universe_tree", "ui_sign", "ui_perfected", "ui_true", "ui_mastered"};

    /** move, the form he does it in (0..13), his warning in ticks. */
    private static final Object[][] MOVES = {
            {"meteor_combo", 0, 10}, {"ki_barrage", 0, 14}, {"solar_flare", 0, 30}, {"ki_disc", 0, 24}, {"kamehameha", 0, 36}, {"zanzoken_cage", 1, 40}, {"kaioken_burst", 1, 18}, {"instant_transmission", 2, 8},
            {"explosive_wave", 2, 22}, {"super_kamehameha", 3, 50}, {"dragon_fist", 4, 30}, {"spirit_bomb", 4, 120}, {"god_bind", 5, 26}, {"energy_landmine", 5, 30}, {"god_kamehameha", 6, 44},
            {"instant_kamehameha", 6, 30}, {"hakai", 6, 40}, {"kaioken_kamehameha", 7, 40}, {"kaioken_20_rush", 8, 20}, {"extreme_kamehameha", 9, 24}, {"universe_tree_ball", 9, 100}, {"silver_kamehameha", 11, 30},
            {"final_spirit_bomb", 13, 240}};

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        if (at < 0) plan(p);
        if (++at >= PLAN.size()) return 0;
        if (!keepChat) mc.gui.getChat().clearMessages(false);
        PLAN.get(at).run().accept(mc);
        return Math.max(1, PLAN.get(at).ticks());
    }

    // ---------------------------------------------------------------- the words of the plan
    private static void run(int wait, Consumer<Minecraft> what) { PLAN.add(new Step(what, wait)); }
    private static void shot(String name, int wait) { run(wait, mc -> ClientShot.shot(mc, "db_" + name)); }
    private static void cmd(int wait, String... commands) { run(wait, mc -> ClientShot.towerCmd(mc, mc.player, commands)); }
    private static void op(int wait, int op) { run(1, mc -> { mc.player.setXRot(0); mc.player.setYRot(0); mc.player.setYHeadRot(0); }); run(wait, mc -> PacketDistributor.sendToServer(new SaiyanNet.Action(op))); }

    /** A camera at (x, y, z) from the player's place that looks at (tx, ty, tz) from the player's place. */
    private static void cam(int wait, double x, double y, double z, double tx, double ty, double tz) {
        run(wait, mc -> {
            var c = new ArmorStand(mc.level, X + x, Y + y - 1.78, Z + z);
            Vec3 d = new Vec3(tx - x, ty - y, tz - z);
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
            c.setYRot(yaw); c.yRotO = yaw; c.setYHeadRot(yaw); c.yHeadRotO = c.yBodyRot = c.yBodyRotO = yaw;
            c.setXRot(pitch); c.xRotO = pitch;
            c.xo = c.xOld = c.getX(); c.yo = c.yOld = c.getY(); c.zo = c.zOld = c.getZ();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.setCameraEntity(c);
        });
    }

    /** The client keeps showing old armour until the server sends the inventory again. */
    private static void resync() { run(10, mc -> ClientShot.serverResync(mc, mc.player)); }

    private static void ownView(int wait, CameraType type) { run(wait, mc -> { mc.setCameraEntity(mc.player); mc.options.setCameraType(type); }); }

    private static void plan(Player p) {
        String parts = System.getenv("CLIENTSHOT_DB");
        List<String> on = List.of((parts == null || parts.isBlank() ? "goku,moves,saiyan,skills,dragon" : parts).split(","));
        run(60, mc -> {
            mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
            mc.options.hideGui = true;
            mc.options.fov().set(60);
            ClientShot.closeScreen(mc);
        });
        cmd(100, "difficulty easy", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule sendCommandFeedback false", "time set noon", "gamemode creative @s", "clear @s",
                "kill @e[type=!minecraft:player]", "tp @s " + X + " " + Y + " " + Z + " 0 0");
        if (on.contains("goku")) goku();
        if (on.contains("moves")) moves();
        if (on.contains("goku") || on.contains("moves")) cmd(40, "multiverse goku_boss clear", "kill @e[type=!minecraft:player]");
        if (on.contains("saiyan")) saiyan();
        if (on.contains("skills")) skills();
        if (on.contains("dragon")) dragon();
        if (on.contains("wish")) wish();
        if (on.contains("evolve")) evolve();
    }

    // ---------------------------------------------------------------- Goku
    private static String goku(double z) { return "multiverse goku_boss spawn " + X + " " + Y + " " + (Z + z); }

    private static void goku() {
        cmd(60, goku(10));
        cam(20, 1.2, 1.7, 6.2, 0, 1.1, 10);
        for (int i = 0; i < FORMS.length; i++) {
            cmd(34, "multiverse goku_boss form " + i);
            shot("form_" + two(i) + "_" + FORMS[i], 2);
        }
        cmd(40, "time set midnight", "multiverse goku_boss form 6");
        shot("form_night_blue", 2);
        cmd(40, "multiverse goku_boss form 13");
        shot("form_night_mastered", 2);
        cmd(20, "time set noon");
    }

    private static void moves() {
        for (Object[] m : MOVES) {
            String n = "move_" + m[0] + "_";
            int wind = (int) m[2];
            cmd(30, "multiverse goku_boss clear", "kill @e[type=!minecraft:player]", "tp @s " + X + " " + Y + " " + Z + " 0 0");
            boolean near = m[0].equals("meteor_combo") || m[0].equals("kaioken_burst") || m[0].equals("dragon_fist") || m[0].equals("kaioken_20_rush");
            cmd(20, goku(near ? 4 : 12), "multiverse goku_boss form " + m[1]);
            boolean hit = m[0].equals("dragon_fist") || m[0].equals("god_bind") || m[0].equals("extreme_kamehameha");             // these show their effect only on someone he can hurt
            cmd(3, hit ? "gamemode survival @s" : "gamemode creative @s", "effect give @s minecraft:resistance 30 3 true", "effect give @s minecraft:instant_health 1 9 true");
            if (wind > 90) cam(10, -20, 9, 0, 0, 6, 6);
            else if (m[0].equals("kamehameha") || m[0].equals("solar_flare") || m[0].equals("ki_disc")) cam(10, -5, 2.2, 8, 0, 1.3, 11.5);   // close: his pose
            else if (m[0].equals("dragon_fist")) cam(10, -15, 4, 0, 0, 4, 2);                                                       // the dragon climbs
            else cam(10, -11, 3.2, 3, 0, 1.6, 6);
            cmd(Math.max(4, wind * 2 / 3), "multiverse goku_boss cast " + m[0]);
            shot(n + "1_tell", Math.max(4, wind - Math.max(4, wind * 2 / 3)) + 4);
            shot(n + "2_release", 7);
            shot(n + "3_hit", 12);
            shot(n + "4_after", 30);
        }
    }

    // ---------------------------------------------------------------- the player as a Saiyan
    private static void saiyan() {
        cmd(60, "gamemode creative @s", "tp @s " + X + " " + Y + " " + Z + " 0 0", "saiyan race @s on", "saiyan awaken @s", "saiyan ultimate @s goku", "saiyan unlock @s all", "saiyan bp @s set 1000000", "saiyan prodigy grant @s");
        cmd(5, "clear @s");
        resync();
        ownView(20, CameraType.THIRD_PERSON_FRONT);     // not cam(): in first person the mod hides the own hair and tail
        shot("saiyan_00_base", 2);
        cmd(10, "saiyan form " + SaiyanForms.ALL.get(0).id());
        op(90, SaiyanNet.OP_FORM_TOGGLE);
        for (int i = 0; i < SaiyanForms.ALL.size(); i++) {
            shot("saiyan_form_" + two(i) + "_" + SaiyanForms.ALL.get(i).id(), 2);
            op(90, SaiyanNet.OP_FORM_NEXT);
        }
        ownView(20, CameraType.THIRD_PERSON_BACK);
        shot("saiyan_form_last_back", 2);
        op(20, SaiyanNet.OP_FORM_TOGGLE);
        cmd(20, "skilltest refill @s", "skilltest cooldowns @s", "effect clear @s", "summon minecraft:husk " + X + " " + Y + " " + (Z + 4) + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f],Health:1000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000.0}]}");   // these two only lock on a real foe
        cam(10, -9, 2.8, 2, 0, 1.4, 3);
        cmd(60, "saiyan tree set @s primal_king");      // the step that opens Dragon Fist
        tech("dragon_fist", SaiyanNet.OP_DRAGON);
        cmd(10, "tp @s " + X + " " + Y + " " + Z + " 0 0");
        tech("god_bind", SaiyanNet.OP_BIND);
        cmd(60, "saiyan tree set @s saiyan");
        cmd(100, "kill @e[type=minecraft:husk]", "summon minecraft:iron_golem " + X + " " + Y + " " + (Z + 10) + " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
        cmd(20, "skilltest refill @s", "skilltest cooldowns @s", "effect clear @s");
        cam(10, -9, 2.8, 2, 0, 1.4, 5);
        tech("blast", SaiyanNet.OP_BLAST);
        tech("barrage", SaiyanNet.OP_BARRAGE);
        op(30, SaiyanNet.OP_KAME_START);
        shot("tech_kamehameha_0_charge", 10);
        tech("kamehameha", SaiyanNet.OP_KAME_RELEASE);
        tech("barrier", SaiyanNet.OP_BARRIER);
        op(50, SaiyanNet.OP_SPIRIT_START);
        shot("tech_spirit_bomb_0_gather", 30);
        tech("spirit_bomb", SaiyanNet.OP_SPIRIT_RELEASE);
        cmd(20, "kill @e[type=!minecraft:player]", "tp @s " + X + " " + Y + " " + Z + " 0 0", "item replace entity @s armor.head with anime_multiverse:saiyan_alloy_scouter",
                "item replace entity @s armor.chest with anime_multiverse:saiyan_alloy_battle_armor", "item replace entity @s armor.legs with anime_multiverse:saiyan_alloy_waist_guard",
                "item replace entity @s armor.feet with anime_multiverse:saiyan_alloy_greaves", "item replace entity @s weapon.mainhand with anime_multiverse:ruyi_power_pole");
        resync();
        ownView(30, CameraType.THIRD_PERSON_FRONT);
        shot("saiyan_armour_front", 2);
        ownView(20, CameraType.THIRD_PERSON_BACK);
        shot("saiyan_armour_back", 2);
        ownView(5, CameraType.FIRST_PERSON);
        cmd(5, "gamemode survival @s");
        run(40, mc -> mc.options.hideGui = false);
        shot("saiyan_hud", 2);
        run(60, mc -> { keepScreen = true; ClientShot.skillPage(mc, SkillType.INTRINSIC, "saiyan_prodigy"); });
        shot("page_saiyan_prodigy", 2);
        for (String step : List.of("saiyan", "true_legendary", "ultra_ego_saiyan", "beast_saiyan")) {      // the race tree: the status menu on four of its steps
            run(5, mc -> ClientShot.closeScreen(mc));
            cmd(60, "saiyan tree set @s " + step);
            run(60, mc -> ClientShot.onServer(mc, mc.player, com.newuniverse.nusmp.saiyan.SaiyanProdigyHub::status));
            shot("status_" + step, 2);
        }
        run(20, mc -> {
            String[] items = {"dragon_radar", "ruyi_power_pole", "capsule_case_charm", "capsule_corp_capsule_case", "half_senzu_bean_charm", "seven_dragon_balls_of_shenron", "saiyan_alloy_ingot"};
            var inv = mc.player.getInventory();
            for (int i = 0; i < items.length; i++) inv.items.set(9 + i, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", items[i]))));
            for (int s = 1; s <= 7; s++) { inv.items.set(17 + s, new ItemStack(DbItems.ball(BallSet.values()[0], s))); inv.items.set(26 + s, new ItemStack(DbItems.ball(BallSet.values()[1], s))); }
            mc.setScreen(new InventoryScreen(mc.player));
        });
        shot("items_inventory", 2);
        run(10, mc -> { keepScreen = false; ClientShot.closeScreen(mc); mc.options.hideGui = true; });
        cmd(20, "gamemode creative @s", "clear @s");
        for (String step : List.of("saiyan", "elite_saiyan", "super_saiyan_blood", "primal_saiyan", "primal_king", "half_saiyan")) {      // the tails, one look a step
            cmd(50, "saiyan tree set @s " + step);
            cam(20, -1.8, 1.6, -2.6, 0, 0.8, 0);
            shot("tail_" + step, 2);
        }
        cmd(20, "kill @e[type=!minecraft:player]", "tp @s " + X + " " + Y + " " + Z + " 0 0", "gamemode creative @s");
        for (var sig : com.newuniverse.nusmp.skill.SaiyanSignatureSkill.SIGNATURES) {      // every signature move, cast through the skill itself (creative: free)
            cam(5, -9, 2.8, 2, 0, 1.4, 5);
            cmd(20, "kill @e[type=minecraft:husk]", "kill @e[type=minecraft:item]", "summon minecraft:husk " + X + " " + Y + " " + (Z + 10) + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f],Health:1000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000.0}]}");
            run(2, mc -> ClientShot.onServer(mc, mc.player, sp -> {
                var skill = com.newuniverse.nusmp.skill.SaiyanSignatureSkill.ALL.get(sig.id()).get();
                skill.onPressed(skill.createDefaultInstance(), sp, 0, 0);
            }));
            shot(sig.id() + "_1", 5);
            shot(sig.id() + "_2", 60);
        }
        ownView(5, CameraType.FIRST_PERSON);
    }

    private static void tech(String name, int op) {
        op(name.equals("blast") ? 1 : 6, op);
        shot("tech_" + name + "_1", name.equals("blast") ? 2 : 8);
        shot("tech_" + name + "_2", 12);
        shot("tech_" + name + "_3", 40);
    }

    // ---------------------------------------------------------------- the 15 character skills: the first four moves of each Ultimate
    private static void skills() {
        cmd(20, "gamemode creative @s", "kill @e[type=!minecraft:player]", "tp @s " + X + " " + Y + " " + Z + " 0 0");
        cam(10, -9, 2.8, 2, 0, 1.4, 5);
        for (DbRules.Spec s : DbRules.SPECS) {
            cmd(10, "multiverse dragonball give @s " + s.id() + " ultimate");
            for (int i = 0; i < Math.min(4, s.actives().size()); i++) {
                int mode = i;
                cmd(8, "skilltest refill @s", "skilltest cooldowns @s", "kill @e[type=!minecraft:player]", "summon minecraft:iron_golem " + X + " " + Y + " " + (Z + 9) + " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,DeathLootTable:\"minecraft:empty\",Rotation:[180f,0f]}");
                run(6, mc -> ClientShot.onServer(mc, mc.player, sp -> {
                    sp.teleportTo(X, Y, Z);
                    SkillAPI.getSkillsFrom(sp).getLearnedSkills().stream().filter(x -> x.getSkill() instanceof DbSkill d && d.isUltimate() && d.spec().id().equals(s.id())).findFirst()
                            .ifPresentOrElse(x -> { x.setMastery(x.getMaxMastery()); sp.setShiftKeyDown(s.actives().get(mode).crouch()); x.getSkill().onPressed(x, sp, 0, mode); sp.setShiftKeyDown(false); }, () -> ClientShot.say("dragonball: no skill " + s.id()));
                }));
                shot("skill_" + s.id() + "_" + i + "_" + s.actives().get(i).id() + "_1", 8);
                shot("skill_" + s.id() + "_" + i + "_" + s.actives().get(i).id() + "_2", 26);
            }
        }
        cmd(20, "kill @e[type=!minecraft:player]");
    }

    // ---------------------------------------------------------------- the dragons
    private static void dragon() {
        for (BallSet set : BallSet.values()) {
            String n = "dragon_" + set.id() + "_";
            cmd(40, "clear @s", "gamemode creative @s", "time set noon", "tp @s " + X + " " + Y + " " + Z + " 0 -20", "multiverse dragonballs unlock " + set.id());
            cam(20, -26, 9, 0, 0, 9, 14);
            shot(n + "0_before", 2);
            run(3, mc -> ClientShot.onServer(mc, mc.player, sp -> {
                for (int s = 1; s <= 7; s++) sp.getInventory().add(new ItemStack(DbItems.ball(set, s)));
                var no = DbManager.trySummon(sp, set);
                if (no != null) ClientShot.say("dragonball: no dragon: " + no.getString());
            }));
            shot(n + "1_start", 12);
            shot(n + "2_half", 30);
            shot(n + "3_side", 20);
            cam(20, 0, 5, -8, 0, 11, 16);
            shot(n + "4_front", 2);
            cam(20, 3, 13, 6, 0, 15, 16);
            shot(n + "5_head", 2);
            run(40, mc -> { mc.setCameraEntity(mc.player); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; mc.options.chatVisibility().set(ChatVisiblity.FULL); });
            cmd(20, "multiverse dragonballs say @s help");
            shot(n + "6_menu_own_view", 2);
            run(5, mc -> { mc.options.hideGui = true; mc.options.chatVisibility().set(ChatVisiblity.HIDDEN); });
            cam(10, -26, 9, 0, 0, 9, 14);
            cmd(4, "multiverse dragonballs end " + set.id());
            shot(n + "7_leaving", 20);
            shot(n + "8_gone", 40);
        }
    }

    // ---------------------------------------------------------------- the branch wish, spoken in the chat to both dragons (CLIENTSHOT_DB=wish)
    private static void wish() {
        cmd(60, "gamemode creative @s", "clear @s", "tp @s " + X + " " + Y + " " + Z + " 0 0", "multiverse dragonballs unlock super", "saiyan tree set @s elite_saiyan");
        summon(BallSet.SUPER);
        say("I wish to become a primal saiyan", "0_too_early_refused", "elite_saiyan");
        cmd(100, "saiyan tree set @s primal_king");
        cmd(20, "skilltest refill @s", "skilltest cooldowns @s", "saiyan form super_saiyan_4");
        op(50, SaiyanNet.OP_FORM_TOGGLE);
        say("I wish to become a primal king saiyan", "1_same_refused", "primal_king");
        say("I wish to become a divine saiyan", "2_lower_tier_refused", "primal_king");
        say("I wish to become an ultra ego saiyan", "3_ultra_ego", "ultra_ego_saiyan");
        say("Make me a true legendary saiyan", "4_true_legendary", "true_legendary");
        say("Turn me into a beast saiyan", "5_beast", "beast_saiyan");
        say("I want to be an ultra instinct saiyan", "6_ultra_instinct", "ultra_instinct_saiyan");
        say("Make me a primal king", "7_back_to_primal_king", "primal_king");
        run(5, mc -> keepChat = false);
        cmd(60, "multiverse dragonballs end super");
        // Earth's Shenron, in survival: three wishes, and two refusals that must not use one up
        cmd(100, "clear @s", "gamemode survival @s", "multiverse dragonballs unlock earth");
        for (int i = 1; i <= 10; i++) {          // the stale number came and went with the tick it fell on, so ask often
            cmd(9 + i % 4, "saiyan tree set @s " + (i % 3 == 0 ? "ultra_ego_saiyan" : "primal_king"));
            health("race set " + i);
        }
        cmd(40, "saiyan tree set @s primal_king");
        summon(BallSet.EARTH);
        say("I wish to become a primal king saiyan", "earth_1_same_refused", "primal_king");
        say("I wish to become a divine saiyan", "earth_2_lower_tier_refused", "primal_king");
        say("Make me an ultra ego", "earth_3_ultra_ego", "ultra_ego_saiyan");
        say("Turn me into a beast saiyan", "earth_4_beast", "beast_saiyan");
        say("Make me a primal king", "earth_5_back_to_primal_king", "primal_king");
        run(5, mc -> keepChat = false);
        cmd(20, "multiverse dragonballs end earth", "gamemode creative @s");
    }

    /** The server's health next to the one on the screen; they must agree. */
    private static void health(String what) {
        run(5, mc -> { float seen = mc.player.getHealth(); ClientShot.onServer(mc, mc.player, sp -> ClientShot.say("health " + (Math.abs(sp.getHealth() - seen) <= 1 + sp.getMaxHealth() * 0.02f ? "PASS " : "FAIL ") + what + ": server " + sp.getHealth() + " / " + sp.getMaxHealth() + ", screen " + seen)); });
    }

    // ---------------------------------------------------------------- the Saiyan Blood Vial and every evolution of the tree, asked as Tensura's menu asks (CLIENTSHOT_DB=evolve)
    private static void evolve() {
        cmd(40, "gamemode survival @s", "clear @s", "tp @s " + X + " " + Y + " " + Z + " 0 0");
        human();
        for (int i = 1; i <= 2; i++) {          // the second vial finds a Saiyan: refused and kept
            int want = i - 1;
            run(20, mc -> ClientShot.onServer(mc, mc.player, sp -> { sp.getInventory().clearContent(); sp.getInventory().setItem(sp.getInventory().selected, new ItemStack(com.newuniverse.nusmp.saiyan.SaiyanItems.BLOOD_VIAL.get())); }));
            run(40, mc -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND));
            run(5, mc -> ClientShot.onServer(mc, mc.player, sp -> { int left = sp.getMainHandItem().getCount(); ClientShot.say("vial " + (left == want ? "PASS " : "FAIL ") + "use " + (want + 1) + ": " + left + " left"); }));
            wishShot("vial_" + i, "saiyan");
        }
        ask("elite_saiyan", false);
        wishShot("evolve_too_early", "saiyan");
        human();
        for (String step : List.of("saiyan", "elite_saiyan", "super_saiyan_blood", "primal_saiyan", "primal_king")) evolveTo(step);
        cmd(40, "saiyan tree set @s super_saiyan_blood");
        for (String step : List.of("legendary_saiyan", "true_legendary")) evolveTo(step);
        cmd(40, "saiyan tree set @s super_saiyan_blood");
        for (String step : List.of("divine_saiyan", "ultra_instinct_saiyan")) evolveTo(step);
        cmd(40, "saiyan tree set @s divine_saiyan");
        evolveTo("ultra_ego_saiyan");
        cmd(40, "saiyan tree set @s half_saiyan");
        human();
        for (String step : List.of("half_saiyan", "hidden_potential_saiyan", "beast_saiyan")) evolveTo(step);
        cmd(20, "gamemode creative @s");
    }

    private static void human() {
        run(40, mc -> ClientShot.onServer(mc, mc.player, sp -> io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(sp).setRace(net.minecraft.resources.ResourceLocation.parse("tensura:human"), false)));
        health("human");
    }

    private static void evolveTo(String step) {
        ask(step, true);
        wishShot("evolve_" + step, step);
    }

    /** The request of the evolution screen's button; {@code ready} first fills the deeds, the EP and True Hero. */
    private static void ask(String step, boolean ready) {
        if (ready) {
            run(20, mc -> ClientShot.onServer(mc, mc.player, sp -> {
                io.github.manasmods.tensura.util.EnergyHelper.setBaseMaxEP(sp, 5_000_000);
                io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(sp).setTrueHero(true);
            }));
            cmd(20, "saiyan tree fill @s");
        }
        run(50, mc -> io.github.manasmods.manascore.race.api.RaceAPI.raceEvolutionPacket(com.newuniverse.nusmp.saiyan.SaiyanRaces.id(step)));
    }

    private static void summon(BallSet set) {
        run(60, mc -> ClientShot.onServer(mc, mc.player, sp -> {
            for (int i = 1; i <= 7; i++) sp.getInventory().add(new ItemStack(DbItems.ball(set, i)));
            var no = DbManager.trySummon(sp, set);
            if (no != null) ClientShot.say("wish FAIL: no dragon: " + no.getString());
        }));
    }

    /** The wish scene keeps the dragon's answers on the screen for its pictures. */
    private static boolean keepChat;

    private static void say(String words, String shot, String step) {
        run(50, mc -> { mc.gui.getChat().clearMessages(false); keepChat = true; mc.player.connection.sendChat(words); });
        wishShot(shot, step);
    }

    /** Logs PASS or FAIL (the race and exactly its own skills), then a picture of the chat and one of the back (the tail). */
    private static void wishShot(String name, String step) {
        health(name);
        run(5, mc -> ClientShot.onServer(mc, mc.player, sp -> {
            var race = io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(sp).getRace();
            String now = race.isPresent() ? race.get().getRaceId().getPath() : "none";
            var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp);
            var want = new java.util.TreeSet<String>();
            for (var l : List.of(com.newuniverse.nusmp.skill.SaiyanMoveSkill.upTo(step), com.newuniverse.nusmp.skill.SaiyanSignatureSkill.upTo(step), com.newuniverse.nusmp.skill.SaiyanTraitSkills.upTo(step)))
                for (var k : l) want.add(k.getRegistryName().getPath());
            var have = new java.util.TreeSet<String>();
            for (var m : List.of(com.newuniverse.nusmp.skill.SaiyanMoveSkill.ALL, com.newuniverse.nusmp.skill.SaiyanSignatureSkill.ALL, com.newuniverse.nusmp.skill.SaiyanTraitSkills.ALL))
                for (var h : m.values()) if (skills.getSkill(h.getId()).isPresent()) have.add(h.getId().getPath());
            ClientShot.say("wish " + (now.equals(step) && have.equals(want) ? "PASS " : "FAIL ") + name + ": race " + now + " (want " + step + "), skills " + have + (have.equals(want) ? "" : " WANT " + want));
        }));
        run(15, mc -> { mc.setCameraEntity(mc.player); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; mc.options.chatVisibility().set(ChatVisiblity.FULL); });
        shot("wish_" + name + "_chat", 2);
        run(2, mc -> { mc.options.hideGui = true; mc.options.chatVisibility().set(ChatVisiblity.HIDDEN); });
        cam(15, -2.4, 1.8, -3.4, 0, 1.0, 0);
        shot("wish_" + name + "_back", 2);
    }

    private static String two(int i) { return i < 10 ? "0" + i : "" + i; }
}

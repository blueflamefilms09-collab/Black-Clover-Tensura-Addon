package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.OfaFaJin;
import com.newuniverse.nusmp.skill.OneForAllSkill;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * The One For All showcase (commit token [shot-ofafilm]): each move is performed for real and every game tick is saved as a frame in
 * clientshot/film/NAME; the workflow joins them into one video per move. The game runs at 4 ticks a second while recording so the software renderer keeps up.
 * Development only, like all of ClientShot.
 */
final class OfaFilm {
    private OfaFilm() {}

    private static final String ZOMBIE = "summon zombie %s {PersistenceRequired:1b,attributes:[{id:\"minecraft:generic.movement_speed\",base:0.0}],ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",count:1}]}";

    /** {@code far} = how far off the camera stands; 0 = the player's own eyes. */
    private record Clip(String name, int ticks, double far, double ahead, Map<Integer, Consumer<ServerPlayer>> acts) {
        Clip at(int tick, Consumer<ServerPlayer> what) { acts.merge(tick, what, Consumer::andThen); return this; }
    }

    private static final List<Clip> CLIPS = new ArrayList<>();
    private static int index, t = -1;
    private static double x, y, z;

    private static Clip clip(String name, int ticks, double far, double ahead) {
        Clip c = new Clip(name, ticks, far, ahead, new TreeMap<>());
        CLIPS.add(c);
        return c;
    }

    private static void run(ServerPlayer p, String... commands) {
        for (String c : commands) p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c);
    }

    private static void foe(ServerPlayer p, String where) { run(p, "execute at @s rotated ~ 0 run " + String.format(ZOMBIE, where)); }

    /** One press of the skill in the given part, as the key would send it: held 0 = a tap. */
    private static void press(ServerPlayer p, int part, int held, boolean sneak) {
        ManasSkillInstance i = OneForAllSkill.of(p);
        if (i == null) return;
        var skill = (OneForAllSkill) i.getSkill();
        i.setCoolDown(0, part);
        p.setShiftKeyDown(sneak);
        skill.onPressed(i, p, 0, part);
        if (held > 0) skill.onHeld(i, p, held, part);
        skill.onRelease(i, p, held, 0, part);
        p.setShiftKeyDown(false);
        i.markDirty();
    }

    private static void crouch(ServerPlayer p) {
        p.setShiftKeyDown(true);
        OfaFaJin.tick(p);
        p.setShiftKeyDown(false);
        OfaFaJin.tick(p);
    }

    private static void part(ServerPlayer p, int part) {
        var i = OneForAllSkill.of(p);
        if (i == null) return;
        i.getOrCreateTag().putInt("OfaPart", part);
        i.markDirty();
    }

    private static void toggle(ServerPlayer p, boolean on) {
        var i = OneForAllSkill.of(p);
        if (i == null) return;
        var skill = (OneForAllSkill) i.getSkill();
        i.setToggled(on);
        if (on) skill.onToggleOn(i, p); else skill.onToggleOff(i, p);
        i.markDirty();
    }

    private static void survive(ServerPlayer p) {
        p.setGameMode(GameType.SURVIVAL);
        p.setInvulnerable(false);
        p.hasChangedDimension();
        p.invulnerableTime = 0;
    }

    private static void struck(ServerPlayer p) {
        var near = p.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, p.getBoundingBox().inflate(16));
        if (near.isEmpty()) return;
        p.invulnerableTime = 0;
        p.hurt(p.damageSources().mobAttack(near.getFirst()), 3);
    }

    private static void learn(ServerPlayer p, ManasSkill skill) {
        var skills = SkillAPI.getSkillsFrom(p);
        if (skills.getSkill(skill.getRegistryName()).isEmpty()) skills.learnSkill(skill.createDefaultInstance(), Component.empty());
    }

    /** Half-Cold Half-Hot, move by move (commit token [shot-hchhfilm]); the same camera and frames. */
    private static final boolean HCHH = "hchhfilm".equals(System.getenv("CLIENTSHOT_SCENE"));

    private static void hchh(ServerPlayer p, int move, boolean held, boolean sneak) {
        var i = com.newuniverse.nusmp.skill.HalfColdHalfHotSkill.of(p);
        if (i == null) return;
        var skill = i.getSkill();
        i.setCoolDown(0, move);
        p.setShiftKeyDown(sneak);
        skill.onPressed(i, p, 0, move);
        if (held) skill.onHeld(i, p, 12, move);
        skill.onRelease(i, p, held ? 12 : 0, 0, move);
        p.setShiftKeyDown(false);
        i.getOrCreateTag().putInt("HchhPart", move);
        i.markDirty();
    }

    private static void hchhScript() {
        clip("01_ice_path", 80, 11, 4).at(8, p -> hchh(p, 0, false, false));
        clip("02_ice_path_ramp", 70, 12, 4).at(8, p -> hchh(p, 0, true, false));
        clip("03_ice_wall", 55, 10, 3).at(8, p -> hchh(p, 1, false, false));
        clip("04_ice_dome_and_fire_melts_it", 80, 14, 0).at(8, p -> hchh(p, 1, true, false));
        clip("05_frost_grip_feet", 60, 6, 3).at(3, p -> foe(p, "^ ^ ^4")).at(5, p -> run(p, "attribute @e[type=zombie,limit=1] minecraft:generic.max_health base set 90", "data merge entity @e[type=zombie,limit=1] {Health:90f}")).at(15, p -> hchh(p, 2, false, false));
        clip("06_frost_grip_full", 60, 6, 3).at(3, p -> foe(p, "^ ^ ^4")).at(5, p -> run(p, "attribute @e[type=zombie,limit=1] minecraft:generic.max_health base set 90", "data merge entity @e[type=zombie,limit=1] {Health:90f}")).at(15, p -> hchh(p, 2, true, false));
        clip("07_flame_stream", 55, 11, 4).at(3, p -> { foe(p, "^ ^ ^6"); foe(p, "^1 ^ ^8"); }).at(12, p -> hchh(p, 3, false, false));
        clip("08_wall_of_flames", 55, 14, 4).at(3, p -> { foe(p, "^ ^ ^6"); foe(p, "^3 ^ ^6"); foe(p, "^-3 ^ ^6"); }).at(14, p -> hchh(p, 3, true, false));
        clip("09_flame_jet_dash", 55, 16, 6).at(2, p -> survive(p)).at(12, p -> hchh(p, 4, false, false));
        clip("10_flame_jet_launch", 70, 24, 2).at(2, p -> survive(p)).at(10, p -> hchh(p, 4, true, false));
        clip("11_warmth", 50, 6, 0).at(10, p -> hchh(p, 5, false, false));
        clip("12_warmth_ring", 70, 14, 0).at(10, p -> hchh(p, 5, true, false));
        clip("13_overheated_and_rebound_hud", 80, 9, 2).at(2, p -> { com.newuniverse.nusmp.skill.HchhHeat.set(p, -90); foe(p, "^ ^ ^5"); i(p); }).at(30, p -> hchh(p, 3, false, false)).at(58, p -> com.newuniverse.nusmp.skill.HchhHeat.set(p, 90));
    }

    private static void i(ServerPlayer p) {
        var i = com.newuniverse.nusmp.skill.HalfColdHalfHotSkill.of(p);
        if (i == null) return;
        var ability = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(p);        // on the keys, so the move icons show
        int[] moves = {3, 0, 4};
        for (int k = 0; k < moves.length; k++) ability.setAbilitySlot(k, com.newuniverse.nusmp.skill.NUSkills.HALF_COLD_HALF_HOT.get(), moves[k]);
        ability.markDirty();
        i.getOrCreateTag().putInt("HchhPart", 3);
        i.markDirty();
    }

    private static void script() {
        if (HCHH) { hchhScript(); return; }
        clip("01_full_cowl", 60, 5, 0).at(10, p -> toggle(p, true));

        var chain = clip("02_smash_punch_kick_uppercut_headbutt", 112, 8, 2);
        for (int n = 0; n < 4; n++) chain.at(4 + n * 27, p -> { run(p, "kill @e[type=zombie]"); foe(p, "^ ^ ^3"); }).at(14 + n * 27, p -> press(p, 0, 0, false));
        clip("03_smash_axe_kick_in_the_air", 45, 8, 1).at(2, p -> { foe(p, "^2 ^ ^1"); foe(p, "^-2 ^ ^1"); }).at(12, p -> run(p, "tp @s ~ ~2.5 ~")).at(13, p -> { p.fallDistance = 2; p.setOnGround(false); press(p, 0, 0, false); });
        clip("04_air_force", 50, 12, 5).at(3, p -> { foe(p, "^ ^ ^8"); foe(p, "^1 ^ ^9"); foe(p, "^-1 ^ ^9"); }).at(15, p -> press(p, 0, 12, false));
        clip("05_spinning_kick_sneak", 45, 8, 0).at(3, p -> { foe(p, "^2 ^ ^"); foe(p, "^-2 ^ ^"); foe(p, "^ ^ ^2"); foe(p, "^ ^ ^-2"); }).at(15, p -> press(p, 0, 0, true));

        clip("06_blackwhip_pull_tap", 55, 10, 4).at(2, p -> part(p, 1)).at(5, p -> foe(p, "^ ^ ^9")).at(18, p -> press(p, 1, 0, false));
        clip("07_blackwhip_strike_hold", 55, 10, 4).at(5, p -> { foe(p, "^ ^ ^7"); foe(p, "^2 ^ ^7"); foe(p, "^-2 ^ ^7"); }).at(18, p -> press(p, 1, 12, false));
        clip("08_blackwhip_hold_a_foe_sneak", 70, 10, 4).at(5, p -> run(p, "execute at @s rotated ~ 0 run summon zombie ^ ^ ^8 {PersistenceRequired:1b,ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",count:1}]}"))
                .at(12, p -> press(p, 1, 0, true));
        clip("09_blackwhip_grapple_to_a_wall", 55, 14, 7).at(2, p -> run(p, "execute at @s run fill ~-1 ~ ~14 ~1 ~6 ~14 minecraft:stone_bricks"))
                .at(15, p -> { p.setXRot(-10); press(p, 1, 0, false); }).at(54, p -> run(p, "fill " + (int) Math.floor(x - 1) + " " + (int) y + " " + (int) Math.floor(z + 14) + " " + (int) Math.floor(x + 1) + " " + (int) (y + 6) + " " + (int) Math.floor(z + 14) + " air"));
        clip("10_blackwhip_whips_floating", 60, 5, 0).at(2, p -> { part(p, 1); toggle(p, true); });

        clip("11_float_hover_then_dash", 100, 16, 6).at(2, p -> survive(p)).at(10, p -> press(p, 2, 0, false)).at(55, p -> press(p, 2, 12, false)).at(95, p -> press(p, 2, 0, false));
        var sense = clip("12_danger_sense_three_dodges_then_hit", 110, 0, 0).at(2, p -> { survive(p); toggle(p, true); foe(p, "^2 ^ ^3"); });
        for (int n = 0; n < 4; n++) sense.at(20 + n * 22, OfaFilm::struck);
        clip("13_smokescreen_tap", 70, 14, 0).at(10, p -> press(p, 4, 0, false));
        clip("14_smokescreen_full_blast_hold", 70, 24, 0).at(10, p -> press(p, 4, 12, false));
        clip("15_smokescreen_sent_ahead_sneak", 60, 14, 5).at(10, p -> press(p, 4, 0, true));

        var burst = clip("16_fa_jin_charge_and_burst", 90, 12, 4);
        for (int n = 0; n < 8; n++) burst.at(8 + n * 5, OfaFilm::crouch);
        burst.at(65, p -> press(p, 5, 0, false));
        var load = clip("17_fa_jin_loaded_smash", 100, 9, 2).at(2, p -> foe(p, "^ ^ ^3"));
        for (int n = 0; n < 8; n++) load.at(8 + n * 5, OfaFilm::crouch);
        load.at(55, p -> press(p, 5, 12, false)).at(75, p -> press(p, 0, 0, false));

        clip("18_gearshift_up_and_down", 90, 6, 0).at(10, p -> press(p, 6, 0, false)).at(30, p -> press(p, 6, 0, false)).at(50, p -> press(p, 6, 0, false)).at(70, p -> press(p, 6, 0, true));
        clip("19_gearshift_slow_then_transmission", 70, 9, 2).at(2, p -> { press(p, 6, 0, false); foe(p, "^ ^ ^2.5"); run(p, "attribute @e[type=zombie,limit=1] minecraft:generic.max_health base set 400", "data merge entity @e[type=zombie,limit=1] {Health:400f}"); }).at(15, p -> press(p, 6, 12, false))
                .at(32, p -> p.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, p.getBoundingBox().inflate(5)).stream().findFirst().ifPresent(p::attack));
        clip("20_gearshift_catch_and_return", 70, 10, 3).at(2, p -> { press(p, 6, 0, false); survive(p); })
                .at(8, p -> { for (int a = -1; a <= 1; a++) run(p, "summon arrow " + (x + a * 0.5) + " " + (y + 1.4) + " " + (z + 7) + " {Motion:[0.0,0.08,-0.25]}"); })
                .at(14, p -> press(p, 6, 12, false)).at(45, p -> press(p, 6, 0, false));
        clip("21_gearshift_feint", 55, 9, 0).at(2, p -> { press(p, 6, 0, false); foe(p, "^5 ^ ^-4"); }).at(15, p -> press(p, 6, 12, false));

        clip("22_last_embers", 50, 9, 2).at(2, p -> { learn(p, NUSkills.LAST_EMBERS.get()); foe(p, "^ ^ ^3"); }).at(15, p -> {
            SkillAPI.getSkillsFrom(p).getSkill(NUSkills.LAST_EMBERS.getId()).ifPresent(i -> {
                i.getSkill().onPressed(i, p, 0, 0);
                i.getSkill().onRelease(i, p, 0, 0, 0);
            });
        });
        var drive = clip("23_evolved_overdrive", 110, 10, 3).at(1, p -> {
            learn(p, NUSkills.ONE_FOR_ALL_PLUS_ULTRA.get());
            SkillAPI.getSkillsFrom(p).forgetSkill(NUSkills.ONE_FOR_ALL.getId());
            survive(p);
        });
        for (int n = 0; n < 12; n++) drive.at(8 + n * 3, OfaFilm::crouch);
        drive.at(48, p -> { foe(p, "^ ^ ^3"); press(p, 6, 12, true); });
        for (int n = 0; n < 4; n++) drive.at(62 + n * 12, p -> { foe(p, "^ ^ ^3"); press(p, 0, 0, false); });
        clip("24_evolved_deku_overlay", 100, 9, 2).at(10, p -> { survive(p); foe(p, "^ ^ ^5"); press(p, 1, 12, true); });
        clip("25_skill_screen", 40, 0, 0).at(2, p -> {});
    }

    /** Puts the world and the player back to a clean start before a clip. */
    private static void reset(ServerPlayer p) {
        for (int n = 0; n < 4; n++) if (p.getPersistentData().getInt("nusmp_ofa_gear") > 0) press(p, 6, 0, true);
        if (p.getPersistentData().contains("nusmp_ofa_float_until")) press(p, 2, 0, false);
        toggle(p, false);
        part(p, 0);
        for (String key : new ArrayList<>(p.getPersistentData().getAllKeys())) if (key.startsWith("nusmp_ofa") && !key.equals("nusmp_ofa_gear")) p.getPersistentData().remove(key);
        p.getPersistentData().remove("nusmp_ofa_gear");
        p.setGameMode(GameType.CREATIVE);
        p.getAbilities().flying = false;
        p.onUpdateAbilities();
        p.setHealth(p.getMaxHealth());
        if (HCHH) {
            run(p, "skilltest grant @s half_cold_half_hot", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "difficulty easy", "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "attribute @s tensura:max_magicule base set 100000000");
            com.newuniverse.nusmp.skill.HchhIce.melt(p.server, null, null, null, -1);
            com.newuniverse.nusmp.skill.HchhHeat.set(p, 0);
            for (String key : new ArrayList<>(p.getPersistentData().getAllKeys())) if (key.startsWith("nusmp")) p.getPersistentData().remove(key);   // control rest
            var half = com.newuniverse.nusmp.skill.HalfColdHalfHotSkill.of(p);
            if (half != null) { half.setMastery(half.getMaxMastery() / 2.0); half.markDirty(); }    // the Wall of Flames opens at a quarter
            var energy = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(p);
            if (energy != null) { energy.setMagicule(100000000); energy.markDirty(); }
        }
        run(p, "kill @e[type=!minecraft:player]", "title @s clear", "effect clear @s", "tp @s " + x + " " + y + " " + z + " 0 5", "clear @s");
    }

    private static void server(Minecraft mc, Player p, Consumer<ServerPlayer> what) {
        var server = mc.getSingleplayerServer();
        if (server != null) server.execute(() -> { var sp = server.getPlayerList().getPlayer(p.getUUID()); if (sp != null) what.accept(sp); });
    }

    private static void camera(Minecraft mc, Clip c) {
        if (c.far == 0) return;
        double far = c.far * 0.6, cx = x - far * 0.85, cy = y + 1 + far * 0.3, cz = z + c.ahead - far * 0.4;
        double dx = x - cx, dy = y + 1 - cy, dz = z + c.ahead - cz;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        var cam = new ArmorStand(mc.level, cx, cy, cz);
        cam.moveTo(cx, cy - cam.getEyeHeight(), cz, yaw, pitch);
        cam.setYHeadRot(yaw);
        cam.yHeadRotO = yaw;
        cam.setOldPosAndRot();
        mc.setCameraEntity(cam);
    }

    private static int wait;

    /** One client tick; true when every clip is on disk. */
    static boolean tick(Minecraft mc, Player p) {
        mc.getToasts().clear();
        if (wait > 0) { wait--; return false; }
        if (CLIPS.isEmpty()) {
            script();
            x = p.getX(); y = p.getY(); z = p.getZ();
        }
        if (index >= CLIPS.size()) { mc.options.hideGui = false; return true; }
        Clip c = CLIPS.get(index);
        if (t < 0) {                                                          // set the scene at full speed, then slow down and record
            ClientShot.closeScreen(mc);
            mc.setCameraEntity(p);
            mc.options.setCameraType(c.far == 0 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
            server(mc, p, OfaFilm::reset);
            t = 0;
            wait = index == 0 || c.name.startsWith("15") || c.name.startsWith("16") || c.name.startsWith("17") ? 260 : 50;   // a banner or old smoke has to clear
            return false;
        }
        if (t == 0) {
            if (c.far != 0) mc.options.setCameraType(CameraType.FIRST_PERSON);   // the detached camera is its own view
            camera(mc, c);
            mc.options.hideGui = c.far != 0 && !c.name.endsWith("skill_screen") && !c.name.endsWith("_hud");
            server(mc, p, sp -> run(sp, "tick rate 4"));
            if (c.name.endsWith("skill_screen")) com.newuniverse.nusmp.client.ofa.OfaShot.open(mc);
            mc.gui.getChat().clearMessages(false);
            wait = 2;
            t = 1;
            return false;
        }
        int now = t - 1;
        var act = c.acts.get(now);
        if (act != null) server(mc, p, act);
        frame(mc, c.name, now);
        if (++t > c.ticks) {
            server(mc, p, sp -> run(sp, "tick rate 20"));
            ClientShot.say("ofafilm: recorded " + c.name);
            index++;
            t = -1;
        }
        return false;
    }

    private static void frame(Minecraft mc, String name, int n) {
        File dir = new File(mc.gameDirectory, "clientshot/film/" + name);
        dir.mkdirs();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(new File(dir, String.format("f%04d.png", n)));
        } catch (java.io.IOException e) {
            ClientShot.say("ofafilm: frame failed " + e);
        }
    }
}

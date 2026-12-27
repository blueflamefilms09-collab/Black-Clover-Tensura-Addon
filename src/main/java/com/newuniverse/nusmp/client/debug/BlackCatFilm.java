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

/** The Black Thunder Awakening (commit token [shot-blackcat-film]) the Black Thunder Fang ([shot-blackcat-fang]) or the Blackbolt Step ([shot-blackcat-step]) in the real game, every tick a picture in clientshot/film/NAME; the workflow joins them into videos. The game runs at 4 ticks a second meanwhile. CI only, client only. */
final class BlackCatFilm {
    private BlackCatFilm() {}

    /** name; time of the day; the camera beside the player (left, up, ahead), or "own" eyes; commands first, separated by a bar. */
    private static final boolean BITE = "blackcatfang".equals(System.getenv("CLIENTSHOT_SCENE")), DASH = "blackcatstep".equals(System.getenv("CLIENTSHOT_SCENE"));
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
    private static final String[][] CLIPS = DASH ? DASHES : BITE ? FANG : new String[][]{
            {"1_front_noon", "noon", "5.5 3.2 11"},
            {"2_behind_dusk", "13000", "4.5 3.4 -10"},
            {"3_own_eyes_noon", "noon", "own"},
            {"4_front_night", "midnight", "-5.5 3 11"},
            {"5_low_ceiling", "noon", "4 1.8 7", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:smooth_stone"},
            {"6_older_look", "noon", "5.5 3.2 11", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:air"}};
    private static final int BEFORE = 4, TICKS = DASH ? 56 : 116;
    private static int clip, t = -2;
    private static net.minecraft.world.phys.Vec3 stood;

    private static void run(Minecraft mc, Player p, String... commands) {
        ClientShot.onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); });
    }

    private static void press(Minecraft mc, Player p, int mode) {
        ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.BLACK_THUNDER.getId()).ifPresentOrElse(i -> BlackCatAwakening.press(sp, i, mode), () -> ClientShot.say("blackcatfilm: the player does NOT have the skill")));
    }

    /** One step; returns the ticks to wait before the next one (0 = the very next tick), -1 when every clip is on disk. */
    static int next(Minecraft mc, Player p) {
        if (clip >= CLIPS.length) { SolidSpells.setFlowing(true); mc.setCameraEntity(p); return -1; }
        String[] c = CLIPS[clip];
        if (t == -2) {
            mc.setScreen(null);
            mc.setCameraEntity(p);
            mc.options.hideGui = true;
            run(mc, p, "tick rate 20", "gamemode creative @s", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", BITE || DASH ? "difficulty normal" : "difficulty peaceful", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 400 -60 400 0 0", "blackcat race @s 6", "time set " + c[1]);
            ClientShot.onServer(mc, p, BlackCat::calmForShot);
            ClientShot.onServer(mc, p, BlackCat::readyForShot);
            SolidSpells.setFlowing(!c[0].endsWith("older_look"));
            if (BITE || DASH) press(mc, p, 0);                                                       // the Fang needs the awakening; its storm is over before the clip begins
            t = -1;
            return clip == 0 ? 160 : BITE || DASH ? 110 : 60;
        }
        if (t == -1) {
            for (int i = 3; i < c.length; i++) run(mc, p, c[i]);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (!c[2].equals("own")) {
                String[] at = c[2].split(" ");
                double dx = Double.parseDouble(at[0]), dy = Double.parseDouble(at[1]), dz = Double.parseDouble(at[2]), look = BITE || DASH ? 1.4 : dy < 2 ? 1.5 : 2.9;
                double mid = BITE ? 2 : DASH ? 4 : 0;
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
            return 3;
        }
        if (t == BEFORE) { stood = p.position(); press(mc, p, BITE ? 2 : DASH ? 1 : 0); }
        if (DASH && t == BEFORE + 3) ClientShot.say("blackcatfilm: " + c[0] + " moved " + p.position().subtract(stood) + ", hit " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(12), m -> m.hurtTime > 0).size());
        if (BITE && t == BEFORE + 2) {
            var foes = mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6));
            ClientShot.say("blackcatfilm: " + c[0] + (foes.isEmpty() ? " HAS NO FOE" : " foe " + foes.get(0).getType() + " health " + foes.get(0).getHealth()));
        }
        if (c[0].endsWith("foe_runs") && t > BEFORE + 6 && t < 70) run(mc, p, "execute as @e[tag=shot] at @s run tp @s ~0.09 ~ ~0.05 ~4 ~");
        File dir = new File(mc.gameDirectory, "clientshot/film/" + c[0]);
        dir.mkdirs();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(new File(dir, String.format("f%04d.png", t)));
        } catch (java.io.IOException e) { ClientShot.say("blackcatfilm: frame failed " + e); }
        if (++t > TICKS) { ClientShot.say("blackcatfilm: recorded " + c[0]); clip++; t = -2; }
        return 0;
    }
}

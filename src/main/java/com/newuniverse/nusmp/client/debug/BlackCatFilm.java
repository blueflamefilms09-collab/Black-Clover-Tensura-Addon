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

/** The Black Thunder Awakening in the real game, every tick a picture in clientshot/film/NAME (commit token [shot-blackcat-film]); the workflow joins them into videos. The game runs at 4 ticks a second meanwhile. CI only, client only. */
final class BlackCatFilm {
    private BlackCatFilm() {}

    /** name; time of the day; the camera beside the player (left, up, ahead), or "own" eyes; commands first, separated by a bar. */
    private static final String[][] CLIPS = {
            {"1_front_noon", "noon", "5.5 3.2 11"},
            {"2_behind_dusk", "13000", "4.5 3.4 -10"},
            {"3_own_eyes_noon", "noon", "own"},
            {"4_front_night", "midnight", "-5.5 3 11"},
            {"5_low_ceiling", "noon", "4 1.8 7", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:smooth_stone"},
            {"6_older_look", "noon", "5.5 3.2 11", "fill ~-9 ~3 ~-9 ~9 ~3 ~14 minecraft:air"}};
    private static final int BEFORE = 4, TICKS = 116;
    private static int clip, t = -2;

    private static void run(Minecraft mc, Player p, String... commands) {
        ClientShot.onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); });
    }

    /** One step; returns the ticks to wait before the next one (0 = the very next tick), -1 when every clip is on disk. */
    static int next(Minecraft mc, Player p) {
        if (clip >= CLIPS.length) { SolidSpells.setFlowing(true); mc.setCameraEntity(p); return -1; }
        String[] c = CLIPS[clip];
        if (t == -2) {
            mc.setScreen(null);
            mc.setCameraEntity(p);
            mc.options.hideGui = true;
            run(mc, p, "tick rate 20", "gamemode creative @s", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 400 -60 400 0 0", "blackcat race @s 6", "time set " + c[1]);
            ClientShot.onServer(mc, p, BlackCat::calmForShot);
            ClientShot.onServer(mc, p, BlackCat::readyForShot);
            SolidSpells.setFlowing(!c[0].endsWith("older_look"));
            t = -1;
            return clip == 0 ? 160 : 60;
        }
        if (t == -1) {
            for (int i = 3; i < c.length; i++) run(mc, p, c[i]);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (!c[2].equals("own")) {
                String[] at = c[2].split(" ");
                double dx = Double.parseDouble(at[0]), dy = Double.parseDouble(at[1]), dz = Double.parseDouble(at[2]), look = dy < 2 ? 1.5 : 2.9;
                float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz)), pitch = (float) Math.toDegrees(Math.atan2(dy - look, Math.sqrt(dx * dx + dz * dz)));
                ArmorStand cam = new ArmorStand(mc.level, p.getX() + dx, p.getY() + dy - 1.7775, p.getZ() + dz);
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
        if (t == BEFORE) ClientShot.onServer(mc, p, sp -> SkillAPI.getSkillsFrom(sp).getSkill(BlackCatSkills.BLACK_THUNDER.getId()).ifPresentOrElse(i -> BlackCatAwakening.press(sp, i, 0), () -> ClientShot.say("blackcatfilm: the player does NOT have the skill")));
        File dir = new File(mc.gameDirectory, "clientshot/film/" + c[0]);
        dir.mkdirs();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(new File(dir, String.format("f%04d.png", t)));
        } catch (java.io.IOException e) { ClientShot.say("blackcatfilm: frame failed " + e); }
        if (++t > TICKS) { ClientShot.say("blackcatfilm: recorded " + c[0]); clip++; t = -2; }
        return 0;
    }
}

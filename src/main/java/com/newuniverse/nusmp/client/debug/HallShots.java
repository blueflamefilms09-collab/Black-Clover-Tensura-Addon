package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.client.nameless.hall.HallScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** The Veldanava hall of the CI screenshot run (commit token [shot-veldanava]): opened by the admin command, skills chosen and taken like a player does, small and tall windows. CI only, client only. */
final class HallShots {
    private HallShots() {}

    private static int step = -1;
    private static boolean asked;
    private static int boot;

    private static void run(Minecraft mc, Player p, String... commands) {
        var s = mc.getSingleplayerServer();
        if (s != null) s.execute(() -> { try { var sp = s.getPlayerList().getPlayer(p.getUUID()); if (sp != null) for (String c : commands) s.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4), c); } catch (RuntimeException | LinkageError e) { ClientShot.say("hall: " + e); } });
    }
    private static final String N = "multiverse nameless_boss ";

    /** Every guest and every kind of gift once: awake with the second stand chosen, and the first of them also in his wave; the last one gives his (test) gift. */
    private static final String[] DOORS = {"hall_miren", "hall_asta", "hall_noelle", "hall_grimoires", "hall_relics", "hall_paths", "hall_modes", "hall_modes"};
    private static int guests(Minecraft mc, Player p, int s) {
        int d = s / 5; if (d >= DOORS.length) { ClientShot.say("hall: closed after the test gift: " + !(mc.screen instanceof HallScreen)); return 0; }
        if (s % 5 == 0) { ClientShot.closeScreen(mc); run(mc, p, N + "clearpicks @s", "multiverse menu " + DOORS[d]); return 64; }
        if (!(mc.screen instanceof HallScreen m)) { ClientShot.say("hall: " + DOORS[d] + " is not open"); return 0; }
        String name = "hall_1" + d + "_" + DOORS[d].substring(5);
        switch (s % 5) {
            case 1 -> { ClientShot.shot(mc, name + "_wave"); return 40; }
            case 2 -> { for (int i = 0; i < (d == 5 || d == 7 ? 3 : 2); i++) m.keyPressed(262, 0, 0); return 90; }   // the last one stands before a closed difficulty
            case 3 -> { ClientShot.shot(mc, name); if (d < 3 || d == 7) return 4; m.keyPressed(257, 0, 0); return 24; }
            default -> { if (d >= 3 && d < 7) ClientShot.shot(mc, name + "_gift"); return 60; }
        }
    }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s == -1) { run(mc, p, "gamemode survival @s", "time set midnight", N + "clearpicks @s", "multiverse menu veldanava"); return 22; }
        if (s == 0 && mc.screen instanceof HallScreen m && boot < 4) { ClientShot.shot(mc, "hall_00_wakes_" + ++boot); step--; if (boot == 4) m.keyPressed(265, 0, 0); return boot == 4 ? 70 : 16; }
        if (s == 7) { ClientShot.say("hall: closed after the last pick: " + !(mc.screen instanceof HallScreen)); run(mc, p, N + "grantpick @s 0", N + "grantpick @s 4 great"); return 130; }
        if (s == 11) { ClientShot.say("hall: closed after everything: " + !(mc.screen instanceof HallScreen)); step = 20; return 10; }
        if (s >= 20) return guests(mc, p, s - 20);
        if (!(mc.screen instanceof HallScreen m)) { ClientShot.say("hall: the screen is not open at step " + s); return 0; }
        switch (s) {
            case 0 -> { ClientShot.shot(mc, "hall_01_abyss"); m.keyPressed(262, 0, 0); return 50; }
            case 1 -> { ClientShot.shot(mc, "hall_02_looks_left"); m.keyPressed(263, 0, 0); return 50; }
            case 2 -> { ClientShot.shot(mc, "hall_03_looks_right"); mc.getWindow().setWindowed(854, 480); return 40; }
            case 3 -> { ClientShot.shot(mc, "hall_04_small_window"); mc.getWindow().setWindowed(1280, 960); return 40; }
            case 4 -> { ClientShot.shot(mc, "hall_05_tall_window"); mc.getWindow().setWindowed(1280, 720); return 40; }
            case 5 -> { if (!asked) { asked = true; step--; m.keyPressed(257, 0, 0); return 30; } ClientShot.shot(mc, "hall_05b_too_few_magicules"); run(mc, p, "gamemode creative @s"); step = 12; return 10; }
            case 12 -> { step = 6; m.keyPressed(257, 0, 0); return 22; }
            case 6 -> { ClientShot.shot(mc, "hall_06_gift"); return 60; }
            case 8 -> { ClientShot.shot(mc, "hall_07_normal"); m.keyPressed(262, 0, 0); m.keyPressed(257, 0, 0); return 90; }
            case 9 -> { ClientShot.shot(mc, "hall_08_hell"); m.keyPressed(263, 0, 0); return 40; }
            case 10 -> { ClientShot.shot(mc, "hall_09_hell_great"); m.keyPressed(257, 0, 0); return 90; }
            default -> { return 0; }
        }
    }
}

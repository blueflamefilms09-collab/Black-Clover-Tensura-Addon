package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.relics.Attune;
import com.newuniverse.nusmp.relics.RelicCatalog;
import com.newuniverse.nusmp.relics.Relics;
import com.newuniverse.nusmp.relics.djinn.DjinnItems;
import com.newuniverse.nusmp.relics.djinn.VesselAccess;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The Djinn scene of the CI screenshot run (commit token [shot-djinn]): seals, then every phase of a few Djinns with the HUD panel, light and dark. CI only, client only.
 * In survival: a creative player is never given the Djinn weapon. */
final class DjinnShots {
    private DjinnShots() {}

    private static final String[] DJINNS = System.getenv("CLIENTSHOT_DJINNS") == null ? new String[]{"baal", "amon", "vinea"} : new String[0];      // CLIENTSHOT_DJINNS=amon,zepar: only the acts of these
    /** The equips that are acted out: what to do, then the ticks after it at which a picture is taken. */
    private static final String[] ACTS = System.getenv("CLIENTSHOT_DJINNS") == null ? new String[]{"baal", "vinea", "amon", "focalor", "zagan", "zepar"} : System.getenv("CLIENTSHOT_DJINNS").split(",");
    /** CLIENTSHOT_VIDEO=1: a picture of every tick instead, at a quarter of the speed so that none is missed; 20 of them make a second of film. */
    private static final boolean VIDEO = "1".equals(System.getenv("CLIENTSHOT_VIDEO"));
    /** CLIENTSHOT_VIDEO=grand: only the Extreme Magics from the front, a picture of every tick. */
    private static final boolean GRAND = "grand".equals(System.getenv("CLIENTSHOT_VIDEO"));
    /** CLIENTSHOT_VIDEO=moves: the Half and the Full Equip of each Djinn in a few pictures, slowed down, from the front and from the own eyes, there with a blow; darkmoves: the same as a Dark Djinn, by day. */
    private static final boolean DARKMOVES = "darkmoves".equals(System.getenv("CLIENTSHOT_VIDEO")), MOVES = DARKMOVES || "moves".equals(System.getenv("CLIENTSHOT_VIDEO"));
    private static final int[][] FILM = MOVES ? new int[][] {{2, 5, 11, 16, 22, 40}, {3, 6, 11, 16, 21, 28, 50}} : GRAND ? new int[][] {{2, 45}, {3, 70}, everyTick(4, 112)} : VIDEO ? new int[][] {everyTick(1, 50), everyTick(2, 50), everyTick(3, 90), everyTick(4, 125), everyTick(0, 45)}   // all four stages: the little Djinn, the Half Equip, the Full Equip, the Extreme Magic (3 s of charge, then the blow)
            : new int[][] {{2, 3, 7, 16}, {3, 5, 9, 11, 16, 24, 34, 60}, {4, 30, 56, 63, 70, 82, 96}, {0, 4, 12, 20, 28, 36}};
    /** CLIENTSHOT_VIDEO=speed: only how heavy the acts are, and a picture of each (commit token [shot-djinn-lag]). */
    private static final boolean SPEED = "speed".equals(System.getenv("CLIENTSHOT_VIDEO"));
    /** CLIENTSHOT_VIDEO=dark: the Dark Djinns' Half Equip and their Full Equip from the front, from behind and from the own eyes. */
    private static final boolean DARK = "dark".equals(System.getenv("CLIENTSHOT_VIDEO"));
    private static final String[] VIEWS = "grand".equals(System.getenv("CLIENTSHOT_VIDEO")) ? new String[] {"_front_"} : MOVES ? new String[] {"_front_", "_own_"} : new String[] {"_front_", "_back_", "_own_"};

    private static int[] everyTick(int phase, int ticks) {
        int[] a = new int[ticks + 1];
        for (int k = 0; k <= ticks; k++) a[k] = k == 0 ? phase : k;
        return a;
    }

    private static final int STEPS = 14;
    private static int step = -1;
    /** The Extreme Magic reaches a dozen blocks round the player: its film is taken from further back. */
    private static boolean far;
    /** Past the 24 blocks at which the light version of the armour takes over, through a long lens. */
    private static boolean away;

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s < 0) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent e) -> { if (away || far) e.setDistance(away ? 26f : 17f); });
            mc.options.fovEffectScale().set(0.0);                                            // rooted and charging must not zoom the picture
            mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
            run(mc, p, "gamemode survival @s", "effect give @s minecraft:resistance infinite 4 true", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 150 -60 150 0 0", DARK || DARKMOVES ? "time set 3000" : "time set 12900", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule nusmpGodOfOrder false", "weather clear");
            ClientShot.onServer(mc, p, sp -> { for (int i = 0; i < 36; i++) sp.getInventory().items.set(i, i < DjinnItems.allSeals().size() ? new ItemStack(DjinnItems.allSeals().get(i).get()) : ItemStack.EMPTY); });
            return 80;
        }
        if (SPEED) {
            if (s == 0) { ClientShot.onServer(mc, p, DjinnShots::vessel); return 40; }
            return speed(mc, p, s - 1);
        }
        if (DARK) {
            if (s == 0) { ClientShot.onServer(mc, p, DjinnShots::vessel); return 40; }
            return dark(mc, p, s - 1);
        }
        if (VIDEO) {                                                                         // the film only, without the still pictures
            if (s == 0) { ClientShot.onServer(mc, p, DjinnShots::vessel); return 40; }
            return film(mc, p, s - 1);
        }
        if (s == 0 && DJINNS.length == 0) { ClientShot.onServer(mc, p, DjinnShots::vessel); return 40; }
        if (s == 0) { mc.setScreen(new InventoryScreen(p)); return 40; }
        if (s == 1) { ClientShot.shot(mc, "system_djinn_0_seals"); ClientShot.closeScreen(mc); return 10; }
        int i = (s - 2) / STEPS;
        if (i >= DJINNS.length) return film(mc, p, s - 2 - DJINNS.length * STEPS);
        String id = DJINNS[i], n = "system_djinn_" + (i + 1) + "_" + id + "_";
        switch ((s - 2) % STEPS) {
            case 0 -> { mc.options.hideGui = false; ClientShot.onServer(mc, p, DjinnShots::vessel); return 20; }
            case 1 -> { run(mc, p, "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind", "multiverse djinn phase 1"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); return 60; }
            case 2 -> { ClientShot.shot(mc, n + "1_lesser"); run(mc, p, "multiverse djinn phase 2"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 80; }
            case 3 -> { ClientShot.shot(mc, n + "2_half_front"); mc.options.setCameraType(CameraType.FIRST_PERSON); return 15; }
            case 4 -> { ClientShot.shot(mc, n + "3_half_own_view"); run(mc, p, "multiverse djinn phase 3"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 20; }
            case 5 -> { ClientShot.shot(mc, n + "4_full_change"); return 80; }
            case 6 -> { ClientShot.shot(mc, n + "5_full_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); return 15; }
            case 7 -> { ClientShot.shot(mc, n + "6_full_back"); run(mc, p, "multiverse djinn phase 4"); return 40; }
            case 8 -> { ClientShot.shot(mc, n + "7_extreme_charge"); return 28; }
            case 9 -> { ClientShot.shot(mc, n + "8_extreme_cast"); return 60; }
            case 10 -> { run(mc, p, "multiverse djinn phase 0", "multiverse djinn dark on", "multiverse djinn phase 1", "multiverse djinn phase 2", "multiverse djinn phase 3"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 100; }
            case 11 -> { ClientShot.shot(mc, n + "9_dark_full"); run(mc, p, "multiverse djinn phase 0", "multiverse djinn dark off"); return 40; }
            case 12 -> { run(mc, p, "multiverse djinn release"); return 20; }
            default -> { return 5; }
        }
    }

    private static int dark(Minecraft mc, Player p, int s) {
        if (s / 6 >= ACTS.length) return 0;
        String id = ACTS[s / 6], n = "system_djinn_dark_" + id;
        switch (s % 6) {
            case 0 -> { run(mc, p, "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind", "multiverse djinn dark on", "multiverse djinn phase 1", "multiverse djinn phase 2"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 70; }
            case 1 -> { ClientShot.shot(mc, n + "_1_half"); run(mc, p, "multiverse djinn phase 3"); return 130; }
            case 2 -> { ClientShot.shot(mc, n + "_2_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); return 10; }
            case 3 -> { ClientShot.shot(mc, n + "_3_back"); mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON); return 10; }
            case 4 -> { ClientShot.shot(mc, n + "_4_own"); run(mc, p, "multiverse djinn phase 0"); return 30; }
            default -> { run(mc, p, "multiverse djinn dark off", "multiverse djinn release"); return 10; }
        }
    }

    /** The equip of each acted Djinn picture by picture, from the front, from behind and from the player's own eyes. */
    private static int film(Minecraft mc, Player p, int s) {
        for (int v = 0; v < ACTS.length * VIEWS.length; v++) {
            int view = MOVES ? v % 2 * 2 : v % VIEWS.length;
            String id = ACTS[v / VIEWS.length], n = "system_djinn_act_" + id + VIEWS[v % VIEWS.length];
            if (s-- == 0) {
                run(mc, p, "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind", DARKMOVES ? "multiverse djinn dark on" : "multiverse djinn phase 0", VIDEO ? "multiverse djinn phase 0" : "multiverse djinn phase 1");
                if (VIDEO || GRAND || MOVES) ClientShot.onServer(mc, p, sp -> sp.server.tickRateManager().setTickRate(MOVES ? 8f : 5f));
                mc.options.hideGui = view != 2;                                                  // the own view needs its hands, which hide with the panel
                mc.options.setCameraType(view == 0 ? CameraType.THIRD_PERSON_FRONT : view == 1 ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
                return 60;
            }
            for (int[] step : FILM) {
                if (s-- == 0) { far = step[0] == 4; run(mc, p, "multiverse djinn phase " + step[0]); return step[1]; }
                for (int k = 1; k < step.length; k++) {
                    if (s-- == 0) { ClientShot.shot(mc, n + (step[0] == 0 ? 5 : step[0]) + "_" + (k < 10 ? "0" : "") + k); return k + 1 < step.length ? step[k + 1] - step[k] : VIDEO || GRAND ? 1 : 40; }
                }
            }
            if (MOVES && view == 2) {
                if (s-- == 0) { p.swing(InteractionHand.MAIN_HAND); return 3; }
                if (s-- == 0) { ClientShot.shot(mc, n + "9_blow"); return 5; }
            }
            if (s-- == 0) { run(mc, p, "multiverse djinn phase 0", "multiverse djinn dark off", "multiverse djinn release"); return 20; }
        }
        return GRAND || MOVES ? 0 : flight(mc, p, s);
    }

    /** The ways to fly, from behind, from the front and from the own eyes, with a blow in the middle of each. */
    private static int flight(Minecraft mc, Player p, int s) {
        final int frames = VIDEO ? 60 : 3, wait = VIDEO ? 1 : 12;
        for (String id : ACTS) {
            if (s-- == 0) {
                run(mc, p, "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind", "multiverse djinn phase 1", "multiverse djinn phase 2", "multiverse djinn phase 3", "tp @s 150 -52 150 0 0");
                mc.options.hideGui = true;
                return 110;
            }
            for (int view = 0; view < VIEWS.length; view++) {
                if (s-- == 0) {
                    mc.options.hideGui = view != 2;
                    mc.options.setCameraType(view == 0 ? CameraType.THIRD_PERSON_BACK : view == 1 ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
                    if (VIDEO) ClientShot.onServer(mc, p, sp -> sp.server.tickRateManager().setTickRate(5f));
                    return 2;
                }
                for (int k = 0; k < frames; k++) if (s-- == 0) {
                    if (!p.getAbilities().flying) { p.getAbilities().flying = true; p.onUpdateAbilities(); }
                    boolean go = k >= frames / 3;                                             // first she rises and treads water, then she swims; aslant in the front view, so that the body is seen from its side
                    p.setDeltaMovement(go && view == 1 ? 0.36 : 0, go ? 0 : 0.2, go ? view == 1 ? 0.2 : 0.42 : 0);
                    if (k == 2 * frames / 3 || k == 2 * frames / 3 + 8) p.swing(InteractionHand.MAIN_HAND);
                    ClientShot.shot(mc, "system_djinn_fly_" + id + (view == 0 ? "_back_" : view == 1 ? "_front_" : "_own_") + (k < 10 ? "0" : "") + k);
                    return wait;
                }
            }
            if (!VIDEO) for (int side = 0; side < 2; side++) {
                if (s-- == 0) { away = true; mc.options.hideGui = true; mc.options.fov().set(30); mc.options.setCameraType(side == 0 ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK); p.setDeltaMovement(0, 0, 0); return 20; }
                if (s-- == 0) { ClientShot.shot(mc, "system_djinn_far_" + id + "_" + side); away = false; mc.options.fov().set(70); return 2; }
            }
            if (s-- == 0) { run(mc, p, "multiverse djinn release", "tp @s 150 -60 150 0 0"); return 40; }
        }
        if (VIDEO) { mc.options.hideGui = false; return 0; }
        return speed(mc, p, s);
    }

    private static long sum, worst;

    /** How heavy it is: mean and worst frame of five seconds with nothing, then of each step of each act (a frame longer than a tick cannot slip through). */
    private static int speed(Minecraft mc, Player p, int s) {
        final int n = 160;
        for (String id : java.util.stream.Stream.concat(java.util.stream.Stream.of("none"), java.util.Arrays.stream(ACTS)).toList()) for (int phase = 1; phase <= 4; phase++) {
            if (s-- == 0) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.options.enableVsync().set(false);
                mc.options.framerateLimit().set(260);
                ClientShot.onServer(mc, p, sp -> sp.server.tickRateManager().setTickRate(20f));
                if (phase == 1 && !id.equals("none")) run(mc, p, "multiverse djinn release", "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind");
                return 60;
            }
            for (int k = 0; k < n; k++) if (s-- == 0) {
                if (k == 0) com.mojang.logging.LogUtils.getLogger().info("[djinn speed] {} step {} starts", id, phase);
                if (k == 0) { sum = worst = 0; if (!id.equals("none")) run(mc, p, "multiverse djinn phase " + phase); }
                else { long f = mc.getFrameTimeNs(); sum += f; worst = Math.max(worst, f); }
                if (k == 0 && phase == 1) record();
                if (k == n - 1) com.mojang.logging.LogUtils.getLogger().info("[djinn speed] {} step {}: mean frame {} ms, worst {} ms, {} fps", id, phase, sum / (n - 1) / 1e6, worst / 1e6, mc.getFps());
                if (k == n - 1) ClientShot.shot(mc, "system_djinn_lag_" + id + "_" + phase);
                if (k == n - 1 && phase == 4) busiest(id);
                return 1;
            }
        }
        mc.options.hideGui = false;
        return 0;
    }

    private static jdk.jfr.Recording recording;

    private static void record() {
        recording = new jdk.jfr.Recording();
        recording.enable("jdk.ExecutionSample").withPeriod(java.time.Duration.ofMillis(10));
        recording.enable("jdk.NativeMethodSample").withPeriod(java.time.Duration.ofMillis(10));
        recording.start();
    }

    /** Which of the mod's own lines the render thread was in since {@link #record}, busiest first; "game" is everything without one. */
    private static void busiest(String id) {
        var log = com.mojang.logging.LogUtils.getLogger();
        try {
            java.nio.file.Path file = java.nio.file.Path.of("djinn_speed_" + id + ".jfr");
            recording.stop();
            recording.dump(file);
            recording.close();
            java.util.Map<String, Integer> hits = new java.util.HashMap<>();
            int all = 0;
            for (var e : jdk.jfr.consumer.RecordingFile.readAllEvents(file)) {
                var thread = e.hasField("sampledThread") ? e.getThread("sampledThread") : null;
                if (thread == null || !"Render thread".equals(thread.getJavaName()) || e.getStackTrace() == null) continue;
                String at = "game";
                for (var f : e.getStackTrace().getFrames()) {
                    String type = f.getMethod().getType().getName();
                    if (type.startsWith("com.newuniverse.")) { at = type.substring(type.lastIndexOf('.') + 1) + "." + f.getMethod().getName() + ":" + f.getLineNumber(); break; }
                }
                hits.merge(at, 1, Integer::sum);
                all++;
            }
            final int total = Math.max(1, all);
            hits.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(20)
                    .forEach(h -> log.info("[djinn speed] {} busy: {}% {}", id, h.getValue() * 100 / total, h.getKey()));
        } catch (Exception ex) {
            log.error("[djinn speed] {} not profiled", id, ex);
        }
    }

    /** A free vessel, attuned, in the main hand. */
    private static void vessel(ServerPlayer sp) {
        if (VesselAccess.isVessel(sp.getMainHandItem())) return;                                    // one vessel for all: a second copy calls the God of Order
        sp.getInventory().clearContent();
        for (var d : Relics.all()) {
            if (d.isPairHalf()) continue;
            ItemStack stack = RelicCatalog.newStack(d);
            if (!VesselAccess.isVessel(stack)) continue;
            sp.setItemInHand(InteractionHand.MAIN_HAND, stack);
            Attune.bind(sp, stack);
            return;
        }
    }

    private static void run(Minecraft mc, Player p, String... commands) {
        ClientShot.onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c); });
    }
}

package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.vfx.MixParts;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The flowing spells of the CI screenshot run (commit token [shot-flow]): Time and Sealing Magic and the three mixed spells in the real world, by day, near, at night, on the arms, and beside their older looks. CI only, client only. */
final class FlowShots {
    private FlowShots() {}

    /** what; the ticks at which a picture is taken. "old" = visual.flowingMagic off, "night" = at midnight. */
    private static final String[] TAKES = {
            "stasis 4 30 66", "clock 9 22 48", "rewind 4 18", "chains 11 21 50", "trinity 14 25 33 36", "starfall 14 30 38", "garden 16 26 34", "front 14 30 38",
            "scythe_walk 16 24 32", "scythe_front 20 26", "scythe_hand 14 24", "scythe_sword 14 24", "old_scythe_front 20",
            "gear_walk 16 24 32", "gear_front 20 26", "gear_hand 14 24", "gear_sword 14 24", "gear_mail_front 20", "scythe_mail_front 20",
            "crush 8 13 19 23 25", "orb 9 11 40", "box 9 11 40", "ward 12 20 60", "ward_out 12 20 60", "ward_front 60", "blue_crush 14", "blue_orb 40", "blue_box 40", "blue_ward_out 60", "blue_chains 40", "bluegold_crush 14", "bluegold_ward_out 60", "silver_orb 40", "silver_ward_out 60", "silver_chains 40", "old_crush 25", "old_orb 40", "old_ward_out 60",
            "accel_walk 16 24 32", "accel_front 20 26", "accel_hand 14 24", "accel_sword 14 24", "barrier 40", "barrier_out 40", "crowd 30",
            "old_stasis 30", "old_clock 22", "old_rewind 18", "old_accel_front 20", "old_chains 21", "old_trinity 25 32", "old_barrier 40", "old_barrier_out 40",
            "night_stasis 30", "night_clock 22", "night_chains 21", "night_trinity 32", "night_starfall 30"};
    private static int step = -1, take, pic, at;

    private static void run(Minecraft mc, String... commands) { for (String c : commands) mc.player.connection.sendCommand(c); }

    private static void play(VfxShape s, Vec3 from, Vec3 to, int ticks, float power, int follow, long seed) { VfxManager.get().spawn(new VfxPayload(s.ordinal(), from, to, 0, ticks, power, follow, seed)); }

    /** A seal in the colour the take asks for. */
    private static void seal(VfxShape s, Vec3 from, Vec3 to, int ticks, float power, int follow) {
        String f = TAKES[take];
        var t = com.newuniverse.nusmp.seal.SealTint.values()[f.startsWith("blue_") ? 1 : f.startsWith("bluegold_") ? 2 : f.startsWith("silver_") ? 3 : 0];
        VfxManager.get().spawn(new VfxPayload(s.ordinal(), from, to, t.argb(), ticks, power, follow, 7));
    }

    private static void cast(Minecraft mc, Player p, String what) {
        Villager v = mc.level.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(16)).stream().findFirst().orElse(null);
        Vec3 foot = v == null ? p.position().add(0, 0, 7) : v.position(), mid = foot.add(0, 0.98, 0), far = foot;
        int id = v == null ? -1 : v.getId();
        switch (what) {
            case "stasis" -> play(VfxShape.TIME_STASIS, mid, mid, 70, 1.42f / 0.6f, id, 7);
            case "clock" -> play(VfxShape.TIME_CLOCK, far, far.add(0, 10, 0), 80, 8, -1, 7);
            case "rewind" -> play(VfxShape.TIME_REWIND, foot.add(0, 0.05, 0), foot.add(0, 1, 0), 40, 1.6f, -1, 7);
            case "chains" -> seal(VfxShape.SEAL_CHAINS, mid, foot, 80, 1.08f, -1);
            case "trinity" -> play(VfxShape.SEAL_TRINITY, mid, foot, 40, 1.2f, -1, 7);
            case "barrier", "barrier_out" -> play(VfxShape.SEAL_CHAINS, p.position(), p.position().add(0, 1, 0), 160, 2.4f, p.getId(), 7);
            case "crush" -> seal(VfxShape.SEAL_STAR, mid, foot, 40, 1.12f, -1);
            case "orb" -> seal(VfxShape.SEAL_ORB, mid, foot, 100, 1.08f, -1);
            case "box" -> seal(VfxShape.SEAL_BOX, mid, foot, 80, 1.08f, -1);
            case "ward", "ward_out", "ward_front" -> seal(VfxShape.SEAL_WARD, p.position(), p.position().add(0, 1, 0), 160, 2.4f, p.getId());
            case "crowd" -> { for (int i = 0; i < 16; i++) { Vec3 c = foot.add((i % 4 - 1.5) * 3.2, 0.98, i / 4 * 3.2); play(VfxShape.TIME_STASIS, c, c, 70, 1.33f / 0.6f, -1, i); } }
            case "starfall" -> mix(far, "FLAME", "STAR");
            case "garden" -> mix(far, "EYE", "BRIAR");
            case "front" -> mix(far, "STORM", "GRAVITY");
            case "scythe_walk", "scythe_front", "scythe_hand", "scythe_sword" -> play(VfxShape.SLASH_BLADES, p.position(), p.position().add(0, 1, 0), 60, 1, p.getId(), 7);
            case "scythe_mail_front" -> play(VfxShape.SLASH_BLADES, p.position(), p.position().add(0, 1, 0), 60, 1, p.getId(), 7);
            case "gear_walk", "gear_front", "gear_hand", "gear_sword", "gear_mail_front" -> { play(VfxShape.THUNDER_GLOVES, p.position(), p.position().add(0, 1, 0), 60, 1, p.getId(), 7); play(VfxShape.THUNDER_BOOTS, p.position(), p.position().add(0, 1, 0), 60, 1, p.getId(), 7); }
            default -> play(VfxShape.TIME_ACCEL, p.position(), p.position().add(0, 1, 0), 60, 1, p.getId(), 7);
        }
    }

    private static void mix(Vec3 c, String a, String b) { play(VfxShape.MIX_NOVA, c, c.add(0, 1, 0), 46, 4.6f, -1, MixParts.bits(a, b) | MixParts.NAMED | 2); }

    private static boolean arms(String what) { return what.startsWith("accel") || what.startsWith("scythe") || what.startsWith("gear"); }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s < 0) {
            run(mc, "clear @s", "kill @e[type=!minecraft:player]", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "tp @s 200 -60 200 0 4", "time set noon");
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1600, 900);
            mc.resizeDisplay();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            return 80;
        }
        if (s == 0) { run(mc, "summon minecraft:villager 200 -60 206 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]}"); return 40; }
        if (take >= TAKES.length) { SolidSpells.setFlowing(true); mc.options.keyUp.setDown(false); mc.options.setCameraType(CameraType.FIRST_PERSON); return 0; }
        String[] f = TAKES[take].split(" ");
        String what = f[0].replace("old_", "").replace("night_", "").replace("bluegold_", "").replace("blue_", "").replace("silver_", "");
        if (pic == 0) {                                                                          // set the scene
            VfxManager.get().clear();
            SolidSpells.setFlowing(!f[0].startsWith("old_"));
            boolean arms = arms(what), big = "clock crowd".contains(what), wide = "starfall garden front".contains(what);
            run(mc, f[0].startsWith("night_") ? "time set midnight" : "time set noon", "tp @s 200 -60 " + (what.endsWith("_walk") ? 190 : big ? 194 : wide ? 196 : 201) + " 0 " + (big ? -6 : wide ? -8 : 8),
                    "item replace entity @s weapon.mainhand with " + (what.endsWith("_sword") ? "minecraft:iron_sword" : "air"),
                    "item replace entity @s armor.chest with " + (what.contains("mail") ? "minecraft:iron_chestplate" : "air"), "item replace entity @s armor.feet with " + (what.contains("mail") ? "minecraft:iron_boots" : "air"));
            mc.options.setCameraType(what.endsWith("_walk") || what.endsWith("_out") ? CameraType.THIRD_PERSON_BACK : what.endsWith("_front") ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
            mc.options.hideGui = !arms || what.endsWith("_walk") || what.endsWith("_front");     // the hand is drawn with the screen's own things only
            pic = 1; at = 0;
            return 25;
        }
        if (at == 0) {
            cast(mc, p, what);
            mc.options.keyUp.setDown(what.endsWith("_walk"));
        } else {
            ClientShot.shot(mc, "system_flow_" + (take < 10 ? "0" : "") + take + "_" + f[0] + "_t" + at);
            ClientShot.say("flow: " + f[0] + " at " + at + ", " + mc.getFps() + " frames a second");
            pic++;
        }
        if (pic >= f.length) { mc.options.keyUp.setDown(false); take++; pic = 0; return 5; }
        int to = Integer.parseInt(f[pic]), wait = to - at;
        if (what.endsWith("_front") || pic == 2 && arms(what) && !what.endsWith("_walk")) p.swing(InteractionHand.MAIN_HAND);
        at = to;
        return wait;
    }
}

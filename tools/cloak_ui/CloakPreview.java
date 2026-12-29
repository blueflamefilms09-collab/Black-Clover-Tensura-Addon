package com.newuniverse.nusmp.client.cloak;

import com.newuniverse.nusmp.client.gacha.menu.GachaPreview;
import com.newuniverse.nusmp.cloak.CloakRules;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * The Cloak Table screen without the game (the player on the stand needs the game). From the repo root:
 * javac --release 21 -d /tmp/ct -sourcepath src/main/java tools/gacha_ui/GachaPreview.java tools/cloak_ui/CloakPreview.java && java -cp /tmp/ct com.newuniverse.nusmp.client.cloak.CloakPreview out_dir width height
 */
public final class CloakPreview {
    public static void main(String[] a) throws Exception {
        int w = Integer.parseInt(a[1]), h = Integer.parseInt(a[2]); new File(a[0]).mkdirs(); Map<String, String> lang = new HashMap<>();
        for (String l : Files.readAllLines(Path.of("tools/lang/cloak.json"))) { String[] q = l.trim().split("\": \"", 2); if (q.length == 2) lang.put(q[0].substring(1), q[1].replaceAll("\",?$", "").replace("\\\"", "\"")); }
        String[] ids = {"spirit_core_fire", "spirit_core_water", "spirit_core_wind", "devil_core_liebe", "devil_core_zagred", "devil_core_megicula", "core_aegis", "core_striker", "core_wellspring_ki", "shadow_core", "golem_core", "slime_core", "core_a_standard", "core_s_beast"};
        Map<String, Consumer<CloakPages>> d = new LinkedHashMap<>();
        d.put("main", p -> { p.cores.add("anime_multiverse:devil_core_liebe"); p.mx = 40; p.my = 80; }); d.put("pick", p -> { p.cores.add("anime_multiverse:spirit_core_fire"); p.canChange = p.change = true; p.open = 1; p.mx = 380; p.my = 64; p.cut = CloakRules.sampleCut(1); p.badge = CloakRules.sampleBadge(1); });
        d.put("poor", p -> { p.haveWool = 3; p.noDye.add(14); p.lacking = 1; p.cut = CloakRules.sampleCut(5); p.badge = CloakRules.sampleBadge(5); }); d.put("empty", p -> { p.open = 0; p.all = List.of(); });
        for (var e : d.entrySet()) {
            GachaPreview c = new GachaPreview(w, h); CloakPages p = new CloakPages(c, s -> lang.getOrDefault(s, s)); p.k.left = -c.ox / c.s; p.k.top = -c.oy / c.s; p.k.right = 480 + c.ox / c.s; p.k.bottom = 270 + c.oy / c.s; List<CloakPages.Core> all = new ArrayList<>();
            for (String i : ids) all.add(new CloakPages.Core("anime_multiverse:" + i, i, "Spirit Core: Fire", "+7% more fire damage, 35% less from burning", 1)); p.all = all; p.icons = new Object[]{"spirit_core_light", "spirit_core_wind", "spirit_core_earth", "spirit_core_fire"};
            p.wool = 8; p.haveWool = 64; p.string = 4; p.haveString = 9; p.dyes = new TreeSet<>(List.of(1, 14, 15)); p.badge = CloakRules.READY[4]; e.getValue().accept(p); p.draw(1000);
            BufferedImage i = new BufferedImage(w, h, 1); for (int j = 0; j < w * h; j++) i.setRGB(j % w, j / w, (int) c.px[j * 3] << 16 | (int) c.px[j * 3 + 1] << 8 | (int) c.px[j * 3 + 2]); ImageIO.write(i, "png", new File(a[0], e.getKey() + ".png")); System.out.println(e.getKey() + " quads " + c.quads);
        }
        System.exit(0);
    }
}

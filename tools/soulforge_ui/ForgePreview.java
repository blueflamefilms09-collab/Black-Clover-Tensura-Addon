package com.newuniverse.nusmp.client.soulforge;

import com.newuniverse.nusmp.client.gacha.menu.GachaPreview;
import com.newuniverse.nusmp.client.soulforge.ForgeModel.Row;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * The Soul Forge screen without the game: the mod's own page code, pictures as files. From the repo root (ITEMS: a folder with nether_star.png, enchanted_book.png, ... only for the preview):
 * javac --release 21 -d /tmp/sf -sourcepath src/main/java tools/gacha_ui/GachaPreview.java tools/soulforge_ui/ForgePreview.java src/main/java/com/newuniverse/nusmp/client/{ui/art/ArtInk,soulforge/Forge{Atlas,Model,Pages}}.java
 * java -cp /tmp/sf com.newuniverse.nusmp.client.soulforge.ForgePreview out_dir ITEMS width height [names...]
 */
public final class ForgePreview {
    static Row row(String a, String b, String an, String bn, int mastery, String item, String name, int need, int have, long ep) { return new Row(a, "icon:skill/" + a, "icon:skill/" + b, an, bn, mastery, item, name, need, have, ep, false); }
    public static void main(String[] a) throws Exception {
        int w = Integer.parseInt(a[2]), h = Integer.parseInt(a[3]); Set<String> only = new HashSet<>(Arrays.asList(a).subList(4, a.length)); new File(a[0]).mkdirs(); double N = 1000;
        List<Row> rows = List.of(row("new_order", "themis", "New Order", "Themis", 100, "enchanted_book", "Enchanted Book", 1, 1, 0), row("summoner", "lord_of_summons", "Summoner", "Lord of Summons", 100, "ender_eye", "Eye of Ender", 8, 3, 0), row("book_maker", "all_fiction", "Book Maker", "All Fiction", 74, "enchanted_book", "Book and Quill", 1, 0, 0),
                row("argonaut", "heros_argonaut", "Argonaut", "Hero's Argonaut", 31, "bell", "Bell", 1, 1, 0), row("unlimited_gacha", "unlimited_gacha_ultimate", "Unlimited Gacha", "Unlimited Gacha Ultimate", 12, "nether_star", "Block of Emerald", 8, 0, 0), row("sword_saint", "heavenly_rider_emperor", "Sword Saint", "Heavenly Rider Emperor", 100, "nether_star", "Nether Star", 1, 1, 500000));
        Map<String, Consumer<ForgePages>> d = new LinkedHashMap<>();
        d.put("missing", p -> { p.m.cores = 0; p.m.empty = 2; p.m.pick(1); }); d.put("ready", p -> { p.mx = 300; p.my = 238; }); d.put("lights", p -> { p.relight(); for (int i = 0; i < 5; i++) p.draw(N - 1 + i * .08); });
        d.put("charge", p -> p.born = N - .8); d.put("strike", p -> p.born = N - 1.25); d.put("born", p -> p.born = N - 3.2); d.put("mastery", p -> { p.m.cores = 0; p.m.pick(3); }); d.put("ep", p -> p.m.pick(5)); d.put("none", p -> p.m.rows(List.of())); d.put("free", p -> { p.m.free = true; p.m.pick(1); });
        for (var e : d.entrySet()) {
            if (!only.isEmpty() && !only.contains(e.getKey())) continue;
            boolean[] show = {false}; GachaPreview c = new GachaPreview(w, h) { @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) { if (show[0]) super.quad(t, add, x, y, u0, v0, u1, v1, c0, c1, c2, c3); } @Override public void item(Object o, float x, float y, float z) { File f = new File(a[1], o + ".png"); super.item(f.exists() ? "@" + f.getAbsolutePath() : o, x, y, z); } };
            ForgeModel m = new ForgeModel(); m.cores = 1; m.rows(rows); ForgePages p = new ForgePages(c, m); p.k.left = -c.ox / c.s; p.k.top = -c.oy / c.s; p.k.right = 480 + c.ox / c.s; p.k.bottom = 270 + c.oy / c.s;
            p.draw(N - 9); p.settle(); e.getValue().accept(p); if (!e.getKey().equals("lights")) for (double t = N - 5; t < N; t += .1) p.draw(t); show[0] = true; p.draw(N);
            BufferedImage i = new BufferedImage(w, h, 1); for (int j = 0; j < w * h; j++) i.setRGB(j % w, j / w, (int) c.px[j * 3] << 16 | (int) c.px[j * 3 + 1] << 8 | (int) c.px[j * 3 + 2]); ImageIO.write(i, "png", new File(a[0], e.getKey() + ".png")); System.out.println(e.getKey() + ": " + c.quads + " quads");
        }
        System.exit(0);
    }
}

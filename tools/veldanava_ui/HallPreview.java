package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaPreview;
import com.newuniverse.nusmp.client.nameless.hall.HallModel.Skill;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * The Veldanava hall without the game: the mod's own code. From the repo root (ICONS: a folder with black_flame.png, ... only for the preview):
 * javac --release 21 -d /tmp/vh -sourcepath src/main/java tools/gacha_ui/GachaPreview.java tools/veldanava_ui/HallPreview.java src/main/java/com/newuniverse/nusmp/client/{ui/art/ArtInk,nameless/hall/Hall{Atlas,Mesh,Scene,Life,Model,Pages}}.java
 * java -cp /tmp/vh:src/main/resources com.newuniverse.nusmp.client.nameless.hall.HallPreview ICONS still out.png width height step mouse_x mouse_y pick [seconds since the hall opened]
 * java ... HallPreview ICONS film width height first last fps > raw rgb frames (pipe to ffmpeg)
 */
public final class HallPreview {
    static final String[][] SET = {
        {"paralysis|Paralysis|Locks up the body of whatever you touch.", "poison|Poison|Poison that bites through armour."},
        {"shadow_bind|Shadow Bind|Nails a foe to its own shadow.", "gravity_field|Gravity Field|Crush a circle of ground under heavy gravity.", "curse_bind|Curse Bind|A word that roots the target in place."},
        {"corrosion|Corrosion|Eats away armour and flesh.", "darkness_cannon|Darkness Cannon|A heavy shot of pure darkness.", "dark_cube|Dark Cube|Lock a foe inside a cube of black."},
        {"true_darkness|True Darkness|A darkness that swallows light itself.", "mortal_fear|Mortal Fear|The dread of death itself; breaks the will to fight.", "black_flame|Black Flame|Breathe black flames, fireballs and hell flares at your enemies.", "hellfire|Hellfire|A pillar of fire that burns the soul.", "*reaper|Reaper|Cuts the thread between body and soul."},
        {"gravity_domination|Gravity Domination|Bend the weight of everything around you.", "ultraspeed_regeneration|Ultraspeed Regeneration|Wounds close as fast as they open.", "infinite_regeneration|Infinite Regeneration|Come back from almost nothing.", "reaper|Reaper|Cuts the thread between body and soul.", "*magic_darkness_transform|Magic Darkness Transform|Turn your own magic into darkness."}};
    static HallModel model(String icons, int step) {
        HallModel m = new HallModel(); m.step = step; List<Skill> l = new ArrayList<>(); for (String s : SET[step]) { boolean g = s.startsWith("*"); String[] q = (g ? s.substring(1) : s).split("\\|"); File f = new File(icons, q[0] + ".png"); l.add(new Skill(l.size(), q[1], q[2], "icon:@" + (f.exists() ? f : new File(icons, "reaper.png")), g)); } m.skills = l; return m;
    }
    /** -Dhall=host,kind shows another host with the lines of ICONS/<kind>.txt: picture|name|text|left corner. */
    static HallModel other(String icons, HallModel m) {
        String o = System.getProperty("hall"); if (o == null) return m; m.host = o.charAt(0) - '0'; m.kind = o.charAt(2) - '0'; if (m.kind == 0) return m; List<Skill> l = new ArrayList<>();
        try { for (String s : java.nio.file.Files.readAllLines(new File(icons, m.kind + ".txt").toPath())) { String[] q = s.split("\\|"); l.add(new Skill(l.size(), q[1], q[2], "icon:@" + q[0], false, null, q[3])); } } catch (IOException e) { throw new RuntimeException(e); }
        m.skills = l; return m;
    }
    static HallPages pages(GachaPreview c, HallModel m) { HallPages p = new HallPages(c, m); p.k.left = -c.ox / c.s; p.k.top = -c.oy / c.s; p.k.right = 480 + c.ox / c.s; p.k.bottom = 270 + c.oy / c.s; return p; }
    /** The film: the pointer walks over the stands, rests on some, chooses the third and takes it. Seconds, x, y. */
    static final double[][] WAY = {{0, 240, 120}, {1.2, 240, 120}, {2.4, 60, 150}, {3.2, 60, 150}, {4.8, 420, 150}, {5.6, 420, 150}, {6.8, 100, 60}, {7.4, 100, 60}, {8.4, 146, 175}, {9.1, 146, 175}, {9.9, 194, 175}, {10.6, 194, 175}, {11.4, 240, 172}, {12.3, 240, 172}, {13.1, 334, 172}, {14.0, 334, 172}, {14.8, 240, 172}, {15.6, 240, 172}, {16.4, 240, 252}, {17.2, 240, 252}, {99, 240, 252}};
    /** The film: he wakes up and waits for {@code LATE} seconds, then the pointer starts to move. */
    static final double LATE = 14;
    static void at(HallPages p, double t) {
        t = Math.max(0, t - LATE); double now = t + LATE;
        int i = 0; while (WAY[i + 1][0] < t) i++; double f = (t - WAY[i][0]) / (WAY[i + 1][0] - WAY[i][0]); f = f * f * (3 - 2 * f); p.mx = WAY[i][1] + (WAY[i + 1][1] - WAY[i][1]) * f; p.my = WAY[i][2] + (WAY[i + 1][2] - WAY[i][2]) * f;
        p.m.pick = t < 8.7 ? -1 : t < 10.2 ? 0 : t < 11.8 ? 1 : t < 13.5 ? 2 : t < 15.2 ? 4 : 2; p.given = t > 17 ? 17 + now - t : -1; if (t > 17 + HallPages.GIFT + .1) { p.given = -1; p.m.pick = -1; }
    }
    public static void main(String[] a) throws Exception {
        boolean film = a[1].equals("film"); int o = film ? 2 : 3, w = Integer.parseInt(a[o]), h = Integer.parseInt(a[o + 1]); boolean[] show = {true};
        GachaPreview c = new GachaPreview(w, h) {
            @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) { if (show[0]) super.quad(t, add, x, y, u0, v0, u1, v1, c0, c1, c2, c3); }
            @Override public void mesh(String t, float[] m, int n, int[] rgb) { if (show[0]) super.mesh(t, m, n, rgb); }
        };
        if (!film) {
            HallPages p = pages(c, other(a[0], model(a[0], Integer.parseInt(a[5])))); show[0] = false; if (a.length <= 9) p.wake(99); p.draw(99); p.mx = Double.parseDouble(a[6]); p.my = Double.parseDouble(a[7]); p.m.pick = Integer.parseInt(a[8]); double end = a.length > 9 ? 99 + Double.parseDouble(a[9]) : 101.9; for (double t = 99; t < end; t += .05) p.draw(t); show[0] = true; c.quads = c.runs = 0; p.draw(end); write(c, w, h, a[2]); System.out.println(c.quads + " quads, " + c.runs + " draws"); System.exit(0);
        }
        int first = Integer.parseInt(a[4]), end = Integer.parseInt(a[5]); double fps = Double.parseDouble(a[6]); HallPages p = pages(c, other(a[0], model(a[0], 3))); OutputStream out = new BufferedOutputStream(System.out, 1 << 20); byte[] b = new byte[w * h * 3];
        int[] at = {0, -1}; p.life.cue = n -> { if (at[0] >= first) System.err.println("CUE " + at[0] / fps + " " + n); }; boolean gave = false;
        for (int f = 0; f < end; f++) { at[0] = f; show[0] = f >= first; at(p, f / fps); if (p.m.pick != at[1]) { at[1] = p.m.pick; if (at[1] >= 0) p.life.cue.accept("choose"); } if (p.given >= 0 != gave) { gave = !gave; if (gave) p.life.cue.accept("gift"); } p.draw(f / fps); if (f < first) continue; for (int i = 0; i < b.length; i++) b[i] = (byte) (int) c.px[i]; out.write(b); }
        out.flush(); System.exit(0);
    }
    static void write(GachaPreview c, int w, int h, String to) throws IOException { BufferedImage i = new BufferedImage(w, h, 1); for (int j = 0; j < w * h; j++) i.setRGB(j % w, j / w, (int) c.px[j * 3] << 16 | (int) c.px[j * 3 + 1] << 8 | (int) c.px[j * 3 + 2]); ImageIO.write(i, "png", new File(to)); }
}

package com.newuniverse.nusmp.client.ui.system;

import com.newuniverse.nusmp.client.saiyan.SaiyanSystemPanel;
import com.newuniverse.nusmp.saiyan.system.SaiyanView;
import com.newuniverse.nusmp.saiyan.system.SaiyanView.Line;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Draws every page of a pop-up into PNG files WITHOUT Minecraft, and checks that nothing leaves the window and every button answers. java ...PanelPreview [folder with textures/gui] [out folder] */
public final class PanelPreview {
    static final int S = 3;
    static String textures;
    static final class Pic implements UiInk {
        final BufferedImage img = new BufferedImage(380 * S, 290 * S, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = img.createGraphics();
        boolean quiet;                       // the sweeps only test layout and clicks: no pictures, fast
        Pic() { g.setPaint(new GradientPaint(0, 0, new Color(0x6FA0D8), 0, 290 * S, new Color(0x4C7A3A))); g.fillRect(0, 0, img.getWidth(), img.getHeight()); g.setColor(new Color(0, 0, 8, 102)); g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.scale(S, S); g.translate(20, 14); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9)); }
        public void fill(int x, int y, int w, int h, int c) { if (w <= 0 || h <= 0) return; g.setColor(new Color(c, true)); g.fillRect(x, y, w, h); }
        public void gradient(int x, int y, int w, int h, int a, int b) { g.setPaint(new GradientPaint(0, y, new Color(a, true), 0, y + h, new Color(b, true))); g.fillRect(x, y, w, h); }
        public int width(String s) { int w = 0; for (char c : s.toCharArray()) w += "i.,:;!'|".indexOf(c) >= 0 ? 2 : c == 'l' ? 3 : " It[]".indexOf(c) >= 0 ? 4 : "fk<>()\"*{}".indexOf(c) >= 0 ? 5 : c == '@' || c == '~' ? 7 : 6; return w; }      // widths of the game's default font
        public void text(String s, int x, int y, int c) {
            if (x < 0 || y < 0 || x + width(s) > SystemPanel.W + 1 || y + 8 > SystemPanel.H) throw new AssertionError("text leaves the window: " + s);
            int at = x; for (char ch : s.toCharArray()) { String q = "" + ch; g.setColor(new Color(0, 0, 0, 170)); g.drawString(q, at + .7F, y + 7.7F); g.setColor(new Color(c, true)); g.drawString(q, at, y + 7); at += width(q); } }
        public void picture(String id, float mx, float my, float size, float deg, float a) {
            if (quiet) return; File f = new File(textures, id + ".png"); if (!f.exists()) return;
            try { BufferedImage p = ImageIO.read(f); Composite o = g.getComposite(); AffineTransform t = g.getTransform(); g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, Math.min(1, a)))); g.translate(mx, my); g.rotate(Math.toRadians(deg)); g.drawImage(p, (int) (-size / 2), (int) (-size / 2), (int) size, (int) size, null); g.setTransform(t); g.setComposite(o); } catch (Exception e) { throw new RuntimeException(e); } }
    }
    static Line l(String id, String n, String r, int st, double p, String tip) { return new Line(id, n, r, st, (float) p, tip); }
    static SaiyanView sample() {
        return new SaiyanView(true, "Saiyan warrior", "Legendary", 468_200, 1_000_000, 8200, 12000, 74, 100, 3, 4, "Super Saiyan 2", "Limitless Warrior", "Wukong, God of Limitless Combat", false, 1F,
            List.of(l("a", "Limit Break", "Level 2 / 3", 2, .66, "+2% damage for every 5 s in the same fight, up to +40%."), l("b", "Fast Learner", "Level 1 / 3", 2, .33, "The same attack hurts you less each time."), l("c", "Zenkai Blood", "Level 3 / 3", 3, 1, "Zenkai gains are 50% larger."),
                l("d", "Kamehameha", "6% Ki, 10 s", 2, .33, "Hold to charge, release to fire. Can be bent while it flies."), l("e", "Kaio-ken Burst", "4% Ki, 20 s", 1, 0, "8 s: one more Kaio-ken stage."), l("f", "Instant Transmission", "5% Ki, 8 s", 1, 0, "Appear behind the foe you look at.")),
            forms(), arts(), List.of(l("p", "Physical", "312 / 400", 1, .78, "Fight and move under gravity."), l("k", "Ki", "250 / 250", 3, 1, "Use Ki arts."), l("m", "Martial", "141 / 300", 1, .47, "Rock, Scissors 'N' Paper and melee."), l("d", "Divine", "0 / 20", 0, 0, "Opens with the God ritual.")),
            List.of(l("db_goku", "Goku: Limitless Warrior", "yours, 100%", 2, 1, "Trial: survive 60 s against Goku without a finisher."), l("db_vegeta", "Vegeta: Saiyan Prince", "2 / 5 kills", 1, .4, "Kill a foe while below 25% life, five times."), l("db_gohan", "Gohan: Half-Saiyan Scholar", "locked", 0, .1, "Read 5 codex pages, save allies 10 times."), l("db_broly", "Broly: Legendary Berserker", "locked", 0, 0, "Kill 20 foes as a Great Ape in one night.")),
            List.of("New form: Super Saiyan 2", "Zenkai! Battle Power +18%", "Limit Break reached level 2"), "Your unique skill is mastered. The trial of Goku is waiting for you.");
    }
    static List<Line> forms() { String[] n = {"Base", "Kaio-ken", "False Super Saiyan", "Super Saiyan", "Super Saiyan Full Power", "Super Saiyan 2", "Super Saiyan 3", "Super Saiyan 4", "SS4 Full Power", "SS4 Limit Breaker", "Super Saiyan God", "Super Saiyan Blue", "Perfected Blue", "Blue Kaio-ken", "Ultra Instinct Sign", "Perfected Ultra Instinct", "True Ultra Instinct"};
        List<Line> o = new ArrayList<>(); for (int i = 0; i < n.length; i++) o.add(l("f" + i, n[i], i < 4 ? "mastered" : i == 5 ? "41%" : i == 4 ? "88%" : "locked", i < 4 ? 3 : i == 5 ? 2 : i == 4 ? 1 : 0, i < 4 ? 1 : i == 5 ? .41 : i == 4 ? .88 : 0, i > 5 ? "Needs more Battle Power." : "Click to choose this form.")); return o; }
    static List<Line> arts() { List<Line> o = new ArrayList<>(); int i = 0; for (String s : "Ki Blast,Rapid Ki Barrage,Ki Wave,Ki Barrier,Ki Deflection,Energy Transfer,Ki Suppression,Senses,Vanish,Afterimage,Dragon Fist,God Bind,Spirit Bomb,Meteor Combination,Warrior's Counter,Combat Instinct,Ki Reinforcement,Gravity Training,Rock, Scissors 'N' Paper,Giant Ki Avatar,Spirit Sword,Riot Javelin,Big Bang Attack,Masenko".split(",")) o.add(l("a" + i, s, i < 4 ? "slot " + (i + 1) : "", i++ < 4 ? 2 : 1, -1, s)); return o; }

    public static void main(String[] a) throws Exception {
        textures = a.length > 0 ? a[0] : "."; File out = new File(a.length > 1 ? a[1] : "."); out.mkdirs();
        List<String> asked = new ArrayList<>(); SaiyanSystemPanel p = new SaiyanSystemPanel(sample(), (w, id) -> asked.add(w + ":" + id));
        Pic test = new Pic(); test.quiet = true;
        for (int age = 0; age < 120; age++) p.draw(test, -9, -9, age, true);                              // the whole opening, frame by frame
        Pic[] pages = new Pic[((SystemPanel) p).tabs().length];
        for (int i = 0; i < pages.length; i++) { p.open(i); for (int s = 0; s < 30; s++) { p.draw(test, 170, 120, 300, true); p.wheel(-1); } p.open(i); p.draw(pages[i] = new Pic(), i == 1 ? 60 : -9, i == 1 ? 125 : -9, 300 + i, true); }
        for (int y = 0; y < SystemPanel.H; y += 7) for (int x = 0; x < SystemPanel.W; x += 9) { p.draw(test, x, y, 400, false); int was = p.page(); p.click(x, y); if (x > 330 && p.page() == was && was < 6 && y % 40 == 0) p.open(was + 1); }
        p.open(2); p.draw(test, 0, 0, 1, false); asked.clear(); for (int i = 0; i < 4; i++) p.step(1); if (!p.press() || asked.isEmpty()) throw new AssertionError("keyboard does not reach the list");
        asked.clear(); p.open(0); p.draw(test, 0, 0, 1, false); p.click(250, SystemPanel.BOTTOM - 15); if (!asked.contains(SaiyanView.REQ_AWAKEN + ":")) throw new AssertionError("awaken button");
        BufferedImage all = new BufferedImage(380 * S * 2, 290 * S * 2, BufferedImage.TYPE_INT_RGB); int[] pick = {0, 1, 2, 5};
        for (int i = 0; i < 4; i++) all.getGraphics().drawImage(pages[pick[i]].img, i % 2 * 380 * S, i / 2 * 290 * S, null);
        ImageIO.write(all, "png", new File(out, "saiyan_system_menu.png")); System.out.println("ALL OK");
    }
}

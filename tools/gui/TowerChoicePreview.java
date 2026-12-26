package com.newuniverse.nusmp.client.wizard;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.wizard.MagicShelves.Shelf;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import org.lwjgl.glfw.GLFW;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pictures of the Tower Wizard's choice without the game: the REAL {@link TowerPage}, texts, textures and font; only the canvas is an image. The books are pictures of the real grimoire model
 * ({@code BOOKS/<magic>.png}, tools/grimoire_preview). Run by tools/gui/preview_tower_choice.py with: OUT_DIR BOOKS_DIR BACKGROUND.
 */
public final class TowerChoicePreview implements TowerCanvas {
    private static final String RES = "src/main/resources/assets/anime_multiverse/";
    private static final Map<String, String> LANG = new HashMap<>();
    private static Font font;
    private static File books;

    private final BufferedImage img = new BufferedImage(TowerPage.W, TowerPage.H, BufferedImage.TYPE_INT_ARGB);
    private final Graphics2D g = img.createGraphics();
    private static final Map<String, BufferedImage> PICTURES = new HashMap<>();

    private TowerChoicePreview(File background) throws Exception {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (background.isFile()) g.drawImage(ImageIO.read(background), 0, 0, TowerPage.W, TowerPage.H, null);
        fill(0, 0, TowerPage.W, TowerPage.H, 0x90100A08);
    }

    @Override public void fill(int x1, int y1, int x2, int y2, int argb) { g.setColor(new Color(argb, true)); g.fillRect(x1, y1, x2 - x1, y2 - y1); }

    @Override
    public void plate(int x, int y, int w, int h, int c, int fill, int line) {
        c = Math.max(2, Math.min(c, Math.min(w, h) / 2));
        int d = Math.max(1, c / 3);
        Polygon p = new Polygon(new int[]{x + c, x + w - d, x + w, x + w, x + w - c, x + d, x, x}, new int[]{y, y, y + d, y + h - c, y + h, y + h, y + h - d, y + c}, 8);
        g.setColor(new Color(fill)); g.fillPolygon(p); g.setColor(new Color(line)); g.drawPolygon(p);
    }

    @Override public void gem(int cx, int cy, int r, int rgb) { for (int i = -r; i <= r; i++) fill(cx - (r - Math.abs(i)), cy + i, cx + (r - Math.abs(i)) + 1, cy + i + 1, 0xFF000000 | (i < 0 ? 0xFFF1C9 : rgb)); }

    private static BufferedImage picture(String path) {
        return PICTURES.computeIfAbsent(path, k -> { try { return ImageIO.read(new File(k)); } catch (Exception e) { throw new IllegalStateException(k, e); } });
    }

    private void blit(BufferedImage src, int x, int y, int w, int h, int u1, int v1, int u2, int v2, int argb) {
        BufferedImage t = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int j = Math.min(v1, v2); j < Math.max(v1, v2); j++) for (int i = Math.min(u1, u2); i < Math.max(u1, u2); i++) {
            int p = src.getRGB(i, j), out = 0;
            for (int s = 0; s < 32; s += 8) out |= (p >>> s & 255) * (argb >>> s & 255) / 255 << s;
            t.setRGB(i, j, out);
        }
        g.drawImage(t, x, y, x + w, y + h, u1, v1, u2, v2, null);
    }

    @Override
    public void part(Part p, int x, int y, int w, int h, boolean mirror, int argb) {
        blit(picture(RES + "textures/gui/tower/choice.png"), x, y, w, h, mirror ? p.u + p.w : p.u, p.v, mirror ? p.u : p.u + p.w, p.v + p.h, argb);
    }

    @Override public void corner(int x, int y, boolean right, boolean bottom) { blit(picture(RES + "textures/gui/gs/b/corner.png"), x, y, 92, 92, right ? 96 : 0, bottom ? 96 : 0, right ? 0 : 96, bottom ? 0 : 96, -1); }

    @Override public void icon(String name, int x, int y, int size) { blit(picture(RES + "textures/skill/grimoire/" + name + ".png"), x, y, size, size, 0, 0, 32, 32, -1); }

    @Override
    public void book(GrimoireCover cover, MagicType magic, float cx, float cy, float h) {
        File f = new File(books, (cover == GrimoireCover.THREE_LEAF ? "" : cover.name().toLowerCase(Locale.ROOT) + "_") + magic.name().toLowerCase(Locale.ROOT) + ".png");
        BufferedImage b = picture(f.getPath());
        float w = h * b.getWidth() / b.getHeight();
        BufferedImage small = new BufferedImage(Math.round(w), Math.round(h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D s = small.createGraphics();
        s.drawImage(b.getScaledInstance(small.getWidth(), small.getHeight(), java.awt.Image.SCALE_AREA_AVERAGING), 0, 0, null);
        g.drawImage(small, Math.round(cx - w / 2), Math.round(cy - h / 2), null);
    }

    private static Font at(float size) { return font.deriveFont(size * 11f); }

    @Override public void text(String s, int x, int y, float size, int rgb) { g.setFont(at(size)); g.setColor(new Color(rgb)); g.drawString(s, x, y + size * 8.25f); }

    @Override public int width(String s, float size) { return (int) Math.round(at(size).getStringBounds(s, new java.awt.font.FontRenderContext(null, true, true)).getWidth()); }

    @Override public void lift() {}

    /** The texts of the grimoires, which the game asks of the registered books. */
    private static final class Host implements TowerPage.Host {
        @Override public String word(String key) { return LANG.getOrDefault("anime_multiverse.tower." + key, key); }
        @Override public String about(MagicType m) { return LANG.getOrDefault("anime_multiverse.skill." + skill(m) + ".description", ""); }
        private static String skill(MagicType m) {
            String n = m == MagicType.FLAME ? "fire" : m.name().toLowerCase(Locale.ROOT);
            return LANG.containsKey("anime_multiverse.skill.book_" + n + ".description") ? "book_" + n : "grimoire_" + n;
        }
        @Override public List<String> pages(MagicType m) { return m == MagicType.FLAME ? List.of("Exploding Fireball", "Sol Linea", "Calderos") : m == MagicType.SONG ? List.of("Staccato Bolt", "Glissando", "Choir Field") : List.of("First page", "Second page", "Third page"); }
        @Override public void take(Road road, MagicType wish) {}
        @Override public void close() {}
        @Override public void sound(boolean page) {}
    }

    private static List<Shelf> shelves() throws Exception {
        List<Shelf> out = new ArrayList<>();
        for (var e : JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/anime_multiverse/tower/magic_tabs.json"))).getAsJsonObject().getAsJsonArray("shelves")) {
            var o = e.getAsJsonObject();
            out.add(new Shelf(o.get("tab").getAsString(), o.has("group") ? o.get("group").getAsString() : "", o.getAsJsonArray("magics").asList().stream().map(m -> MagicType.valueOf(m.getAsString())).filter(m -> m != MagicType.STORM).toList()));
        }
        return out;
    }

    public static void main(String[] a) throws Exception {
        JsonParser.parseString(Files.readString(Path.of(RES + "lang/en_us.json"))).getAsJsonObject().entrySet().forEach(e -> LANG.put(e.getKey(), e.getValue().getAsString()));
        font = Font.createFont(Font.TRUETYPE_FONT, new File(RES + "font/carlito.ttf"));
        books = new File(a[1]);
        String[] names = {"1_roads", "2_fire", "3_misc", "4_search", "5_last_question"};
        for (int i = 0; i < names.length; i++) {
            TowerPage page = new TowerPage(shelves(), true, true, new Host());
            if (i > 0) page.key(GLFW.GLFW_KEY_ENTER, false);
            if (i == 2) { page.key(GLFW.GLFW_KEY_TAB, true); for (char c : "song".toCharArray()) page.type(c); for (int k = 0; k < 4; k++) page.key(GLFW.GLFW_KEY_BACKSPACE, false); }
            if (i == 3) for (char c : "bl".toCharArray()) page.type(c);
            if (i == 4) page.key(GLFW.GLFW_KEY_ENTER, false);
            TowerChoicePreview c = new TowerChoicePreview(new File(a[2]));
            page.draw(c, 0.6f);
            BufferedImage rgb = new BufferedImage(TowerPage.W, TowerPage.H, BufferedImage.TYPE_INT_RGB);
            rgb.createGraphics().drawImage(c.img, 0, 0, null);
            ImageIO.write(rgb, "png", new File(a[0], names[i] + ".png"));
        }
    }
}

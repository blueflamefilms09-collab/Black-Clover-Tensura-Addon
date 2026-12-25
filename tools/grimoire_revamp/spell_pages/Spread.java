package com.newuniverse.nusmp.grimoire;
import java.awt.image.BufferedImage; import java.io.File; import java.nio.file.*; import java.util.*; import javax.imageio.ImageIO;
/** OUT_DIR EMBLEM MAGIC page "Name" ... : the two pages of a spell exactly as the game paints them. -Dcanon=owner for a named grimoire. */
public class Spread {
    static final String DIR = "src/main/resources/assets/anime_multiverse/textures/grimoire_pages/";
    static byte[] grey(String f, boolean level) throws Exception {
        BufferedImage in = ImageIO.read(new File(DIR + f)); byte[] m = new byte[in.getWidth() * in.getHeight()];
        for (int k = 0; k < m.length; k++) { int g = in.getRGB(k % in.getWidth(), k / in.getWidth()) & 255; if (!level && in.getColorModel().getNumComponents() == 1 && in.getType() != BufferedImage.TYPE_BYTE_INDEXED) g = in.getRaster().getSample(k % in.getWidth(), k / in.getWidth(), 0) * 255 / ((1 << in.getSampleModel().getSampleSize(0)) - 1); m[k] = level ? SpellPage.level(g) : (byte) g; }
        return m;
    }
    static SpellPage.Letters letters() throws Exception { return new SpellPage.Letters(grey("letters.png", false), 1024, Files.readAllLines(Path.of(DIR + "letters.txt"))); }
    public static int[] paint(BookLook look, CloverDesign d, BookMake make, String page, String name) throws Exception {
        String m = look.magic().toLowerCase(Locale.ROOT);
        SpellSign.Plan plan = SpellSign.plan(new SpellSign.Index(Files.readAllLines(Path.of(DIR + "pages.txt"))), look, page, f -> new File(DIR + f + ".png").exists());
        return CloverPainter.pages(SpellPage.compose(grey("blank/" + m + ".png", true), SpellSign.picture(plan, grey(plan.file() + ".png", true), page), letters(), name, CloverPainter.devil(look)), look, d, make);
    }
    public static void main(String[] a) throws Exception {
        for (int i = 2; i < a.length; i += 3) {
            BookLook look = BookLook.resolve(a[1], a[i], System.getProperty("canon"), 0, System.getProperty("fusion", ""));
            BufferedImage o = new BufferedImage(SpellPage.W, SpellPage.H, BufferedImage.TYPE_INT_RGB); o.setRGB(0, 0, SpellPage.W, SpellPage.H, paint(look, CloverDesign.of(look), BookMake.NONE, a[i + 1], a[i + 2]), 0, SpellPage.W);
            ImageIO.write(o, "png", new File(a[0], a[i].toLowerCase(Locale.ROOT) + "_" + a[i + 1] + "_pages.png"));
        }
    }
}

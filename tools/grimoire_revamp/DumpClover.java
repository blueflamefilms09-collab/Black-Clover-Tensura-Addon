import com.newuniverse.nusmp.grimoire.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Writes what the mod draws for clover grimoires, for tools/grimoire_revamp/preview_clover.py. Not part of the mod.
 * DumpClover OUT_DIR SPEC... ; SPEC = name,cover,magic,canon or -,fusion or -,open or "film"[,wear,grade,class,roll]
 */
public final class DumpClover {
    static byte[] sheet(String name) throws Exception {
        BufferedImage im = ImageIO.read(new File(System.getProperty("sheets", "src/main/resources") + "/assets/anime_multiverse/textures/grimoire_clover/" + name + ".png"));
        int w = im.getWidth();
        byte[] out = new byte[w * im.getHeight()];
        for (int i = 0; i < out.length; i++) out[i] = CloverPainter.level(im.getRaster().getSample(i % w, i / w, 0));
        return Boolean.getBoolean("half") && CloverPainter.scale(out) == 2 ? CloverPainter.half(out) : out;
    }

    static final boolean AURA = Boolean.getBoolean("aura");

    /** The glow as the camera of preview_clover.py sees it: -Dview=front, reader or onlooker. */
    static void glow(CloverDraw draw, CloverDraw.Sink sink, CloverMesh mesh, String body, float open, float wide, float alpha) {
        String view = System.getProperty("view", "front");
        double yaw = Math.toRadians(view.equals("reader") ? 180 : view.equals("onlooker") ? 24 : -28), pitch = Math.toRadians(view.equals("reader") ? 24 : view.equals("onlooker") ? 10 : 12), y = Math.sin(pitch), z = Math.cos(pitch);
        draw.glow(sink, mesh, body, open, 8 + (float) (-Math.sin(yaw) * z) * 900, 8 + (float) y * 900, 8 + (float) (Math.cos(yaw) * z) * 900, wide, alpha);
    }

    static void aura(CloverDraw draw, CloverDraw.Sink sink, CloverMesh.Body b, float open, int rank, float t, float k, float alpha) {
        int half = k < 1 ? 2 : 1;
        if (rank == 4 || rank == 3 && half == 1) for (int l = 0; l < 3; l++) for (int tone = 0; tone < CloverDraw.TONES; tone++) draw.brightStars(sink, l, rank == 4 ? CloverDraw.STARS / half : CloverDraw.FAINT_STARS, tone, 7, t, k, rank == 4 ? alpha : alpha * .7f);
        if (rank == 5) { draw.smoke(sink, b, open, CloverDraw.PUFFS / half, 7, t, k, alpha, false); draw.smoke(sink, b, open, CloverDraw.PUFFS / half, 7, t, k, alpha, true); }
    }

    public static void main(String[] args) throws Exception {
        for (int i = 1; i < args.length; i++) {
            String[] s = args[i].split(",");
            BookLook look = BookLook.resolve(s[1], s[2], s[3].equals("-") ? null : s[3], 0, s[4].equals("-") ? "" : s[4]);
            BookMake make = s.length < 10 ? BookMake.NONE : new BookMake(Integer.parseInt(s[6]), Integer.parseInt(s[7]), Integer.parseInt(s[8]), Integer.parseInt(s[9]));
            CloverDesign d = CloverDesign.of(look), e = CloverDesign.second(look);
            int[] px = CloverPainter.paint(sheet(d.sheet()), e == null ? null : sheet(e.sheet()), look, d, e, make);
            int pw = px.length == CloverPainter.W * CloverPainter.TALL ? CloverPainter.W : CloverPainter.W * 2;
            String spell = System.getProperty("spell." + s[0]);                 // -Dspell.NAME="page_id=Its Name": the pages of that spell, at their own size (four times the unit)
            if (spell != null) {
                String[] sp = spell.split("=");
                int[] big = new int[px.length * (1024 / pw) * (1024 / pw)], two = Spread.paint(look, d, make, sp[0], sp[1]);
                for (int k = 0; k < big.length; k++) big[k] = px[k / 1024 / (1024 / pw) * pw + k % 1024 / (1024 / pw)];
                for (int y = 0; y < SpellPage.H; y++) System.arraycopy(two, y * SpellPage.W, big, (640 + y) * 1024, SpellPage.W);
                px = big; pw = 1024;
            }
            BufferedImage im = new BufferedImage(pw, px.length / pw, BufferedImage.TYPE_INT_ARGB);
            im.setRGB(0, 0, pw, px.length / pw, px, 0, pw);
            ImageIO.write(im, "png", new File(args[0], s[0] + ".png"));
            String body = System.getProperty("body." + s[0], make.body(d));
            CloverDraw.Front front = d.front(body, look.emblem());
            CloverMesh mesh = CloverMesh.get();
            CloverDraw draw = new CloverDraw();
            boolean film = s[5].equals("film");
            for (int f = 0; f < (film ? 150 : 1); f++) {
                try (PrintWriter w = new PrintWriter(new File(args[0], film ? String.format(Locale.ROOT, "%s_%03d.txt", s[0], f) : s[0] + ".txt"))) {
                    w.printf(Locale.ROOT, "glow %06x%n", look.glowColor());
                    CloverDraw.Sink sink = (l, x, y, z, u, v, nx, ny, nz, a) -> w.printf(Locale.ROOT, "%s %.4f %.4f %.4f %.5f %.5f %.3f %.3f %.3f %.3f%n", l, x, y, z, u, v, a, nx, ny, nz);
                    if (!film && s[5].equals("0")) { CloverDraw.closed(sink, mesh, front); if (AURA) glow(draw, sink, mesh, body, 0, 1.8f, .5f); if (AURA) aura(draw, sink, mesh.body(body), 0, BookMake.rank(look.emblem()), 90, .6f, BookMake.rank(look.emblem()) == 5 ? .8f : .55f); continue; }
                    float t = f, open = film ? t < 40 ? 0 : t < 118 ? CloverPose.opening(t - 40) : CloverPose.closing(1, t - 118) : Float.parseFloat(s[5]);
                    CloverMesh.Body b = mesh.body(body);
                    draw.book(sink, mesh, front, open);
                    if (AURA && open > 0) glow(draw, sink, mesh, body, open, 2.2f, .5f * Math.min(1, open));
                    if (film) for (int k = 0; k < CloverPose.FIRST_LEAVES; k++) draw.leaf(sink, b, open, (t - 55 - k * CloverPose.NEXT) / CloverPose.LEAF);
                    else for (int k = 1; k < Integer.getInteger("leaves", 4); k++) draw.leaf(sink, b, open, k * .24f);
                    float magic = film ? CloverPose.ease((t - 62) / 16) * (1 - CloverPose.ease((t - 108) / 10)) : 1;
                    if (!AURA) draw.circle(sink, CloverDraw.Layer.HALO, b, open, CloverDraw.RADIUS * CloverDraw.HALO, .02f, 0, .5f * magic);
                    int rank = BookMake.rank(look.emblem());
                    if (CloverDesign.sigil(look)) draw.circle(sink, CloverDraw.Layer.LIGHT, b, open, CloverDraw.RADIUS * magic, .62f, t * 1.4f, .9f * magic);
                    aura(draw, sink, b, open, rank, t + 40, 1, magic);
                }
            }
        }
    }
}

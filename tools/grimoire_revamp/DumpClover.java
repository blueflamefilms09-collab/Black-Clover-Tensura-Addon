import com.newuniverse.nusmp.grimoire.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Writes what the mod draws for clover grimoires, for tools/grimoire_revamp/preview_clover.py. Not part of the mod.
 * DumpClover OUT_DIR SPEC... ; SPEC = name,cover,magic,canon or -,fusion or -,open or "film"
 */
public final class DumpClover {
    static byte[] sheet(String name) throws Exception {
        BufferedImage im = ImageIO.read(new File("src/main/resources/assets/anime_multiverse/textures/grimoire_clover/" + name + ".png"));
        byte[] out = new byte[CloverPainter.W * CloverPainter.H];
        for (int i = 0; i < out.length; i++) out[i] = (byte) (im.getRaster().getSample(i % CloverPainter.W, i / CloverPainter.W, 0) / 85);
        return out;
    }

    public static void main(String[] args) throws Exception {
        for (int i = 1; i < args.length; i++) {
            String[] s = args[i].split(",");
            BookLook look = BookLook.resolve(s[1], s[2], s[3].equals("-") ? null : s[3], 0, s[4].equals("-") ? "" : s[4]);
            CloverDesign d = CloverDesign.of(look), e = CloverDesign.second(look);
            int[] px = CloverPainter.paint(sheet(d.name()), e == null ? null : sheet(e.name()), look, d, e);
            BufferedImage im = new BufferedImage(CloverPainter.W, CloverPainter.H, BufferedImage.TYPE_INT_ARGB);
            im.setRGB(0, 0, CloverPainter.W, CloverPainter.H, px, 0, CloverPainter.W);
            ImageIO.write(im, "png", new File(args[0], s[0] + ".png"));
            CloverMesh mesh = CloverMesh.get();
            CloverDraw draw = new CloverDraw();
            boolean film = s[5].equals("film");
            for (int f = 0; f < (film ? 150 : 1); f++) {
                try (PrintWriter w = new PrintWriter(new File(args[0], film ? String.format(Locale.ROOT, "%s_%03d.txt", s[0], f) : s[0] + ".txt"))) {
                    w.printf(Locale.ROOT, "glow %06x%n", look.glowColor());
                    CloverDraw.Sink sink = (l, x, y, z, u, v, nx, ny, nz, a) -> w.printf(Locale.ROOT, "%s %.4f %.4f %.4f %.5f %.5f %.3f %.3f %.3f %.3f%n", l, x, y, z, u, v, a, nx, ny, nz);
                    if (!film && s[5].equals("0")) { CloverDraw.closed(sink, mesh, d.body(), look.emblem()); continue; }
                    float t = f, open = film ? t < 40 ? 0 : t < 118 ? CloverPose.opening(t - 40) : CloverPose.closing(1, t - 118) : Float.parseFloat(s[5]);
                    CloverMesh.Body b = mesh.body(d.body());
                    draw.book(sink, mesh, d.body(), look.emblem(), open);
                    if (film) for (int k = 0; k < CloverPose.FIRST_LEAVES; k++) draw.leaf(sink, b, open, (t - 55 - k * CloverPose.NEXT) / CloverPose.LEAF);
                    else for (int k = 1; k < 4; k++) draw.leaf(sink, b, open, k * .24f);
                    float magic = film ? CloverPose.ease((t - 62) / 16) * (1 - CloverPose.ease((t - 108) / 10)) : 1;
                    draw.circle(sink, CloverDraw.Layer.HALO, b, open, CloverDraw.RADIUS * CloverDraw.HALO, .02f, 0, .5f * magic);
                    draw.circle(sink, CloverDraw.Layer.LIGHT, b, open, CloverDraw.RADIUS * magic, .44f, t * 1.4f, .9f * magic);
                    draw.motes(sink, d.name().hashCode(), CloverDraw.MOTES, t + 40, magic);
                }
            }
        }
    }
}

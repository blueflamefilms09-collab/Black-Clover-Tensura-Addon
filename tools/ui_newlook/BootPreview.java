import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import com.newuniverse.nusmp.client.ui.kit.GrimoireBoot;

/** Draws the real GrimoireBoot code into PNG frames. usage: javac -d OUT GrimoireBoot.java BootPreview.java && java -cp OUT BootPreview framesDir */
public class BootPreview {
    public static void main(String[] args) throws Exception {
        int w = 456, h = 240, k = 2;
        for (int n = 0; n <= 72; n++) {
            float age = n * GrimoireBoot.LENGTH / 72f;
            BufferedImage img = new BufferedImage(w * k, h * k, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.scale(k, k);
            g.setColor(new Color(0x3A4A3A));
            g.fillRect(0, 0, w, h);
            GrimoireBoot.draw((x0, y0, x1, y1, c) -> {
                g.setColor(new Color(c, true));
                g.fillRect(x0, y0, x1 - x0, y1 - y0);
            }, 0, 0, w, h, age);
            ImageIO.write(img, "png", new File(args[0], String.format("f%03d.png", n)));
        }
    }
}

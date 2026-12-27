package cat;
/** The head alone, to judge the sculpture; and its painted fur. */
public class Tests {
    public static void head(ThunderMesh m, float t) { float o = t >= 50 ? 1 : 0; Tiger.pose(0, 2, 0, 1.5f, 0, 0, 0.06f + 0.70f * o); Tiger.draw(m, t, 1, 0.8f, o, 1); }
    public static void main(String[] a) throws Exception { javax.imageio.ImageIO.write(Tiger.paint(true), "png", new java.io.File("tex/thunder_fur.png")); javax.imageio.ImageIO.write(Tiger.paint(false), "png", new java.io.File("tex/thunder_stripe.png")); }
}

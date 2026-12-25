// Compiled with a stand-in OrderMesh (tools/neworder/sword_from_java.py) so the preview draws the game's own FlagSword.
import com.newuniverse.nusmp.vfx.client.FlagSword;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import org.joml.Vector3f;

public class SwordDump {
    public static void main(String[] args) {
        OrderMesh m = new OrderMesh();
        FlagSword.draw(m, new Vector3f(), new Vector3f(0, 1, 0), new Vector3f(1, 0, 0), 1f, 255, true);
        if (m.boxes.size() != FlagSword.BOXES) throw new AssertionError("FlagSword.BOXES is " + FlagSword.BOXES + " but it draws " + m.boxes.size());
        System.out.println("[" + String.join(",", m.boxes) + "]");
    }
}

import com.newuniverse.nusmp.saiyan.StrandHair;
/** Writes the cubes of the 6.43.0 wedge hair (StrandHair.layout with spikes on) for sheet_spikes.py. */
public class DumpSpikes {
  public static void main(String[] a) {
    StringBuilder sb = new StringBuilder("{");
    String[] shapes = {"base","ss","ss2","ss3","ss4","god","ui"};
    for (int i = 0; i < shapes.length; i++) {
      if (i > 0) sb.append(",");
      sb.append("\"").append(shapes[i]).append("\":[");
      boolean first = true;
      for (var s : StrandHair.layout(shapes[i], false)) for (var c : StrandHair.cubes(s)) {
        if (!first) sb.append(","); first = false;
        sb.append("["); for (int k = 0; k < 24; k++) { if (k > 0) sb.append(","); sb.append(c[k]); } sb.append("]");
      }
      sb.append("]");
    }
    System.out.println(sb.append("}"));
  }
}

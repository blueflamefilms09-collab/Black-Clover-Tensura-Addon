import com.newuniverse.nusmp.vfx.client.follower.*; import java.io.*;
public class G { public static void main(String[] a) throws Exception { for (String c : a) { FollowerLookData d; try (var in = new FileInputStream("src/main/resources/assets/anime_multiverse/follower_look/"+c+".look.gz")) { d = FollowerLookData.read(in); }
 System.out.println(c+" slim "+d.slim+" rest "+java.util.Arrays.toString(d.rest)); int[] n=new int[d.groups()]; float[][] lo=new float[n.length][3],hi=new float[n.length][3]; for(var l:lo)java.util.Arrays.fill(l,99);for(var l:hi)java.util.Arrays.fill(l,-99);
 for(var u:d.runs)for(int i=0;i<u.count;i++){int g=u.group[i];n[g]++;for(int k=0;k<4;k++)for(int j=0;j<3;j++){float v=u.vertex[i*20+k*5+j];lo[g][j]=Math.min(lo[g][j],v);hi[g][j]=Math.max(hi[g][j],v);}}
 for(int g=0;g<n.length;g++)System.out.printf("%s limb %d quads %d  %.2f..%.2f %.2f..%.2f %.2f..%.2f%n",d.name(g),d.limb(g),n[g],lo[g][0],hi[g][0],lo[g][1],hi[g][1],lo[g][2],hi[g][2]); } } }

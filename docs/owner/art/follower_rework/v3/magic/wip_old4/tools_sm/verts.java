import com.newuniverse.nusmp.vfx.client.follower.*; import java.io.*;
public class verts { public static void main(String[] a) throws Exception { FollowerLookData d; try (var in = new FileInputStream(a[0])) { d = FollowerLookData.read(in); } int limb=Integer.parseInt(a[1]); float n=Float.parseFloat(a[2]); 
 // mean of the weapon's cross-section in slices along -z
 for(float z=.3f;z>-1.3f;z-=.1f){float[] lo={9,9},hi={-9,-9};int c=0;for(var u:d.runs)for(int i=0;i<u.count;i++)if(d.name(u.group[i]).equals("weapon")&&d.limb(u.group[i])==limb)for(int k=0;k<4;k++){float vz=u.vertex[i*20+k*5+2];if(vz<z&&vz>=z-.1f){c++;for(int j=0;j<2;j++){float v=u.vertex[i*20+k*5+j];lo[j]=Math.min(lo[j],v);hi[j]=Math.max(hi[j],v);}}}
 if(c>0)System.out.printf("z %.1f n %d x %.2f..%.2f y %.2f..%.2f%n",z,c,lo[0],hi[0],lo[1],hi[1]);} } }

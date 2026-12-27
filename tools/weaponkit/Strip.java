import com.newuniverse.nusmp.client.motion.HangMath; import java.util.*;
/** in: n, lengths, then one line per frame: root x y z. out: positions relative to the root. */
class Strip { public static void main(String[] a){ Scanner s=new Scanner(System.in).useLocale(Locale.ROOT); int n=s.nextInt(); float[] len=new float[n],p=new float[n*3+3],v=new float[n*3+3]; for(int i=0;i<n;i++)len[i]=s.nextFloat(); HangMath.rest(p,v,n,len); float[] w=null; StringBuilder o=new StringBuilder();
 while(s.hasNextFloat()){ float[] r={s.nextFloat(),s.nextFloat(),s.nextFloat()}; if(w!=null) HangMath.step(p,v,n,len,12f,r[0]-w[0],r[1]-w[1],r[2]-w[2],1/60f); w=r; for(float x:p)o.append(x).append(' '); o.append('\n'); } System.out.print(o);} }

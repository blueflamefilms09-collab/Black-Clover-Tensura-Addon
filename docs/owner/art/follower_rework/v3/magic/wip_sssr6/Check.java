import com.newuniverse.nusmp.vfx.client.follower.*; import com.newuniverse.nusmp.vfx.client.follower.magic.*; import java.nio.file.*; import java.util.*;
public class Check { public static void main(String[] a) throws Exception { String O=a[0]; var mx=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean(); int nb=0;
  float[][] eye={{8,3,10},{-9,2,6},{0,2.2f,-5},{0,16,1},{0,1.6f,.2f},{14,5,-9},{0,2,16},{-14,3,0}};
  for(String key:a[2].split(",")){ var M=java.util.regex.Pattern.compile("\"(\\w+)\"\\s*:\\s*\\{\\s*\"len\"\\s*:\\s*(\\d+),\\s*\"hits\"\\s*:\\s*\\[([^\\]]*)").matcher(Files.readString(Path.of(O,key,"times.json")));
   while(M.find()){ String id=M.group(1); if(!a[1].equals("all")&&!id.contains(a[1]))continue; nb++; int len=Integer.parseInt(M.group(2)),peak=0,far=0,first=0,last=0,bad=0,far0=0; float pt=0; int pp=0; long al=0,fr=0; FollowerFxData d; try(var in=Files.newInputStream(Path.of(O,key,"fx",id+".fx.gz"))){d=FollowerFxData.read(in);}
    MagicMesh m=new MagicMesh(); StringBuilder by=new StringBuilder(); int[] mv={0,0,0,0};
    for(int pass=0;pass<2;pass++) for(int pi=0;pi<4;pi++){ int pl=new int[]{-1,0,1,4}[pi]; for(float det:new float[]{1,.35f}) for(float[] e:eye) for(float t=0;t<=len+1;t+=pass==0?.25f:1){
      float l=(float)Math.sqrt(e[0]*e[0]+e[2]*e[2])+1e-4f; long b=mx.getCurrentThreadAllocatedBytes(); m.begin(e[0],e[1],e[2],e[2]/l,0,-e[0]/l,0,1,0,1,det); m.places=pl; for(int i=0;i<Math.max(0,pl);i++){m.place[i*3]=i*2-3;m.place[i*3+1]=i*.5f;m.place[i*3+2]=7+i;}
      MagicMoves.draw(id,m,t); if(pass==1){al+=mx.getCurrentThreadAllocatedBytes()-b;fr++;continue;} int q=m.quads(); if(det==1){mv[pi]=Math.max(mv[pi],q); if(q>peak){peak=q;pt=t;pp=pl;}} else far=Math.max(far,q);
      if(t==0)first=Math.max(first,q); if(t>=len)last=Math.max(last,q);
      for(int i=0;i<q*12;i++) if(!(Math.abs(m.pos[i])<200)){bad++;break;} for(int i=0;i<q*8;i++) if(!Float.isFinite(m.uv[i])){bad++;break;} } }
    System.out.printf("%-7s %-34s len %3d fx %3d %s hits[%s] peak %4d @%.2f p%d %s low %4d t0 %d end %d bad %d alloc/frame %d%n",key,id,len,d.ticks,d.ticks==len?"ok":"DIFF",M.group(3).replaceAll("\\s",""),peak,pt,pp,Arrays.toString(mv),far,first,last,bad,al/fr); } }
  System.out.println(nb); } }

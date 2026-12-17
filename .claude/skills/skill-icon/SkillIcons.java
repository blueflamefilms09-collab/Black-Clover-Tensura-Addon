import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Standalone JDK 17+ source launcher. No game or network dependencies.
 * java SkillIcons.java input.png output [auto|cutout|scene|effect] [overrides]
 * Output directory must be new or empty. Overrides are exact N/stem.png sprites.
 */
public class SkillIcons {
    static final int[] SIZES={16,32,64};
    static int clamp(int x){return Math.max(0,Math.min(255,x));}
    static int color(int a,int r,int g,int b){return clamp(a)<<24|clamp(r)<<16|clamp(g)<<8|clamp(b);}
    static int ch(int c,int i){return (c>>(16-8*i))&255;}
    static int lum(int p){return (54*ch(p,0)+183*ch(p,1)+19*ch(p,2))>>8;}
    static int rgb(int c){return c&0xffffff;}
    static int dist(int x,int y){
        int r=ch(x,0)-ch(y,0),g=ch(x,1)-ch(y,1),b=ch(x,2)-ch(y,2);
        return 3*r*r+4*g*g+2*b*b;
    }
    static int nearest(int v,int[] pal,int count){
        int best=-1,min=Integer.MAX_VALUE;
        for(int j=0;j<count;j++){int d=dist(v,pal[j]);if(d<min){min=d;best=j;}}
        return best;
    }
    // Weighted farthest-first seeds retain sparse specular highlights. No dithering.
    static int[] palette(int[] px,int cap){
        Map<Integer,Integer> hist=new TreeMap<>();
        for(int c:px)if((c>>>24)>0)hist.merge(rgb(c),1,Integer::sum);
        if(hist.isEmpty())throw new IllegalArgumentException("Invisible image");
        int[] pal=new int[Math.min(cap,hist.size())];
        int first=0,max=0;
        for(var e:hist.entrySet())if(e.getValue()>max){max=e.getValue();first=e.getKey();}
        pal[0]=first;
        for(int i=1;i<pal.length;i++){
            double score=-1;
            for(var e:hist.entrySet()){
                int v=e.getKey(), k=nearest(v,pal,i);
                double d=dist(v,pal[k])*Math.pow(e.getValue(),.30);
                if(d>score){score=d;pal[i]=v;}
            }
        }
        for(int pass=0;pass<9;pass++){
            long[][] sum=new long[pal.length][4];
            for(var e:hist.entrySet()){
                int v=e.getKey(),k=nearest(v,pal,pal.length),w=e.getValue();
                for(int j=0;j<3;j++)sum[k][j]+=(long)w*ch(v,j);
                sum[k][3]+=w;
            }
            for(int k=0;k<pal.length;k++){
                long[] s=sum[k];long w=s[3];
                if(w>0)pal[k]=rgb(color(255,(int)((s[0]+w/2)/w),(int)((s[1]+w/2)/w),(int)((s[2]+w/2)/w)));
            }
        }
        return pal;
    }
    static String mode(BufferedImage im,String type){
        int w=im.getWidth(),h=im.getHeight(),empty=0,solid=0,alpha=0;
        if(w>8192||h>8192||(long)w*h>20000000)throw new IllegalArgumentException("Use an input of at most 20 MP");
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int a=im.getRGB(x,y)>>>24;if(a<20)empty++;if(a>210)solid++;if(a<255)alpha++;
        }
        if(empty==w*h)throw new IllegalArgumentException("Empty master");
        if(type.equals("auto"))type=empty>w*h/50?"cutout":"scene";
        if(type.equals("scene")&&(alpha>0||w!=h))throw new IllegalArgumentException("Scene must be a square, fully opaque PNG. Recompose it or use effect mode.");
        if(type.equals("cutout")&&(empty==0||solid==0))throw new IllegalArgumentException("Cutout requires a clear background and solid subject. For soft glows use effect.");
        return type;
    }
    // Multisample each cell in premultiplied color. The central sample helps
    // flat pixel clusters win over blended colors near a grid boundary.
    static int[] sample(BufferedImage im,int n,String type){
        int w=im.getWidth(),h=im.getHeight(),side=Math.max(w,h);
        int[] src=im.getRGB(0,0,w,h,null,0,w),result=new int[n*n];
        boolean effect=type.equals("effect"), cutout=type.equals("cutout");
        int samples=Math.min(12,Math.max(1,(side+n-1)/n));
        for(int y=0;y<n;y++)for(int x=0;x<n;x++){
            double a=0,r=0,g=0,b=0,total=0;
            int center=0;
            for(int j=0;j<samples;j++)for(int i=0;i<samples;i++){
                double u=(i+.5)/samples, v=(j+.5)/samples;
                int sx=(int)Math.floor((x+u)*side/n-(side-w)*.5);
                int sy=(int)Math.floor((y+v)*side/n-(side-h)*.5);
                double weight=1+1.5*(1-Math.abs(2*u-1))*(1-Math.abs(2*v-1));
                total+=weight;
                if(sx<0||sy<0||sx>=w||sy>=h)continue;
                int c=src[sy*w+sx];double wa=(c>>>24)*weight;
                if(i==samples/2&&j==samples/2)center=c;
                a+=wa;r+=wa*ch(c,0);g+=wa*ch(c,1);b+=wa*ch(c,2);
            }
            int al=(int)Math.round(a/total);
            if(a==0||al<(cutout?88:4))continue;
            double mix=(center>>>24)<160||effect?0:(n==16?.18:n==32?.34:.56);
            double[] channels={r/a,g/a,b/a};
            for(int j=0;j<3;j++)channels[j]=channels[j]*(1-mix)+mix*ch(center,j);
            result[y*n+x]=color(effect?al:255,(int)Math.round(channels[0]),(int)Math.round(channels[1]),(int)Math.round(channels[2]));
        }
        return result;
    }
    static BufferedImage make(BufferedImage im,int n,String type){
        int[] raw=sample(im,n,type),px=raw.clone();
        boolean effect=type.equals("effect");
        if(!effect){
            for(int y=0;y<n;y++)for(int x=0;x<n;x++){
                int i=y*n+x,c=raw[i];if(c==0)continue;
                int count=0,mean=0;
                for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                    if(y+dy<0||y+dy>=n||x+dx<0||x+dx>=n||(dx==0&&dy==0))continue;
                    int other=raw[(y+dy)*n+x+dx];if(other==0)continue;
                    mean+=lum(other);count++;
                }
                double l=lum(c), detail=count>0?l-mean/(double)count:0;
                double lift=Math.max(-26,Math.min(25,detail*(n==16?.38:.26)))+.06*(l-127);
                int[] a=new int[3];
                for(int k=0;k<3;k++)a[k]=(int)Math.round(l+1.12*(ch(c,k)-l)+lift);
                px[i]=color(255,a[0],a[1],a[2]);
            }
            int[] pal=palette(px,n==16?18:n==32?28:42);
            for(int i=0;i<px.length;i++)if(px[i]!=0)px[i]=0xff000000|pal[nearest(px[i],pal,pal.length)];
        }
        BufferedImage out=new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0,0,n,n,px,0,n);return out;
    }
    static BufferedImage read(Path f)throws IOException{
        if(!Files.isRegularFile(f))throw new IOException("Missing file "+f);
        BufferedImage im=ImageIO.read(f.toFile());
        if(im==null)throw new IOException("Cannot decode "+f);
        return im;
    }
    static void saveChecked(BufferedImage sprite,int n,String type,Path file,PrintWriter log,boolean custom)throws IOException{
        if(sprite.getWidth()!=n||sprite.getHeight()!=n)throw new IOException("Wrong override dimensions "+file);
        BufferedImage out=new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB);
        int shown=0,empty=0,lo=255,hi=0;Set<Integer> colors=new HashSet<>();
        for(int y=0;y<n;y++)for(int x=0;x<n;x++){
            int pixel=sprite.getRGB(x,y),a=pixel>>>24;
            if(a>0){shown++;colors.add(rgb(pixel));lo=Math.min(lo,lum(pixel));hi=Math.max(hi,lum(pixel));}
            else empty++;
            if(type.equals("scene")&&a!=255)throw new IOException("Hole in scene "+file);
            if(type.equals("cutout")&&a!=0&&a!=255)throw new IOException("Soft alpha on cutout "+file);
            out.setRGB(x,y,a==0?0:pixel);
        }
        if(shown==0||(type.equals("cutout")&&empty==0))throw new IOException("Check silhouette "+file);
        Files.createDirectories(file.getParent());
        if(!ImageIO.write(out,"PNG",file.toFile()))throw new IOException("PNG writer unavailable");
        byte[] bytes=Files.readAllBytes(file);
        if(bytes[24]!=8||bytes[25]!=6||bytes[28]!=0)throw new IOException("Expected RGBA8 non-interlaced PNG");
        var back=read(file);
        for(int y=0;y<n;y++)for(int x=0;x<n;x++)if(back.getRGB(x,y)!=out.getRGB(x,y))throw new IOException("Readback mismatch");
        String note=(hi-lo<85?"check contrast":"")+(shown<n*n/10?" check scale":"");
        log.printf(Locale.ROOT,"%s,%d,%s,%d,%d,%d,%s,%s%n",file.getFileName(),n,type,colors.size(),shown,hi-lo,custom?"override":"automatic",note.trim());
    }
    static void preview(Path path,String label,List<BufferedImage> images)throws IOException{
        var canvas=new BufferedImage(936,434,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=canvas.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x101723));g.fillRect(0,0,936,434);
        g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString(label,24,35);
        for(int i=0;i<images.size();i++){
            BufferedImage im=images.get(i);int x=24+i*302,n=im.getWidth();
            g.setColor(new Color(0x202d41));g.fillRect(x,60,284,268);
            g.drawImage(im,x+14,66,256,256,null);
            g.setColor(new Color(0xcbd9ed));g.setFont(new Font("SansSerif",Font.BOLD,16));g.drawString(n+" px",x,378);
            for(int k=0;k<2;k++){
                int bx=x+75+100*k;
                g.setColor(new Color(k==0?0x0a0d12:0xcacdd4));g.fillRect(bx,328,92,88);
                g.drawImage(im,bx+(92-n)/2,328+(88-n)/2,null);
            }
        }
        g.dispose();Files.createDirectories(path.getParent());ImageIO.write(canvas,"png",path.toFile());
    }
    public static void main(String[] args)throws Exception{
        if(args.length<2||args.length>4)throw new IllegalArgumentException("java SkillIcons.java source.png NEW_OUTPUT [auto|cutout|scene|effect] [overrides_folder]");
        Path source=Path.of(args[0]),dest=Path.of(args[1]),overrides=args.length==4?Path.of(args[3]):null;
        String kind=args.length>=3?args[2]:"auto";
        if(!Set.of("auto","cutout","scene","effect").contains(kind))throw new IllegalArgumentException("Invalid mode");
        if(overrides!=null&&!Files.isDirectory(overrides))throw new IOException("Missing overrides folder");
        List<Path> inputs;
        if(Files.isDirectory(source)){
            try(var s=Files.list(source)){inputs=s.filter(Files::isRegularFile).filter(f->f.toString().endsWith(".png")).sorted().toList();}
        }else inputs=List.of(source);
        if(inputs.isEmpty())throw new IOException("No PNG masters found");
        for(Path p:inputs)if(!p.getFileName().toString().matches("[a-z0-9][a-z0-9_]{0,79}\\.png"))throw new IOException("Use lowercase PNG names with underscores: "+p);
        if(Files.exists(dest))try(var s=Files.list(dest)){if(s.findAny().isPresent())throw new IOException("Choose a fresh output folder. Existing files left intact.");}
        Files.createDirectories(dest);
        try(var report=new PrintWriter(Files.newBufferedWriter(dest.resolve("checks.csv")))){
            report.println("file,size,mode,rgb_colors,visible_pixels,luminance_range,source,review");
            for(Path input:inputs){
                String file=input.getFileName().toString();
                BufferedImage master=read(input);String type=mode(master,kind);
                List<BufferedImage> sprites=new ArrayList<>();
                for(int n:SIZES){
                    Path hint=overrides==null?null:overrides.resolve(""+n).resolve(file);
                    boolean custom=hint!=null&&Files.isRegularFile(hint);
                    BufferedImage sprite=custom?read(hint):make(master,n,type);
                    saveChecked(sprite,n,type,dest.resolve(n+"/textures/gui/skills").resolve(file),report,custom);
                    sprites.add(sprite);
                }
                preview(dest.resolve("review").resolve(file),file,sprites);
                System.out.println("Checked 16, 32 and 64 px | "+type+" | "+file);
            }
            if(report.checkError())throw new IOException("Unable to write report");
        }
    }
}


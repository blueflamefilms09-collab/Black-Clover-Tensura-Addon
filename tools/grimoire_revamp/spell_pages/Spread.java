package com.newuniverse.nusmp.grimoire;
import java.awt.image.BufferedImage; import java.io.File; import javax.imageio.ImageIO;
/** OUT_DIR lv_MAGIC_key.png NAME ... : the two pages as CloverPainter paints them, 4 dots a unit. */
public class Spread { public static void main(String[] a) throws Exception {
    var pg=CloverPainter.class.getDeclaredMethod("page",int[].class,int.class,byte[].class,int[].class,BookLook.class,int.class,boolean.class,int.class,BookMake.class,BookMake.Harm.class); pg.setAccessible(true);
    int s=4,W=CloverPainter.W;
    for(int i=1;i<a.length;i+=3){ BufferedImage in=ImageIO.read(new File(a[i])); byte[] m=new byte[in.getWidth()*in.getHeight()]; var r=in.getRaster(); for(int k=0;k<m.length;k++) m[k]=CloverPainter.level(r.getSample(k%in.getWidth(),k/in.getWidth(),0));
        BookLook look=BookLook.resolve("THREE_LEAF",a[i+1],null,0,""); CloverDesign d=CloverDesign.of(look); int[] out=new int[W*s*CloverPainter.TALL*s];
        var harm=BookMake.harm(d,false); int seed=d.name().hashCode();
        pg.invoke(null,out,s,m,CloverPainter.PAGE_L,look,look.coverColor(),false,seed+3,BookMake.NONE,harm); pg.invoke(null,out,s,m,CloverPainter.PAGE_R,look,look.coverColor(),false,seed+4,BookMake.NONE,harm);
        BufferedImage o=new BufferedImage(192*s,128*s,BufferedImage.TYPE_INT_RGB); o.setRGB(0,0,192*s,128*s,out,160*s*W*s,W*s); ImageIO.write(o,"png",new File(a[0],a[i+2]+"_pages.png")); } } }

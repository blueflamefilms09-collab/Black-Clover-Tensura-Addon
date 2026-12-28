"""The three engine edits of the solid Ki effects. python engine.py <repo root>"""
import sys
R=sys.argv[1]+'/src/main/java/com/newuniverse/nusmp/vfx/'
def ed(f,*subs):
    b=open(R+f,'rb').read().decode('utf-8'); nl='\r\n' if '\r\n' in b else '\n'; s=b.replace('\r\n','\n')
    for a,c in subs:
        if c in s: continue
        assert s.count(a)>=1,(f,a); s=s.replace(a,c,1)
    open(R+f,'wb').write(s.replace('\n',nl).encode('utf-8'))
ed('client/VfxBlend.java',('ALPHA(0), WATER(1)','SOLID(-1), ALPHA(0), WATER(1)'),('public void apply() {','public void apply() {\n        if (this == SOLID) { RenderSystem.disableBlend(); return; }'))
ed('VfxShape.java',('    FOLLOWER_FX;','    FOLLOWER_FX,\n    KI3_AURA, KI3_CHARGE, KI3_BEAM, KI3_SPHERE, KI3_DRAGON, KI3_DISC, KI3_SHOCK;'))
ed('client/VfxVertexBuffer.java',('    /** The same quad from plain floats','''    /** Raw quad with a colour for each corner: a and b sit on v0, c and d on v1. */
    public void quad(ResourceLocation tex, VfxBlend blend, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u0, float v0, float u1, float v1, int ca, int cb, int cc, int cd) {
        if (!hasBudget(4)) return;
        Batch t = batch(tex, blend);
        activationVertices += 4;
        t.add(a.x, a.y, a.z, u0, v0, ca);
        t.add(b.x, b.y, b.z, u1, v0, cb);
        t.add(c.x, c.y, c.z, u1, v1, cc);
        t.add(d.x, d.y, d.z, u0, v1, cd);
    }

    /** The same quad from plain floats'''))

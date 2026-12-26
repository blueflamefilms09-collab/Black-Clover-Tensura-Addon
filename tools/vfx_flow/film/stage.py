"""makes FlowFilm.java out of the renderer half of the followers' film tool: no follower, only our spell, the ground and dummies"""
import re
s=open('Film_ref.java').read(); i=s.index('    // ------------------------------------------------------------------ the renderer'); j=s.index('    /** Plain practice dummies')
head=s[:s.index('    public static void main')]; spot=re.search(r'    static Q spot\(.*\n',s).group(0)
head=head.replace('import com.newuniverse.nusmp.vfx.client.follower.magic.MagicMoves;\n','import com.newuniverse.nusmp.vfx.client.flow.*;\n').replace('public class Film','public class FlowFilm')
head=re.sub(r'/\*\*\n \* A moving clip.*?\*/\n','/** Films a flowing spell. Arguments: spell out.rgb width height eye(x,y,z) at(x,y,z) focal from to step dummies ; textures in -Dpaint. */\n',head,flags=re.S)
main='''    public static void main(String[] a) throws Exception {
        W = Integer.parseInt(a[2]) * SS; H = Integer.parseInt(a[3]) * SS; rgb = new float[W * H * 3]; depth = new float[W * H];
        String[] e = a[4].split(","), g = a[5].split(","); set(eye, f(e[0]), f(e[1]), f(e[2])); set(fw, f(g[0]) - eye[0], f(g[1]) - eye[1], f(g[2]) - eye[2]); unit(fw); cross(rt, fw, new float[]{0, 1, 0}); unit(rt); cross(up, rt, fw); focal = f(a[6]) * W;
        Tex[] magic = new Tex[MagicMesh.NAMES.length]; for (int i = 0; i < magic.length; i++) magic[i] = load(System.getProperty("paint") + MagicMesh.NAMES[i] + ".png");
        MagicMesh m = new MagicMesh(); int most = 0; boolean day = Boolean.getBoolean("day");
        try (var out = new BufferedOutputStream(new FileOutputStream(a[1]), 1 << 20)) {
            for (float t = f(a[7]); t <= f(a[8]) + 1e-3; t += f(a[9])) {
                sky(); List<Q> q = new ArrayList<>(); dummies(q, a[10], null); draw(q); q.clear();
                m.begin(eye[0], eye[1], eye[2], rt[0], rt[1], rt[2], up[0], up[1], up[2], 1f, Float.parseFloat(System.getProperty("detail", "1"))); FlowSpells.draw(a[0], m, t); most = Math.max(most, m.quads());
                LinkedHashMap<Integer, List<Q>> batch = new LinkedHashMap<>();
                for (int i = 0; i < m.quads(); i++) { int x = m.tex[i]; boolean add = m.add[i]; float[] v = new float[20]; int[] c = new int[4]; for (int k = 0; k < 4; k++) { c[k] = m.col[i * 4 + k]; v[k * 5 + 3] = m.uv[i * 8 + k * 2]; v[k * 5 + 4] = m.uv[i * 8 + k * 2 + 1]; System.arraycopy(m.pos, i * 12 + k * 3, v, k * 5, 3); }
                    batch.computeIfAbsent(x * 2 + (add ? 1 : 0), z -> new ArrayList<>()).add(new Q(v, c, magic[x], x == MagicMesh.SOFT ? Mode.SOFT : Mode.MAGIC, add, true, 1)); }
                for (int f = 0; f < magic.length; f++) if (MagicMesh.firm(f)) { List<Q> firm = batch.remove(f * 2); if (firm != null) for (Q z : firm) q.add(new Q(z.p, z.c, z.t, Mode.FIRM, false, true, 1)); }
                for (int p = 0; p < 2; p++) for (var b : batch.entrySet()) if (b.getKey() % 2 == p) q.addAll(b.getValue());
                draw(q); write(out);
            }
        }
        System.out.println("most faces at once: " + most);
    }
    static float f(String s) { return Float.parseFloat(s); }
'''
body=s[j:]
open('src2/FlowFilm.java','w').write(head+main+spot+body)

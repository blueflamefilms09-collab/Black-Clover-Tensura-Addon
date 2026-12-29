package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.mesh.MeshText;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The armour meshes of the Djinn (assets/anime_multiverse/djinn/&lt;set&gt;/&lt;piece&gt;.txt, written by tools/relics/gen_djinn_art.py and gen_djinn_unique.py with
 * mesh_lib): one file per piece, lines {@code qn <layer> (x y z u v nx ny nz) x4}, UV in 128 units. Parsed once per resource reload into flat float
 * arrays (8 floats a vertex, 4 vertices a quad); layer 0 is drawn lit, layer 2 additive. A missing or broken file is logged once and draws nothing,
 * never an exception on the render thread.
 *
 * <p>Every Djinn has up to three sets ({@link DjinnLook}): its unique look {@code u_<id>}, its Dark Djinn look {@code d_<id>} and the shared rig it
 * had first ({@code <id>}, kept as the fallback). {@link #setOf} picks ONE set per Djinn and variant (the first of the preferred chain whose marker
 * piece exists) and {@link #get} reads the pieces of that set only. All pieces are in the player model's pixel space (y down, -z the front), except
 * the WEAPON, which is in the held item's space (the grip at the origin, the blade along +y).
 */
public final class DjinnMeshes {
    private DjinnMeshes() {}

    /** The pieces, with the file name each is stored under. New pieces are only ever appended. */
    public enum Piece {
        HELM, HORN_L, HORN_R, EARS, CREST, CHEST, BELT, PAULDRON_L, PAULDRON_R, VAMBRACE_L, VAMBRACE_R, GAUNTLET_L, GAUNTLET_R, GREAVE_L, GREAVE_R,
        WING_IN_L, WING_IN_R, WING_OUT_L, WING_OUT_R, TAIL_SEG, TAIL_TIP, HALO, SHEATH,
        /** The Half Equip weapon of the unique look (held, item space). */
        WEAPON,
        /** The Dark Djinn's eye crest on the brow. */
        EYE,
        /** The unique piece standing behind the back: a ring, an arch, a pair of extra arms. */
        BACKDROP,
        /** The mantle: a cape, scarves, a ruff. */
        MANTLE,
        /** The second pair of arms of the bone-dragon set (Belial): thin bone arm with its own gauntlet, one piece each, worn on the body (appended last, 4.57.1). */
        ARM2_L, ARM2_R,
        /** One of the eight thunder drums on the wheel of the remade Baal, drawn by its own act. */
        DRUM,
        /** A swimming fin, worn on both feet by the remade Vinea, drawn by her own act. */
        FIN,
        /** The pieces only their own acts draw: Amon's cloak in two lengths, one of Focalor's fourteen loose feathers, one of the fourteen petals and the heart of the flower Zagan stands on, Zepar's tail. */
        CLOAK_A, CLOAK_B, FEATHER, PETAL, HEART, TAIL;

        public String file() { return name().toLowerCase(); }
    }

    /** One piece's quads: {@code body} (lit) and {@code glow} (additive), each 32 floats a quad, and the set ({@link DjinnLook#BASE} ...) they came from (which skin they use). */
    public static final class Data {
        public final float[] body, glow;
        /** How many floats of each a wearer far away is drawn with: all, or of a Blender piece the largest quads ({@link #FAR_SHARE} of its surface). */
        public final int bodyFar, glowFar;
        public final int kind;
        Data(float[] body, float[] glow, int kind) {
            this.body = body;
            this.glow = glow;
            this.kind = kind;
            bodyFar = far(body, kind);
            glowFar = far(glow, kind);
        }
        static final Data EMPTY = new Data(new float[0], new float[0], DjinnLook.BASE);
        public boolean isEmpty() { return body.length == 0 && glow.length == 0; }
    }

    private static final int N = Djinn.values().length;
    /** [dark ? 1 : 0][djinn ordinal][piece ordinal], filled on first use (nothing is parsed at resource reload, and never twice per reload). */
    private static final Data[][][] CACHE = new Data[2][N][Piece.values().length];
    /** The set each [dark][djinn] is drawn from, -1 until decided. */
    private static final int[][] SET = new int[2][N];
    private static final ResourceLocation[][] SKIN = new ResourceLocation[DjinnLook.KINDS][N], GLOW = new ResourceLocation[DjinnLook.KINDS][N];
    private static final ResourceLocation[][] RUNE = new ResourceLocation[2][N], BUST = new ResourceLocation[2][N];
    private static final ResourceLocation[] ART = new ResourceLocation[N];
    private static final Map<String, Boolean> WARNED = new HashMap<>(), EXISTS = new HashMap<>();

    static { clearSets(); }

    public static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", path); }

    private static void clearSets() { for (int[] row : SET) java.util.Arrays.fill(row, -1); }

    /** The armour skin of a set. */
    public static ResourceLocation skin(Djinn d, int kind) {
        ResourceLocation r = SKIN[kind][d.ordinal()];
        return r != null ? r : (SKIN[kind][d.ordinal()] = rl(DjinnLook.skinPath(d.id(), kind, false)));
    }

    public static ResourceLocation glowSkin(Djinn d, int kind) {
        ResourceLocation r = GLOW[kind][d.ordinal()];
        return r != null ? r : (GLOW[kind][d.ordinal()] = rl(DjinnLook.skinPath(d.id(), kind, true)));
    }

    /** The first look's skin (kept for callers that know no sets). */
    public static ResourceLocation skin(Djinn d) { return skin(d, DjinnLook.BASE); }

    public static ResourceLocation glowSkin(Djinn d) { return glowSkin(d, DjinnLook.BASE); }

    /** The 64x64 body-art overlay of the Maso: the dark one, the Djinn's own pattern if it exists, else the shared rune. */
    public static ResourceLocation rune(Djinn d, boolean dark) {
        int i = dark ? 1 : 0;
        ResourceLocation r = RUNE[i][d.ordinal()];
        if (r != null) return r;
        boolean unique = !dark && exists(DjinnLook.runePath(d.id(), false, true));
        return RUNE[i][d.ordinal()] = rl(DjinnLook.runePath(d.id(), dark, unique));
    }

    public static ResourceLocation rune(Djinn d) { return rune(d, false); }

    /** The Lesser Summon's bust (the dark one for a dark Djinn if the file exists). */
    public static ResourceLocation bust(Djinn d, boolean dark) {
        int i = dark ? 1 : 0;
        ResourceLocation r = BUST[i][d.ordinal()];
        if (r != null) return r;
        boolean darkBust = dark && exists(DjinnLook.bustPath(d.id(), true, true));
        return BUST[i][d.ordinal()] = rl(DjinnLook.bustFile(d.id(), dark, darkBust, DjinnLookConfig.classic()));   // the design audit's v2 busts unless djinnLookClassic
    }

    public static ResourceLocation bust(Djinn d) { return bust(d, false); }

    /** The black veins drawn over a dark Djinn's skin, or null if the file is missing. */
    public static ResourceLocation art(Djinn d) {
        ResourceLocation r = ART[d.ordinal()];
        if (r != null) return r;
        String path = DjinnLook.artPath(d.id());
        return exists(path) ? (ART[d.ordinal()] = rl(path)) : null;
    }

    private static boolean exists(String path) {
        Boolean b = EXISTS.get(path);
        if (b == null) {
            Minecraft mc = Minecraft.getInstance();
            b = mc != null && mc.getResourceManager().getResource(rl(path)).isPresent();
            EXISTS.put(path, b);
        }
        return b;
    }

    public static void clear() {
        for (Data[][] sets : CACHE) for (Data[] row : sets) java.util.Arrays.fill(row, null);
        clearSets();
        DjinnMove.clear();
        for (ResourceLocation[] row : RUNE) java.util.Arrays.fill(row, null);
        for (ResourceLocation[] row : BUST) java.util.Arrays.fill(row, null);
        java.util.Arrays.fill(ART, null);
        WARNED.clear();
        EXISTS.clear();
    }

    private static final int[] REMADE = {DjinnLook.BLENDER, DjinnLook.NEW}, BLOCKY = {DjinnLook.NEW};

    /** The set a Djinn is drawn from: the first of {@link DjinnLook#chain} whose marker piece exists ({@link DjinnLook#BASE} if none does). */
    public static int setOf(Djinn d, boolean dark) {
        int i = dark ? 1 : 0, cached = SET[i][d.ordinal()];
        if (cached >= 0) return cached;
        if (!dark && !DjinnLookConfig.classic())
            for (int kind : DjinnLookConfig.blockyArmour() ? BLOCKY : REMADE)
                if (exists("djinn/" + DjinnLook.dir(d.id(), kind) + "/" + DjinnLook.MARKER_PIECE + ".txt")) return SET[i][d.ordinal()] = kind;
        if (dark && !DjinnLookConfig.classic() && !DjinnLookConfig.blockyArmour() && exists(DjinnLook.skinPath(d.id(), DjinnLook.BLENDER_DARK, false))) return SET[i][d.ordinal()] = DjinnLook.BLENDER_DARK;
        boolean bone = d == Djinn.BELIAL && com.newuniverse.nusmp.relics.djinn.BelialCanon.on();   // 4.24.1: the white bone dragon, only while the canon Belial is on
        int found = DjinnLook.pickSet(dark, bone, kind -> exists("djinn/" + DjinnLook.dir(d.id(), kind) + "/" + DjinnLook.MARKER_PIECE + ".txt"));
        return SET[i][d.ordinal()] = found;
    }

    public static Data get(Djinn d, Piece p) { return get(d, p, false); }

    public static Data get(Djinn d, Piece p, boolean dark) {
        Data[] row = CACHE[dark ? 1 : 0][d.ordinal()];
        Data cached = row[p.ordinal()];
        if (cached != null) return cached;
        int kind = setOf(d, dark);
        if (DjinnLook.remade(kind) && p == Piece.WEAPON) kind = dark ? DjinnLook.DARK : DjinnLook.UNIQUE;               // the remade armour keeps the Djinn's own weapon
        Data data = load(DjinnLook.dir(d.id(), kind) + "/" + p.file(), kind);
        row[p.ordinal()] = data;
        return data;
    }

    private static Data load(String key, int kind) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(rl("djinn/" + key + ".txt"));
            if (res.isEmpty()) return Data.EMPTY;
            try (BufferedReader in = MeshText.reader(res.get())) { return parse(in, kind); }
        } catch (Exception ex) {
            if (WARNED.put(key, Boolean.TRUE) == null) LogUtils.getLogger().error("[anime_multiverse] Djinn armour piece {} failed to load; it is not drawn", key, ex);
            return Data.EMPTY;
        }
    }

    static Data parse(BufferedReader in, int kind) throws java.io.IOException {
        List<float[]> body = new ArrayList<>(), glow = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            if (!line.startsWith("qn ")) continue;
            String[] v = line.trim().split("\\s+");
            int layer = Integer.parseInt(v[1]);
            float[] q = new float[32];
            for (int k = 0; k < 4; k++) {
                int o = 2 + k * 8, w = k * 8;
                for (int j = 0; j < 8; j++) q[w + j] = Float.parseFloat(v[o + j]);
                q[w + 3] /= 128f;
                q[w + 4] /= 128f;
            }
            if (layer == 0) body.add(q);
            else if (layer == 2) glow.add(q);
        }
        if (DjinnLook.blender(kind)) {                                          // the largest first, so that far away the front part of the array is enough
            java.util.Comparator<float[]> bySize = java.util.Comparator.comparingDouble(q -> -area(q, 0));
            body.sort(bySize);
            glow.sort(bySize);
        }
        return new Data(flatten(body), flatten(glow), kind);
    }

    static final float FAR_SHARE = 0.85f;

    private static int far(float[] quads, int kind) {
        if (!DjinnLook.blender(kind)) return quads.length;
        double all = 0, sum = 0;
        for (int i = 0; i < quads.length; i += 32) all += area(quads, i);
        int n = 0;
        while (n < quads.length && sum < all * FAR_SHARE) { sum += area(quads, n); n += 32; }
        return n;
    }

    /** The surface of the quad at {@code i}: half the cross product of its diagonals. */
    private static double area(float[] q, int i) {
        double ax = q[i + 16] - q[i], ay = q[i + 17] - q[i + 1], az = q[i + 18] - q[i + 2], bx = q[i + 24] - q[i + 8], by = q[i + 25] - q[i + 9], bz = q[i + 26] - q[i + 10];
        double x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx;
        return Math.sqrt(x * x + y * y + z * z) / 2;
    }

    private static float[] flatten(List<float[]> quads) {
        float[] out = new float[quads.size() * 32];
        for (int i = 0; i < quads.size(); i++) System.arraycopy(quads.get(i), 0, out, i * 32, 32);
        return out;
    }
}

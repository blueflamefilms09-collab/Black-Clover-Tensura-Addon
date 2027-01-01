package com.newuniverse.nusmp.vfx.client.follower;

/**
 * Flowing magic: see-through textured faces laid over the solid shapes of {@link FollowerFxMesh}. Four shapes make everything: a sprite, a ribbon, a turned body (beam, cone, shell, shock wave) and a flat sign.
 * The picture in a texture is a height map; the alpha of a corner says how much of it is still there, so edges burn away instead of ending in a straight line (shaders/core/follower_magic.fsh).
 * Same frame as the solids: the caster at 0,0,0 looking along +z. No allocation per frame, no Minecraft class is named (tests and tools/followers/film run it). Render thread only.
 */
public final class MagicMesh {
    public static final int MAX_QUADS = 2600;
    /** The pictures, textures/particle/magic_*.png. {@link #SOFT} is the plain round light and is not burnt away; {@link #MOON} and {@link #MOON_FACE} are firm surfaces ({@link #firm}): drawn first and hide what is behind them. */
    public static final int FLAME = 0, STREAK = 1, RIBBON = 2, SMOKE = 3, LICK = 4, SPARK = 5, SOFT = 6, SIGN_SUN = 7, SIGN_DRAGON = 8, SIGN_TREE = 9, SIGN_SKY = 10, SIGN_LOTUS = 11, CRACK = 12, LEAF = 13, MOON = 14, MOON_FACE = 15;
    /** The casting sigils, one figure for each school (see {@link #sigil}), a heap of cloud, a spiral galaxy from above, and northern light (it stands up along {@code u}, for {@link #blade}). */
    public static final int SIGIL_HEAVEN = 16, SIGIL_ECLIPSE = 17, SIGIL_DRAGON = 18, SIGIL_NATURE = 19, SIGIL_DAWN = 20, SIGIL_VOID = 21, SIGIL_FROST = 22, SIGIL_STORM = 23, SIGIL_BOOK = 24, CLOUD = 25, GALAXY = 26, AURORA = 27;
    /** The band of the milky way (it runs along {@code u}), and the sigil of the moon dancer. */
    public static final int MILKY = 28, SIGIL_MOON = 29;
    /** A band of chain for {@link #ribbon} (one tile = two links, three times as long as the band's half width), and one arm of a snow crystal, root at {@code v} 0, in a sixth of a circle; it grows out of the root as its alpha rises. */
    public static final int CHAIN = 30, RIME = 31;
    /** Two friezes that repeat along u, for {@link #net}: his crown with the band of swords (v 0 to 0.62, 0.66 to 1), and her silk with its lace hem and a row of blossoms under it. */
    public static final int CROWN = 32, SILK = 33;
    /** Ice with a surface in big pixels, firm: two strips for tusks on the left, eight kinds of facet on the right (white_hunt's wolves and jaw). */
    public static final int ICE = 34;
    /** A band of star runes, small signs of the sky joined by hairlines between two fine rails. It repeats along {@code u} and is eight times as long as high, for {@link #node}. */
    public static final int STAR_RUNES = 35;
    /** The named grimoire spells, Time and Sealing Magic (client.flow): three sigils, the clock face, and two bands for {@link #node} that repeat along {@code u} (Roman numerals 16 times as long as high, seal runes 8 times). */
    public static final int SIGIL_STAR = 36, SIGIL_THORN = 37, SIGIL_CLOCK = 38, NUMERALS = 39, SIGIL_SEAL = 40, RUNES_SEAL = 41;
    /** The atlas of the solid things: throne sword, rose column, bookcase ({@code magic.Props}). */
    public static final int PROPS = 42;
    /** The Black Thunder Awakening (client.flow.ThunderAwakening): its sigil, the tiger's fur (firm) and the stripes over it, a bolt that burns along both edges, a tuft of its mane. */
    public static final int THUNDER_SIGIL = 43, FUR = 44, STRIPE = 45, BOLT = 46, TUFT = 47;
    /** The avatar skill (client.avatar): the loom, the twins and the web of selves, and cloth of light that repeats at every edge. */
    public static final int SIGIL_LOOM = 48, SIGIL_TWINS = 49, SIGIL_SELVES = 50, WEAVE = 51;
    /** The newer followers (the *Moves classes): a drawing of light (sigil, letters, whatever they need) and one sheet for their solid things each. */
    public static final int SIGN_HEARTHGUARD = 52, KIT_HEARTHGUARD = 53, SIGN_THORNBOW = 54, KIT_THORNBOW = 55, SIGN_DUSK_ACOLYTE = 56, KIT_DUSK_ACOLYTE = 57, SIGN_IRONVINE = 58, KIT_IRONVINE = 59, SIGN_SPARKWRIGHT = 60, KIT_SPARKWRIGHT = 61, SIGN_MISTWALKER = 62, KIT_MISTWALKER = 63;
    /** The billows of Half-Cold Half-Hot: eight frames of 32 side by side ({@link #billow}). */
    public static final int HCHH_FIRE = 64;
    /** The seven newer SSR followers: the painted sheet of their solid things (an odd number, so it is firm) and their casting sigil. */
    public static final int KIT_EMBERWING = 65, SIGN_EMBERWING = 66, KIT_FROSTWEAVER = 67, SIGN_FROSTWEAVER = 68, KIT_SUNPETAL = 69, SIGN_SUNPETAL = 70, KIT_RAVENSHOT = 71, SIGN_RAVENSHOT = 72, KIT_GRANITE = 73, SIGN_GRANITE = 74, KIT_FANDANCE = 75, SIGN_FANDANCE = 76, KIT_RUNEBOUND = 77, SIGN_RUNEBOUND = 78;
    /** New effects for attacks of the older followers: solid sheet (odd, so firm), then the light drawing; a follower without one has the spark in its place. */
    public static final int KIT_EMBER = 79, SIGN_EMBER = 80, KIT_FENRIRA = 81, KIT_FENRIRB = 83, KIT_GRACEA = 85, SIGN_GRACEA = 86, KIT_GRACEB = 87, KIT_CLOCK = 89, SIGN_CLOCK = 90;
    /** The second round of them. */
    public static final int KIT_HOLLOWA = 91, SIGN_HOLLOWA = 92, KIT_HOLLOWB = 93, SIGN_HOLLOWB = 94, KIT_TREEA = 95, KIT_TREEB = 97, SIGN_TREEB = 98, KIT_ECLIPSEA = 99, KIT_ECLIPSEB = 101, SIGN_ECLIPSEB = 102;
    /** Painting Magic's great spells (client.flow.PaintGrand): the pixel sheet of its figures (firm), a splat of wet paint, and four painted bands of storm that repeat along {@code u} (firm). */
    public static final int KIT_PAINTING = 103, PAINT_SPLASH = 104, STORM_PAINTING = 105, FLOW_PAINTING = 106, KIT_PAINTING_TWO = 143;
    /** The third round of them. */
    public static final int KIT_PIERCERA = 107, SIGN_PIERCERA = 108, KIT_PIERCERB = 109, SIGN_PIERCERB = 110, KIT_DRAGONA = 111, SIGN_DRAGONA = 112, KIT_DRAGONB = 113, SIGN_DRAGONB = 114, KIT_BULWARKA = 115, SIGN_BULWARKA = 116, KIT_BULWARKB = 117, SIGN_BULWARKB = 118;
    /** The six newer SSSR followers: solid sheet, then the light drawing of their one sigil. */
    public static final int KIT_HARPOONER = 119, SIGN_HARPOONER = 120, KIT_STORMCALLER = 121, SIGN_STORMCALLER = 122, KIT_VESTAL = 123, SIGN_VESTAL = 124, KIT_JUGGERNAUT = 125, SIGN_JUGGERNAUT = 126, KIT_RONIN = 127, SIGN_RONIN = 128, KIT_ARTIFICER = 129, SIGN_ARTIFICER = 130;
    /** The six newer UR followers: solid sheet, then the light drawing of their one sigil. */
    public static final int KIT_TEMPLAR = 131, SIGN_TEMPLAR = 132, KIT_ARCHON = 133, SIGN_ARCHON = 134, KIT_ORACLE = 135, SIGN_ORACLE = 136, KIT_HUNTRESS = 137, SIGN_HUNTRESS = 138, KIT_TITAN = 139, SIGN_TITAN = 140, KIT_LANCER = 141, SIGN_LANCER = 142;
    /** The fourth and last round of new effects for the older followers: light drawing, then the solid sheet (odd, so firm). */
    public static final int SIGN_STONE = 144, KIT_STONE = 145, SIGN_MOONBLADE = 146, KIT_MOONBLADE = 147, SIGN_GALE = 148, KIT_GALE = 149, SIGN_CINDER = 150, KIT_CINDER = 151, SIGN_MAID = 152, KIT_MAID = 153, SIGN_FLETCHER = 154, KIT_FLETCHER = 155, SIGN_DOLL = 156, KIT_DOLL = 157, SIGN_DAWNKNIGHT = 158, KIT_DAWNKNIGHT = 159, SIGN_WINTER = 160, KIT_WINTER = 161, SIGN_CRIMSONA = 162, KIT_CRIMSONA = 163, SIGN_CRIMSONB = 164, KIT_CRIMSONB = 165, SIGN_VEILA = 166, KIT_VEILA = 167, SIGN_VEILB = 168, KIT_VEILB = 169;
    public static final String[] NAMES = {"magic_flame", "magic_streak", "magic_ribbon", "magic_smoke", "magic_lick", "magic_spark", "glow_soft", "magic_sign_sun", "magic_sign_dragon", "magic_sign_tree", "magic_sign_sky", "magic_sign_lotus", "magic_crack", "magic_leaf", "magic_moon", "magic_moon_face",
        "magic_sigil_heaven", "magic_sigil_eclipse", "magic_sigil_dragon", "magic_sigil_nature", "magic_sigil_dawn", "magic_sigil_void", "magic_sigil_frost", "magic_sigil_storm", "magic_sigil_book", "magic_cloud", "magic_galaxy", "magic_aurora", "magic_milky", "magic_sigil_moon", "magic_chain", "magic_rime", "magic_crown", "magic_silk", "magic_ice", "magic_star_runes",
        "magic_sigil_star", "magic_sigil_thorn", "magic_sigil_clock", "magic_numerals", "magic_sigil_seal", "magic_runes_seal", "magic_props",
        "thunder_sigil", "thunder_fur", "thunder_stripe", "thunder_bolt", "thunder_tuft",
        "magic_sigil_loom", "magic_sigil_twins", "magic_sigil_selves", "magic_weave",
        "magic_sign_hearthguard", "magic_kit_hearthguard", "magic_sign_thornbow", "magic_kit_thornbow", "magic_sign_dusk_acolyte", "magic_kit_dusk_acolyte", "magic_sign_ironvine", "magic_kit_ironvine", "magic_sign_sparkwright", "magic_kit_sparkwright", "magic_sign_mistwalker", "magic_kit_mistwalker", "hchh_fire",
        "magic_kit_emberwing", "magic_sign_emberwing", "magic_kit_frostweaver", "magic_sign_frostweaver", "magic_kit_sunpetal", "magic_sign_sunpetal", "magic_kit_ravenshot", "magic_sign_ravenshot", "magic_kit_granite", "magic_sign_granite", "magic_kit_fandance", "magic_sign_fandance", "magic_kit_runebound", "magic_sign_runebound",
        "magic_kit_ember", "magic_sign_ember", "magic_kit_fenrira", "magic_spark", "magic_kit_fenrirb", "magic_spark", "magic_kit_gracea", "magic_sign_gracea", "magic_kit_graceb", "magic_spark", "magic_kit_clock", "magic_sign_clock",
        "magic_kit_hollowa", "magic_sign_hollowa", "magic_kit_hollowb", "magic_sign_hollowb", "magic_kit_treea", "magic_spark", "magic_kit_treeb", "magic_sign_treeb", "magic_kit_eclipsea", "magic_spark", "magic_kit_eclipseb", "magic_sign_eclipseb",
        "magic_kit_painting", "magic_paint_splash", "magic_storm_painting", "magic_flow_painting",
        "magic_kit_piercera", "magic_sign_piercera", "magic_kit_piercerb", "magic_sign_piercerb", "magic_kit_dragona", "magic_sign_dragona", "magic_kit_dragonb", "magic_sign_dragonb", "magic_kit_bulwarka", "magic_sign_bulwarka", "magic_kit_bulwarkb", "magic_sign_bulwarkb",
        "magic_kit_harpooner", "magic_sign_harpooner", "magic_kit_stormcaller", "magic_sign_stormcaller", "magic_kit_vestal", "magic_sign_vestal", "magic_kit_juggernaut", "magic_sign_juggernaut", "magic_kit_ronin", "magic_sign_ronin", "magic_kit_artificer", "magic_sign_artificer",
        "magic_kit_templar", "magic_sign_templar", "magic_kit_archon", "magic_sign_archon", "magic_kit_oracle", "magic_sign_oracle", "magic_kit_huntress", "magic_sign_huntress", "magic_kit_titan", "magic_sign_titan", "magic_kit_lancer", "magic_sign_lancer", "magic_kit_painting_two",
        "magic_sign_stone", "magic_kit_stone", "magic_sign_moonblade", "magic_kit_moonblade", "magic_sign_gale", "magic_kit_gale", "magic_sign_cinder", "magic_kit_cinder", "magic_sign_maid", "magic_kit_maid", "magic_sign_fletcher", "magic_kit_fletcher", "magic_sign_doll", "magic_kit_doll", "magic_sign_dawnknight", "magic_kit_dawnknight", "magic_sign_winter", "magic_kit_winter", "magic_sign_crimsona", "magic_kit_crimsona", "magic_sign_crimsonb", "magic_kit_crimsonb", "magic_sign_veila", "magic_kit_veila", "magic_sign_veilb", "magic_kit_veilb",
        "magic_kit_ice", "magic_kit_wind", "magic_kit_light", "magic_kit_lightning", "magic_own_lightning", "magic_kit_fire", "magic_own_fire", "magic_kit_blood", "magic_kit_sealing", "magic_own_sealing", "magic_own_slash", "magic_kit_anti_magic", "magic_kit_mirror", "magic_kit_star", "magic_own_star", "magic_own_wind", "magic_kit_ash", "magic_own_ash", "magic_own_cherry_blossom", "magic_kit_briar", "magic_kit_plant", "magic_kit_cotton", "magic_kit_food", "magic_own_food", "magic_kit_storm", "magic_own_storm", "magic_kit_explosion", "magic_kit_dark", "magic_kit_gravity", "magic_kit_curse", "magic_kit_mist", "magic_own_mist", "magic_kit_shadow", "magic_kit_poison_plant", "magic_kit_steel", "magic_own_steel", "magic_kit_world_tree", "magic_kit_skin", "magic_kit_bubble", "magic_own_bubble", "magic_own_thread", "magic_kit_magma", "magic_kit_magma_crust", "magic_kit_magma_melt", "magic_kit_magma_ash", "magic_kit_demon_fire", "magic_kit_chain", "magic_kit_sand", "magic_own_sand", "magic_kit_sand_fall", "magic_kit_sand_guard", "magic_kit_sand_loose", "magic_kit_sand_pressed", "magic_kit_beast", "magic_kit_bone", "magic_kit_transmutation", "magic_kit_transmutation_anime", "magic_kit_recombination", "magic_kit_recombination_anime", "magic_kit_demon_ice", "magic_kit_glass", "magic_own_glass", "magic_kit_sound", "magic_kit_water", "magic_own_water", "magic_kit_spatial", "magic_own_spatial", "magic_kit_mercury", "magic_kit_iron", "magic_kit_demon_water", "magic_kit_song", "magic_kit_dream", "magic_kit_dream_toys", "magic_kit_air", "magic_kit_barrier", "magic_kit_compass", "magic_kit_copper", "magic_kit_demon_beast", "magic_kit_soul", "magic_kit_bronze", "magic_kit_key", "magic_kit_copy", "magic_kit_corundum", "magic_kit_tree", "magic_kit_creation", "magic_kit_kotodama", "magic_kit_crystal", "magic_kit_mineral", "magic_kit_stone_magic", "magic_kit_permeation", "magic_kit_switching", "magic_kit_smoke", "magic_kit_snow", "magic_kit_body", "magic_kit_rock", "magic_kit_sandstone", "magic_own_sandstone", "magic_kit_fungus", "magic_kit_poison", "magic_kit_vine", "magic_kit_scale", "magic_kit_wing", "magic_kit_eyeball", "magic_kit_red_ochre", "magic_own_red_ochre", "magic_kit_shakudo", "magic_kit_eye", "magic_kit_game", "magic_kit_dice", "magic_kit_legion", "magic_kit_butoh", "magic_kit_air_ultimate", "magic_kit_barrier_ultimate", "magic_kit_soul_corpse", "magic_kit_gel", "magic_kit_ice_wedge", "magic_kit_curse_warding", "magic_kit_mud"};
    /** The picture of that name; the drawings of single spells (client.flow.MagicArt) bring theirs. */
    public static int picture(String name) { int i = java.util.Arrays.asList(NAMES).indexOf(name); if (i < 0) throw new IllegalArgumentException(name); return i; }
    /** How a turned body is lit: evenly, brightest where it faces you (a beam), only along its outline (a bubble, a hologram), or by the lamp of {@link #lamp}. */
    public static final int EVEN = 0, CORE = 1, RIM = 2, LAMP = 3;
    /** The firm pictures: drawn first, without light, and they hide what is behind them. */
    public static boolean firm(int tex) { return tex > KIT_PAINTING_TWO ? NAMES[tex].startsWith("magic_kit_") : tex == MOON || tex == MOON_FACE || tex == ICE || tex == PROPS || tex == FUR || tex == FLOW_PAINTING || tex > WEAVE && (tex - WEAVE) % 2 == 0; }
    private static final int POINTS = 65;
    private static final float TAU = (float) (Math.PI * 2);

    public final float[] pos = new float[MAX_QUADS * 12], uv = new float[MAX_QUADS * 8];
    public final int[] col = new int[MAX_QUADS * 4];
    public final short[] tex = new short[MAX_QUADS];
    public final boolean[] add = new boolean[MAX_QUADS];
    private int count;
    /** Where the entities of the cast stand (x, y, z each): foes, or allies of a healing move. -1 of them: a picture without a game, the move uses its own examples. */
    public final float[] place = new float[FollowerFxMesh.MARKS * 3];
    public int places = -1;
    /** How many different ones the places stand for: a volley at fewer foes than places gets them again from the first on (FollowerFxData.SHARE), so one foe alone fills them all. */
    public int foes() {
        for (int k = 1; k < places; k++) if (place[k * 3] == place[0] && place[k * 3 + 1] == place[1] && place[k * 3 + 2] == place[2]) return k;
        return places;
    }

    private float eyeX, eyeY, eyeZ, ex, ey, ez, rx, ry, rz, ux, uy, uz, fade, detail;
    private float target, rigid, dist, rise, held;
    /** The points of the next ribbon (x, y, z, half width, colour), or the rings of the next turned body (how far along its axis, radius, colour). */
    private final float[] px = new float[POINTS], py = new float[POINTS], pz = new float[POINTS], pw = new float[POINTS];
    private final int[] pc = new int[POINTS];
    private int points, shadow;
    private float lampX, lampY, lampZ, lampEdge;
    private final float[] row = new float[4 * 2 * POINTS];
    private final float[] ring = new float[4 * 1200];
    private final int[] ringCol = new int[1200], sigilCol = new int[4];
    private final float[] fr = new float[9], w = new float[12], sigilUv = new float[8];

    public int quads() { return count; }

    /** The eye and the directions of the screen in the caster's frame. {@code detail} 1 near, less far away. */
    public MagicMesh begin(float eyeX, float eyeY, float eyeZ, float rightX, float rightY, float rightZ, float upX, float upY, float upZ, float fade, float detail) {
        this.eyeX = ex = eyeX; this.eyeY = ey = eyeY; this.eyeZ = ez = eyeZ; rx = rightX; ry = rightY; rz = rightZ; ux = upX; uy = upY; uz = upZ;
        this.fade = clamp(fade); this.detail = clamp(detail);
        count = points = 0;
        target = 0; held = -1; body = null;
        return this;
    }

    /** Stretches the picture's distance to the real one, as {@link FollowerFxMesh} does with the solids. */
    public void reach(float target, float rigid, float dist, float rise) { this.target = target; this.rigid = rigid; this.dist = dist; this.rise = rise; }

    /** A caster with an animal's body ({@link com.newuniverse.nusmp.vfx.client.follower.magic.BeastMoves}): the magic round it is made wider, and what leaves the mouth or the paws starts there. Null = a body on two legs. After {@link #begin}. */
    public void body(float[] body) { this.body = body; }
    private float[] body;

    /** What follows is stretched to the real distance as one stiff piece that hangs at {@code z}, so round things stay round. Below 0 = every point for itself again. What turns to the eye is worked out for where the piece really hangs. */
    public void hold(float z) { held = z; warp(0, 0, 0); ex = eyeX; ey = eyeY - w[1]; ez = eyeZ - w[2]; }

    /** Where you stand, in the caster's frame: 0 x, 1 y, 2 z. */
    public float eye(int axis) { return axis == 0 ? ex : axis == 1 ? ey : ez; }

    /** Fewer pieces far away, never under {@code least}. */
    public float detail() { return detail; }
    public int some(int n, int least) { return Math.max(least, Math.round(n * detail)); }

    // ------------------------------------------------------------------ shapes
    /** A picture that always faces you. */
    public void sprite(int t, boolean light, float x, float y, float z, float half, float turn, int argb) {
        if (half <= 0.004f || argb >>> 24 < 3) return;
        float c = cos(turn) * half, s = sin(turn) * half;
        float ax = rx * c + ux * s, ay = ry * c + uy * s, az = rz * c + uz * s, bx = ux * c - rx * s, by = uy * c - ry * s, bz = uz * c - rz * s;
        warp(x, y, z);
        x = w[0]; y = w[1]; z = w[2];
        if ((t == CLOUD || t == SMOKE) && half > 0.7f) {                                   // a big cloud right at your eye thins out, or it would fill the whole screen
            float near = clamp((len(ex - x, ey - y, ez - z) / half - 1.2f) / 2.2f); if (near < 1) { argb = Math.round((argb >>> 24) * near) << 24 | argb & 0xFFFFFF; if (argb >>> 24 < 3) return; }
        }
        raw(t, light, x - ax - bx, y - ay - by, z - az - bz, x + ax - bx, y + ay - by, z + az - bz, x + ax + bx, y + ay + by, z + az + bz, x - ax + bx, y - ay + by, z - az + bz, 0, 1, 1, 1, 1, 0, 0, 0, argb, argb, argb, argb);
    }

    /** One frame of a picture that holds {@code frames} side by side, always facing you: {@code life} 0..1 picks it. */
    public void billow(int t, boolean light, float x, float y, float z, float half, float turn, int frames, float life, int argb) {
        if (half <= 0.004f || argb >>> 24 < 3) return;
        float c = cos(turn) * half, s = sin(turn) * half;
        float ax = rx * c + ux * s, ay = ry * c + uy * s, az = rz * c + uz * s, bx = ux * c - rx * s, by = uy * c - ry * s, bz = uz * c - rz * s;
        warp(x, y, z);
        x = w[0]; y = w[1]; z = w[2];
        float u = Math.min(frames - 1, (int) (clamp(life) * frames)) / (float) frames, v = u + 1f / frames;
        raw(t, light, x - ax - bx, y - ay - by, z - az - bz, x + ax - bx, y + ay - by, z + az - bz, x + ax + bx, y + ay + by, z + az + bz, x - ax + bx, y - ay + by, z - az + bz, u, 1, v, 1, v, 0, u, 0, argb, argb, argb, argb);
    }

    /** A flame, a spark or a drop drawn out along a direction, still facing you. */
    public void streak(int t, boolean light, float x, float y, float z, float dx, float dy, float dz, float half, int tail, int head) {
        point(x, y, z, half, tail);
        point(x + dx, y + dy, z + dz, half, head);
        ribbon(t, light, 1f, 0f);
    }

    public void point(float x, float y, float z, float half, int argb) {
        if (points >= POINTS) return;
        px[points] = x; py[points] = y; pz[points] = z; pw[points] = half; pc[points++] = argb;
    }

    /** A band through the points given, turned to you all along; the picture runs {@code repeat} times over it and slides by {@code scroll}. */
    public void ribbon(int t, boolean light, float repeat, float scroll) { band(t, light, repeat, scroll, 0, 0, 0, false); }

    /** The same band, but standing in the world: its width lies along the direction given (petals, wings, leaves). */
    public void blade(int t, boolean light, float repeat, float scroll, float sx, float sy, float sz) { band(t, light, repeat, scroll, sx, sy, sz, true); }

    private void band(int t, boolean light, float repeat, float scroll, float sx, float sy, float sz, boolean fixed) {
        int n = points;
        points = 0;
        if (n < 2) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = px[b] - px[a], dy = py[b] - py[a], dz = pz[b] - pz[a], x = sx, y = sy, z = sz;
            if (!fixed) {
                float vx = ex - px[i], vy = ey - py[i], vz = ez - pz[i];
                x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx;
            }
            float l = Math.max(1e-5f, len(x, y, z)), k = pw[i] / l;
            put(row, i * 8, px[i] - x * k, py[i] - y * k, pz[i] - z * k);
            put(row, i * 8 + 4, px[i] + x * k, py[i] + y * k, pz[i] + z * k);
        }
        for (int i = 0; i + 1 < n; i++) {
            float v0 = scroll + repeat * i / (n - 1), v1 = scroll + repeat * (i + 1) / (n - 1);
            int p = i * 8, q = p + 8;
            quad(t, light, row, p, row, p + 4, row, q + 4, row, q, 0, v0, 1, v0, 1, v1, 0, v1, pc[i], pc[i], pc[i + 1], pc[i + 1]);
        }
    }

    public void ring(float along, float radius, int argb) { point(along, radius, 0, 0, argb); }

    /**
     * A body turned round an axis through the rings given: a beam, a cone of fire, a bubble, a shock wave. The picture goes {@code around} times round it and {@code repeat} times along it,
     * slides by {@code scroll} and leans by {@code lean} turns (so it winds).
     */
    public void turned(int t, boolean light, float x, float y, float z, float nx, float ny, float nz, int sides, float around, float repeat, float scroll, float spin, float lean, int look) {
        int n = points;
        points = 0;
        if (n < 2) return;
        frame(nx, ny, nz);
        int s = sides <= 6 ? sides : Math.max(6, Math.round(sides * (0.5f + 0.5f * detail)));
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float da = px[b] - px[a], dr = py[b] - py[a], l = Math.max(1e-5f, (float) Math.sqrt(da * da + dr * dr)), out = da / l, up = -dr / l;
            for (int k = 0; k <= s; k++) {
                float g = TAU * k / s, c = cos(g), d = sin(g), ox = fr[3] * c + fr[6] * d, oy = fr[4] * c + fr[7] * d, oz = fr[5] * c + fr[8] * d;
                float X = x + fr[0] * px[i] + ox * py[i], Y = y + fr[1] * px[i] + oy * py[i], Z = z + fr[2] * px[i] + oz * py[i];
                int o = i * (s + 1) + k;
                if (o * 4 + 3 >= ring.length) return;
                put(ring, o * 4, X, Y, Z);
                float seen = 1f;
                if (look == CORE || look == RIM) {
                    float vx = ex - X, vy = ey - Y, vz = ez - Z, f = Math.abs((ox * out + fr[0] * up) * vx + (oy * out + fr[1] * up) * vy + (oz * out + fr[2] * up) * vz) / Math.max(1e-4f, len(vx, vy, vz));
                    seen = look == CORE ? Math.min(1f, f * 1.25f) : (1f - f) * (1f - f) * 0.92f + 0.08f;
                }
                if (look == LAMP) ringCol[o] = blend(shadow, pc[i], ((ox * out + fr[0] * up) * lampX + (oy * out + fr[1] * up) * lampY + (oz * out + fr[2] * up) * lampZ - lampEdge) * 5f + 0.5f);
                else ringCol[o] = alpha(pc[i], seen);
            }
        }
        for (int i = 0; i + 1 < n; i++) {
            float v0 = scroll + repeat * i / (n - 1), v1 = scroll + repeat * (i + 1) / (n - 1), l0 = spin + lean * i / (n - 1), l1 = spin + lean * (i + 1) / (n - 1);
            for (int k = 0; k < s; k++) {
                int p = i * (s + 1) + k, q = p + s + 1;
                if ((ringCol[p] >>> 24) + (ringCol[p + 1] >>> 24) + (ringCol[q] >>> 24) + (ringCol[q + 1] >>> 24) < 6) continue;
                float u0 = around * k / s, u1 = around * (k + 1) / s;
                quad(t, light, ring, p * 4, ring, p * 4 + 4, ring, q * 4 + 4, ring, q * 4, u0 + l0, v0, u1 + l0, v0, u1 + l1, v1, u0 + l1, v1, ringCol[p], ringCol[p + 1], ringCol[q + 1], ringCol[q]);
            }
        }
    }

    /** A whole picture lying flat across a direction: a rune circle, a crack in the ground. */
    public void sign(int t, boolean light, float x, float y, float z, float nx, float ny, float nz, float half, float turn, int argb) {
        if (half <= 0.01f || argb >>> 24 < 3) return;
        frame(nx, ny, nz);
        for (int k = 0; k < 4; k++) {
            float g = turn + TAU * (k + 0.5f) / 4, c = cos(g) * half * 1.41421f, d = sin(g) * half * 1.41421f;
            put(row, k * 4, x + fr[3] * c + fr[6] * d, y + fr[4] * c + fr[7] * d, z + fr[5] * c + fr[8] * d);
        }
        quad(t, light, row, 0, row, 4, row, 8, row, 12, 0, 0, 1, 0, 1, 1, 0, 1, argb, argb, argb, argb);
    }

    /** Where the three rings of a sigil end, as parts of its half width. */
    private static final float[] BAND = {1f, 0.805f, 0.595f, 0f};

    /**
     * A casting sigil at a hand, on the ground or before a target: three rings of one picture (the double ring, the script, the figure) that hang {@code depth} apart along the direction and turn against each other.
     * {@code drawn} 0..1 writes it line by line round the circle, {@code broken} 0..1 lets it fly apart and burn away. 28 to 52 faces; without the figure ({@code inner} clear) 20 to 42.
     */
    public void sigil(int t, float x, float y, float z, float nx, float ny, float nz, float half, float turn, float depth, float drawn, float broken, int outer, int inner) {
        if (half <= 0.01f || drawn <= 0f || broken >= 1f) return;
        frame(nx, ny, nz);
        int n = Math.max(6, Math.round((half < 0.8f ? 7 : 10) * (0.5f + 0.5f * detail))) * 2;
        float flat = 1f / cos((float) Math.PI / n);
        for (int k = 0; k < 3; k++) {
            float pen = clamp(drawn * 1.5f - 0.25f * k) * 1.2f, spin = turn * (k == 0 ? 1f : k == 1 ? -0.7f : 1.6f), way = k == 1 ? -1f : 1f, r0 = BAND[k] * flat, r1 = BAND[k + 1] * flat, up = depth * k;
            int c = k == 0 ? outer : k == 1 ? outer & 0xFF000000 | blend(outer, inner, 0.5f) & 0xFFFFFF : inner, step = k == 2 ? 2 : 1;
            for (int i = 0; i < n; i += step) {                              // the figure in the middle is a fan, two of its corners to a face
                float wild = rnd(i + 31 * k, 97), off = broken * broken * (0.25f + 0.55f * wild) * half, lift = up + broken * depth * 2f * (wild - 0.3f), left = clamp(1f - broken * (1f + 0.6f * wild)), g = TAU * (i + step * 0.5f) / n * way + spin;
                float bx = (fr[3] * cos(g) + fr[6] * sin(g)) * off + fr[0] * lift, by = (fr[4] * cos(g) + fr[7] * sin(g)) * off + fr[1] * lift, bz = (fr[5] * cos(g) + fr[8] * sin(g)) * off + fr[2] * lift;
                for (int j = 0; j < 4; j++) {
                    int at = k == 2 ? Math.max(0, j - 1) : j == 0 || j == 3 ? 0 : 1;
                    float r = k == 2 ? j == 0 ? 0f : r0 : j < 2 ? r0 : r1, a = TAU * (i + at) / n * way, u = cos(a) * r, v = sin(a) * r, C = cos(a + spin) * r * half, S = sin(a + spin) * r * half;
                    put(row, j * 4, x + bx + fr[3] * C + fr[6] * S, y + by + fr[4] * C + fr[7] * S, z + bz + fr[5] * C + fr[8] * S);
                    sigilUv[j * 2] = 0.5f + 0.5f * u; sigilUv[j * 2 + 1] = 0.5f + 0.5f * v;
                    sigilCol[j] = alpha(c, left * (k == 2 && j == 0 ? clamp(pen) : clamp((pen - (i + at) / (float) n) * 5f)));
                }
                if ((sigilCol[0] | sigilCol[1] | sigilCol[2] | sigilCol[3]) >>> 24 < 3) continue;
                quad(t, true, row, 0, row, 4, row, 8, row, 12, sigilUv[0], sigilUv[1], sigilUv[2], sigilUv[3], sigilUv[4], sigilUv[5], sigilUv[6], sigilUv[7], sigilCol[0], sigilCol[1], sigilCol[2], sigilCol[3]);
            }
            if (k < 2 && pen > 0f && pen < 1f) {                               // the point that writes it
                float g = TAU * pen * way + spin, r = (BAND[k] - 0.1f) * half, C = cos(g) * r, S = sin(g) * r;
                sprite(SPARK, true, x + fr[0] * up + fr[3] * C + fr[6] * S, y + fr[1] * up + fr[4] * C + fr[7] * S, z + fr[2] * up + fr[5] * C + fr[8] * S, 0.12f + 0.16f * half, g, blend(c, 0xFFFFFFFF, 0.6f));
            }
        }
    }

    private final float[] net = new float[4 * 640], netUv = new float[2 * 640];
    private final int[] netCol = new int[640];
    private int nodes;

    /** One knot of the next net, row by row. */
    public void node(float x, float y, float z, float u, float v, int argb) {
        if (nodes >= netCol.length) return;
        put(net, nodes * 4, x, y, z);
        netUv[nodes * 2] = u; netUv[nodes * 2 + 1] = v; netCol[nodes++] = argb;
    }

    /** A free surface through the knots given, {@code across} of them in every row: a curtain, the lit part of a moon, a shadow on the ground. */
    public void net(int t, boolean light, int across) {
        int n = nodes / across;
        nodes = 0;
        for (int i = 0; i + 1 < n; i++) for (int k = 0; k + 1 < across; k++) {
            int a = i * across + k, b = a + 1, c = b + across, d = a + across;
            if ((netCol[a] >>> 24) + (netCol[b] >>> 24) + (netCol[c] >>> 24) + (netCol[d] >>> 24) < 6) continue;
            quad(t, light, net, a * 4, net, b * 4, net, c * 4, net, d * 4, netUv[a * 2], netUv[a * 2 + 1], netUv[b * 2], netUv[b * 2 + 1], netUv[c * 2], netUv[c * 2 + 1], netUv[d * 2], netUv[d * 2 + 1], netCol[a], netCol[b], netCol[c], netCol[d]);
        }
    }

    /** How you see a place: the direction from it to your eye (0-2), your right (3-5, always level) and up (6-8) there, and how far off you are (9). */
    public void facing(float x, float y, float z, float[] out) {
        float dx = ex - x, dy = ey - y, dz = ez - z, l = Math.max(1e-3f, len(dx, dy, dz)), h = (float) Math.sqrt(dx * dx + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float ax = h < 1e-3f ? 1 : dz * l / h, az = h < 1e-3f ? 0 : -dx * l / h;
        out[0] = dx; out[1] = dy; out[2] = dz; out[3] = ax; out[4] = 0; out[5] = az;
        out[6] = dy * az; out[7] = dz * ax - dx * az; out[8] = -dy * ax; out[9] = l;
    }

    // ------------------------------------------------------------------ ready-made parts
    /** A bubble with a glowing outline. */
    public void shell(int t, boolean light, float x, float y, float z, float r, float spin, int argb, int look) {
        for (int i = 0; i <= 8; i++) { float g = (float) Math.PI * i / 8; ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), argb); }
        turned(t, light, x, y, z, 0, 1, 0, 14, 2, 1.5f, spin * 0.5f, spin, 0, look);
    }

    /** A plain round ball standing upright (poles up and down). With {@link #MOON} it is firm and hides what is behind it: moons, black suns, seeds. */
    public void globe(int tex, boolean light, float x, float y, float z, float r, float spin, int argb, int look) {
        for (int i = 0; i <= 5; i++) { float g = 3.1416f * i / 5; ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), argb); }
        turned(tex, light, x, y, z, 0, 1, 0, light ? 10 : 12, 2, 1, 0, spin, 0, look);
    }

    /** The half of a ball that you can see: its outline is a clean circle from every side. With {@link #MOON} it is firm. */
    public void orb(int tex, boolean light, float x, float y, float z, float r, float spin, int argb, int look, int sides) {
        for (int i = 4; i >= 0; i--) { float g = 0.3927f * i; ring(cos(g) * r, Math.max(0.001f, sin(g) * r), argb); }
        turned(tex, light, x, y, z, ex - x, ey - y, ez - z, sides, 2, 1, 0, spin, 0, look);
    }

    /** The light for {@link #LAMP}: where it comes from, where its edge lies (-1 all lit .. 1 all dark) and the colour of the dark side. */
    public void lamp(float x, float y, float z, float edge, int dark) { float l = Math.max(1e-5f, len(x, y, z)); lampX = x / l; lampY = y / l; lampZ = z / l; lampEdge = edge; shadow = dark; }

    /** A see-through crystal: four or five long faces, brightest along its edges, from a foot to a point. */
    public void shard(float x, float y, float z, float dx, float dy, float dz, float half, float turn, int argb) {
        float l = len(dx, dy, dz);
        for (int k = 0; k < 2; k++) {
            ring(0, half * 0.55f, alpha(argb, k == 0 ? 0.75f : 0.35f)); ring(l * 0.3f, half, argb); ring(l * 0.72f, half * 0.72f, argb); ring(l, 0.002f, alpha(blend(argb, 0xFFFFFFFF, 0.5f), 1));
            turned(k == 0 ? STREAK : FLAME, k == 1, x, y, z, dx, dy, dz, 5, 1, 0.8f, turn * 0.37f, turn, 0.1f, k == 0 ? EVEN : RIM);
        }
    }

    /** A wave running outward in the plane across a direction; {@code open} 0..1 from birth to gone. */
    public void wave(float x, float y, float z, float nx, float ny, float nz, float r, float open, int argb) {
        float o = 1 - (1 - open) * (1 - open), out = r * o, in = out * (0.45f + 0.5f * open);
        ring(0, in, alpha(argb, 0));
        ring(0.05f * r, in + (out - in) * 0.6f, alpha(argb, 1 - open * open));
        ring(0, out, alpha(argb, 0.15f * (1 - open)));
        turned(FLAME, true, x, y, z, nx, ny, nz, 22, 5, 0.6f, -open * 0.7f, 0, 0, EVEN);
    }

    /** Soft light: a tight white-hot spot in a wide coloured one. */
    public void light(float x, float y, float z, float r, int argb, float strength) {
        sprite(SOFT, true, x, y, z, r, 0, alpha(argb, 0.45f * strength));
        sprite(SOFT, true, x, y, z, r * 0.45f, 0, alpha(blend(argb, 0xFFFFFFFF, 0.6f), 0.9f * strength));
    }

    /** Soft light behind a firm body: pushed away from the eye by {@code back}, so the body never cuts it in half. */
    public void halo(float x, float y, float z, float back, float half, int argb) {
        float dx = x - ex, dy = y - ey, dz = z - ez, l = Math.max(0.01f, len(dx, dy, dz)), k = back / l;
        sprite(SOFT, true, x + dx * k, y + dy * k, z + dz * k, half * (1 + k), 0, argb);
    }

    // ------------------------------------------------------------------ numbers
    public static float clamp(float x) { return Math.max(0f, Math.min(1f, x)); }
    public static float smooth(float x) { x = clamp(x); return x * x * (3 - 2 * x); }
    public static float ease(float x) { x = 1 - clamp(x); return 1 - x * x * x; }
    /** Up and down again between two moments, with soft ends. */
    public static float span(float t, float from, float full, float until, float gone) { return smooth((t - from) / Math.max(0.01f, full - from)) * (1 - smooth((t - until) / Math.max(0.01f, gone - until))); }
    public static float rnd(int n, int salt) { float x = (float) Math.sin(n * 12.9898 + salt * 78.233) * 43758.547f; return x - (float) Math.floor(x); }
    public static float frac(float x) { return x - (float) Math.floor(x); }
    public static float sin(float x) { return (float) Math.sin(x); }
    public static float cos(float x) { return (float) Math.cos(x); }
    public static float mix(float a, float b, float k) { return a + (b - a) * k; }
    public static int alpha(int argb, float k) { return Math.max(0, Math.min(255, (int) ((argb >>> 24) * k))) << 24 | argb & 0xFFFFFF; }
    public static int blend(int a, int b, float k) {
        int out = 0;
        for (int s = 24; s >= 0; s -= 8) { int x = a >>> s & 255; out |= (int) (x + ((b >>> s & 255) - x) * clamp(k)) << s; }
        return out;
    }

    // ------------------------------------------------------------------ inside
    private void frame(float x, float y, float z) {
        float l = Math.max(1e-6f, len(x, y, z));
        x /= l; y /= l; z /= l;
        float ax = z, ay = 0, az = -x;
        if (Math.abs(y) > 0.95f) { ax = 1; ay = -x / y; az = 0; }
        l = len(ax, ay, az);
        ax /= l; ay /= l; az /= l;
        fr[0] = x; fr[1] = y; fr[2] = z; fr[3] = ax; fr[4] = ay; fr[5] = az;
        fr[6] = y * az - z * ay; fr[7] = z * ax - x * az; fr[8] = x * ay - y * ax;
    }

    private void warp(float x, float y, float z) {
        if (body != null) {
            float r = (float) Math.sqrt(x * x + z * z), k = 1f + (body[0] - 1f) * Math.min(r, body[2]) / Math.max(r, 1e-4f), near = clamp(z + 0.5f) * (1f - smooth(z / body[5])) * clamp((y - body[6]) * 2f);      // wider near the caster, only further out behind that; moved at the mouth, in its place at the foe
            x *= k; z = z * k + body[4] * near; y = y * body[1] + body[3] * near * clamp(y / 1.2f);
        }
        w[0] = x; w[1] = y; w[2] = z;
        float real = z;
        if (held >= 0f) z = held;
        if (z <= 0f) return;
        if (target > 0f) {
            float room = Math.max(target - rigid, 1.6f);
            w[1] = y + rise * clamp(z / room);
            w[2] = real + (dist - target) * clamp((z - 1f) / (room - 1f));
        } else if (rise != 0f) w[1] = y + rise * z / Math.max(1f, dist);
    }

    private void put(float[] to, int at, float x, float y, float z) { warp(x, y, z); to[at] = w[0]; to[at + 1] = w[1]; to[at + 2] = w[2]; }

    private void quad(int t, boolean light, float[] a, int i, float[] b, int j, float[] c, int k, float[] d, int l, float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, int c0, int c1, int c2, int c3) {
        raw(t, light, a[i], a[i + 1], a[i + 2], b[j], b[j + 1], b[j + 2], c[k], c[k + 1], c[k + 2], d[l], d[l + 1], d[l + 2], u0, v0, u1, v1, u2, v2, u3, v3, c0, c1, c2, c3);
    }

    /** One free face: four corners x, y, z, u, v in {@code q} and their colours. */
    public void face(int t, boolean light, float[] q, int[] c) { raw(t, light, q[0], q[1], q[2], q[5], q[6], q[7], q[10], q[11], q[12], q[15], q[16], q[17], q[3], q[4], q[8], q[9], q[13], q[14], q[18], q[19], c[0], c[1], c[2], c[3]); }

    private void raw(int t, boolean light, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                     float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, int c0, int c1, int c2, int c3) {
        if (count >= MAX_QUADS) return;
        int p = count * 12, q = count * 8, c = count * 4;
        pos[p] = x0; pos[p + 1] = y0; pos[p + 2] = z0; pos[p + 3] = x1; pos[p + 4] = y1; pos[p + 5] = z1; pos[p + 6] = x2; pos[p + 7] = y2; pos[p + 8] = z2; pos[p + 9] = x3; pos[p + 10] = y3; pos[p + 11] = z3;
        uv[q] = u0; uv[q + 1] = v0; uv[q + 2] = u1; uv[q + 3] = v1; uv[q + 4] = u2; uv[q + 5] = v2; uv[q + 6] = u3; uv[q + 7] = v3;
        col[c] = alpha(c0, fade); col[c + 1] = alpha(c1, fade); col[c + 2] = alpha(c2, fade); col[c + 3] = alpha(c3, fade);
        tex[count] = (short) t; add[count++] = light;
    }

    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
}

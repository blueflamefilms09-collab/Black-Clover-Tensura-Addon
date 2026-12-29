package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The signature spells: six forms (Signature.Shape) for every magic of MixParts. Page "magic_form", so spell / 6 is the magic and spell % 6 the form.
 * A magic's look is put together from: its body (the main shape), its matter (what trails, gathers and breaks: fire, liquid, metal ...), its surface (the dressing on body and ground),
 * its motion (how everything moves), its presence (size and weight) and its colour. A second magic ({@link #second}) grows its bodies and surface on the more solid one and gives the second colour.
 */
final class SignatureSpells extends MagicArt {
    /** A copy of MixParts.TABLE for the film; the mod reads MixParts itself. */
    private static final String TABLE = "FLAME tongue sparks rises 5 FF7A1A; EXPLOSION orb cracks bursts 6 FFB020; MAGMA rock cracks crawls 8 FF4E1A; WATER droplet plain sweeps 4 3A9BFF; "
                + "ICE shard frost darts 7 9FE4FF; MERCURY droplet glint whips 6 C8CCDA; MIST puff smoke drifts 2 C2DCE6; WIND crescent plain sweeps 3 8FE8B0; "
                + "STAR star glint falls 4 CFD6FF; STORM puff sparks spirals 5 7AB8FF; EARTH rock moss rises 9 B08A54; PLANT leaf veins crawls 7 6FC44A; "
                + "SAND puff bristle crawls 4 E0C078; LIGHT bolt glint darts 3 FFF2A0; LIGHTNING bolt sparks falls 3 8AF0FF; SWORD blade glint falls 8 E8ECF4; "
                + "DARK orb smoke drifts 6 3A2A5A; SHADOW ribbon plain crawls 2 4A3A78; POISON droplet scales crawls 5 8AC818; SPATIAL ring runes pulses 3 7A6CFF; "
                + "MIRROR crystal glint orbits 6 D8F0FF; GRAVITY orb veins falls 5 6A4A9A; TIME clock petals orbits 6 FFD76A; SEALING ring stitch falls 7 E8B8FF; "
                + "REINFORCEMENT fist veins bursts 9 FF9A5A; BEAST beast bristle darts 8 C47A3A; BONE spike cracks rises 9 E8E0C8; BLOOD ribbon drips whips 5 B0142A; "
                + "CREATION gear glint orbits 7 7AE8D0; COPY ribbon ink orbits 4 9AB0FF; ILLUSION puff glint falls 2 E06AFF; DREAM puff petals rises 2 FFA8E8; "
                + "ANTI_MAGIC blade ink darts 9 5A1A1A; STEEL blade rust bursts 9 A8B4C4; THREAD thread stitch whips 3 FF8AB8; "
                + "TRANSMUTATION crystal runes pulses 7 D0A0FF; ASH puff cracks darts 4 9A9090; COTTON puff stitch orbits 4 FFF0F4; "
                + "RECOMBINATION gear cracks bursts 8 E0A050; PAINTING ribbon runes sweeps 5 FF6A9A; WORLD_TREE vine moss rises 9 4AB060; "
                + "DICE dice glint bursts 5 F0D040; SLASH crescent sparks rises 6 FF5A5A; COMPASS clock scales sweeps 5 6AC8C8; KOTODAMA ring smoke bursts 1 D03030; "
                + "GAME dice runes orbits 4 50E0A0; DEMON_BEAST beast scales rises 8 8A2A3A; BODY fist bristle pulses 8 E0907A; EYE eye veins pulses 1 FF4A9A; "
                + "EYEBALL eye drips orbits 3 C83A6A; CURSE thread veins crawls 3 6A1A6A; CURSE_WARDING ring bristle rises 5 F0E8B0; "
                + "DEMON_FIRE tongue cracks bursts 6 C02060; DEMON_ICE shard veins falls 7 5A78C0; DEMON_LIGHT bolt cracks crawls 4 E0C0FF; "
                + "DEMON_WATER droplet veins spirals 5 2A5A8A; BARRIER wall glint pulses 7 80D8FF; KEY key glint spirals 5 F0C860; CHAIN chain rust whips 8 8A8EA0; "
                + "BUTOH ribbon stitch spirals 3 E8D8D0; BRIAR vine thorns whips 8 3F8F3A; CHERRY_BLOSSOM blossom petals spirals 3 FFB0C8; "
                + "FUNGUS orb moss rises 6 B07AC0; FOOD orb drips darts 5 F0A840; CRYSTAL crystal petals rises 8 A8F0F0; CORUNDUM crystal cracks bursts 9 E04060; "
                + "BRONZE ring rust whips 8 C08048; COPPER thread sparks spirals 6 D87848; IRON rock rust falls 9 8C8C96; BLACK_OIL droplet smoke rises 4 2A2A3A; "
                + "GEL droplet thorns bursts 5 70E0B0; GLASS shard glint bursts 6 B8E8FF; BUBBLE bubble glint drifts 2 A0D8FF; ICE_WEDGE spike frost falls 8 6AC0F0; "
                + "LEGION fist cracks darts 7 B0A890; AIR bubble plain bursts 1 D8F4F8; HAIR thread bristle orbits 5 8A5A3A; MEMORY ring ink drifts 1 A090D0; "
                + "MINERAL crystal smoke sweeps 9 70B8A0; MODIFICATION gear stitch pulses 7 C890B0; MUCUS droplet ink drifts 4 A8D060; MUD rock drips whips 7 7A5A3A; "
                + "NAIL spike rust darts 8 C8B8A8; PERMEATION ribbon smoke drifts 2 9080A8; POISON_PLANT leaf drips falls 7 7A9A20; RED_OCHRE rock ink sweeps 7 C04A28; "
                + "ROCK rock glint bursts 9 8A8478; SANDSTONE wall bristle rises 8 D8B070; SCALE wall scales orbits 8 60A890; SHAKUDO ring glint spirals 8 5A3A50; "
                + "SKIN ribbon scales bursts 5 E0B0A0; SMOKE puff drips bursts 1 6A6A72; SNOW flake frost drifts 3 EEF6FF; SONG note petals orbits 1 90C8F0; "
                + "SOUL_CORPSE skull cracks crawls 6 60A070; SOUL tongue plain drifts 2 B0E0D0; SOUND note plain pulses 2 F0D8A0; SPIKE spike bristle bursts 9 A89888; "
                + "SWITCHING ring moss darts 4 D060C0; TONGUE ribbon veins darts 5 E06070; TREE vine bristle sweeps 9 4A7A2A; STONE wall cracks falls 9 9A9A9A; "
                + "VINE vine veins crawls 6 5AAA50; VORTEX ring plain crawls 3 60D0E0; WING feather glint sweeps 5 F4F0FF";

    private static final String[] FORMS = {"lance", "nova", "wave", "orb", "rain", "spiral"};
    private static final int LANCE = 0, NOVA = 1, WAVE = 2, ORB_FORM = 3, RAIN = 4, SPIRAL = 5;
    /** In the order of MixParts.Body. */
    private static final String[] BODIES = {"tongue", "orb", "rock", "droplet", "shard", "puff", "blade", "crescent", "star", "flake", "leaf", "blossom", "bolt", "ribbon", "ring", "clock",
        "crystal", "fist", "beast", "skull", "spike", "gear", "thread", "vine", "dice", "eye", "wall", "key", "chain", "bubble", "note", "feather"};
    private static final int TONGUE = 0, ORB = 1, DROPLET = 3, CRESCENT = 7, STAR = 8, FLAKE = 9, LEAF = 10, BLOSSOM = 11, RING = 14, CLOCK = 15, BEAST = 18, SKULL = 19, GEAR = 21, EYE = 25, BUBBLE = 29, NOTE = 30, FEATHER = 31;
    /** In the order of MixParts.Surface and of its Motion. */
    private static final String SURFACES = "plain thorns frost cracks veins ink scales sparks rust glint smoke drips runes petals bristle stitch moss",
        MOTIONS = "rises bursts crawls sweeps darts whips drifts falls spirals pulses orbits";
    private static final int RISES = 0, BURSTS = 1, CRAWLS = 2, SWEEPS = 3, DARTS = 4, WHIPS = 5, DRIFTS = 6, FALLS = 7, SPIRALS = 8, PULSES = 9, ORBITS = 10;
    private static final int PLAIN = 0, THORNS = 1, FROST = 2, CRACKS = 3, VEINS = 4, INK = 5, SCALES = 6, SPARKS = 7, RUST = 8, GLINT = 9, SMOKE_S = 10, DRIPS = 11, RUNES = 12, PETALS = 13, BRISTLE = 14, STITCH = 15, MOSS = 16;
    /** The accent each surface brings. */
    private static final int[] ACCENT = {0xF4F8FF, 0xC8E070, 0xE8FAFF, 0xFFA030, 0xE83A6A, 0x3A2458, 0x50E0B0, 0xFFF080, 0xC8642A, 0xFFFFFF, 0x8A8694, 0x58C8FF, 0xC890FF, 0xFF9AC8, 0xC8A070, 0xFFF0D0, 0x6CC040};

    /** The stuff of each magic. */
    private static final int FIRE = 0, WET = 1, CLOUD = 2, STONE = 3, METAL = 4, ICE = 5, LIGHT = 6, DARK = 7, GROW = 8, SILK = 9, MUSIC = 10, SPIRIT = 11;
    private static final String[] STUFF = {
        " FLAME EXPLOSION DEMON_FIRE MAGMA ",
        " WATER MERCURY POISON BLOOD DEMON_WATER BLACK_OIL GEL MUCUS MUD FOOD EYEBALL BUBBLE ",
        " MIST SAND ILLUSION DREAM ASH COTTON SMOKE STORM PERMEATION AIR ",
        " EARTH ROCK STONE SANDSTONE BONE SPIKE RED_OCHRE LEGION BODY REINFORCEMENT ",
        " IRON STEEL SWORD CHAIN KEY BRONZE COPPER CREATION NAIL MODIFICATION RECOMBINATION SHAKUDO TIME COMPASS DICE ",
        " ICE GLASS MIRROR CRYSTAL CORUNDUM MINERAL ICE_WEDGE SNOW DEMON_ICE TRANSMUTATION BARRIER SCALE ",
        " LIGHT LIGHTNING DEMON_LIGHT STAR SPATIAL SEALING SLASH WIND VORTEX CURSE_WARDING WING GAME ",
        " DARK SHADOW GRAVITY ANTI_MAGIC CURSE EYE BEAST DEMON_BEAST ",
        " PLANT WORLD_TREE BRIAR TREE VINE POISON_PLANT CHERRY_BLOSSOM FUNGUS ",
        " THREAD HAIR BUTOH PAINTING COPY MEMORY TONGUE SKIN SWITCHING ",
        " SONG SOUND KOTODAMA ",
        " SOUL SOUL_CORPSE "};

    private static final int COUNT;
    private static final String[] IDS, PAGES;
    private static final int[] BODY_OF, SURF_OF, MOVE_OF, WEIGHT, COLOR, STUFF_OF;
    private static final int MERCURY;
    static {
        String[] rows = TABLE.split("; ");
        COUNT = rows.length;
        IDS = new String[COUNT]; PAGES = new String[COUNT * 6];
        BODY_OF = new int[COUNT]; SURF_OF = new int[COUNT]; MOVE_OF = new int[COUNT]; WEIGHT = new int[COUNT]; COLOR = new int[COUNT]; STUFF_OF = new int[COUNT];
        java.util.List<String> bodies = java.util.Arrays.asList(BODIES), surfaces = java.util.Arrays.asList(SURFACES.split(" ")), motions = java.util.Arrays.asList(MOTIONS.split(" "));
        for (int i = 0; i < COUNT; i++) {
            String[] f = rows[i].trim().split(" ");
            IDS[i] = f[0]; BODY_OF[i] = bodies.indexOf(f[1]); SURF_OF[i] = surfaces.indexOf(f[2]); MOVE_OF[i] = motions.indexOf(f[3]); WEIGHT[i] = Integer.parseInt(f[4]); COLOR[i] = Integer.parseInt(f[5], 16);
            STUFF_OF[i] = -1;
            for (int s = 0; s < STUFF.length; s++) if (STUFF[s].contains(" " + f[0] + " ")) STUFF_OF[i] = s;
            if (STUFF_OF[i] < 0) STUFF_OF[i] = LIGHT;
            for (int k = 0; k < 6; k++) PAGES[i * 6 + k] = f[0].toLowerCase(java.util.Locale.ROOT) + "_" + FORMS[k];
        }
        MERCURY = java.util.Arrays.asList(IDS).indexOf("MERCURY");
    }

    private static final int KIT = NAMES.length - 1, OWN = NAMES.length - 2;
    private static final PaintFigure[] FIG = new PaintFigure[BODIES.length];
    /** The small light layer some bodies have (highlights, foam, eyes, teeth, the hot streaks of a flame), else null. */
    private static final PaintFigure[] LIT = new PaintFigure[BODIES.length];
    private static final int[] COST = new int[BODIES.length];
    /** Thin bodies are drawn a little larger, or they read as lines. */
    private static final float[] GIRTH = {1, 1, 1, 1, 1, 1, 1, 1.05f, 1.05f, 1.1f, 1.05f, 1.05f, 1.25f, 1.15f, 1, 1, 1, 1, 1, 1, 1.05f, 1, 1.2f, 1.2f, 1, 1, 1, 1.1f, 1.2f, 1, 1.35f, 1.2f};
    static {
        for (int i = 0; i < FIG.length; i++) { FIG[i] = new PaintFigure("signature_" + BODIES[i], KIT); COST[i] = FIG[i].faces; }
        for (int i : new int[]{TONGUE, DROPLET, BEAST, SKULL, EYE, BUBBLE}) { LIT[i] = new PaintFigure("signature_" + BODIES[i] + "_lit", KIT); COST[i] += LIT[i].faces; }
    }

    private static final float[] Q = new float[20], G = new float[10];
    private static final int[] C = new int[4];
    /** The path of a trail. */
    private static final float[] PX = new float[40], PY = new float[40], PZ = new float[40], PW = new float[40];
    private static final float[] O = new float[2];

    // ------------------------------------------------------------------ which magic is being drawn
    private static int other = -1;
    /** The second magic of a mixed spell for what is drawn next; null or an unknown name = none. */
    static void second(String magic) { other = -1; if (magic != null) for (int i = 0; i < COUNT; i++) if (IDS[i].equalsIgnoreCase(magic)) other = i; }

    /** The most faces the drawing that runs may have, and whether there is room for {@code n} more: the important things are drawn first, the last extras are left out. */
    private static int cap;
    private static boolean room(MagicMesh m, int n) { return m.quads() + n <= cap; }
    /** What a trail of each stuff costs for one point of its path. */
    private static final int[] TRAIL_COST = {14, 22, 16, 16, 18, 20, 16, 15, 28, 4, 18, 16};
    private static int body, friend, surf, move, stuff, weight, col, deep, pale, acc, id;
    private static float big;
    private static boolean mixed, chrome;

    private static void setup(int a) {
        int b = other, lead = a, follow = -1;
        if (b >= 0 && b != a) {                                                     // MixParts.firstLeads: the more solid one, ties by name
            boolean first = WEIGHT[a] != WEIGHT[b] ? WEIGHT[a] > WEIGHT[b] : IDS[a].compareTo(IDS[b]) < 0;
            lead = first ? a : b; follow = first ? b : a;
        }
        id = lead; mixed = follow >= 0;
        body = BODY_OF[lead]; move = MOVE_OF[lead]; stuff = STUFF_OF[lead]; weight = WEIGHT[lead]; surf = SURF_OF[mixed ? follow : lead];
        friend = mixed ? BODY_OF[follow] : body;
        col = tone(colour(lead)); deep = blend(col, 0xFF0C0814, 0.58f); pale = blend(col, 0xFFFFFFFF, 0.55f);
        acc = mixed ? tone(colour(follow)) : blend(0xFF000000 | ACCENT[surf], col, surf == PLAIN ? 0.72f : surf == DRIPS ? 0.7f : surf == SMOKE_S ? 0.6f : surf == INK ? 0.35f : 0.22f);
        chrome = lead == MERCURY;
        if (chrome) deep = 0xFF1A2030;
        if (stuff == SPIRIT) { deep = blend(col, 0xFF063028, 0.7f); pale = blend(col, 0xFFFFFFFF, 0.2f); col = blend(col, 0xFF108878, 0.4f); }
        if (stuff == LIGHT) { if ((colour(lead) & 0xFFFFFF) == COLOR[lead]) col = richer(col); pale = blend(col, 0xFFFFFFFF, 0.45f); deep = blend(col, 0xFF0C0814, 0.4f); }
        big = 0.82f + 0.045f * weight;
    }

    /** The colour of the table; the palest ones are deepened, or they are lost against a day sky. */
    private static int colour(int i) {
        return switch (IDS[i]) { case "LIGHT" -> 0xFFD628; case "WING" -> 0xAEB8F4; case "SNOW" -> 0x86B8F4; case "SEALING" -> 0xCC80F4; case "MIST" -> 0x6CA8C4; case "DEMON_LIGHT" -> 0xAC7CF0; case "CURSE_WARDING" -> 0xDCBC48; default -> COLOR[i]; };
    }
    /** A pale colour pushed away from grey. */
    private static int richer(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, mean = (r + g + b) / 3;
        r = Math.max(0, Math.min(240, mean + (r - mean) * 2 - 14)); g = Math.max(0, Math.min(240, mean + (g - mean) * 2 - 14)); b = Math.max(0, Math.min(240, mean + (b - mean) * 2 - 14));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    @Override String[] pages() { return PAGES; }

    /** The magic's colour as it is laid over a body: very dark ones are lifted a little, or the pixels of the picture are lost. */
    static int tone(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, high = Math.max(r, Math.max(g, b));
        if (high >= 125) return 0xFF000000 | rgb;
        float k = 125f / Math.max(1, high);
        return 0xFF000000 | (int) (r * k) << 16 | (int) (g * k) << 8 | (int) (b * k);
    }

    // ------------------------------------------------------------------ one body
    /** The loose parts of a body: flames lick, lids blink, jaws snap, hands and tracks turn. {@code t} in ticks. */
    private static void stir(int body, float t) {
        switch (body) {
            case TONGUE -> { for (int i = 1; i < 4; i++) PaintFigure.bend(i, 0.45f * sin(t * 0.7f + i * 2.1f), 0.14f * sin(t * 0.9f + i), 0.14f * cos(t * 1.1f + i)); }
            case ORB -> PaintFigure.bend(1, t * 0.22f, 0, 0);
            case DROPLET -> PaintFigure.bend(1, t * 0.11f, 0, 0);
            case RING -> PaintFigure.bend(1, t * 0.25f, t * 0.13f, 0);
            case CLOCK -> { PaintFigure.bend(1, t * 0.30f, 0, 0); PaintFigure.bend(2, t * 0.05f, 0, 0); }
            case BEAST, SKULL -> PaintFigure.bend(1, 0, 0, -0.22f * (0.5f + 0.5f * sin(t * 0.55f)));
            case EYE -> { float shut = clamp(sin(t * 0.21f) * 3 - 2); PaintFigure.bend(1, 0, 0, -0.62f * shut); PaintFigure.bend(2, 0, 0, 0.62f * shut); }
            default -> { }
        }
    }

    /**
     * Turns the root joint: rolled round its own front, then pitched nose up, then yawed from +x. PaintFigure turns a joint in the order x, y, z, so a plain bend pitches round the world's z and
     * loses the pitch for any heading but +x; this finds the angles that give the right turn.
     */
    private static void aim(float yaw, float pitch, float roll) {
        float ca = cos(yaw), sa = sin(yaw), cb = cos(pitch), sb = sin(pitch), cc = cos(roll), sc = sin(roll), low = clamp((sa * cb + 1) / 2) * 2 - 1;
        if (Math.abs(low) > 0.9999f) PaintFigure.bend(0, (float) Math.atan2(cb * sc, cb * cc), (float) Math.asin(low), 0);
        else PaintFigure.bend(0, (float) Math.atan2(sa * sb * cc + ca * sc, ca * cc - sa * sb * sc), (float) Math.asin(low), (float) Math.atan2(sb, ca * cb));
    }

    /** One body: middle at x, y, z, {@code s} blocks long, its front looking {@code yaw} from +x, pitched up and rolled. Small ones go without their light layer. */
    private static void figure(MagicMesh m, int b, float x, float y, float z, float s, float yaw, float pitch, float roll, float t, int tint, boolean shine) {
        if (s < 0.05f || !room(m, FIG[b].faces)) return;
        if (b == STAR || b == FLAKE || b == BLOSSOM || b == RING || b == CLOCK || b == GEAR || b == NOTE) yaw += 0.6f * sin(t * 0.35f);   // flat ones are never held edge on
        if (b == GEAR || b == FLAKE) roll += t * 0.12f;
        float ex0 = m.eye(0) - x, ey0 = m.eye(1) - y, ez0 = m.eye(2) - z, gap = (float) Math.sqrt(ex0 * ex0 + ey0 * ey0 + ez0 * ez0);
        s *= GIRTH[b] * Math.max(0.12f, clamp((gap - 0.6f * s) / (1.7f * s)));
        PaintFigure.rest(); stir(b, t); aim(yaw, pitch, roll + (b == LEAF ? 0.9f : b == FEATHER ? 0.6f : b == CRESCENT ? 0.4f : 0));
        FIG[b].draw(m, x, y, z, s / 16f, 0, 0, -99, 99, 0.1f, tint);
        if (!shine || LIT[b] == null || !room(m, LIT[b].faces)) return;
        if (b == BUBBLE) {                                                       // its outline and shine are turned to the eye
            float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z;
            PaintFigure.rest(); aim((float) Math.atan2(-ez, ex), (float) Math.atan2(ey, Math.sqrt(ex * ex + ez * ez)), 0);
        }
        LIT[b].draw(m, x, y, z, s / 16f, 0, 0, -99, 99, 0.1f, blend(tint, b == TONGUE ? 0xFFFFE070 : 0xFFFFFFFF, b == TONGUE ? 0.42f : b == EYE ? 0.80f : 0.72f));
    }
    /** As many copies of a body as fit into {@code faces}, {@code most} at the most and three at the least; fewer far away. */
    private static int fit(MagicMesh m, int b, int faces, int most) { return m.some(Math.max(3, Math.min(most, faces / Math.max(1, FIG[b].faces))), 3); }

    // ------------------------------------------------------------------ motion
    /** How far a flying thing is off its straight line at the fraction {@code s} of the way: up into O[0], sideways into O[1]. It ends on the line. */
    private static void sway(float s, float t, float reach) {
        float in = clamp(s * 5), out = clamp((1 - s) * 3.5f), env = in * out, up = 0, side = 0;
        switch (move) {
            case RISES -> up = -1.35f * (1 - s) * (1 - s) * clamp(s * 9) + 0.5f * sin(PI * s);
            case BURSTS -> { up = 0.45f * env * (Math.abs(sin(s * 3 * PI)) - 0.5f); }
            case CRAWLS -> { up = (-1.05f + 0.75f * Math.abs(sin(s * reach * 0.75f))) * env; side = 0.25f * sin(s * reach) * env; }
            case SWEEPS -> { side = 2.7f * sin(PI * s); up = 0.5f * sin(PI * s); }
            case DARTS -> { float k = frac(s * 3.2f + 0.25f), j = 1 - 4 * Math.abs(k - 0.5f); side = 1.1f * j * env; up = 0.45f * (frac(s * 6.4f) < 0.5f ? 1 : -1) * env; }
            case WHIPS -> { float a = s * 11 - t * 1.5f; side = 1.5f * sin(a) * env; up = 0.5f * cos(a) * env; }
            case DRIFTS -> { up = (0.55f * sin(s * 5 + t * 0.35f) + 0.25f) * env; side = 0.65f * sin(s * 4 - t * 0.28f + 1) * env; }
            case FALLS -> up = 3.1f * sin(PI * (float) Math.pow(s, 0.8f));
            case SPIRALS -> { float a = s * reach * 0.85f - t * 0.9f; side = 1.0f * sin(a) * env; up = 1.0f * cos(a) * env; }
            default -> { }
        }
        O[0] = up; O[1] = side;
    }
    /** Extra width along a trail: PULSES beats. */
    private static float beat(float s, float t) { return move == PULSES ? 0.65f + 0.85f * Math.abs(sin(s * 13 - t * 1.1f)) : 1; }

    // ------------------------------------------------------------------ the dressing
    /** One picture of the surface sheet as a flat cut-out: middle, half side across, half side up. */
    private static void tile(MagicMesh m, int k, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int color) {
        if (!room(m, 1)) return;
        int u = k % 8, v = k / 8;
        for (int j = 0; j < 4; j++) {
            float a = j == 1 || j == 2 ? 1 : -1, b = j > 1 ? 1 : -1;
            Q[j * 5] = x + ux * a + vx * b; Q[j * 5 + 1] = y + uy * a + vy * b; Q[j * 5 + 2] = z + uz * a + vz * b; Q[j * 5 + 3] = (u + 0.5f + 0.5f * a) / 8f; Q[j * 5 + 4] = (v + 0.5f - 0.5f * b) / 8f; C[j] = color;
        }
        m.face(OWN, false, Q, C);
    }
    /** A picture that faces you, turned by {@code a}. */
    private static void card(MagicMesh m, float x, float y, float z, float half, float a, int color) {
        if (half < 0.03f) return;
        m.facing(x, y, z, G); float c = cos(a) * half, s = sin(a) * half;
        float ux = G[3] * c + G[6] * s, uy = G[4] * c + G[7] * s, uz = G[5] * c + G[8] * s, vx = G[6] * c - G[3] * s, vy = G[7] * c - G[4] * s, vz = G[8] * c - G[5] * s;
        tile(m, surf, x - G[0] * 0.05f, y - G[1] * 0.05f, z - G[2] * 0.05f, ux * 1.3f, uy * 1.3f, uz * 1.3f, vx * 1.3f, vy * 1.3f, vz * 1.3f, deep);
        tile(m, surf, x, y, z, ux, uy, uz, vx, vy, vz, color);
    }
    /** A picture lying on the ground. */
    private static void mat(MagicMesh m, float x, float y, float z, float half, float a, int color) {
        if (half < 0.03f) return;
        if (surf == GLINT) half *= 0.65f;
        float c = cos(a) * half, s = sin(a) * half;
        tile(m, surf, x, y - 0.012f, z, c * 1.3f, 0, s * 1.3f, -s * 1.3f, 0, c * 1.3f, deep);
        tile(m, surf, x, y, z, c, 0, s, -s, 0, c, blend(color, deep, 0.25f));
    }
    /** The dressing round a body: pictures of the surface that circle close to it. */
    private static void wrap(MagicMesh m, float x, float y, float z, float s, float t, int n) {
        if (surf == PLAIN && !mixed) n = n / 2;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.27f, b = sin(i * 2.4f + t * 0.11f) * 0.8f, r = s * 0.52f;
            card(m, x + cos(a) * r * cos(b) * 0.8f, y + sin(b) * r, z + sin(a) * r * cos(b), Math.min(0.42f, s * (surf == PLAIN ? 0.10f : 0.17f)), surf == DRIPS ? 0 : sin(i * 1.7f) * 0.8f + t * 0.05f, i % 2 == 0 ? acc : blend(acc, 0xFFFFFFFF, 0.3f));
        }
    }
    /** One solid piece of the surface standing at a place, {@code h} high. */
    private static void sprout(MagicMesh m, float x, float y, float z, float h, float t, int seed) {
        if (h < 0.06f || !room(m, 70)) return;
        float lx = (rnd(seed, 3) - 0.5f) * 0.5f, lz = (rnd(seed, 4) - 0.5f) * 0.5f;
        int dk = blend(acc, 0xFF0C0814, 0.5f);
        switch (surf) {
            case THORNS, BRISTLE -> { thorn(m, x, y, z, lx * h, h * 1.3f, lz * h, h * 0.14f, dk, acc); thorn(m, x + 0.15f * h, y, z, lx * h + 0.5f * h, h * 0.8f, lz * h, h * 0.1f, dk, acc); thorn(m, x - 0.1f * h, y, z + 0.1f * h, -0.45f * h, h * 0.7f, lz * h - 0.2f * h, h * 0.1f, dk, acc); }
            case FROST -> { FlowSolids.crystal(m, x, y, z, lx * h, h * 1.3f, lz * h, h * 0.2f, seed, 0xFF5890D0, 0xFFE8FAFF, 1); thorn(m, x, y, z, 0.6f * h, h * 0.6f, lz * h, h * 0.12f, 0xFF78B0E0, 0xFFF0FFFF); }
            case CRACKS -> { FlowSolids.rock(m, x, y + 0.25f * h, z, 0.34f * h, seed + t * 0.06f, deep, blend(col, 0xFF706058, 0.5f)); card(m, x, y + 0.55f * h, z, 0.45f * h, seed, acc); }
            case SMOKE_S -> FlowSoft.puff(m, x, y + 0.35f * h + 0.3f * frac(t * 0.05f + seed * 0.3f), z, 0.45f * h, 0xFF2A2630, acc, 0.9f, seed, t);
            case SPARKS -> { card(m, x, y + 0.6f * h, z, 0.5f * h, t * 0.4f + seed, acc); m.streak(SPARK, true, x, y + 0.2f * h, z, lx * 1.5f * h, h, lz * 1.5f * h, 0.07f * h, alpha(acc, 0.3f), 0xFFFFFFFF); }
            case RUST -> { FlowSolids.box(m, x, y + 0.3f * h, z, 0.22f * h, 0.1f * h, 0, -0.08f * h, 0.2f * h, 0.06f * h, 0, -0.05f * h, 0.2f * h, deep, acc, 1); card(m, x, y + 0.8f * h, z, 0.4f * h, seed, acc); }
            case MOSS -> { FlowSoft.heap(m, x, y + 0.12f * h, z, 0.45f * h, 0.6f, 0xFF1E4014, acc, seed); card(m, x, y + 0.5f * h, z, 0.45f * h, 0, acc); }
            case DRIPS -> { FlowWet.dye(dk, acc, 0xFFFFFFFF); FlowWet.glob(m, x, y + (1 - frac(t * 0.07f + seed * 0.37f)) * h, z, 0, -1, 0, 0.14f * h, 1.1f, t, seed, 6, 1); mat(m, x, y + 0.02f, z, 0.5f * h, seed, acc); }
            default -> card(m, x, y + 0.6f * h, z, 0.55f * h, surf == PETALS ? t * 0.2f + seed : surf == GLINT ? 0.2f * sin(t * 0.3f + seed) : 0.12f * sin(seed + t * 0.1f), acc);
        }
    }
    /** What the surface leaves on the ground: a field of pictures out to {@code R} with solid pieces at its rim. */
    private static void ground(MagicMesh m, float x, float y, float z, float R, float t, float show, int bits, int salt) {
        if (show <= 0.03f || R < 0.2f) return;
        for (int i = 0, n = m.some(bits, bits / 2); i < n; i++) {
            float a = i * TAU / n + salt, d = R * (i % 2 == 0 ? 0.96f : 0.55f) * (0.9f + 0.2f * rnd(i, salt));
            float px = x + cos(a) * d, pz = z + sin(a) * d;
            mat(m, px, y + 0.03f + 0.004f * (i % 7), pz, Math.min(1.0f, R * 0.22f) * show, a + rnd(i, salt + 2) * 2, i % 3 == 0 ? acc : i % 3 == 1 ? col : deep);
            if (i % 2 == 0) sprout(m, px, y, pz, (0.35f + 0.11f * R) * show * (0.7f + 0.6f * rnd(i, salt + 1)), t, i + salt);
        }
    }

    // ------------------------------------------------------------------ the matter
    private static void copy(int n, float k) { for (int i = 0; i < n; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = PW[i] * k; } }

    /** A trail of the magic's stuff along the first {@code n} points of the path; PW the half widths, the head is the last point. */
    private static void trail(MagicMesh m, int n, float t, float left) {
        if (left < 0.04f || n < 3) return;
        if (!room(m, n * (chrome ? 34 : TRAIL_COST[stuff]))) {                                         // no room for the whole of it: a plain band keeps the path
            if (chrome && room(m, n * 6)) { copy(n, left * 1.3f); FlowSolids.metal(m, n, 5, 1); return; }    // metal stays solid: a thinner-walled rod
            if (!room(m, n)) return;
            for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], PW[i], alpha(col, left));
            m.ribbon(FLAME, false, n * 0.2f, -t * 0.1f);
            return;
        }
        switch (stuff) {
            case FIRE -> {
                for (int i = 0; i < n; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = PW[i] * 1.7f; FlowSoft.A[i] = 0.45f + 0.55f * i / n; }
                FlowSoft.tube(m, n, blend(col, 0xFF701408, 0.45f), blend(col, 0xFFFFE890, 0.55f), left);
                for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], PW[i] * 2.1f, alpha(col, left * 0.85f * i / n + 0.15f));
                m.ribbon(FLAME, true, n * 0.16f, -t * 0.09f);
                for (int i = 1; i < n; i += 2) { float w = PW[i] * 2.1f * left; m.streak(FLAME, true, PX[i], PY[i], PZ[i], -w * 1.2f, w * (2.6f + sin(t * 0.8f + i)), w * 0.4f * sin(i * 2.3f + t * 0.5f), w, alpha(col, left), alpha(pale, 0)); }
                for (int i = 2; i < n - 1; i += 3) FlowSoft.heap(m, PX[i] + (rnd(i, 5) - 0.5f) * PW[i] * 3, PY[i] + (rnd(i, 6) - 0.3f) * PW[i] * 3, PZ[i] + (rnd(i, 7) - 0.5f) * PW[i] * 3, PW[i] * 0.9f * left, 1, col, 0xFFFFD850, i);
            }
            case WET -> {
                if (chrome) {                                                            // liquid metal: a mirror body and drops of it
                    copy(n, left * 0.9f); FlowSolids.metal(m, n, 8, 1);
                    for (int i = 0; i < n; i++) m.point(PX[i], PY[i] + PW[i] * 0.95f * left, PZ[i], PW[i] * 0.22f, alpha(0xFFFFFFFF, left));      // the sky on its back
                    m.ribbon(FLAME, false, n * 0.25f, -t * 0.1f);
                    for (int i = 1; i < n; i += 2) { float a = i * 2.1f + t * 0.5f, r = PW[i] * 2.4f; FlowSolids.drop(m, PX[i], PY[i] + sin(a) * r, PZ[i] + cos(a) * r, 0.5f, 0.1f * cos(a), 0, PW[i] * 1.0f * left, 1); }
                    return;
                }
                FlowWet.dye(deep, col, 0xFFFFFFFF); copy(n, left * 1.15f); FlowWet.rope(m, n, 7, 1);
                for (int i = 1; i < n; i += 2) { float a = i * 2.1f + t * 0.5f, r = PW[i] * 2.3f; FlowWet.glob(m, PX[i], PY[i] + sin(a) * r, PZ[i] + cos(a) * r, -1, 0.3f * cos(a), 0, PW[i] * 0.75f * left, 1.0f, t, i, 6, 1); }
                for (int i = 0; i < n; i++) m.point(PX[i], PY[i] + PW[i] * 1.2f * left, PZ[i], PW[i] * 0.28f, alpha(0xFFFFFFFF, left * 0.9f));      // the foam on its back
                m.ribbon(FLAME, false, n * 0.3f, -t * 0.1f);
            }
            case CLOUD -> {
                for (int i = 0; i < n; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = PW[i] * 1.9f; FlowSoft.A[i] = 0.5f + 0.5f * i / n; }
                FlowSoft.tube(m, n, blend(col, 0xFF2A2630, 0.4f), pale, left);
                for (int i = 1; i < n; i += 2) FlowSoft.heap(m, PX[i] + (rnd(i, 5) - 0.5f) * PW[i] * 2, PY[i] + (rnd(i, 6) - 0.5f) * PW[i] * 2, PZ[i] + (rnd(i, 7) - 0.5f) * PW[i] * 2, PW[i] * 1.25f * left, 0.8f, blend(col, 0xFF3A3644, 0.35f), pale, i);
            }
            case STONE -> {
                copy(n, 0.6f * left); FlowSolids.rimmed(m, n, 5, blend(col, 0xFF302820, 0.3f), deep, 1);
                for (int i = 0; i < n; i += 2) FlowSolids.rock(m, PX[i] + (rnd(i, 5) - 0.5f) * PW[i] * 3.5f, PY[i] + (rnd(i, 6) - 0.5f) * PW[i] * 3.5f, PZ[i] + (rnd(i, 7) - 0.5f) * PW[i] * 3.5f, PW[i] * 1.5f * left, i + t * 0.3f, deep, blend(col, 0xFFD0C0A8, 0.25f));
            }
            case METAL -> {
                copy(n, 1); FlowSolids.chain(m, n, 2.6f * big * left, n >= 24 ? 34 : 18, blend(col, 0xFF101018, 0.6f), blend(col, 0xFFFFFFFF, 0.25f), 0xFFFFFFFF, frac(t * 0.09f), 0, 1);
                for (int i = 1; i < n; i += 2) {
                    float a = i * 1.9f + t * 0.35f, r = PW[i] * 2.2f, s = PW[i] * 0.9f * left, c = cos(a * 1.3f) * s, d = sin(a * 1.3f) * s, x = PX[i], y = PY[i] + sin(a) * r, z = PZ[i] + cos(a) * r;
                    ingot(m, x, y, z, s, a * 1.3f);
                    if (i % 4 == 1) m.sprite(SPARK, true, x, y + s, z, s * 2.2f, a, alpha(0xFFFFFFFF, left));
                }
            }
            case ICE -> {
                copy(n, 0.55f * left); FlowSolids.rimmed(m, n, 6, 0xFFF0FCFF, col, 1);
                for (int i = 1; i < n; i += 2) { float a = i * 2.4f + t * 0.2f, r = PW[i] * 2.6f; FlowSolids.crystal(m, PX[i], PY[i] + sin(a) * r * 0.4f, PZ[i] + cos(a) * r * 0.4f, -PW[i] * 3.4f, sin(a) * r, cos(a) * r, PW[i] * 0.7f * left, i, deep, pale, 1); }
            }
            case LIGHT -> {
                copy(n, 0.5f * left); FlowSolids.rimmed(m, n, 6, pale, blend(col, deep, 0.4f), 1);
                for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], PW[i] * 1.9f, alpha(col, left * 0.75f));
                m.ribbon(RIBBON, true, n * 0.2f, -t * 0.15f);
                int seed = (int) (t * 0.8f);
                for (int i = 0; i + 4 < n; i += 3) FlowSolids.arc(m, PX[i], PY[i], PZ[i], PX[i + 4], PY[i + 4], PZ[i + 4], 7, PW[i + 2] * 5, PW[i + 2] * 0.32f, seed + i, 1, left, deep, col, 0xFFFFFFFF);
            }
            case DARK -> {
                copy(n, 1.1f * left); FlowSolids.rimmed(m, n, 7, 0xFF0A0612, col, 1);
                for (int i = 1; i < n; i += 2) {
                    float a = i * 2.4f - t * 0.4f, s = PW[i] * left;
                    thorn(m, PX[i], PY[i], PZ[i], -s * 2.6f, sin(a) * s * 3.4f, cos(a) * s * 3.4f, s * 0.55f, 0xFF0A0612, col);
                    if (i % 4 == 1) FlowSoft.puff(m, PX[i], PY[i], PZ[i], s * 2.6f, 0xFF0A0612, deep, 0.85f, i, t);
                }
            }
            case GROW -> {
                copy(n, 0.75f * left); stem(m, n, 6, blend(col, 0xFF241008, 0.65f), col, acc, 0, t);
                for (int i = 1; i < n; i += 2) {
                    float a = i * 2.4f, s = PW[i] * left, y = PY[i] + sin(a) * s, z = PZ[i] + cos(a) * s;
                    thorn(m, PX[i], y, z, -s * 0.8f, sin(a) * s * 1.8f, cos(a) * s * 1.8f, s * 0.35f, blend(col, 0xFF241008, 0.6f), pale);
                    if (i % 4 == 3) figure(m, body == BLOSSOM ? BLOSSOM : LEAF, PX[i], y - sin(a) * s * 3, z - cos(a) * s * 3, s * 3.4f, a, 0.5f, 0, t, i % 8 == 3 ? acc : col, false);
                }
            }
            case SILK -> {
                for (int k = 0; k < 2; k++) {
                    for (int i = 0; i < n; i++) {
                        float a = i * 0.55f - t * 0.35f + k * PI / 2, r = PW[i] * 1.5f, w = PW[i] * 1.7f * left, oy = sin(i * 0.5f - t * 0.4f + k * PI) * r, oz = cos(i * 0.5f - t * 0.4f + k * PI) * r;
                        int c = blend(k == 0 ? deep : blend(acc, 0xFF0C0814, 0.45f), k == 0 ? col : acc, Math.abs(cos(a)) * 1.2f);
                        m.node(PX[i], PY[i] + oy + sin(a) * w, PZ[i] + oz + cos(a) * w, 0.4f, 0.4f, c); m.node(PX[i], PY[i] + oy - sin(a) * w, PZ[i] + oz - cos(a) * w, 0.4f, 0.4f, blend(c, 0xFFFFFFFF, 0.35f));
                    }
                    m.net(MOON, false, 2);
                }
            }
            case MUSIC -> {                                                             // a stave of five lines that waves
                for (int k = -2; k <= 2; k++) {
                    for (int i = 0; i < n; i++) m.point(PX[i], PY[i] + k * PW[i] * 1.25f + sin(i * 0.6f - t * 0.6f) * PW[i] * 0.8f, PZ[i], 0.03f + PW[i] * 0.17f * left, alpha(k % 2 == 0 ? col : deep, left));
                    m.ribbon(MOON, false, 1, 0);
                }
                for (int i = 2; i < n; i += 3) {
                    float y = PY[i] + ((i / 3) % 5 - 2) * PW[i] * 1.25f + sin(i * 0.6f - t * 0.6f) * PW[i] * 0.8f, s = PW[i] * 1.6f * left;
                    FlowSolids.box(m, PX[i], y, PZ[i], s, s * 0.35f, 0, -s * 0.2f, s * 0.6f, 0, 0, 0, s * 0.6f, deep, col, 1);
                    FlowSolids.box(m, PX[i] + s * 0.85f, y + s * 1.7f, PZ[i], s * 0.15f, 0, 0, 0, s * 1.5f, 0, 0, 0, s * 0.15f, deep, pale, 1);
                }
            }
            default -> {                                                                 // SPIRIT: pale wisps
                for (int i = 0; i < n; i++) { X[i] = PX[i]; Y[i] = PY[i] + sin(i * 0.8f - t * 0.5f) * PW[i] * 1.4f; Z[i] = PZ[i] + cos(i * 0.6f - t * 0.4f) * PW[i] * 1.4f; W[i] = PW[i] * 1.6f; FlowSoft.A[i] = (float) i / n; }
                FlowSoft.tube(m, n, blend(col, 0xFF183830, 0.45f), pale, left);
                copy(n, 0.4f * left); FlowSolids.rimmed(m, n, 5, 0xFFFFFFFF, col, 0.9f);
                for (int i = 2; i < n; i += 4) { float a = i * 2.4f + t * 0.3f, r = PW[i] * 3; wisp(m, PX[i], PY[i] + sin(a) * r, PZ[i] + cos(a) * r, PW[i] * 1.6f * left, t, i); }
            }
        }
    }

    /** An ingot: a flat bar with a smaller bright one on it, turned by {@code a}. */
    private static void ingot(MagicMesh m, float x, float y, float z, float s, float a) {
        if (s < 0.02f || !room(m, 12)) return;
        float c = cos(a), q = sin(a);
        FlowSolids.box(m, x, y, z, c * s * 1.7f, q * s * 1.7f, 0, -q * s * 0.45f, c * s * 0.45f, 0, 0, 0, s * 0.85f, deep, blend(col, 0xFFFFFFFF, 0.15f), 1);
        FlowSolids.box(m, x - q * s * 0.6f, y + c * s * 0.6f, z, c * s * 1.35f, q * s * 1.35f, 0, -q * s * 0.2f, c * s * 0.2f, 0, 0, 0, s * 0.6f, col, 0xFFFFFFFF, 1);
    }
    /** A small spirit: a lit head with two hollow eyes turned to you and a tail of light under it. */
    private static void wisp(MagicMesh m, float x, float y, float z, float r, float t, int seed) {
        if (r < 0.04f || !room(m, 40)) return;
        FlowSoft.heap(m, x, y, z, r, 1.15f, blend(col, 0xFF0C5048, 0.55f), blend(col, 0xFFFFFFFF, 0.6f), seed);
        m.streak(FLAME, true, x, y - r * 0.6f, z, sin(t * 0.6f + seed) * r, -r * 3.4f, cos(t * 0.5f + seed) * r, r * 0.95f, alpha(col, 1), alpha(col, 0));
        m.facing(x, y, z, G);
        for (int k = -1; k <= 1; k += 2) {
            float px = x + G[0] * r * 1.1f + G[3] * k * r * 0.35f, py = y + G[1] * r * 1.1f + r * 0.15f, pz = z + G[2] * r * 1.1f + G[5] * k * r * 0.35f;
            m.node(px - G[3] * r * 0.17f, py - r * 0.25f, pz - G[5] * r * 0.17f, 0.4f, 0.4f, 0xFF06201C); m.node(px + G[3] * r * 0.17f, py - r * 0.25f, pz + G[5] * r * 0.17f, 0.4f, 0.4f, 0xFF06201C);
            m.node(px - G[3] * r * 0.17f, py + r * 0.25f, pz - G[5] * r * 0.17f, 0.4f, 0.4f, 0xFF06201C); m.node(px + G[3] * r * 0.17f, py + r * 0.25f, pz + G[5] * r * 0.17f, 0.4f, 0.4f, 0xFF06201C);
            m.net(MOON, false, 2);
        }
    }
    /** A note of three blocks: head, stem and flag, facing along x. */
    private static void note(MagicMesh m, float x, float y, float z, float s, int c) {
        FlowSolids.box(m, x, y, z, s * 0.3f, 0, 0, 0, s * 0.2f, s * 0.06f, 0, -s * 0.06f, s * 0.3f, deep, c, 1);
        FlowSolids.box(m, x, y + s * 0.55f, z + s * 0.24f, s * 0.07f, 0, 0, 0, s * 0.55f, 0, 0, 0, s * 0.06f, deep, c, 1);
        FlowSolids.box(m, x, y + s * 0.92f, z + s * 0.48f, s * 0.07f, 0, 0, 0, s * 0.1f, -s * 0.08f, 0, s * 0.11f, s * 0.22f, deep, pale, 1);
    }
    /** Whether this magic has a growth of its own to put up. */
    private static boolean flora() { return switch (IDS[id]) { case "PLANT", "VINE", "TREE", "WORLD_TREE", "FUNGUS" -> true; default -> false; }; }
    /** An upright block. */
    private static void block(MagicMesh m, float x, float y, float z, float w, float h, float turn, int dark, int light) {
        float c = cos(turn) * w, s = sin(turn) * w;
        FlowSolids.box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, 1);
    }
    /** What a plant magic puts up at a place, about {@code h} high: flowers, curling tendrils, a tree, a glowing root or a mushroom. */
    private static void growth(MagicMesh m, float x, float y, float z, float h, float t, int seed) {
        float gx = m.eye(0) - x, gz = m.eye(2) - z;
        h *= clamp(((float) Math.sqrt(gx * gx + gz * gz) - 1.2f) / 2.6f);          // none stands up in your eyes
        if (h < 0.2f || !room(m, 75)) return;
        float turn = seed * 1.7f, lx = sin(seed * 2.3f) * 0.12f * h, lz = cos(seed * 3.1f) * 0.12f * h;
        switch (IDS[id]) {
            case "PLANT" -> {                                                    // a big flower: five petals round a gold heart
                int petal = seed % 3 == 0 ? 0xFFFF5090 : seed % 3 == 1 ? 0xFFFFFFFF : 0xFFFF4830;
                float tx = x + lx, ty = y + h, tz = z + lz;
                thorn(m, x, y, z, lx, h, lz, h * 0.08f, 0xFF1C4A10, 0xFF58B030);
                for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + turn, c = cos(a), s = sin(a); FlowSolids.box(m, tx + c * h * 0.2f, ty + h * 0.05f, tz + s * h * 0.2f, c * h * 0.17f, h * 0.07f, s * h * 0.17f, 0, h * 0.035f, 0, -s * h * 0.11f, 0, c * h * 0.11f, blend(petal, 0xFF601030, 0.45f), petal, 1); }
                block(m, tx, ty + h * 0.08f, tz, h * 0.09f, h * 0.08f, turn, 0xFFB07000, 0xFFFFE040);
                thorn(m, x + lx * 0.4f, y + h * 0.4f, z + lz * 0.4f, cos(turn) * h * 0.35f, h * 0.15f, sin(turn) * h * 0.35f, h * 0.09f, 0xFF246018, 0xFF80D850);
            }
            case "VINE" -> {                                                     // a tendril that climbs and curls in on itself
                float ux = cos(turn), uz = sin(turn);
                for (int k = 0; k < 14; k++) {
                    float f = k / 13f, up = clamp(f * 2), curl = clamp((f - 0.5f) * 2), a = curl * 8, r = h * 0.3f * (1 - 0.7f * curl);
                    float out = curl > 0 ? h * 0.3f - cos(a) * r : h * 0.08f * sin(up * PI);
                    X[k] = x + ux * out; Y[k] = y + h * up + (curl > 0 ? sin(a) * r : 0); Z[k] = z + uz * out; W[k] = h * 0.085f * (1 - 0.65f * f);
                }
                stem(m, 14, 5, 0xFF12380C, 0xFF5CC038, 0xFFC8FF70, 0, t);
                thorn(m, x, y + h * 0.55f, z, -ux * h * 0.32f, h * 0.18f, -uz * h * 0.32f, h * 0.065f, 0xFF1C5012, 0xFF90E858);
            }
            case "TREE" -> {                                                     // a block tree bursting out of the ground
                block(m, x, y + h * 0.36f, z, h * 0.1f, h * 0.36f, turn, 0xFF2C1808, 0xFF8A5A2C);
                thorn(m, x, y + h * 0.3f, z, cos(turn) * h * 0.35f, h * 0.25f, sin(turn) * h * 0.35f, h * 0.06f, 0xFF2C1808, 0xFF8A5A2C);
                block(m, x, y + h * 0.82f, z, h * 0.3f, h * 0.16f, turn, 0xFF123808, 0xFF4C9A28);
                block(m, x + lx, y + h * 1.06f, z + lz, h * 0.19f, h * 0.12f, turn + 0.5f, 0xFF1E5010, 0xFF70C038);
                block(m, x + cos(turn) * h * 0.35f, y + h * 0.6f, z + sin(turn) * h * 0.35f, h * 0.13f, h * 0.1f, turn, 0xFF123808, 0xFF5CAA30);
            }
            case "WORLD_TREE" -> {                                               // a great root that arches out of the ground with light in it
                float out = x * x + z * z < 0.1f ? turn : (float) Math.atan2(z, x), ux = cos(out), uz = sin(out);      // it runs outward from the caster, never across him
                for (int k = 0; k < 9; k++) { float f = k / 8f, d = (f - 0.5f) * h; X[k] = x + ux * d - uz * sin(f * 6) * h * 0.14f; Y[k] = y + sin(PI * f) * h * 0.66f; Z[k] = z + uz * d + ux * sin(f * 6) * h * 0.14f; W[k] = h * 0.1f * (1 - 0.5f * f); }
                stem(m, 9, 6, 0xFF2A1A0A, 0xFF8C6830, 0xFFF0FF90, 0.6f, t);
                for (int k = 0; k < 8; k++) m.point(X[k], Y[k] + W[k] * 1.1f, Z[k], W[k] * 0.45f, 0xFFE8FF80);
                m.ribbon(RIBBON, true, 2, -t * 0.12f);
                m.sprite(SPARK, true, x, y + h * 0.82f, z, h * 0.14f, t * 0.2f + seed, 0xFFF4FFB0);
            }
            default -> {                                                         // a mushroom: pale stalk, broad spotted cap
                int cap_ = seed % 3 == 0 ? 0xFFD02828 : seed % 3 == 1 ? 0xFFA050D8 : 0xFFB87840;
                float tx = x + lx * 0.5f, ty = y + h * (seed % 2 == 0 ? 0.8f : 0.55f), tz = z + lz * 0.5f, w = h * (seed % 2 == 0 ? 0.42f : 0.32f);
                block(m, x + lx * 0.25f, (y + ty) / 2, z + lz * 0.25f, h * 0.09f, (ty - y) / 2, turn, 0xFF8A7860, 0xFFF4E8CC);
                block(m, tx, ty + w * 0.18f, tz, w, w * 0.2f, turn, blend(cap_, 0xFF200818, 0.55f), cap_);
                block(m, tx, ty + w * 0.52f, tz, w * 0.66f, w * 0.17f, turn, blend(cap_, 0xFF200818, 0.45f), cap_);
                for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + turn; block(m, tx + cos(a) * w * 0.42f, ty + w * 0.68f, tz + sin(a) * w * 0.42f, w * 0.13f, w * 0.06f, turn, 0xFFD8D0C0, 0xFFFFFFFF); }
                block(m, tx + cos(turn) * w, ty + w * 0.18f, tz + sin(turn) * w, w * 0.11f, w * 0.1f, turn, 0xFFD8D0C0, 0xFFFFFFFF);
            }
        }
    }
    /** A tall leap of the stuff at a place, {@code h} high, leaning out along dx, dz. */
    private static void crest(MagicMesh m, float x, float y, float z, float h, float dx, float dz, float t, int seed) {
        if (h < 0.12f || !room(m, 90)) return;
        float tx = x + dx * h * 0.4f, ty = y + h, tz = z + dz * h * 0.4f;
        if (flora()) { growth(m, x, y, z, h, t, seed); return; }
        switch (stuff) {
            case FIRE -> { m.streak(FLAME, true, x, y, z, tx - x, h * 1.25f, tz - z, h * 0.3f, alpha(col, 1), alpha(0xFFFFE070, 0.2f)); tongueOf(m, x, y, z, tx, ty, tz, h * 0.24f, blend(col, 0xFF801808, 0.3f), 0xFFFFD850); }
            case WET -> { FlowWet.dye(deep, col, 0xFFFFFFFF); FlowWet.glob(m, tx, ty, tz, tx - x, h, tz - z, h * 0.17f, 0.8f, t, seed, 8, 1); tongueOf(m, x, y, z, tx, ty, tz, h * 0.2f, deep, blend(col, 0xFFFFFFFF, 0.3f)); m.sprite(SPARK, false, tx, ty + h * 0.2f, tz, h * 0.14f, seed, 0xFFFFFFFF); }
            case CLOUD -> { for (int k = 0; k < 3; k++) { float f = k / 2f; FlowSoft.heap(m, mix(x, tx, f), mix(y + h * 0.15f, ty, f), mix(z, tz, f), h * (0.3f - 0.07f * k), 0.85f, blend(col, 0xFF3A3644, 0.35f), pale, seed + k); } }
            case ICE -> FlowSolids.crystal(m, x, y, z, tx - x, h, tz - z, h * 0.16f, seed, deep, pale, 1);
            case GROW -> { for (int k = 0; k < 5; k++) { float f = k / 4f; X[k] = mix(x, tx, f) + 0.14f * h * sin(f * 5 + seed); Y[k] = mix(y, ty, f); Z[k] = mix(z, tz, f) + 0.14f * h * cos(f * 4 + seed); W[k] = h * 0.09f * (1 - 0.6f * f); } stem(m, 5, 5, blend(col, 0xFF241008, 0.65f), col, acc, 0, t); figure(m, body == BLOSSOM ? BLOSSOM : LEAF, tx, ty, tz, h * 0.42f, seed, 0.6f, 0, t, seed % 2 == 0 ? acc : col, false); }
            case MUSIC -> { thorn(m, x, y, z, tx - x, h, tz - z, h * 0.05f, deep, col); note(m, tx, ty - h * 0.2f, tz, h * 0.55f, seed % 2 == 0 ? col : acc); }
            case SILK, SPIRIT -> tongueOf(m, x, y, z, tx, ty, tz, h * 0.18f, stuff == SPIRIT ? blend(col, 0xFF183830, 0.4f) : deep, stuff == SPIRIT ? 0xFFFFFFFF : acc);
            case LIGHT -> { thorn(m, x, y, z, tx - x, h * 1.15f, tz - z, h * 0.13f, deep, pale); m.streak(RIBBON, true, x, y, z, (tx - x) * 1.3f, h * 1.5f, (tz - z) * 1.3f, h * 0.09f, alpha(col, 0.9f), alpha(col, 0)); }
            default -> thorn(m, x, y, z, tx - x, h, tz - z, h * 0.17f, stuff == DARK ? 0xFF0A0412 : deep, stuff == METAL ? blend(col, 0xFFFFFFFF, 0.45f) : stuff == DARK ? col : blend(col, 0xFFE0D0B8, 0.3f));
        }
    }
    /** A flat flickering leaf of the stuff from a foot to a tip, bellied in the middle; turned to you. */
    private static void tongueOf(MagicMesh m, float x, float y, float z, float tx, float ty, float tz, float half, int dark, int light) {
        m.facing(x, y, z, G);
        for (int k = 0; k <= 5; k++) {
            float f = k / 5f, w = half * (float) Math.sin(PI * (0.12f + 0.86f * f)) * (1.15f - f * 0.5f), bend = half * 0.55f * sin(f * 4.5f + x * 3 + z * 2) * sin(PI * f);
            float px = mix(x, tx, f) + G[3] * bend, py = mix(y, ty, f), pz = mix(z, tz, f) + G[5] * bend;
            int c = blend(dark, light, f * 1.1f);
            m.node(px - G[3] * w, py, pz - G[5] * w, 0.4f, 0.4f, c); m.node(px, py, pz, 0.4f, 0.4f, blend(c, 0xFFFFFFFF, 0.3f)); m.node(px + G[3] * w, py, pz + G[5] * w, 0.4f, 0.4f, c);
        }
        m.net(MOON, false, 3);
    }

    /** A heap of the stuff that gathers or sits somewhere, radius {@code r}. */
    private static void clump(MagicMesh m, float x, float y, float z, float r, float t, int seed) {
        if (r < 0.05f || !room(m, 130)) return;
        switch (stuff) {
            case FIRE -> { FlowSoft.lump(m, x, y, z, r, 0.55f + 0.2f * sin(t * 0.6f + seed), col, seed, t); m.light(x, y, z, r * 2.6f, col, 0.7f); }
            case WET -> { FlowWet.dye(deep, col, 0xFFFFFFFF); FlowWet.glob(m, x, y, z, 0, 1, 0, r * 0.95f, 0.4f, t, seed, 10, 1); }
            case CLOUD -> FlowSoft.heap(m, x, y, z, r * 1.15f, 0.85f, blend(col, 0xFF3A3644, 0.35f), pale, seed);
            case STONE, METAL -> FlowSolids.rock(m, x, y, z, r, seed + t * 0.15f, deep, stuff == METAL ? pale : blend(col, 0xFFD0C0A8, 0.25f));
            case ICE -> { for (int k = 0; k < 4; k++) { float a = k * PI / 2 + seed + t * 0.1f; FlowSolids.crystal(m, x, y, z, cos(a) * r * 1.3f, (k % 2 == 0 ? 0.8f : -0.8f) * r, sin(a) * r * 1.3f, r * 0.42f, a, deep, pale, 1); } }
            case DARK -> { m.orb(MOON, false, x, y, z, r * 0.8f, 0, 0xFF0C0616, EVEN, 10); m.halo(x, y, z, r, r * 1.9f, alpha(col, 0.8f)); }
            default -> m.light(x, y, z, r * 2.2f, col, 1);
        }
    }

    /**
     * The stuff breaking at a place: {@code R} how far it reaches, {@code e} 0..1. {@code floor}: the ground under it, so nothing sinks and the ring lies on it.
     * The pieces spread up and sideways (the y-z plane), which is what a caster behind sees.
     */
    private static void impact(MagicMesh m, float x, float y, float z, float floor, float R, float e, float t) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e * 1.5f), left = 1 - smooth((e - 0.55f) / 0.45f), fall = e * e * R * 0.35f;
        if (e < 0.45f) m.light(x, y, z, R * (0.7f + 1.4f * e), col, 1 - e / 0.45f);
        FlowSolids.ripple(m, x, floor + 0.06f, z, 0, 1, 0, R * 1.15f, e, alpha(pale, 0.9f));
        switch (stuff) {
            case FIRE -> {
                FlowSoft.lump(m, x, y, z, R * 0.55f * ease(e * 3) * left, 1.0f - 0.5f * e, col, 1, t);
                for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f, d = R * 0.8f * o; FlowSoft.lump(m, x + (rnd(i, 3) - 0.5f) * d * 0.7f, Math.max(floor, y + sin(a) * d * 0.8f - fall * 0.4f), z + cos(a) * d, R * 0.3f * left, 0.95f - 0.5f * e, col, i, t); }
                for (int i = 0; i < 10; i++) { float a = i * TAU / 10, c = cos(a), s = sin(a), d = R * o; m.streak(FLAME, true, x, y + s * d * 0.45f, z + c * d * 0.45f, 0, s * d * 0.85f, c * d * 0.85f, R * 0.17f * left, alpha(col, left), alpha(0xFFFFE070, left)); }
            }
            case WET -> {
                FlowWet.dye(deep, col, 0xFFFFFFFF); if (room(m, 520)) FlowWet.crown(m, x, floor, z, 0, 1, 0, R * 0.85f, R * 0.8f, e, 7, id, 1);
                for (int i = 0; i < 9; i++) { float a = i * TAU / 9, d = R * o * (0.7f + 0.4f * rnd(i, 2)), c = cos(a), s = sin(a); FlowWet.glob(m, x + (rnd(i, 3) - 0.5f) * d, Math.max(floor, y + s * d * 0.8f - fall), z + c * d, 0, s, c, R * 0.13f * left, 0.9f, t, i, 7, 1); }
                for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.2f, d = R * o * 1.05f; m.sprite(SPARK, false, x, Math.max(floor, y + sin(a) * d - fall), z + cos(a) * d, R * 0.09f * left, a, 0xFFFFFFFF); }
            }
            case CLOUD -> {
                for (int i = 0; i < 11; i++) { float a = i * 2.39996f, d = R * o * (i < 3 ? 0.25f : 0.82f); FlowSoft.heap(m, x + (rnd(i, 3) - 0.5f) * R * o, Math.max(floor + R * 0.15f, y + sin(a) * d * 0.75f + e * R * 0.25f), z + cos(a) * d, R * (i < 3 ? 0.5f : 0.3f) * left * ease(e * 3), 0.85f, blend(col, 0xFF3A3644, 0.35f), pale, i); }
                for (int i = 0; i < 8; i++) { float a = i * TAU / 8; FlowSoft.puff(m, x, Math.max(floor, y + sin(a) * R * o * 1.1f), z + cos(a) * R * o * 1.1f, R * 0.32f * left, deep, pale, 0.9f, i, t); }
            }
            case STONE -> {
                for (int i = 0; i < 11; i++) { float a = i * TAU / 11, d = R * o * (0.6f + 0.5f * rnd(i, 2)); FlowSolids.rock(m, x + (rnd(i, 3) - 0.5f) * d, Math.max(floor + 0.1f, y + sin(a) * d - fall * 1.6f), z + cos(a) * d, R * (0.11f + 0.09f * rnd(i, 4)) * left, i + t * 0.4f, deep, blend(col, 0xFFD0C0A8, 0.3f)); }
                for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, h = R * ease(e * 3) * left * (i % 2 == 0 ? 1.15f : 0.7f); thorn(m, x + cos(a) * R * 0.3f, floor, z + sin(a) * R * 0.3f, cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, R * 0.17f * left, deep, blend(col, 0xFFE0D0B8, 0.3f)); }
                for (int i = 0; i < 6; i++) { float a = i * TAU / 6; FlowSoft.puff(m, x + cos(a) * R * o, floor + 0.3f * R * e, z + sin(a) * R * o, R * 0.35f * left, 0xFF4A4038, 0xFFB8A890, 0.8f, i, t); }
            }
            case METAL -> {
                for (int i = 0; i < 12; i++) {
                    float a = i * TAU / 12, d = R * o * (0.65f + 0.45f * rnd(i, 2)), s = R * 0.1f * left, k = a + t * 0.4f, c = cos(k) * s, q = sin(k) * s;
                    ingot(m, x + (rnd(i, 3) - 0.5f) * d, Math.max(floor + s, y + sin(a) * d - fall), z + cos(a) * d, s * 1.15f, k);
                }
                for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.15f, c = cos(a), s = sin(a), d = R * o; thorn(m, x, y + s * d * 0.3f, z + c * d * 0.3f, 0, s * d * 0.95f * left, c * d * 0.95f * left, R * 0.09f, deep, 0xFFFFFFFF); }
                m.sprite(SPARK, true, x, y, z, R * 1.2f * (1 - e), 0.4f, pale); FlowSolids.sparks(m, x, y, z, R * 1.3f, e, 20, id, 0xFFFFF8D0, 0xFFFF9030);
            }
            case ICE -> {
                for (int i = 0; i < 11; i++) { float a = i * TAU / 11, c = cos(a), s = sin(a), d = R * o, up = Math.max(s, -0.35f); FlowSolids.crystal(m, x, Math.max(floor, y + up * d * 0.3f), z + c * d * 0.3f, (rnd(i, 3) - 0.5f) * d * 0.9f, up * d * (0.8f + 0.3f * (i % 2)) * left, c * d * (0.8f + 0.3f * (i % 2)) * left, R * 0.15f * left, i, deep, pale, 1); }
                FlowSolids.sparks(m, x, y, z, R * 1.2f, e, 18, id, 0xFFFFFFFF, col);
            }
            case LIGHT -> {
                for (int i = 0; i < 12; i++) { float a = i * TAU / 12, c = cos(a), s = sin(a), d = R * o * (i % 2 == 0 ? 1.15f : 0.8f); thorn(m, x, y + s * d * 0.25f, z + c * d * 0.25f, (rnd(i, 3) - 0.5f) * d * 0.5f, s * d * left, c * d * left, R * 0.11f * left, deep, pale); }
                for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f; FlowSolids.arc(m, x, y, z, x, Math.max(floor, y + sin(a) * R * 1.2f * o), z + cos(a) * R * 1.2f * o, 8, R * 0.3f, R * 0.045f, i + (int) t, 1, left, deep, col, 0xFFFFFFFF); }
                FlowSolids.hoop(m, x, y, z, 1, 0, 0, R * 0.9f * o, R * 0.06f * left, R * 0.06f * left, t * 0.2f, 16, deep, col, 1);
            }
            case DARK -> {
                m.orb(MOON, false, x, y, z, R * 0.55f * ease(e * 2.5f) * left, 0, 0xFF0A0412, EVEN, 14); m.halo(x, y, z, R * 0.6f, R * 1.3f, alpha(col, left));
                for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + t * 0.03f, c = cos(a), s = sin(a), d = R * o * (i % 2 == 0 ? 1.25f : 0.85f); thorn(m, x, y + s * d * 0.35f, z + c * d * 0.35f, (rnd(i, 3) - 0.5f) * d * 0.4f, s * d * left, c * d * left, R * 0.14f * left, 0xFF0A0412, col); }
                for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f; FlowSoft.puff(m, x, Math.max(floor, y + sin(a) * R * o * 0.8f), z + cos(a) * R * o * 0.8f, R * 0.35f * left, 0xFF0A0412, deep, 0.9f, i, t); }
            }
            case GROW -> {
                for (int i = 0; i < 7; i++) {
                    float a = i * TAU / 7 + 0.3f;
                    for (int k = 0; k < 6; k++) { float f = k / 5f * ease(e * 2.2f), d = R * f, up = R * 1.25f * f * (1.15f - f) * (i % 2 == 0 ? 1.5f : 0.9f); X[k] = x + cos(a) * d * 0.95f; Y[k] = floor + up; Z[k] = z + sin(a) * d; W[k] = R * 0.11f * (1 - 0.75f * k / 5f) * left; }
                    float tx = X[5], ty = Y[5], tz = Z[5];
                    stem(m, 6, 5, blend(col, 0xFF241008, 0.65f), col, acc, 0, t);
                    figure(m, body == BLOSSOM ? BLOSSOM : LEAF, tx, ty, tz, R * 0.42f * left * ease(e * 3), -a, 0.5f, 0, t, i % 2 == 0 ? acc : col, false);
                }
            }
            case SILK -> {
                for (int i = 0; i < 7; i++) {
                    float a = i * TAU / 7 + 0.2f, c = cos(a), s = sin(a);
                    for (int k = 0; k <= 9; k++) {
                        float f = k / 9f, d = R * 1.15f * o * sin(PI * f * 0.8f), tw = f * 6 + i + t * 0.2f, w = R * 0.13f * left * sin(PI * (0.08f + 0.84f * f)), side = R * 0.5f * o * sin(TAU * f);
                        float px = x + (rnd(i, 3) - 0.5f) * d, py = Math.max(floor, y + s * d + c * side), pz = z + c * d - s * side;
                        int cc = blend(i % 2 == 0 ? deep : blend(acc, 0xFF0C0814, 0.45f), i % 2 == 0 ? col : acc, Math.abs(cos(tw)) * 1.2f);
                        m.node(px, py + cos(tw) * w, pz + sin(tw) * w, 0.4f, 0.4f, cc); m.node(px, py - cos(tw) * w, pz - sin(tw) * w, 0.4f, 0.4f, blend(cc, 0xFFFFFFFF, 0.35f));
                    }
                    m.net(MOON, false, 2);
                }
            }
            case MUSIC -> {
                for (int k = 0; k < 3; k++) { float f = clamp(e * 1.5f - 0.22f * k); if (f > 0 && f < 1) { FlowSolids.hoop(m, x, y, z, 1, 0, 0, R * 1.2f * ease(f), R * 0.07f * (1 - f), R * 0.1f * (1 - f), 0, 20, k == 1 ? acc : col, pale, 1); FlowSolids.hoop(m, x, Math.max(floor + 0.1f, y - R * 0.5f), z, 0, 1, 0, R * 1.1f * ease(f), R * 0.05f * (1 - f), R * 0.05f * (1 - f), 0, 20, deep, col, 1); } }
                for (int i = 0; i < 6 && room(m, 40); i++) { float a = i * TAU / 6 + 0.5f, d = R * o * 0.85f; note(m, x, Math.max(floor + 0.2f, y + sin(a) * d), z + cos(a) * d, R * 0.45f * left, i % 2 == 0 ? col : acc); }
            }
            default -> {                                                                 // SPIRIT: wisps that climb
                for (int i = 0; i < 9; i++) {
                    float a = i * TAU / 9 + e * 2.6f, d = R * o * (i % 3 == 0 ? 0.4f : 0.9f), px = x + cos(a) * d * 0.5f, pz = z + cos(a * 1.0f + 0.9f) * d, py = Math.max(floor + 0.2f, y + sin(a) * d * 0.7f + e * R * 0.7f), r = R * 0.2f * left;
                    wisp(m, px, py, pz, r * 1.25f, t, i);
                    m.sprite(SPARK, true, px, py, pz, r * 1.4f, a, alpha(0xFFFFFFFF, left));
                }
            }
        }
    }
    /** The bodies that fly out of a hit and the surface pictures that go with them. */
    private static void scatter(MagicMesh m, float x, float y, float z, float floor, float R, float e, float t, int n, float s) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e * 1.6f), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.55f + (move == SPIRALS || move == ORBITS ? e * 2.5f : 0), d = R * o * (i % 2 == 0 ? 0.95f : 0.7f);
            float py = y + sin(a) * d * (move == CRAWLS ? 0.35f : 1) + (move == RISES || move == DRIFTS ? e * R * 0.45f : move == FALLS ? -e * e * R * 0.6f : 0);
            figure(m, i % 2 == 0 ? body : friend, x, Math.max(floor + s * 0.35f, py), z + cos(a) * d, s * left, a + PI * 0.5f, move == FALLS ? -1.2f * e : 0.7f * sin(a), e * 3 + i, t + i * 2, i % 2 == 0 ? col : acc, false);
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, d = R * o * 1.1f; card(m, x, Math.max(floor + 0.2f, y + sin(a) * d), z + cos(a) * d, R * 0.17f * left, a + e * 2, i % 2 == 0 ? acc : pale); }
    }

    // ------------------------------------------------------------------ the forms
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        int form = spell % 6;
        if (form != LANCE && form != WAVE && form != ORB_FORM && form != SPIRAL) return false;
        setup(spell / 6);
        cap = form == SPIRAL ? 1000 : form == LANCE ? 2070 : form == ORB_FORM ? 2120 : 2180;
        if (t >= dur) return true;
        if (form == LANCE) lance(m, t * 12 / dur, len);
        else if (form == WAVE) wave(m, t * 16 / dur, len);
        else if (form == ORB_FORM) orb(m, t * 30 / dur, len);
        else spiral(m, t * 22 / dur, len);
        return true;
    }

    /** The wind-up at the hand: the stuff and small bodies gather, each motion in its own way. {@code k} 0..1. */
    private static void gather(MagicMesh m, float x, float R, float k, float gone, float t) {
        if (gone <= 0.03f) return;
        int n = fit(m, friend, 400, 6);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, d = R * (1.35f - 0.35f * ease(k)), px = x, py, pz, pitch = 0, yaw = 0, s = 0.75f * big * ease(k * 2) * gone;
            switch (move) {
                case RISES -> { py = -1.4f + ease(k) * (1.4f + sin(a) * d); pz = cos(a) * d; pitch = 1.2f; }
                case BURSTS -> { d = R * (0.25f + 1.1f * ease(k)); py = sin(a) * d; pz = cos(a) * d; yaw = -PI / 2; pitch = a; }
                case CRAWLS -> { a = PI + (i + 0.5f) * PI / n; d = R * 1.3f * (1 - 0.35f * k); py = Math.max(-1.35f, sin(a) * d) + 0.15f * sin(t * 1.3f + i); pz = cos(a) * d; }
                case SWEEPS -> { a = PI * 1.1f - (i / (float) n) * PI * 1.2f * ease(k); py = sin(a) * d; pz = cos(a) * d; }
                case DARTS -> { py = sin(a) * d; pz = cos(a) * d; px = x + 1.6f * (ease(k) - 1) * (1 + (i % 2)); m.streak(SPARK, true, px, py, pz, -1.4f, 0, 0, 0.09f, alpha(pale, 0), alpha(pale, gone)); }
                case WHIPS -> { a += 2.6f * ease(k); py = sin(a) * d; pz = cos(a) * d; yaw = -PI / 2; pitch = a + PI / 2; }
                case DRIFTS -> { py = sin(a) * d * 0.7f + 0.35f * sin(t * 0.5f + i * 2); pz = cos(a) * d + 0.25f * cos(t * 0.4f + i); }
                case FALLS -> { py = sin(a) * d + 2.2f * (1 - ease(k)); pz = cos(a) * d; pitch = -1.2f; }
                case SPIRALS -> { a += 3.5f * k; d = R * (1.5f - 0.6f * ease(k)); py = sin(a) * d; pz = cos(a) * d; px = x + 0.3f * i; }
                case PULSES -> { d = R * (1 + 0.35f * sin(k * 9)); py = sin(a) * d; pz = cos(a) * d; s *= 1 + 0.25f * sin(k * 9 + 1.5f); }
                default -> { a += 2.2f * k; py = sin(a) * d; pz = cos(a) * d * 0.9f; px = x + cos(a) * 0.7f; }
            }
            figure(m, friend, px, py, pz, s, yaw, pitch, 0, t + i * 2, i % 2 == 0 ? col : acc, false);
            if (i % 2 == 0) card(m, px * 0.9f, py * 0.6f, pz * 0.6f, 0.26f * gone, a + t * 0.2f, acc);
        }
        // the ring of stuff that closes in
        int pts = 20;
        for (int i = 0; i <= pts; i++) { float a = i * TAU / pts + t * 0.35f, d = R * (1.25f - 0.45f * ease(k)); PX[i] = x; PY[i] = Math.max(-1.45f, sin(a) * d); PZ[i] = cos(a) * d; PW[i] = 0.13f * big * ease(k * 1.5f) * gone * (0.35f + 0.65f * i / pts); }
        trail(m, pts + 1, t, gone);
    }

    /** A long weapon made of the magic's bodies, 20 blocks in 12 ticks. */
    private void lance(MagicMesh m, float t, float len) {
        float go = smooth((t - 1.2f) / 3.6f), head = mix(1.6f, len, go), tail = Math.max(1.6f, head - 12) , end = 1 - smooth((t - 8.5f) / 3.3f);
        float e = (t - 4.3f) / 7.7f;
        impact(m, len, 0.8f, 0, -1.5f, 5.0f * big, e, t);
        if (t > 1.0f && end > 0.02f) {
            // the weapon: a great head and smaller bodies strung behind it
            float[] back = BACK, size = SIZE;
            float px = head, py = 0, pz = 0;
            for (int k = 3; k >= 0; k--) {
                float x = head - back[k]; if (x < 1.4f) continue;
                float s = x / len; sway(s, t, len); py = O[0]; pz = O[1]; px = x;
                sway(Math.max(0, x - 0.6f) / len, t, len);
                float pitch = (float) Math.atan2(py - O[0], 0.6f), yaw = (float) Math.atan2(-(pz - O[1]), 0.6f);
                if (move == ORBITS) pitch = 0;
                figure(m, k % 2 == 0 ? body : friend, px, py, pz, size[k] * big * ease((t - 1) / 2) * end, yaw, pitch, k * 1.3f + (move == SPIRALS ? t * 0.9f : 0), t + k * 3, k % 2 == 0 ? col : acc, k == 0);
                if (k < 2) wrap(m, px, py, pz, size[k] * big * end * 1.15f, t + k, 5);
                if (move == ORBITS && k > 0) for (int j = 0; j < 3; j++) { float a = j * TAU / 3 + t * 0.9f + k; figure(m, friend, px, py + sin(a) * 1.5f, pz + cos(a) * 1.5f, 0.6f * end, 0, 0, a, t, acc, false); }
                if (move == PULSES && k > 0) FlowSolids.hoop(m, px, py, pz, 1, 0, 0, (0.8f + 0.7f * frac(t * 0.3f + k * 0.3f)) * big, 0.09f * end, 0.09f * end, 0, 14, col, pale, 1);
            }
        }
        if (t > 1.0f && end > 0.02f) {
            // the vanes: two arms of the stuff thrown out to the sides at the hand, a body on each, so the thing shows round the caster
            float out = ease((t - 1) / 2.6f), gone = 1 - smooth((t - 7) / 3);
            if (gone > 0.03f) for (int side = -1; side <= 1; side += 2) {
                float reach = 3.3f * big * out, ay = 0, az = 0;
                for (int i = 0; i <= 9; i++) { float f = i / 9f; arm(f, side, t, reach); PX[i] = 2.4f + 3.2f * out * (1 - f); PY[i] = O[0]; PZ[i] = O[1]; ay = O[0]; az = O[1]; PW[i] = (0.3f - 0.2f * f) * big * gone * (move == PULSES ? beat(f, t) : 1); }
                trail(m, 10, t + side * 3, gone);
                figure(m, body, 2.4f, ay + 0.1f, az + (az < 0 ? -0.9f : 0.9f), 1.9f * big * gone * out, -side * 0.5f, 0, side * 0.5f, t + side, col, false);
                card(m, 3.4f, ay + 0.8f, az * 1.2f, 0.5f * gone * out, side * 0.6f + t * 0.15f, acc);
            }
        }
        if (t > 1.0f && end > 0.02f) {
            for (int k = 0; k <= 24; k++) { float f = k / 24f, x = mix(tail, head, f), se = x / len; sway(se, t, len); PX[k] = x; PY[k] = O[0]; PZ[k] = O[1]; PW[k] = (0.12f + 0.44f * f) * big * beat(se, t) * end; }
            trail(m, 25, t, end);
        }
        gather(m, 1.7f, 1.45f, t / 2.4f, 1 - smooth((t - 3) / 2), t);
        if (t > 1.0f && end > 0.02f) {
            if (move == BURSTS) for (int k = 1; k < 4; k++) { float s = k / 3.6f; if (head > len * s) FlowSolids.ripple(m, len * s, 0, 0, 1, 0, 0, 2.2f, clamp((t - 2 - k * 0.5f) / 5), alpha(pale, 0.9f)); }
            if (move == RISES || move == CRAWLS) for (int i = 1; i < 6; i++) { float x = len * i / 6.5f; if (x < head && x > 2) sprout(m, x, -1.5f, (i % 2 == 0 ? 0.6f : -0.6f), 1.1f * end * ease((head - x) / 4), t, i); }
        }
        scatter(m, len, 0.8f, 0, -1.5f, 5.0f * big, e, t, fit(m, body, 450, 6), 2.0f * big);
    }
    /** One of the two arms of a lance at {@code f} 0..1 of its way out, side -1 or 1: into O, up and to the side. */
    private static void arm(float f, int side, float t, float reach) {
        float y = 0.9f * sin(PI * f), z = side * (0.3f + reach * f);
        switch (move) {
            case RISES -> { y = reach * 0.85f * f * f; z *= 0.75f; }
            case BURSTS -> { y = reach * 0.55f * f * side; z *= 0.85f; }                                   // thrown out crosswise
            case CRAWLS -> y = -1.35f * clamp(f * 2.5f) + 0.55f * Math.abs(sin(f * 8 - t));
            case SWEEPS -> { float a = t * 0.4f - 1.2f + (side > 0 ? 0 : PI); y = sin(a) * reach * f * 0.9f; z = cos(a) * (0.3f + reach * f); }
            case DARTS -> y = 0.85f * (1 - 4 * Math.abs(frac(f * 2.2f) - 0.5f));
            case WHIPS -> y = 1.2f * sin(f * 7 - t * 1.6f) * f;
            case DRIFTS -> y = 0.4f + 1.3f * sin(t * 0.45f + side * 1.9f) * f;
            case FALLS -> y = 2.8f * sin(PI * f) - 1.3f * f;
            case SPIRALS -> { float a = f * 6.5f - t * 0.8f; y = sin(a) * reach * 0.5f * f; z = side * (0.3f + reach * 0.65f * f) + cos(a) * reach * 0.3f * f; }
            case ORBITS -> { float a = f * 1.75f; y = cos(a) * reach * 0.8f - 0.1f; z = side * sin(a) * reach; }
            default -> { }
        }
        O[0] = y; O[1] = z;
    }
    private static final float[] BACK = {0, 2.8f, 5.0f, 6.9f}, SIZE = {3.8f, 2.2f, 1.75f, 1.4f};

    /** A front of bodies and stuff that sweeps a cone to 10 blocks. The ground is 1.5 under the hand. */
    private void wave(MagicMesh m, float t, float len) {
        float go = clamp((t - 1) / 10), d = mix(1.8f, len, 0.35f * go + 0.65f * ease(go)), end = 1 - smooth((t - 11.5f) / 4.3f), rise = ease((t - 0.8f) / 3), wide = 0.92f;
        int n = fit(m, body, 850, 11), pts = 22;
        float floor = -1.5f, s = 2.2f * big * rise * end * (0.5f + 0.5f * go);
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, a = mix(-wide, wide, f), q = d + 0.45f, y = floor + 0.85f + 0.4f * (i % 2), size = s * (i % 2 == 0 ? 1 : 0.75f), yaw = -a, pitch = 0, roll = 0;
            switch (move) {
                case RISES -> { y = floor - 1.0f + (2.2f + 1.4f * (i % 2)) * ease((t - 1 - (i % 3) * 1.3f) / 5); pitch = 1.3f; m.streak(FLAME, true, cos(a) * q, floor, sin(a) * q, 0, y - floor, 0, 0.32f * end, alpha(col, 0), alpha(col, end)); }
                case BURSTS -> { float h = frac(go * 2.4f + rnd(i, 2)); y = floor + 0.5f + 3.2f * sin(PI * h); size *= 0.45f + 1.0f * sin(PI * h); pitch = 1.3f * cos(PI * h); roll = h * 6; }
                case CRAWLS -> { y = floor + 0.45f + 0.25f * Math.abs(sin(d * 2 + i)); q += 0.5f * sin(t * 0.9f + i * 2); roll = 0.3f * sin(t + i); }
                case SWEEPS -> { size *= clamp((go * 1.7f - f) * 3); a -= 0.35f * (1 - go); yaw = -a - PI / 2 * (1 - go); roll = -0.8f; }
                case DARTS -> { q = 1.6f + (d - 1.2f) * (0.75f + 0.35f * rnd(i, 4)) + 0.4f; q = Math.min(len + 0.6f, q); y = floor + 1.15f + 0.6f * (rnd(i, 5) - 0.5f); }
                case WHIPS -> { q += 0.7f * sin(a * 8 - t); y += 0.45f * sin(a * 5 - t * 1.4f); yaw = -a + 0.7f * cos(t * 1.2f + i); }
                case DRIFTS -> { y += 0.45f * sin(t * 0.45f + i * 1.7f) + 2.6f * rnd(i, 7) * go; q -= 1.6f * rnd(i, 8); roll = 0.5f * sin(t * 0.3f + i); yaw += 0.6f * sin(t * 0.25f + i); }
                case FALLS -> { float k = clamp((t - 1 - 0.5f * (i % 3)) / 7); y = floor + 0.7f + 4.2f * (1 - k * k); pitch = -1.25f; }
                case SPIRALS -> { float w = t * 1.1f + i * 1.3f; y = floor + 1.9f + 1.5f * sin(w); q += 1.4f * cos(w); roll = w; for (int k = 0; k <= 7; k++) { float h = w - k * 0.55f, qq = q - 1.4f * cos(w) + 1.4f * cos(h); PX[k] = cos(a) * qq; PY[k] = floor + 1.9f + 1.5f * sin(h); PZ[k] = sin(a) * qq; PW[k] = 0.12f * big * (1 - k / 9f) * end * rise; } if (i % 3 == 0) trail(m, 8, t + i, end); }
                case PULSES -> { int row = i % 3; q = d - row * 2.4f + 0.2f; if (q < 1.8f) size = 0; size *= 1 + 0.35f * sin(t * 1.6f - row * 2); }
                case ORBITS -> { float w = t * 0.95f; y = floor + 1.9f + 1.55f * sin(w + i * PI); a += 0.14f * cos(w + i * PI); q += 1.2f * cos(w + i * PI); pitch = w + i * PI; }
                default -> { }
            }
            float x = cos(a) * q, z = sin(a) * q;
            figure(m, i % 2 == 0 ? body : friend, x, y, z, size, yaw, pitch, roll, t + i * 3, i % 2 == 0 ? col : acc, i % 4 == 0);
            if (i % 2 == 1) wrap(m, x, y, z, size * 1.2f, t + i, 3);
            if (move == DARTS && size > 0.1f) m.streak(SPARK, true, x, y, z, -cos(a) * 2.2f, 0, -sin(a) * 2.2f, 0.12f * end, alpha(pale, end), alpha(col, 0));
            if ((move == WHIPS || move == CRAWLS) && i % 2 == 0) {                        // strands from the hand out to the front
                for (int k = 0; k <= 9; k++) { float h = k / 9f, qq = mix(1.6f, q, h), aa = a + (move == WHIPS ? 0.22f * sin(h * 7 - t * 1.5f + i) * h : 0.08f * sin(h * 16 + i)); PX[k] = cos(aa) * qq; PZ[k] = sin(aa) * qq; PY[k] = mix(move == WHIPS ? 0 : floor + 0.2f, y, h * h) + (move == CRAWLS ? 0.2f * Math.abs(sin(qq * 2)) : 0); PW[k] = 0.09f * big * (0.4f + h) * end * rise; }
                trail(m, 10, t + i, end);
            }
        }
        // the wall of stuff along the front, and a second one behind it
        for (int row = 0; row < (move == PULSES ? 3 : 2); row++) {
            float rd = d - row * (move == PULSES ? 2.4f : 1.5f); if (rd < 1.5f) continue;
            int count = row == 0 ? pts : 11;
            for (int i = 0; i <= count; i++) {
                float f = i / (float) count, a = mix(-wide, wide, f), lift = 0, out = 0;
                switch (move) {
                    case RISES -> lift = 0.55f * Math.abs(sin(a * 7 + t * 0.4f));
                    case BURSTS -> { lift = 0.5f * rnd(i + row, (int) t / 2 + 3); out = 0.5f * (rnd(i, 9) - 0.5f); }
                    case CRAWLS -> { lift = -0.3f; out = 0.6f * sin(a * 11 + t * 0.8f); }
                    case SWEEPS -> { lift = 0.3f; out = 1.1f * (f - 0.5f) * (1 - go); }
                    case DARTS -> out = (i % 2) * 0.9f;
                    case WHIPS -> { lift = 0.3f + 0.45f * sin(a * 5 - t * 1.4f); out = 0.7f * sin(a * 8 - t); }
                    case DRIFTS -> { lift = 0.3f * sin(a * 3 + t * 0.3f); out = 0.3f * sin(a * 5 - t * 0.4f); }
                    case FALLS -> lift = 0.5f + 1.2f * (1 - go);
                    case SPIRALS -> { lift = 0.45f * sin(a * 9 - t * 1.2f); out = 0.45f * cos(a * 9 - t * 1.2f); }
                    case ORBITS -> lift = 0.35f * sin(a * 6 + t);
                    default -> { }
                }
                float q = rd + out, taper = 0.4f + 0.6f * sin(PI * (0.1f + 0.8f * f));
                PX[i] = cos(a) * q; PY[i] = floor + 0.55f + lift - 0.2f * row; PZ[i] = sin(a) * q;
                PW[i] = (row == 0 ? 0.42f : 0.2f) * big * taper * rise * end * (move == SWEEPS ? clamp((go * 1.7f - f) * 4) : 1);
            }
            trail(m, count + 1, t + row * 3, end);
        }
        // what stays on the ground behind the front
        for (int i = 0; i < 10; i++) {
            float f = frac(i * 0.618f + 0.1f), q = 2.2f + (len - 2.2f) * frac(i * 0.381f + 0.3f); if (q > d - 0.4f) continue;
            float a = mix(-wide, wide, f) * 0.95f, x = cos(a) * q, z = sin(a) * q, show = ease((d - q) / 3) * end;
            mat(m, x, floor + 0.04f + 0.003f * i, z, 0.75f * show, a + i, i % 2 == 0 ? acc : col);
            if (i % 3 == 0) sprout(m, x, floor, z, 0.85f * show, t, i);
        }
        // the crests of the front leap up
        for (int i = 0; i < 9; i++) {
            float a = mix(-wide, wide, (i + 0.5f) / 9), q = d - 0.3f, h = (1.0f + 3.0f * go) * (0.55f + 0.45f * Math.abs(sin(i * 2.3f + t * 0.5f))) * big * rise * end * (move == SWEEPS ? clamp((go * 1.7f - i / 9f) * 3) : 1);
            crest(m, cos(a) * q, floor, sin(a) * q, h, cos(a), sin(a), t, i);
        }
        gather(m, 1.7f, 1.2f, t / 2, 1 - smooth((t - 1.8f) / 2), t);
    }

    /** What stands round the core of an orb, turned to the caster: spikes, crystals, rays, a corona of flame, crossed hoops or one ring, as the stuff is. */
    private static void cage(MagicMesh m, float x, float y, float z, float r, float grow, float t) {
        if (grow <= 0.05f || !room(m, 140)) return;
        float bar = 0.17f * big * grow, tip = 0.25f * sin(t * 0.3f);
        switch (stuff) {
            case STONE, ICE, DARK, LIGHT, SPIRIT -> {
                int n = stuff == LIGHT ? 12 : stuff == DARK ? 9 : 8;
                for (int i = 0; i < n; i++) {
                    float a = i * TAU / n + t * (stuff == DARK ? -0.14f : 0.1f), c = cos(a), q = sin(a), far = r * (i % 2 == 0 ? 0.95f : 0.55f), px = x, py = y + q * r * 0.6f, pz = z + c * r * 0.6f;
                    if (stuff == ICE) FlowSolids.crystal(m, px, py, pz, 0, q * far, c * far, bar * 1.6f, i, deep, pale, 1);
                    else thorn(m, px, py, pz, 0, q * far * (stuff == LIGHT ? 1.3f : 1), c * far * (stuff == LIGHT ? 1.3f : 1), bar * (stuff == LIGHT ? 1.1f : 2), stuff == DARK ? 0xFF0A0412 : deep, stuff == SPIRIT ? 0xFFFFFFFF : col);
                }
            }
            case FIRE -> { for (int i = 0; i < 11; i++) { float a = i * TAU / 11 + t * 0.2f, c = cos(a), q = sin(a), far = r * (0.6f + 0.35f * Math.abs(sin(t * 0.7f + i * 2))); m.streak(FLAME, true, x, y + q * r * 0.7f, z + c * r * 0.7f, 0, q * far, c * far, bar * 2.2f, alpha(col, 1), alpha(0xFFFFE070, 0.3f)); } }
            case METAL -> { for (int k = -1; k <= 1; k += 2) FlowSolids.hoop(m, x, y, z, 1, 0.7f * k + tip, 0.3f * sin(t * 0.4f) * k, r * 1.05f, bar * 0.7f, bar * 0.7f, t * 0.2f * k, 16, deep, pale, 1); }
            default -> FlowSolids.hoop(m, x, y, z, 1, tip, 0.25f * cos(t * 0.3f), r, bar, bar, t * 0.2f, 18, deep, col, 1);
        }
    }

    /** A heavy slow core with bodies circling it, 21 blocks in 30 ticks. */
    private void orb(MagicMesh m, float t, float len) {
        float x = mix(2.0f, len, clamp((t - 4) / 26)), born = ease(t / 4), end = 1 - smooth((t - 28) / 2), grow = born * (0.35f + 0.65f * end);
        sway(x / len, t, len); float y = O[0] * 0.55f, z = O[1] * 0.55f;
        if (move == FALLS) y = O[0] * 0.55f + 0.4f * Math.abs(sin(t * 0.8f));
        if (move == CRAWLS) y = -0.35f + 0.3f * Math.abs(sin(x * 1.3f));
        float pulse = move == PULSES ? 1 + 0.22f * sin(t * 1.3f) : 1, R = 3.6f * big;
        float core = 4.1f * big * grow * pulse;
        figure(m, body, x - 0.2f, y, z, core, move == ORBITS || move == SPIRALS ? t * 0.22f : 0.25f * sin(t * 0.2f), move == FALLS ? -t * 0.35f : 0, move == DARTS ? 0 : t * 0.07f, t, col, true);
        cage(m, x, y, z, core * 0.68f, grow, t);
        // the companions
        int n = Math.max(4, fit(m, friend, 800, 7));
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.19f, r = R * born * (0.4f + 0.6f * end), px = x, py = y, pz = z, yaw = 0, pitch = 0, roll = a, s = 1.75f * big * born * end;
            switch (move) {
                case RISES -> { float h = frac(t * 0.05f + i / (float) n); a = i * 2.4f + t * 0.1f; py += -1.6f + 3.4f * h; pz += cos(a) * r * 0.85f; px += sin(a) * 1.2f; s *= sin(PI * (0.12f + 0.76f * h)) * 1.15f; pitch = 1.2f; roll = 0; }
                case BURSTS -> { float h = frac(t * 0.09f + i / (float) n * 2); py += sin(a) * r * (0.35f + h); pz += cos(a) * r * (0.35f + h); s *= 1.2f - h; yaw = -PI / 2; pitch = a; roll = 0; m.streak(SPARK, true, x, y + sin(a) * 0.8f, z + cos(a) * 0.8f, 0, sin(a) * r * h, cos(a) * r * h, 0.1f * end, alpha(col, 0), alpha(pale, 1 - h)); }
                case CRAWLS -> { float h = frac(i / (float) n + t * 0.02f); px += -3.5f * h + 1; py = -1.3f + 0.35f * Math.abs(sin(t * 0.8f + i * 2)); pz += (i % 2 == 0 ? 1 : -1) * (0.8f + 1.4f * h) * born; roll = 0.3f * sin(t + i); }
                case SWEEPS -> { a = t * 0.34f + i * 0.34f; py += sin(a) * r * 0.45f; pz += cos(a) * r * 1.15f; px += sin(a) * r * 0.5f; s *= 1.25f - 0.11f * i; yaw = -a; roll = 0; }
                case DARTS -> { a = i * TAU / n + (int) (t * 0.45f) * 1.25f; float h = ease(frac(t * 0.45f) * 2); py += sin(a) * r * (0.6f + 0.4f * h); pz += cos(a) * r * (0.6f + 0.4f * h); m.streak(SPARK, true, px, py, pz, -1.8f, 0, 0, 0.1f * end, alpha(pale, end), alpha(col, 0)); roll = 0; }
                case WHIPS -> { py += sin(a) * r; pz += cos(a) * r; px -= 1.1f + 0.8f * sin(t * 0.8f + i); for (int k = 0; k <= 7; k++) { float h = k / 7f, aa = a - (1 - h) * 0 - 0.7f * sin(PI * h); PX[k] = mix(x, px, h); PY[k] = y + sin(aa) * r * h; PZ[k] = z + cos(aa) * r * h; PW[k] = 0.1f * big * (1 - 0.5f * h) * end * born; } trail(m, 8, t + i, end); yaw = -PI / 2; pitch = a + PI / 2; roll = 0; }
                case DRIFTS -> { a = i * TAU / n + t * 0.05f; py += sin(a) * r * 0.8f + 0.55f * sin(t * 0.3f + i * 2); pz += cos(a) * r * 1.1f + 0.4f * cos(t * 0.22f + i); px += 0.8f * sin(t * 0.18f + i * 3); roll = 0.4f * sin(t * 0.2f + i); }
                case FALLS -> { float h = frac(t * 0.075f + i / (float) n); py += 2.8f - 4.3f * h * h; pz += cos(i * 2.4f) * r; px += sin(i * 2.4f) * 1.1f - h; pitch = -1.3f; roll = 0; s *= sin(PI * (0.1f + 0.8f * h)) * 1.2f; }
                case SPIRALS -> { a = i * 1.15f - t * 0.55f; float back = i * 0.75f; px -= back - 0.6f; py += sin(a) * r * (0.55f + 0.09f * i); pz += cos(a) * r * (0.55f + 0.09f * i); }
                case PULSES -> { float h = 1 + 0.45f * sin(t * 1.3f); py += sin(a) * r * h * 0.85f; pz += cos(a) * r * h * 0.85f; s *= 2.0f - h; roll = 0; }
                default -> { boolean flip = i % 2 == 0; float w = t * 0.33f + i * TAU / n; py += sin(w) * r * (flip ? 0.9f : -0.9f); pz += cos(w) * r; px += cos(w) * r * (flip ? 0.55f : -0.55f); yaw = -w; roll = 0; }
            }
            figure(m, friend, px, py, pz, s, yaw, pitch, roll, t + i * 4, i % 2 == 0 ? acc : col, false);
            card(m, mix(x, px, 0.72f), mix(y, py, 0.72f), mix(z, pz, 0.72f), 0.22f * end * born, a + t * 0.1f, acc);
        }
        if (move == ORBITS) for (int k = 0; k < 2 && room(m, 240); k++) FlowSolids.hoop(m, x, y, z, k == 0 ? 0.6f : -0.6f, k == 0 ? -0.8f : -0.8f, 0, R * born * 1.02f, 0.035f * end, 0.035f * end, t * 0.1f, 26, deep, pale, 1);
        if (move == PULSES) for (int k = 0; k < 2 && room(m, 120); k++) { float h = frac(t * 0.13f + k * 0.5f); FlowSolids.ripple(m, x, y, z, 1, 0, 0, R * 1.5f, h, alpha(pale, end)); }
        // the trail it leaves
        int pts = 18; float from = Math.max(1.6f, x - 8);
        if (t > 3.5f) {
            for (int i = 0; i <= pts; i++) { float f = i / (float) pts, px = mix(from, x - 0.6f, f); sway(px / len, t, len); PX[i] = px; PY[i] = O[0] * 0.55f + (move == CRAWLS ? -0.35f : 0); PZ[i] = O[1] * 0.55f; PW[i] = (0.05f + 0.4f * f * f) * big * beat(px / len, t) * end; }
            trail(m, pts + 1, t, end);
        }
        // the wake: three streams that twist round the path, wide by the caster, closing on the core
        float wake = 1 - smooth((t - 15) / 8);
        if (t > 2 && wake > 0.05f) for (int k = 0; k < 3; k++) {
            float bow = 2.6f * big * ease((t - 2) / 7), a = k * TAU / 3 + PI / 2 + t * 0.12f;
            for (int i = 0; i <= 8; i++) { float f = i / 8f, arch = sin(PI * (0.08f + 0.92f * f)) * bow; PX[i] = mix(1.8f, x, f); PY[i] = y * f + sin(a + f * 2.2f) * arch; PZ[i] = z * f + cos(a + f * 2.2f) * arch; PW[i] = (0.1f + 0.22f * f) * big * wake; if (move == CRAWLS) PY[i] = Math.max(-1.3f, PY[i]); }
            float bx = PX[3], by = PY[3], bz = PZ[3];
            trail(m, 9, t + k * 7, wake);
            figure(m, friend, bx, by, bz, 1.2f * big * wake * born, 0, a, t * 0.1f, t + k * 3, acc, false);
        }
        // the core: the great body in a cage of its stuff, two arcs turning round it
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.28f; clump(m, x + 0.5f, y + sin(a) * core * 0.36f, z + cos(a) * core * 0.36f, core * 0.17f, t, i); }
        wrap(m, x - 0.2f, y, z, core * 1.15f, t, 7);
        for (int k = 0; k < 1; k++) {                                              // an arc of the stuff sweeping round it
            for (int i = 0; i <= 11; i++) { float f = i / 11f, a = t * (k == 0 ? 0.3f : -0.36f) + k * 2 + f * 4.2f, r = core * (0.74f + 0.1f * k); PX[i] = x + (k == 0 ? 0.35f : -0.55f) * sin(a) * r; PY[i] = y + sin(a) * r * (k == 0 ? 1 : 0.55f); PZ[i] = z + cos(a) * r; PW[i] = (0.04f + 0.15f * f) * big * grow; }
            trail(m, 12, t + k * 9, end);
        }
        m.halo(x, y, z, 1.2f, core * 1.25f, alpha(col, 0.55f * end));
        gather(m, 1.9f, 1.55f, t / 4, 1 - smooth((t - 4) / 2.5f), t);
    }

    /** A bolt in a corkscrew of bodies, 19 blocks in 22 ticks. Sent three at a time: under 1200 faces. */
    private void spiral(MagicMesh m, float t, float len) {
        float x = mix(1.6f, len, clamp((t - 1.5f) / 18)), end = 1 - smooth((t - 18) / 3), born = ease(t / 2.5f);
        int n = fit(m, friend, 420, 6);
        float wide = 2.3f * big * born, turn = t * 0.75f;
        impact(m, x, 0, 0, -1.5f, 2.5f * big, (t - 17.5f) / 4.5f, t);
        if (t > 1) {
            sway(x / len, t, len); float y = O[0] * 0.6f, z = O[1] * 0.6f;
            // the bolt at its head
            sway(Math.max(0, x - 0.6f) / len, t, len); float oy = O[0] * 0.6f, oz = O[1] * 0.6f;
            float pitch = (float) Math.atan2(y - oy, 0.6f), yaw = (float) Math.atan2(-(z - oz), 0.6f);
            figure(m, body, x, y, z, 4.0f * big * born * end, yaw, pitch, t * 0.5f, t, col, true);
            wrap(m, x, y, z, 3.6f * big * born * end, t, 5);
            m.halo(x, y, z, 1.4f, 2.6f * big, alpha(col, 0.75f * end * born));
            // the bodies of the corkscrew
            for (int i = 0; i < n; i++) {
                float back = 0.9f + 5.4f * i / n, px = x - back; if (px < 1.5f) continue;
                sway(px / len, t, len);
                float a = back * 1.05f - turn + i % 2 * PI, r, oy0 = O[0] * 0.6f, oz0 = O[1] * 0.6f; wind(back, t, i % 2, wide * 1.12f);
                r = (float) Math.sqrt(O[0] * O[0] + O[1] * O[1]); float py = oy0 + O[0], pz = oz0 + O[1];
                if (move == CRAWLS) py = -1.2f + Math.abs(py - oy0) * 0.8f;
                if (move == ORBITS) { a = i * TAU / n + turn; r = wide * 1.25f; px = x - 0.5f - (i % 2) * 1.6f; py = O[0] * 0.6f + sin(a) * r; pz = O[1] * 0.6f + cos(a) * r; }
                figure(m, friend, px, py, pz, (2.0f - 0.12f * i) * big * end, -0.5f * cos(a), 0.5f * cos(a), a, t + i * 3, i % 2 == 0 ? acc : col, false);
                if (move == BURSTS && i % 2 == 0) card(m, px - 0.5f, py * 1.5f, pz * 1.5f, 0.35f * end * (0.5f + frac(t * 0.2f + i * 0.3f)), a, acc);
                else if (i % 2 == 1) card(m, px - 0.6f, py * 0.6f, pz * 0.6f, 0.24f * end, a, acc);
            }
            // two strands of the stuff wound round the flight line
            float from = Math.max(1.5f, x - 7);
            float open = 1 - smooth((t - 8) / 5);                                    // the coil that unwinds round the caster and stays a moment
            if (open > 0.05f) {
                for (int i = 0; i <= 13; i++) { float f = i / 13f, a = f * 7 - turn * 0.5f, r = (0.5f + 2.8f * ease((t - 1) / 7)) * big * (0.45f + 0.55f * f); PX[i] = 1.8f + 4.5f * f; PY[i] = sin(a) * r * (move == CRAWLS ? 0.35f : 1) - (move == CRAWLS ? 1.0f : 0); PZ[i] = cos(a) * r; PW[i] = (0.11f + 0.2f * f) * big * open; }
                trail(m, 14, t, open);
            }
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 13; i++) {
                    float f = i / 13f, px = mix(from, x, f); sway(px / len, t, len);
                    float back = x - px, oy0 = O[0] * 0.6f, oz0 = O[1] * 0.6f; wind(back, t, k, wide);
                    PX[i] = px; PY[i] = oy0 + O[0]; PZ[i] = oz0 + O[1]; sway(px / len, t, len); PW[i] = (0.14f + 0.36f * f) * big * end * beat(px / len, t);
                    if (move == CRAWLS) PY[i] = -1.25f + Math.abs(PY[i] - oy0) * 0.8f + (1 - clamp(back / 2)) * 1.25f;
                }
                trail(m, 14, t + k * 5, end);
            }
            if (move == DARTS) m.streak(SPARK, true, x, y, z, -5, 0, 0, 0.22f * end, alpha(pale, end), alpha(col, 0));
            if (move == PULSES) for (int k = 1; k < 4; k++) if (x - k * 2 > 2 && room(m, 150)) FlowSolids.hoop(m, x - k * 2, 0, 0, 1, 0, 0, wide * (0.7f + 0.5f * sin(t * 1.3f + k * 2)), 0.08f * end, 0.08f * end, 0, 14, col, pale, 1);
        }
        gather2(m, t);
    }
    /** Where a strand of the corkscrew lies {@code back} behind the head, strand {@code k}: each motion winds its own way. */
    private static void wind(float back, float t, int k, float wide) {
        float a = back * (move == SPIRALS ? 2.0f : move == ORBITS ? 0.45f : move == DARTS ? 0 : 1.05f) - t * 0.75f + k * PI, r = wide * clamp(back / 2.2f) * radius(back, t);
        if (move == DARTS) a += (int) (back * 1.3f) * 1.9f;                          // sharp corners
        O[0] = sin(a) * r; O[1] = cos(a) * r;
        if (move == SWEEPS) { O[0] *= 0.2f; O[1] *= 2.0f; }                          // a flat wide blade
        if (move == RISES) O[0] -= back * 0.42f;                                     // the tail comes up out of the ground
        if (move == FALLS) O[0] += back * 0.5f;                                      // it has come down from above
        if (move == DRIFTS) O[1] += 0.9f * sin(back * 0.8f - t * 0.4f) * clamp(back / 2);
    }
    private static float radius(float back, float t) {
        return switch (move) { case WHIPS -> 0.2f + back * 0.42f; case BURSTS -> 0.55f + 1.25f * Math.max(0, sin(back * 2.2f - t * 1.2f)); case PULSES -> 0.75f + 0.7f * sin(back * 1.6f - t * 0.9f); case DRIFTS -> 1.15f + 0.35f * sin(back * 0.7f + t * 0.3f); case RISES -> 0.6f + back * 0.11f; default -> 1; };
    }
    /** The small wind-up of a corkscrew: a turning cross of bodies and pictures at the hand. */
    private static void gather2(MagicMesh m, float t) {
        float k = clamp(t / 2.5f), gone = 1 - smooth((t - 3) / 3);
        if (gone <= 0.03f) return;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.6f, d = 1.75f - 0.45f * ease(k), y = Math.max(-1.3f, sin(a) * d), z = cos(a) * d;
            card(m, 1.8f, y, z, 0.42f * gone * ease(k * 2), a, i % 2 == 0 ? acc : pale);
            figure(m, friend, 1.8f, y * 0.65f, z * 0.65f, 0.55f * big * gone * ease(k * 2), 0, 0, a, t + i, col, false);
        }
    }

    // ------------------------------------------------------------------ on the ground and where it bursts
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        int form = spell % 6;
        if (form != NOVA && form != RAIN) return false;
        setup(spell / 6);
        cap = form == RAIN ? 1100 : 2180;
        if (t >= dur) return true;
        if (form == NOVA) nova(m, t * 24 / dur, r, 0);
        else rain(m, t * 14 / dur, r);
        return true;
    }

    /** Where an orb bursts: {@code p} 1.6 = the radius 4 the server hurts; the ground is one block lower. */
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        int form = spell % 6;
        if (form != NOVA && form != ORB_FORM) return false;
        setup(spell / 6);
        cap = 2180;
        if (t >= dur) return true;
        float k = t * 20 / dur;
        impact(m, 0, 0.6f, 0, -1, 0.95f * p * big, k / 17, k);
        nova(m, k * 24 / 20, 2.5f * p, -1);
        return true;
    }

    /** Bodies breaking out all round, to the radius {@code r}. {@code g} = the height of the ground. */
    private void nova(MagicMesh m, float t, float r, float g) {
        float go = clamp((t - 3) / 13), end = 1 - smooth((t - 18) / 5.8f), wind = ease(t / 3.5f);
        int n = fit(m, body, flora() ? 420 : 950, 14), pts = 28;
        float front = mix(2.4f, r * 0.96f, move == DRIFTS ? smooth(go) : ease(go * 1.15f));
        // the wind-up: a ring of pictures closing at the feet
        if (t < 6) for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.4f, d = mix(3.2f, 1.6f, wind); mat(m, cos(a) * d, g + 0.05f, sin(a) * d, 0.55f * (1 - smooth((t - 4) / 2)), a, acc); sprout(m, cos(a) * d, g, sin(a) * d, 0.8f * wind * (1 - smooth((t - 4) / 2)), t, i); }
        // the wall of stuff that runs out
        for (int i = 0; i <= pts; i++) {
            float a = i * TAU / pts + (move == SPIRALS || move == ORBITS || move == SWEEPS ? t * 0.22f : 0), lift = 0, out = 0, w = 0.27f;
            switch (move) {
                case RISES -> { lift = (0.5f + 0.5f * sin(i * 1.26f)) * 0.7f * ease(go * 1.5f); w = 0.24f; }
                case BURSTS -> out = (i % 3 - 1) * 0.55f;
                case CRAWLS -> out = 0.55f * sin(i * 1.7f + t * 0.6f);
                case SWEEPS -> w = 0.42f * (i / (float) pts);
                case DARTS -> out = i % 2 * 1.1f - 0.4f;
                case WHIPS -> { out = 0.6f * sin(a * 6 + t * 1.1f); lift = 0.45f + 0.45f * sin(a * 4 - t * 1.3f); }
                case DRIFTS -> lift = 0.7f * go + 0.35f * sin(a * 3 + t * 0.3f);
                case FALLS -> w = 0.2f + 0.25f * clamp(t / 8 - 0.6f);
                case PULSES -> w = 0.27f * (0.6f + Math.abs(sin(t * 0.9f)));
                default -> { }
            }
            float d = front + out;
            PX[i] = cos(a) * d; PY[i] = g + 0.35f + lift; PZ[i] = sin(a) * d; PW[i] = w * 1.35f * big * wind * end * (0.3f + 0.7f * clamp((front - 1.8f) / 3));
        }
        trail(m, pts + 1, t, end);
        if (flora()) for (int i = 0; i < 11; i++) {                               // the growths come up first, so they are never the part that is left out
            float a = (i + 0.3f) * TAU / 11, d = mix(2.2f, r * (i % 2 == 0 ? 0.92f : 0.66f), ease(go * 1.2f)), h = (2.1f + 0.9f * (i % 3 == 0 ? 1 : 0)) * ease((t - 2.5f - (i % 3)) / 5) * end * clamp((d - 1.2f) / 2.5f);
            growth(m, cos(a) * d, g, sin(a) * d, h, t, i);
        }
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, d, y, yaw, pitch = 0, roll = 0, s = 1.75f * big * ease((t - 2) / 3) * end;
            switch (move) {
                case RISES -> { d = r * (0.66f + 0.3f * (i % 2)); float k = ease((t - 3 - (i % 3) * 1.5f) / 9); y = -0.9f + 2.0f * k + 0.5f * (i % 2) * k; pitch = 1.3f; yaw = -a; s *= 0.55f + 0.35f * k; sprout(m, cos(a) * d, g, sin(a) * d, 1.1f * k * end, t, i); if (k > 0.05f) m.streak(FLAME, true, cos(a) * d, g, sin(a) * d, 0, y, 0, 0.3f * end, alpha(col, 0), alpha(col, end)); }
                case BURSTS -> { float k = ease(go * 1.35f - 0.1f * (i % 3)); d = 1.2f + (r - 1.2f) * k; y = 0.7f + (1.1f + 1.1f * (i % 2)) * sin(PI * clamp(go * 1.1f)); pitch = 1.0f - 2.0f * go; yaw = -a; roll = t * 0.6f + i; s *= 0.55f + 0.55f * k; m.streak(SPARK, true, cos(a) * d * 0.35f, g + 0.8f, sin(a) * d * 0.35f, cos(a) * d * 0.6f, y - 0.8f, sin(a) * d * 0.6f, 0.16f * end * (1 - go * 0.6f), alpha(col, 0), alpha(pale, end)); }
                case CRAWLS -> {
                    d = 1.3f + (r - 1.3f) * go; float aa = a + 0.3f * sin(d * 1.6f + i * 2); y = 0.55f + 0.2f * Math.abs(sin(d * 2.4f)); yaw = -aa - 0.4f * cos(d * 1.6f + i * 2);
                    if (i % 2 == 0) { for (int k = 0; k <= 9; k++) { float q = mix(1.2f, d, k / 9f), b = a + 0.3f * sin(q * 1.6f + i * 2); PX[k] = cos(b) * q; PZ[k] = sin(b) * q; PY[k] = g + 0.15f + 0.3f * Math.abs(sin(q * 2.4f - t * 0.3f)); PW[k] = (0.06f + 0.015f * k) * big * wind * end; } trail(m, 10, t + i, end); }
                    a = aa;
                }
                case SWEEPS -> {                                                    // a scythe of bodies that goes once round
                    float f = i / (float) n; a = f * 2.5f + ease((t - 2) / 16) * TAU * 1.05f; d = mix(1.6f, r, 0.35f + 0.65f * f) * (0.4f + 0.6f * ease(go * 1.5f)); y = 0.8f + 0.5f * f; yaw = -a - PI / 2; roll = -0.9f; s *= 0.6f + 0.75f * f;
                    m.streak(FLAME, true, cos(a - 0.85f) * d, y, sin(a - 0.85f) * d, cos(a) * d - cos(a - 0.85f) * d, 0, sin(a) * d - sin(a - 0.85f) * d, 0.34f * end * f, alpha(col, 0), alpha(pale, end));
                }
                case DARTS -> { float k = ease((t - 3 - (i % 4) * 2.2f) / 5); d = 1.3f + (r - 1.3f + 0.3f * (i % 3)) * k; y = 0.75f + 0.55f * (i % 2); yaw = -a; s *= k > 0 ? 1 : 0.35f; if (k > 0.02f && k < 0.995f) m.streak(SPARK, true, cos(a) * d, y, sin(a) * d, -cos(a) * 3, 0, -sin(a) * 3, 0.2f * end, alpha(pale, end), alpha(col, 0)); else if (k >= 0.995f) sprout(m, cos(a) * (d + 0.3f), g, sin(a) * (d + 0.3f), 0.9f * end, t, i); }
                case WHIPS -> {
                    a = i * TAU / n + 1.6f * ease(go) + 0.45f * sin(t * 0.75f + (i % 2) * PI); d = 1.3f + (r - 1.3f) * ease(go * 1.4f); y = 0.9f + 1.0f * Math.abs(sin(t * 0.55f + i)); yaw = -a - PI / 2 * cos(t * 0.75f + (i % 2) * PI);
                    if (i % 2 == 0) { for (int k = 0; k <= 9; k++) { float h = k / 9f, q = mix(1.1f, d, h), b = a - 1.1f * (1 - h) * cos(t * 0.75f) - 0.0f; PX[k] = cos(b) * q; PZ[k] = sin(b) * q; PY[k] = g + 0.3f + (y - 0.3f) * h * h + 0.5f * sin(h * 6 - t * 1.4f) * h; PW[k] = (0.2f - 0.012f * k) * big * wind * end; } trail(m, 10, t + i, end); }
                }
                case DRIFTS -> { d = 1.5f + (r - 1.5f) * smooth(go) * (0.6f + 0.4f * (i % 2)); a += 0.5f * go; y = 0.4f + (1.2f + 1.6f * rnd(i, 3)) * go + 0.35f * sin(t * 0.45f + i); yaw = -a + 0.8f * sin(t * 0.2f + i); roll = 0.5f * sin(t * 0.25f + i * 2); }
                case FALLS -> {
                    d = r * (0.6f + 0.36f * frac(i * 0.618f)); float k = clamp((t - 1.5f - (i % 4) * 1.6f) / 6); y = 0.65f + 6.5f * (1 - k * k); pitch = -1.45f; yaw = -a; s *= k > 0 ? 0.85f : 0;
                    mat(m, cos(a) * d, g + 0.05f, sin(a) * d, 0.8f * ease(t / 3) * end, i, acc);
                    if (k > 0 && k < 1) m.streak(SPARK, true, cos(a) * d, y, sin(a) * d, 0, 2.5f, 0, 0.18f, alpha(pale, 1), alpha(col, 0));
                    else if (k >= 1) { float h = clamp((t - 7.5f - (i % 4) * 1.6f) / 7); if (room(m, 90)) FlowSolids.ripple(m, cos(a) * d, g + 0.08f, sin(a) * d, 0, 1, 0, 2.0f, h, alpha(pale, 1)); for (int q = 0; q < 3; q++) sprout(m, cos(a) * d + cos(q * 2.1f + i) * 0.8f, g, sin(a) * d + sin(q * 2.1f + i) * 0.8f, 0.8f * (1 - h) + 0.3f * end, t, i + q); }
                }
                case SPIRALS -> {
                    float k = go; d = 1.3f + (r - 1.3f) * k * (0.45f + 0.55f * ((i % (n / 2 + 1)) / (float) (n / 2))); a = (i % 2) * PI + d * 0.78f + t * 0.16f + (i / 2) * 0.12f; y = 0.65f + 0.11f * d + 0.25f * sin(t * 0.5f + i); yaw = -a - PI / 2; roll = t * 0.4f + i;
                }
                case PULSES -> { int ring = i % 3; float k = clamp((t - 2 - ring * 4.5f) / 8); d = mix(1.4f, r, ease(k)); y = 0.9f + 0.6f * ring; yaw = -a; a += ring * 0.45f; s *= k <= 0 ? 0 : (1.3f - 0.5f * k) * (1 + 0.2f * sin(t * 1.8f)); if (i < 3 && k > 0 && k < 1) FlowSolids.hoop(m, 0, g + 0.12f + 0.12f * ring, 0, 0, 1, 0, d, 0.07f * (1 - k) + 0.02f, 0.07f * (1 - k) + 0.02f, 0, 30, col, pale, 1); }
                default -> {                                                        // two tilted rings of bodies that widen
                    int ring = i % 2; a = i * TAU / n + t * (ring == 0 ? 0.3f : -0.3f); d = 1.8f + (r - 1.8f) * smooth(go) * (ring == 0 ? 1 : 0.72f); y = 1.5f + sin(a) * 1.35f * (ring == 0 ? 1 : -1); yaw = -a - (ring == 0 ? PI / 2 : -PI / 2);
                    m.streak(FLAME, true, cos(a + (ring == 0 ? -0.6f : 0.6f)) * d, g + 1.5f + sin(a + (ring == 0 ? -0.6f : 0.6f)) * 1.35f * (ring == 0 ? 1 : -1), sin(a + (ring == 0 ? -0.6f : 0.6f)) * d, cos(a) * d - cos(a + (ring == 0 ? -0.6f : 0.6f)) * d, y - 1.5f - sin(a + (ring == 0 ? -0.6f : 0.6f)) * 1.35f * (ring == 0 ? 1 : -1), sin(a) * d - sin(a + (ring == 0 ? -0.6f : 0.6f)) * d, 0.09f * end, alpha(col, 0), alpha(pale, end));
                }
            }
            float x = cos(a) * d, z = sin(a) * d;
            s *= 0.3f + 0.7f * clamp((d - 1.6f) / 3.6f);                             // small while it is close to the caster
            figure(m, i % 3 == 2 ? friend : body, x, g + y, z, s, yaw, pitch, roll, t + i * 3, i % 3 == 2 ? acc : col, i % 3 == 0);
            if (i % 3 == 0) wrap(m, x, g + y, z, s * 1.1f, t + i, 4);
        }
        for (int i = 0; i < 12 && !flora(); i++) {
            float a = (i + 0.5f) * TAU / 12 + (move == SPIRALS || move == ORBITS || move == SWEEPS ? t * 0.14f : 0), d = front * 1.04f, h = (1.0f + 1.5f * go) * (0.6f + 0.4f * Math.abs(sin(i * 2.3f + t * 0.45f))) * big * ease((t - 3) / 4) * end;
            crest(m, cos(a) * d, g, sin(a) * d, h * clamp((d - 1.5f) / 3), cos(a), sin(a), t, i);
        }
        // the ground it leaves, and the edge of what it hurts
        ground(m, 0, g, 0, mix(1.6f, r, ease(go)), t, ease((t - 2) / 4) * end * 0.85f, 20, 3);
        FlowSolids.ripple(m, 0, g + 0.1f, 0, 0, 1, 0, r * 1.05f, clamp((t - 3) / 14), alpha(pale, 1));
        FlowSolids.sparks(m, 0, g + 1, 0, r, clamp((t - 3) / 16), 24, id, 0xFFFFFFFF, col);
    }

    /** One body that falls nine blocks and strikes, 14 ticks. Seven come down at once: under 1200 faces. {@code p} 1.8 = the radius it hurts. */
    private void rain(MagicMesh m, float t, float p) {
        float R = p * big * 1.12f, k = clamp(t / 5.5f), fall = move == DRIFTS ? k : k * k, end = 1 - smooth((t - 10.5f) / 3.4f);
        // where it will land
        if (t < 6) { for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.35f, d = R * (1.2f - 0.35f * k); mat(m, cos(a) * d, 0.05f, sin(a) * d, 0.55f, a, acc); card(m, cos(a) * d, 0.4f, sin(a) * d, 0.3f, a, col); }
            m.streak(RIBBON, true, 0, 0, 0, 0, 9, 0, 0.3f, alpha(col, 0.9f * (1 - k)), alpha(col, 0)); }
        float y = 9 * (1 - fall) + 0.9f, x = 0, z = 0, pitch = -PI / 2, yaw = 0, roll = t * 0.2f, s = 3.3f * big, h = 1 - fall;
        switch (move) {
            case SPIRALS -> { x = cos(t * 1.6f) * 1.5f * h; z = sin(t * 1.6f) * 1.5f * h; roll = t * 1.2f; }
            case DRIFTS -> { z = sin(t * 1.0f) * 1.3f * h; x = cos(t * 0.7f) * 0.6f * h; pitch = -1.0f; roll = 0.6f * sin(t * 0.8f); }
            case SWEEPS -> { z = 5.5f * h; y = 0.9f + 8 * sin(PI / 2 * h); pitch = -0.8f; yaw = -PI / 2; }
            case DARTS -> { z = (t < 2 ? 1.6f : t < 4 ? -1.6f : 0) * Math.min(1, h * 2); }
            case WHIPS -> z = sin(h * 7) * 1.8f * h;
            case PULSES -> s *= 1 + 0.3f * sin(t * 2.2f);
            case FALLS -> { s *= 1.3f; roll = 0; }
            case CRAWLS -> pitch = -1.2f;
            case RISES -> pitch = -PI / 2;
            case ORBITS -> roll = t * 0.5f;
            default -> { }
        }
        float body_ = 1 - smooth((t - 9.5f) / 3), e = (t - 5) / 9;
        if (e > 0) strike(m, R, e, t);
        if (body_ > 0.03f) {
            float stand = smooth((t - 5.5f) / 2) * (flora() ? -0.3f : 1.3f);
            figure(m, body, x, y + stand, z, s * body_ * ease(t / 1.2f + 0.3f), yaw, move == RISES && t > 5.5f ? PI / 2 : pitch, roll, t, col, true);
            wrap(m, x, y, z, s * body_, t, 4);
        }
        float leap = ease(e * 3.5f) * (1 - smooth((e - 0.6f) / 0.4f));
        if (e > 0 && leap > 0.03f) {                                            // what stands up from the strike, well over a head
            if (flora()) for (int i = 0; i < 4; i++) { float a = i * TAU / 3 + 0.5f, d = i == 0 ? 0 : R * 0.7f; growth(m, i == 0 ? 0 : cos(a) * d, 0, i == 0 ? 0 : sin(a) * d, (i == 0 ? 4.0f : 2.4f) * leap, t, i); }
            else for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f; crest(m, cos(a) * R * 0.45f, 0, sin(a) * R * 0.45f, (stuff == METAL || stuff == STONE ? 2.0f : 3.2f) * big * leap, cos(a), sin(a), t, i); }
        }
        // the streak of stuff above it
        float left = 1 - smooth((t - 5) / 3);
        if (left > 0.04f) {
            float length = 4.6f;
            for (int i = 0; i <= 9; i++) {
                float f = i / 9f, back = (1 - f) * length * (0.3f + 0.7f * k), q = h + back / 9;
                PX[i] = move == SPIRALS ? x + (cos(t * 1.6f - back) * 1.5f - cos(t * 1.6f) * 1.5f) * clamp(back) : mix(x, x * 1.6f, 1 - f);
                PZ[i] = move == SPIRALS ? z + (sin(t * 1.6f - back) * 1.5f - sin(t * 1.6f) * 1.5f) * clamp(back) : move == WHIPS ? sin(q * 7) * 1.8f * Math.min(1, q) : move == SWEEPS ? 5.5f * q : mix(z, z * 1.6f, 1 - f);
                PY[i] = y + 0.5f + (move == SWEEPS ? back * 0.5f : back);
                PW[i] = (0.1f + 0.42f * f) * big * left;
            }
            trail(m, 10, t, left);
        }
        if (move == ORBITS && body_ > 0.03f) for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 1.1f; figure(m, friend, x + cos(a) * 1.7f, y, z + sin(a) * 1.7f, 0.75f * body_, -a - PI / 2, 0, 0, t + i, acc, false); }
        else if (mixed && body_ > 0.03f) figure(m, friend, x, y + 1.6f, z, 1.1f * body_, 0, -PI / 2, -t * 0.3f, t, acc, false);
        // the strike
        if (e > 0) {
            ground(m, 0, 0, 0, R, t, ease(e * 3) * end, 10, id);
            switch (move) {
                case RISES -> { if (end > 0.03f) { float up = ease((t - 6) / 5); figure(m, friend, 0, 1.4f + 2.8f * up, 0, 1.5f * big * end, t * 0.3f, PI / 2, 0, t, acc, false); m.streak(FLAME, true, 0, 0, 0, 0, 1.4f + 2.8f * up, 0, 0.7f * end, alpha(col, end), alpha(pale, 0)); } }
                case CRAWLS -> { for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + id; for (int q = 0; q <= 7; q++) { float d = R * 1.5f * ease(e * 2) * q / 7f, b = a + 0.3f * sin(d * 2.5f + i); PX[q] = cos(b) * d; PZ[q] = sin(b) * d; PY[q] = 0.12f + 0.25f * Math.abs(sin(d * 3 - t * 0.4f)); PW[q] = (0.14f - 0.012f * q) * big * end; } trail(m, 8, t + i * 4, end); } }
                case BURSTS -> FlowSolids.sparks(m, 0, 0.8f, 0, R * 1.8f, e, 14, id + 4, 0xFFFFFFFF, col);
                case PULSES -> { for (int i = 0; i < 2; i++) FlowSolids.hoop(m, 0, 0.3f + 1.6f * clamp(e * 1.6f - 0.3f * i), 0, 0, 1, 0, R * 1.2f * ease(clamp(e * 1.6f - 0.3f * i)), 0.12f * end, 0.12f * end, 0, 18, col, pale, 1); }
                default -> { }
            }
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f, d = R * ease(e * 2) * 1.15f; figure(m, friend, cos(a) * d, 0.25f + 2.2f * sin(PI * clamp(e * 1.3f)) * (0.6f + 0.4f * (i % 2)), sin(a) * d, 0.65f * big * (1 - smooth((e - 0.55f) / 0.45f)), -a, 0.8f - 1.8f * e, e * 5 + i, t + i, i % 2 == 0 ? col : acc, false); }
        }
    }
    /** The hit of one raindrop of a magic: lighter than a whole impact, seven of them land at once. */
    private static void strike(MagicMesh m, float R, float e, float t) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e * 1.7f), left = 1 - smooth((e - 0.5f) / 0.5f);
        if (e < 0.4f) m.light(0, 0.6f, 0, R * (1 + 2 * e), col, 1 - e / 0.4f);
        if (e < 0.6f) { m.streak(SOFT, true, 0, 0, 0, 0, 6.5f, 0, R * 0.75f * (1 - e / 0.6f), alpha(col, 0.9f), alpha(col, 0)); m.streak(RIBBON, true, 0, 0, 0, 0, 5, 0, R * 0.3f * (1 - e / 0.6f), alpha(pale, 1), alpha(col, 0)); }
        FlowSolids.ripple(m, 0, 0.07f, 0, 0, 1, 0, R * 1.2f, e, alpha(pale, 0.9f));
        switch (stuff) {
            case FIRE -> { for (int i = 0; i < 5; i++) { float a = i * TAU / 5; FlowSoft.lump(m, cos(a) * R * 0.6f * o, 0.5f + (i % 2) * 0.9f * o, sin(a) * R * 0.6f * o, R * (i % 2 == 0 ? 0.42f : 0.3f) * left, 0.98f - 0.5f * e, col, i, t); } for (int i = 0; i < 8; i++) { float a = i * TAU / 8; m.streak(FLAME, true, cos(a) * R * o, 0, sin(a) * R * o, 0, R * 1.3f * left, 0, R * 0.25f, alpha(col, left), alpha(pale, 0)); } }
            case WET -> { FlowWet.dye(deep, col, 0xFFFFFFFF); FlowWet.crown(m, 0, 0.02f, 0, 0, 1, 0, R * 0.85f, R * 0.9f, e, 5, id, 1); }
            case CLOUD -> { for (int i = 0; i < 8; i++) { float a = i * TAU / 8, d = R * o * (i % 2 == 0 ? 0.85f : 0.4f); FlowSoft.heap(m, cos(a) * d, 0.4f + (i % 2) * R * 0.6f * o, sin(a) * d, R * 0.45f * left, 0.8f, blend(col, 0xFF3A3644, 0.35f), pale, i); } }
            case METAL, STONE -> {
                for (int i = 0; i < 8; i++) { float a = i * TAU / 8, h = R * ease(e * 3) * left * (i % 2 == 0 ? 1.4f : 0.8f); thorn(m, cos(a) * R * 0.25f, 0, sin(a) * R * 0.25f, cos(a) * h * 0.7f, h, sin(a) * h * 0.7f, R * 0.16f * left, deep, stuff == METAL ? 0xFFFFFFFF : blend(col, 0xFFE0D0B8, 0.3f)); }
                for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, d = R * o; if (stuff == STONE) FlowSolids.rock(m, cos(a) * d, 0.2f + R * sin(PI * clamp(e * 1.2f)), sin(a) * d, R * 0.16f * left, i + t * 0.4f, deep, blend(col, 0xFFD0C0A8, 0.3f)); else ingot(m, cos(a) * d, 0.2f + R * sin(PI * clamp(e * 1.2f)), sin(a) * d, R * 0.12f * left, a + t * 0.4f); }
                if (stuff == METAL) { FlowSolids.sparks(m, 0, 0.3f, 0, R * 1.4f, e, 14, id, 0xFFFFF8D0, 0xFFFF9030); m.sprite(SPARK, true, 0, 0.7f, 0, R * 1.3f * (1 - e), 0.4f, pale); }
                else for (int i = 0; i < 4; i++) { float a = i * PI / 2; FlowSoft.puff(m, cos(a) * R * o, 0.35f, sin(a) * R * o, R * 0.4f * left, 0xFF4A4038, 0xFFB8A890, 0.8f, i, t); }
            }
            case ICE -> { for (int i = 0; i < 8; i++) { float a = i * TAU / 8, h = R * ease(e * 3) * left * (i % 2 == 0 ? 1.45f : 0.85f); FlowSolids.crystal(m, cos(a) * R * 0.2f, 0, sin(a) * R * 0.2f, cos(a) * h * 0.65f, h, sin(a) * h * 0.65f, R * 0.17f * left, i, deep, pale, 1); } FlowSolids.sparks(m, 0, 0.5f, 0, R * 1.5f, e, 10, id, 0xFFFFFFFF, col); }
            case LIGHT -> { m.streak(RIBBON, true, 0, 0, 0, 0, 7, 0, R * 0.6f * left, alpha(col, left), alpha(col, 0)); for (int i = 0; i < 8; i++) { float a = i * TAU / 8; thorn(m, cos(a) * R * 0.2f, 0.1f, sin(a) * R * 0.2f, cos(a) * R * o * left, R * (i % 2 == 0 ? 1.2f : 0.55f) * left, sin(a) * R * o * left, R * 0.13f * left, col, 0xFFFFFFFF); } for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.4f; FlowSolids.arc(m, 0, 0.6f, 0, cos(a) * R * 1.2f * o, 0.1f, sin(a) * R * 1.2f * o, 7, R * 0.35f, R * 0.05f, i + (int) t, 1, left, deep, col, 0xFFFFFFFF); } }
            case DARK -> { m.orb(MOON, false, 0, 0.5f, 0, R * 0.6f * ease(e * 2.5f) * left, 0, 0xFF0A0412, EVEN, 12); for (int i = 0; i < 9; i++) { float a = i * TAU / 9; thorn(m, cos(a) * R * 0.3f * o, 0.1f, sin(a) * R * 0.3f * o, cos(a) * R * o * left, R * (i % 2 == 0 ? 1.7f : 0.8f) * ease(e * 3) * left, sin(a) * R * o * left, R * 0.18f * left, 0xFF0A0412, col); } }
            case GROW -> {
                for (int i = 0; i < 5; i++) {
                    float a = i * TAU / 5 + 0.3f;
                    for (int q = 0; q < 5; q++) { float f = q / 4f * ease(e * 2.4f), d = R * f, up = R * 1.6f * f * (1.2f - f); X[q] = cos(a) * d; Y[q] = up; Z[q] = sin(a) * d; W[q] = R * 0.12f * (1 - 0.7f * q / 4f) * left; }
                    float tx = X[4], ty = Y[4], tz = Z[4]; stem(m, 5, 5, blend(col, 0xFF241008, 0.65f), col, acc, 0, t);
                    figure(m, body == BLOSSOM ? BLOSSOM : LEAF, tx, ty, tz, R * 0.5f * left, -a, 0.6f, 0, t, i % 2 == 0 ? acc : col, false);
                }
            }
            case SILK -> {
                for (int i = 0; i < 5; i++) {
                    float a = i * TAU / 5 + 0.2f;
                    for (int q = 0; q <= 7; q++) {
                        float f = q / 7f, d = R * 1.1f * o * f, tw = f * 6 + i + t * 0.3f, w = R * 0.16f * left * sin(PI * (0.1f + 0.8f * f)), px = cos(a + f * 1.4f) * d, pz = sin(a + f * 1.4f) * d, py = 0.1f + R * 1.7f * sin(PI * f * 0.85f) * ease(e * 2);
                        int cc = blend(i % 2 == 0 ? deep : blend(acc, 0xFF0C0814, 0.45f), i % 2 == 0 ? col : acc, Math.abs(cos(tw)) * 1.2f);
                        m.node(px + cos(tw) * w, py, pz + sin(tw) * w, 0.4f, 0.4f, cc); m.node(px - cos(tw) * w, py, pz - sin(tw) * w, 0.4f, 0.4f, blend(cc, 0xFFFFFFFF, 0.35f));
                    }
                    m.net(MOON, false, 2);
                }
            }
            case MUSIC -> { for (int i = 0; i < 3; i++) { float f = clamp(e * 1.6f - 0.25f * i); if (f > 0 && f < 1) FlowSolids.hoop(m, 0, 0.3f + 0.7f * i, 0, 0, 1, 0, R * 1.3f * ease(f), R * 0.08f * (1 - f), R * 0.1f * (1 - f), 0, 18, i == 1 ? acc : col, pale, 1); } }
            default -> { for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + e * 3, d = R * 0.75f * o, py = 0.3f + e * R * (1 + (i % 3) * 0.5f); wisp(m, cos(a) * d, py, sin(a) * d, R * 0.3f * left, t, i); } }
        }
    }
}

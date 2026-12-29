package com.newuniverse.nusmp.vfx.client.follower;

import static com.newuniverse.nusmp.vfx.client.follower.BeastActs.*;

/**
 * How an animal on four legs moves: it walks and gallops foot by foot, leaps, swims, sits and lies down, does small things of its own while it stands, bites, strikes and flinches. One of these a follower on this client. {@link #tick} once
 * a tick with what the entity does, {@link #apply} once a frame: it adds the turns of the joints to a {@link FollowerLookPose}. The body is moved first, then every leg is bent so that its foot is where the ground is. Pure maths on what the
 * client already knows: no packet, nothing allocated after the constructor. Space of the sums: pixels, y up, z forward; an angle turns forward to up.
 */
public final class BeastMotion {
    /** Things it does while it stands about. */
    public static final int NONE = 0, LOOK = 1, SNIFF = 2, SHAKES = 3, STRETCH = 4, PAW = 5, HOWL = 6, WINGS = 7, SWEEP = 8;
    static final int[] LASTS = {0, 90, 80, 34, 70, 56, 76, 80, 60};
    private static final int[] WOLF = {LOOK, SNIFF, SHAKES, STRETCH, PAW, HOWL, LOOK, SNIFF}, DRAGON = {LOOK, WINGS, SWEEP, STRETCH, HOWL, SHAKES, PAW, LOOK};
    /** Strikes one after the other: over with the claws of the right, of the left, and the third of its kind (the wolf's blade across, the dragon's bite), then the dragon's tail. */
    public static final int STRIKE = 16;
    static final int SITS = 330, LIES = 900;
    private static final float TAU = (float) (Math.PI * 2);
    /** hind left, fore left, hind right, fore right: when each foot is lifted in a walk, and in a gallop (parts of a stride) */
    private static final float[] WALKS = {0f, 0.25f, 0.5f, 0.75f}, RUNS = {0f, 0.45f, 0.12f, 0.57f};
    private static final String[] LEG = {"leg_bl", "leg_fl", "leg_br", "leg_fr"};

    private final boolean dragon;
    private final int beast, rear, head, jaw, wingR, wingL, handR, handL, earR, earL;
    private final int[] neck, tail, upper = new int[4], low = new int[4], foot = new int[4];
    /** hip, knee and ankle of every leg, y and z; and the two places the trunk turns about */
    private final float[][] joint = new float[4][6];
    private final float hipY, hipZ, bendZ, foreY, foreZ;
    private final int kinds;

    private float phase, phase0, wag, wag0;
    private final float[] now = new float[11], was = new float[11], v = new float[11];
    private static final int WALK = 0, RUN = 1, AIR = 2, SWIM = 3, SIT = 4, LIE = 5, TURN = 6, RISE = 7, READY = 8, ASLEEP = 9, PLAY = 10;
    private int still, before, act, actAt = -999, next = 90, seen, strike = -999, blow, flinch = -999, clock;

    public BeastMotion(FollowerLookData d, int seed) {
        dragon = d.find("wing_r") >= 0;
        beast = d.find("beast"); rear = d.find("rear"); head = d.find("head"); jaw = d.find("jaw");
        wingR = d.find("wing_r"); wingL = d.find("wing_l"); handR = d.find("hand_r"); handL = d.find("hand_l"); earR = d.find("ear_r"); earL = d.find("ear_l");
        neck = dragon ? row(d, "neck_1", "neck_2", "neck_3", "neck_4", "neck_5", "neck_6") : row(d, "neck_1", "neck_2");
        tail = dragon ? row(d, "tail_1", "tail_2", "tail_3", "tail_4", "tail_5", "tail_6", "tail_7", "tail_8") : row(d, "tail", "tail_b", "tail_c", "tail_d");
        for (int i = 0; i < 4; i++) {
            upper[i] = d.find(LEG[i]); low[i] = d.find(LEG[i] + "_low"); foot[i] = d.find(LEG[i] + "_foot");
            int k = 0;
            for (int g : new int[]{upper[i], low[i], foot[i]}) { joint[i][k++] = y(d, g); joint[i][k++] = z(d, g); }
        }
        hipY = joint[0][0]; hipZ = joint[0][1]; foreY = joint[1][0]; foreZ = joint[1][1];
        bendZ = z(d, rear);
        kinds = dragon ? 4 : 3;
        seen = seed & 0xFFFF;
        next = 60 + (seen * 31 & 63);
    }
    private static int[] row(FollowerLookData d, String... names) { int[] out = new int[names.length]; for (int i = 0; i < out.length; i++) out[i] = d.find(names[i]); return out; }
    private static float y(FollowerLookData d, int g) { return 24f - d.groups[g].pivot[1] * 16f; }
    private static float z(FollowerLookData d, int g) { return -d.groups[g].pivot[2] * 16f; }

    /**
     * One tick of the entity.
     * @param moved blocks over the ground in this tick
     * @param up    blocks up in this tick
     * @param turned radians the body turned to its right
     * @param calm  nothing to do: it may play, sit and lie down
     */
    public void tick(float moved, float up, float turned, boolean ground, boolean water, boolean calm) {
        clock++;
        System.arraycopy(now, 0, was, 0, now.length);
        phase0 = phase;
        wag0 = wag;
        wag += dragon ? 1f / 46f : lerp(1f / 38f, 1f / 13f, now[WALK]);
        moved = Math.min(moved, 1f);
        boolean goes = moved > 0.012f, air = !ground && !water;
        ease(WALK, goes ? 1f : 0f, 0.25f);
        ease(RUN, clamp((moved - 0.17f) / 0.09f), 0.1f);
        ease(AIR, air ? 1f : 0f, air ? 0.22f : 0.25f);
        ease(SWIM, water ? 1f : 0f, 0.15f);
        ease(TURN, Math.max(-1f, Math.min(1f, turned * 5f)), 0.2f);
        ease(RISE, air ? Math.max(-1f, Math.min(1f, up * 3f)) : 0f, 0.35f);
        ease(READY, calm ? 0f : 1f, 0.12f);
        phase += water ? 0.045f + moved * 0.3f : moved / stride(now[RUN]);
        still = goes || !calm || air || water || clock - strike < STRIKE || clock - flinch < 10 ? 0 : still + 1;
        boolean lies = still > LIES, sits = !dragon && still > SITS && !lies;
        ease(SIT, sits ? 1f : 0f, sits ? 0.07f : 0.16f);
        ease(LIE, lies ? 1f : 0f, lies ? 0.05f : 0.14f);
        ease(ASLEEP, still > LIES + 90 ? 1f : 0f, still > LIES ? 0.04f : 0.16f);
        if (still == 0) next = Math.max(next, clock + 50);
        ease(PLAY, act != NONE && still > 0 ? 1f : 0f, still > 0 ? 0.5f : 0.22f);                              // what it did fades when it has something better to do
        if (act != NONE && (clock - actAt >= LASTS[act] || still == 0 && now[PLAY] == 0f)) act = NONE;
        boolean rests = now[SIT] + now[LIE] > 0.05f;                                                             // sitting it looks about and howls; lying down it sleeps
        if (still > 0 && act == NONE && clock >= next && (rests ? sits && now[SIT] == 1f : still < (dragon ? LIES : SITS) - 95)) {
            seen = seen * 25173 + 13849 & 0xFFFF;
            int one = (dragon ? DRAGON : WOLF)[seen >> 8 & 7];
            play(rests ? (seen & 0x300) == 0 ? HOWL : LOOK : one == before ? LOOK : one);
            before = act;
            next = clock + LASTS[act] + 45 + (seen & 63);
        }
    }
    /** Starts one of the small things now. */
    public void play(int what) { act = what; actAt = clock; }
    int doing() { return act; }
    /** It strikes at something: another way every time. */
    public void strike() { strike = clock; blow++; still = 0; }
    /** It was hurt. */
    public void flinch() { if (clock - flinch > 8) flinch = clock; still = 0; }
    /** Sits (from 331) or lies down (from 901) as if it had stood still so long. */
    public void rested(int ticks) { still = ticks; }

    private float stride(float run) { return dragon ? lerp(1.5f, 3.4f, run) : lerp(1.3f, 3.1f, run); }      // blocks from one print of a foot to its next
    private void ease(int i, float to, float by) { now[i] += (to - now[i]) * by; if (Math.abs(to - now[i]) < 0.002f) now[i] = to; }

    /** What the move that is being cast asks of the body ({@link BeastActs}). */
    private final float[] ask = new float[SIZE];
    private float[][] acts;
    private String casts;
    private float castAt, castLift, mouth;
    /** Before {@link #apply}: the move that is being cast (null: none), its tick, and how far its file lifts the body in blocks. */
    public void cast(String move, float t, float lift) {
        if (move == null) acts = null; else if (!move.equals(casts) || acts == null) acts = BeastActs.of(move);
        casts = move; castAt = t; castLift = lift;
    }
    /** Whether the turns that the file of the move has for its groups are left out: the body acts instead. */
    public boolean acts() { return acts != null; }
    /** The groups of an animal's body that {@link #apply} moves. */
    public static boolean owns(String group) { return OWN.matcher(group).matches(); }
    private static final java.util.regex.Pattern OWN = java.util.regex.Pattern.compile("beast|rear|head|jaw|(neck|wing|hand|leg|ear|tail)(?!_fang).*");
    /** How wide its mouth is open, in radians: the wolf lets go of its blade. */
    public float mouth() { return mouth; }

    /** @param free how much of the body the move that is being cast leaves alone, 0 to 1: walking feet keep walking under it */
    public void apply(FollowerLookPose p, float partial, float free) {
        java.util.Arrays.fill(ask, 0f);
        if (acts != null) BeastActs.at(acts, castAt, 1f - free, ask);
        boolean perched = "gleipnir_aurora_howl".equals(casts);                                                 // its magic puts a crag under it
        float flies = acts == null || perched ? 0f : smooth((castLift - 0.1f) / 0.4f), sinks = acts == null ? 0f : Math.max(0f, -castLift) * 16f;
        for (int i = 0; i < v.length; i++) v[i] = lerp(was[i], now[i], partial);
        float t = clock - 1 + partial, ph = lerp(phase0, phase, partial), land = (1f - v[AIR]) * (1f - v[SWIM]), go = v[WALK] * land, run = v[RUN], walk = go * (1f - run), gallop = go * run;
        float sit = v[SIT] * free, lie = v[LIE] * free, awake = 1f - Math.max(sit, lie), breath = (float) Math.sin(t / (dragon ? 13.4f : 9.5f));
        float a = act == NONE ? 0f : (t - actAt) / LASTS[act], on = act == NONE ? 0f : up(a, 0f, 0.2f, 0.78f, 1f) * free * v[PLAY];
        float sniff = act == SNIFF ? on : 0f, stretch = act == STRETCH ? on : 0f, howl = act == HOWL ? on : 0f, shake = act == SHAKES ? on : 0f, look = act == LOOK ? on : 0f, dig = act == PAW ? on : 0f, spread = act == WINGS ? on : 0f, sweep = act == SWEEP ? on : 0f;
        float hit = t - strike, hits = hit < STRIKE ? free : 0f, ouch = (t - flinch < 10 ? up((t - flinch) / 10f, 0f, 0.15f, 0.3f, 1f) : 0f) * free;
        int way = blow % kinds;
        float reach = up(hit / STRIKE, 0f, 0.18f, 0.4f, 1f) * hits;                                            // out at the third tick: the blow lands as it begins
        float claws = way < 2 ? reach : 0f, third = way == 2 ? reach : 0f, sting = way == 3 ? reach : 0f, side = way == 0 ? 1f : -1f;

        // ---- the trunk: how far the hips and the shoulders sink, and the bend between them
        float beat = (float) Math.sin(ph * TAU * 2f), leap = (float) Math.sin(ph * TAU), dip = dragon ? 1.25f : 1f;
        float ready = v[READY] * awake * (1f - go) * free, asleep = lie * v[ASLEEP];
        float hips = 0.35f * breath * awake * free + walk * (1.5f + 0.5f * beat) + gallop * (3f - 2f * leap) + 11.4f * sit + (dragon ? 12.5f : 13f) * lie + 1.6f * ouch + 2f * reach + 1.6f * ready + ask[HIPS];
        float fore = 0.5f * breath * free + walk * (1.5f - 0.5f * beat) + gallop * (3f + 2.4f * leap) + 0.4f * sit + (dragon ? 13f : 12.6f) * lie + (8.4f * stretch + 3.4f * sniff + 1.2f * dig) * dip + 2.4f * ouch + (3f * third - 5f * claws) + 4f * sting + 1.2f * ready + ask[FORE];
        float ahead = 2.6f * reach - 2.2f * ouch - 2.5f * stretch - 1.5f * sit + ask[AHEAD];
        float pitch = (float) Math.atan2(hips - fore, foreZ - hipZ) + 0.32f * v[RISE] * v[AIR] + 0.12f * v[SWIM];      // nose up is more than 0
        float bend = gallop * 0.13f * (float) Math.sin(ph * TAU + 0.6f) + 0.02f * breath * awake;
        float sway = walk * 0.05f * leap, lean = -v[TURN] * (0.05f + 0.1f * run) * land;
        // "beast" turns about its own pivot; the shift puts the hips where they belong
        float by = 24f, c = cos(pitch), s = sin(pitch), dy = hipY - by, dz = hipZ;
        float hy = hipY - hips, hz = hipZ + ahead;
        turn(p, beast, pitch, sway + ask[TWIST], lean);
        p.shift[beast * 3 + 1] += -(hy - (by + dy * c + dz * s)) / 16f;
        p.shift[beast * 3 + 2] += -(hz - (dz * c - dy * s)) / 16f;
        turn(p, rear, bend, -sway * 1.6f + 0.12f * v[TURN] * land - ask[TWIST] * 0.5f, (shake + ask[SHAKE]) * 0.16f * wave(t, 4.2f) + ask[TREMBLE] * 0.012f * wave(t, 2.3f));
        float spine = pitch + bend, ry = 21f - hipY, rz = bendZ - hipZ;                                        // the bend sits a little off the hips
        float by2 = hy + ry * c + rz * s, bz2 = hz + rz * c - ry * s, fy = foreY - 21f, fz = foreZ - bendZ;
        float sy = by2 + fy * cos(spine) + fz * sin(spine), sz = bz2 + fz * cos(spine) - fy * sin(spine);

        // ---- the feet
        for (int i = 0; i < 4; i++) {
            boolean front = (i & 1) == 1;
            float right = i >= 2 ? 1f : -1f, ay = joint[i][4], az = joint[i][5], roll = 0f, y = ay, z = az;
            float q = ph + lerp(WALKS[i], RUNS[i], run), duty = lerp(0.64f, 0.36f, run), half = stride(run) * 16f * duty / 2f, high = lerp(dragon ? 3.4f : 3f, dragon ? 7f : 6.4f, run);
            q -= (float) Math.floor(q);
            if (go > 0f) {
                float gz, gy = 0f, gr = 0f;
                if (q < duty) {                                                                                 // on the ground: straight back as fast as the ground goes; the heel comes up last
                    float k = q / duty, heel = smooth((k - 0.72f) / 0.28f);
                    gz = half * (1f - 2f * k); gr = 0.6f * heel; gy = 3.6f * heel * sin(0.6f);
                } else {                                                                                        // through the air: folded, then stretched to where it lands
                    float k = (q - duty) / (1f - duty), e = smooth(k);
                    gz = half * (2f * e - 1f); gy = high * sin((float) Math.PI * (float) Math.pow(k, 0.8)) + 2f * (1f - smooth(k * 3f)); gr = 0.6f * (1f - smooth(k * 1.6f)) + (front ? 0.7f : 0.45f) * sin((float) Math.PI * Math.min(1f, k * 1.25f)) - 0.18f * smooth((k - 0.7f) * 5f) * (1f - smooth((k - 0.9f) * 10f));
                }
                y += gy * go; z += (gz + (front ? 1.5f : 0f)) * go; roll += gr * go;
            }
            if (v[AIR] > 0f) {                                                                                  // a leap: stretched going up, drawn in at the top, reaching for the ground
                float w = v[AIR], r = v[RISE];
                y = lerp(y, ay + (hy - hipY) + (dragon ? 5f : 4f) + 3f * (front ? r : -r), w); z = lerp(z, az + (front ? 5f - 3f * r + 4f * Math.max(0, r) : -6f - 3f * r), w); roll = lerp(roll, front ? 0.7f : 0.9f, w);
            }
            if (v[SWIM] > 0f) {
                float w = v[SWIM], k = (ph + WALKS[i]) * TAU;
                y = lerp(y, ay + 3f + 2.6f * sin(k), w); z = lerp(z, az + 5f * cos(k), w); roll = lerp(roll, 0.5f + 0.4f * cos(k), w);
            }
            if (front) {
                y += 0.0f - 1.2f * lie; z += 9f * lie + 6.5f * stretch - 1.5f * sit + 1.2f * ouch;
                if (dig > 0f && right > 0f) { float k = (t - actAt) / 11f * TAU; y += dig * (2.2f + 2.6f * Math.max(0f, sin(k))); z += dig * (3f + 3.4f * cos(k)); roll += dig * 0.35f; }
                if (claws > 0f && right == side) { float k = clamp(hit / 7f); y += claws * (13f - 8f * k); z += claws * (13f + 2f * k); roll -= claws * (0.9f - 1.2f * k); turn(p, upper[i], 0f, right * claws * (0.5f - 1.0f * k), 0f); }
            } else {
                float fold = Math.max(sit, lie);
                y += (dragon ? -3.4f : -4.8f) * fold; z += (dragon ? 3.5f : 4.5f) * sit + (dragon ? 5f : 6f) * lie; roll -= (dragon ? 0.95f : 1.05f) * fold;
            }
            y += sinks;
            if (flies > 0f) { y = lerp(y, ay + (hy - hipY) + (front ? 7f : 3f), flies); z = lerp(z, az + (front ? 8f : -9f), flies); roll = lerp(roll, front ? 0.4f : 1.1f, flies); }
            if (front) {
                int k = right > 0f ? 0 : 1;
                float high2 = ask[UP_R + k];
                y += high2; z += ask[OUT_R + k]; roll += Math.min(1f, high2 / 12f) * 0.55f - Math.min(0.5f, ask[OUT_R + k] * 0.03f);
                if (ask[SIDE_R + k] != 0f) turn(p, upper[i], 0f, right * ask[SIDE_R + k], 0f);
            }
            float w = acts != null ? 1f : Math.max(free, Math.max(go, Math.max(v[AIR], v[SWIM])));
            leg(p, i, front ? sy : hy, front ? sz : hz, front ? spine : pitch, y, z, roll, w);
        }

        // ---- neck and head: level over whatever the trunk does
        float lift = -spine * 0.9f + 0.05f * breath * awake, headUp = 0f, yaw = -0.35f * v[TURN] * land, open = 0f;
        lift += gallop * (-0.32f - 0.1f * sin(ph * TAU + 2.2f)) + walk * 0.05f * sin(ph * TAU * 2f + 1f) - 0.16f * ready + 0.25f * v[SWIM];
        lift += -1.05f * sniff + 0.95f * howl + 0.3f * stretch - 0.35f * dig + 0.3f * ouch - 0.12f * sting - (dragon ? 1.75f : 0.75f) * asleep + 0.2f * claws;
        headUp += 0.5f * sniff + 0.25f * howl + 0.2f * ready + 0.3f * gallop + 0.3f * lie + (dragon ? 1.15f : 0.2f) * asleep;
        yaw += look * 0.95f * up2(a) + sniff * 0.25f * wave(t - actAt, 26f) + shake * 0.35f * wave(t, 4.2f) + ouch * 0.35f + spread * 0.3f * up2(a) + sweep * -0.5f;
        if (sit > 0f) yaw += sit * 0.5f * wave(t, 210f) * Math.abs(wave(t, 97f));
        if (third > 0f) { if (dragon) { lift += 0.35f * third * (1f - 3f * clamp((hit - 1f) / 3f)); headUp += 0.2f * third; } else { yaw += third * 1.15f * (1f - 2f * smooth((hit - 1f) / 5f)); lift -= 0.25f * third; } }
        lift += ask[LIFT]; headUp += ask[HEAD] + ask[TREMBLE] * 0.03f * wave(t, 2.9f); yaw += ask[YAW] + ask[SHAKE] * 0.35f * wave(t, 4.2f);
        for (int g : neck) turn(p, g, lift / neck.length, -yaw * 0.8f / neck.length, 0f);
        turn(p, head, headUp + (dragon ? 0.12f * third : 0f), -yaw * 0.35f, look * 0.22f * up2(a) + (shake + ask[SHAKE]) * 0.5f * wave(t - 0.8f, 4.2f));
        if (dragon) open = 0.55f * howl + 0.12f * ready + 0.2f * gallop * Math.max(0f, leap) + 0.5f * ouch + 0.15f * stretch + third * 0.95f * (1f - smooth((hit - 2f) / 2f)) + 0.35f * claws;
        else open = 0.1f * gallop + 0.12f * ouch;                                                              // the wolf has its blade between its teeth
        open += ask[JAW] * (1f + 0.06f * ask[TREMBLE] * wave(t, 3.1f)) * (dragon ? 1f : 0.8f);
        mouth = open;
        turn(p, jaw, -open, 0f, 0f);
        if (earR >= 0) {
            float back = 0.45f * gallop + 0.7f * ouch + 0.5f * reach + 0.3f * howl + 0.6f * Math.min(1f, ask[JAW]) + 0.4f * Math.min(1f, ask[TAIL] * 2f), flick = twitch(t, 131f), other = twitch(t + 57f, 173f);
            turn(p, earR, back + 0.4f * flick, 0.25f * look * up2(a), -0.3f * flick); turn(p, earL, back + 0.4f * other, 0.25f * look * up2(a), 0.3f * other);
        }

        // ---- the tail: up and streaming when it runs, wagging when it sits, round the feet when it lies
        int n = tail.length;
        float high = pitch * 0.85f + (dragon ? 0.12f : 0.42f) * gallop + 0.15f * go + 0.5f * stretch + 0.3f * ready * (dragon ? 0.4f : 0.7f) - 0.35f * ouch;
        high += ask[TAIL];
        high -= dragon ? 0.12f * lie : 0.35f * sit + 0.1f * lie;
        for (int i = 0; i < n; i++) {
            float at = (float) i / n, wag = (0.05f + 0.10f * go + 0.05f * (dragon ? 1f : 0f)) * (float) Math.sin((lerp(wag0, this.wag, partial) - i * (dragon ? 0.07f : 0.11f)) * TAU) + (dragon ? 0f : 0.24f * sit * wave(t - i * 1.6f, 17f));
            float curl = lie * (dragon ? 0.34f : i == 0 ? 0.75f : 0.3f) + sweep * (dragon ? 0.33f : 0.2f) * wave(t - actAt - i * 2f, 30f) - 0.16f * v[TURN] * land + third * 0.12f * (dragon ? 0f : 1f);
            curl += ask[CURL] * (dragon ? 0.3f : 0.38f);
            float whip = (sting + ask[STING]) * (i == 0 ? 0.95f : i == 1 ? 0.5f : i == 2 ? 0.3f : 0.17f);                                      // over its own back, like a scorpion's
            turn(p, tail[i], -(i == 0 ? high : high * 0.06f * (1f - at)) - whip + gallop * 0.07f * sin(ph * TAU - i * 0.8f), wag + curl, 0f);
        }

        // ---- the wings
        if (wingR >= 0) {
            float flap = v[AIR] * wave(t, 11f), late = v[AIR] * wave(t - 2.2f, 11f), wide = Math.max(Math.max(v[AIR], 0.42f * gallop), Math.max(0.95f * spread, Math.max(0.5f * howl, 0.4f * third + 0.55f * claws + 0.5f * sting)));
            wide = Math.max(wide, 0.35f * ouch) + ask[WIDE];
            float roll = -0.2f * lie + 0.55f * wide + 0.35f * v[AIR] - 0.75f * flap + 0.05f * breath * (1f - go) + 0.09f * gallop * leap + 0.03f * walk * beat + spread * 0.1f * wave(t, 9f) * up(a, 0.4f, 0.5f, 0.6f, 0.75f);
            roll -= ask[FLAP] + 0.25f * ask[WRAP];
            float fan = 0.32f * wide - 0.9f * ask[WRAP] + 0.25f * v[AIR] - 0.25f * lie, tip = 0.4f * wide + 0.2f * v[AIR] - 0.7f * late - 0.45f * ask[FLAP] - 0.5f * ask[WRAP] - 0.25f * lie;
            turn(p, wingR, 0.12f * flap, -fan, roll); turn(p, wingL, 0.12f * flap, fan, -roll);
            turn(p, handR, 0f, -0.3f * wide, tip); turn(p, handL, 0f, 0.3f * wide, -tip);
        }
    }

    /** Bends one leg so that its ankle is at (y, z). {@code trunk} = how far what it hangs on is pitched; {@code roll} = the paw's tip down. */
    private void leg(FollowerLookPose p, int i, float hy, float hz, float trunk, float y, float z, float roll, float w) {
        float[] j = joint[i];
        float ay = j[2] - j[0], az = j[3] - j[1], by = j[4] - j[2], bz = j[5] - j[3], l1 = (float) Math.hypot(ay, az), l2 = (float) Math.hypot(by, bz);
        float vy = y - hy, vz = z - hz, far = Math.max(Math.abs(l1 - l2) + 0.05f, Math.min(l1 + l2 - 0.03f, (float) Math.hypot(vy, vz)));
        float knee = Math.signum(ay * bz - az * by);                                                           // which way this knee bends
        float want = angle(vy, vz), first = want + knee * (float) Math.acos(Math.max(-1f, Math.min(1f, (l1 * l1 + far * far - l2 * l2) / (2f * l1 * far))));
        float ky = (float) Math.sin(first) * l1, kz = (float) Math.cos(first) * l1, ty = (float) Math.sin(want) * far - ky, tz = (float) Math.cos(want) * far - kz;
        float u = wrap(first - angle(ay, az)), k = wrap(angle(ty, tz) - angle(by, bz));
        turn(p, upper[i], (u - trunk) * w, 0f, 0f);
        turn(p, low[i], wrap(k - u) * w, 0f, 0f);
        turn(p, foot[i], (-k - roll) * w, 0f, 0f);
    }
    private static float angle(float y, float z) { return (float) Math.atan2(y, z); }
    private static float wrap(float a) { return a > Math.PI ? a - TAU : a < -Math.PI ? a + TAU : a; }

    /** x here is forward to up; a limb of the game (y down, forward -z) turns the other way round. */
    private static void turn(FollowerLookPose p, int g, float up, float yaw, float roll) { p.cast[g * 3] -= up; p.cast[g * 3 + 1] += yaw; p.cast[g * 3 + 2] += roll; }
    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private static float clamp(float x) { return Math.max(0f, Math.min(1f, x)); }
    private static float smooth(float x) { x = clamp(x); return x * x * (3f - 2f * x); }
    private static float sin(float x) { return (float) Math.sin(x); }
    private static float cos(float x) { return (float) Math.cos(x); }
    private static float wave(float t, float period) { return (float) Math.sin(t / period * TAU); }
    /** 0 to 1 from a to b, back to 0 from c to d */
    private static float up(float x, float a, float b, float c, float d) { return smooth((x - a) / (b - a)) * (1f - smooth((x - c) / (d - c))); }
    /** first one side, then the other */
    private static float up2(float a) { return up(a, 0f, 0.15f, 0.4f, 0.52f) - up(a, 0.45f, 0.6f, 0.82f, 1f); }
    private static float twitch(float t, float every) { float x = t % every; return x < 9f ? up(x / 9f, 0f, 0.3f, 0.45f, 1f) : 0f; }
}

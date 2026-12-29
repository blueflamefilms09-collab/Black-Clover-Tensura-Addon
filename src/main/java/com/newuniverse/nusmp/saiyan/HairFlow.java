package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.saiyan.StrandHair.Strand;

/**
 * Makes the strand hair flow: it whips up during a transformation, ripples while charging ki, streams back when the player runs or flies, lifts in a fall and settles softly. Pure maths, client
 * side only, nothing is sent over the network. Wiring in StrandHairModel.draw, in the loop over the strands (the two lines that set xRot and zRot now):
 * <pre>
 *   part.xRot = HairFlow.x(strand, i, seg, age, limb, loose, flow);      // was strand.bendAt(seg) + StrandHair.swayX(i, seg, age, limb, loose)
 *   part.zRot = HairFlow.z(strand, i, seg, age, loose, flow);            // was StrandHair.swayZ(i, seg, age, loose)
 * </pre>
 * flow = one {@link State} per drawn player (a map by entity id, emptied on logout and when the player is gone), {@code tick(...)} once per client tick, {@code at(partial)} when drawing.
 * With flow == null the hair moves exactly as before, so the setting "flowingHair = false" and the far model pass null.
 */
public final class HairFlow {
    private HairFlow() {}

    /** What the hair feels right now. wind 0..1 = ki rising from below; speed 0..1 = forward; turn -1..1 = the head turning; fall -1..1 = moving down (+) or up (-); flash 0..1 = the burst of a new form. */
    public record Flow(float wind, float speed, float turn, float fall, float flash) {}

    /** Springs, so the hair overshoots a little and settles: it feels like hair and not like a switch. */
    public static final class State {
        private final float[] now = new float[4], old = new float[4], vel = new float[4];
        private float flash, oldFlash;

        /**
         * Once per client tick.
         * @param ki       0 = calm, .25 = a form is on, .6 = charging ki or holding a Kamehameha, 1 = transforming
         * @param forward  blocks per tick along the body's facing (negative = backwards)
         * @param yawStep  degrees the head turned this tick
         * @param down     blocks per tick downwards
         * @param newForm  true on the one tick the form changes
         */
        public void tick(float ki, float forward, float yawStep, float down, boolean newForm) {
            float[] want = {clamp(ki, 0, 1), clamp(forward * 1.6F, -.4F, 1), clamp(yawStep / 25, -1, 1), clamp(down * .9F, -1, 1)};
            for (int i = 0; i < 4; i++) {
                old[i] = now[i];
                vel[i] = (vel[i] + ((Float.isFinite(want[i]) ? want[i] : 0) - now[i]) * .16F) * .74F;
                now[i] = clamp(now[i] + vel[i], -1.2F, 1.2F);
            }
            oldFlash = flash;
            flash = newForm ? 1 : flash * .88F < .01F ? 0 : flash * .88F;
        }

        public Flow at(float partial) {
            return new Flow(mix(0, partial), mix(1, partial), mix(2, partial), mix(3, partial), oldFlash + (flash - oldFlash) * partial);
        }
        private float mix(int i, float p) { return old[i] + (now[i] - old[i]) * p; }
    }

    /** Forward/backward bend of one piece, in radians (0 = as built). */
    public static float x(Strand s, int strand, int seg, float age, float limb, float loose, Flow f) {
        float calm = s.bendAt(seg) + StrandHair.swayX(strand, seg, age, limb, loose);
        if (f == null) return calm;
        float lean = s.lean(), front = (float) Math.cos(Math.toRadians(s.yaw())), tip = (seg + 1F) / s.segs(), soft = softness(s);
        float up = Math.max(0, f.wind + f.flash * .6F);
        // ki from below: short spikes stand up a bit, long hanging locks float far up. The root does most of it, the tips follow later (the wave below)
        float lift = seg == 0 ? -Math.min(lean, 150) * (lean > 106 ? .24F : .12F) * up : 0;
        // wind from the front: the front locks lie back over the head, the back locks stream out flat behind it
        float flat = seg == 0 ? (front > 0 ? -lean * .22F * front : (95 - lean) * .26F * -front) * f.speed : 0;
        float air = seg == 0 && lean > 60 ? -18 * soft * Math.max(0, f.fall) : 0;
        float wave = (float) Math.sin(age * (.35F + .25F * up) - seg * 1.1F + strand * 1.9F) * (2.2F + 5 * soft) * tip * Math.max(up, Math.abs(f.speed) * .7F);
        float bend = clamp(lift + flat + air, -75, 60) + clamp(wave, -11, 11);
        return calm + (float) Math.toRadians(seg == 0 ? clamp(lean + bend, -8, 172) - lean : bend);
    }

    /** Sideways bend of one piece, in radians. The hair lags behind a turning head. */
    public static float z(Strand s, int strand, int seg, float age, float loose, Flow f) {
        float calm = StrandHair.swayZ(strand, seg, age, loose);
        if (f == null) return calm;
        float soft = softness(s), tip = (seg + 1F) / s.segs(), up = Math.max(0, f.wind + f.flash * .6F);
        float wave = (float) Math.sin(age * (.29F + .2F * up) - seg * .9F + strand * 2.7F) * (1.8F + 4 * soft) * tip * Math.max(up, Math.abs(f.speed) * .5F);
        return calm + (float) Math.toRadians(clamp(f.turn * (4 + 14 * soft) * tip + wave, -24, 24));
    }

    /** Extra size of the whole hair: a short pop when a new form bursts out. Multiply it into the scale that draw() already takes. */
    public static float pop(Flow f) { return f == null ? 1 : 1 + .08F * f.flash; }

    /** 0 = a stiff short spike, 1 = a long loose lock. */
    private static float softness(Strand s) {
        float len = 0;
        for (int k = 0; k < s.segs(); k++) len += s.lenAt(k);
        return clamp((len - 7) / 16, .12F, 1);
    }
    private static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }
}

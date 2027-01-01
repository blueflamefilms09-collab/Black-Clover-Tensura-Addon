p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
i=s.index('    /** A point h of the way along a bent line'); j=s.index('    // ================================================================ Killing Kakara')
s=s[:i]+r'''    /** Where each limb is held (up, side) and where its whirlwind pulls to (up, side): wrists then ankles. */
    private static final float[] LIMB = {0.4f, 0.42f, 1.35f, 2.35f, 0.4f, -0.42f, 1.35f, -2.35f, -0.55f, 0.24f, -0.8f, 2.2f, -0.55f, -0.24f, -0.8f, -2.2f};
    private static void limbs(MagicMesh m, float t, float dur, float p) {
        float left = env(t, 2, dur, 10), ground = -1.05f;
        for (int i = 0; i < 4; i++) {
            float y = LIMB[i * 4] * p, z = LIMB[i * 4 + 1] * p, ay = LIMB[i * 4 + 2] * p, az = LIMB[i * 4 + 3] * p, grow = back((t - i * 1.2f) / 7), spin = t * 0.85f * (i % 2 == 0 ? 1 : -1) + i * 1.7f;
            if (grow <= 0) continue;
            float strain = 0.07f * sin(t * 0.9f + i * 2), dy = (ay - y) * grow, dz = (az - z) * grow, long_ = Math.max(1e-4f, len(0, dy, dz)), ey = dy / long_, ez = dz / long_;
            y += strain * ey; z += strain * ez;
            // a whirlwind lying outward from the limb: its point grips, its mouth pulls away
            for (int k = 0; k <= 8; k++) { float h = k / 8f; m.ring(long_ * h, (0.1f + 0.52f * h * (float) Math.sqrt(h)) * p, alpha(blend(GREEN, DARK, h), left * 0.55f * (1 - 0.75f * smooth((h - 0.65f) * 2.9f)))); }
            m.turned(SOFT, false, 0, y, z, 0, ey, ez, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int b = 0, nb = m.some(6, 4); b < nb; b++) {
                float h = (b + 0.7f) / nb, q = (0.15f + 0.6f * h * (float) Math.sqrt(h)) * p; int n = m.some(14, 8);
                for (int k = 0; k < n; k++) {
                    float f = k / (n - 1f), a = b * 2.4f - spin * 1.2f + f * 4.3f, at = long_ * clamp(h + 0.1f * (f - 0.5f)), u = cos(a) * q, v = sin(a) * q;      // two sides of the axis: x, and (y,z) turned a quarter
                    set(k, u, y + ey * at - ez * v, z + ez * at + ey * v, (0.06f + 0.12f * h) * p * sin(PI * clamp(f * 0.88f + 0.08f)), 1);
                }
                strip(m, n, 1, DARK, b % 2 == 0 ? MINT : GREEN, b % 2 == 0 ? EDGE : PALE, left);
            }
            // the cuff that shuts round the limb
            float shut = back((t - 3 - i * 1.2f) / 6), open = 1 + 1.6f * (1 - ease((t - 3 - i * 1.2f) / 6));
            if (shut > 0) {
                float q = 0.27f * p * open; int n = m.some(18, 10);
                for (int k = 0; k < n; k++) { float a = TAU * k / (n - 1) + spin, u = cos(a) * q, v = sin(a) * q; set(k, u, y - ez * v, z + ey * v, 0.1f * p, 1); }
                strip(m, n, 1, DARK, PALE, WHITE, left * clamp(shut));
            }
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f, q = (0.35f + 0.4f * rnd(i, 2)) * p; m.streak(RIBBON, true, cos(a) * q, ground + 2.6f * f * p, sin(a) * q, 0, 0.8f, 0, 0.045f, alpha(MINT, 0), alpha(EDGE, left * sin(PI * f))); }
        disc(m, 0, ground + 0.04f, 0, 0.5f * p, 1.1f * p * ease(t / 8), DEEP, MINT, 0.6f * left);
        if (t < 12) m.wave(0, ground + 0.1f, 0, 0, 1, 0, 2.8f * p, t / 12, PALE);
    }

'''+s[j:]
sub('R = 2.25f * p, snap = back(t / 4.5f), shut = 0.12f + 1.22f * snap', 'R = 2.25f * p, snap = back(t / 4.5f), shut = 0.12f + 1.08f * snap')
open(p,'w').write(s)

p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
# whirlwind: the one packet the server sends (to the foe) draws the swing and then the hold, so no second packet is needed
sub('            case 3 -> limbs(m, t, dur, p);\n', '')
sub('float left = env(t, 1, dur, 3), sw = ease(t / 3);', '''if (t > 6) {      // they take hold, and rise with the foe while it floats
            float a = t - 6, lift = a < 30 ? 0.042f * a : Math.max(0, 1.26f - 0.04f * (a - 30) * (a - 30));
            limbs(m, a, dur - 6, p, len, lift);
        }
        float left = env(t, 1, Math.min(dur, 12), 3), sw = ease(t / 3);''')
sub('float go = smooth(t / (dur - 1.5f));', 'if (left < 0.03f) return;\n        float go = smooth(t / 8.5f);')
sub('private static void limbs(MagicMesh m, float t, float dur, float p) {\n        float left = env(t, 2, dur, 10), ground = -1.05f;', 'private static void limbs(MagicMesh m, float t, float dur, float p, float x, float lift) {\n        float left = env(t, 2, dur, 10), ground = -1.05f;')
sub('float y = LIMB[i * 4] * p, z', 'float y = LIMB[i * 4] * p + lift, z')
sub('ay = LIMB[i * 4 + 2] * p, az', 'ay = LIMB[i * 4 + 2] * p + lift, az')
sub('m.ring(long_ * h,', 'm.ring(long_ * h,')
sub('m.turned(SOFT, false, 0, y, z, 0, ey, ez, 14,', 'm.turned(SOFT, false, x, y, z, 0, ey, ez, 14,')
sub('set(k, u, y + ey * at - ez * v,', 'set(k, x + u, y + ey * at - ez * v,')
sub('set(k, u, y - ez * v, z + ey * v,', 'set(k, x + u, y - ez * v, z + ey * v,')
sub('m.streak(RIBBON, true, cos(a) * q, ground + 2.6f * f * p, sin(a) * q,', 'm.streak(RIBBON, true, x + cos(a) * q, ground + 2.6f * f * p, sin(a) * q,')
sub('disc(m, 0, ground + 0.04f, 0, 0.5f * p,', 'disc(m, x, ground + 0.04f, 0, 0.5f * p,')
sub('m.wave(0, ground + 0.1f, 0, 0, 1, 0, 2.8f * p, t / 12, PALE);', 'm.wave(x, ground + 0.1f, 0, 0, 1, 0, 2.8f * p, t / 12, PALE);')
# photon: the point runs with the bolt
sub('float x = Math.min(len - 0.2f, 3.2f + 1.6f * t), left', 'float x = Math.min(len - 0.2f, Math.max(2.6f, 0.8f + 1.6f * t)), left')
sub('born = (at - 3.2f) / 1.6f, a = clamp', 'born = (at - 0.8f) / 1.6f, a = clamp')
open(p,'w').write(s)

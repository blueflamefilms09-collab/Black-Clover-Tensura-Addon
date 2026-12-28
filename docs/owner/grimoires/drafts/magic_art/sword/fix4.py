s = open('SwordSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:70], s.count(a)); s = s.replace(a, b)
rep("sword(m, KING, x, y, 0, sin(a), cos(a), 0, 0, size", "sword(m, KING, x, y, 0, sin(a), cos(a), 0, PI / 2 * fall, size")
rep("y = mix(2.3f + 0.3f * lift, GROUND + 0.3f, fall);", "y = mix(2.3f + 0.3f * lift, GROUND + 0.9f * s, fall);")
# nothing may linger at the end
rep("if (high > 0.1f) for (int side", "if (high > 0.1f && out > 0.02f) for (int side")
rep("0.34f * s * out + 0.02f, 0.26f * s * out, 0.55f, 0.5f, 4, 0.78f, AMBER, WHITE, 1);", "0.34f * s * out + 0.02f, 0.26f * s * out, 0.55f, 0.5f, 4, 0.78f, AMBER, WHITE, out);")
rep("            point3(m, c * 0.55f * s, floor - 0.1f,", "            if (left > 0.02f) point3(m, c * 0.55f * s, floor - 0.1f,")
# casts start clear of the eyes
rep("float k = t / dur, x = Math.max(0.9f, L * k), size = ease(t / 2.5f), left = 1 - smooth((k - 0.78f) / 0.22f);", "float k = t / dur, x = Math.max(2.0f, L * k), size = ease(t / 2.5f), left = 1 - smooth((k - 0.78f) / 0.22f);")
rep("1.4f * s * size, -Math.min(x, 3.2f * s), 0, 0, 0.07f * s,", "1.4f * s * size, -Math.min(x, 3.6f * s), 0, 0, 0.14f * s,")
rep("float x = Math.max(0.9f, L * t / dur), roll", "float x = Math.max(2.0f, L * t / dur), roll")
# light edge: the two threads open outward behind it, so it shows past the caster
rep("r = half * 0.75f * (1 - 0.6f * f); m.point(back - f * tail,", "r = half * 0.75f * (1 + 0.8f * f); m.point(back - f * tail,")
# origin: heavier standing cut
rep("3.0f * s * open * uz, 0.19f * s * out, GOLD, out);", "3.0f * s * open * uz, 0.32f * s * out, GOLD, out);")
# destroyer: seen from the first tick
rep("        if (made > 0) { PaintFigure.rest(); DESTROY", "        glint(m, x, y, z, 1.1f * s, t * 0.3f, GOLD, 1 - smooth((t - 3) / 5));\n        for (int i = 0; i <= 24; i++) { float b = i * TAU / 24, q = R * ease(t / 3); m.point(cos(b) * q, 0.06f, sin(b) * q, 0.07f * s, alpha(i % 6 < 3 ? PALE : GOLD, 1 - smooth((t - dur * 0.4f) / (dur * 0.2f)))); }\n        m.ribbon(RIBBON, false, 3, -t * 0.03f);\n        if (made > 0) { PaintFigure.rest(); DESTROY")
# storm: a little less crowding
rep("0.5f * lead, 0.038f * s, tone(1 - gone, WHITE));", "0.5f * lead, 0.033f * s, tone(1 - gone, WHITE));")
open('SwordSpells.java', 'w').write(s)

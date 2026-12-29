import numpy as np
from PIL import Image

f=open('HqLightning.java').read()
def r(a,b,n=1):
    global f
    assert a in f,a[:90]; f=f.replace(a,b,n)
r("bw[i] = 0.11f * k0 * (0.15f + 0.85f * f) * (first","bw[i] = 0.17f * k0 * (0.15f + 0.85f * f) * (first")
r("w = (o == 0 ? 0.44f : 0.30f) * k0 * s;","w = (o == 0 ? 0.62f : 0.42f) * k0 * s;"); r("bw[i] = 0.085f * k0 * (0.2f + 1.3f * sin(","bw[i] = 0.12f * k0 * (0.2f + 1.3f * sin(")
r("if (t < 6) bolt(m, first ? 2.2f : 0.4f, low","if (t > 1.6f && t < 6) bolt(m, first ? 2.2f : 0.4f, low")
r("if (t > 5) { sparks(m, 0, 1, 0, 2.6f, (t - 5) / 10","if (t > 5 && !first) { sparks(m, 0, 1, 0, 2.6f, (t - 5) / 10")
pass; f=f.replace("0.030f * Math.min(reach, 5)","(real ? 0.016f : 0.030f) * Math.min(reach, 5)")
r("alpha(blend(DUST, EARTH, q), 0.72f","alpha(blend(real ? 0xFF56606E : DUST, EARTH, real ? 0 : q), 0.72f")
r("diadem(m, y, 4.4f, 3.2f, born,","thin = true; diadem(m, y, 4.4f, 3.2f, born,"); r("thin = t < 5; float g = 0.03f, s = p / 4","thin = true; float g = 0.03f, s = p / 4")
r('q = 0.34f * k0 * s * f; bx[i] = X - 1.0f * f;','q = 0.34f * k0 * s * f * (first ? clamp(X / 9) : 1); bx[i] = X - 1.0f * f;')
open('HqLightning.java','w').write(f)

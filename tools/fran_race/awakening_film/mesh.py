"""Writes cat/ThunderMesh.java from the followers' MagicMesh.java. python3 mesh.py <repo root>"""
import sys
s = open(sys.argv[1] + "/src/main/java/com/newuniverse/nusmp/vfx/client/follower/MagicMesh.java").read()
def r(a, b):
    global s
    assert a in s, "MagicMesh changed: " + a
    s = s.replace(a, b, 1)
r("package com.newuniverse.nusmp.vfx.client.follower;", "package cat;"); s = s.replace("MagicMesh", "ThunderMesh").replace("FollowerFxMesh.MARKS * 3", "24")
r('"magic_crown", "magic_silk"', '"magic_crown", "magic_silk", "thunder_sigil", "thunder_fur", "thunder_stripe", "thunder_bolt", "thunder_tuft"')
r("CROWN = 32, SILK = 33", "CROWN = 32, SILK = 33, SIGIL = 34, FUR = 35, STRIPE = 36, BOLT = 37, TUFT = 38")
r("return tex == MOON || tex == MOON_FACE", "return tex == MOON || tex == MOON_FACE || tex == FUR")
r("    private void raw(int t,", """    /** One free face: four corners x, y, z, u, v in {@code q} and their colours. */
    public void face(int t, boolean light, float[] q, int[] c) { raw(t, light, q[0], q[1], q[2], q[5], q[6], q[7], q[10], q[11], q[12], q[15], q[16], q[17], q[3], q[4], q[8], q[9], q[13], q[14], q[18], q[19], c[0], c[1], c[2], c[3]); }

    private void raw(int t,""")
open("cat/ThunderMesh.java", "w").write(s)

package com.newuniverse.nusmp.vfx.client.avatar;

import com.newuniverse.nusmp.skill.avatarpath.AvatarShow;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The seven avatar effects: under the limit of faces and bodies at every moment, no broken corner, and every real body whole, on its feet and in the game's own pose again when the effect ends. */
class AvatarScenesTest {
    private static AvatarCast cast(int kind, float z, float rise, int others) {
        AvatarCast c = new AvatarCast(kind, z, rise);
        c.others = kind == AvatarCast.PROJECT ? 0 : kind <= AvatarCast.SWAP ? 1 : others;
        return c;
    }

    private static void stand(AvatarCast c, float t) {
        for (int i = -1; i < c.others; i++) {
            Actor a = i < 0 ? c.main : c.other[i];
            float g = 6.2832f * i / 5 + 0.63f;
            boolean first = i < 0 != (c.kind == AvatarCast.SWAP);
            if (c.kind == AvatarCast.LEGION && i >= 0) a.at((float) Math.sin((i - 2) * 0.5f) * 5, 0, (float) Math.cos((i - 2) * 0.5f) * 5, 3.14f, 0.94f);
            else if (c.kind >= AvatarCast.CONVERGE && i >= 0) a.at((float) Math.sin(g) * 3.5f, 0, (float) Math.cos(g) * 3.5f, g + 3.14f, 0.94f);
            else a.at(0, first ? 0 : c.rise, first ? 0 : c.z, first ? 0 : 3.14f, 0.94f);
            c.act(i, t);
        }
    }

    private static int most(int kind, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0, bodies = 0;
        for (float[] w : new float[][]{{4.2f, 0, 5}, {1.5f, 0, 1}, {20, 9, 3}, {6, -4, 0}}) for (float[] e : new float[][]{{6.6f, 4.6f, 11}, {0.4f, 1.6f, -3}, {-9, 14, 2}, {0.1f, 1.6f, 0.1f}}) {
            AvatarCast c = cast(kind, w[0], w[1], (int) w[2]);
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            for (float t = 0; t <= AvatarShow.FILMED[kind]; t += 0.75f) {
                m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
                stand(c, t);
                c.lights(t);
                AvatarScenes.play(m, t, c);
                most = Math.max(most, m.quads());
                bodies = Math.max(bodies, c.count);
                for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError(AvatarShow.NAMES.get(kind) + " at " + t + ": " + m.pos[i]);
            }
        }
        assertTrue(bodies > 0 && bodies < AvatarCast.LIGHTS, AvatarShow.NAMES.get(kind) + " bodies " + bodies);
        return most;
    }

    @Test
    void facesStayUnderTheLimit() {
        for (int k = 0; k < 7; k++) {
            int near = most(k, 1), far = most(k, 0.25f);
            System.out.println(AvatarShow.NAMES.get(k) + " " + near + " far " + far);
            assertTrue(near > 300 && near < MagicMesh.MAX_QUADS, AvatarShow.NAMES.get(k) + " " + near);
            assertTrue(far < near && far <= 1600, AvatarShow.NAMES.get(k) + " far " + far);
        }
    }

    @Test
    void everyBodyIsItselfAgainAtTheEnd() {
        for (int k = 0; k < 7; k++) {
            AvatarCast c = cast(k, 5, 1, 5);
            stand(c, AvatarShow.FILMED[k]);
            assertTrue(c.main.plain(), AvatarShow.NAMES.get(k));
            for (int i = 0; i < c.others; i++) assertTrue(k == AvatarCast.GOD || c.other[i].plain(), AvatarShow.NAMES.get(k) + " " + i);
            stand(c, 0);
            assertTrue(c.main.hi <= 0 || c.main.lift < 0.001f);
        }
    }

    @Test
    void thePicturesAreThere() {
        assertEquals("magic_weave", MagicMesh.NAMES[MagicMesh.WEAVE]);
        assertEquals("magic_sigil_loom", MagicMesh.NAMES[MagicMesh.SIGIL_LOOM]);
        for (int i = MagicMesh.SIGIL_LOOM; i <= MagicMesh.WEAVE; i++) assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/particle/" + MagicMesh.NAMES[i] + ".png")), MagicMesh.NAMES[i]);
        assertEquals(7, AvatarShow.NAMES.size());
    }
}

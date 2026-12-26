package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.visual.SandClock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Vector3f;

import java.util.List;

/**
 * The running sand of a mesh with a {@code sand <slices> <first height> <slice height> <run ticks> <flip ticks>} line (tools/blender/relic_redo.py). Layers 3.. are the slices of bulb A counted
 * from the neck, then those of bulb B, then the falling stream. One solid and one light pass over about 370 quads; nothing is allocated and nothing is sent by the server.
 */
final class HourglassSand {
    private static final Vector3f POS = new Vector3f(), NORMAL = new Vector3f();
    private final int slices;
    private final float lo, size;
    private final SandClock clock;

    HourglassSand(String[] v) {
        slices = Integer.parseInt(v[1]);
        lo = Float.parseFloat(v[2]);
        size = Float.parseFloat(v[3]);
        clock = new SandClock(Float.parseFloat(v[4]), Float.parseFloat(v[5]));
    }

    float angle(float time) { return clock.angle(time); }

    void draw(List<WeaponUpgrade.Orbit> groups, WeaponRenderer.Mesh mesh, PoseStack.Pose p, MultiBufferSource buffers, int light, int overlay, float time, boolean glow) {
        emit(groups, p, buffers.getBuffer(RenderType.entityCutout(mesh.tex)), 255, light, overlay, time);
        if (glow && mesh.glowTex != null) emit(groups, p, buffers.getBuffer(SafeAdditive.additive(mesh.glowTex)), 200, 0xF000F0, OverlayTexture.NO_OVERLAY, time);
    }

    private void emit(List<WeaponUpgrade.Orbit> groups, PoseStack.Pose p, VertexConsumer vc, int c, int light, int overlay, float time) {
        boolean turned = clock.turned(time);
        float gone = clock.gone(time), full = slices * (1f - gone);
        for (int g = 0; g < groups.size(); g++) {
            WeaponUpgrade.Orbit o = groups.get(g);
            int n = o.layer - 3;
            boolean stream = n >= 2 * slices, b = !stream && n >= slices;
            if (stream && (gone <= 0f || gone >= 1f)) continue;
            int k = n % slices;
            if (!stream && SandClock.height(lo, k, lo, size, full, b == turned) < 0f) continue;
            for (int i = 0; i < o.verts.size(); i++) {
                float[] v = o.verts.get(i);
                float x = v[0], y = v[1], nx = v[5], ny = v[6];
                if (stream) {
                    y = Math.max(y, -(lo + full * size) - 0.2f);                     // down to the top of the heap
                    if (turned) { x = -x; y = -y; nx = -nx; ny = -ny; }
                } else {
                    y = b ? -SandClock.height(-y, k, lo, size, full, turned) : SandClock.height(y, k, lo, size, full, !turned);
                }
                p.pose().transformPosition(x, y, v[2], POS);
                p.normal().transform(nx, ny, v[7], NORMAL).normalize();
                vc.addVertex(POS.x, POS.y, POS.z).setColor(c, c, c, 255).setUv(v[3] / 128f, v[4] / 128f).setOverlay(overlay).setLight(light).setNormal(NORMAL.x, NORMAL.y, NORMAL.z);
            }
        }
    }
}

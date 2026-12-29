package com.newuniverse.nusmp.client.sharingan;

import com.newuniverse.nusmp.skill.FeelNet;
import com.newuniverse.nusmp.vfx.client.VfxShake;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client side of {@link FeelNet}: camera shake through the existing VfxShake, and a short field-of-view pinch that eases back. No allocation per frame. */
public final class FeelClient {
    private FeelClient() {}

    private static float pinch;
    private static int left, total;

    public static void init(IEventBus modBus) {
        FeelNet.client = p -> {
            var pl = Minecraft.getInstance().player;
            if (pl == null) return;
            Vec3 at = new Vec3(p.x(), p.y(), p.z());
            VfxShake.add(at, p.power() / 10f, Math.max(1, p.ticks()));
            double d = pl.position().distanceTo(at);
            float f = (float) Math.max(0.0, 1.0 - d / 48.0) * p.pinch() / 10f;
            if (f > pinch * (left / (float) Math.max(1, total))) { pinch = f; left = total = Math.max(1, p.ticks()); }
        };
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { if (left > 0) left--; });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> { if (left > 0) e.setFOV(e.getFOV() - pinch * left / total); });
    }
}

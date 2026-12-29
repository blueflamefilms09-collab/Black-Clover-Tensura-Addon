package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxShake;
import net.minecraft.client.Minecraft;

/**
 * What the screen does when a spell with a drawing of its own strikes ({@link MagicArt#blow}): it darkens by at most a quarter for eight ticks and shakes a little. Never a flash of light, at most once in
 * {@link #PAUSE} ticks, less with the distance. {@code newLooks.screenEffects} off = nothing. Render thread only.
 */
public final class MagicScreen {
    private MagicScreen() {}

    static final int TICKS = MagicArts.DARK_TICKS, PAUSE = 20;
    static final float REACH = 24;
    private static volatile boolean on = true;
    private static long since = -1000;
    private static float strength;

    /** Written by the client config only. */
    public static void set(boolean value) { on = value; MirrorSpells.GLARE = value ? 1 : 0; ExplosionSpells.flash = value; }

    public static void tick(VfxInstance inst) {
        if (SpellArts.row(inst.payload.seed()) == null) return;
        int row = SpellLooks.look(inst.payload.seed()) - SpellLooks.COUNT;
        ScreenColours two = ColourSwitch.on() ? MagicArts.colours(row, inst.duration) : null;
        if (two != null && inst.age() == Math.max(1, Math.round(two.at()))) ColourSwitch.start(two, inst.payload.from(), inst.payload.to());
        float blow = on ? MagicArts.blow(row, inst.duration) : -1;
        if (blow < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        int hit = Math.max(1, Math.round(blow));
        if (inst.age() == hit) VfxShake.add(inst.payload.to(), 0.6f, TICKS);
        if (two != null || ColourSwitch.playing()) return;                                // one change of the light at a time: no flicker
        long now = mc.level.getGameTime();
        if (inst.age() != Math.max(1, hit - TICKS / 2) || now >= since && now - since < PAUSE) return;
        float k = 1 - (float) mc.player.position().distanceTo(inst.payload.to()) / REACH;
        if (k > 0) { since = now; strength = Math.min(1, 2 * k); }
    }

    public static void darken(float partial) {
        var level = Minecraft.getInstance().level;
        if (!on || level == null) return;
        float d = MagicArts.dark(level.getGameTime() - since + partial, strength);
        if (d > 0.01f) ThunderFlow.veil(d);
    }

    public static void clear() { since = -1000; }
}

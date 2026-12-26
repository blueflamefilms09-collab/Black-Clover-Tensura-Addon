package com.newuniverse.nusmp.client.gacha.menu;

import com.newuniverse.nusmp.client.gacha.GachaStarConfig;
import com.newuniverse.nusmp.client.music.ThemedMusicEngine;
import com.newuniverse.nusmp.client.nameless.hall.HallScreen;
import com.newuniverse.nusmp.client.music.ThemedMusicInstance;
import com.newuniverse.nusmp.gacha.GachaNet;
import com.newuniverse.nusmp.sound.NUSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The sounds of the Gacha and of Veldanava's hall: soft cues and one quiet loop of music, only for the player who has the menu open, each with its own off / quiet / on button in the menu. The music also follows the game's Music slider. */
public final class GachaSounds {
    private GachaSounds() {}

    private static final float[] CUE = {0, .4f, .85f}, MUSIC = {0, .22f, .55f};
    private static ThemedMusicInstance music;
    private static boolean hall;                // whose music is playing
    private static float level;
    private static long ticks;

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
        NeoForge.EVENT_BUS.addListener((SelectMusicEvent e) -> { if (music != null) e.setMusic(null); });
    }

    static void cue(String name, float pitch) { play(NUSounds.GACHA.get(name), pitch, CUE[GachaStarConfig.sounds()]); }
    public static void hall(String name, float pitch) { play(NUSounds.HALL.get(name), pitch, CUE[GachaStarConfig.hallSounds()]); }
    private static void play(java.util.function.Supplier<net.minecraft.sounds.SoundEvent> ev, float pitch, float v) {
        if (v > 0 && ev != null) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ev.get(), pitch, v));
    }
    /** The win of the best result of a roll made without the menu. */
    public static void best(GachaNet.Reveal r) { cue(GachaWish.win(r.results().stream().mapToInt(GachaNet.Result::rarity).max().orElse(0)).name(), 1); }

    /** Music on while the menu is open: fades in and out over a second and makes room for itself. */
    private static void tick() {
        Minecraft mc = Minecraft.getInstance(); boolean here = mc.screen instanceof HallScreen, open = mc.level != null && (here || mc.screen instanceof GachaMenuScreen) && mc.options.getSoundSourceVolume(SoundSource.MUSIC) > 0;
        float want = !open || music != null && here != hall ? 0 : MUSIC[here ? GachaStarConfig.hallMusic() : GachaStarConfig.music()];
        if (music == null && want <= 0) return;
        ticks++;
        if (music == null || !mc.getSoundManager().isActive(music) && ticks - music.startedAt() > 40) {      // new, or dropped by a sound reload
            if (want <= 0) { stop(mc); return; }
            hall = here; music = new ThemedMusicInstance((here ? NUSounds.HALL.get("music") : NUSounds.GACHA.get("menu_music")).get(), ticks); level = 0; mc.getMusicManager().stopPlaying(); mc.getSoundManager().play(music);
        }
        level = level < want ? Math.min(want, level + .03f) : Math.max(want, level - .03f); music.setLevel(level); ThemedMusicEngine.duck = 1 - Math.min(1, level / .2f);
        if (level <= 0) stop(mc);
    }
    private static void stop(Minecraft mc) { if (music != null) { music.finish(); mc.getSoundManager().stop(music); } music = null; level = 0; ThemedMusicEngine.duck = 1; }
}

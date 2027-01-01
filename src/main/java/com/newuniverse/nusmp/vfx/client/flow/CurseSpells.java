package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse Magic: a handwriting that eats into whatever it touches. The drawings lie in {@link CurseHex}, {@link CurseAsh}, {@link CurseKin}, {@link CurseBasic} and {@link CurseWide}. */
final class CurseSpells extends MagicArt {
    static final int KIT = picture("magic_kit_curse");
    private static final String[] PAGES = {"withering_hex", "joyful_destructive_ash", "effigy_curse", "aufwachen_dachs", "curse_epidemic", "ash_absorbing_formation",
            "curse_workers_neighbor", "sekke_poison_lizard", "dwelling_poison_cloud", "curse_strike", "hex_needle", "wasting_touch", "jinx", "cursed_step", "hex_aegis", "plague_wind", "hex_swarm", "rotting_ground", "ultimate_curse"};
    private static final int NEIGHBOR = 6, LIZARD = 7, CLOUD = 8, STRIKE = 9, STEP = 13, AEGIS = 14, WIND = 15, SWARM = 16, ROT = 17, DOOM = 18;
    private final MagicArt hex = new CurseHex(), ash = new CurseAsh(), kin = new CurseKin(), basic = new CurseBasic(), wide = new CurseWide();
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 1 -> 31.5f; case 3 -> 10; case 4 -> 8; case 5 -> 11; case NEIGHBOR, CLOUD, ROT -> 8; case LIZARD -> 14; case STRIKE, 10, 11 -> 5; case 12 -> 17.5f; case STEP -> 2; case AEGIS -> -1; case WIND -> 6; case SWARM -> 10; case DOOM -> dur > 99 ? -1 : 1; default -> 7; }; }
    /** These two are spun between everybody who stands there. */
    @Override float seek(int spell, int part, float size) { return switch (spell) { case 4, 5, CLOUD, ROT, DOOM -> size; case STRIKE, 10, 11, 12 -> 3; case STEP, WIND -> 9; case SWARM -> 12; case NEIGHBOR, LIZARD -> 3; case AEGIS -> .5f; default -> 0; }; }
    @Override boolean turns(int spell) { return spell == 5 || spell == AEGIS; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell < 4) return false; CurseBody.pose(PAGES[spell], Math.max(0, t));
        if (spell > SWARM) return wide.zone(m, spell - WIND, t, dur, r); if (spell == AEGIS) return basic.zone(m, 5, t, dur, r); if (spell == CLOUD) return kin.zone(m, 0, t, dur, r); if (spell > 5) return false;
        return spell == 4 ? hex.zone(m, 2, t, dur, r) : ash.zone(m, 1, t, dur, r);
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        CurseBody.pose(PAGES[spell], Math.max(0, t));
        return switch (spell) { case 0 -> hex.cast(m, 0, t, dur, len, p); case 1 -> ash.cast(m, 0, t, dur, len, p); case 2 -> kin.cast(m, 1, t, dur, len, p); case 4, 5, AEGIS, DOOM -> false; case NEIGHBOR -> hex.cast(m, 1, t, dur, len, p); case LIZARD -> kin.cast(m, 3, t, dur, len, p); case CLOUD -> kin.cast(m, 0, t, dur, len, p); case STRIKE, 10, 11, 12, STEP -> basic.cast(m, spell - STRIKE, t, dur, len, p); case WIND, SWARM, ROT -> wide.cast(m, spell - WIND, t, dur, len, p); default -> kin.cast(m, 2, t, dur, len, p); };
    }
}

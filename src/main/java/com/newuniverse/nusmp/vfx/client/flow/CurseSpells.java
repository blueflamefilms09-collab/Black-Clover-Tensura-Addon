package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse Magic: a handwriting that eats into whatever it touches. The drawings lie in {@link CurseHex}, {@link CurseAsh} and {@link CurseKin}. */
final class CurseSpells extends MagicArt {
    static final int KIT = picture("magic_kit_curse");
    private static final String[] PAGES = {"withering_hex", "joyful_destructive_ash", "effigy_curse", "aufwachen_dachs", "curse_epidemic", "ash_absorbing_formation"};
    private final MagicArt hex = new CurseHex(), ash = new CurseAsh(), kin = new CurseKin();
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 1 -> 31.5f; case 3 -> 10; case 4 -> 8; case 5 -> 11; default -> 7; }; }
    /** These two are spun between everybody who stands there. */
    @Override float seek(int spell, int part, float size) { return spell > 3 ? size : 0; }
    @Override boolean turns(int spell) { return spell == 5; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell < 4) return false; CurseBody.pose(PAGES[spell], Math.max(0, t));
        return spell == 4 ? hex.zone(m, 2, t, dur, r) : ash.zone(m, 1, t, dur, r);
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        CurseBody.pose(PAGES[spell], Math.max(0, t));
        return switch (spell) { case 0 -> hex.cast(m, 0, t, dur, len, p); case 1 -> ash.cast(m, 0, t, dur, len, p); case 2 -> kin.cast(m, 1, t, dur, len, p); case 4, 5 -> false; default -> kin.cast(m, 2, t, dur, len, p); };
    }
}

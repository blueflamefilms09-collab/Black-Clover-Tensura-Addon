package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** Sword Magic: the cuts of Licht and of a plain swordsman, made of the same edge as {@link SlashSpells}. */
final class SwordSpells extends MagicArt {
    private static final String[] PAGES = {"flying_blade", "thousand_swords", "blade_domain", "sovereign_blade", "blade_flurry", "sword_step", "crescent_wave", "rising_cleave"};
    private static final int[] NUMBER = {SlashSpells.ORIGIN_FLASH, SlashSpells.BARRAGE, SlashSpells.EON, SlashSpells.SOVEREIGN, SlashSpells.BLADE_FLURRY, SlashSpells.SWORD_STEP, SlashSpells.CRESCENT_WAVE, SlashSpells.RISING_CLEAVE};

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return SlashSpells.blows(NUMBER[spell], dur); }
    @Override ScreenColours colours(int spell, float dur) { return SlashSpells.twoTones(NUMBER[spell], dur); }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { return SlashSpells.draw(m, NUMBER[spell], t, dur, len, p); }
}

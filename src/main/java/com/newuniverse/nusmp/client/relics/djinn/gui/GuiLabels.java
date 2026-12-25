package com.newuniverse.nusmp.client.relics.djinn.gui;

import java.util.function.BiFunction;

/**
 * The words on the panel. The game fills them from the lang files (keys in {@link #KEYS}, English fallbacks in {@link #FALLBACK}); the preview and
 * the tests use {@link #DEFAULT}. Built once per language reload, never per frame.
 */
public final class GuiLabels {
    public static final String[] KEYS = {
            "anime_multiverse.djinn_gui.phase.0", "anime_multiverse.djinn_gui.phase.1", "anime_multiverse.djinn_gui.phase.2", "anime_multiverse.djinn_gui.phase.3", "anime_multiverse.djinn_gui.phase.4",
            "anime_multiverse.djinn_gui.trust", "anime_multiverse.djinn_gui.maso", "anime_multiverse.djinn_gui.extreme", "anime_multiverse.djinn_gui.dark", "anime_multiverse.djinn_gui.mastery",
            "anime_multiverse.djinn_gui.magicules", "anime_multiverse.djinn_gui.strain",
            "anime_multiverse.djinn_gui.step.call", "anime_multiverse.djinn_gui.step.weapon", "anime_multiverse.djinn_gui.step.full",
            "anime_multiverse.djinn_gui.step.extreme", "anime_multiverse.djinn_gui.step.trust", "anime_multiverse.djinn_gui.step.full_wait",
            "anime_multiverse.djinn_gui.step.extreme_wait", "anime_multiverse.djinn_gui.step.magicules", "anime_multiverse.djinn_gui.step.strain",
            "anime_multiverse.djinn_gui.step.charge", "anime_multiverse.djinn_gui.step.shared"};
    public static final String[] FALLBACK = {"Sealed", "Lesser Summon", "Djinn Weapon", "Full Equip", "Extreme Magic", "Trust", "Maso", "Ext", "Dark", "Mastery", "Magicules", "Strain",
            "[{0}] Call your Djinn", "[{0}] Draw the weapon", "[{0}] Full Equip", "[{0}] Extreme Magic", "Next step at Trust {0}", "Full Equip in {0}", "Extreme Magic in {0}", "Needs {0}% magicules", "Strain too high: rest", "It strikes in {0}", "A shared Djinn"};

    public static final GuiLabels DEFAULT = new GuiLabels(FALLBACK);

    public final String[] phase = new String[5];
    public final String trust, maso, extreme, dark, mastery, magicules, strain;
    /** The next-step lines; {0} is the key, the time or the number they speak of. */
    public final String stepCall, stepWeapon, stepFull, stepExtreme, stepTrust, stepFullWait, stepExtremeWait, stepMagicules, stepStrain, stepCharge, stepShared;

    public GuiLabels(String[] v) {
        for (int i = 0; i < 5; i++) phase[i] = v[i];
        trust = v[5];
        maso = v[6];
        extreme = v[7];
        dark = v[8];
        mastery = v[9];
        magicules = v[10];
        strain = v[11];
        stepCall = v[12];
        stepWeapon = v[13];
        stepFull = v[14];
        stepExtreme = v[15];
        stepTrust = v[16];
        stepFullWait = v[17];
        stepExtremeWait = v[18];
        stepMagicules = v[19];
        stepStrain = v[20];
        stepCharge = v[21];
        stepShared = v[22];
    }

    /** Looks every word up; {@code lookup} gets (key, fallback) and returns the translated text or the fallback. */
    public static GuiLabels from(BiFunction<String, String, String> lookup) {
        String[] v = new String[KEYS.length];
        for (int i = 0; i < v.length; i++) v[i] = lookup.apply(KEYS[i], FALLBACK[i]);
        return new GuiLabels(v);
    }
}

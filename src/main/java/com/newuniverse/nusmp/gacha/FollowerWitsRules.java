package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;

import java.util.List;

/** What a card follower decides by itself (owner, 2026-12-28: "knowing if they need to heal, eat ... just the basic things"). Pure rules; {@link FollowerWits} carries them out. */
public final class FollowerWitsRules {
    private FollowerWitsRules() {}

    /** Ticks: one meal, the wait after a meal from its own pack, after one it found, how long nothing may have hurt it before it eats, how long it stays back and how long until it may again. */
    public static final int MEAL = 32, PACK_WAIT = 600, FOUND_WAIT = 100, CALM = 60, BACK = 200, BACK_WAIT = 400;
    /** Blocks: how far it looks for whoever is after it or its owner, and for food. */
    public static final double WATCH = 16, FOOD = 8;
    public static final float HUNGRY = 0.7f, WEAK = 0.25f, RESTED = 0.5f, HURT = 0.75f, PACK_MEAL = 0.2f;
    /** The longest wait of a boost that opens every fight; the great ones are kept for when it matters. */
    static final int OPENING = 1000;

    /** It eats when it is hurt and has peace, or when it has fallen back and nothing is within seven blocks. */
    public static boolean eats(float hp, int sinceHurt, int wait, boolean fallenBack, double foeDist) {
        return wait <= 0 && hp < HUNGRY && (sinceHurt >= CALM && foeDist > 100 || fallenBack && foeDist > 7);
    }

    /** What found food gives back, as a share of its health: a tenth for bread, never more than a quarter. */
    public static float found(int nutrition) { return Math.max(0.04f, Math.min(0.25f, nutrition * 0.02f)); }

    /** Nearly down, it falls back behind its owner. A tank (role 3) never does. */
    public static boolean fallsBack(int role, float hp, int wait) { return role != 3 && wait <= 0 && hp < WEAK; }

    static int ready(List<Active> acts, int[] cd, Arch arch) {
        for (int i = 0; i < acts.size() && i < cd.length; i++) if (cd[i] <= 0 && acts.get(i).arch() == arch) return i;
        return -1;
    }

    /** The boost a fight opens with: the strongest that is ready and has no long wait, or -1. */
    static int opening(List<Active> acts, int[] cd) {
        int best = -1;
        for (int i = 0; i < acts.size() && i < cd.length; i++) {
            Active a = acts.get(i);
            if (cd[i] <= 0 && a.arch() == Arch.BUFF && a.cooldown() <= OPENING && (best < 0 || a.selfAmp() > acts.get(best).selfAmp())) best = i;
        }
        return best;
    }
}

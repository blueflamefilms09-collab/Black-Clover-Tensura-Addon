package com.newuniverse.nusmp.arc.nameless;

import java.util.List;

/**
 * Why: the pure data of the island's floor elites (floors 1, 3, 4, 5, 6, 7 of the Floating Island): one tough undead per floor with exactly two telegraphed moves each, on a shared Souls-style brain.
 * No Minecraft type, unit tested. An {@link Attack} is one of four shapes ({@link Kind}): a LANE (he runs through a line), a CONE (a swing in front), a RING (a circle round him) or a POUNCE (he leaps to
 * the marked spot and lands in a ring), with an optional status effect on those it hits.
 */
public final class EliteMath {
    private EliteMath() {}

    public enum Kind { LANE, CONE, RING, POUNCE }

    public enum Fx { NONE, POISON, SLOW, WEAKNESS, FIRE, WITHER }

    public record Attack(Kind kind, String id, String name, int wind, int cooldown, double reach, double damage, Fx fx) {}

    public record Spec(String id, String name, String title, int floor, int tier, int health, double attack, double speed, double armor, float width, float height, float scale,
                       int rgb, int accent, Attack first, Attack second) {}

    public static final List<Spec> SPECS = List.of(
            new Spec("zombie_captain", "Zombie Captain", "the Rotting Warden", 1, 2, 4000, 20, 0.25, 6, 0.7f, 2.1f, 1.1f, 0x6F8A55, 0x384B2E,
                    new Attack(Kind.CONE, "captain_cleave", "Rending Cleave", 16, 70, 4.5, 2.0, Fx.NONE), new Attack(Kind.RING, "captain_pound", "Ground Pound", 24, 120, 5.0, 1.8, Fx.SLOW)),
            new Spec("deadtiger_skeleton", "Deadtiger Skeleton", "the Bone Stalker", 3, 3, 5500, 24, 0.32, 8, 0.8f, 2.0f, 1.15f, 0xC98A3C, 0x5A3A1A,
                    new Attack(Kind.POUNCE, "deadtiger_pounce", "Pounce", 22, 150, 3.5, 2.2, Fx.NONE), new Attack(Kind.CONE, "deadtiger_rake", "Claw Rake", 14, 70, 4.5, 1.8, Fx.WEAKNESS)),
            new Spec("dragonoid_zombie_saber", "Dragonoid Zombie Saber", "the Sabre Drake", 4, 3, 6000, 26, 0.30, 10, 0.8f, 2.4f, 1.2f, 0xB8453A, 0x4A1E1A,
                    new Attack(Kind.LANE, "saber_rush", "Saber Rush", 20, 130, 9.0, 2.2, Fx.NONE), new Attack(Kind.CONE, "drake_breath", "Drake Breath", 26, 200, 7.0, 1.6, Fx.FIRE)),
            new Spec("naga_skeleton", "Naga Skeleton", "the Venom Coil", 5, 3, 6500, 25, 0.26, 9, 0.8f, 2.3f, 1.2f, 0x5FA85A, 0x1F4A28,
                    new Attack(Kind.LANE, "naga_lance", "Venom Lance", 22, 120, 12.0, 1.9, Fx.POISON), new Attack(Kind.RING, "naga_constrict", "Constrict", 26, 170, 5.5, 1.6, Fx.SLOW)),
            new Spec("orthros_zombie", "Orthros Zombie", "the Twin-Headed Hound", 6, 4, 7000, 28, 0.36, 10, 0.9f, 1.8f, 1.25f, 0x4A66B0, 0x1B2A55,
                    new Attack(Kind.POUNCE, "orthros_maul", "Twin Maul", 20, 140, 3.5, 2.4, Fx.NONE), new Attack(Kind.RING, "orthros_howl", "Hollow Howl", 28, 220, 8.0, 1.2, Fx.WEAKNESS)),
            new Spec("chimera_skeleton", "Chimera Skeleton", "the Patchwork Terror", 7, 4, 8000, 30, 0.30, 12, 1.0f, 2.6f, 1.3f, 0x8E4FB0, 0x341A4A,
                    new Attack(Kind.LANE, "chimera_gore", "Gore Charge", 24, 150, 12.0, 2.6, Fx.NONE), new Attack(Kind.CONE, "chimera_breath", "Chimera Breath", 28, 210, 8.0, 1.7, Fx.WITHER)));

    /** Enraged below this share of health: +20% damage and shorter pauses. */
    public static final float ENRAGE_SHARE = 0.40f;

    public static boolean enraged(float healthShare) { return healthShare <= ENRAGE_SHARE; }

    public static float damageFactor(boolean enraged) { return enraged ? 1.2f : 1.0f; }

    public static double pace(boolean enraged) { return enraged ? 0.7 : 1.0; }

    public static Spec byId(String id) {
        for (Spec s : SPECS) if (s.id().equals(id)) return s;
        return null;
    }

    /** A lane or pounce stops at the target, at most this far. */
    public static double runDistance(double toTarget, double reach) { return Math.max(3.0, Math.min(reach, toTarget + 2.0)); }
}

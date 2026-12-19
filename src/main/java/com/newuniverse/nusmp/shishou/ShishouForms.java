package com.newuniverse.nusmp.shishou;

/**
 * Why (owner, 2026-12-18): Form Transformation must really change the sword, as the Greed weapon does. The forms the research file names: the longsword (base), the katana (anime S2 ep 6), the spear (novel ch 83), a
 * second short blade (anime S2 ep 7, flagged as one news line) and the armour on the wielder (novel ch 80). Pure table: the numbers each form changes (damage share, attack speed, reach, the mesh it draws). The stack
 * carries the form ({@link ShishouComponents#FORM}); the server writes it, the client reads it to pick the model, the attribute event reads it for the numbers. Append only: the ordinal is the saved value.
 */
public enum ShishouForms {
    LONGSWORD("longsword", "Longsword", 0.0, 0.0, 0.0, null),
    KATANA("katana", "Katana", -0.10, 0.6, 0.0, "shishou__katana"),
    SPEAR("spear", "Spear", 0.0, -0.4, 1.5, "shishou__spear"),
    TWIN("twin", "Second Blade", -0.45, 1.2, -0.3, "shishou__twin"),
    /** Worn: the sword stays a longsword in the hand while the wielder takes {@link #ARMOUR_ABSORB} less damage, paid in sword mana. */
    ARMOUR("armour", "Armour", -0.20, 0.0, -0.5, null);

    /** The share of every hit the Armour form takes off the wielder, and the sword mana each absorbed hit costs. */
    public static final double ARMOUR_ABSORB = 0.40, ARMOUR_MANA_PER_HIT = 4.0;

    public final String id, english, mesh;
    /** Share of the sword's attack damage added (negative = less), attack speed added, reach added in blocks. */
    public final double damageShare, speed, reach;

    ShishouForms(String id, String english, double damageShare, double speed, double reach, String mesh) {
        this.id = id; this.english = english; this.damageShare = damageShare; this.speed = speed; this.reach = reach; this.mesh = mesh;
    }

    public static ShishouForms byOrdinal(int i) { ShishouForms[] v = values(); return i >= 0 && i < v.length ? v[i] : LONGSWORD; }

    public static ShishouForms byId(String id) {
        for (ShishouForms f : values()) if (f.id.equals(id)) return f;
        return null;
    }

    /** The next form after {@code now} (wraps). */
    public static ShishouForms next(ShishouForms now) { return byOrdinal((now.ordinal() + 1) % values().length); }

    /** Damage after the Armour form's absorb. */
    public static float absorbed(float damage) { return (float) (damage * (1.0 - ARMOUR_ABSORB)); }
}

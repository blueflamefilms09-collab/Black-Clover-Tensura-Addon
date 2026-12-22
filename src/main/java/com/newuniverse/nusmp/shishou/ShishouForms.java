package com.newuniverse.nusmp.shishou;

/**
 * Why (owner, 2026-12-18): Form Transformation must really change the sword, as the Greed weapon does. The forms: the longsword (base), the katana (anime S2 ep 6), the spear (novel ch 83), daggers (anime S2 ep 7, one news line), the armour on the wielder (novel ch 80), and the greatsword and shield the owner asked for (2026-12-19). Every form draws the original sword's own hilt. Pure table: the numbers each form changes (damage share, attack speed, reach, the mesh it draws). The stack
 * carries the form ({@link ShishouComponents#FORM}); the server writes it, the client reads it to pick the model, the attribute event reads it for the numbers. Append only: the ordinal is the saved value.
 */
public enum ShishouForms {
    LONGSWORD("longsword", "Longsword", 0.0, 0.0, 0.0, null, 0.0, 0.0),
    KATANA("katana", "Katana", -0.10, 0.6, 0.0, "shishou_form_katana", 0.0, 0.0),
    SPEAR("spear", "Spear", 0.0, -0.4, 1.5, "shishou_form_spear", 0.0, 0.0),
    /** Two small blades (anime S2 ep 7, one news line: flagged unverified): fastest, lightest. */
    DAGGERS("daggers", "Daggers", -0.45, 1.2, -0.3, "shishou_form_daggers", 0.0, 0.0),
    /** Worn: the sword stays a longsword in the hand while the wielder takes {@link #ARMOUR_ABSORB} less damage, paid in sword mana. No worn render yet. */
    ARMOUR("armour", "Armour", -0.20, 0.0, -0.5, null, 0.40, 4.0),
    GREATSWORD("greatsword", "Greatsword", 0.35, -0.8, 0.5, "shishou_form_greatsword", 0.0, 0.0),
    /** Shield: a plate carrying the sword's emblem; 25 % off every hit, 2 sword mana each. */
    SHIELD("shield", "Shield", -0.5, -0.4, -0.5, "shishou_form_shield", 0.25, 2.0);

    /** The Armour form's share and mana (kept for the tests). */
    public static final double ARMOUR_ABSORB = 0.40, ARMOUR_MANA_PER_HIT = 4.0;

    public final String id, english, mesh;
    /** Share of the sword's attack damage added (negative = less), attack speed added, reach added in blocks. */
    public final double damageShare, speed, reach, absorb, manaPerHit;

    ShishouForms(String id, String english, double damageShare, double speed, double reach, String mesh, double absorb, double manaPerHit) {
        this.id = id; this.english = english; this.damageShare = damageShare; this.speed = speed; this.reach = reach; this.mesh = mesh; this.absorb = absorb; this.manaPerHit = manaPerHit;
    }

    /** How fast the damage grows with the sword's level (owner): the heavy blade grows most, the light and the defensive ones least. 1 = the longsword. */
    public double levelScaling() {
        return switch (this) { case GREATSWORD -> 1.5; case SPEAR -> 1.2; case LONGSWORD -> 1.0; case KATANA -> 0.9; case ARMOUR -> 0.7; case DAGGERS -> 0.6; case SHIELD -> 0.4; };
    }

    public static ShishouForms byOrdinal(int i) { ShishouForms[] v = values(); return i >= 0 && i < v.length ? v[i] : LONGSWORD; }

    public static ShishouForms byId(String id) {
        for (ShishouForms f : values()) if (f.id.equals(id)) return f;
        return null;
    }

    /** The next form after {@code now} (wraps). */
    public static ShishouForms next(ShishouForms now) { return byOrdinal((now.ordinal() + 1) % values().length); }

    /** Damage after the Armour form's absorb. */
    public static float absorbed(float damage) { return absorbed(damage, ARMOUR_ABSORB); }

    public static float absorbed(float damage, double share) { return (float) (damage * (1.0 - share)); }
}

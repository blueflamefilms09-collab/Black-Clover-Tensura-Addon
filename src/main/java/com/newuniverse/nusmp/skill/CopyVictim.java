package com.newuniverse.nusmp.skill;

import net.minecraft.world.entity.Entity;

/** Hands the attacker from one copy-guard mixin to the other, on the same thread and in the same call. */
public final class CopyVictim {
    private CopyVictim() {}

    private static final ThreadLocal<Entity> VICTIM = new ThreadLocal<>();

    public static void note(Entity e) { VICTIM.set(e); }

    public static Entity take() { Entity e = VICTIM.get(); VICTIM.remove(); return e; }
}

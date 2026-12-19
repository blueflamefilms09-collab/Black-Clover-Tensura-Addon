package com.newuniverse.nusmp.shishou.linked;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import net.minecraft.util.RandomSource;

/**
 * Why: the dungeon's army. The anime's floating dungeon is an undead place (zombies, skeletons, ghouls, the Ogre Zombie, a Lich as its master), with demons as the owner's addition. Each entry names the BASE TENSURA
 * creature first (looked up by id at spawn time, so there is no compile-time link and a missing Tensura only means the vanilla stand-in is used) and a vanilla stand-in: Tensura zombie / skeleton / ghoul / lesser demon,
 * with minecraft zombie / skeleton / husk / vex behind them. Pure table plus one lookup; the spawn count is capped by the boss, not here.
 */
public final class LinkedMobs {
    private LinkedMobs() {}

    /** {weight, tensura id, vanilla stand-in}. */
    static final String[][] TABLE = {
            {"30", "tensura:zombie", "minecraft:zombie"},
            {"24", "tensura:skeleton", "minecraft:skeleton"},
            {"18", "tensura:ghoul", "minecraft:husk"},
            {"16", "tensura:lesser_demon", "minecraft:vex"},
            {"12", "tensura:greater_demon", "minecraft:wither_skeleton"},
    };

    public static int totalWeight() { int t = 0; for (String[] r : TABLE) t += Integer.parseInt(r[0]); return t; }

    /** The table row for a roll in [0, totalWeight). */
    public static String[] row(int roll) {
        int acc = 0;
        for (String[] r : TABLE) { acc += Integer.parseInt(r[0]); if (roll < acc) return r; }
        return TABLE[0];
    }

    public static Optional<EntityType<?>> type(String[] row) {
        Optional<EntityType<?>> t = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(row[1]));
        return t.isPresent() ? t : BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(row[2]));
    }

    /** Spawns one minion near {@code at}; null when the type cannot be made or is not a Mob. */
    public static Mob spawn(ServerLevel level, RandomSource rnd, Vec3 at) {
        Optional<EntityType<?>> t = type(row(rnd.nextInt(totalWeight())));
        if (t.isEmpty()) return null;
        if (!(t.get().create(level) instanceof Mob m)) return null;
        double a = rnd.nextDouble() * Math.PI * 2, d = 5 + rnd.nextDouble() * 4;
        m.moveTo(at.x + Math.cos(a) * d, at.y, at.z + Math.sin(a) * d, (float) (rnd.nextDouble() * 360), 0f);
        level.addFreshEntity(m);
        return m;
    }
}

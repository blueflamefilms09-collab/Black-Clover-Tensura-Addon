package com.newuniverse.nusmp.relics.wave;

import com.newuniverse.nusmp.relics.Act;
import com.newuniverse.nusmp.relics.Grade;
import com.newuniverse.nusmp.relics.GradeDamage;
import com.newuniverse.nusmp.relics.Look;
import com.newuniverse.nusmp.relics.Passive;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.RelicSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

import java.util.function.Consumer;

/**
 * Relics of Many Worlds, wave 106 (5.58.0): the Sage-Forge Hammer, a gift weapon of the owner's (God grade, held in the main hand). It is a relic, so the God of Order's ledger makes it a 1-of-1 (one valid copy per world;
 * a second copy is a duplicate and is taken) and it is craftable (data/anime_multiverse/recipe/sage_forge_hammer.json). The model was made in Blender by a script (tools/blender/sage_forge_hammer.py is not in this repo
 * yet), its mesh and skins are the files under weapon_meshes and textures/entity/weapon. This release is the weapon; its two Ultimate skills (Lord of the Forge, Forge Anvil) are a later step.
 */
public final class Wave106 {
    private Wave106() {}

    static final double DMG_SAGE_FORGE_HAMMER = GradeDamage.damage("god", "hammer");

    public static final String[] IDS = {"sage_forge_hammer"};

    public static void defs(Consumer<RelicDef> out) {
        out.accept(RelicDef.of("sage_forge_hammer", "Sage-Forge Hammer", Grade.GOD, RelicSlot.MAIN_HAND).attune().model3d()
                .look(Look.HAMMER).palette(0x1F2A44, 0xE0B040, 0x6FD0FF)
                .desc("Forged when a Sage's analysis circle was struck into a smith's anvil, the hammer remembers every recipe it has broken and every enchantment it has weighed. One face carries a sage-blue circle, the other an ember ring around a gold spiral. Use: Forge Strike.")
                .passive(Passive.attr("minecraft:generic.knockback_resistance", 0.5, Operation.ADD_VALUE))
                .passive(Passive.attr("minecraft:generic.armor", 4.0, Operation.ADD_VALUE))
                .act(Act.of("forge_strike", "Forge Strike", ctx -> { Wave31Acts.aoe(ctx, 5.0, (float) (DMG_SAGE_FORGE_HAMMER * 0.8), "minecraft:player_attack", "minecraft:glowing", 5, 0); Wave31Acts.say(ctx, "The hammer comes down once, and everything it touches is weighed."); }).cooldown(300).mana(3))
                .melee(DMG_SAGE_FORGE_HAMMER, 1.0)
                .engrave("crushing", "sturdy", "magic_weapon", "barrier_piercing"));
    }

    public static void hooks() { }
}

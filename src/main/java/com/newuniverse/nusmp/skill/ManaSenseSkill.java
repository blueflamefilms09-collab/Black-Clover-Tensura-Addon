package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Mana Sense (6.70.0, owner): the Unlimited Gacha's own Tensura toggle. While on, the action bar shows the mana density (1-6) of the place every few seconds, so the player knows what the next roll can give.
 * Granted by GachaService to every holder of either stage; the work is GachaService.senseTick (server only, one density read per holder every 3 s while toggled, nothing else).
 */
public class ManaSenseSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("mana_sense_gacha", "Mana Sense",
            "Unique. Toggle it to feel the mana around you: your action bar shows how dense the mana is here (1 thin, 6 richest), and so how high a roll can reach. Comes with Unlimited Gacha.");
    @Override protected int[] nameColors() { return new int[]{0x7FE0FF, 0x3AA8FF, 0xCFF4FF}; }
    public ManaSenseSkill() { super(SkillType.UNIQUE, TEXT); }
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }
}

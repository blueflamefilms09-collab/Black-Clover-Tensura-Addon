package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Why: ONE class for every follower's Extra skill (docs/gacha/follower_kits.md): a row with exactly one active (a press) or exactly one passive (a toggle with its own small upkeep). Same engine as
 * {@link KitUniqueSkill}; the follower casts or keeps it on by itself. Behind the server setting {@code kitEnabled}.
 */
public class KitExtraSkill extends NUSkill {
    private final Kit kit;
    private final Row row;
    private final boolean passive;

    public KitExtraSkill(Kit kit, Row row) {
        super(SkillType.EXTRA, SkillText.of(row.id(), row.name(), row.text()), false);
        this.kit = kit;
        this.row = row;
        this.passive = !row.passives().isEmpty();
    }

    /** 6.67.0 (owner): the skill's name wears its NPC's colour (the kit's rgb, with a lighter second tone), not a hash hue. */
    @Override protected int[] nameColors() {
        int c = kit.rgb() & 0xFFFFFF, hi = lighten(c);
        return new int[]{hi, c, hi};
    }

    private static int lighten(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        return ((r + (255 - r) / 2) << 16) | ((g + (255 - g) / 2) << 8) | (b + (255 - b) / 2);
    }

    public Kit kit() { return kit; }
    public Row row() { return row; }
    public boolean isPassive() { return passive; }

    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return passive; }
    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return passive; }
    @Override public void onToggleOn(ManasSkillInstance i, LivingEntity e) { if (passive) KitPlay.toggledOn(kit, row, i, e); }
    @Override public void onToggleOff(ManasSkillInstance i, LivingEntity e) { if (passive) KitPlay.toggledOff(row, e); }
    @Override public void onTick(ManasSkillInstance i, LivingEntity e) { if (passive) KitPlay.tick(row, i, e); }
    @Override public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) { if (!passive) KitPlay.press(kit, row, row.actives().get(0), i, e, mode); }
}

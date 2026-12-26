package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * Why: ONE class for every follower's Unique and Ultimate (docs/gacha/follower_kits.md), driven by its {@link Row}. The Veldanava shape (the Wavecaller Adept's Tidecaller's Dominion): one Tensura toggle
 * switches ALL its passives on and off together, and the mode wheel holds its actives. The player's copy is toggled and pressed by the player; the follower holds the same skill, keeps the toggle on and
 * casts the actives itself (gacha.KitFollower). Server decides everything ({@link KitPlay}, {@link KitEngine}); behind the server setting {@code kitEnabled}.
 */
public class KitUniqueSkill extends NUSkill {
    private final Kit kit;
    private final Row row;
    private final List<Active> wheel;

    public KitUniqueSkill(Kit kit, Row row) {
        super(row.kind() == Kind.ULTIMATE ? SkillType.ULTIMATE : SkillType.UNIQUE, SkillText.of(row.id(), row.name(), row.text()), row.kind() == Kind.ULTIMATE);
        this.kit = kit;
        this.row = row;
        this.wheel = row.actives();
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

    /** The attack a mode of the wheel stands for. */
    public Active attack(int mode) { return at(mode); }
    private Active at(int mode) { return wheel.get(Math.floorMod(mode, wheel.size())); }

    @Override public int getModes(ManasSkillInstance i) { return wheel.size(); }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), wheel.size()); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return row.id() + "." + at(mode).id(); }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { return SkillMsg.mode(row.id() + "." + at(mode).id(), at(mode).name()); }

    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }
    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return true; }
    @Override public void onToggleOn(ManasSkillInstance i, LivingEntity e) { KitPlay.toggledOn(kit, row, i, e); }
    @Override public void onToggleOff(ManasSkillInstance i, LivingEntity e) { KitPlay.toggledOff(row, e); }
    @Override public void onTick(ManasSkillInstance i, LivingEntity e) { KitPlay.tick(row, i, e); }
    @Override public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) { KitPlay.press(kit, row, at(mode), i, e, Math.floorMod(mode, wheel.size())); }
}

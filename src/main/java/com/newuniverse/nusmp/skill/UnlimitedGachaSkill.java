package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.gacha.GachaService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Unlimited Gacha (Unique, 6.11.0): the Gift of the anime, as a custom skill. Modes: Roll (tap one, sneak ten), Summon (the follower picked in the Collection), Collection (the screen), Recall. The work is {@link GachaService}.
 */
public class UnlimitedGachaSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("unlimited_gacha", "Unlimited Gacha",
            "Unique. The Gift in its first, clumsy form: draw from the mana around you. Every roll costs magicule (double at this stage) and gives an item from the whole mod, Tensura and the world, or, from single S rank up, a loyal follower. "
                    + "At this stage the best you can draw is single S, you can command two followers and they are weaker. Master it and it evolves into the Ultimate, where the whole ladder opens, ten-rolls cost little and followers grow stronger.");
    static final SkillText ULTIMATE_TEXT = SkillText.of("unlimited_gacha_ultimate", "Unlimited Gacha, Unbound",
            "Ultimate. The Gift unbound: the whole rarity ladder from Error to Genesis is open, a ten-roll costs only three rolls' price, up to six followers answer you (two of the highest ranks) and they fight stronger. "
                    + "Mana density still decides how high a place can give.");
    private static final String[] IDS = {"roll", "roll10", "collection", "summon", "recall", "sense"};   // 6.66.1 (owner): roll, roll 10, collection, summon, recall
    private static final String[] NAMES = {"Roll x1", "Roll x10", "Collection", "Summon", "Recall", "Mana Sense"};

    private final String modePrefix;

    public UnlimitedGachaSkill() { this(SkillType.UNIQUE, TEXT, false, "unlimited_gacha"); }

    /** One constructor of four arguments on purpose: a second one-argument constructor made the method reference UnlimitedGachaSkill::new ambiguous for the registry (CI, 278b6df6). */
    private UnlimitedGachaSkill(SkillType type, SkillText text, boolean ultimate, String modePrefix) { super(type, text, ultimate); this.modePrefix = modePrefix; }

    /** The Ultimate stage (id unlimited_gacha_ultimate): the same four modes, the stage numbers come from GachaStageRules. */
    public static UnlimitedGachaSkill ultimate() { return new UnlimitedGachaSkill(SkillType.ULTIMATE, ULTIMATE_TEXT, true, "unlimited_gacha_ultimate"); }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return modePrefix + "." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode(modePrefix + "." + IDS[m], NAMES[m]); }

    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }
    @Override public void onToggleOn(ManasSkillInstance i, LivingEntity e) { if (e instanceof ServerPlayer p) GachaService.setWide(p, true); }
    @Override public void onToggleOff(ManasSkillInstance i, LivingEntity e) { if (e instanceof ServerPlayer p) GachaService.setWide(p, false); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (e instanceof ServerPlayer p && p.isAlive()) GachaService.press(p, switch (IDS[Math.floorMod(mode, IDS.length)]) { case "roll" -> 0; case "summon" -> 1; case "collection" -> 2; case "roll10" -> 4; case "sense" -> 5; default -> 3; });   // GachaService keeps its own numbering
    }
}

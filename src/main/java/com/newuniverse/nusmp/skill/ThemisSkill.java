package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.UltimateClass;

/** Themis, Lord of Divine Law (Ultimate, Lord class; the name is ours, not from a story): a mastered New Order grown up. Every old rule from the start, small slots of their own, and four rules only it has. */
public class ThemisSkill extends NewOrderSkill {
    static final SkillText TEXT = SkillText.of("themis", "Themis, Lord of Divine Law",
            "Ultimate (Lord class). Your word is the law of this place. Every rule of New Order, small seals of their own, and four new rules: World of Order, Gravity, Sanctuary and Refuse.");

    public ThemisSkill() { super(SkillType.ULTIMATE, TEXT, true); }

    @Override public UltimateClass ultimateClass() { return UltimateClass.LORD; }

    @Override boolean themis() { return true; }
}

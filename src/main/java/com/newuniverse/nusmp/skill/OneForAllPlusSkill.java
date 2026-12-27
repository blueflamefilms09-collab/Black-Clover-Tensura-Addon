package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.UltimateClass;

/** One For All: Plus Ultra (Ultimate, God class): a mastered One For All grown up. Every quirk from the start, safe power up to 100%, a TOP gear, Fa Jin to 200%, Overdrive and Deku Overlay. Never weaker than before. */
public class OneForAllPlusSkill extends OneForAllSkill {
    static final SkillText TEXT = SkillText.of("one_for_all_plus_ultra", "One For All: Plus Ultra",
            "Ultimate (God class). Every quirk of One For All from the start and safe power up to 100%. Gearshift gains a TOP gear and Fa Jin charges to 200%. Sneak and hold Gearshift with a full Fa Jin: Overdrive. Sneak and hold Blackwhip: Deku Overlay.");

    public OneForAllPlusSkill() { super(SkillType.ULTIMATE, TEXT, true); }

    @Override public UltimateClass ultimateClass() { return UltimateClass.GOD; }
}

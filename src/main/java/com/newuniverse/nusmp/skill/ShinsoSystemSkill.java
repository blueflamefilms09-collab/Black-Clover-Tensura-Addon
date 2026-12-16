package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.shishou.ShishouGrantService;
import com.newuniverse.nusmp.shishou.ShishouModes;
import com.newuniverse.nusmp.shishou.ShishouSkill;
import com.newuniverse.nusmp.shishou.system.SystemService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Shinso System (Unique, 6.7.0): the announcer inside Shishou, "Announce-san". Given to the sword's wielder with the sword. Two modes: System (opens the Self-Evolution screen: status, skills, Evolution points) and
 * Potential Release (the sword's big temporary surge; used at low health it wakes the System Lady). 6.19.0: the sword's old Ultimate skill is folded in: after those two come Shishou's own modes (Telekinesis, Sensory, Defence, Offence, Storage, Magic, Counsel, Akashic, Borrowed). The work is {@link SystemService}; this class is the registration and the names.
 */
public class ShinsoSystemSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("shinso_system", "Shinso System",
            "Unique. The announcer inside Shishou, who tells you every level and every new skill. Mode System opens her screen: your rank, the Evolution points the sword earns from magic stones, and the skills they buy. Mode Potential Release (the anime's Unleash Potential) is the sword's great surge: strength, resistance and speed for 30 seconds at the price of mana and durability. Used at a quarter of your health, it wakes her for the first time.");
    private static final String[] IDS = {"system", "potential_release"};
    private static final String[] NAMES = {"System", "Potential Release"};

    public ShinsoSystemSkill() { super(SkillType.UNIQUE, TEXT, false); }

    /** The wheel: System, Potential Release, then the sword's own modes (the old Ultimate skill, 6.19.0; appended so a saved mode index stays right). */
    private static final int OWN = IDS.length, TOTAL = OWN + ShishouModes.COUNT;

    @Override public int getModes(ManasSkillInstance i) { return TOTAL; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), TOTAL); }

    @Override
    public String getModeId(ManasSkillInstance i, int mode) {
        int m = Math.floorMod(mode, TOTAL);
        if (m < OWN) return "shinso." + IDS[m];
        ShishouModes.Mode sm = ShishouModes.byIndex(m - OWN);
        return "shinso.sword." + (sm == null ? "telekinesis" : sm.id());
    }

    @Override
    public Component getModeName(ManasSkillInstance i, int mode) {
        int m = Math.floorMod(mode, TOTAL);
        if (m < OWN) return SkillMsg.mode("shinso." + IDS[m], NAMES[m]);
        ShishouModes.Mode sm = ShishouModes.byIndex(m - OWN);
        if (sm == null) return SkillMsg.mode("shishou.telekinesis", "Telekinesis");
        MutableComponent name = SkillMsg.mode("shishou." + sm.id(), sm.english());
        ShishouSkill cur = ShishouGrantService.picked(i, m - OWN, 100, -1L);
        if (cur != null && sm.skills().size() > 1) name.append(": ").append(Component.translatableWithFallback(cur.langKey(), cur.english()));
        return name;
    }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        int m = Math.floorMod(mode, TOTAL);
        if (m < OWN) SystemService.press(p, m);
        else ShishouGrantService.press(p, i, m - OWN);                       // the sword's own abilities, decided on the server as before
    }
}

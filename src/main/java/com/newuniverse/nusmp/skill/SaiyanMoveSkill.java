package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.saiyan.SaiyanMoves;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill.SkillType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Why: one skill you press per step of the Saiyan tree ({@link SaiyanMoves}). The press and release go to the Saiyan system, which decides everything. The ids are permanent. */
public final class SaiyanMoveSkill extends NUSkill {
    public static final Map<String, DeferredHolder<ManasSkill, SaiyanMoveSkill>> ALL = new LinkedHashMap<>();

    static {
        for (SaiyanMoves.Move m : SaiyanMoves.ALL) {
            SkillText text = SkillText.of(m.id(), m.name(), m.description());
            ALL.put(m.id(), NUSkills.SKILLS.register(m.id(), () -> new SaiyanMoveSkill(text, m)));
        }
    }

    private final SaiyanMoves.Move move;

    private SaiyanMoveSkill(SkillText text, SaiyanMoves.Move move) {
        super(move.step().equals("saiyan") || move.step().equals("super_saiyan_blood") ? SkillType.UNIQUE : SkillType.INTRINSIC, text, false);      // these two are their step's signature
        this.move = move;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (entity instanceof ServerPlayer p && p.isAlive()) SaiyanMoves.ask(p, move.op());
    }

    @Override
    public void onRelease(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int slot, int mode) {
        if (move.release() != 0 && entity instanceof ServerPlayer p) SaiyanMoves.ask(p, move.release());
    }

    /** The skills of this step and of every step before it on its branch. */
    public static List<ManasSkill> upTo(String step) {
        List<ManasSkill> out = new ArrayList<>();
        for (SaiyanTree.Node n = SaiyanTree.of(step); n != null; n = SaiyanTree.of(n.parent()))
            for (SaiyanMoves.Move m : SaiyanMoves.ALL) if (m.step().equals(n.id()) && given(m.id())) out.add(0, ALL.get(m.id()).get());
        return out;
    }

    /** Ki Blast is a mode of the Saiyan Prodigy (owner); the skill of its own stays registered for old saves and the setting. */
    private static boolean given(String id) { return !id.equals("saiyan_ki_blast") || com.newuniverse.nusmp.saiyan.SaiyanTreeConfig.get().kiBlastOwnSkill; }

    public static boolean ours(ResourceLocation id) { return ALL.values().stream().anyMatch(h -> h.getId().equals(id)); }

    /** Touches the class (and so the registration). */
    public static void init() { }
}

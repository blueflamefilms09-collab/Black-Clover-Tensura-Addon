package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.saiyan.SaiyanTreeConfig;
import com.newuniverse.nusmp.saiyan.SaiyanKi;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import com.newuniverse.nusmp.skill.rules.DbRules;
import com.newuniverse.nusmp.skill.rules.DbRules.Mode;
import com.newuniverse.nusmp.skill.rules.DbRules.Move;
import com.newuniverse.nusmp.skill.rules.DbRules.Prim;
import com.newuniverse.nusmp.skill.rules.DbRules.Spec;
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

/**
 * Why: each step of the Saiyan tree has its own signature move from the show, as a Unique skill (the owner's list). A move is a Dragon Ball move row ({@link DbRules}): an existing one, or a new one
 * from the same primitives, cast by {@link DbMoves} at full strength and paid in aura. The two steps whose signature is Ki Blast and Kamehameha keep their {@link SaiyanMoveSkill}. The ids are permanent.
 */
public final class SaiyanSignatureSkill extends NUSkill {
    public record Signature(String step, String id, String name, String description, Spec spec, Mode mode) {}

    private static Signature of(String step, String id, String name, String description, String spec, String mode) {
        Spec s = DbRules.spec(spec);
        return new Signature(step, id, name, description, s, s.modes().stream().filter(m -> m.id().equals(mode)).findFirst().orElseThrow());
    }

    private static Signature made(String step, String id, String name, String description, String spec, int cost, int cooldown, Move move) {
        return new Signature(step, id, name, description, DbRules.spec(spec), new Mode(id, name, false, false, cost, cost, cooldown, cooldown, move));
    }

    public static final List<Signature> SIGNATURES = List.of(
            of("elite_saiyan", "sig_galick_gun", "Galick Gun", "A violet beam that stops a foe in place.", "db_vegeta", "galick_gun"),
            of("primal_saiyan", "sig_big_bang", "Big Bang Attack", "One small orb, one very large blast.", "db_vegeta", "big_bang_attack"),
            of("primal_king", "sig_final_flash", "Final Flash", "A prince's whole pride in one golden beam.", "db_vegeta", "final_flash"),
            of("divine_saiyan", "sig_god_kamehameha", "God Kamehameha", "A Kamehameha fired with god Ki.", "db_goku", "god_kamehameha"),
            of("half_saiyan", "sig_masenko", "Masenko", "A yellow burst from hands held overhead.", "db_gohan", "masenko"),
            of("hidden_potential_saiyan", "sig_father_son", "Father-Son Kamehameha", "Two generations in one wave.", "db_gohan", "father_son_kamehameha"),
            of("beast_saiyan", "sig_beast_cannon", "Special Beam Cannon", "A drilling beam that pierces any guard.", "db_gohan", "beast_special_beam_cannon"),
            made("legendary_saiyan", "sig_eraser_cannon", "Eraser Cannon", "A green sphere that erupts where it lands.", "db_vegeta", 3400, 16, new Move(Prim.BLAST, 95, 40, 9, 24, 0, 0, DbRules.SNAP | DbRules.STUN, 0xFF60FF60)),
            made("true_legendary", "sig_gigantic_meteor", "Gigantic Meteor", "A huge green sphere that crushes all under it.", "db_vegeta", 9000, 45, new Move(Prim.BLAST, 140, 48, 14, 24, 0, 50, DbRules.SNAP | DbRules.ARMOR_BREAK, 0xFF40E040)),
            made("ultra_instinct_saiyan", "sig_silver_kamehameha", "Silver Kamehameha", "A silver wave that moves before thought.", "db_goku", 9000, 30, new Move(Prim.BEAM, 125, 64, 3.0, 24, 0, 30, DbRules.BYPASS | DbRules.FREEZE_PROJ | DbRules.IGNORE_FRAMES, 0xFFE0E8FF)),
            made("ultra_ego_saiyan", "sig_hakai", "Hakai", "The destroyer's word: what it touches comes apart.", "db_vegeta", 8000, 30, new Move(Prim.BEAM, 110, 24, 1.2, 4, 0, 20, DbRules.BYPASS | DbRules.ARMOR_BREAK | DbRules.SILENCE, 0xFFB040E0)));

    public static final Map<String, DeferredHolder<ManasSkill, SaiyanSignatureSkill>> ALL = new LinkedHashMap<>();

    static {
        for (Signature s : SIGNATURES) {
            SkillText text = SkillText.of(s.id(), s.name(), s.description());
            ALL.put(s.id(), NUSkills.SKILLS.register(s.id(), () -> new SaiyanSignatureSkill(text, s)));
        }
    }

    private final Signature signature;

    private SaiyanSignatureSkill(SkillText text, Signature signature) {
        super(SkillType.UNIQUE, text, false);
        this.signature = signature;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!NUConfig.DB_ENABLED.get()) { SkillUtil.fail(p, SkillMsg.t("db.off", "The Dragon Ball skills are switched off on this server.")); return; }
        Mode m = signature.mode();
        if (instance.onCoolDown(0)) { SkillUtil.fail(p, SkillMsg.t("db.cooldown", "%s is recharging (%ss).", m.name(), instance.getCoolDown(0))); return; }
        boolean mastered = instance.isMastered(p);
        double cost = p.isCreative() ? 0 : price(instance, p, DMUtil.cost(DbRules.cost(m, mastered, 1.0)));
        if (SaiyanKi.aura()) cost = Math.min(cost, SaiyanKi.max(p) * SaiyanTreeConfig.get().signatureAuraCap / 100.0);          // a new Saiyan can pay for it too
        if (!charge(instance, p, 0, cost)) return;
        if (!DbMoves.castKi(signature.spec(), true, m, p, mastered ? 1.0 : 0.4)) { giveBack(instance, p, cost); return; }
        int seconds = DbRules.cooldown(m, mastered);
        if (seconds > 0) instance.setCoolDown(seconds, 0);
        SkillUtil.castVfx(p, m.move().rgb());
        grow(instance, p, 1);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "saiyan.signature", signature.id());
    }

    /** The skills of this step and of every step before it on its branch. */
    public static List<ManasSkill> upTo(String step) {
        List<ManasSkill> out = new ArrayList<>();
        for (SaiyanTree.Node n = SaiyanTree.of(step); n != null; n = SaiyanTree.of(n.parent()))
            for (Signature s : SIGNATURES) if (s.step().equals(n.id())) out.add(0, ALL.get(s.id()).get());
        return out;
    }

    public static boolean ours(ResourceLocation id) { return ALL.values().stream().anyMatch(h -> h.getId().equals(id)); }

    /** Touches the class (and so the registration). */
    public static void init() { }
}

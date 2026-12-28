package com.newuniverse.nusmp.blackclover;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.core.CatchLog;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Why (7.67.0): the add-on "Tensura RPG System" ships in a mode where every skill that was not bought in its own shop is refused without a word, so nobody could get a grimoire next to it. It has a permit for
 * one player and one skill, which its shop opens around a purchase; this opens the same permit while this mod teaches a skill (its own, or one of Tensura's: Veldanava's gifts, a dragon wish), and while a race or an admin's command teaches one of this mod's. Skills copied by other mods stay refused.
 * Found by reflection: without that add-on nothing here runs.
 */
public final class SkillShopPermit {
    private SkillShopPermit() {}

    private static final class Holder { static final ShopDoor DOOR = ShopDoor.of("com.japaeditor.tensuraevolution.core.AcquisitionContext"); }

    /** The permit to close after learning, or null when none is needed. */
    public static AutoCloseable open(LivingEntity owner, ManasSkillInstance inst) {
        if (Holder.DOOR == null || !(owner instanceof ServerPlayer p) || inst == null) return null;
        ResourceLocation id = inst.getSkillId();
        if (id == null) return null;
        StackWalker w = StackWalker.getInstance();
        boolean own = id.getNamespace().equals(NUSMP.MODID);
        if (!w.walk(s -> own ? GrimoireGuardRules.given(s.map(StackWalker.StackFrame::getClassName)) : GrimoireGuardRules.taughtHere(s.map(StackWalker.StackFrame::getClassName)))
                && !(own && w.walk(s -> GrimoireGuardRules.byRace(s.map(StackWalker.StackFrame::getClassName))))) return null;
        try { return Holder.DOOR.permit(p.getUUID(), id, inst.isTemporarySkill()); }
        catch (ReflectiveOperationException | RuntimeException ex) { CatchLog.once("the RPG System's skill permit could not be opened", ex); return null; }
    }

    public static void close(AutoCloseable permit) {
        if (permit == null) return;
        try { permit.close(); } catch (Exception ex) { CatchLog.once("the RPG System's skill permit could not be closed", ex); }
    }
}

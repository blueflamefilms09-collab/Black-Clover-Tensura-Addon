package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.skill.hchh.HeatRules;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Half-Cold Half-Hot (Unique, docs/owner/mha/half_cold_half_hot), first part: body heat and the six starting moves ({@link HchhMoves}), real ice in {@link HchhIce}. The Split screen, the other
 * moves, the passives and Phosphor are not built yet. All decided on the server.
 */
public class HalfColdHalfHotSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("half_cold_half_hot", "Half-Cold Half-Hot",
            "Unique. Right side ice, left side fire. Tap uses the move, hold makes it bigger, sneak and press uses the other side's twin. Ice moves chill your body, fire moves heat it: stay near the middle for a bonus, or lean one way and hit back with the other side for a Rebound. Moves: Ice Path, Ice Wall, Frost Grip, Flame Stream (hold at 25%: Wall of Flames), Flame Jet, Warmth.");

    public static final int PATH = 0, WALL = 1, GRIP = 2, STREAM = 3, JET = 4, WARMTH = 5;
    private static final String[] IDS = {"ice_path", "ice_wall", "frost_grip", "flame_stream", "flame_jet", "warmth"};
    /** The other side's twin of each move (sneak and press). */
    private static final int[] TWIN = {JET, STREAM, WARMTH, WALL, PATH, GRIP};
    private static final String SPOKEN = "HchhSpoken", PART = "HchhPart";

    public HalfColdHalfHotSkill() { super(SkillType.UNIQUE, TEXT, false); }

    public static ManasSkillInstance of(ServerPlayer p) { return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.HALF_COLD_HALF_HOT.getId()).orElse(null); }

    private static boolean on(LivingEntity e) { return NUGameRules.skillOn(e.level(), NUSkills.HALF_COLD_HALF_HOT.getId()); }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "hchh." + IDS[Math.floorMod(mode, IDS.length)]; }

    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) {
        int next = super.nextMode(e, i, mode, reverse);
        remember(i, next);
        return next;
    }

    private static void remember(ManasSkillInstance i, int part) {
        if (i.getOrCreateTag().getInt(PART) == part) return;
        i.getOrCreateTag().putInt(PART, part);
        i.markDirty();
    }

    @Override
    public void onPressed(ManasSkillInstance inst, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p)) return;
        remember(inst, mode);
        inst.getOrCreateTag().putBoolean(SPOKEN, p.isShiftKeyDown());
        if (p.isShiftKeyDown()) cast(inst, p, TWIN[Math.floorMod(mode, TWIN.length)], false);
    }

    @Override
    public boolean onHeld(ManasSkillInstance inst, LivingEntity e, int heldTicks, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p)) return false;
        if (heldTicks < 12 || inst.getOrCreateTag().getBoolean(SPOKEN)) return true;
        inst.getOrCreateTag().putBoolean(SPOKEN, true);
        cast(inst, p, mode, true);
        return true;
    }

    @Override
    public void onRelease(ManasSkillInstance inst, LivingEntity e, int heldTicks, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p) || inst.getOrCreateTag().getBoolean(SPOKEN) || heldTicks >= 12) return;
        cast(inst, p, mode, false);
    }

    /** One move: rest, price (dearer on the overused side), the move itself, then heat, rest and mastery only if it did something. */
    void cast(ManasSkillInstance inst, ServerPlayer p, int move, boolean charged) {
        if (inst.onCoolDown(move)) return;
        int side = move <= GRIP ? HeatRules.ICE : HeatRules.FIRE;
        float heat = HchhHeat.get(p), strength = HeatRules.power(heat, side);
        double price = HchhMoves.PRICE[move][charged ? 1 : 0] * HeatRules.cost(heat, side);
        if (!p.isCreative() && !SkillUtil.hasMagicules(p, price(inst, p, price))) { SkillUtil.fail(p, SkillMsg.t("hchh.no_magicule", "Not enough magicule.")); return; }
        if (!HchhMoves.use(inst, p, move, charged, strength, masteryFrac(inst))) return;
        pay(inst, p, move, price);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "hchh.deed", IDS[move]);
        HchhHeat.add(p, side, HchhMoves.HEAT[move][charged ? 1 : 0]);
        if (HeatRules.rebound(heat, side)) SkillUtil.actionbar(p, SkillMsg.t("hchh.rebound", "Rebound! +25%"));
        if (HeatRules.rebound(heat, side)) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "hchh.deed", "rebound");
        cooldown(inst, move, HeatRules.rest(heat, move == STREAM && charged ? 240 : HchhMoves.REST[move]));
        grow(inst, p, 1);
    }

    @Override
    public void onForgetSkill(ManasSkillInstance inst, LivingEntity e) {
        super.onForgetSkill(inst, e);
        if (e instanceof ServerPlayer p) HchhHeat.clear(p);
    }
}

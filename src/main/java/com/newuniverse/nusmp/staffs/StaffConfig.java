package com.newuniverse.nusmp.staffs;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Why: one SERVER switch, {@code anime_multiverse/staffs-server.toml}. false brings back what the staffs did before the ability table. */
public final class StaffConfig {
    private StaffConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue NEW_MOVES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("staffs");
        NEW_MOVES = b.comment("The reworked staff abilities and their effects. false = as before: the Wisp Staff, Cinderstaff, Emberwake, Dark Master staff and Sceptre have no use move, and the Staff of the Magi "
                        + "does its old strike, ward and storm (the card keeps the Aladdin names).")
                .define("newMoves", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean newMoves() { try { return !SPEC.isLoaded() || NEW_MOVES.get(); } catch (RuntimeException e) { return true; } }
}

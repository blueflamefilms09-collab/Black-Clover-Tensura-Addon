package com.newuniverse.nusmp.multiverse;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * A player's Magic Knight record: rank and class, gold / black stars, social class, race, ceremony state, anti-magic mode.
 * Stored in the player's persisted NBT (survives death, like the rest of this mod's player data). Every write copies the
 * compound, changes the copy and puts it back (copy-on-write), then marks the player for a status sync.
 *
 * <p>Defaults: everyone starts as a 5th Class Junior Magic Knight, a Commoner, Human, eligible for the ceremony.
 */
public final class MultiverseProfile {
    private static final String KEY = "nusmp_multiverse";

    private MultiverseProfile() {}

    private static CompoundTag read(Player p) {
        CompoundTag root = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return root.getCompound(KEY).copy();
    }

    private static void write(Player p, CompoundTag profile) {
        CompoundTag root = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).copy();
        root.put(KEY, profile);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
        if (p instanceof ServerPlayer sp) MultiverseSync.markDirty(sp);
    }

    // ---------------------------------------------------------------- rank
    public static KnightRank rank(Player p) {
        KnightRank r = KnightRank.byName(read(p).getString("Rank"));
        return r == null ? KnightRank.JUNIOR : r;
    }

    public static int rankClass(Player p) {
        CompoundTag t = read(p);
        return t.contains("Class") ? Math.max(1, Math.min(5, t.getInt("Class"))) : 5;
    }

    public static int step(Player p) { return KnightRank.step(rank(p), rankClass(p)); }

    public static String describeRank(Player p) { return com.newuniverse.nusmp.exam.ExamBook.applicant(p) ? "Applicant" : KnightRank.describe(rank(p), rankClass(p)); }

    public static void setRank(ServerPlayer p, KnightRank rank, int cls) {
        if (rank == KnightRank.WIZARD_KING && !WizardKing.appointing) { WizardKing.appoint(p.getServer(), p); return; }   // 1.6.0: one Wizard King on the server
        CompoundTag t = read(p);
        int before = KnightRank.step(rank(p), rankClass(p));
        t.putString("Rank", rank.name());
        t.putInt("Class", rank.hasClasses ? Math.max(1, Math.min(5, cls)) : 0);
        write(p, t);
        int after = KnightRank.step(rank, cls);
        if (after != before) {
            p.sendSystemMessage(Component.literal((after > before ? "Promoted: " : "Rank changed: ") + KnightRank.describe(rank, cls))
                    .withStyle(after > before ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
    }

    // ---------------------------------------------------------------- stars
    public static int goldStars(Player p) { return read(p).getInt("Gold"); }
    public static int blackStars(Player p) { return read(p).getInt("Black"); }
    public static int netStars(Player p) { return goldStars(p) - blackStars(p); }

    /** Positive = gold stars (merit), negative = black stars (demerit). Auto-promotes when enabled. */
    public static void addStars(ServerPlayer p, int amount) {
        if (amount == 0) return;
        if (amount > 0) amount = Math.max(1, (int) Math.round(amount * com.newuniverse.nusmp.mana.Heritage.starMult(p)));   // 1.11.0: social class
        CompoundTag t = read(p);
        if (amount > 0) t.putInt("Gold", t.getInt("Gold") + amount);
        else t.putInt("Black", t.getInt("Black") - amount);
        write(p, t);
        p.displayClientMessage(Component.literal(amount > 0 ? "+" + amount + " gold star" + (amount == 1 ? "" : "s") : -amount + " black star" + (amount == -1 ? "" : "s"))
                .withStyle(amount > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY), true);
        Squads.onStarsChanged(p);
        if (amount > 0) MasteryPages.onMissionStars(p, amount);
        WizardKing.onStars(p);
        autoPromote(p);
    }

    /** Junior 5th -> ... -> Senior 1st, one class per N net stars. Never demotes and never reaches Grand / Wizard King on its own. */
    public static void autoPromote(ServerPlayer p) {
        if (!MultiverseConfig.get(MultiverseConfig.AUTO_PROMOTE)) return;
        int per = Math.max(1, MultiverseConfig.get(MultiverseConfig.STARS_PER_CLASS));
        int earned = Math.min(14, Math.max(0, netStars(p)) / per);
        int now = step(p);
        if (now < 15 && earned > now) setRank(p, KnightRank.rankOfStep(earned), KnightRank.classOfStep(earned));
    }

    // ---------------------------------------------------------------- missions (3.67.0)
    private static final String MISSIONS = "Missions";

    /** True once this mission (an advancement id) has already paid its stars to the player. */
    public static boolean missionDone(Player p, String id) {
        net.minecraft.nbt.ListTag l = read(p).getList(MISSIONS, net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(id)) return true;
        return false;
    }

    /** Remembers that this mission paid its stars (at most {@link #MAX_MISSIONS} are kept; the list is a guard against paying twice, not a log). */
    public static void markMission(ServerPlayer p, String id) {
        CompoundTag t = read(p);
        net.minecraft.nbt.ListTag l = t.getList(MISSIONS, net.minecraft.nbt.Tag.TAG_STRING);
        if (l.size() >= MAX_MISSIONS) return;
        l.add(net.minecraft.nbt.StringTag.valueOf(id));
        t.put(MISSIONS, l);
        write(p, t);
    }

    public static final int MAX_MISSIONS = 4096;

    /** A small named record inside the profile (the Mission Board state, the conduct clock); empty when never written. */
    public static CompoundTag section(Player p, String name) { return read(p).getCompound(name).copy(); }

    public static void putSection(ServerPlayer p, String name, CompoundTag t) {
        CompoundTag all = read(p);
        if (t == null || t.isEmpty()) all.remove(name); else all.put(name, t);
        write(p, all);
    }

    // ---------------------------------------------------------------- class & race
    public static SocialClass socialClass(Player p) {
        SocialClass c = SocialClass.byName(read(p).getString("Social"));
        return c == null ? SocialClass.COMMONER : c;
    }

    public static void setSocialClass(ServerPlayer p, SocialClass c) {
        CompoundTag t = read(p);
        t.putString("Social", c.name());
        write(p, t);
        com.newuniverse.nusmp.blackclover.GrimoireItem.mark(p, "Social", c.ordinal());                   // the book shows the class
    }

    /**
     * The player's race: Devil if an admin made them one (the mod's only own race, command only), otherwise the family of their
     * Tensura race (Human when Tensura reports none).
     */
    public static Race race(Player p) {
        if (Race.DEVIL.name().equals(read(p).getString("Race"))) return Race.DEVIL;
        Race fam = RaceBuffs.tensuraFamily(p);
        return fam == null ? Race.HUMAN : fam;
    }

    /** Admin: make the player a Devil (true) or return them to their Tensura race (false). */
    public static void setDevil(ServerPlayer p, boolean devil) {
        CompoundTag t = read(p);
        if (devil) t.putString("Race", Race.DEVIL.name()); else t.remove("Race");
        write(p, t);
    }

    // ---------------------------------------------------------------- ceremony
    /** Admin flag; with everyoneEligible (default) every player without a grimoire counts as eligible. */
    public static boolean eligibleFlag(Player p) {
        CompoundTag t = read(p);
        return !t.contains("Eligible") || t.getBoolean("Eligible");
    }

    public static void setEligible(ServerPlayer p, boolean eligible) {
        CompoundTag t = read(p);
        t.putBoolean("Eligible", eligible);
        write(p, t);
    }

    public static boolean accepted(Player p) { return read(p).getBoolean("Accepted"); }

    public static void setAccepted(ServerPlayer p, boolean accepted, String where) {
        CompoundTag t = read(p);
        t.putBoolean("Accepted", accepted);
        if (accepted) t.putString("AcceptedAt", where);
        else t.remove("AcceptedAt");
        write(p, t);
    }

    public static String acceptedAt(Player p) { return read(p).getString("AcceptedAt"); }

    // ---------------------------------------------------------------- anti-magic
    public static int antiMode(Player p) { return read(p).getInt("AntiMode"); }

    public static void setAntiMode(ServerPlayer p, int mode) {
        CompoundTag t = read(p);
        t.putInt("AntiMode", Math.max(0, Math.min(3, mode)));
        write(p, t);
    }

    public static final String[] ANTI_MODES = {"Dormant", "Black Arm", "Black Form", "Devil Union"};
}

package com.newuniverse.nusmp.blackclover;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/**
 * Grimoire Acceptance: once TR Nightmare has given a player a soul type, they get ONE roll.
 * Default odds: 1% five-leaf, 2% four-leaf, 10% three-leaf, otherwise no grimoire.
 */
public final class GrimoireAcceptance {
    private static final String KEY = "nusmp_grimoire";

    private GrimoireAcceptance() {}

    // ---- per-player record (survives death) ----
    private static CompoundTag persisted(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static boolean hasRolled(Player p) { return persisted(p).getBoolean(KEY + "_rolled"); }

    public static void markRolled(Player p, boolean rolled) {
        CompoundTag t = persisted(p);
        t.putBoolean(KEY + "_rolled", rolled);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, t);
    }

    // ---- automatic roll once a soul type exists ----
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0) return;
        if (!com.newuniverse.nusmp.NUGameRules.grimoireRolls(player.level())) return;
        if (hasRolled(player)) {
            if (player.tickCount % 400 == 0) GrimoirePages.migrateStarter(player);
            return;
        }
        // Grimoires now choose mages at the Acceptance Ceremony (multiverse.Ceremony); the old soul-type roll is kept behind a switch.
        if (!com.newuniverse.nusmp.multiverse.MultiverseConfig.get(com.newuniverse.nusmp.multiverse.MultiverseConfig.LEGACY_SOUL_AUTO_ROLL)) return;
        String soul = NightmareSouls.soulTypeOf(player);
        if (soul == null) return; // Nightmare hasn't assigned a soul type yet
        roll(player, soul);
    }

    /** Rolls leaves for the player and, on success, grants the grimoire. Returns leaves (0 = none). */
    public static int roll(ServerPlayer player, String soul) {
        markRolled(player, true);
        RandomSource r = player.getRandom();
        double x = r.nextDouble() * 100.0;
        double five = NUConfig.FIVE_LEAF_CHANCE.get(), four = NUConfig.FOUR_LEAF_CHANCE.get(), three = NUConfig.THREE_LEAF_CHANCE.get();
        int leaves = x < five ? 5 : x < five + four ? 4 : x < five + four + three ? 3 : 0;
        // Balance law: a devil cover is never a starting roll (only despair or a devil contract).
        if (leaves == 5 && !com.newuniverse.nusmp.NUGameRules.forbiddenStart(player.level())) leaves = 4;

        if (leaves == 0) {
            player.displayClientMessage(Component.literal("You climbed the Grimoire Tower... but no grimoire answered your call.")
                    .withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        grant(player, leaves, soul);
        return leaves;
    }

    /** Gives a grimoire with the chosen leaf count, picking magic from the soul type. */
    public static void grant(ServerPlayer player, int leaves, String soul) {
        if (leaves >= 5 && !com.newuniverse.nusmp.relics.djinn.Bonds.canBind(player, com.newuniverse.nusmp.relics.djinn.Bonds.Kind.DEVIL)) leaves = 4;   // 1.24.0: a Djinn or a Spirit holder is not given a devil
        RandomSource r = player.getRandom();
        Kingdom kingdom = rollKingdom(r);
        // Devil covers only exist for Clover and Spade; a forbidden roll elsewhere is accepted by Clover.
        if (leaves >= 5 && (kingdom == Kingdom.HEART || kingdom == Kingdom.DIAMOND)) kingdom = Kingdom.CLOVER;
        GrimoireCover cover = kingdom.coverFor(leaves);
        MagicType magic;
        Devil devil = null;
        // 0.48: Anti-Magic is event-only (gamerule animeMultiverseAntiMagicEventOnly / config antiMagicEventOnly): an empty soul rolls like any other
        if (leaves >= 5 && "EMPTY".equals(soul) && !com.newuniverse.nusmp.NUGameRules.antiMagicEventOnly(player.level())) {
            magic = MagicType.ANTI_MAGIC;
            devil = Devil.LIEBE;
        } else {
            List<MagicType> pool = starterPool(soul);
            magic = pool.get(r.nextInt(pool.size()));
            if (leaves >= 5) devil = randomDevil(r);
        }

        grantExact(player, cover, magic, devil);
    }

    /**
     * The attributes a grimoire can choose (config starterMagics, default Fire / Water / Wind / Earth), narrowed to the player's soul
     * family when that leaves any (a Water soul gets Water). Anti-Magic is never in here: it comes with the Black Magic cover.
     */
    public static List<MagicType> starterPool(String soul) {
        List<MagicType> starters = new java.util.ArrayList<>();
        for (String s : com.newuniverse.nusmp.multiverse.MultiverseConfig.get(com.newuniverse.nusmp.multiverse.MultiverseConfig.STARTER_MAGICS)) {
            try { MagicType t = MagicType.valueOf(s.trim().toUpperCase()); if (t != MagicType.ANTI_MAGIC && t != MagicType.KOTODAMA && !t.removed() && !starters.contains(t)) starters.add(t); }   // 0.47: Kotodama is never rolled
            catch (IllegalArgumentException ignored) {}
        }
        if (starters.isEmpty()) starters.addAll(List.of(MagicType.FLAME, MagicType.WATER, MagicType.WIND, MagicType.EARTH));
        List<MagicType> soulPool = MagicType.forSoul(soul == null ? NightmareSouls.NO_NIGHTMARE : soul);
        List<MagicType> both = new java.util.ArrayList<>(starters);
        both.removeIf(com.newuniverse.nusmp.fairytail.storm.StormGate::hidden);                       // Storm Magic is a Fairy Tail staff magic (config storm.staffOnly)
        starters.removeIf(com.newuniverse.nusmp.fairytail.storm.StormGate::hidden);
        both.retainAll(soulPool);
        if (starters.isEmpty()) starters.addAll(List.of(MagicType.FLAME, MagicType.WATER, MagicType.WIND, MagicType.EARTH));
        return both.isEmpty() || soulPool.size() == MagicType.values().length - 2 - com.newuniverse.nusmp.fairytail.storm.StormGate.hiddenCount() ? starters : both;   // all but Anti-Magic and Kotodama (and Storm while it is staff-only)
    }

    /** Weighted kingdom roll (config). */
    public static Kingdom rollKingdom(RandomSource r) {
        int[] w = {NUConfig.WEIGHT_CLOVER.get(), NUConfig.WEIGHT_SPADE.get(), NUConfig.WEIGHT_HEART.get(), NUConfig.WEIGHT_DIAMOND.get()};
        int total = Math.max(1, w[0] + w[1] + w[2] + w[3]), x = r.nextInt(total);
        for (int i = 0; i < 4; i++) { if (x < w[i]) return Kingdom.values()[i]; x -= w[i]; }
        return Kingdom.CLOVER;
    }

    /** Old signature (leaf count -> Clover). */
    public static void grantExact(ServerPlayer player, int leaves, MagicType magic, Devil devil) {
        grantExact(player, Kingdom.CLOVER.coverFor(leaves), magic, devil);
    }

    /** Gives exactly this grimoire (used by rolls, admin give, and creative binding). */
    public static void grantExact(ServerPlayer player, GrimoireCover cover, MagicType magic, Devil devil) { grantExactChecked(player, cover, magic, devil); }

    /**
     * 5.52.0: the same, but it answers whether the grimoire was really given. Tensura's "truly unique" rule (and mods like uniqueSkillsAreGlobal) can make {@code learnSkill} refuse a magic another
     * player already holds; before, the old grimoire skill was forgotten first and the player was left with none. Now the skills they had are put back and false is returned, with nothing else touched.
     */
    public static boolean grantExactChecked(ServerPlayer player, GrimoireCover cover, MagicType magic, Devil devil) {
        if (com.newuniverse.nusmp.blackcat.BlackCat.grimoireForbidden(player)) {
            player.sendSystemMessage(Component.literal("This server does not let the Black Cat line hold a grimoire.").withStyle(ChatFormatting.RED));
            return false;
        }
        if (!cover.isForbidden()) devil = null;
        int leaves = cover.tier;
        Skills skills = SkillAPI.getSkillsFrom(player);
        var before = com.newuniverse.nusmp.rebirth.GrimoireErasure.owned(player);
        for (var id : NUSkills.allGrimoireSkillIds()) skills.forgetSkill(id);
        GrimoireGuard.markLegit(player, true);                                          // 0.39: given by the world or an admin
        ManasSkillInstance inst = NUSkills.grimoireSkillFor(magic).createDefaultInstance();
        CompoundTag tag = inst.getOrCreateTag();
        tag.putInt("Leaves", leaves);
        tag.putString("Cover", cover.name());
        tag.putString("Magic", magic.name());
        if (devil != null) tag.putString("Devil", devil.name());
        if (!com.newuniverse.nusmp.skill.FreeLearn.grimoire(skills, inst, Component.literal("A grimoire has chosen you.").withStyle(ChatFormatting.GOLD))) {
            for (var old : before) GrimoireGuard.teach(skills, com.newuniverse.nusmp.skill.FreeLearn.of(old), Component.literal("Your grimoire returns to you.").withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.literal(magic.displayName + " could not be bound: another mod or a server rule refused the skill. Your grimoire is unchanged. An admin finds more in the server log.").withStyle(ChatFormatting.RED));
            com.mojang.logging.LogUtils.getLogger().warn("[anime_multiverse] {} did not get {}: ManasCore's learnSkill was refused by another mod or a unique-skill rule. Mods with such rules: Tensura RPG System (/trpg shop mode hybrid), "
                    + "Tensura Utilities Manager (banned skills), tensura_awv_addon (uniqueSkillsAreGlobal)", player.getGameProfile().getName(), inst.getSkillId());
            return false;
        }

        // Books hand over their own grimoire when learned; only give one here if none matches yet (no duplicates).
        boolean has = false;
        var inv = player.getInventory();
        if (GrimoireSlot.holdsOwn(player, magic)) {                                   // already in the Grimoire Slot: rebuild it there
            String canon = GrimoireItem.data(GrimoireSlot.get(player)).getString("Canon");
            ItemStack fresh = GrimoireItem.create(player, cover, magic, devil);
            if (!canon.isEmpty()) GrimoireItem.setCanon(fresh, canon);
            GrimoireSlot.set(player, fresh);
            has = true;
        }
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            var st = inv.getItem(slot);
            if (!GrimoireItem.isOwnedBy(st, player.getUUID())) continue;
            if (magic.name().equals(GrimoireItem.data(st).getString("Magic"))) {
                String canon = GrimoireItem.data(st).getString("Canon");               // a canon book keeps its look through a re-grant
                ItemStack fresh = GrimoireItem.create(player, cover, magic, devil);
                if (!canon.isEmpty()) GrimoireItem.setCanon(fresh, canon);
                inv.setItem(slot, fresh);
                has = true;
                break;
            }
        }
        if (!has) inv.placeItemBackInInventory(GrimoireItem.create(player, cover, magic, devil));
        markRolled(player, true);
        GrimoirePages.grantStarter(player, magic);
        com.newuniverse.nusmp.mana.Signature.assign(player, magic);                     // 1.16.0: every wizard's magic is their own

        player.serverLevel().playSound(null, player.blockPosition(),
                leaves >= 5 ? SoundEvents.WITHER_SPAWN : SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.0F);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(player, "grimoire.received", magic.name().toLowerCase(java.util.Locale.ROOT));
        com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(player, "grimoire.kingdom", cover.kingdom.name().toLowerCase(java.util.Locale.ROOT));
        Component msg = Component.literal("[Grimoire Tower] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(player.getName().getString() + " received a ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(cover.displayName())
                        .withStyle(leaves >= 5 ? ChatFormatting.DARK_RED : leaves == 4 ? ChatFormatting.GOLD : ChatFormatting.GREEN))
                .append(Component.literal(" from the " + cover.kingdom.displayName).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" of " + magic.displayName + (devil != null ? ", inhabited by the devil " + devil.displayName : "") + "!")
                        .withStyle(ChatFormatting.WHITE));
        if (leaves >= 4 || com.newuniverse.nusmp.NUGameRules.announceThreeLeaf(player.level())) {
            player.getServer().getPlayerList().broadcastSystemMessage(msg, false);
        } else {
            player.displayClientMessage(msg, false);
        }
        return true;
    }

    /** 1.6.0: a second attribute (a dual mage): its own grimoire beside the first, without taking the first away. */
    public static void grantExtra(ServerPlayer player, GrimoireCover cover, MagicType magic) { grantExtraChecked(player, cover, magic); }

    /** 5.52.0: the same, answering whether the skill was really learned (false when a unique-skill rule refused it; then nothing is given). */
    public static boolean grantExtraChecked(ServerPlayer player, GrimoireCover cover, MagicType magic) {
        if (com.newuniverse.nusmp.blackcat.BlackCat.grimoireForbidden(player)) {
            player.sendSystemMessage(Component.literal("This server does not let the Black Cat line hold a grimoire.").withStyle(ChatFormatting.RED));
            return false;
        }
        Skills skills = SkillAPI.getSkillsFrom(player);
        GrimoireGuard.markLegit(player, true);
        ManasSkillInstance inst = NUSkills.grimoireSkillFor(magic).createDefaultInstance();
        CompoundTag tag = inst.getOrCreateTag();
        tag.putInt("Leaves", cover.tier);
        tag.putString("Cover", cover.name());
        tag.putString("Magic", magic.name());
        if (!com.newuniverse.nusmp.skill.FreeLearn.grimoire(skills, inst, Component.literal("A second grimoire answers you.").withStyle(ChatFormatting.GOLD))) return false;
        var inv = player.getInventory();
        boolean has = false;
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            var st = inv.getItem(slot);
            if (GrimoireItem.isOwnedBy(st, player.getUUID()) && magic.name().equals(GrimoireItem.data(st).getString("Magic"))) { has = true; break; }
        }
        if (!has) inv.placeItemBackInInventory(GrimoireItem.create(player, cover, magic, null));
        GrimoirePages.grantStarter(player, magic);
        return true;
    }

    /**
     * 1.16.0: a mage with two attributes does not get two grimoires: the one grimoire is fused. This writes the fusion onto the grimoire
     * skill and onto the mage's grimoire item(s) (so the book takes its fused look), gives the mage a Signature (mana.Signature) and, for
     * a magic born of the pair, remembers its name. Call it right after {@link #grantExact}; with no parents it only makes the signature.
     *
     * @param grimoire  the attribute of the granted grimoire (the blend, if the game has one)
     * @param bornName  the name of a magic born of the pair, or null
     * @return the signature's name
     */
    public static String applyFusion(ServerPlayer player, MagicType grimoire, MagicType parentA, MagicType parentB, String bornName) {
        String fusion = parentA == null || parentB == null ? "" : parentA.name() + ":" + parentB.name();
        String sig = com.newuniverse.nusmp.mana.Signature.assign(player, grimoire, bornName != null ? bornName : grimoire.word, true);
        GrimoirePages.grimoireOf(player).ifPresent(i -> {
            CompoundTag t = i.getOrCreateTag();
            if (fusion.isEmpty()) t.remove("Fusion"); else t.putString("Fusion", fusion);
            if (bornName == null) t.remove("BornName"); else t.putString("BornName", bornName);
            t.putString("SigName", sig);
            t.putInt("SigShape", com.newuniverse.nusmp.mana.Signature.shape(player).ordinal());
            i.markDirty();
        });
        var inv = player.getInventory();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack st = inv.getItem(slot);
            if (GrimoireItem.isOwnedBy(st, player.getUUID()) && grimoire.name().equals(GrimoireItem.data(st).getString("Magic"))) GrimoireItem.setFusion(st, fusion, bornName);
        }
        if (GrimoireSlot.holdsOwn(player, grimoire)) {
            ItemStack held = GrimoireSlot.get(player).copy();
            GrimoireItem.setFusion(held, fusion, bornName);
            GrimoireSlot.set(player, held);
        }
        if (!fusion.isEmpty()) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(player, "grimoire.fused", grimoire.name().toLowerCase(java.util.Locale.ROOT));
        return sig;
    }

    public static Devil randomDevil(RandomSource r) {
        Devil[] options = Devil.values();
        Devil d;
        do { d = options[r.nextInt(options.length)]; } while (d == Devil.LIEBE); // Liebe only bonds with Anti-Magic
        return d;
    }
}

package com.newuniverse.nusmp.multiverse;

import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.book.ForbiddenMagic;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.book.SpiritBond;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.EnumSet;
import java.util.Set;

/**
 * Grimoire pages open through MASTERY only (never kills). A page unlocks when all three hold:
 * <ol>
 *   <li>mastery: page k of n needs mastery >= k/n of the bar (x the configured scale);</li>
 *   <li>gates: the page's minimum Magic Knight rank (zone pages Intermediate, signature pages Senior by default, per-page overrides
 *       in the config) and, if set, an allowed race;</li>
 *   <li>a free slot: 6 at first, growing to 15 (or to the number of pages the grimoire can show, if more) with mastery, +4 with a spirit or devil contract, never above 19 (old config files: 12 / 16).</li>
 * </ol>
 * Pages are checked in order every 2 seconds; a page that is gated is skipped and the next one may still open.
 * Mastery comes from successful casts (as before), altar training, Spirit Channeling time and gold stars from missions.
 */
public final class MasteryPages {
    private MasteryPages() {}

    /** Page slots for this grimoire right now. */
    public static int slots(ServerPlayer p, ManasSkillInstance inst, GrimoireBook book) {
        int visible = com.newuniverse.nusmp.charset.CharacterSets.visibleCount(inst, book);
        return PageSlots.slots(MultiverseConfig.get(MultiverseConfig.PAGE_SLOTS_FLOOR), MultiverseConfig.get(MultiverseConfig.PAGE_SLOTS_CEILING), MultiverseConfig.get(MultiverseConfig.PAGE_SLOTS_CONTRACT_BONUS),
                MultiverseConfig.get(MultiverseConfig.PAGE_SLOTS_CAP), visible, book.masteryFrac(inst), hasContract(p, inst));      // 15 spells for every grimoire: the ceiling is never below the visible pages (multiverse.PageSlots)
    }

    /** Spirit contract (bonded spirit or Spirit Lord) or devil contract (five-leaf cover or a Forbidden Magic pact). */
    public static boolean hasContract(ServerPlayer p, ManasSkillInstance inst) {
        if (SpiritBond.bonded(p) || SpiritLordSkill.instance(p).isPresent()) return true;
        if (GrimoirePages.coverOf(inst).isForbidden()) return true;
        return ForbiddenMagic.devilOf(p) != null;
    }

    /**
     * A page's mastery cost (0..1 of the mastery bar): the larger of its place in the book (k/n) and its spell cost (cost% / 35, so a
     * signature spell needs the full bar), times masteryScale. The starter page (0) is always open. A page opens when mastery >= cost.
     */
    public static double masteryCost(BookPage page, int m, int n) {
        if (m <= 0) return 0;
        double byPlace = (double) m / Math.max(1, n);
        double byCost = page == null ? 0 : Math.min(1.0, page.costPercent() / 35.0);
        return Math.min(1.0, Math.max(byPlace, byCost) * MultiverseConfig.get(MultiverseConfig.PAGE_MASTERY_SCALE));
    }

    /** What a page asks of the mastery bar: {@link #masteryCost} for most pages; the Soul Corpse summons are capped so they can be reached (corpse.SoulCorpseAccess). */
    public static double needed(GrimoireBook book, BookPage page, int m, int n) {
        double base = masteryCost(page, m, n);
        if (book == null || page == null || book.getRegistryName() == null) return base;
        return com.newuniverse.nusmp.corpse.SoulCorpseAccess.needed(book.getRegistryName().getPath(), page.id(), base, MultiverseConfig.get(MultiverseConfig.PAGE_MASTERY_SCALE));
    }

    // ---------------------------------------------------------------- gates
    public record Gate(int minStep, Set<Race> races) {
        public boolean passes(ServerPlayer p) {
            return MultiverseProfile.step(p) >= minStep && (races.isEmpty() || races.contains(MultiverseProfile.race(p)));
        }

        public String describe() {
            String r = minStep <= 0 ? "" : KnightRank.describe(KnightRank.rankOfStep(minStep), KnightRank.classOfStep(minStep));
            if (!races.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (Race race : races) sb.append(sb.length() == 0 ? "" : " / ").append(race.displayName);
                r = r.isEmpty() ? sb.toString() : r + ", " + sb;
            }
            return r;
        }
    }

    /** The gate for a page: a per-page override from the config, else by its tier (zone / signature), else none. */
    public static Gate gate(GrimoireBook book, BookPage page) {
        String key = book.getRegistryName().getPath() + ":" + page.id();
        for (String line : MultiverseConfig.get(MultiverseConfig.PAGE_GATES)) {
            int eq = line.indexOf('=');
            if (eq <= 0 || !line.substring(0, eq).trim().equalsIgnoreCase(key)) continue;
            String[] parts = line.substring(eq + 1).split(";");
            int step = Math.max(0, KnightRank.parseStep(parts[0]));
            Set<Race> races = EnumSet.noneOf(Race.class);
            if (parts.length > 1) for (String r : parts[1].split("\\|")) { Race race = Race.byName(r.trim()); if (race != null) races.add(race); }
            return new Gate(step, races);
        }
        String tier = com.newuniverse.nusmp.corpse.SoulCorpseAccess.rankWaived(book.getRegistryName().getPath(), page.id()) ? ""      // Soul Corpse summons fix: these pages ask no rank (corpse.SoulCorpseAccess)
                : page.costPercent() >= 35 ? MultiverseConfig.get(MultiverseConfig.GATE_SIGNATURE)
                : page.costPercent() >= 20 ? MultiverseConfig.get(MultiverseConfig.GATE_ZONE) : "";
        return new Gate(Math.max(0, KnightRank.parseStep(tier)), EnumSet.noneOf(Race.class));
    }

    // ---------------------------------------------------------------- unlocking
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 7) return;
        var g = GrimoirePages.grimoireOf(p);
        if (g.isEmpty() || !(g.get().getSkill() instanceof GrimoireBook book)) return;
        tryUnlock(p, g.get(), book);
        com.newuniverse.nusmp.rebirth.RebirthService.tryTwinTrait(p);      // 5.92.0: the Twin Grimoire trait
    }

    /** Opens the first page whose mastery, gates and slot allow it. Returns its mode, or -1. */
    public static int tryUnlock(ServerPlayer p, ManasSkillInstance inst, GrimoireBook book) {
        int n = book.familyCount(), unlocked = 0;
        String bookPath = book.getRegistryName().getPath();
        for (int m = 0; m < n; m++) if (GrimoireBook.isUnlocked(inst, m) && !com.newuniverse.nusmp.corpse.SoulCorpseAccess.slotFree(bookPath, book.page(m).id())) unlocked++;     // the Soul Corpse summons take no slot
        if (book.masteryFrac(inst) >= 1.0) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(p, "mastery.max", GrimoirePages.magicOf(inst).name().toLowerCase(java.util.Locale.ROOT));
        boolean full = unlocked >= slots(p, inst, book);
        if (full && !com.newuniverse.nusmp.corpse.SoulCorpseAccess.isBook(bookPath)) return -1;
        double mastery = book.masteryFrac(inst);
        for (int m = 1; m < n; m++) {
            BookPage page = book.page(m);
            if (com.newuniverse.nusmp.charset.CharacterSets.hidden(inst, m) || GrimoireBook.isUnlocked(inst, m)) continue;      // character spell sets: a page that is not in this character's grimoire never opens
            Boolean byCharacter = com.newuniverse.nusmp.charset.CharacterSets.opens(p, inst, book, m);      // the character's own acquisition rule (null = no set: the mastery order below)
            if (byCharacter != null ? !byCharacter : mastery < needed(book, page, m, n)) continue;
            if (full && !com.newuniverse.nusmp.corpse.SoulCorpseAccess.slotFree(bookPath, page.id())) continue;
            Gate gate = gate(book, page);
            if (!gate.passes(p)) {
                remindGate(p, inst, m, page, gate.describe());
                continue;
            }
            String block = book.pageBlock(p, inst, m);                     // 0.34: character spells, Cotton / Food half
            if (block != null) {
                remindGate(p, inst, m, page, block);
                continue;
            }
            GrimoireBook.unlock(inst, m);
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "page.unlocked", page.id());
            p.sendSystemMessage(Component.literal("Your mastery opens a new page: ").withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(page.name()).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)));
            p.sendSystemMessage(Component.empty().append(com.newuniverse.nusmp.book.guard.AutoGuards.describe(p, "anime_multiverse.page." + book.getRegistryName().getPath() + "." + page.id())).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 0.8f);
            com.newuniverse.nusmp.book.GrimoireSummon.onSpellSwitch(p, GrimoirePages.magicOf(inst), page.id(), false);      // 5.89.0: a floating grimoire turns its pages to the new page (the same flip as a spell switch, once per unlock, bounded by its 2-tick guard)
            MultiverseSync.markDirty(p);
            return m;
        }
        return -1;
    }

    /** Tells the player once per page (until it opens) what it waits for. */
    private static void remindGate(ServerPlayer p, ManasSkillInstance inst, int m, BookPage page, String what) {
        var tag = inst.getOrCreateTag();
        if (com.newuniverse.nusmp.book.PageBits.has(tag, com.newuniverse.nusmp.book.PageBits.GATE_TOLD, m)) return;      // 64 bits (modes 32-63 in "GateTold2")
        com.newuniverse.nusmp.book.PageBits.set(tag, com.newuniverse.nusmp.book.PageBits.GATE_TOLD, m);
        inst.markDirty();
        // 1.27.0 (discovery): a page that has not opened is not named yet
        p.sendSystemMessage(Component.literal("A page stirs (" + com.newuniverse.nusmp.core.discovery.DiscoveryRules.QUESTION + "), but it will only open for: " + what + ".").withStyle(ChatFormatting.GRAY));
    }

    // ---------------------------------------------------------------- mastery sources besides casting
    /** Altar training: sneak-use your grimoire on a Grimoire Altar. Costs 10% of your magicule; config cooldown. */
    public static boolean altarTraining(ServerPlayer p) {
        var g = GrimoirePages.grimoireOf(p);
        if (g.isEmpty()) return false;
        long now = p.level().getGameTime();
        long ready = p.getPersistentData().getLong("nusmp_altar_training");
        if (now < ready) {
            p.displayClientMessage(Component.literal("You are still spent from training (" + (ready - now + 19) / 20 + "s).").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        var ex = TensuraStorages.getExistenceFrom(p);
        double cost = EnergyHelper.getMaxMagicule(p) * 0.10;
        if (ex == null || ex.getMagicule() < cost) {
            p.displayClientMessage(Component.literal("You need more magicule to train at the altar.").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ex.setMagicule(ex.getMagicule() - cost);
        ex.markDirty();
        int points = MultiverseConfig.get(MultiverseConfig.ALTAR_TRAINING_MASTERY);
        g.get().addMasteryPoint(p, points * com.newuniverse.nusmp.skill.MasteryBoost.mult(p));
        g.get().markDirty();
        p.getPersistentData().putLong("nusmp_altar_training", now + MultiverseConfig.get(MultiverseConfig.ALTAR_TRAINING_COOLDOWN) * 20L);
        p.displayClientMessage(Component.literal("You train your grimoire at the altar (+" + points + " mastery).").withStyle(ChatFormatting.AQUA), true);
        MultiverseSync.markDirty(p);
        return true;
    }

    /** Spirit Channeling time: one mastery point per N ticks held (called from the channel loop). */
    public static void onChanneling(ServerPlayer p, ManasSkillInstance inst, int heldTicks) {
        int per = Math.max(1, MultiverseConfig.get(MultiverseConfig.CHANNEL_MASTERY_TICKS));
        if (heldTicks > 0 && heldTicks % per == 0) {
            inst.addMasteryPoint(p, 1 * com.newuniverse.nusmp.skill.MasteryBoost.mult(p));
            inst.markDirty();
        }
    }

    /** Missions: gold stars also train the grimoire. */
    public static void onMissionStars(ServerPlayer p, int goldStars) {
        int points = (int) Math.round(goldStars * MultiverseConfig.get(MultiverseConfig.MASTERY_PER_GOLD_STAR));
        if (points <= 0) return;
        GrimoirePages.grimoireOf(p).ifPresent(i -> { i.addMasteryPoint(p, points * com.newuniverse.nusmp.skill.MasteryBoost.mult(p)); i.markDirty(); });
    }
}

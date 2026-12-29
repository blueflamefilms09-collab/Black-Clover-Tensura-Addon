package com.newuniverse.nusmp.wizard;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.mana.Heritage;
import com.newuniverse.nusmp.multiverse.Ceremony;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.wizard.TowerChoice.Gift;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** 7.25.0: the game side of {@link MagicShelves}: reads the data file at world load and {@code /reload}, and the server smoke test {@code tower.choice}. */
public final class TowerBoot {
    private TowerBoot() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "tower/magic_tabs.json");

    public static void register() {
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener((ResourceManagerReloadListener) TowerBoot::load));
        SelfTests.register("tower.choice", TowerBoot::test);
    }

    private static void load(ResourceManager manager) {
        List<MagicShelves.Shelf> shelves = List.of();
        try (BufferedReader r = manager.openAsReader(FILE)) {
            shelves = MagicShelves.parse(r.lines().collect(Collectors.joining("\n")));
        } catch (IOException | RuntimeException e) {
            LOG.warn("[anime_multiverse] {} is not usable, the magics are sorted by their soul instead: {}", FILE, e.toString());
        }
        MagicShelves.install(shelves);
    }

    /** On a stand-in player: every road ends with a grimoire, the wish is kept, a second one is refused, and each gift does what it says. */
    private static Result test(MinecraftServer server) {
        if (server.getResourceManager().getResource(FILE).isEmpty()) return Result.fail(FILE + " is not in the build");
        ServerLevel level = server.overworld();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos());
        ServerPlayer p = SelfTests.standIn(level, "tower1", at.x, at.y, at.z);
        var room = p.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE);
        if (room != null) room.setBaseValue(100000.0);      // Tensura refuses a skill to someone too small to pay for it; a real player has minEp by now
        List<MagicType> pool = MagicFlavors.pool();
        RandomSource rng = RandomSource.create(20261224L);
        try {
            for (Road road : Road.values()) {
                wipe(p);
                MagicType wish = road == Road.CHOSEN ? MagicType.SONG : null;
                var r = TowerChoice.withLeaves(TowerChoice.result(wish, pool, rng), 3);
                if (!WizardSystem.arrive(p, r, r.kingdom().coverFor(3), null)) return Result.fail("the road " + road.id() + " gave no grimoire");
                WizardSystem.settle(p, r, Road.FULL);                                    // no random gift: the gifts are checked below
                var book = GrimoirePages.grimoireOf(p);
                if (book.isEmpty() || GrimoirePages.magicOf(book.get()) != r.primary() || wish != null && r.primary() != wish) return Result.fail("the road " + road.id() + " gave another magic");
                if (!WizardSystem.alreadyChosen(p) || WizardSystem.force(p, Road.FATE, null, 0) == null) return Result.fail("a second grimoire was not refused");
            }
            String shut = shutRoads(p, level);
            if (shut != null) return Result.fail(shut);
            if (!MultiverseConfig.get(MultiverseConfig.TOWER_FATE_GIFT)) return Result.ok("the three roads end with a grimoire; gifts skipped: tower.fate.gift is off");
            double mastery = Heritage.socialMastery(p), ep = Heritage.epGain(p);
            var book = GrimoirePages.grimoireOf(p).orElseThrow();
            for (Gift g : Gift.values()) {
                int open = open(book);
                TowerGift.give(p, g, GrimoirePages.magicOf(book));
                double more = Heritage.socialMastery(p) - mastery, moreEp = Heritage.epGain(p) - ep;
                double want = g == Gift.SMALL ? 0.10 : 0.25;                          // the big one leaves the running mastery gift alone
                if (Math.abs(more - want) > 1e-6 || Math.abs(moreEp - (g == Gift.BIG ? TowerChoice.BIG_EP : 0)) > 1e-6) return Result.fail("after the " + g.id() + " gift: mastery " + more + ", EP " + moreEp);
                if (open(book) != open + (g == Gift.MEDIUM ? 1 : 0)) return Result.fail("the " + g.id() + " gift opened " + (open(book) - open) + " pages");
            }
            TowerGift.clear(p);
            if (Heritage.socialMastery(p) != mastery || Heritage.epGain(p) != ep) return Result.fail("a gift stayed after it was cleared");
            return Result.ok("the three roads end with a grimoire, a second one is refused, and the three gifts do what they say");
        } finally {
            wipe(p);
        }
    }

    /** 7.57.0: a road an admin shut is refused by the server, whatever the screen sends. The settings are put back (and never written to the file here). */
    private static String shutRoads(ServerPlayer p, ServerLevel level) {
        var road = MultiverseConfig.TOWER_ROAD_FATE;
        boolean was = MultiverseConfig.get(road), full = MultiverseConfig.get(MultiverseConfig.TOWER_ROAD_FULL);
        try {
            road.set(false);
            MultiverseConfig.TOWER_ROAD_FULL.set(true);
            wipe(p);
            WizardSystem.openRoads(p, p.position());
            WizardSystem.choose(p, Road.FATE.ordinal(), "");
            return WizardSystem.coming(p) ? "a road that is shut gave a grimoire" : null;
        } finally {
            road.set(was);
            MultiverseConfig.TOWER_ROAD_FULL.set(full);
            WizardSystem.arrive(p, TowerChoice.withLeaves(TowerChoice.result(null, MagicFlavors.pool(), RandomSource.create(7L)), 3), com.newuniverse.nusmp.blackclover.GrimoireCover.THREE_LEAF, null);
        }
    }

    private static int open(io.github.manasmods.manascore.skill.api.ManasSkillInstance book) {
        int n = 0;
        for (int m = 0; m < ((GrimoireBook) book.getSkill()).familyCount(); m++) if (GrimoireBook.isUnlocked(book, m)) n++;
        return n;
    }

    private static void wipe(ServerPlayer p) {
        Ceremony.reset(p);
        TowerGift.clear(p);
        Heritage.refresh(p);
    }
}

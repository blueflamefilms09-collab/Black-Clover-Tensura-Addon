package com.newuniverse.nusmp.labyrinth.mega.puzzle;

import com.newuniverse.nusmp.labyrinth.dnd.DndConfig;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.mechanics.Journal;
import com.newuniverse.nusmp.labyrinth.trap.HiddenAnswers;
import com.newuniverse.nusmp.particle.rukh.RukhFx;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Why (owner): "having the block just out in the open for the player to just get the answers is too easy. They should have to look throughout the floor." A puzzle that has {@link PuzzleRule#clues}
 * gets them carved on one to three things in other rooms of its floor (what the thing is fits the theme). They outlive the puzzle in the room, which ends whenever the party walks off to search,
 * and they keep its {@link Params}, so the board is the same when the party comes back. They go when the puzzle is solved, when nobody was on the floor for five minutes and when the server stops.
 * Setting: {@code hiddenAnswers}, off = the answer stands in the room as before; a floor without a fitting place does the same. Cost: at most three blocks a puzzle, eight places looked at once,
 * and one distance check a player and clue every two seconds. No entities.
 */
final class HiddenClues {
    static final Map<String, HiddenClues> LIVE = new LinkedHashMap<>();
    private static final int PARTS = 3, TRIES = 8, FORGET = 6000, HINT = 3600;

    final String type;
    final Params params;
    final Journal journal;
    final List<BlockPos> at;
    private final ServerLevel level;
    private final int sectorId;
    private final List<Fx> lines;
    private final Set<Integer> read = new HashSet<>();
    private long seen, hintAt;

    private HiddenClues(ServerLevel level, Sector s, String type, Params params, Journal journal, List<BlockPos> at, List<Fx> lines, long now) {
        this.level = level;
        this.sectorId = s.id;
        this.type = type;
        this.params = params;
        this.journal = journal;
        this.at = at;
        this.lines = lines;
        this.seen = now;
        this.hintAt = now + HINT;
    }

    /** The clues of the puzzle {@code key}, carved now if they are not there yet; null when this puzzle shows its answer itself. */
    static HiddenClues open(PuzzleInstance in, Params p, long now) {
        HiddenClues c = LIVE.get(in.key);
        if (c != null) return c;
        if (in.sector == null || in.room == null || PuzzleText.en(in.type + ".away") == null || !DndConfig.get(DndConfig.HIDDEN_ANSWERS)) return null;
        Params hidden = new Params(p.seed(), p.party(), p.tier(), true);
        PuzzleRule rule = PuzzleCatalog.create(in.type, hidden);
        List<Fx> lines = rule == null ? List.of() : rule.clues();
        if (lines.isEmpty()) return null;
        List<BlockPos> spots = HiddenAnswers.spots(in.sector, in.room, in.seed, r -> !PuzzleDirector.claims(in.sector, r.id));
        Journal journal = new Journal(in.level);
        List<BlockPos> at = new ArrayList<>();
        for (BlockPos q : spots.subList(0, Math.min(TRIES, spots.size()))) {
            if (at.size() >= Math.min(PARTS, lines.size())) break;
            if (HiddenAnswers.fits(in.level, q) && journal.placeInAir(q, PuzzlePalette.parse(Palettes.clue(in.flavour)))) at.add(q);
        }
        if (at.isEmpty()) return null;
        c = new HiddenClues(in.level, in.sector, in.type, hidden, journal, at, lines, now);
        LIVE.put(in.key, c);
        PuzzleData.get(in.level.getServer()).setDirty();
        return c;
    }

    static void close(String key) {
        HiddenClues c = LIVE.remove(key);
        if (c == null) return;
        c.journal.restore();
        PuzzleData.get(c.level.getServer()).setDirty();
    }

    static void closeAll() { for (String k : new ArrayList<>(LIVE.keySet())) close(k); }

    static void closeSector(int id) { for (Map.Entry<String, HiddenClues> e : new ArrayList<>(LIVE.entrySet())) if (e.getValue().sectorId == id) close(e.getKey()); }

    /** Every two seconds: a clue glimmers for whoever is near, and the clues of a floor everybody has left go. */
    static void tick(List<ServerPlayer> players, Map<ServerPlayer, Integer> floors, long now) {
        for (Map.Entry<String, HiddenClues> e : new ArrayList<>(LIVE.entrySet())) {
            HiddenClues c = e.getValue();
            if (floors.containsValue(c.sectorId)) c.seen = now;
            else if (now - c.seen > FORGET) { close(e.getKey()); continue; }
            for (BlockPos q : c.at) for (ServerPlayer p : players) {
                if (p.blockPosition().distSqr(q) > 196) continue;
                RukhFx.burst(c.level, Vec3.atCenterOf(q).add(0, 0.8, 0), RukhFx.Alignment.LIGHT, 2);
                break;
            }
        }
    }

    /** A right click on a block: true when it was a clue, which is then read to the player. */
    static boolean click(ServerPlayer p, BlockPos pos) {
        for (HiddenClues c : LIVE.values()) {
            int i = c.level == p.level() ? c.at.indexOf(pos) : -1;
            if (i < 0) continue;
            c.read.add(i);
            p.sendSystemMessage(PuzzleInstance.common("carved", Integer.toString(i + 1), Integer.toString(c.at.size()), "$" + c.type + ".name").withStyle(ChatFormatting.GOLD));
            for (Component line : c.part(i)) p.sendSystemMessage(line);
            p.level().playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0f, 0.8f);
            NusmpEvents.fire(p, "mega.clue", c.type);
            return true;
        }
        return false;
    }

    /** The lines on clue {@code i}: the answer is dealt over the clues one line at a time, so no single one tells it (unless there is only one). */
    List<Component> part(int i) {
        List<Component> out = new ArrayList<>();
        for (int k = i; k < lines.size(); k += at.size()) out.add(PuzzleInstance.line(type, lines.get(k).key(), lines.get(k).more()));
        return out;
    }

    /** The one hint of rule 4: the way to the nearest clue nobody has read. Given after three minutes and again every three minutes. */
    void whisper(List<ServerPlayer> inside, long now) {
        if (now < hintAt || inside.isEmpty()) return;
        hintAt = now + HINT;
        for (ServerPlayer p : inside) {
            BlockPos best = null;
            for (int i = 0; i < at.size(); i++) if (!read.contains(i) && (best == null || at.get(i).distSqr(p.blockPosition()) < best.distSqr(p.blockPosition()))) best = at.get(i);
            MutableComponent m = best == null ? PuzzleInstance.common("allRead") : PuzzleInstance.common("whisper", "$common.dir." + direction(best.getX() - p.getX(), best.getZ() - p.getZ()),
                    Long.toString(Math.round(Math.sqrt(best.distSqr(p.blockPosition())))));
            if (p.connection != null) p.sendSystemMessage(m.withStyle(ChatFormatting.AQUA));
        }
    }

    /** 0 south, 2 west, 4 north, 6 east, the odd numbers between them. */
    static int direction(double dx, double dz) { return Math.floorMod((int) Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8); }
}

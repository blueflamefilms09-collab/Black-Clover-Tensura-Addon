package com.newuniverse.nusmp.labyrinth.mega.party;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.crucible.CrucibleVault;
import com.newuniverse.nusmp.labyrinth.mega.decennial.DecennialData;
import com.newuniverse.nusmp.labyrinth.mega.flow.FlowData;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import com.newuniverse.nusmp.labyrinth.mega.goal.GoalData;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.LockdownData;
import com.newuniverse.nusmp.labyrinth.mega.mechanics.MechanicsData;
import com.newuniverse.nusmp.labyrinth.mega.overstay.OverstayData;
import com.newuniverse.nusmp.labyrinth.seal.GatekeeperDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.Set;

/**
 * Why (7.50.0): one dungeon for the whole server ({@code party.oneDungeon}) must not be emptied for good by the first party that walks through it. A floor nobody has stood on for
 * {@code animeMultiverseFloorRenewMinutes} (a game rule) is fresh again for whoever comes next: its rooms, puzzles, stairs goals, boss, relic vault and chests. The renewal happens when somebody ARRIVES, so an empty
 * floor costs nothing and no chunk is loaded for it early. A floor that is never empty (the first floors of a busy server) gets its chests, puzzles and the rooms nobody stands in back at the
 * same pace; its boss, vault and stairs goals wait until it is empty. What must stay once per player, because it did when every party had a dungeon of its own, is written down with the player: a floor's
 * vault relic, its boss's item and its Metal Vessel go to a player (and the team near them) once.
 * Cost: once a second one floor lookup per player in the dungeon; a renewal is a few map removals and, on a boss floor, at most 24 door blocks and the vault's pedestals.
 */
public final class FloorRenewal {
    private FloorRenewal() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final String CHEST = "anime_multiverse_refill", TAKEN = "anime_multiverse_floor_prizes";

    /** The prizes a player gets once per floor. */
    public enum Prize { RELIC, BOSS_ITEM, VESSEL }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(FloorRenewal::onTick);
        gameBus.addListener(EventPriority.HIGH, FloorRenewal::onUse);
    }

    /** Is a floor last seen at {@code seen} (0 = never recorded) due for a renewal? Pure. */
    public static boolean due(long seen, long now, int minutes) { return minutes > 0 && (seen <= 0L || now < seen || now - seen >= minutes * 1200L); }

    private static void onTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 5 || !PartyService.oneDungeon()) return;
        ServerLevel level = MegaDungeon.level(server);
        if (level == null || level.players().isEmpty()) return;
        MegaData data = MegaData.get(server);
        long now = Math.max(1L, level.getGameTime());
        int minutes = NUGameRules.floorRenewMinutes(level);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            Sector s = data.sectorAt(p.blockPosition());
            if (s == null || !SectorGenerator.playable(s) || s.seenAt == now) continue;
            if (due(s.seenAt, now, minutes)) renew(level, s);
            else if (due(s.renewedAt, now, minutes)) refresh(level, s);
            s.seenAt = now;
            data.setDirty();
        }
    }

    /** What comes back even while somebody is on the floor: the rooms nobody stands in, the puzzles and the chests. */
    private static void refresh(ServerLevel level, Sector s) {
        MinecraftServer server = level.getServer();
        s.renewals++;
        s.renewedAt = Math.max(1L, level.getGameTime());
        Set<Integer> busy = new HashSet<>();
        for (ServerPlayer p : level.players()) {
            Room r = s.containsRegion(p.blockPosition()) ? s.roomAt(p.blockPosition()) : null;
            if (r != null) busy.add(r.id);
        }
        LockdownData rooms = LockdownData.get(server);
        for (Room r : s.rooms) if (!busy.contains(r.id)) rooms.forget(s.id, r.id);
        MechanicsData.get(server).forgetSector(s.id);
        MegaData.get(server).setDirty();
    }

    /** Makes one floor fresh. Also the admin's {@code /multiverse mega party renew}. */
    public static void renew(ServerLevel level, Sector s) {
        try {
            MinecraftServer server = level.getServer();
            refresh(level, s);
            GoalData.forgetFloor(server, s.id);
            OverstayData.forgetFloor(server, s.id);
            if (s.state == Sector.State.GUARDIAN_DEAD || s.state == Sector.State.UNSEALED || s.state == Sector.State.COMPLETE) {
                s.state = Sector.State.ACTIVE;                                          // the spent altar sees this and wakes (GuardianAltarBlockEntity)
                if (s.gatekeeper != null) GatekeeperDoorBlock.closeConnected(level, s.gatekeeper);
                if (s.vaultCenter != null) CrucibleVault.renew(level, s);
                FlowData.get(server).forget(s.id);
                DecennialData.get(server).renew(s.id);
            }
            MegaData.get(server).setDirty();
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] Floor {} of the shared dungeon could not be renewed completely", s.id, ex);
        }
    }

    // ---------------------------------------------------------------- chests
    private static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !MegaDungeon.in(level) || !PartyService.oneDungeon()) return;
        BlockPos pos = e.getPos();
        if (!(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity box)) return;
        Sector s = MegaDungeon.sectorAt(level, pos);
        if (s == null) return;
        refill(level, s, box);
        BlockState st = level.getBlockState(pos);
        if (st.getBlock() instanceof ChestBlock && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                && level.getBlockEntity(pos.relative(ChestBlock.getConnectedDirection(st))) instanceof RandomizableContainerBlockEntity half) refill(level, s, half);
    }

    /** An unopened chest writes down what it holds; one that was opened before the floor's last renewal gets it again. Items a player left inside stay (the game fills the free slots only). */
    static void refill(ServerLevel level, Sector s, RandomizableContainerBlockEntity box) {
        CompoundTag own = box.getPersistentData();
        if (box.getLootTable() != null) {
            CompoundTag t = new CompoundTag();
            t.putString("table", box.getLootTable().location().toString());
            t.putInt("renewals", s.renewals);
            own.put(CHEST, t);
            box.setChanged();
            return;
        }
        CompoundTag t = own.getCompound(CHEST);
        ResourceLocation table = ResourceLocation.tryParse(t.getString("table"));
        if (!t.contains("table") || table == null || t.getInt("renewals") >= s.renewals) return;
        box.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, table), level.getRandom().nextLong());
        t.putInt("renewals", s.renewals);
        own.put(CHEST, t);
        box.setChanged();
    }

    // ---------------------------------------------------------------- once per player
    /** May this player still take this prize of a floor? Always true while every party has a dungeon of its own. */
    public static boolean mayTake(ServerPlayer p, Prize what, int sectorId) { return !PartyService.oneDungeon() || !has(taken(p).getIntArray(what.name()), sectorId); }

    /** Writes a prize down for the player and the team that is with them. */
    public static void took(ServerPlayer p, Prize what, int sectorId) {
        if (!PartyService.oneDungeon()) return;
        for (ServerPlayer q : PartyService.questMembers(p)) mark(q, what, sectorId);
        mark(p, what, sectorId);
    }

    /** For the self-tests: the player is new to every floor again. */
    public static void forgetPrizes(ServerPlayer p) { p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).remove(TAKEN); }

    private static void mark(ServerPlayer p, Prize what, int sectorId) {
        CompoundTag all = taken(p);
        int[] ids = all.getIntArray(what.name());
        if (has(ids, sectorId)) return;
        int[] more = java.util.Arrays.copyOf(ids, ids.length + 1);
        more[ids.length] = sectorId;
        all.putIntArray(what.name(), more);
        CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);      // the part the game carries over a death
        kept.put(TAKEN, all);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
    }

    private static CompoundTag taken(ServerPlayer p) { return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(TAKEN); }

    static boolean has(int[] ids, int id) {
        for (int i : ids) if (i == id) return true;
        return false;
    }
}

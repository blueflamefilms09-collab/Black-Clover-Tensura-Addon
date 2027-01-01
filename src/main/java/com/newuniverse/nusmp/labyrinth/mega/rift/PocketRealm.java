package com.newuniverse.nusmp.labyrinth.mega.rift;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.gate.LabyrinthTravel;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.guard.LabyrinthGuardianEntity;
import com.newuniverse.nusmp.labyrinth.mega.hub.HubTravel;
import com.newuniverse.nusmp.labyrinth.mega.party.PartyService;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemText;
import com.newuniverse.nusmp.labyrinth.mega.system.ToastKind;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;

/**
 * Why: the instanced "Pocket Dimension" of a Type A rift. A real second dimension per rift would have to be created at run time, which NeoForge 1.21 does not support without a restart; so the
 * mod does what the Hub's plaza and the dungeon's own regions do: it gives every pocket a CELL of a far-away field of the Mega-Dungeon's dimension ({@link RiftRules#slotAt}), 192 blocks
 * apart and millions of blocks from any floor, builds the realm there on demand ({@link PocketBuilder}), tracks it here (saved, so a restart does not strand it), and clears it when it
 * collapses, freeing the cell. A pocket belongs to the rift that opened it: every player who steps into THAT rift joins the same realm, anyone else gets a realm of their own, and nobody can
 * walk from one cell into another (the cells are sealed rooms). It lives {@code pocketMinutes}, warns at 60, 30, 10, 5, 3, 2 and 1 seconds, and at the end throws everyone inside back to the place
 * they came in from (or their waypoint, or Floor 0), then removes everything it built and every entity in the cell. The state is a few numbers per pocket; the data lives in the overworld's
 * storage like the dungeon's own. Server thread only.
 */
public final class PocketRealm extends SavedData {
    private static final Logger LOG = LogUtils.getLogger();
    public static final String NAME = "nusmp_rift_pockets";
    /** Persistent data of a player inside a pocket: where they came from (dimension, position, rotation), and which slot. */
    public static final String RETURN = "nusmp_pocket_return", ORIGIN = "nusmp_pocket_origin";

    /** One live pocket. */
    public static final class Pocket {
        public int slot, floor;
        public String variant = "boss";
        public long seed, createdAt, expiresAt;
        public boolean bossDead, solved;
        /** 1.94.0: the game time the vault was opened (boss dead, puzzle solved, or an admin's skip); -1 while it has not been. */
        public long clearedAt = -1;
        public int pressed;
        public BlockPos[] plates = new BlockPos[0];
        public List<BlockPos> bars = new ArrayList<>();
        public BlockPos exit = BlockPos.ZERO, bossSpawn = BlockPos.ZERO, entry = BlockPos.ZERO;
        long lastLeft;
        /**
         * 1.99.0 (the exclusive tombs, docs/labyrinth/rift_pockets.md): the dungeon id of an EXCLUSIVE pocket ("" = a pocket of the old kinds, which every field above still describes), the
         * phase it is in (0 forming, 1 open, 2 collapsing, 3 clearing), the points of force the seal of its treasury has left, whether the seal is open and whether the primary relic was taken,
         * the rooms whose monsters have been woken (a bit each), the game time somebody was last inside and the collapse began, and the floor of the rift it was opened by.
         */
        public String pocketId = "";
        public int phase, sealHp, originFloor;
        public boolean sealOpen, relicTaken;
        public long activated, lastOccupied = -1, collapseStart = -1;

        /** Is this one of the exclusive tombs? */
        public boolean exclusive() { return !pocketId.isEmpty(); }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putInt("Slot", slot);
            t.putInt("Floor", floor);
            t.putString("Variant", variant);
            t.putLong("Seed", seed);
            t.putLong("Created", createdAt);
            t.putLong("Expires", expiresAt);
            t.putBoolean("BossDead", bossDead);
            t.putBoolean("Solved", solved);
            if (clearedAt >= 0) t.putLong("ClearedAt", clearedAt);
            t.putInt("Pressed", pressed);
            t.putLong("Exit", exit.asLong());
            t.putLong("BossSpawn", bossSpawn.asLong());
            t.putLong("Entry", entry.asLong());
            t.putLongArray("Plates", java.util.Arrays.stream(plates).mapToLong(BlockPos::asLong).toArray());
            t.putLongArray("Bars", bars.stream().mapToLong(BlockPos::asLong).toArray());
            if (exclusive()) {                                                                  // 1.99.0: only the exclusive tombs write these keys, so an old save and an old build read each other's
                t.putString("Pocket", pocketId);
                t.putInt("Phase", phase);
                t.putInt("SealHp", sealHp);
                t.putInt("OriginFloor", originFloor);
                t.putBoolean("SealOpen", sealOpen);
                t.putBoolean("RelicTaken", relicTaken);
                t.putLong("Activated", activated);
                t.putLong("LastOccupied", lastOccupied);
                t.putLong("CollapseStart", collapseStart);
            }
            return t;
        }

        static Pocket load(CompoundTag t) {
            Pocket p = new Pocket();
            p.slot = t.getInt("Slot");
            p.floor = t.getInt("Floor");
            p.variant = t.getString("Variant");
            p.seed = t.getLong("Seed");
            p.createdAt = t.getLong("Created");
            p.expiresAt = t.getLong("Expires");
            p.bossDead = t.getBoolean("BossDead");
            p.solved = t.getBoolean("Solved");
            p.clearedAt = t.contains("ClearedAt") ? t.getLong("ClearedAt") : -1;
            p.pressed = t.getInt("Pressed");
            p.exit = BlockPos.of(t.getLong("Exit"));
            p.bossSpawn = BlockPos.of(t.getLong("BossSpawn"));
            p.entry = BlockPos.of(t.getLong("Entry"));
            p.plates = java.util.Arrays.stream(t.getLongArray("Plates")).mapToObj(BlockPos::of).toArray(BlockPos[]::new);
            p.bars = new ArrayList<>();
            for (long l : t.getLongArray("Bars")) p.bars.add(BlockPos.of(l));
            if (t.contains("Pocket")) {
                p.pocketId = t.getString("Pocket");
                p.phase = t.getInt("Phase");
                p.sealHp = t.getInt("SealHp");
                p.originFloor = t.getInt("OriginFloor");
                p.sealOpen = t.getBoolean("SealOpen");
                p.relicTaken = t.getBoolean("RelicTaken");
                p.activated = t.getLong("Activated");
                p.lastOccupied = t.contains("LastOccupied") ? t.getLong("LastOccupied") : -1;
                p.collapseStart = t.contains("CollapseStart") ? t.getLong("CollapseStart") : -1;
            }
            return p;
        }

        public RiftRules.Variant variantKind() { return RiftRules.Variant.byId(variant); }
    }

    private final Map<Integer, Pocket> pockets = new LinkedHashMap<>();
    /** 3.48.3: seeds of rifts whose realm was cleared and has collapsed; such a rift cannot be entered again (no re-farming the chests). Capped, the oldest is forgotten first. */
    private final java.util.LinkedHashSet<Long> spent = new java.util.LinkedHashSet<>();
    static final int SPENT_CAP = 4096;

    /** Pure rule: may a rift with this seed open a NEW realm? */
    static boolean mayOpenNew(boolean switchOn, java.util.Set<Long> spentSeeds, long seed) { return !switchOn || !spentSeeds.contains(seed); }

    void markSpent(long seed) {
        spent.remove(seed);
        spent.add(seed);
        while (spent.size() > SPENT_CAP) { var it = spent.iterator(); it.next(); it.remove(); }
    }

    public static PocketRealm get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(PocketRealm::new, PocketRealm::load, null), NAME);
    }

    private static PocketRealm load(CompoundTag t, HolderLookup.Provider lookup) {
        PocketRealm r = new PocketRealm();
        ListTag list = t.getList("Pockets", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            Pocket p = Pocket.load(list.getCompound(i));
            r.pockets.put(p.slot, p);
        }
        for (long v : t.getLongArray("Spent")) r.spent.add(v);
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider lookup) {
        ListTag list = new ListTag();
        for (Pocket p : pockets.values()) list.add(p.save());
        t.put("Pockets", list);
        t.putLongArray("Spent", spent.stream().mapToLong(Long::longValue).toArray());
        return t;
    }

    public Map<Integer, Pocket> pockets() { return pockets; }

    public Pocket at(int slot) { return pockets.get(slot); }

    // ---------------------------------------------------------------- entering and leaving
    /**
     * A player stepped into a pocket rift: build the realm if this rift has none yet, and take them (and the party mates beside them) in. Since 1.94.0: a rift whose slot was freed and given to another
     * rift no longer opens that other rift's realm (the seeds are compared); a rift outside the Mega-Dungeon does not read a sector from its coordinates (they mean nothing there); a missing dimension
     * says so; a build that fails clears what it built; and each player is remembered with the rift they came through, so the way out puts them beside it and not inside it.
     */
    static void enter(ServerLevel from, ServerPlayer p, DimensionalRiftBlockEntity rift) {
        MinecraftServer server = from.getServer();
        ServerLevel mega = MegaDungeon.level(server);
        if (mega == null) {
            WaypointService.say(p, "pocket.nodim", "The hidden realm has no ground to stand on: the dungeon's dimension is not loaded.", ChatFormatting.GRAY);
            return;
        }
        if (rift.isExclusive()) {                                                                  // 1.99.0: a mega-rare rift leads to an exclusive tomb (docs/labyrinth/rift_pockets.md)
            com.newuniverse.nusmp.labyrinth.mega.rift.pocket.ExclusivePockets.enter(from, p, rift);
            return;
        }
        Sector here = RiftService.inMega(from) ? MegaData.get(server).sectorAt(rift.getBlockPos()) : null;
        if (here != null && !MegaDungeon.mayEnter(p, here.polarity)) return;                    // the lock says why
        PocketRealm realm = get(server);
        Pocket pocket = rift.slot() >= 0 ? realm.pockets.get(rift.slot()) : null;
        if (pocket != null && pocket.seed != rift.seed()) pocket = null;                         // the slot was freed and given to another rift: this rift's realm is gone
        if (pocket == null && !mayOpenNew(RiftConfig.get(RiftConfig.ONE_VISIT), realm.spent, rift.seed())) {
            WaypointService.say(p, "pocket.spent", "The tear is spent: the realm behind it has already been emptied.", ChatFormatting.GRAY);
            return;
        }
        if (pocket == null) pocket = realm.create(mega, from, rift, here);
        else realm.keepWhole(mega, pocket, here == null ? com.newuniverse.nusmp.labyrinth.mega.RegionTheme.GRAVITY : here.theme);        // 1.101.0: a realm that stands is read back before anybody walks into it
        if (pocket == null) {
            WaypointService.say(p, "pocket.full", "Every hidden realm is in use. Try again in a while.", ChatFormatting.GRAY);
            return;
        }
        List<ServerPlayer> group = new ArrayList<>();
        group.add(p);
        for (ServerPlayer o : from.players())
            if (o != p && o.distanceToSqr(p) <= 36 && !o.isSpectator() && PartyService.partyOf(o) == PartyService.partyOf(p) && (here == null || MegaDungeon.mayEnter(o, here.polarity))) group.add(o);
        for (ServerPlayer m : group) {
            CompoundTag r = new CompoundTag();
            r.putString("Dim", m.level().dimension().location().toString());
            r.putDouble("X", m.getX());
            r.putDouble("Y", m.getY());
            r.putDouble("Z", m.getZ());
            r.putFloat("Yaw", m.getYRot());
            r.putFloat("Pitch", m.getXRot());
            r.putInt("Slot", pocket.slot);
            r.putInt("RX", rift.getBlockPos().getX());                                           // 1.94.0: the rift they came through, so the way out can stand clear of it
            r.putInt("RY", rift.getBlockPos().getY());
            r.putInt("RZ", rift.getBlockPos().getZ());
            m.getPersistentData().put(RETURN, r);
            m.getPersistentData().put(ORIGIN, r.copy());
            BlockPos e = pocket.entry;
            mega.getChunk(e.getX() >> 4, e.getZ() >> 4);
            move(m, mega, e.getX() + 0.5, e.getY(), e.getZ() + 0.5, -90f, 0f);
            m.resetFallDistance();
            RiftService.title(m, Component.translatableWithFallback("message.anime_multiverse.mega.rift.pocket.title", "A hidden realm"),
                    Component.translatableWithFallback("message.anime_multiverse.mega.rift.pocket." + pocket.variant, pocket.variant.equals("boss") ? "Something old guards what is behind it." : "Press the plates in the order the wall shows."));
            mega.playSound(null, e, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.4f, 1.4f);
            NusmpEvents.fire(m, "mega.pocket", pocket.variant);
            PocketSwitch.welcome(mega, m, pocket);                                               // 1.101.0: where the lever is and when it works
        }
    }

    /**
     * Moves a player. A real player goes through {@code teleportTo} (which changes dimension); a stand-in of a self-test (a fake player has no connection, so cannot change dimension and is not moved by the
     * packet) is put down with {@code moveTo} when it is already in that level. False when it could not be moved.
     */
    public static boolean move(ServerPlayer p, ServerLevel to, double x, double y, double z, float yaw, float pitch) {
        if (p instanceof net.neoforged.neoforge.common.util.FakePlayer || p.connection == null) {
            if (p.level() != to) return false;
            p.moveTo(x, y, z, yaw, pitch);
            return true;
        }
        p.teleportTo(to, x, y, z, yaw, pitch);
        return true;
    }

    /**
     * 1.101.0: the realm is read back (doorways open, floors, bars, the lever, the chests, the exits) and what is missing is put right. Returns the problems it found (empty = whole; the list is what they WERE
     * before the repair). A repair that does not mend everything is logged; it does not throw (the tick must go on), the caller decides.
     */
    java.util.List<String> keepWhole(ServerLevel mega, Pocket p, com.newuniverse.nusmp.labyrinth.mega.RegionTheme theme) {
        java.util.List<String> gaps;
        try {
            gaps = PocketBuilder.verify(mega, p);
            if (gaps.isEmpty()) return gaps;
            int fixed = PocketBuilder.repair(mega, p, theme);
            LOG.warn("[anime_multiverse] The realm in slot {} was missing {} thing(s), e.g. '{}'; {} block(s) were put back.", p.slot, gaps.size(), gaps.get(0), fixed);
            setDirty();
            java.util.List<String> still = PocketBuilder.verify(mega, p);
            if (!still.isEmpty()) LOG.warn("[anime_multiverse] The realm in slot {} is still missing: {}", p.slot, still);
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] The check of the realm in slot {} failed: {}", p.slot, ex.toString());
            return java.util.List.of();
        }
        return gaps;
    }

    private Pocket create(ServerLevel mega, ServerLevel from, DimensionalRiftBlockEntity rift, Sector s) {
        int slot = RiftRules.firstFreeSlot(pockets.keySet(), RiftRules.MAX_SLOTS);
        if (slot < 0) return null;
        int floor = s == null ? 1 : s.firstFloor();
        Pocket p = new Pocket();
        p.slot = slot;
        p.floor = floor;
        p.seed = rift.seed();
        p.variant = RiftRules.variantFor(rift.seed(), RiftConfig.get(RiftConfig.BOSS_SHARE)).id();
        p.createdAt = mega.getGameTime();
        p.expiresAt = p.createdAt + 20L * 60L * RiftConfig.get(RiftConfig.POCKET_MINUTES);
        try {
            com.newuniverse.nusmp.labyrinth.mega.RegionTheme theme = s == null ? com.newuniverse.nusmp.labyrinth.mega.RegionTheme.GRAVITY : s.theme;
            PocketBuilder.build(mega, p, theme);
            java.util.List<String> gaps = keepWhole(mega, p, theme);                              // 1.101.0: nobody is taken into a realm that is not whole: read it back, mend it, and refuse if it still is not
            if (!gaps.isEmpty()) {
                java.util.List<String> still = PocketBuilder.verify(mega, p);
                if (!still.isEmpty()) throw new IllegalStateException("the realm is not whole: " + still);
            }
        } catch (RuntimeException | LinkageError ex) {
            PocketBuilder.clear(mega, slot);                                                     // 1.94.0: a half-built realm is cleared, not left in the cell
            throw ex;
        }
        pockets.put(slot, p);
        setDirty();
        rift.aimPocket(slot);
        return p;
    }

    /** Where a player is put down when they come out of a pocket, as {x, y, z}: where they stood going in, unless that is inside the tear they went through, then the nearest free spot on a ring round it. */
    public static double[] returnSpot(ServerLevel to, CompoundTag r) {
        double x = r.getDouble("X"), y = r.getDouble("Y"), z = r.getDouble("Z");
        if (!r.contains("RX")) return new double[]{x, y, z};
        int rx = r.getInt("RX"), ry = r.getInt("RY"), rz = r.getInt("RZ");
        if (!RiftRules.inTear(rx, ry, rz, x, y, z)) return new double[]{x, y, z};
        for (double[] c : RiftRules.exitRing(rx, rz, x, z, RiftRules.EXIT_RING, r.getFloat("Yaw"))) {
            int bx = (int) Math.floor(c[0]), bz = (int) Math.floor(c[1]);
            for (int fy = ry + 1; fy >= ry - 2; fy--) {
                BlockPos feet = new BlockPos(bx, fy, bz);
                if (free(to, feet)) return new double[]{c[0], fy, c[1]};
            }
        }
        return new double[]{x, y, z};                                                            // closed in on every side: the old spot, the tear's own cooldown still holds
    }

    private static boolean free(ServerLevel l, BlockPos feet) {
        return l.getBlockState(feet).getCollisionShape(l, feet).isEmpty() && l.getBlockState(feet.above()).getCollisionShape(l, feet.above()).isEmpty()
                && !l.getBlockState(feet.below()).getCollisionShape(l, feet.below()).isEmpty() && l.getBlockState(feet).getFluidState().isEmpty();
    }

    /** 1.94.0 (escape rules): the exit as a public entry for {@code /dungeon unstuck}, so a player in a pocket realm is taken out through the same door as the exit rift. */
    public static void leaveForRescue(ServerLevel level, ServerPlayer p) { leave(level, p); }

    /** The exit: back to where the player came from; if that is gone, their waypoint; if that is gone too, Floor 0, and at the very last the labyrinth's own way out. */
    public static void leave(ServerLevel level, ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (Labyrinth.inMega(p.level()) && RiftRules.slotAt(p.getX(), p.getZ()) < 0 && !p.getPersistentData().contains(RETURN)) return;   // already out of the realm (a second exit call): stay on the floor, never fall through to the lobby
        CompoundTag r = p.getPersistentData().getCompound(RETURN);
        if (r.isEmpty()) r = p.getPersistentData().getCompound(ORIGIN);                          // the back-up copy of the way home
        p.getPersistentData().remove(RETURN);
        p.getPersistentData().remove(ORIGIN);
        ServerLevel to = null;
        if (!r.isEmpty()) {
            var id = net.minecraft.resources.ResourceLocation.tryParse(r.getString("Dim"));
            if (id != null) to = server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, id));
        }
        if (to != null && !(Labyrinth.inMega(to) && RiftRules.slotAt(r.getDouble("X"), r.getDouble("Z")) >= 0)) {
            to.getChunk((int) Math.floor(r.getDouble("X")) >> 4, (int) Math.floor(r.getDouble("Z")) >> 4);
            double[] at = returnSpot(to, r);
            if (move(p, to, at[0], at[1], at[2], r.getFloat("Yaw"), r.getFloat("Pitch"))) {
                p.resetFallDistance();
                to.playSound(null, p.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5f, 1.3f);
                return;
            }
        }
        if (WaypointService.returnToWaypoint(p)) return;
        if (HubTravel.enabled() && HubTravel.available(server)) HubTravel.returnToPlaza(p);
        else LabyrinthTravel.leave(p);                                                           // 1.94.0: nothing to return to and no Hub: the labyrinth's own way out (origin, bed or world spawn), not the void under a cleared cell
    }

    // ---------------------------------------------------------------- clearing: the vault opens
    /**
     * The vault of a pocket opens (the secret boss died, the puzzle was solved, the boss was lost, or an admin skipped it): the bars lift, the players inside are told with the System's reward pop-up and the
     * quest event fires. False when it was open already. Every way of clearing goes through here, so they all do the same.
     */
    public boolean clear(ServerLevel level, Pocket pocket, String how) {
        if (pocket.exclusive()) return false;                                                   // 1.99.0: an exclusive tomb's vault is its sealed treasury (ExclusivePockets)
        if (pocket.bossDead || pocket.solved) return false;
        boolean boss = pocket.variantKind() == RiftRules.Variant.BOSS;
        if (boss) pocket.bossDead = true;
        else pocket.solved = true;
        pocket.clearedAt = level.getGameTime();
        setDirty();
        PocketBuilder.openVault(level, pocket);
        com.newuniverse.nusmp.relics.djinn.DjinnSources.riftCleared(level, playersIn(level, pocket.slot), RiftConfig.DJINN_SEAL_CHANCE.get());   // 3.50.0: a way to find a Djinn Seal
        com.newuniverse.nusmp.manacore.ManaCoreDrops.riftCleared(level, playersIn(level, pocket.slot), 0.03);   // 3.51.0: a small chance of an ancient rank Mana Core
        for (ServerPlayer m : playersIn(level, pocket.slot)) {
            m.displayClientMessage(Component.translatableWithFallback(boss ? "message.anime_multiverse.mega.rift.boss.dead" : "message.anime_multiverse.mega.rift.puzzle.solved",
                    boss ? "The guardian falls. The bars lift. The vault is open." : "The bars lift. The vault is open.").withStyle(ChatFormatting.GOLD), true);
            SystemSync.toast(m, ToastKind.REWARD, SystemText.TOAST_RIFT_CLEARED);
            NusmpEvents.fire(m, "mega.pocket_cleared", pocket.variant);
        }
        LOG.debug("[anime_multiverse] The pocket in slot {} was cleared ({}).", pocket.slot, how);
        return true;
    }

    // ---------------------------------------------------------------- the clock
    /** Every second: warn, collapse the ones that ran out or were left empty, and make sure a secret boss that went missing does not lock the vault for good. */
    void tick(ServerLevel mega) {
        long now = mega.getGameTime();
        List<Pocket> gone = new ArrayList<>();
        for (Pocket p : new ArrayList<>(pockets.values())) {
            long left = p.expiresAt - now;
            int warn = RiftRules.warnSeconds(left, p.lastLeft == 0 ? left + 20 : p.lastLeft);
            p.lastLeft = left;
            List<ServerPlayer> in = playersIn(mega, p.slot);
            if (p.exclusive()) {                                                                // 1.99.0: the exclusive tombs keep their own clock, rooms and collapse
                try {
                    if (com.newuniverse.nusmp.labyrinth.mega.rift.pocket.ExclusivePockets.tick(mega, this, p, in, now, warn)) gone.add(p);
                } catch (RuntimeException ex) {
                    LOG.warn("[anime_multiverse] The exclusive pocket in slot {} failed its tick (further detail at debug): {}", p.slot, ex.toString());
                    LOG.debug("exclusive pocket tick", ex);
                }
                continue;
            }
            if (warn > 0) for (ServerPlayer m : in) m.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.mega.rift.pocket.collapse", "The realm is collapsing: %s seconds.", warn)
                    .withStyle(warn <= 10 ? ChatFormatting.RED : ChatFormatting.LIGHT_PURPLE), true);
            if (!in.isEmpty()) {
                watchBoss(mega, p, now);
                if (!p.bossDead && !p.exclusive()) {                                           // 5.31.0: the new moves of the realm's secret boss
                    for (LabyrinthGuardianEntity b : mega.getEntitiesOfClass(LabyrinthGuardianEntity.class, PocketBuilder.bounds(p.slot), x -> x.isAlive() && x.getTags().contains(PocketBuilder.BOSS_TAG)))
                        com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketBossMoves.tick(mega, b, in, now, p.seed);
                }
                PocketSwitch.tick(mega, this, p, in, now);                                      // 1.101.0: the lever's cue and word, and the vault that opens by itself so nobody is stuck
                if ((now / 20) % 5 == 0) keepWhole(mega, p, com.newuniverse.nusmp.labyrinth.mega.RegionTheme.GRAVITY);   // 1.101.0: the watchdog
            }
            boolean cleared = p.bossDead || p.solved;
            long sinceCleared = p.clearedAt < 0 ? now - p.createdAt : now - p.clearedAt;
            if (left <= 0 || RiftRules.collapseEmpty(in.isEmpty(), cleared, now - p.createdAt, sinceCleared)) gone.add(p);
        }
        for (Pocket p : gone) collapse(mega, p);
    }

    /** A boss pocket with people in it but no secret boss in its arena (it never spawned, or something removed it): the vault opens, the delvers are not locked out of what they came for. */
    private void watchBoss(ServerLevel mega, Pocket p, long now) {
        if (p.exclusive()) return;
        if (p.variantKind() != RiftRules.Variant.BOSS || p.bossDead || now - p.createdAt < 100) return;
        boolean alive = !mega.getEntitiesOfClass(LabyrinthGuardianEntity.class, PocketBuilder.bounds(p.slot), g -> g.isAlive() && g.getTags().contains(PocketBuilder.BOSS_TAG)).isEmpty();
        if (!alive) clear(mega, p, "boss_lost");
    }

    public static List<ServerPlayer> playersIn(ServerLevel mega, int slot) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer m : mega.players()) if (RiftRules.slotAt(m.getX(), m.getZ()) == slot) out.add(m);
        return out;
    }

    /** Throws everybody out, clears the cell and frees the slot. */
    void collapse(ServerLevel mega, Pocket p) {
        if (p.exclusive()) {                                                                    // 1.99.0: throws everybody out, then clears the tomb over the next ticks and frees the slot when it is clear
            com.newuniverse.nusmp.labyrinth.mega.rift.pocket.ExclusivePockets.collapse(mega, this, p);
            return;
        }
        for (ServerPlayer m : playersIn(mega, p.slot)) {
            m.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.mega.rift.pocket.gone", "The realm folds shut behind you.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            leave(mega, m);
        }
        AABB box = PocketBuilder.bounds(p.slot);
        for (Entity e : mega.getEntitiesOfClass(Entity.class, box, en -> !(en instanceof ServerPlayer))) e.discard();
        PocketBuilder.clear(mega, p.slot);
        pockets.remove(p.slot);
        if (p.bossDead || p.solved) markSpent(p.seed);
        setDirty();
    }

    /** 1.99.0: the pockets of the exclusive kind that are alive (the cap on concurrent tombs counts them). */
    public int exclusiveCount() {
        int n = 0;
        for (Pocket p : pockets.values()) if (p.exclusive()) n++;
        return n;
    }

    /** Collapses a pocket by slot (admin). */
    public boolean collapseSlot(ServerLevel mega, int slot) {
        Pocket p = pockets.get(slot);
        if (p == null) return false;
        collapse(mega, p);
        return true;
    }
}

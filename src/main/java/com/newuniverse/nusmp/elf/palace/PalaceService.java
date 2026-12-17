package com.newuniverse.nusmp.elf.palace;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.elf.palace.PalacePlan.Built;
import com.newuniverse.nusmp.elf.palace.PalacePlan.Layer;
import com.newuniverse.nusmp.elf.palace.PalacePlan.Room;
import com.newuniverse.nusmp.elf.palace.PalacePlan.Tube;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Why (5.48.0): runs the Shadow Palace dimension ({@code anime_multiverse:shadow_palace}, a void with ten sphere rooms): builds it in slices (like the realm builder: at most
 * {@link #PER_TICK} blocks and {@link #NANOS} ns a tick), builds Da'at when asked, carries players along the lift tubes, keeps the rooms' guardians, catches falls, and answers where
 * the entrance, Da'at and Keter are. Server only; state is one saved version number, the room guardians (by UUID, at most {@link #GUARDS} a room) and nothing per player.
 * Worst case per tick: the lift test for every player in the palace (at most 16 in an event) against 24 tube segments; per second: one scan of the rooms with players in them.
 */
public final class PalaceService {
    private PalaceService() {}

    private static final Logger LOG = LogUtils.getLogger();
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "shadow_palace"));
    public static final int PER_TICK = 3000, GUARDS = 3, ROOMS_TO_OPEN_DAAT = 5, VERSION = 1;
    public static final long NANOS = 6_000_000L;
    public static final double LIFT_SPEED = 0.55;

    // ---------------------------------------------------------------- saved state
    public static final class Data extends SavedData {
        public int built;
        public boolean daat;

        static Data get(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null), "nusmp_shadow_palace"); }

        private static Data load(CompoundTag t, HolderLookup.Provider p) { Data d = new Data(); d.built = t.getInt("built"); d.daat = t.getBoolean("daat"); return d; }

        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider p) { t.putInt("built", built); t.putBoolean("daat", daat); return t; }
    }

    private static final class Job {
        final ServerLevel level; final Built plan; final boolean daat; int layer, wrote;
        long idx;
        Job(ServerLevel l, Built p, boolean d) { level = l; plan = p; daat = d; }
    }

    private static final List<Job> JOBS = new ArrayList<>();
    private static final Map<Integer, List<UUID>> GUARDS_BY_ROOM = new HashMap<>();
    private static boolean armed;
    private static final Map<String, BlockState> STATES = new HashMap<>();

    public static void register(IEventBus game) {
        game.addListener(PalaceService::onTick);
        game.addListener((ServerStoppedEvent e) -> { JOBS.clear(); GUARDS_BY_ROOM.clear(); armed = false; });
    }

    public static ServerLevel level(MinecraftServer server) { return server.getLevel(KEY); }

    public static boolean built(MinecraftServer server) { return level(server) != null && Data.get(server).built >= VERSION && JOBS.isEmpty(); }

    public static boolean daatOpen(MinecraftServer server) { return Data.get(server).daat; }

    // ---------------------------------------------------------------- building
    /** Computes the geometry on a worker thread (pure code) so the server thread never waits for it. */
    public static void warm() { CompletableFuture.runAsync(() -> { PalacePlan.base(); PalacePlan.daat(); }); }

    /** Starts the build of the palace if it is missing. Returns true when it is ready now. */
    public static boolean ensureBuilt(MinecraftServer server) {
        ServerLevel l = level(server);
        if (l == null) return false;
        Data d = Data.get(server);
        if (d.built >= VERSION) return JOBS.isEmpty();
        if (JOBS.stream().noneMatch(j -> !j.daat)) JOBS.add(new Job(l, PalacePlan.base(), false));
        return false;
    }

    /** Forms Da'at (once). */
    public static void openDaat(MinecraftServer server) {
        ServerLevel l = level(server);
        Data d = Data.get(server);
        if (l == null || d.daat || JOBS.stream().anyMatch(j -> j.daat)) return;
        JOBS.add(new Job(l, PalacePlan.daat(), true));
    }

    private static void onTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        try {
            if (!JOBS.isEmpty()) build(server);
            ServerLevel l = level(server);
            if (l == null || l.players().isEmpty()) return;
            lift(l);
            if (server.getTickCount() % 20 == 0) second(server, l);
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] The Shadow Palace skipped a tick: {}", ex.toString());
        }
    }

    private static BlockState state(String id) {
        return STATES.computeIfAbsent(id, k -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(k)).orElse(net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE).defaultBlockState());
    }

    private static void build(MinecraftServer server) {
        long t0 = System.nanoTime();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        Job j = JOBS.get(0);
        int n = 0;
        while (j.layer < j.plan.layers().size()) {
            Layer layer = j.plan.layers().get(j.layer);
            BlockState st = state(layer.block());
            long[] cells = layer.cells();
            while (j.idx < cells.length) {
                long c = cells[(int) j.idx++];
                m.set(PalacePlan.x(c), PalacePlan.y(c), PalacePlan.z(c));
                j.level.setBlock(m, st, 2);
                if (++n >= PER_TICK || ((n & 255) == 0 && System.nanoTime() - t0 > NANOS)) return;
            }
            j.layer++;
            j.idx = 0;
        }
        Data d = Data.get(server);
        if (j.daat) d.daat = true; else d.built = VERSION;
        d.setDirty();
        JOBS.remove(0);
        LOG.info("[anime_multiverse] The Shadow Palace {} is built.", j.daat ? "Da'at" : "rooms and tubes");
    }

    // ---------------------------------------------------------------- places
    public static Vec3 arrival(int room) { Room r = PalacePlan.ROOMS.get(room); return new Vec3(r.x() + 0.5, r.floorY() + 1.0, 0.5); }

    /** A pad beside the tube end, inside the room, for the player who has just come up the tube. */
    private static Vec3 padFor(Tube t, boolean atB) {
        int room = atB ? t.b() : t.a();
        Room r = PalacePlan.ROOMS.get(room);
        double px = atB ? t.bx() : t.ax(), pz = atB ? t.bz() : t.az();
        double dx = r.x() - px, dz = -pz, len = Math.max(1e-6, Math.sqrt(dx * dx + dz * dz));
        return new Vec3(px + dx / len * 5.0, r.floorY() + 1.0, pz + dz / len * 5.0);
    }

    // ---------------------------------------------------------------- the lift (per tick, only players in the palace)
    private static void lift(ServerLevel l) {
        List<Tube> tubes = new ArrayList<>(PalacePlan.base().tubes());
        if (Data.get(l.getServer()).daat) tubes.addAll(PalacePlan.daat().tubes());
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator() || p.getAbilities().flying) continue;
            for (Tube t : tubes) {
                double dx = t.bx() - t.ax(), dy = t.by() - t.ay(), dz = t.bz() - t.az(), len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double px = p.getX() - t.ax(), py = p.getY() + 0.9 - t.ay(), pz = p.getZ() - t.az();
                double along = (px * dx + py * dy + pz * dz) / (len * len);
                if (along < -0.02 || along > 1.02) continue;
                double cx = dx * along - px, cy = dy * along - py, cz = dz * along - pz;
                if (cx * cx + cy * cy + cz * cz > 2.2 * 2.2) continue;
                Vec3 look = p.getLookAngle();
                boolean toB = look.x * dx + look.y * dy + look.z * dz >= 0 ? true : false;
                if (p.isShiftKeyDown()) toB = !toB;
                double dist = (toB ? 1 - along : along) * len;
                if (dist < 2.0 && (toB ? along > 0.9 : along < 0.1)) {              // arrived: stand on the pad beside the far port
                    Vec3 pad = padFor(t, toB);
                    p.teleportTo(pad.x, pad.y, pad.z);
                    p.fallDistance = 0;
                    break;
                }
                double s = toB ? 1 : -1;
                p.setDeltaMovement(dx / len * s * LIFT_SPEED, dy / len * s * LIFT_SPEED + 0.04, dz / len * s * LIFT_SPEED);
                p.hurtMarked = true;
                p.fallDistance = 0;
                break;
            }
        }
    }

    // ---------------------------------------------------------------- the second: guardians, falls
    /** Rooms (indexes) whose guardians were all felled. */
    public static int cleared(ServerLevel l) {
        int n = 0;
        for (Map.Entry<Integer, List<UUID>> e : GUARDS_BY_ROOM.entrySet()) {
            e.getValue().removeIf(id -> !(l.getEntity(id) instanceof net.minecraft.world.entity.LivingEntity le) || !le.isAlive());
            if (e.getValue().isEmpty() && e.getKey() != PalacePlan.KETER) n++;
        }
        return n;
    }

    /** The event turns the guardians on while the palace is the arena and off again at the end. */
    public static void arm(boolean on, MinecraftServer server) {
        armed = on;
        if (!on) {
            ServerLevel l = level(server);
            if (l != null) for (List<UUID> g : GUARDS_BY_ROOM.values()) for (UUID id : g) { Entity en = l.getEntity(id); if (en != null) en.discard(); }
            GUARDS_BY_ROOM.clear();
        }
    }

    private static void second(MinecraftServer server, ServerLevel l) {
        for (ServerPlayer p : l.players()) {
            if (p.getY() < 5) {                                                      // fell out of the palace: back to the entrance
                Vec3 a = arrival(0);
                p.teleportTo(a.x, a.y, a.z);
                p.fallDistance = 0;
            }
        }
        if (!armed) return;
        int alive = 0;
        for (List<UUID> g : GUARDS_BY_ROOM.values()) alive += g.size();
        for (ServerPlayer p : l.players()) {
            int room = PalacePlan.roomAt(p.getX(), p.getY(), p.getZ(), PalacePlan.ROOMS.size() - 1);
            if (room < 0 || room == PalacePlan.KETER || GUARDS_BY_ROOM.containsKey(room) || alive + GUARDS > 24) continue;
            List<UUID> g = new ArrayList<>();
            Room r = PalacePlan.ROOMS.get(room);
            for (int i = 0; i < GUARDS; i++) {
                Vindicator v = EntityType.VINDICATOR.create(l);
                if (v == null) continue;
                double a = i * 2.1 + room;
                v.moveTo(r.x() + 0.5 + Math.cos(a) * 8, r.floorY() + 1.0, 0.5 + Math.sin(a) * 8, 0f, 0f);
                v.setCustomName(Component.literal("Elf of " + r.name()).withStyle(ChatFormatting.DARK_PURPLE));
                v.setPersistenceRequired();
                v.addTag(com.newuniverse.nusmp.elf.ElfEvent.HOST_TAG);
                AttributeInstance hp = v.getAttribute(Attributes.MAX_HEALTH);
                if (hp != null) { hp.setBaseValue(80); v.setHealth(80f); }
                v.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
                v.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
                for (EquipmentSlot s : EquipmentSlot.values()) v.setDropChance(s, 0f);
                v.setTarget(p);
                if (l.addFreshEntity(v)) g.add(v.getUUID());
            }
            GUARDS_BY_ROOM.put(room, g);
            alive += g.size();
        }
    }
}

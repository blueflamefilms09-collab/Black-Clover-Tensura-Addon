package com.newuniverse.nusmp.staffs;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.arc.nameless.NamelessReward;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.relics.ActBody;
import com.newuniverse.nusmp.relics.ActCtx;
import com.newuniverse.nusmp.relics.CostMath;
import com.newuniverse.nusmp.relics.Fx;
import com.newuniverse.nusmp.staffs.StaffRules.Move;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the server side of the staff moves (docs/owner/handoff/staff_abilities_table.md). Cooldowns are per player UUID and move (so a relog does not clear them and the Dark Master staff's two moves
 * do not share one), damage and targeting are the relics' own helpers (balance law, PvP cap, allies spared), nothing spawns an entity. Worst case per tick: {@link StaffRules#MAX_HAUNTS} spectre
 * calls, each one scan of an 8 block box every 2 seconds, and {@link StaffRules#MAX_BURSTS} embers in the air.
 */
public final class StaffMoves {
    private StaffMoves() {}

    public static final String SOULS = "NmSouls";

    private record Haunt(UUID caster, ResourceKey<Level> dim, long until, long next) {}

    private record Burst(UUID caster, ResourceKey<Level> dim, Vec3 at, long when) {}

    private static final Map<UUID, Map<Move, Long>> COOLDOWNS = new HashMap<>();
    private static final List<Haunt> HAUNTS = new ArrayList<>();
    private static final List<Burst> BURSTS = new ArrayList<>();

    static void init() {
        NeoForge.EVENT_BUS.addListener(StaffMoves::tick);
        NeoForge.EVENT_BUS.addListener(StaffMoves::onDeath);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> { COOLDOWNS.clear(); HAUNTS.clear(); BURSTS.clear(); });
    }

    /** Admin: forget a player's staff cooldowns. */
    public static void reset(ServerPlayer p) { COOLDOWNS.remove(p.getUUID()); }

    // ------------------------------------------------------------------ the items' use()
    /**
     * Right click with one of the five staffs. Returns null when the item should do what it always did: the switch is off, or the sceptre has a Veldanava pick to offer.
     */
    public static InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand, String itemId) {
        ItemStack stack = player.getItemInHand(hand);
        if (!StaffConfig.newMoves() || StaffRules.moveOf(itemId, false) == null) return null;
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        if ("nameless_sceptre".equals(itemId) && NamelessReward.pending(p) > 0) return null;
        Move move = StaffRules.moveOf(itemId, p.isShiftKeyDown());
        if (!cast(p, stack, move, false)) return InteractionResultHolder.fail(stack);
        p.getCooldowns().addCooldown(stack.getItem(), "dark_master_staff".equals(itemId) ? 10 : move.cooldown);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /** Does one move. {@code free} (admin) skips the cooldown, the cost and the soul. False when nothing happened (nothing is spent then). */
    public static boolean cast(ServerPlayer p, ItemStack stack, Move move, boolean free) {
        long now = p.server.overworld().getGameTime();
        Map<Move, Long> own = COOLDOWNS.computeIfAbsent(p.getUUID(), u -> new HashMap<>());
        long readyAt = own.getOrDefault(move, 0L);
        if (!free && !StaffRules.ready(readyAt, now)) return refuse(p, move.label + " is ready in " + StaffRules.secondsLeft(readyAt, now) + " s.");

        LivingEntity aimed = null;
        if (move == Move.WISP_LIGHT) aimed = aimed(p, StaffRules.WISP_RANGE);
        if (move == Move.SOUL_HARVEST) aimed = aimed(p, StaffRules.SOUL_RANGE);
        if ((move == Move.WISP_LIGHT || move == Move.SOUL_HARVEST) && aimed == null) return refuse(p, "Nothing in front of you to strike.");
        if (move == Move.SOUL_HARVEST && !free && souls(stack) <= 0) return refuse(p, "The sceptre holds no souls yet. Kill with it in your hand.");
        if (move == Move.SPECTRE_CALL && HAUNTS.size() >= StaffRules.MAX_HAUNTS) return refuse(p, "The dead are busy. Try again soon.");
        if (move == Move.EMBER_WAKE && BURSTS.size() >= StaffRules.MAX_BURSTS) return refuse(p, "Too many embers are in the air.");
        if (!free && !pay(p, move.mana)) return refuse(p, move.label + ": not enough mana.");

        ServerLevel level = p.serverLevel();
        switch (move) {
            case WISP_LIGHT -> {
                StaffFx.send(level, StaffFx.Kind.WISP, StaffFx.hand(p), StaffFx.chest(aimed), 1f);
                Fx.damage(p, aimed, move.damage, "minecraft:magic");
                Fx.addEffect(aimed, "minecraft:glowing", StaffRules.WISP_GLOW, 0);
            }
            case ASH_HYMN -> {
                StaffFx.send(level, StaffFx.Kind.ASH, StaffFx.hand(p), p.getEyePosition().add(p.getLookAngle().scale(StaffRules.ASH_RANGE)), 1f);
                Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
                for (LivingEntity t : Fx.foesAround(p, StaffRules.ASH_RANGE)) {
                    Vec3 to = t.getBoundingBox().getCenter().subtract(eye);
                    if (to.length() > 1.2 && to.normalize().dot(look) < StaffRules.ASH_CONE) continue;
                    Fx.damage(p, t, move.damage, "minecraft:magic");
                    t.setRemainingFireTicks(StaffRules.ASH_FIRE);
                }
            }
            case EMBER_WAKE -> {
                Vec3 eye = p.getEyePosition();
                LivingEntity foe = aimed(p, StaffRules.EMBER_RANGE);
                Vec3 at;
                if (foe != null) at = foe.getBoundingBox().getCenter();
                else {
                    HitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(StaffRules.EMBER_RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                    at = hit.getLocation();
                }
                int flight = StaffRules.flight(at.distanceTo(eye));
                StaffFx.send(level, StaffFx.Kind.EMBER_THROW, StaffFx.hand(p), at, flight);
                BURSTS.add(new Burst(p.getUUID(), level.dimension(), at, now + flight));
            }
            case SPECTRE_CALL -> {
                StaffFx.follow(level, StaffFx.Kind.SPECTRE_RISE, p, 1f);
                HAUNTS.removeIf(h -> h.caster.equals(p.getUUID()));
                HAUNTS.add(new Haunt(p.getUUID(), level.dimension(), now + StaffRules.SPECTRE_TICKS, now + StaffRules.SPECTRE_EVERY));
            }
            case GRAVE_CHILL -> {
                StaffFx.send(level, StaffFx.Kind.CHILL, p.position(), p.position().add(0, 1, 0), (float) StaffRules.CHILL_RADIUS);
                for (LivingEntity t : Fx.foesAround(p, StaffRules.CHILL_RADIUS)) {
                    Fx.damage(p, t, move.damage, "minecraft:magic");
                    Fx.addEffect(t, "minecraft:slowness", StaffRules.CHILL_TICKS, 1);
                    Fx.addEffect(t, "minecraft:wither", StaffRules.CHILL_TICKS, 0);
                }
            }
            case SOUL_HARVEST -> {
                if (!free) setSouls(stack, souls(stack) - 1);
                StaffFx.send(level, StaffFx.Kind.SOUL_THROW, StaffFx.hand(p), StaffFx.chest(aimed), 1f);
                Fx.damage(p, aimed, move.damage, "minecraft:magic");
                p.displayClientMessage(Component.literal("Souls: " + souls(stack) + "/" + StaffRules.MAX_SOULS).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        }
        if (!free) own.put(move, now + move.cooldown);
        if (!free && move == Move.SPECTRE_CALL) NusmpEvents.fire(p, "staff.spectre");
        if (!free && move == Move.SOUL_HARVEST) NusmpEvents.fire(p, "staff.soul");
        return true;
    }

    private static boolean refuse(ServerPlayer p, String why) {
        p.displayClientMessage(Component.literal(why).withStyle(ChatFormatting.GRAY), true);
        return false;
    }

    /** The foe nearest the look line within range (the same narrow cone the relic bolts use). */
    static LivingEntity aimed(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.93;
        for (LivingEntity t : Fx.foesAround(p, range)) {
            Vec3 to = t.getBoundingBox().getCenter().subtract(eye);
            if (to.lengthSqr() < 1.0e-4) continue;
            double dot = to.normalize().dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = t;
            }
        }
        return best;
    }

    /** The relic engine's mana law: a percent of the maximum magicules, aura covering what they cannot. */
    private static boolean pay(ServerPlayer p, int percent) {
        if (p.isCreative() || percent <= 0) return true;
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return true;
        CostMath.Pooled c = CostMath.spendPooled(ex.getMagicule(), ex.getAura(), EnergyHelper.getMaxMagicule(p) * percent / 100.0 * NUConfig.DM_COST_MULT.get());
        if (!c.ok()) return false;
        ex.setMagicule(c.first());
        ex.setAura(c.second());
        ex.markDirty();
        return true;
    }

    /** The move lines of a staff's tooltip (none while the switch is off). */
    public static void tooltip(String itemId, ItemStack stack, List<Component> tip) {
        if (!StaffConfig.newMoves()) return;
        for (int i = 0; i < 2; i++) {
            Move m = StaffRules.moveOf(itemId, i == 1);
            if (m == null || (i == 1 && m == StaffRules.moveOf(itemId, false))) continue;
            tip.add(Component.translatableWithFallback("anime_multiverse.staffs." + m.id, m.label + (i == 1 ? " (sneak + use)" : " (use)")).withStyle(ChatFormatting.GOLD));
        }
        if (StaffRules.moveOf(itemId, false) == Move.SOUL_HARVEST) tip.add(Component.literal("Souls: " + souls(stack) + "/" + StaffRules.MAX_SOULS).withStyle(ChatFormatting.DARK_PURPLE));
    }

    // ------------------------------------------------------------------ souls (kept on the sceptre)
    public static int souls(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d == null ? 0 : d.copyTag().getInt(SOULS);
    }

    public static void setSouls(ItemStack stack, int n) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putInt(SOULS, Math.max(0, Math.min(StaffRules.MAX_SOULS, n))));
    }

    private static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p || !StaffConfig.newMoves() || e.isCanceled()) return;
        ItemStack stack = p.getMainHandItem();
        if (!"nameless_sceptre".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()) || souls(stack) >= StaffRules.MAX_SOULS) return;
        setSouls(stack, StaffRules.addSoul(souls(stack)));
        StaffFx.send(p.serverLevel(), StaffFx.Kind.SOUL_KILL, StaffFx.chest(e.getEntity()), StaffFx.chest(p), 1f);
    }

    // ------------------------------------------------------------------ spectres and embers
    private static void tick(ServerTickEvent.Post e) {
        if (HAUNTS.isEmpty() && BURSTS.isEmpty()) return;
        MinecraftServer server = e.getServer();
        long now = server.overworld().getGameTime();
        for (Iterator<Burst> it = BURSTS.iterator(); it.hasNext(); ) {
            Burst b = it.next();
            if (now < b.when) continue;
            it.remove();
            ServerPlayer p = server.getPlayerList().getPlayer(b.caster);
            if (p == null || !p.isAlive() || p.level().dimension() != b.dim) continue;
            ServerLevel level = p.serverLevel();
            StaffFx.send(level, StaffFx.Kind.EMBER_BURST, b.at, b.at, (float) StaffRules.EMBER_RADIUS);
            for (LivingEntity t : Fx.foesNear(p, b.at, StaffRules.EMBER_RADIUS, 16)) {
                Fx.damage(p, t, Move.EMBER_WAKE.damage, "minecraft:magic");
                t.setRemainingFireTicks(StaffRules.EMBER_FIRE);
            }
        }
        for (int i = HAUNTS.size() - 1; i >= 0; i--) {
            Haunt h = HAUNTS.get(i);
            if (now < h.next) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(h.caster);
            if (p == null || !p.isAlive() || p.level().dimension() != h.dim) { HAUNTS.remove(i); continue; }
            int n = 0;
            for (LivingEntity t : Fx.foesAround(p, StaffRules.SPECTRE_RANGE)) {
                if (n++ >= StaffRules.SPECTRES) break;
                StaffFx.send(p.serverLevel(), StaffFx.Kind.SPECTRE_HIT, StaffFx.chest(p).add(0, 0.8, 0), StaffFx.chest(t), 1f);
                Fx.damage(p, t, Move.SPECTRE_CALL.damage, "minecraft:magic");
            }
            if (now + StaffRules.SPECTRE_EVERY > h.until) HAUNTS.remove(i);
            else HAUNTS.set(i, new Haunt(h.caster, h.dim, h.until, now + StaffRules.SPECTRE_EVERY));
        }
    }
}

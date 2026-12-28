package com.newuniverse.nusmp.labyrinth.mega.twist;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.mega.FloorListener;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthMobs;
import com.newuniverse.nusmp.labyrinth.mega.floors.FloorTracker;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import com.newuniverse.nusmp.labyrinth.mega.system.ToastKind;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Arrays;
import java.util.Map;

/**
 * Why: the running half of {@link FloorTwist}: what the other systems ask ({@link #is}), the two rules that need an event of their own (Vengeance, Bloodthirst), and telling the players: a sign on the
 * first floor of every ten, a line and a toast whenever somebody comes into another ten. Off ({@code noSkipping.floorTwists = false}): no rule holds and no sign is written; signs that stand stay.
 * Cost: no tick at all; one event look per hit and death in the dungeon; a death angers at most six monsters; a sign is looked for once per arrival in a ten (at most 80 cells beside the landing).
 */
public final class FloorTwists {
    private FloorTwists() {}

    private static final Map<String, String> EN = FloorTwist.words();
    /** An admin's choice for testing; until the server stops. */
    private static FloorTwist forced;

    public static final FloorListener LISTENER = new FloorListener() {
        @Override
        public void onFloorEntered(ServerPlayer p, int floor, int previous) {
            if (on() && (previous == 0 || FloorTwist.ten(previous) != FloorTwist.ten(floor))) arrive(p, floor);
        }
    };

    public static void register(IEventBus bus) {
        bus.addListener(FloorTwists::onDeath);
        bus.addListener(FloorTwists::onDamage);
        bus.addListener((ServerStoppedEvent e) -> forced = null);
    }

    static boolean on() { return DepthConfig.get(DepthConfig.FLOOR_TWISTS); }

    static FloorTwist of(int floor) { return forced != null ? forced : FloorTwist.of(floor); }

    /** Does this rule hold on this floor now? */
    public static boolean is(FloorTwist t, int floor) { return floor != 0 && on() && of(floor) == t; }

    // ------------------------------------------------------------------ the two rules with an event
    /** The floor of a monster the rules are for, 0 for everything else: the same test as for depth (no boss, no servant). */
    private static int floorOf(Mob m) {
        return on() && m.level() instanceof ServerLevel level && Labyrinth.inMega(level) && DepthMobs.eligible(m) ? MegaDungeon.floorAt(level, m.blockPosition()) : 0;
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof Mob m && is(FloorTwist.VENGEFUL, floorOf(m))) anger((ServerLevel) m.level(), m);
    }

    /** The monsters beside a fallen one get strength and speed for four seconds; returns how many. */
    static int anger(ServerLevel level, Mob fallen) {
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, fallen.getBoundingBox().inflate(FloorTwist.ANGER_REACH), x -> x != fallen && x.isAlive() && DepthMobs.eligible(x))) {
            if (n++ >= FloorTwist.ANGER_MOST) return FloorTwist.ANGER_MOST;
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, FloorTwist.ANGER_TICKS, 0));
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, FloorTwist.ANGER_TICKS, 0));
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getEyeY() + 0.4, m.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
        }
        return n;
    }

    private static void onDamage(LivingDamageEvent.Post e) {
        if (e.getNewDamage() > 0f && e.getSource().getEntity() instanceof Mob m && m.isAlive() && m != e.getEntity() && m.getHealth() < m.getMaxHealth()
                && is(FloorTwist.BLOODTHIRST, floorOf(m))) drink(m, e.getNewDamage());
    }

    static void drink(Mob m, float damage) {
        m.heal(damage * FloorTwist.DRAIN);
        if (m.level() instanceof ServerLevel level) Fx.spray(level, FxThemes.DUNGEON, FxOld.HEART, m.getX(), m.getEyeY() + 0.4, m.getZ(), 3, 0.2, 0.1, 0.2, 0.0);
    }

    // ------------------------------------------------------------------ telling the players
    private static MutableComponent text(String key, Object... args) { return Component.translatableWithFallback(FloorTwist.K + key, EN.get(FloorTwist.K + key), args); }

    private static int first(int floor) { return FloorTwist.ten(floor) * 10 + 1; }

    static void arrive(ServerPlayer p, int floor) {
        FloorTwist t = of(floor);
        int a = first(floor);
        if (SystemSync.hasConnection(p)) {
            p.sendSystemMessage(text("arrive", a, a + 9, text(t.id())).withStyle(ChatFormatting.GOLD).append(text(t.id() + ".text").withStyle(ChatFormatting.YELLOW)));
            SystemSync.toast(p, ToastKind.INFO, FloorTwist.K + "toast", Integer.toString(a), Integer.toString(a + 9));
        }
        NusmpEvents.fire(p, "mega.twist", t.id());
        Sector s = MegaDungeon.sectorAt(p.serverLevel(), p.blockPosition());
        if (s != null && Math.abs(s.firstFloor()) == a) sign(p.serverLevel(), s, t, a);
    }

    /** Writes the rule on the sign beside the landing of this floor, or puts one there; null when there is no free cell. */
    static BlockPos sign(ServerLevel level, Sector s, FloorTwist t, int first) {
        BlockPos pad = SectorGenerator.padOf(s), at = null;
        if (pad == null || !level.isLoaded(pad)) return null;
        double best = Double.MAX_VALUE;
        for (BlockPos c : BlockPos.betweenClosed(pad.offset(-4, 0, -4), pad.offset(4, 0, 4))) {
            if (!level.isLoaded(c)) continue;
            if (level.getBlockState(c).is(Blocks.WARPED_SIGN)) {
                at = c.immutable();
                break;
            }
            double d = c.distSqr(pad);
            if (d >= 6 && d < best && level.getBlockState(c).isAir() && level.getBlockState(c.above()).isAir() && level.getBlockState(c.below()).isFaceSturdy(level, c.below(), Direction.UP)) {
                best = d;
                at = c.immutable();
            }
        }
        if (at == null) return null;
        BlockPos cell = at;
        DungeonGuard.internal(() -> {
            if (!level.getBlockState(cell).is(Blocks.WARPED_SIGN)) {
                int turn = Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(cell.getX() - pad.getX(), pad.getZ() - cell.getZ())) / 22.5f), 16);      // its face to the landing
                level.setBlock(cell, Blocks.WARPED_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, turn), Block.UPDATE_ALL);
            }
            if (!(level.getBlockEntity(cell) instanceof SignBlockEntity sign)) return;
            SignText x = new SignText().setMessage(0, text("floors", first, first + 9)).setMessage(1, text(t.id()).withStyle(ChatFormatting.BOLD))
                    .setMessage(2, text(t.id() + ".1")).setMessage(3, text(t.id() + ".2")).setColor(DyeColor.YELLOW).setHasGlowingText(true);
            sign.setText(x, true);
            sign.setText(x, false);
            sign.setWaxed(true);
        });
        return cell;
    }

    // ------------------------------------------------------------------ the admin command
    /** {@code /multiverse mega twist [set <rule>|auto]} (permission 2): which rule holds where you stand; {@code set} makes one hold on every floor until the server stops. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("twist").requires(s -> s.hasPermission(2)).executes(c -> say(c.getSource()))
                .then(Commands.literal("auto").executes(c -> set(c.getSource(), null)))
                .then(Commands.literal("set").then(Commands.argument("rule", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(FloorTwist.values()).map(FloorTwist::id), b))
                        .executes(c -> {
                            FloorTwist t = FloorTwist.byName(StringArgumentType.getString(c, "rule"));
                            if (t != null) return set(c.getSource(), t);
                            c.getSource().sendFailure(Component.literal("Rules: " + String.join(", ", Arrays.stream(FloorTwist.values()).map(FloorTwist::id).toList())));
                            return 0;
                        })));
    }

    private static int set(CommandSourceStack src, FloorTwist t) {
        forced = t;
        ServerPlayer p = src.getPlayer();
        int floor = p == null ? 0 : FloorTracker.currentFloor(p);
        if (on() && floor != 0) arrive(p, floor);
        return say(src);
    }

    private static int say(CommandSourceStack src) {
        int floor = src.getPlayer() == null ? 0 : FloorTracker.currentFloor(src.getPlayer());
        src.sendSuccess(() -> Component.literal(!on() ? "Floor twists are switched off (noSkipping.floorTwists)." : forced != null ? "Every floor: " + forced.title + " (set by an admin)."
                : floor == 0 ? "Stand on a floor of the Mega-Dungeon to see its rule." : "Floor " + Math.abs(floor) + ": " + of(floor).title + ". " + of(floor).text).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    /** The self-test's way to choose a rule and to give the choice back. */
    static FloorTwist force(FloorTwist t) {
        FloorTwist was = forced;
        forced = t;
        return was;
    }
}

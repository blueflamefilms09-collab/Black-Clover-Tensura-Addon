package com.newuniverse.nusmp.vfx;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Test command (ops): /anime_multiverse vfx <shape> [power]
 * Plays the effect from you toward the block you're looking at, so you can preview VFX
 * without any skill code.
 */
public final class VfxCommand {
    private VfxCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("anime_multiverse").requires(s -> s.hasPermission(2))
                .then(Commands.literal("vfx")
                        .then(Commands.argument("shape", StringArgumentType.word())
                                .suggests((ctx, b) -> { for (VfxShape s : VfxShape.values()) b.suggest(s.name().toLowerCase()); return b.buildFuture(); })
                                .executes(ctx -> play(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "shape"), 1f))
                                .then(Commands.argument("power", FloatArgumentType.floatArg(0.1f, 5f))
                                        .executes(ctx -> play(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "shape"),
                                                FloatArgumentType.getFloat(ctx, "power")))))));
    }

    private static int play(ServerPlayer player, String name, float power) {
        VfxShape shape;
        try { shape = VfxShape.valueOf(name.toUpperCase()); }
        catch (IllegalArgumentException e) { player.sendSystemMessage(Component.literal("Unknown effect: " + name)); return 0; }
        Vec3 eye = player.getEyePosition();
        Vec3 target = player.pick(24, 1f, false).getLocation();
        switch (shape) {   // Time Magic: placed like the spells place them
            case TIME_STASIS -> { VfxSpawn.send(player.serverLevel(), shape, target.add(0, 1, 0), target.add(0, 1, 0), 0, 0, 2f * power); return 1; }
            case TIME_CLOCK -> { VfxSpawn.send(player.serverLevel(), shape, target, target.add(0, 6 + 6 * power, 0), 0, 0, 12f * power); return 1; }
            case TIME_REWIND -> { VfxSpawn.send(player.serverLevel(), shape, target, target.add(0, 1, 0), 0, 0, 1.6f * power); return 1; }
            case TIME_ACCEL, THUNDER_GLOVES, THUNDER_BOOTS -> { VfxSpawn.sendFollowing(player.serverLevel(), shape, player, player.position().add(0, 1, 0), 0, 0, power); return 1; }
            case SLASH_BLADES -> { VfxSpawn.sendFollowing(player.serverLevel(), shape, player, player.position().add(0, 1, 0), 0xFF48FF7A, 0, power); return 1; }
            case SEAL_CHAINS -> { VfxSpawn.send(player.serverLevel(), shape, target.add(0, 0.9, 0), target, 0, 0, power); return 1; }      // Sealing Magic: on the spot you look at, as on a target there
            case SEAL_STAR, SEAL_ORB, SEAL_BOX -> { VfxSpawn.send(player.serverLevel(), shape, target.add(0, 0.9, 0), target, com.newuniverse.nusmp.seal.SealColor.of(player).argb(), 0, 1.13f * power); return 1; }      // in the colour you picked (/sealcolor)
            case SEAL_WARD -> { VfxSpawn.sendFollowing(player.serverLevel(), shape, player, player.position().add(0, 1, 0), com.newuniverse.nusmp.seal.SealColor.of(player).argb(), 0, 2.4f * power); return 1; }
            case SEAL_TRINITY -> { VfxSpawn.send(player.serverLevel(), shape, target.add(0, 0.9, 0), target, 0, 0, 1.13f * power); return 1; }
            case CHAIN_FX2, DARKFX_ZONE, LIGHTNINGFX_ZONE, CRYSTAL_FX2, MERCURY_FX2,
                 MEMORY_FX2, SOUL_FX2, SOUL_CORPSE_FX2, SONG_FX2, SOUND_FX2, TRANSMUTATION_FX2, MODIFICATION_FX2, MUD_FX2, NAIL_FX2, SHAKUDO_FX2, SCALE_FX2, SPIKE_FX2, GRAVITY_FX2, SLASH_FX2, SPATIAL_FX2,
                 BLOOD_FX2, AIR_FX2, BLACK_OIL_FX2, BRIAR_FX2, BUBBLE_FX2, COPPER_FX2, PAINTING_FX2, SAND_FX2, MIST_FX2, MAGMA_FX2, EXPLOSION_FX2, STORM_FX2, STEEL_FX2, ICE_FX2, PLANT_FX2, SMOKE_FX2, SNOW_FX2,
                 GLASS_FX2, FUNGUS_FX2, KEY_FX2, GEL_FX2, IRON_FX2, SWORD_FX2, MIRROR_FX2, EARTHFAM_ZONE, POISON_CURTAIN, SHADOW_POOL -> { VfxSpawn.send(player.serverLevel(), shape, target, target.add(0, 1, 0), 0, 80, SolidSpells.wide(shape, 3.5) * power); return 1; }      // areas: 3.5 blocks where you look
            case CHAIN_FX3, DARKFX_BURST, LIGHTNINGFX_BURST, CRYSTAL_FX3, MERCURY_FX3,
                 MEMORY_FX3, SOUL_FX3, SOUL_CORPSE_FX3, SONG_FX3, SOUND_FX3, TRANSMUTATION_FX3, MODIFICATION_FX3, MUD_FX3, NAIL_FX3, SHAKUDO_FX3, SCALE_FX3, SPIKE_FX3, GRAVITY_FX3, SLASH_FX3, SPATIAL_FX3,
                 BLOOD_FX3, AIR_FX3, BLACK_OIL_FX3, BRIAR_FX3, BUBBLE_FX3, COPPER_FX3, PAINTING_FX3, SAND_FX3, MIST_FX3, MAGMA_FX3, EXPLOSION_FX3, STORM_FX3, STEEL_FX3, ICE_FX3, PLANT_FX3, SMOKE_FX3, SNOW_FX3,
                 GLASS_FX3, FUNGUS_FX3, KEY_FX3, GEL_FX3, IRON_FX3, SWORD_FX3, MIRROR_FX3 -> { VfxSpawn.send(player.serverLevel(), shape, target.add(0, 1, 0), target.add(0, 1, 0), 0, 26, power); return 1; }
            // elements: travelling spells go from in front of you to where you look; ground spells sit where you look
            case FIRE_LION, FIRE_SPEAR, WATER_DRAGON, WIND_GALE -> { VfxSpawn.send(player.serverLevel(), shape, eye.add(player.getLookAngle().scale(1.5)), target, 0, 0, power); return 1; }
            case FIRE_PILLAR, FIRE_BURST, WATER_BURST -> { VfxSpawn.send(player.serverLevel(), shape, target, target.add(0, 1, 0), 0, 0, power); return 1; }
            case WATER_CRADLE -> {
                Vec3 c = player.position().add(0, 1, 0);
                VfxSpawn.send(player.serverLevel(), new VfxPayload(shape.ordinal(), c, c, 0, 0, 4f * power, player.getId(), player.getRandom().nextLong()));
                return 1;
            }
            case WIND_TORNADO -> { VfxSpawn.sendFollowing(player.serverLevel(), shape, player, player.position().add(0, 1, 0), 0, 0, 5f * power); return 1; }
            case STONE_SPIKES, EARTH_RISE, EARTH_FISSURE -> {
                Vec3 flat = player.getLookAngle().multiply(1, 0, 1).normalize();
                VfxSpawn.send(player.serverLevel(), shape, player.position(), player.position().add(flat.scale(10)), 0, 0, power);
                return 1;
            }
            default -> { }
        }
        boolean atFeet = shape == VfxShape.WIND_RING || shape == VfxShape.ELF_CIRCLE || shape == VfxShape.DEVIL_CIRCLE;
        Vec3 from = atFeet ? player.position().add(0, 0.05, 0) : eye.add(player.getLookAngle().scale(1.5));
        if (atFeet || shape == VfxShape.MAGIC_CIRCLE || shape == VfxShape.MAGIC_CIRCLE_EXPLOSION) {
            VfxSpawn.sendFollowing(player.serverLevel(), shape, player, atFeet ? from.add(0, 1, 0) : target, 0, 0, power);
        } else {
            VfxSpawn.send(player.serverLevel(), shape, from, target, 0, 0, power);
        }
        return 1;
    }
}

package com.newuniverse.nusmp.labyrinth.mega.theme;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.labyrinth.mega.MegaGrid;
import com.newuniverse.nusmp.labyrinth.mega.RegionContext;
import com.newuniverse.nusmp.labyrinth.mega.RegionTheme;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

/** 7.80.0, for admins: {@code /multiverse mega look <theme>} builds one dungeon hall of that theme round the player (it replaces what stands there), {@code look off} clears its mist. */
public final class ThemeLook {
    private ThemeLook() {}

    private static final ResourceLocation ROOM = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "mega_r/junction/plaza_3x3_a_v1");

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("look").then(Commands.literal("off").executes(c -> {
            ThemeMist.tell(c.getSource().getPlayerOrException(), -1);
            return 1;
        })).then(Commands.argument("theme", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(RegionTheme.values()).map(RegionTheme::id), b)).executes(c -> {
                    String id = StringArgumentType.getString(c, "theme").toLowerCase(Locale.ROOT);
                    RegionTheme theme = Arrays.stream(RegionTheme.values()).filter(t -> t.id().equals(id)).findFirst().orElse(null);
                    if (theme == null) {
                        c.getSource().sendFailure(Component.translatableWithFallback("message.anime_multiverse.mega.look.unknown", "There is no dungeon theme called %s.", id));
                        return 0;
                    }
                    var p = c.getSource().getPlayerOrException();
                    int placed = place(p.serverLevel(), p.blockPosition().offset(-13, -MegaGrid.FLOOR_ROW - 1, -13), theme);
                    ThemeDress d = ThemeDefs.get(theme).dress();
                    ThemeMist.tell(p, d != null && ThemeConfig.get(ThemeConfig.CLEAR_THEMES) ? d.mist() : -1);
                    c.getSource().sendSuccess(() -> Component.translatableWithFallback("message.anime_multiverse.mega.look.done", "A hall of the theme %s stands here now.", ThemeDefs.get(theme).name()), true);
                    return placed;
                }));
    }

    /** Clears the room's space and builds the hall in this theme, exactly as the generator places a room; how many blocks it has. */
    static int place(ServerLevel level, BlockPos at, RegionTheme theme) {
        StructureTemplate t = level.getStructureManager().getOrCreate(ROOM);
        BlockPos.betweenClosed(at, at.offset(t.getSize()).offset(-1, -1, -1)).forEach(q -> level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        StructurePlaceSettings settings = new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE);
        for (StructureProcessor p : level.registryAccess().registryOrThrow(Registries.PROCESSOR_LIST).getOrThrow(net.minecraft.resources.ResourceKey.create(Registries.PROCESSOR_LIST, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "mega_interior"))).list()) settings.addProcessor(p);
        Sector sector = new Sector(-1);
        sector.theme = theme;
        RegionContext.run(sector, Map.of(), () -> t.placeInWorld(level, at, at, settings, level.getRandom(), Block.UPDATE_CLIENTS));
        return t.getSize().getX() * t.getSize().getY() * t.getSize().getZ();
    }
}

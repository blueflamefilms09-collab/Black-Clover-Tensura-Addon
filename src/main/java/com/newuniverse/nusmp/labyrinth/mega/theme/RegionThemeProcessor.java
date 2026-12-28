package com.newuniverse.nusmp.labyrinth.mega.theme;

import com.mojang.serialization.MapCodec;
import com.newuniverse.nusmp.labyrinth.mega.MegaGrid;
import com.newuniverse.nusmp.labyrinth.mega.RegionContext;
import com.newuniverse.nusmp.labyrinth.mega.RegionTheme;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Why: the owner's brief for the Vanilla Palette Theme Processor: a custom Jigsaw {@code StructureProcessor} that reads the Region's assigned Relic
 * Theme and alters that sector's palette by swapping between EXISTING VANILLA BLOCK FAMILIES (deepslate to nether brick or blackstone) instead of
 * generating custom blocks. All templates are drawn once, in the deepslate palette, so ONE set of files yields nine different-looking sectors, and a
 * template builder never has to know which theme a room will meet. A processor sees one block at a time and knows nothing about the sector it
 * builds, so the sector generator publishes "I am building THIS sector" in {@link RegionContext} (a ThreadLocal) for the span of each piece, and
 * this class reads it: no context (a datapack Jigsaw, {@code /place}, the Overworld's world generation on its own threads) or the baseline theme
 * GRAVITY means "return the block untouched", which is exactly what keeps it harmless everywhere else. The swap itself is a lookup in
 * {@link ThemeTables}. The new state carries the SAME properties ({@code Block.withPropertiesOf}: facing, half, shape, axis, waterlogged, the
 * connection sides of walls and fences) so a rotated stair or an upside-down slab keeps its orientation in the new material, and the block entity
 * data of the template block travels unchanged. The theme's light is applied here too: an invisible {@code minecraft:light} block (the window glow and the
 * glowing growths of the templates) is brightened or dimmed by the theme's {@code light} shift ({@link ThemeSwap#shiftLight}, never under level 6), which is
 * what makes a Radiant sector bright and an Abyss one dim without a single template being redrawn. It never throws: one exception here would abort the whole piece.
 * <p>
 * Registered as {@code anime_multiverse:region_theme} by {@link ThemeRegistry}; the processor list {@code anime_multiverse:mega_interior} runs it BEFORE
 * {@code anime_multiverse:mod_compat} (the theme changes the wood, the compat swap then replaces furniture on top of the new wood). It has no parameters.
 */
public final class RegionThemeProcessor extends StructureProcessor {
    /** The one instance: a processor without parameters is a unit codec, like vanilla's {@code NopProcessor}. */
    public static final RegionThemeProcessor INSTANCE = new RegionThemeProcessor();
    public static final MapCodec<RegionThemeProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    private RegionThemeProcessor() {}

    @Override
    protected StructureProcessorType<?> getType() { return ThemeRegistry.REGION_THEME.get(); }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo original,
                                                             StructureTemplate.StructureBlockInfo current, StructurePlaceSettings settings) {
        try {
            if (current == null) return current;
            RegionContext.Active ctx = RegionContext.current();
            if (ctx == null) return current;                                             // not the Mega-Dungeon generator: leave every block alone
            Sector sector = ctx.sector();
            if (sector == null || sector.theme == null || sector.theme == RegionTheme.GRAVITY) return current;
            BlockState state = current.state();
            if (state == null) return current;
            Block block = state.getBlock();
            Block target = ThemeTables.targetOf(sector.theme, block);
            if (target != null && target != block) return new StructureTemplate.StructureBlockInfo(current.pos(), target.withPropertiesOf(state), current.nbt());
            if (block == Blocks.LIGHT) {                                                // the theme's light: window glow and glowing growths are brighter or dimmer
                int shift = ThemeTables.lightShiftOf(sector.theme);
                if (shift != 0 && state.hasProperty(LightBlock.LEVEL)) {
                    int was = state.getValue(LightBlock.LEVEL);
                    int now = ThemeSwap.shiftLight(was, shift);
                    if (now != was) return new StructureTemplate.StructureBlockInfo(current.pos(), state.setValue(LightBlock.LEVEL, now), current.nbt());
                }
            }
            return current;                                                             // not a swapped block (most blocks: glass, lanterns, markers ...)
        } catch (RuntimeException e) {
            return current;
        }
    }

    /** 7.80.0: the whole room at once, after its blocks were swapped: {@link ThemeDresser} adds the theme's growth, heaps, hangings and sign. Never throws: a problem leaves the room plain. */
    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos offset, BlockPos pos, List<StructureTemplate.StructureBlockInfo> original,
                                                                         List<StructureTemplate.StructureBlockInfo> processed, StructurePlaceSettings settings) {
        try {
            RegionContext.Active ctx = RegionContext.current();
            if (ctx == null || ctx.sector() == null || ctx.sector().theme == null || !ThemeConfig.get(ThemeConfig.CLEAR_THEMES)) return processed;
            return dress(ctx, offset, original, processed);
        } catch (RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("[anime_multiverse] a dungeon room keeps its plain look: {}", e.toString());
            return processed;
        }
    }

    private static List<StructureTemplate.StructureBlockInfo> dress(RegionContext.Active ctx, BlockPos offset, List<StructureTemplate.StructureBlockInfo> original, List<StructureTemplate.StructureBlockInfo> processed) {
        ThemeDef def = ThemeDefs.look(ctx.sector().theme);
        ThemeDress d = def.dress();
        if (d == null || processed.isEmpty() || original.size() != processed.size()) return processed;
        int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE, y0 = offset.getY();
        for (StructureTemplate.StructureBlockInfo i : processed) {
            x0 = Math.min(x0, i.pos().getX());
            x1 = Math.max(x1, i.pos().getX());
            z0 = Math.min(z0, i.pos().getZ());
            z1 = Math.max(z1, i.pos().getZ());
        }
        int sx = x1 - x0 + 1, sy = MegaGrid.HEIGHT, sz = z1 - z0 + 1;
        if ((long) sx * sy * sz > ThemeDresser.MAX_CELLS) return processed;
        Set<Block> stone = new HashSet<>();
        for (String id : def.families().values()) stone.add(block(id));
        ThemeDresser room = new ThemeDresser(sx, sy, sz, MegaGrid.FLOOR_ROW);
        int[] slot = new int[room.cells.length];
        List<int[]> doors = new ArrayList<>(), markers = new ArrayList<>();
        for (int n = 0; n < processed.size(); n++) {
            StructureTemplate.StructureBlockInfo i = processed.get(n);
            int x = i.pos().getX() - x0, y = i.pos().getY() - y0, z = i.pos().getZ() - z0;
            if (y < 0 || y >= sy) return processed;                                          // not one of the dungeon's 48-high rooms
            BlockState st = i.state();
            int at = room.at(x, y, z);
            slot[at] = n + 1;
            room.cells[at] = st.isAir() ? ThemeDresser.AIR : st.is(Blocks.LIGHT) ? ThemeDresser.LIGHT : i.nbt() == null && stone.contains(st.getBlock()) ? ThemeDresser.WALL : ThemeDresser.OTHER;
            if (original.get(n).state().is(Blocks.JIGSAW)) doors.add(new int[] {x, y, z});
        }
        for (BlockPos m : ctx.markers().keySet()) {
            if (m.getX() < x0 || m.getX() > x1 || m.getZ() < z0 || m.getZ() > z1 || m.getY() < y0 || m.getY() >= y0 + sy) continue;
            markers.add(new int[] {m.getX() - x0, m.getY() - y0, m.getZ() - z0});
        }
        List<StructureTemplate.StructureBlockInfo> out = new ArrayList<>(processed);
        for (Map.Entry<Integer, String> e : room.dress(d, doors, markers, x0, y0, z0, def.id().hashCode()).entrySet()) {
            int at = e.getKey();
            BlockState st = block(e.getValue()).defaultBlockState();
            if (st.hasProperty(BlockStateProperties.PERSISTENT)) st = st.setValue(BlockStateProperties.PERSISTENT, true);       // leaves that never wither
            StructureTemplate.StructureBlockInfo i = new StructureTemplate.StructureBlockInfo(new BlockPos(x0 + at % sx, y0 + at / (sx * sz), z0 + at / sx % sz), st, null);
            if (slot[at] > 0) out.set(slot[at] - 1, i); else out.add(i);
        }
        return out;
    }

    private static Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }
}

package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarHouse.Part;
import com.newuniverse.nusmp.skill.avatarpath.AvatarHouse.Role;
import com.newuniverse.nusmp.skill.avatarpath.AvatarLife.Job;
import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Goal;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The homesteads of the avatars ({@link AvatarHouse#HOMESTEAD}): finds and levels the plot, chooses from its bag which blocks go together, lays them one by one with its own hands, knows what is still
 * missing and what to fetch for it. Used by an avatar that settles by itself and by one whose maker asked for a base ({@link AvatarRecords.Order#BASE}).
 * Cost: at most {@link AvatarPathConfig#buildSpeed()} blocks per avatar and look (10 ticks), all inside the budget all avatars share ({@link AvatarHands#EDITS} per tick); up to 200 block reads per look;
 * a request searches for its plot once, at most {@link #TRIES} places, and gives up on each at the first bad column.
 */
final class AvatarBase {
    private AvatarBase() {}

    enum Kind { WOOD, STONE }

    static final int TRIES = 600;
    /** What is still seen to once everything stands: glass, seeds, lights, the fields, animals. Each once. */
    private static final java.util.regex.Pattern WOODEN = java.util.regex.Pattern.compile("barrel|composter|gate|torches|ladder");
    private static final Goal[] AFTER = {Goal.CRAFT, Goal.FORAGE, Goal.COOK, Goal.CRAFT, Goal.BUILD, Goal.FARM, Goal.HERD, Goal.HERD};

    // ------------------------------------------------------------------ the plot
    /** The home position for a plot whose middle is at this column, or null: natural ground, nobody's building, no water, at most {@code slack} above or below its usual height. */
    static BlockPos site(ServerLevel level, ServerPlayer maker, int midX, int midZ, int turn, int style, int slack) {
        AvatarMind t = new AvatarMind();
        t.homeTurn = turn;
        t.home = BlockPos.ZERO.asLong();
        int half = AvatarHouse.half(style), front = AvatarHouse.front(style), deep = AvatarHouse.depth(style);
        BlockPos middle = AvatarLife.world(t, 0, 0, (deep - front) / 2);
        t.home = new BlockPos(midX - middle.getX(), 0, midZ - middle.getZ()).asLong();
        int first = Integer.MIN_VALUE, trees = 0, n = 0;
        int[] all = new int[(2 * half + 1) * (front + deep + 1)];
        for (int x = -half; x <= half; x++) for (int z = -front; z <= deep; z++) {
            BlockPos p = AvatarLife.world(t, x, 0, z), g = AvatarHands.surface(level, p.getX(), p.getZ());
            if (g == null) return null;
            BlockState under = level.getBlockState(g.below());
            if (under.is(BlockTags.LOGS)) {
                if (++trees > 8) return null;
                while (level.getBlockState(g.below()).is(BlockTags.LOGS) || level.getBlockState(g.below()).getBlock() instanceof LeavesBlock) g = g.below();
                under = level.getBlockState(g.below());
            }
            if (!level.getFluidState(g.below()).isEmpty() || !AvatarLife.ground(under)) return null;
            if (first == Integer.MIN_VALUE) first = g.getY(); else if (Math.abs(g.getY() - first) > slack * 2) return null;
            all[n++] = g.getY() - 1;
        }
        java.util.Arrays.sort(all);
        int y = all[n / 2];
        if (all[n - 1] - y > slack || y - all[0] > slack) return null;
        t.home = BlockPos.of(t.home).atY(y).asLong();
        for (int x : new int[]{-half, 0, half}) for (int z : new int[]{-front, 0, deep}) if (!level.mayInteract(maker, AvatarLife.world(t, x, 0, z)) || !level.getWorldBorder().isWithinBounds(AvatarLife.world(t, x, 0, z))) return null;
        return BlockPos.of(t.home);
    }

    static void claim(CloneEntity c, ServerLevel level, AvatarMind m, BlockPos home, int turn, int style) {
        m.home = home.asLong();
        m.homeTurn = turn;
        m.homeStyle = style;
        m.homeDim = level.dimension().location().toString();
        m.built = 0;
        m.garden = false;
        m.wall = m.frame = "";
        palette(c, m);
    }

    /** "Build me a base": finds the plot nearest to where the maker looks and sets out. Returns what to tell the maker; {@code style} below 0 is the avatar's own taste. */
    static String request(ServerPlayer p, CloneEntity c, AvatarRoster.Individual i, int style, BlockPos where) {
        AvatarMind m = i.mind;
        if (!(c.level() instanceof ServerLevel level) || p.level() != level || p.distanceToSqr(c) > 48 * 48) return i.name + " must be with you to hear that.";
        if (!AvatarPathConfig.bases() || !AvatarPathConfig.life()) return "Bases are switched off on this server.";
        if (!AvatarPathConfig.worldWork() || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return "Avatars may not change blocks on this server.";
        if (m.homeStyle >= AvatarHouse.HOMESTEAD && m.wished && m.built < AvatarHouse.plan(m.homeStyle).size() && level.dimension().location().toString().equals(m.homeDim) && BlockPos.of(m.home).closerThan(p.blockPosition(), 200)) {
            begin(p, i);
            return i.name + " goes on with your base (" + percent(m) + "%).";
        }
        if (!level.dimensionType().natural()) return "Nothing grows here. " + i.name + " builds bases only in worlds with ground and sky.";
        int kind = AvatarHouse.HOMESTEAD + (style >= 0 ? style : m.taste(i.family, AvatarLooks.OUTFITS[Math.floorMod(i.style.outfit(), AvatarLooks.OUTFITS.length)]));
        Job asked = AvatarLife.job(i);
        if (level.getGameTime() < asked.askAt) return i.name + " is still looking the ground over. Ask again in a moment.";
        asked.askAt = level.getGameTime() + 60;                                      // the search reads many blocks: not at every click
        List<int[]> spots = new ArrayList<>();
        for (int x = -24; x <= 24; x += 3) for (int z = -24; z <= 24; z += 3) spots.add(new int[]{x, z});
        spots.sort(Comparator.comparingInt(a -> a[0] * a[0] + a[1] * a[1]));
        int facing = Math.floorMod(p.getDirection().get2DDataValue(), 4), tries = 0;            // the gate towards its owner
        for (int slack : new int[]{2, 4}) for (int[] s : spots) {
            if (tries++ >= TRIES) break;
            BlockPos home = site(level, p, where.getX() + s[0], where.getZ() + s[1], facing, kind, slack);
            if (home == null) continue;
            claim(c, level, m, home, facing, kind);
            begin(p, i);
            int[] need = need(m), have = have(c);
            BlockPos gate = AvatarLife.world(m, 0, 1, -7);
            return i.name + " builds you a " + AvatarHouse.NAMES[kind] + ", 21 by 18 blocks, gate at " + gate.toShortString() + ". It takes about " + need[0] + " planks' worth of wood and " + need[1] + " stone; "
                    + (have[0] >= need[0] && have[1] >= need[1] ? "it has enough with it." : "it has " + have[0] + " and " + have[1] + ", and fetches the rest itself. You can also throw it blocks of any kind.");
        }
        return "There is no room here for a base of 21 by 18 blocks: the ground is too steep, wet or built on. Try a flatter place.";
    }

    private static void begin(ServerPlayer p, AvatarRoster.Individual i) {
        i.mind.wished = true;
        if (i.order != AvatarRecords.Order.BASE) i.mind.then = i.order;
        i.mind.before = null;
        AvatarPathService.order(p.server, p.getUUID(), i, AvatarRecords.Order.BASE);
        Job j = AvatarLife.job(i);
        j.goal = null;
        j.planAt = j.step = j.fails = 0;
        j.lack = null;
        j.tired.clear();
        i.mind.please(4);
    }

    static int percent(AvatarMind m) { return Math.min(100, m.built * 100 / AvatarHouse.plan(m.homeStyle).size()); }

    // ------------------------------------------------------------------ which blocks go together
    static final int WOOD = 0, WALL = 1, STONE = 2, ROOF = 3;

    private static final Map<Block, Boolean> SOLID = new java.util.IdentityHashMap<>();

    /** A plain full block of stone, brick, clay, concrete ... of any mod that a house can be made of: no ore, no store of riches, nothing that falls, works or gives a signal. */
    static boolean stone(Block b) {
        return SOLID.computeIfAbsent(b, k -> {
            BlockState s = k.defaultBlockState();
            return s.is(BlockTags.MINEABLE_WITH_PICKAXE) && s.canOcclude() && s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && !(k instanceof EntityBlock) && !(k instanceof FallingBlock) && !s.isSignalSource()
                    && !(k instanceof net.minecraft.world.level.block.InfestedBlock) && s.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 0 && s.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) < 25
                    && !s.is(Tags.Blocks.ORES) && !s.is(Tags.Blocks.STORAGE_BLOCKS) && !s.is(Tags.Blocks.PLAYER_WORKSTATIONS_CRAFTING_TABLES) && !s.is(Blocks.MAGMA_BLOCK) && !s.is(Blocks.NETHERRACK) && s.getMenuProvider(null, BlockPos.ZERO) == null;
        });
    }

    static void forget() { SOLID.clear(); }

    private static Block block(ItemStack s) { return s.getItem() instanceof BlockItem b ? b.getBlock() : Blocks.AIR; }

    static String id(Block b) { return BuiltInRegistries.BLOCK.getKey(b).toString(); }

    /** The stairs, slab, fence ... that belong to a block or a kind of wood; AIR when there is none. */
    static Block shaped(String base, String end) {
        for (String s : new String[]{base, base.replaceAll("s$", ""), base.replaceAll("(_planks|_block)$", "")}) {
            ResourceLocation r = ResourceLocation.tryParse(s + end);
            if (r != null && BuiltInRegistries.BLOCK.containsKey(r)) return BuiltInRegistries.BLOCK.get(r);
        }
        return Blocks.AIR;
    }

    /** "minecraft:oak" out of any log, wood or planks of it, or null when that wood has no doors and fences to go with it. */
    private static String wood(ItemStack s) {
        if (!s.is(ItemTags.LOGS) && !s.is(ItemTags.PLANKS)) return null;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace(":stripped_", ":").replaceAll("_(log|wood|stem|hyphae|planks|block)$", "");
        for (String end : new String[]{"_planks", "_stairs", "_slab", "_fence", "_door"}) if (shaped(id, end) == Blocks.AIR) return null;
        return id;
    }

    private static int planks(ItemStack s) { return s.is(ItemTags.LOGS) ? s.getCount() * 4 : s.is(ItemTags.PLANKS) ? s.getCount() : 0; }

    /** What the whole place is made of, from what it carries: the wood it has most of, the stone it has most of, walls of any fine block it has a lot of, and a roof that stands out against them. */
    static void palette(CloneEntity c, AvatarMind m) {
        Map<String, Integer> woods = new LinkedHashMap<>(), stones = new LinkedHashMap<>(), fine = new LinkedHashMap<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (s.isEmpty() || c.getSlotFromId(n) != null) continue;
            String w = wood(s);
            if (w != null) { woods.merge(w, planks(s), Integer::sum); continue; }
            Block b = block(s);
            if (b == Blocks.AIR || !stone(b)) continue;
            (shaped(id(b), "_stairs") != Blocks.AIR && shaped(id(b), "_slab") != Blocks.AIR ? stones : fine).merge(id(b), s.getCount(), Integer::sum);
        }
        String wood = most(woods, "", 1, "minecraft:oak"), second = most(woods, wood, 96, "");
        String stone = most(stones, "", 1, "minecraft:cobblestone"), other = most(stones, stone, 64, "");
        String wall = AvatarHouse.house(m.homeStyle) == AvatarHouse.KEEP ? stone : most(fine, "", 64, other.isEmpty() || like(other, stone) ? id(shaped(wood, "_planks")) : other);      // walls stand out against the stone
        m.palette = new String[]{wood, wall, stone, second.isEmpty() ? stone.equals(wall) ? wood : stone : second};
    }

    private static boolean like(String a, String b) { return apart(BuiltInRegistries.BLOCK.get(ResourceLocation.parse(a)).defaultBlockState(), BuiltInRegistries.BLOCK.get(ResourceLocation.parse(b)).defaultBlockState()) < 0.12; }

    /** Before the first stair of the roof: does it have enough of what it chose? If not, but enough of its wood or its stone, the whole roof is made of that. */
    private static void roof(CloneEntity c, AvatarMind m, List<Part> plan) {
        double need = 0;
        for (int k = m.built; k < plan.size(); k++) if (plan.get(k).role() == Role.STAIR || plan.get(k).role() == Role.SLAB) need += cost(m, plan.get(k).role());
        if (m.palette == null || carried(c, m.palette[ROOF]) >= need) return;
        for (String other : new String[]{m.palette[STONE], m.palette[WOOD]}) if (carried(c, other) >= need) { m.palette[ROOF] = other; return; }
    }

    private static int carried(CloneEntity c, String kind) {
        int n = 0;
        for (int k = 0; k < c.inventory.getContainerSize(); k++) {
            ItemStack s = c.inventory.getItem(k);
            if (s.isEmpty() || c.getSlotFromId(k) != null) continue;
            if (kind.equals(wood(s))) n += planks(s); else if (kind.equals(id(block(s)))) n += s.getCount();
        }
        return n;
    }

    private static String most(Map<String, Integer> all, String but, int least, String or) {
        return all.entrySet().stream().filter(e -> !e.getKey().equals(but) && e.getValue() >= least).max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(or);
    }

    static BlockState look(AvatarMind m, Part p) {
        if (m.palette == null) m.palette = new String[]{"minecraft:oak", "minecraft:oak_planks", "minecraft:cobblestone", "minecraft:cobblestone"};
        String wood = m.palette[WOOD], stone = m.palette[STONE], roof = m.palette[ROOF];
        Block b = switch (p.role()) {
            case FLOOR -> shaped(wood, "_planks");
            case WALL -> BuiltInRegistries.BLOCK.get(ResourceLocation.parse(m.palette[WALL]));
            case BASE, ROOF, CHIMNEY -> BuiltInRegistries.BLOCK.get(ResourceLocation.parse(stone));
            case FRAME, POST -> shaped(wood, "_log") != Blocks.AIR ? shaped(wood, "_log") : shaped(wood, "_stem") != Blocks.AIR ? shaped(wood, "_stem") : shaped(wood, "_block") != Blocks.AIR ? shaped(wood, "_block") : shaped(wood, "_planks");
            case STAIR -> shaped(roof, "_stairs");
            case SLAB -> shaped(roof, "_slab");
            case FENCE, RAIL -> shaped(wood, "_fence");
            case GATE -> shaped(wood, "_fence_gate");
            case DOOR -> shaped(wood, "_door");
            case WINDOW -> Blocks.GLASS_PANE;
            case TORCH -> Blocks.WALL_TORCH;
            case LAMP -> Blocks.TORCH;
            case LANTERN -> Blocks.LANTERN;
            case TABLE -> Blocks.CRAFTING_TABLE;
            case FURNACE -> Blocks.FURNACE;
            case CHEST -> Blocks.CHEST;
            case BREW -> Blocks.BREWING_STAND;
            case ENCHANT -> Blocks.ENCHANTING_TABLE;
            case BED -> Blocks.WHITE_BED;
            case SOIL, FIELD -> Blocks.DIRT;
            case PATH -> Blocks.DIRT_PATH;
            case WATER -> Blocks.WATER;
            case BARREL -> Blocks.BARREL;
            case HAY -> Blocks.HAY_BLOCK;
            case COMPOSTER -> Blocks.COMPOSTER;
            case LADDER -> Blocks.LADDER;
            case CLEAR -> Blocks.AIR;
        };
        BlockState s = b.defaultBlockState();
        Direction f = AvatarLife.turned(m, p.face());
        if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, f);
        else if (s.hasProperty(BlockStateProperties.FACING)) s = s.setValue(BlockStateProperties.FACING, f);
        if (p.role() == Role.FRAME && s.hasProperty(RotatedPillarBlock.AXIS) && (p.y() == 0 && (p.x() < -3 || p.x() > 3 || p.z() < 0) || p.x() == 9))         // the logs that lie: field edges and the wood pile
            s = s.setValue(RotatedPillarBlock.AXIS, AvatarLife.turned(m, p.x() == 9 || p.z() == -1 || p.z() == -2 || p.z() == 9 ? Direction.EAST : Direction.SOUTH).getAxis());
        return s;
    }

    /** Does what stands there serve? Any block of the right shape does: it may have been built of something else, or changed by a player. */
    static boolean right(Role r, BlockState s) {
        Block b = s.getBlock();
        return switch (r) {
            case CLEAR -> true;
            case FLOOR, WALL, BASE, ROOF, CHIMNEY, FRAME, POST -> stone(b) || s.is(BlockTags.PLANKS) || s.is(BlockTags.LOGS);
            case STAIR -> b instanceof StairBlock;
            case SLAB -> b instanceof SlabBlock;
            case FENCE, RAIL -> s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS);
            case GATE -> b instanceof FenceGateBlock;
            case DOOR -> s.is(BlockTags.DOORS);
            case WINDOW -> s.is(Tags.Blocks.GLASS_BLOCKS) || s.is(Tags.Blocks.GLASS_PANES);
            case TORCH, LAMP, LANTERN -> b instanceof net.minecraft.world.level.block.BaseTorchBlock || b instanceof net.minecraft.world.level.block.LanternBlock;
            case SOIL -> !s.canBeReplaced() && s.getFluidState().isEmpty();
            case FIELD -> s.is(BlockTags.DIRT) || s.is(Blocks.FARMLAND);
            case PATH -> !s.canBeReplaced() && s.getFluidState().isEmpty() && !s.is(BlockTags.DIRT);
            case WATER -> s.getFluidState().is(FluidTags.WATER);
            case BARREL -> s.is(Blocks.BARREL) || s.is(Blocks.CHEST);
            case HAY -> s.is(Blocks.HAY_BLOCK);
            case COMPOSTER -> s.is(Blocks.COMPOSTER);
            case LADDER -> s.is(Blocks.LADDER);
            default -> AvatarLife.fits(r, s);
        };
    }

    // ------------------------------------------------------------------ out of what
    /** The item this part is laid with, made if it can be; when the chosen block has run out, the nearest thing it carries, by shape first and then by colour. Null = it has nothing for it. */
    private static Item material(CloneEntity c, AvatarBook book, AvatarMind m, Part p, BlockState want) {
        Role r = p.role();
        if (r == Role.BED) return AvatarLife.material(c, book, want, true, r);
        if (r == Role.WATER) return AvatarKit.count(c, Items.WATER_BUCKET) > 0 ? Items.WATER_BUCKET : null;
        if (r == Role.LAMP && AvatarKit.count(c, Items.LANTERN) > 0) return Items.LANTERN;
        if (r == Role.SOIL || r == Role.FIELD || r == Role.PATH) {
            int slot = AvatarLife.find(c, s -> s.is(ItemTags.DIRT) && !s.is(Items.MUD) && !s.is(Items.MOSS_BLOCK));
            return slot < 0 ? null : c.inventory.getItem(slot).getItem();
        }
        boolean rock = r == Role.BASE || r == Role.ROOF || r == Role.CHIMNEY;
        Item it = r == Role.TORCH || r == Role.LAMP ? Items.TORCH : want.getBlock().asItem();
        if (rock && Math.floorMod(p.x() * 7 + p.y() * 13 + p.z() * 5, 6) == 0) {             // a stone of another kind here and there
            Item odd = nearest(c, want, s -> s.getItem() != it && stone(block(s)), 0.05);
            if (odd != null) return odd;
        }
        if (AvatarKit.count(c, it) > 0) return it;
        if (r == Role.HAY || r == Role.WINDOW && AvatarKit.count(c, Items.GLASS) == 0) return null;
        if (book.obtain(c, it, 1, true, 3, new int[]{AvatarBook.TRIES})) return it;
        if (r == Role.WINDOW) return AvatarKit.count(c, Items.GLASS) > 0 ? Items.GLASS : null;
        boolean wall = r == Role.WALL;
        if (rock || wall) {
            Item other = nearest(c, want, s -> stone(block(s)) || wall && s.is(ItemTags.PLANKS), 9);
            if (other != null || rock) return other;
        }
        String[] ends = switch (r) {
            case FLOOR, WALL -> new String[]{"_planks"};
            case FRAME, POST -> new String[]{"_log", "_stem", "_planks"};
            case STAIR -> new String[]{"_stairs"};
            case SLAB -> new String[]{"_slab"};
            case FENCE -> new String[]{"_fence", "_wall"};
            case RAIL -> new String[]{"_fence", "_wall"};
            case GATE -> new String[]{"_fence_gate"};
            case DOOR -> new String[]{"_door"};
            default -> new String[0];
        };
        if (ends.length == 0) return null;
        List<Block> kinds = new ArrayList<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (s.isEmpty() || c.getSlotFromId(n) != null) continue;
            String base = wood(s) != null ? wood(s) : stone(block(s)) ? id(block(s)) : null;
            if (base != null) for (String end : ends) { Block b = shaped(base, end); if (b != Blocks.AIR && b != want.getBlock() && !kinds.contains(b)) kinds.add(b); }
        }
        kinds.sort(Comparator.comparingDouble(b -> apart(b.defaultBlockState(), want)));
        for (Block b : kinds) if (AvatarKit.count(c, b.asItem()) > 0 || book.obtain(c, b.asItem(), 1, true, 3, new int[]{AvatarBook.TRIES / 2})) return b.asItem();
        return null;
    }

    private static Item nearest(CloneEntity c, BlockState want, java.util.function.Predicate<ItemStack> what, double most) {
        Item best = null;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (s.isEmpty() || c.getSlotFromId(n) != null || !what.test(s)) continue;
            double d = apart(block(s).defaultBlockState(), want);
            if (d < most) { most = d; best = s.getItem(); }
        }
        return best;
    }

    /** How different two blocks look, 0 to about 3. */
    private static double apart(BlockState a, BlockState b) {
        int x = a.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col, y = b.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
        double r = ((x >> 16 & 255) - (y >> 16 & 255)) / 255.0, g = ((x >> 8 & 255) - (y >> 8 & 255)) / 255.0, l = ((x & 255) - (y & 255)) / 255.0;
        return r * r + g * g + l * l;
    }

    // ------------------------------------------------------------------ what it takes
    private static double cost(AvatarMind m, Role r) {
        return switch (r) {
            case FLOOR, WALL, BASE, ROOF, CHIMNEY -> 1; case FRAME, POST, TABLE, COMPOSTER, GATE -> 4; case STAIR -> 1.5; case SLAB -> 0.5; case FENCE, RAIL -> 1.7;
            case DOOR -> 2; case CHEST, FURNACE -> 8; case BARREL -> 7; default -> 0;
        };
    }

    private static Kind kind(AvatarMind m, Role r) {
        return switch (r) {
            case BASE, ROOF, CHIMNEY, FURNACE -> Kind.STONE;
            case WALL -> m.palette != null && m.palette[WALL].endsWith("_planks") ? Kind.WOOD : Kind.STONE;
            case STAIR, SLAB -> m.palette != null && shaped(m.palette[ROOF], "_planks") == Blocks.AIR ? Kind.STONE : Kind.WOOD;
            default -> Kind.WOOD;
        };
    }

    /** Planks and stone the rest of the plan takes. */
    static int[] need(AvatarMind m) {
        double[] n = new double[2];
        List<Part> plan = AvatarHouse.plan(m.homeStyle);
        for (int k = m.built; k < plan.size(); k++) n[kind(m, plan.get(k).role()).ordinal()] += cost(m, plan.get(k).role());
        return new int[]{(int) Math.ceil(n[0]), (int) Math.ceil(n[1])};
    }

    static int[] have(CloneEntity c) {
        int[] n = new int[2];
        for (int k = 0; k < c.inventory.getContainerSize(); k++) {
            ItemStack s = c.inventory.getItem(k);
            if (s.isEmpty() || c.getSlotFromId(k) != null) continue;
            n[0] += planks(s);
            if (stone(block(s))) n[1] += s.getCount();
        }
        return n;
    }

    /** The first thing that is still missing in a finished homestead and could be put there now; looked for once a minute, one try for each kind. */
    static Part missing(CloneEntity c, ServerLevel level, AvatarMind m, Job j, AvatarBook book) {
        BlockPos home = BlockPos.of(m.home);
        if (level.getGameTime() < j.fixAt || !level.isLoaded(home) || !home.closerThan(c.blockPosition(), 200)) return null;
        j.fixAt = level.getGameTime() + 1200;
        Set<Role> no = EnumSet.noneOf(Role.class);
        for (Part p : AvatarHouse.plan(m.homeStyle)) {
            if (!later(p.role()) || no.contains(p.role())) continue;
            BlockPos at = AvatarLife.world(m, p.x(), p.y(), p.z());
            if (j.bad.contains(at.asLong()) || !level.isLoaded(at) || !level.getBlockState(at).canBeReplaced() || right(p.role(), level.getBlockState(at))) continue;
            if (material(c, book, m, p, look(m, p)) != null) return p;
            no.add(p.role());
        }
        return null;
    }

    private static boolean later(Role r) { return AvatarHouse.late(r) || AvatarHouse.optional(r); }

    /** What a finished base still lacks, in words. */
    static String lacks(ServerLevel level, AvatarMind m) {
        Set<String> out = new java.util.TreeSet<>();
        for (Part p : AvatarHouse.plan(m.homeStyle)) {
            if (!later(p.role()) || p.role() == Role.SOIL || right(p.role(), level.getBlockState(AvatarLife.world(m, p.x(), p.y(), p.z())))) continue;
            out.add(switch (p.role()) { case WINDOW -> "glass"; case BED -> "wool for a bed"; case WATER -> "a water bucket"; case TORCH, LAMP -> "torches"; case HAY -> "hay"; case BREW -> "a brewing stand"; case ENCHANT -> "an enchanting table"; default -> p.role().name().toLowerCase(java.util.Locale.ROOT); });
        }
        return String.join(", ", out);
    }

    // ------------------------------------------------------------------ laying it
    private static final int NEXT = 0, LAID = 1, WAIT = 2, STOP = 3;

    static boolean build(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        if (!level.dimension().location().toString().equals(m.homeDim)) return false;
        AvatarBook book = AvatarBook.of(level);
        List<Part> plan = AvatarHouse.plan(m.homeStyle);
        boolean fix = m.built >= plan.size();
        String what = m.wished ? "your " : "its ";
        j.doing = fix ? "furnishing " + what + AvatarHouse.NAMES[m.homeStyle] : "building " + what + AvatarHouse.NAMES[m.homeStyle] + " (" + percent(m) + "%)";
        for (int laid = 0, seen = 0; laid < AvatarPathConfig.buildSpeed() && seen < 200; seen++) {
            int k = fix ? j.phase : m.built;
            if (k >= plan.size()) { if (!fix) finished(c, i, m, maker); return !fix; }
            Part p = plan.get(k);
            if (!fix && p.role() == Role.STAIR && (k == 0 || plan.get(k - 1).role() != Role.STAIR) && plan.stream().limit(k).noneMatch(x -> x.role() == Role.STAIR)) roof(c, m, plan);
            int r = fix && !later(p.role()) ? NEXT : lay(c, level, m, j, maker, book, p, k < AvatarHouse.core(m.homeStyle), fix);
            if (r == WAIT) return true;
            if (r == STOP) return false;
            if (r == LAID) { laid++; j.count++; }
            j.wait = j.digging = 0;
            if (fix) j.phase++; else m.built++;
        }
        return true;
    }

    private static void finished(CloneEntity c, AvatarRoster.Individual i, AvatarMind m, ServerPlayer maker) {
        m.run(AvatarMind.Need.FUN, 30);
        m.xp += 20;
        com.newuniverse.nusmp.quests.NusmpEvents.fire(maker, m.wished ? "avatarpath.base" : "avatarpath.home");
        if (AvatarHouse.house(m.homeStyle) >= AvatarHouse.STYLES) com.newuniverse.nusmp.quests.NusmpEvents.fire(maker, "avatarpath.base_new");
        if (m.wished) return;                                                      // it speaks when the last lamp burns and the fields are sown
        BlockPos at = BlockPos.of(m.home);
        AvatarLife.say(maker, i, "home", "My %s is finished. Come and see it some time: %s %s %s.", AvatarHouse.NAMES[m.homeStyle], at.getX(), at.getY(), at.getZ());
    }

    /** Out of the cell it is to fill, one step to the side: a long step towards the house would put it behind its own wall again, for ever. */
    private static boolean aside(CloneEntity c, ServerLevel level, BlockPos at) {
        for (int dy : new int[]{0, -1, 1, -2, 2}) for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos b = at.relative(d).above(dy);
            if (!AvatarHands.stand(level, b)) continue;
            c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
            c.getNavigation().stop();
            return true;
        }
        return false;
    }

    /** One part of the plan: {@link #NEXT} it is as it should be (or cannot be helped), {@link #LAID}, {@link #WAIT} it is at it, {@link #STOP} it lacks something ({@link Job#lack}) or cannot get there. */
    private static int lay(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker, AvatarBook book, Part p, boolean house, boolean fix) {
        BlockPos at = AvatarLife.world(m, p.x(), p.y(), p.z());
        Role r = p.role();
        if (!level.isLoaded(at)) { AvatarLife.go(c, level, j, BlockPos.of(m.home).above(), 4); return AvatarLife.lost(j) ? STOP : WAIT; }
        if (fix && j.bad.contains(at.asLong())) return NEXT;
        if (r == Role.CLEAR) {
            at = tallest(level, at);
            if (at == null) return NEXT;
        }
        BlockState now = level.getBlockState(at);
        if (r != Role.CLEAR && right(r, now)) return NEXT;
        // where it stands to do it: inside for the house, so that it is never on top of its own wall, beside it in the yard
        int old = AvatarHouse.house(m.homeStyle), w = AvatarHouse.half(AvatarHouse.small(old)) - 2;
        boolean inside = house && r != Role.CLEAR && p.y() > 0 && p.z() > -3 && !fix;     // a stair further out is laid from the yard
        BlockPos stand = inside ? AvatarLife.world(m, Math.clamp(p.x(), -w, w), 1, Math.clamp(p.z(), 2, AvatarHouse.depth(AvatarHouse.small(old)) - 2)) : AvatarLife.world(m, p.x() == -2 && p.z() < -2 ? -1 : Math.clamp(p.x(), -9, 9), 1, p.x() <= -2 && p.z() == -2 ? -1 : Math.clamp(p.z(), -6, 9));      // always this side of the fence
        double flat = Math.hypot(at.getX() + 0.5 - c.getX(), at.getZ() + 0.5 - c.getZ());
        if (flat > 6.5 || Math.abs(at.getY() - c.getY()) > 13) { 
            AvatarLife.go(c, level, j, stand, 1.8);
            if (!AvatarLife.lost(j)) return WAIT;
            j.stuck = 0;
            if (!fix) return STOP;
            j.bad.add(at.asLong());                                                  // the rest can still be done
            return NEXT;
        }
        if (r == Role.PATH && now.is(BlockTags.DIRT)) {
            if (!level.getBlockState(at.above()).isAir() && level.getBlockState(at.above()).canBeReplaced() && level.getFluidState(at.above()).isEmpty()) return AvatarHands.dig(c, level, maker, at.above()) || AvatarHands.spent(level) ? WAIT : NEXT;
            if (AvatarHands.spent(level)) return WAIT;
            return AvatarHands.turn(c, level, maker, at, Blocks.DIRT_PATH.defaultBlockState(), net.minecraft.sounds.SoundEvents.SHOVEL_FLATTEN) ? LAID : NEXT;
        }
        if (!now.canBeReplaced()) {
            if (now.hasBlockEntity() || !AvatarLife.wild(now)) { if (fix) j.bad.add(at.asLong()); return NEXT; }      // not its to clear: it builds round it
            AvatarLife.tool(c, now);
            int dug = AvatarLife.dig(c, level, j, at, maker);
            return dug >= 0 ? WAIT : ++j.wait > 4 ? NEXT : WAIT;
        }
        if (p.y() == 0) {                                                          // a footing where the ground falls away
            BlockPos under = at.below();
            for (int k = 0; k < 6 && level.getBlockState(under).canBeReplaced(); k++) under = under.below();
            under = under.above();
            if (under.getY() < at.getY()) {
                int slot = AvatarLife.find(c, s -> s.is(ItemTags.DIRT));
                if (slot < 0) slot = AvatarLife.find(c, s -> stone(block(s)));
                if (slot < 0) { if (r == Role.SOIL) return NEXT; j.lack = Kind.STONE; return STOP; }
                Item it = c.inventory.getItem(slot).getItem();
                if (AvatarHands.place(c, level, maker, under, block(c.inventory.getItem(slot)).defaultBlockState())) AvatarKit.use(c, it, 1); else if (!AvatarHands.spent(level) && ++j.wait > 8) return NEXT;
                return WAIT;
            }
        }
        BlockState want = look(m, p);
        Item with = material(c, book, m, p, want);
        if (with == null) {
            if (r == Role.SOIL && p.y() > 0) {                                      // a hill takes more earth than it carries: out from under the floor
                BlockPos earth = under(level, m);
                if (earth != null) { AvatarLife.tool(c, level.getBlockState(earth)); if (AvatarLife.dig(c, level, j, earth, maker) >= 0 || ++j.wait <= 4) return WAIT; }
                with = nearest(c, want, x -> stone(block(x)), 9);                      // thin earth over rock: a stony hill
            }
        }
        if (with == null) {
            if (later(r) || r == Role.FIELD || r == Role.PATH) return NEXT;
            j.lack = kind(m, r);
            return STOP;
        }
        boolean two = r == Role.BED || r == Role.DOOR;
        if (with instanceof BlockItem b && b.getBlock() != want.getBlock() && r != Role.TORCH && r != Role.PATH) want = b.getBlock().withPropertiesOf(want);
        if (two && !level.getBlockState(r == Role.BED ? at.relative(AvatarLife.turned(m, p.face())) : at.above()).canBeReplaced()) { j.bad.add(at.asLong()); return NEXT; }
        Block b = want.getBlock();
        if (b instanceof CrossCollisionBlock || b instanceof WallBlock || b instanceof StairBlock) want = Block.updateFromNeighbourShapes(want, level, at);
        AvatarHands.face(c, at);
        if (!AvatarHands.place(c, level, maker, at, want)) {
            if (AvatarHands.spent(level)) return WAIT;
            if (c.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(at))) {      // it stood in its own way
                if (inside && !AvatarHouse.late(r)) AvatarLife.climb(c, level, AvatarLife.world(m, 0, 1, 3)); else if (!aside(c, level, at)) AvatarLife.climb(c, level, AvatarLife.world(m, 0, 1, -4));
            }
            if (++j.wait <= 6) return WAIT;
            if (fix) j.bad.add(at.asLong());
            return NEXT;
        }
        if (two) level.getBlockState(at).getBlock().setPlacedBy(level, at, level.getBlockState(at), c, new ItemStack(with));
        AvatarKit.use(c, with, 1);
        if (r == Role.WATER) AvatarKit.store(c, new ItemStack(Items.BUCKET));
        return LAID;
    }

    /** Earth below the house. Two layers with one left between them: no hollow is high enough for a monster to appear in. */
    private static BlockPos under(ServerLevel level, AvatarMind m) {
        for (int y : new int[]{-1, -3}) for (int z = 0; z <= 8; z++) for (int x = -4; x <= 4; x++) {
            BlockPos at = AvatarLife.world(m, x, y, z);
            if (level.getBlockState(at).is(BlockTags.DIRT) && level.getBlockState(at.above()).canOcclude()) return at;
        }
        return null;
    }

    /** What sticks out of this column and has to go, topmost first: a rise of the ground, a tree. Grass and flowers may stay. */
    private static BlockPos tallest(ServerLevel level, BlockPos at) {
        for (int y = 11; y >= 0; y--) {
            BlockState s = level.getBlockState(at.above(y));
            if (s.isAir() || s.canBeReplaced() || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || !AvatarLife.wild(s) || s.hasBlockEntity()) continue;
            return at.above(y);
        }
        return null;
    }

    // ------------------------------------------------------------------ building for its maker
    /** What an avatar that was asked for a base does next: build, fetch what is missing, then the finishing touches. Null = nothing just now. */
    static Goal next(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        if (!m.wished || m.homeStyle < AvatarHouse.HOMESTEAD || !level.dimension().location().toString().equals(m.homeDim)) { over(maker, i); return null; }
        long time = level.getGameTime();
        if (m.need(AvatarMind.Need.REST) < 4 && j.tired.getOrDefault(Goal.SLEEP, 0L) <= time) return Goal.SLEEP;
        if (m.need(AvatarMind.Need.FOOD) < 25 && AvatarLife.has(c, AvatarKit::edible)) return Goal.EAT;
        int[] have = have(c), need = need(m);
        boolean stands = m.built >= AvatarHouse.plan(m.homeStyle).size();
        if (stands && j.lack == null && j.step == 0 && have[0] < 32 && WOODEN.matcher(lacks(level, m)).find()) {      // the last wood went into the fence: one more trip for the gate, the barrels and the torches
            j.step = 1;
            j.fails = 0;
            j.told = false;
            j.lack = Kind.WOOD;
        }
        if (stands) need[0] = 48;
        if (j.lack != null) {
            int k = j.lack.ordinal(), enough = Math.min(need[k], k == 0 ? 160 : 128);
            // enough, or no more to be found just now: it builds on with what it has
            if (have[k] >= Math.max(8, enough) || !AvatarKit.hasRoom(c) || j.told && j.fails >= 3 && have[k] >= j.had + 24) { j.lack = null; j.fails = 0; j.told = false; return Goal.BUILD; }
            boolean pick = AvatarLife.has(c, s -> s.getItem() instanceof PickaxeItem) || c.getMainHandItem().getItem() instanceof PickaxeItem, axe = AvatarLife.has(c, s -> s.getItem() instanceof AxeItem) || c.getMainHandItem().getItem() instanceof AxeItem;
            if (!j.told) {
                j.told = true;
                j.had = have[k];
                AvatarLife.tell(maker, i, "fetch", k == 0 ? "I am short of wood, about %s planks. I will go and fell some trees." : "I am short of stone, about %s blocks. I will go and dig some.", need[k] - have[k]);
            }
            if (stands && j.fails >= 5) { j.lack = null; j.fails = 0; j.told = false; return next(c, level, i, m, j, maker); }      // not worth waiting for
            if (j.fails >= 10) {                                                      // it has looked everywhere: it waits a while, and says so
                j.fails = 0;
                j.planAt = time + 1200;
                AvatarLife.tell(maker, i, "nothing", k == 0 ? "I find no trees anywhere near. Throw me some wood and I go on." : "I find no stone I can dig. Throw me some and I go on.");
                return null;
            }
            boolean craft = have[0] >= 12 && j.tired.getOrDefault(Goal.CRAFT, 0L) <= time;
            if (k == 1 && !pick) return craft ? Goal.CRAFT : Goal.WOOD;
            return k == 0 && !axe && craft ? Goal.CRAFT : k == 0 ? Goal.WOOD : Goal.MINE;
        }
        if (m.built < AvatarHouse.plan(m.homeStyle).size()) return Goal.BUILD;
        if (j.step < AFTER.length) { Goal g = AFTER[j.step++]; j.doing = "finishing your base"; return g; }
        String lacks = lacks(level, m);
        BlockPos gate = AvatarLife.world(m, 0, 1, -7);
        AvatarLife.tell(maker, i, "base", lacks.isEmpty() ? "Your base is finished: the gate is at %s %s %s." : "Your base stands: the gate is at %s %s %s. It could still use %s.", gate.getX(), gate.getY(), gate.getZ(), lacks);
        over(maker, i);
        return null;
    }

    private static void over(ServerPlayer maker, AvatarRoster.Individual i) {
        AvatarPathService.order(maker.server, maker.getUUID(), i, i.mind.then == AvatarRecords.Order.BASE ? AvatarRecords.Order.FOLLOW : i.mind.then);
    }

    // ------------------------------------------------------------------ gate and pen
    private static boolean within(AvatarMind m, BlockPos at, int x0, int z0, int x1, int z1) {
        BlockPos a = AvatarLife.world(m, x0, -4, z0), b = AvatarLife.world(m, x1, 9, z1);
        return at.getX() >= Math.min(a.getX(), b.getX()) && at.getX() <= Math.max(a.getX(), b.getX()) && at.getZ() >= Math.min(a.getZ(), b.getZ()) && at.getZ() <= Math.max(a.getZ(), b.getZ()) && at.getY() >= a.getY() && at.getY() <= b.getY();
    }

    /** The way in or out of its own fence, and of the pen inside it, leads through a gate: where to walk first, opening it on the way. Null = there is no fence between. */
    static BlockPos gate(CloneEntity c, ServerLevel level, Job j, BlockPos to) {
        AvatarMind m = j.mind;
        if (m == null || m.homeStyle < AvatarHouse.HOMESTEAD || !m.hasHome() || !level.dimension().location().toString().equals(m.homeDim)) return null;
        BlockPos at = c.blockPosition();
        if (!BlockPos.of(m.home).closerThan(at, 36)) return null;
        boolean pen = within(m, at, -9, -6, -3, -3), yard = within(m, at, -9, -6, 9, 9);
        if (yard && pen != within(m, to, -9, -6, -3, -3)) return through(c, level, j, AvatarLife.world(m, -2, 1, -4), AvatarLife.world(m, pen ? -3 : -1, 1, -4), AvatarLife.world(m, pen ? 0 : -4, 1, -4));
        if (!yard && !within(m, to, -9, -6, 9, 9)) return round(level, m, at, to);
        return yard == within(m, to, -9, -6, 9, 9) ? null : through(c, level, j, AvatarLife.world(m, 0, 1, -7), AvatarLife.world(m, 0, 1, yard ? -6 : -8), AvatarLife.world(m, 0, 1, yard ? -9 : -5));
    }

    /** From one side of its plot to another: the corner to walk to, so that it goes round the fence. Null = nothing is in the way. */
    private static BlockPos round(ServerLevel level, AvatarMind m, BlockPos from, BlockPos to) {
        BlockPos a = AvatarLife.world(m, -10, 0, -7), b = AvatarLife.world(m, 10, 0, 10);
        var plot = new net.minecraft.world.phys.AABB(Math.min(a.getX(), b.getX()), -1, Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()) + 1, 1, Math.max(a.getZ(), b.getZ()) + 1);
        var here = new net.minecraft.world.phys.Vec3(from.getX() + 0.5, 0, from.getZ() + 0.5);
        var there = new net.minecraft.world.phys.Vec3(to.getX() + 0.5, 0, to.getZ() + 0.5);
        if (plot.contains(here) || plot.clip(here, there).isEmpty()) return null;
        net.minecraft.world.phys.Vec3 best = null;
        double least = Double.MAX_VALUE;
        for (double x : new double[]{plot.minX - 1.5, plot.maxX + 1.5}) for (double z : new double[]{plot.minZ - 1.5, plot.maxZ + 1.5}) {
            var corner = new net.minecraft.world.phys.Vec3(x, 0, z);
            if (corner.distanceTo(here) < 1.8 || plot.clip(here, corner).isPresent()) continue;
            double way = corner.distanceTo(here) + corner.distanceTo(there) + (plot.clip(corner, there).isPresent() ? 20 : 0);
            if (way < least) { least = way; best = corner; }
        }
        return best == null ? null : AvatarHands.surface(level, (int) Math.floor(best.x), (int) Math.floor(best.z));
    }

    private static BlockPos through(CloneEntity c, ServerLevel level, Job j, BlockPos gate, BlockPos before, BlockPos behind) {
        if (!level.isLoaded(gate) || !(level.getBlockState(gate).getBlock() instanceof FenceGateBlock)) return null;
        if (gate.distToCenterSqr(c.position()) > 6) return before;
        if (j.opened != null && !j.opened.equals(gate)) close(level, j);
        if (!level.getBlockState(gate).getValue(FenceGateBlock.OPEN)) swing(level, gate, level.getBlockState(gate), true);
        j.opened = gate;
        return behind;
    }

    private static void close(ServerLevel level, Job j) {
        if (level.isLoaded(j.opened) && level.getBlockState(j.opened).getBlock() instanceof FenceGateBlock && level.getBlockState(j.opened).getValue(FenceGateBlock.OPEN)) swing(level, j.opened, level.getBlockState(j.opened), false);
        j.opened = null;
    }

    /** It shuts the gate behind it. */
    static void shut(CloneEntity c, ServerLevel level, Job j) {
        if (j.opened == null || j.opened.distToCenterSqr(c.position()) < 3) return;
        close(level, j);
    }

    private static void swing(ServerLevel level, BlockPos at, BlockState s, boolean open) {
        level.setBlock(at, s.setValue(FenceGateBlock.OPEN, open), 10);
        level.playSound(null, at, open ? net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN : net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1);
    }

    private static List<Animal> penned(ServerLevel level, AvatarMind m) {
        return level.getEntitiesOfClass(Animal.class, new net.minecraft.world.phys.AABB(AvatarLife.world(m, AvatarHouse.PEN_X, 1, AvatarHouse.PEN_Z)).inflate(5, 2, 5));
    }

    static boolean wantsHerd(ServerLevel level, AvatarMind m) {
        return m.homeStyle >= AvatarHouse.HOMESTEAD && AvatarPathConfig.penAnimals() > 0 && level.isLoaded(BlockPos.of(m.home)) && level.getBlockState(AvatarLife.world(m, -2, 1, -4)).getBlock() instanceof FenceGateBlock && penned(level, m).size() < AvatarPathConfig.penAnimals();
    }

    /** Leads one animal of the wild home on a leash into its pen. It breeds none. */
    static boolean herd(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "bringing an animal to the pen";
        if (j.beast == null) {
            if (!wantsHerd(level, m)) return false;
            List<Animal> pen = penned(level, m);
            j.beast = level.getEntitiesOfClass(Animal.class, c.getBoundingBox().inflate(32, 8, 32), e -> AvatarLife.meat(e) && !e.isBaby() && !e.isLeashed() && !e.hasCustomName() && !e.isPersistenceRequired() && !pen.contains(e) && level.mayInteract(maker, e.blockPosition()))
                    .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(c))).orElse(null);
            if (j.beast == null) return false;
        }
        Animal a = j.beast;
        if (!a.isAlive() || a.level() != level) return false;
        if (j.phase == 0) {
            if (!AvatarLife.go(c, level, j, a.blockPosition(), 3)) return j.age < 120;
            a.setLeashedTo(c, true);
            j.phase = 1;
            return true;
        }
        BlockPos pen = AvatarLife.world(m, AvatarHouse.PEN_X, 1, AvatarHouse.PEN_Z);
        if (!AvatarLife.go(c, level, j, AvatarLife.world(m, 0, 1, -4), 3) && !AvatarLife.lost(j)) return j.age < 400;
        a.dropLeash(true, false);
        if (AvatarLife.lost(j) || !AvatarHands.stand(level, pen)) return false;
        a.teleportTo(pen.getX() + 0.5, pen.getY(), pen.getZ() + 0.5);                // over the fence it is lifted
        a.setPersistenceRequired();
        m.xp += 1;
        j.count = 1;
        return false;
    }
}

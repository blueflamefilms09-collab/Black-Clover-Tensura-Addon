package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarHands.Search;
import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Goal;
import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Need;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.entity.magic.misc.NonPlayerFishingHook;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * An avatar living on its own, the way a player does: it looks after its needs, fells trees, mines, builds a base, cooks, farms, fishes, brews, enchants, explores and goes through the Nether,
 * each in its own order and measure ({@link AvatarMind}). It thinks every 10 ticks and does one small thing at a time with real tools and materials. It makes no redstone, no hoppers, breeds nothing.
 * Cost: one look per free avatar every 10 ticks, bounded by {@link AvatarHands}' shared budget; nothing at all while the server is strained or its maker is offline.
 */
final class AvatarLife {
    private AvatarLife() {}

    /** What one avatar is busy with. Kept by avatar, not by body: a trip through a portal gives it a new body. */
    static final class Job {
        Goal goal;
        /** What it carried when it set out for more. */
        int had;
        /** Its work is done look by look from outside (admin, self-test): its own thinking keeps off the goal. */
        boolean led;
        int phase, age, stuck, digging, wait, count;
        double best;
        BlockPos at, spot, heading;
        long planAt, lineAt, bookAt;
        int page;
        String doing = "";
        boolean dry, told;
        AvatarMind mind;
        AvatarBase.Kind lack;                                                    // what the house in hand has run out of
        int step, fails;
        long fixAt, askAt;
        double way = Double.NaN;                                                 // it keeps its direction while it searches
        BlockPos opened, by;                                                     // the gate it left open, the way it takes round a fence
        int turns;
        Animal beast;
        Search search;
        final Deque<BlockPos> todo = new ArrayDeque<>();
        final Set<Long> bad = new HashSet<>();
        final Map<Goal, Long> tired = new EnumMap<>(Goal.class);          // when a thing that led nowhere may be tried again

        void start(Goal g) {
            goal = g;
            phase = age = stuck = digging = wait = count = 0;
            best = Double.MAX_VALUE;
            at = spot = heading = null;
            search = null;
            dry = false;
            beast = null;
            todo.clear();
        }
    }

    private static final Map<UUID, Job> JOBS = new HashMap<>();

    static Job job(AvatarRoster.Individual i) {
        Job j = JOBS.computeIfAbsent(i.id, k -> new Job());
        j.mind = i.mind;
        return j;
    }
    static void forget(UUID id) { JOBS.remove(id); }
    static void stop() { JOBS.clear(); AvatarBook.forget(); AvatarBase.forget(); }

    /** Does it look after itself: free, or building what its maker asked for? */
    static boolean alone(AvatarRecords.Order o) { return o == AvatarRecords.Order.FREE || o == AvatarRecords.Order.BASE; }

    static String doing(AvatarRoster.Individual i) {
        Job j = JOBS.get(i.id);
        return j == null || !alone(i.order) ? "" : j.doing;
    }

    // ------------------------------------------------------------------ every 5 s, whatever its order
    static void second(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        AvatarMind m = i.mind;
        if (maker == null || !AvatarPathConfig.life()) return;
        boolean near = maker.level() == c.level() && maker.distanceToSqr(c) < 64 * 64;
        boolean busy = c.getDeltaMovement().horizontalDistanceSqr() > 0.0009 || c.getTarget() != null;
        m.together(5, near);
        if (AvatarPathConfig.needs()) needs(c, i, m, maker, near, busy);
        AvatarRecords.Order o = i.order;
        if (o != AvatarRecords.Order.FREE && (o == AvatarRecords.Order.FOLLOW || o == AvatarRecords.Order.GUARD) && !near && !c.isStatic() && !m.hunting
                && m.neglect >= AvatarPathConfig.freeAfterMinutes() * 60) {
            AvatarPathService.order(c.getServer(), maker.getUUID(), i, AvatarRecords.Order.FREE);
            m.before = o;
            say(maker, i, "alone", "I have waited long enough. I will look after myself for a while.");
        } else if (o == AvatarRecords.Order.FREE && m.before != null && maker.level() == c.level() && maker.distanceToSqr(c) < 24 * 24) {
            AvatarRecords.Order back = m.before;
            m.before = null;
            wake(c, i);
            AvatarPathService.order(c.getServer(), maker.getUUID(), i, back);
            say(maker, i, "back", m.bond < 0 ? "Oh. You remembered that I exist." : m.bond > 60 ? "You are back! Look what I have done meanwhile." : "There you are.");
        }
    }

    private static void needs(CloneEntity c, AvatarRoster.Individual i, AvatarMind m, ServerPlayer maker, boolean near, boolean busy) {
        m.live(5, i.family, busy, !near);
        if (!busy && !alone(i.order)) m.run(Need.REST, 1.5f);                       // standing about is rest enough for one who follows
        if (c.getTarget() == null && !c.isSleeping()) {
            boolean hurt = c.getHealth() < c.getMaxHealth() * 0.6f;
            if ((m.need(Need.FOOD) < 45 || hurt && m.need(Need.FOOD) < 90) && !eat(c, i, m, hurt) && m.need(Need.FOOD) < 20 && !alone(i.order)) {
                Job j = job(i);
                if (near && c.level().getGameTime() > j.lineAt) {
                    j.lineAt = c.level().getGameTime() + 6000;
                    say(maker, i, "hungry", "I am hungry, and I have nothing left to eat.");
                }
            }
        }
        if (m.need(Need.FOOD) > 60 && c.getHealth() < c.getMaxHealth()) { c.heal(c.getMaxHealth() * 0.01f); m.run(Need.FOOD, -0.5f); }
        if (m.need(Need.FOOD) < 4 || m.need(Need.REST) < 3) c.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 0, true, false));
    }

    /** One bite or draught out of its bag. */
    private static boolean eat(CloneEntity c, AvatarRoster.Individual i, AvatarMind m, boolean hurt) {
        int best = -1;
        double top = 0;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            if (c.getSlotFromId(n) != null) continue;
            ItemStack s = c.inventory.getItem(n);
            double v = worth(s, m.need(Need.FOOD) < 10, hurt);
            if (v > top) { top = v; best = n; }
        }
        if (best < 0) return false;
        ItemStack s = c.inventory.getItem(best);
        FoodProperties food = s.get(DataComponents.FOOD);
        AvatarKit.eat(c, i, s);
        c.inventory.setItem(best, s);
        if (food != null) { m.run(Need.FOOD, food.nutrition() * 6); c.heal(food.nutrition() * 0.5f); }
        if (m.is(com.newuniverse.nusmp.avatar.AvatarPersonality.GLUTTONOUS)) m.run(Need.FUN, 6);
        return true;
    }

    private static double worth(ItemStack s, boolean starving, boolean hurt) {
        if (s.isEmpty() || !AvatarKit.edible(s) || s.is(Items.GOLDEN_APPLE) && !hurt || s.is(Items.ENCHANTED_GOLDEN_APPLE) || s.is(Items.CHORUS_FRUIT)) return 0;
        FoodProperties food = s.get(DataComponents.FOOD);
        if (food != null) {
            for (var e : food.effects()) if (e.effect().getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return starving ? 0.1 : 0;
            return food.nutrition() + food.saturation() * 0.5;
        }
        PotionContents potion = s.get(DataComponents.POTION_CONTENTS);
        if (!hurt || potion == null) return 0;
        for (MobEffectInstance e : potion.getAllEffects()) if (e.is(MobEffects.HEAL) || e.is(MobEffects.REGENERATION)) return 30;
        return 0;
    }

    static void say(ServerPlayer maker, AvatarRoster.Individual i, String key, String line, Object... args) {
        if (maker == null || !AvatarPathConfig.personaChat() || i.persona == AvatarRecords.Persona.QUIET) return;
        tell(maker, i, key, line, args);
    }

    /** What its maker has to know, chatty or not: about work that was asked for. */
    static void tell(ServerPlayer maker, AvatarRoster.Individual i, String key, String line, Object... args) {
        maker.sendSystemMessage(net.minecraft.network.chat.Component.literal("<" + i.name + "> ").append(com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.life." + key, line, args)));
    }

    // ------------------------------------------------------------------ every 10 ticks, when free
    static void think(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        if (!alone(i.order) || maker == null || c.isStatic() || i.mind.hunting || !AvatarPathConfig.life() || !(c.level() instanceof ServerLevel level)) return;
        AvatarMind m = i.mind;
        Job j = job(i);
        if (c.getTarget() != null) {
            if (c.isSleeping()) wake(c, i);
            if (c.fishing != null) { c.fishing.discard(); c.fishing = null; }
            AvatarHands.draw(c);
            j.stuck = 0;
            j.doing = "fighting " + c.getTarget().getName().getString();
            if (c.getHealth() < c.getMaxHealth() * m.fleesAt()) flee(c, m, j);
            return;
        }
        if (AvatarHands.strained(level)) return;                                    // the server has no time to spare
        if (level.getGameTime() % 20 < 10) {
            ServerPlayer giver = AvatarHands.gather(c, maker);
            if (giver != null) { m.please(3); say(giver, i, "gift", "For me? Thank you."); }
        }
        AvatarBase.shut(c, level, j);
        if (j.led) return;
        if (j.goal == null) {
            if (level.getGameTime() < j.planAt) return;
            if (i.order == AvatarRecords.Order.BASE) {
                Goal g = AvatarBase.next(c, level, i, m, j, maker);
                if (i.order != AvatarRecords.Order.BASE) return;
                if (g != null) j.start(g); else { j.planAt = Math.max(j.planAt, level.getGameTime() + 40); j.doing = "waiting"; return; }
            } else plan(c, level, i, m, j, maker);
            if (j.goal == null) { j.planAt = level.getGameTime() + 100; j.doing = "looking around"; return; }
        }
        j.age++;
        boolean on;
        try { on = j.age < 1200 && act(c, level, i, m, j, maker); } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(AvatarLife.class).warn("Avatar {} gives up {}", i.name, j.goal, e);
            on = false;
        }
        if (on || j.goal == null) return;
        boolean asked = i.order == AvatarRecords.Order.BASE;
        if (j.count > 0) { m.count(j.goal); j.fails = 0; }
        else if (j.goal != Goal.BUILD || j.lack == null) { j.tired.put(j.goal, level.getGameTime() + (asked ? 200 : 1200)); if (asked) j.fails++; }         // it came to nothing: something else for a minute
        if (c.isSleeping()) wake(c, i);
        if (c.fishing != null) { c.fishing.discard(); c.fishing = null; }
        AvatarHands.draw(c);
        j.goal = null;
        j.planAt = level.getGameTime() + (asked ? 5 : 20 + c.getRandom().nextInt(40));
    }

    private static void flee(CloneEntity c, AvatarMind m, Job j) {
        Vec3 away = c.position().subtract(c.getTarget().position()).multiply(1, 0, 1).normalize().scale(16);
        SubordinateHelper.removeTarget(c);
        BlockPos to = AvatarHands.surface((ServerLevel) c.level(), Mth(c.getX() + away.x), Mth(c.getZ() + away.z));
        if (to != null) walk(c, to, 1.3f);
        j.doing = "running away";
    }

    private static int Mth(double v) { return net.minecraft.util.Mth.floor(v); }

    static void wake(CloneEntity c, AvatarRoster.Individual i) {
        if (!c.isSleeping()) return;
        c.stopSleeping();
        AvatarPathService.applyOrder(c, i);
    }

    // ------------------------------------------------------------------ what is in the bag
    /** One look through the bag, so a plan costs one walk over 36 stacks. */
    private static final class Bag {
        int logs, planks, cobble, food, raw, ore, iron, diamond, coal, lapis, seeds, wool, free, torches, bottles, wart, surplus;
        boolean pick, axe, hoe, rod, bucket, water, enchantable, shears;
        double pickGrade = -1;

        Bag(CloneEntity c, AvatarBook book) {
            for (int n = 0; n < c.inventory.getContainerSize(); n++) {
                ItemStack s = c.inventory.getItem(n);
                boolean bag = c.getSlotFromId(n) == null;
                if (s.isEmpty()) { if (bag) free++; continue; }
                int k = s.getCount();
                if (s.is(ItemTags.LOGS)) logs += k;
                else if (s.is(ItemTags.PLANKS)) planks += k;
                else if (s.is(ItemTags.STONE_CRAFTING_MATERIALS)) cobble += k;
                else if (s.is(ItemTags.WOOL)) wool += k;
                else if (s.is(Items.IRON_INGOT)) iron += k;
                else if (s.is(Items.DIAMOND)) diamond += k;
                else if (s.is(ItemTags.COALS)) coal += k;
                else if (s.is(Items.LAPIS_LAZULI)) lapis += k;
                else if (s.is(Items.TORCH)) torches += k;
                else if (s.is(Items.GLASS_BOTTLE)) bottles += k;
                else if (s.is(Items.NETHER_WART)) wart += k;
                else if (s.is(Items.BUCKET)) bucket = true;
                else if (s.is(Items.WATER_BUCKET)) water = true;
                if (seed(s)) seeds += k;
                if (s.is(Tags.Items.RAW_MATERIALS) || s.is(Tags.Items.ORES)) ore += k;
                FoodProperties f = s.get(DataComponents.FOOD);
                if (f != null && worth(s, false, true) > 0) food += f.nutrition() * k;
                if (raw(book, s)) raw += k;
                if (s.getItem() instanceof PickaxeItem p) { pick = true; pickGrade = Math.max(pickGrade, p.getTier().getAttackDamageBonus()); }
                if (s.getItem() instanceof AxeItem) axe = true;
                if (s.is(ItemTags.HOES)) hoe = true;
                if (s.getItem() instanceof FishingRodItem) rod = true;
                if (s.isEnchantable()) enchantable = true;
                if (bag && !keep(s)) surplus += k;
            }
        }
        int wood() { return planks + logs * 4; }
    }

    static boolean seed(ItemStack s) { return s.getItem() instanceof BlockItem b && b.getBlock() instanceof CropBlock; }

    private static boolean raw(AvatarBook book, ItemStack s) {
        if (!s.has(DataComponents.FOOD)) return false;
        ItemStack out = book.fired(s);
        return !out.isEmpty() && out.has(DataComponents.FOOD);
    }

    /** What it carries with it; the rest goes into its chest. */
    private static boolean keep(ItemStack s) {
        return AvatarKit.own(s) || s.has(DataComponents.FOOD) || s.has(DataComponents.POTION_CONTENTS) || s.isDamageableItem() || seed(s) || s.is(ItemTags.LOGS) || s.is(ItemTags.PLANKS)
                || s.is(ItemTags.STONE_CRAFTING_MATERIALS) || s.is(ItemTags.WOOL) || s.is(ItemTags.COALS) || s.is(Tags.Items.INGOTS) || s.is(Tags.Items.GEMS) || s.is(Tags.Items.RAW_MATERIALS)
                || s.is(Items.TORCH) || s.is(Items.STICK) || s.is(Items.STRING) || s.is(Items.GLASS_BOTTLE) || s.is(Tags.Items.BUCKETS) || s.is(Items.NETHER_WART) || s.is(Items.BLAZE_POWDER)
                || s.is(Items.BLAZE_ROD) || s.is(Items.OBSIDIAN) || s.is(Items.BOOK) || s.is(Items.FLINT) || s.is(Items.SAND) || s.is(Items.GLASS) || s.is(Items.GLASS_PANE) || s.is(Items.ARROW)
                || s.is(ItemTags.SAPLINGS) || BuiltInRegistries.ITEM.getKey(s.getItem()).equals(AvatarBook.POT);
    }

    // ------------------------------------------------------------------ choosing
    /** What each goal is worth to it just now; 0 = not possible or no reason to. */
    private static void plan(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        AvatarBook book = AvatarBook.of(level);
        Bag b = new Bag(c, book);
        AvatarHands.wear(c);
        Map<Goal, Double> want = new EnumMap<>(Goal.class);
        boolean land = AvatarPathConfig.worldWork() && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        boolean nether = level.dimension() == Level.NETHER, home = m.hasHome() && level.dimension().location().toString().equals(m.homeDim);
        double away = home ? Math.sqrt(BlockPos.of(m.home).distSqr(c.blockPosition())) : 0;
        boolean night = level.isNight() && level.dimensionType().hasSkyLight();
        float food = m.need(Need.FOOD), rest = m.need(Need.REST);
        if (nether && m.netherPortal != 0) { j.start(Goal.NETHER); j.phase = 3; return; }                // it was away when the world stopped: carry on
        boolean done = home && m.built >= AvatarHouse.core(m.homeStyle), unfinished = home && m.built < AvatarHouse.plan(m.homeStyle).size();       // a homestead is lived in while its yard is laid out
        if (j.lack != null && AvatarBase.have(c)[j.lack.ordinal()] >= 96) j.lack = null;
        want.put(Goal.EAT, food < 80 && b.food > 0 ? 0.5 + (100 - food) / 40 : 0);
        want.put(Goal.SLEEP, rest < 25 ? 4.0 : night && rest < 75 ? 2 : 0);
        if (land && b.free > 1 && level.dimensionType().natural()) {
            want.put(Goal.WOOD, b.wood() < 24 || j.lack == AvatarBase.Kind.WOOD ? 3 : unfinished && b.wood() < 160 ? 1.6 : b.wood() < 64 ? 0.5 : 0);
            want.put(Goal.MINE, !b.pick ? 0 : j.lack == AvatarBase.Kind.STONE ? 3 : b.cobble < 24 ? 2 : m.need(Need.FOOD) < 40 || c.getHealth() < c.getMaxHealth() * 0.6f ? 0 : home ? 1 : 0.6);
            want.put(Goal.FORAGE, b.seeds < 8 || b.food < 12 ? 1 : 0.1);
            want.put(Goal.FARM, done && (b.hoe || m.garden) && (b.seeds > 0 || m.garden) ? 1.1 : 0);
        }
        if (land && level.dimensionType().natural())
            want.put(Goal.BUILD, !home && !m.hasHome() ? b.wood() >= 48 ? 2 : 0 : !unfinished ? missing(c, level, m, j, book) != null ? 1.2 : 0 : j.lack != null ? 0 : b.wood() >= 12 || b.cobble >= 24 ? 2.2 : 0);
        want.put(Goal.HERD, land && done && !unfinished && !night && AvatarBase.wantsHerd(level, m) ? 0.8 : 0);
        want.put(Goal.CRAFT, level.getGameTime() > j.bookAt && (b.wood() >= 8 || b.cobble >= 3 || b.iron >= 1) ? 1.6 : 0);
        want.put(Goal.HUNT, c.getHealth() < c.getMaxHealth() * 0.7f ? 0 : b.food < 24 ? 1.3 : m.aggressive() ? 0.9 : 0.35);
        want.put(Goal.FISH, b.rod ? b.food < 24 ? 1.2 : 0.6 : 0);
        want.put(Goal.COOK, (b.raw > 0 || b.ore > 0 || home && b.food > 0) && fire(level, m, c) != null ? b.raw > 0 || b.ore > 2 ? 1.8 : 0.5 : 0);
        want.put(Goal.STORE, home && done && (b.surplus > 24 || b.free < 5) ? 2.0 : 0);
        want.put(Goal.ENCHANT, home && b.lapis > 0 && b.enchantable && m.level() >= 3 && standing(level, m, AvatarHouse.Role.ENCHANT) != null ? 1.6 : 0);
        want.put(Goal.BREW, home && (b.bottles > 0 || has(c, s -> water(s))) && standing(level, m, AvatarHouse.Role.BREW) != null ? 1.3 : 0);
        want.put(Goal.EXPLORE, night && m.drive(AvatarMind.Drive.BOLD) < 60 || !explorer(j) ? 0 : 0.5);
        want.put(Goal.NETHER, AvatarPathConfig.nether() && done && !nether && b.pickGrade >= 2 && b.food >= 20 && c.getArmorValue() >= 10 && level.getServer().getLevel(Level.NETHER) != null
                && (m.portal != 0 || AvatarKit.count(c, Items.OBSIDIAN) >= 10 && (has(c, s -> s.is(Items.FLINT_AND_STEEL)) || AvatarKit.count(c, Items.FLINT) > 0 && b.iron > 0)) ? 1.2 : 0);
        want.put(Goal.VISIT, maker.level() == level && maker.distanceToSqr(c) < 300 * 300 && m.bond > -20 ? 0.3 + (100 - m.need(Need.COMPANY)) / 100 : 0);
        want.replaceAll((g, v) -> j.tired.getOrDefault(g, 0L) > level.getGameTime() ? 0 : v);
        if (away > 220) want.replaceAll((g, v) -> atHome(g) ? v * 0.6 : v);
        Goal g = m.choose(want, new java.util.Random(c.getRandom().nextLong()));
        if (g != null) j.start(g);
    }

    private static boolean atHome(Goal g) { return switch (g) { case STORE, ENCHANT, BREW, FARM, BUILD, NETHER -> true; default -> false; }; }

    static boolean has(CloneEntity c, java.util.function.Predicate<ItemStack> what) { return find(c, what) >= 0; }

    static int find(CloneEntity c, java.util.function.Predicate<ItemStack> what) {
        for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null && !c.inventory.getItem(n).isEmpty() && what.test(c.inventory.getItem(n))) return n;
        return -1;
    }

    private static void take(CloneEntity c, int slot, int n) {
        ItemStack s = c.inventory.getItem(slot);
        c.inventory.setItem(slot, s.copyWithCount(s.getCount() - n));
    }

    static boolean water(ItemStack s) { return s.is(Items.POTION) && s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER); }

    /** New land is the dearest thing a server makes: only a few avatars may be on a journey at once. */
    private static boolean explorer(Job me) {
        int n = 0;
        for (Job j : JOBS.values()) if (j != me && j.goal == Goal.EXPLORE) n++;
        return n < AvatarPathConfig.explorers();
    }

    // ------------------------------------------------------------------ walking
    static void walk(CloneEntity c, BlockPos to, float speed) {
        c.setWanderPos(c.blockPosition());
        c.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(to, speed, 0));
    }

    /** One step of the way. True when it stands within {@code reach} of the place. A long way goes in hops over loaded ground; one that is stuck jumps, then climbs past the obstacle. */
    static boolean go(CloneEntity c, ServerLevel level, Job j, BlockPos to, double reach) {
        double d = Math.sqrt(to.distToCenterSqr(c.position()));
        if (!to.equals(j.heading)) { j.heading = to; j.best = Double.MAX_VALUE; j.stuck = j.turns = 0; j.by = null; }
        if (d <= reach) { j.stuck = 0; return true; }
        BlockPos hop = AvatarBase.gate(c, level, j, to);
        if (hop != j.by && (hop == null || !hop.equals(j.by))) { j.by = hop; j.best = Double.MAX_VALUE; if (++j.turns > 12) j.stuck = 41; }      // a detour through a gate is progress too, but not for ever
        double left = hop == null ? d : Math.sqrt(hop.distToCenterSqr(c.position()));
        if (left < j.best - 0.5) { j.best = left; j.stuck = j.turns > 12 ? 41 : 0; } else j.stuck++;
        if (hop == null) hop = to;
        if (d > 24 && hop == to) {
            Vec3 dir = Vec3.atCenterOf(to).subtract(c.position()).multiply(1, 0, 1).normalize().scale(18);
            BlockPos over = AvatarHands.surface(level, Mth(c.getX() + dir.x), Mth(c.getZ() + dir.z));
            if (over != null && !level.dimensionType().hasCeiling()) hop = over;
            else hop = BlockPos.containing(c.position().add(dir));
        }
        if (j.stuck > 0 && j.stuck % 6 == 0) c.getJumpControl().jump();
        if (j.stuck > 14 && j.stuck % 8 == 0) climb(c, level, hop);
        walk(c, hop, 1);
        return false;
    }

    /** shortcut: where the path finder fails (a pit, a cliff, its own half-built wall) it gets itself up to 8 blocks further at once, out of the players' sight when it can; replace when the pathing can climb and bridge. */
    static void climb(CloneEntity c, ServerLevel level, BlockPos to) {
        Vec3 dir = Vec3.atCenterOf(to).subtract(c.position());
        double far = Math.min(8, dir.length());
        if (AvatarHands.watched(level, c, 24) && far > 4) far = 4;
        for (double f = far; f >= 0; f -= 1) {
            Vec3 p = c.position().add(dir.normalize().scale(f));
            for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3, 4, 5, 6}) {
                BlockPos b = BlockPos.containing(p).above(dy);
                if (!AvatarHands.stand(level, b) || b.equals(c.blockPosition())) continue;
                c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
                c.getNavigation().stop();
                return;
            }
        }
    }

    static boolean lost(Job j) { return j.stuck > 40; }

    /** Digs at one block, look by look. 1 = it is gone, 0 = still at it, -1 = it cannot or may not. */
    static int dig(CloneEntity c, ServerLevel level, Job j, BlockPos at, ServerPlayer maker) {
        BlockState s = level.getBlockState(at);
        if (s.isAir() || s.liquid()) return 1;
        int need = AvatarHands.looks(c, level, at, s);
        if (need < 0) return -1;
        AvatarHands.face(c, at);
        c.swing(InteractionHand.MAIN_HAND);
        if (++j.digging < need) {
            level.destroyBlockProgress(c.getId(), at, Math.min(9, j.digging * 10 / need));
            return 0;
        }
        if (AvatarHands.spent(level)) return 0;                              // somebody else used up this tick's budget: next look
        level.destroyBlockProgress(c.getId(), at, -1);
        j.digging = 0;
        return AvatarHands.dig(c, level, maker, at) ? 1 : -1;
    }

    static int mineAt(CloneEntity c, ServerLevel level, Job j, BlockPos at, ServerPlayer maker) {
        tool(c, level.getBlockState(at));
        return dig(c, level, j, at, maker);
    }

    /** A short way over ground that has a roof. */
    static void wander(CloneEntity c, ServerLevel level) {
        for (int k = 0; k < 12; k++) {
            BlockPos p = c.blockPosition().offset(c.getRandom().nextInt(33) - 16, c.getRandom().nextInt(9) - 4, c.getRandom().nextInt(33) - 16);
            if (AvatarHands.stand(level, p)) { walk(c, p, 1); return; }
        }
    }

    static boolean tool(CloneEntity c, BlockState s) {
        return AvatarHands.hold(c, t -> t.getItem() instanceof TieredItem ? t.getDestroySpeed(s) > 1 ? t.getDestroySpeed(s) + (t.isCorrectToolForDrops(s) ? 100 : 0) : 0 : 0);
    }

    // ------------------------------------------------------------------ doing
    /** For the self-tests: does one thing for so many looks inside one server tick, its body living along; what goes wrong is thrown. Returns how much of it came to something. */
    static int trial(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker, Goal g, int looks, java.util.function.BooleanSupplier over) {
        Job j = job(i);
        j.start(g);
        j.led = true;
        try {
        for (int n = 0; n < looks && c.isAlive() && !over.getAsBoolean(); n++) {
            AvatarHands.fresh();
            j.age++;
            boolean on = act(c, (ServerLevel) c.level(), i, i.mind, j, maker);
            if (j.goal == null) break;
            if (!on) j.start(g);
            for (int k = 0; k < 10 && c.isAlive(); k++) { c.tickCount++; c.tick(); if (c.fishing != null) c.fishing.tick(); }
        }
        } finally { j.led = false; }
        int came = j.count;
        j.goal = null;
        return came;
    }

    /** Admin only: two minutes of building at once (about 0.3 s of server time), so nobody has to wait for a house to look at. When it stands: the finishing touches and the fields. */
    static int hurry(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        AvatarMind m = i.mind;
        int was = m.built;
        boolean stood = m.hasHome() && was >= AvatarHouse.plan(m.homeStyle).size();
        trial(c, i, maker, Goal.BUILD, 240, () -> !stood && m.hasHome() && m.built >= AvatarHouse.plan(m.homeStyle).size());
        if (stood) trial(c, i, maker, Goal.FARM, 240, () -> false);
        return m.built - was;
    }

    /** Where it stands with its work and what it carries, for the self-tests. */
    static String stuck(CloneEntity c, AvatarRoster.Individual i) {
        Job j = job(i);
        StringBuilder s = new StringBuilder(j.doing + " wait " + j.wait + " stuck " + j.stuck + " digging " + j.digging + " at " + c.blockPosition().toShortString() + " heading " + j.heading + " bag ");
        for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null) s.append(c.inventory.getItem(n)).append(", ");
        return s.toString();
    }

    /** What a settler carries after a good week, for the admin command and the self-tests. */
    static void stock(CloneEntity c) {
        for (Object[] s : new Object[][]{{Items.OAK_LOG, 64}, {Items.OAK_LOG, 64}, {Items.OAK_LOG, 64}, {Items.COBBLESTONE, 64}, {Items.COBBLESTONE, 64}, {Items.GLASS, 32}, {Items.WHITE_WOOL, 8}, {Items.COAL, 32},
                {Items.IRON_INGOT, 24}, {Items.WHEAT_SEEDS, 16}, {Items.COOKED_BEEF, 32}, {Items.WATER_BUCKET, 1}, {Items.WATER_BUCKET, 1}, {Items.IRON_HOE, 1}, {Items.BEETROOT_SEEDS, 32}, {Items.HAY_BLOCK, 1}}) AvatarKit.store(c, new ItemStack((Item) s[0], (int) s[1]));
        AvatarPathService.syncGear(c);
    }

    private static boolean act(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        return switch (j.goal) {
            case EAT -> { j.doing = "eating"; j.count = 1; yield eat(c, i, m, c.getHealth() < c.getMaxHealth() * 0.6f) && m.need(Need.FOOD) < 85 && j.age < 8; }
            case SLEEP -> sleep(c, level, i, m, j);
            case WOOD -> wood(c, level, m, j, maker);
            case MINE -> mine(c, level, i, m, j, maker);
            case BUILD -> build(c, level, i, m, j, maker);
            case CRAFT -> craft(c, level, m, j);
            case HUNT -> hunt(c, level, i, m, j, maker);
            case FARM -> farm(c, level, m, j, maker);
            case FORAGE -> forage(c, level, m, j, maker);
            case FISH -> fish(c, level, m, j);
            case COOK -> cook(c, level, m, j);
            case ENCHANT -> enchant(c, level, i, m, j, maker);
            case BREW -> brew(c, level, i, m, j, maker);
            case STORE -> store(c, level, m, j, maker);
            case EXPLORE -> explore(c, level, m, j);
            case VISIT -> visit(c, level, i, m, j, maker);
            case NETHER -> AvatarNether.go(c, level, i, m, j, maker);
            case HERD -> AvatarBase.herd(c, level, m, j, maker);
        };
    }

    private static boolean sleep(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j) {
        j.doing = "sleeping";
        if (j.phase == 0) {
            BlockPos bed = standing(level, m, AvatarHouse.Role.BED);
            if (bed != null && bed.closerThan(c.blockPosition(), 200)) {
                j.doing = "going to bed";
                if (!go(c, level, j, bed, 2.5)) { if (!lost(j)) return true; bed = null; }
            } else bed = null;
            SubordinateHelper.setStay(c);
            c.getNavigation().stop();
            c.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            BlockState s = bed == null ? null : level.getBlockState(bed);
            if (s != null && s.getBlock() instanceof net.minecraft.world.level.block.BedBlock && !s.getValue(net.minecraft.world.level.block.BedBlock.OCCUPIED)) {
                Direction to = s.getValue(net.minecraft.world.level.block.BedBlock.FACING);
                c.startSleeping(s.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.FOOT ? bed.relative(to) : bed);
            }
            j.phase = 1;
            j.count = 1;
            return true;
        }
        m.run(Need.REST, c.isSleeping() ? 1.2f : 0.7f);
        if (j.age % 20 == 0) c.heal(c.getMaxHealth() * 0.02f);
        if (c.hurtTime > 0 || m.need(Need.REST) >= 98) {
            wake(c, i);
            AvatarPathService.applyOrder(c, i);
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ wood
    private static boolean tree(ServerLevel level, BlockPos at) {
        if (!level.getBlockState(at.below()).is(BlockTags.DIRT)) return false;
        for (int y = 2; y < 16; y++) {
            BlockState s = level.getBlockState(at.above(y));
            if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT)) return true;       // leaves that grew by themselves: nobody's house
            if (!s.is(BlockTags.LOGS) && !s.isAir() && !(s.getBlock() instanceof LeavesBlock)) return false;
        }
        return false;
    }

    private static boolean wood(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "felling trees";
        switch (j.phase) {
            case 0 -> {
                if (j.search == null) j.search = new Search(c.blockPosition(), 2, 1, s -> s.is(BlockTags.LOGS), AvatarLife::tree);
                if (!j.search.step(level)) return true;
                for (BlockPos p : j.search.found) if (!j.bad.contains(p.asLong()) && tree(level, p)) { j.at = p; break; }
                if (j.at == null) {
                    j.spot = stroll(c, level, j);
                    if (j.lack == null || j.spot == null) return false;
                    j.phase = 9;
                    return true;
                }
                j.phase = 1;
            }
            case 9 -> {                                                             // none here: it walks on in one direction, out through its gate, and looks again there
                j.doing = "looking for trees";
                if (go(c, level, j, j.spot, 4)) return false;
                if (lost(j)) { j.way = Double.NaN; return false; }
            }
            case 1 -> {
                if (!go(c, level, j, j.at, 3.2)) {
                    if (lost(j)) { j.bad.add(j.at.asLong()); return false; }
                    return true;
                }
                Set<BlockPos> seen = new HashSet<>();
                Deque<BlockPos> open = new ArrayDeque<>(List.of(j.at));
                Block kind = level.getBlockState(j.at).getBlock();
                while (!open.isEmpty() && seen.size() < 48) {
                    BlockPos p = open.poll();
                    if (!seen.add(p)) continue;
                    for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 1, 1)))
                        if (!seen.contains(q) && Math.abs(q.getX() - j.at.getX()) <= 4 && Math.abs(q.getZ() - j.at.getZ()) <= 4 && level.getBlockState(q).is(kind)) open.add(q.immutable());
                }
                seen.stream().filter(p -> level.getBlockState(p).is(kind)).sorted(java.util.Comparator.comparingInt(BlockPos::getY)).forEach(j.todo::add);
                j.spot = j.at;
                j.phase = 2;
            }
            default -> {
                if (j.todo.isEmpty()) {
                    replant(c, level, j.spot, maker);
                    j.count++;
                    m.xp += 0.2f;
                    return false;
                }
                BlockPos p = j.todo.peek();
                tool(c, level.getBlockState(p));
                int r = dig(c, level, j, p, maker);
                if (r != 0) j.todo.poll();
                if (r < 0 && ++j.wait > 2) { j.bad.add(j.at.asLong()); return false; }
            }
        }
        return true;
    }

    /** A sapling where the tree stood; the leaves over it give one now and then, as they would. */
    private static void replant(CloneEntity c, ServerLevel level, BlockPos at, ServerPlayer maker) {
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, 3, -1), at.offset(1, 9, 1))) {
            BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof LeavesBlock)) continue;
            for (int k = 0; k < 12; k++) for (ItemStack drop : Block.getDrops(s, level, p, null)) AvatarKit.store(c, drop);
            break;
        }
        int slot = find(c, s -> s.getItem() instanceof BlockItem b && b.getBlock() instanceof SaplingBlock);
        if (slot >= 0 && AvatarHands.place(c, level, maker, at, ((BlockItem) c.inventory.getItem(slot).getItem()).getBlock().defaultBlockState())) take(c, slot, 1);
    }

    /** Nothing here: a walk to somewhere else, so the next look sees other ground. */
    private static BlockPos stroll(CloneEntity c, ServerLevel level, Job j) {
        if (j.lack == null || Double.isNaN(j.way) || c.getRandom().nextInt(12) == 0) j.way = c.getRandom().nextDouble() * Math.PI * 2;      // one who needs something goes on in one direction
        double a = j.way;
        BlockPos to = AvatarHands.surface(level, Mth(c.getX() + Math.cos(a) * 20), Mth(c.getZ() + Math.sin(a) * 20));
        if (to != null && level.getFluidState(to.below()).isEmpty()) { walk(c, to, 1); return to; }
        j.way = Double.NaN;
        return null;
    }

    // ------------------------------------------------------------------ mining
    static boolean rock(BlockState s) {
        return s.is(BlockTags.STONE_ORE_REPLACEABLES) || s.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || s.is(BlockTags.BASE_STONE_NETHER) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Tags.Blocks.ORES)
                || s.is(Tags.Blocks.GRAVELS) || s.is(Tags.Blocks.SANDSTONE_BLOCKS) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.CALCITE) || s.is(Blocks.CLAY) || s.is(Blocks.SMOOTH_BASALT) || s.is(Blocks.DRIPSTONE_BLOCK)
                || s.is(Blocks.SNOW) || s.is(BlockTags.SNOW) || s.is(BlockTags.REPLACEABLE) || s.is(Blocks.COBWEB) || s.is(BlockTags.FLOWERS);
    }

    /** The cell of its mine after {@code k} steps: a stair down to its floor, then a straight gallery. */
    static BlockPos mine(AvatarMind m, int k) {
        BlockPos top = BlockPos.of(m.mine);
        int down = Math.max(0, top.getY() - m.mineFloor);
        return top.relative(Direction.from2DDataValue(m.mineTurn), k).below(Math.min(k, down));
    }

    private static boolean openMine(CloneEntity c, ServerLevel level, AvatarMind m, int floor) {
        BlockPos home = m.hasHome() ? BlockPos.of(m.home) : c.blockPosition();
        for (int tries = 0; tries < 12; tries++) {
            int turn = c.getRandom().nextInt(4);
            Direction d = Direction.from2DDataValue(turn);
            BlockPos at = home.relative(d, 14 + c.getRandom().nextInt(8)).relative(d.getClockWise(), c.getRandom().nextInt(17) - 8);
            at = AvatarHands.surface(level, at.getX(), at.getZ());
            if (at == null || !level.getFluidState(at.below()).isEmpty() || !rock(level.getBlockState(at.below())) || !AvatarHands.stand(level, at)) continue;
            m.mine = at.asLong();
            m.mineTurn = turn;
            m.mineFloor = Math.min(floor, at.getY() - 6);
            m.mineAt = 0;
            return true;
        }
        return false;
    }

    private static boolean mine(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "mining";
        if (j.phase == 0) {
            Bag b = new Bag(c, AvatarBook.of(level));
            int floor = b.pickGrade >= 2 ? Math.max(level.getMinBuildHeight() + 8, -53) : b.pickGrade >= 1 ? 16 : 40;
            BlockPos top = m.mineAt < 0 ? null : BlockPos.of(m.mine);
            if (top == null || !top.closerThan(c.blockPosition(), 160) || m.mineFloor > floor + 20 || m.mineAt > top.getY() - m.mineFloor + 140) if (!openMine(c, level, m, floor)) return false;
            j.phase = 1;
        }
        if (j.phase == 1) {                                                     // to the mouth, then down what is dug already
            j.doing = "walking to its mine";
            if (!go(c, level, j, BlockPos.of(m.mine), 2.5)) { if (lost(j)) m.mineAt = -1; return !lost(j); }
            j.phase = 2;
            j.wait = 0;
        }
        if (j.phase == 2) {
            j.wait = Math.min(m.mineAt, j.wait + 3);
            if (!go(c, level, j, mine(m, j.wait), 3)) {
                j.wait = Math.max(0, j.wait - 3);
                j.heading = mine(m, Math.min(m.mineAt, j.wait + 3));
                if (lost(j)) { m.mineAt = -1; return false; }
                return true;
            }
            if (j.wait >= m.mineAt) { j.phase = 3; j.count = 0; }
            return true;
        }
        if (j.phase == 4) {                                                     // back up
            j.doing = "coming up from its mine";
            if (!go(c, level, j, mine(m, Math.max(0, j.wait)), 3) && !lost(j)) return true;
            j.wait -= 4;
            j.stuck = 0;
            return j.wait > -4;
        }
        // the face of the mine
        if (!AvatarKit.hasRoom(c) || j.count > 70 || m.need(Need.FOOD) < 20 && j.count > 5 || m.need(Need.REST) < 8 || c.getHealth() < c.getMaxHealth() * 0.45f || !has(c, s -> s.getItem() instanceof PickaxeItem)
                && !(c.getMainHandItem().getItem() instanceof PickaxeItem)) {
            j.phase = 4;
            j.wait = m.mineAt;
            return true;
        }
        BlockPos cell = mine(m, m.mineAt + 1);
        if (!j.todo.isEmpty()) {
            BlockPos ore = j.todo.peek();
            if (!level.getBlockState(ore).is(Tags.Blocks.ORES) || ore.distToCenterSqr(c.getEyePosition()) > 30) { j.todo.poll(); j.digging = 0; return true; }
            BlockState was = level.getBlockState(ore);
            tool(c, was);
            int r = dig(c, level, j, ore, maker);
            if (r != 0) j.todo.poll();
            if (r > 0) {
                m.xp += was.is(Tags.Blocks.ORES_DIAMOND) || was.is(Tags.Blocks.ORES_EMERALD) ? 5 : was.is(Tags.Blocks.ORES_IRON) || was.is(Tags.Blocks.ORES_COPPER) ? 0.7f : 1.5f;
                if (was.is(Tags.Blocks.ORES_DIAMOND) && m.done.merge(Goal.MINE, 0, Integer::sum) >= 0 && level.getGameTime() > j.lineAt) {
                    j.lineAt = level.getGameTime() + 12_000;
                    say(maker, i, "diamond", "I found diamonds!");
                }
            }
            return true;
        }
        if (!go(c, level, j, mine(m, m.mineAt), 3)) { if (lost(j)) { m.mineAt = -1; return false; } return true; }
        boolean stair = mine(m, m.mineAt).getY() > cell.getY();
        for (BlockPos p : stair ? new BlockPos[]{cell.above(2), cell.above(), cell} : new BlockPos[]{cell.above(), cell}) {
            for (Direction d : Direction.values()) {                              // water and lava are walled off before they run in
                BlockPos q = p.relative(d);
                if (level.getFluidState(q).isEmpty() || !level.getBlockState(q).liquid()) continue;
                int slot = find(c, s -> s.is(ItemTags.STONE_CRAFTING_MATERIALS));
                if (slot < 0) { m.mineAt = -1; return false; }
                if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA) && AvatarNether.scoop(c, level, q, maker)) return true;
                if (AvatarHands.place(c, level, maker, q, block(c.inventory.getItem(slot)))) take(c, slot, 1);
                return true;
            }
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            if (!rock(s)) { m.mineAt = -1; j.phase = 4; j.wait = 0; return false; }              // somebody built here: it digs elsewhere
            tool(c, s);
            int r = dig(c, level, j, p, maker);
            if (r < 0) { m.mineAt = -1; return false; }
            return true;
        }
        if (level.getBlockState(cell.below()).getCollisionShape(level, cell.below()).isEmpty()) {     // a cave under its feet
            int slot = find(c, s -> s.is(ItemTags.STONE_CRAFTING_MATERIALS));
            if (slot < 0 || !AvatarHands.place(c, level, maker, cell.below(), block(c.inventory.getItem(slot)))) { if (++j.digging > 6) { m.mineAt = -1; return false; } return true; }
            take(c, slot, 1);
        }
        j.digging = 0;
        m.mineAt++;
        j.count++;
        if (m.mineAt % 9 == 0) {
            int slot = find(c, s -> s.is(Items.TORCH));
            BlockPos lit = mine(m, m.mineAt - 1);
            if (slot >= 0 && AvatarHands.place(c, level, maker, lit, Blocks.TORCH.defaultBlockState())) take(c, slot, 1);
        }
        if (m.mineAt % 2 == 0)
            for (BlockPos p : BlockPos.betweenClosed(cell.offset(-3, -2, -3), cell.offset(3, 4, 3))) if (level.getBlockState(p).is(Tags.Blocks.ORES) && j.todo.size() < 12) j.todo.add(p.immutable());
        return true;
    }

    static BlockState block(ItemStack s) { return s.getItem() instanceof BlockItem b ? b.getBlock().defaultBlockState() : Blocks.AIR.defaultBlockState(); }

    // ------------------------------------------------------------------ its base
    static BlockPos world(AvatarMind m, int x, int y, int z) {
        BlockPos o = BlockPos.of(m.home);
        return switch (m.homeTurn) {
            case 1 -> o.offset(-z, y, x);
            case 2 -> o.offset(-x, y, -z);
            case 3 -> o.offset(z, y, -x);
            default -> o.offset(x, y, z);
        };
    }

    static Direction turned(AvatarMind m, Direction d) {
        for (int k = 0; k < m.homeTurn && d.getAxis().isHorizontal(); k++) d = d.getClockWise();
        return d;
    }

    static BlockPos place(AvatarMind m, AvatarHouse.Role role) {
        for (AvatarHouse.Part p : AvatarHouse.plan(m.homeStyle)) if (p.role() == role) return world(m, p.x(), p.y(), p.z());
        return null;
    }

    /** Where its bed, table, furnace ... stands, or null when it has none, it is gone, or it is in another world or not loaded. */
    static BlockPos standing(ServerLevel level, AvatarMind m, AvatarHouse.Role role) {
        if (!m.hasHome() || !level.dimension().location().toString().equals(m.homeDim)) return null;
        BlockPos at = place(m, role);
        if (at == null || !level.isLoaded(at)) return null;
        return fits(role, level.getBlockState(at)) ? at : null;
    }

    static boolean fits(AvatarHouse.Role role, BlockState s) {
        return switch (role) {
            case BED -> s.is(BlockTags.BEDS);
            case TABLE -> s.is(Blocks.CRAFTING_TABLE);
            case FURNACE -> s.is(Blocks.FURNACE);
            case CHEST -> s.is(Blocks.CHEST);
            case BREW -> s.is(Blocks.BREWING_STAND);
            case ENCHANT -> s.is(Blocks.ENCHANTING_TABLE);
            default -> !s.isAir();
        };
    }

    static boolean ground(BlockState s) { return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Tags.Blocks.STONES) || s.is(Tags.Blocks.GRAVELS) || s.is(BlockTags.TERRACOTTA) || s.is(BlockTags.SNOW); }

    static boolean wild(BlockState s) {
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || ground(s) || s.is(BlockTags.SNOW) || s.is(BlockTags.LOGS) || s.is(Blocks.MOSS_CARPET);
    }

    /** Looks at one spot: nearly level, natural ground, nobody's building on it or beside it. */
    private static boolean settle(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, ServerPlayer maker) {
        int style = m.homeStyle >= 0 ? AvatarHouse.house(m.homeStyle) : m.taste(i.family, AvatarLooks.OUTFITS[Math.floorMod(i.style.outfit(), AvatarLooks.OUTFITS.length)]);
        if (AvatarPathConfig.homesteads() && job(i).age < 140) {                      // where it finds no room for a homestead it is content with a house
            int round = c.getRandom().nextInt(4);
            BlockPos there = AvatarBase.site(level, maker, c.getBlockX() + c.getRandom().nextInt(33) - 16, c.getBlockZ() + c.getRandom().nextInt(33) - 16, round, style + AvatarHouse.HOMESTEAD, 2);
            if (there == null || there.closerThan(level.getSharedSpawnPos(), 24)) return false;
            m.wished = false;
            AvatarBase.claim(c, level, m, there, round, style + AvatarHouse.HOMESTEAD);
            return true;
        }
        style = AvatarHouse.small(style);
        int turn = c.getRandom().nextInt(4), half = AvatarHouse.half(style) + 1, deep = AvatarHouse.depth(style) + 1;
        BlockPos at = AvatarHands.surface(level, c.getBlockX() + c.getRandom().nextInt(33) - 16, c.getBlockZ() + c.getRandom().nextInt(33) - 16);
        if (at == null) return false;
        AvatarMind t = new AvatarMind();
        t.home = at.asLong();
        t.homeTurn = turn;
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int x = -half; x <= half; x++) for (int z = -2; z <= deep; z++) {
            BlockPos p = world(t, x, 0, z), g = AvatarHands.surface(level, p.getX(), p.getZ());
            if (g == null || !level.getFluidState(g.below()).isEmpty()) return false;
            BlockState under = level.getBlockState(g.below());
            if (!ground(under) && !under.is(BlockTags.LOGS)) return false;
            if (under.is(BlockTags.LOGS)) { while (level.getBlockState(g.below()).is(BlockTags.LOGS)) g = g.below(); if (!ground(level.getBlockState(g.below()))) return false; }
            low = Math.min(low, g.getY());
            high = Math.max(high, g.getY());
            if (high - low > 3) return false;
        }
        BlockPos home = new BlockPos(at.getX(), high - 1, at.getZ());
        for (int x = -BED; x <= BED; x++) for (int z = -BED; z <= BED; z++) {      // and room for the garden, at the same height
            BlockPos p = world(t, AvatarHouse.half(style) + 5 + x, 0, 3 + z), g = AvatarHands.surface(level, p.getX(), p.getZ());
            if (g == null || g.getY() - 1 != home.getY() || !level.getBlockState(g.below()).is(BlockTags.DIRT)) return false;
        }
        if (!level.mayInteract(maker, home) || home.closerThan(level.getSharedSpawnPos(), 24)) return false;
        m.home = home.asLong();
        m.homeTurn = turn;
        m.homeStyle = style;
        m.homeDim = level.dimension().location().toString();
        m.built = 0;
        m.wall = m.frame = "";
        return true;
    }

    /** The wood the house is made of, chosen from what it carries when it begins, so the house is of one piece. */
    private static void choose(CloneEntity c, AvatarMind m) {
        List<String> kinds = new ArrayList<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (!s.is(ItemTags.LOGS) && !s.is(ItemTags.PLANKS)) continue;
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace(":stripped_", ":").replaceAll("_(log|wood|stem|hyphae|planks)$", "");
            if (AvatarBook.item(id + "_planks") != Items.AIR && AvatarBook.item(id + "_stairs") != Items.AIR && AvatarBook.item(id + "_slab") != Items.AIR && !kinds.contains(id)) kinds.add(id);
        }
        m.wall = kinds.isEmpty() ? "minecraft:oak" : kinds.getFirst();
        m.frame = kinds.size() > 1 ? kinds.get(1) : m.wall;
    }

    private static BlockState look(AvatarMind m, AvatarHouse.Part p) {
        boolean stone = m.homeStyle == AvatarHouse.KEEP;
        String wall = m.wall.isEmpty() ? "minecraft:oak" : m.wall, frame = m.frame.isEmpty() ? wall : m.frame;
        String id = switch (p.role()) {
            case FLOOR -> stone ? "minecraft:cobblestone" : wall + "_planks";
            case WALL -> stone ? "minecraft:cobblestone" : wall + "_planks";
            case ROOF -> "minecraft:cobblestone";
            case FRAME -> frame + (AvatarBook.item(frame + "_log") != Items.AIR ? "_log" : "_stem");
            case STAIR -> frame + "_stairs";
            case SLAB -> frame + "_slab";
            case FENCE -> frame + "_fence";
            case DOOR -> wall + "_door";
            case WINDOW -> "minecraft:glass";
            case TORCH -> "minecraft:wall_torch";
            case LANTERN -> "minecraft:lantern";
            case TABLE -> "minecraft:crafting_table";
            case FURNACE -> "minecraft:furnace";
            case CHEST -> "minecraft:chest";
            case BREW -> "minecraft:brewing_stand";
            case ENCHANT -> "minecraft:enchanting_table";
            case BED -> "minecraft:white_bed";
            default -> "minecraft:air";                                              // the homesteads' own: AvatarBase
        };
        BlockState s = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
        Direction f = turned(m, p.face());
        var way = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        return s.hasProperty(way) ? s.setValue(way, f) : s;
    }

    /** Has it what this part takes, making it when it can? The item to use, null = no, AIR = it costs wood or stone by count. */
    static Item material(CloneEntity c, AvatarBook book, BlockState s, boolean table, AvatarHouse.Role role) {
        Item it = role == AvatarHouse.Role.TORCH ? Items.TORCH : s.getBlock().asItem();
        if (role == AvatarHouse.Role.BED) {
            int slot = find(c, x -> x.is(ItemTags.BEDS));
            if (slot >= 0) return c.inventory.getItem(slot).getItem();
            for (int n = 0; n < c.inventory.getContainerSize(); n++) {
                ItemStack w = c.inventory.getItem(n);
                if (!w.is(ItemTags.WOOL) || AvatarKit.count(c, w.getItem()) < 3) continue;
                Item bed = AvatarBook.item(BuiltInRegistries.ITEM.getKey(w.getItem()).toString().replace("_wool", "_bed"));
                if (bed != Items.AIR && book.obtain(c, bed, 1, table, 2, new int[]{AvatarBook.TRIES})) return bed;
            }
            return null;
        }
        if (AvatarKit.count(c, it) > 0) return it;
        if (book.obtain(c, it, 1, table, 3, new int[]{AvatarBook.TRIES})) return it;
        // any other wood or stone it has does as well, so half a stack of birch never stops an oak house
        if (role == AvatarHouse.Role.FLOOR || role == AvatarHouse.Role.WALL || role == AvatarHouse.Role.ROOF || role == AvatarHouse.Role.FRAME) {
            boolean stone = it == Items.COBBLESTONE;
            int slot = find(c, x -> stone ? x.is(ItemTags.STONE_CRAFTING_MATERIALS) : x.is(ItemTags.PLANKS));
            if (slot < 0 && !stone) {
                slot = find(c, x -> x.is(ItemTags.LOGS));
                if (slot >= 0) {
                    Item log = c.inventory.getItem(slot).getItem();
                    for (var e : book.ways.entrySet()) if (new ItemStack(e.getKey()).is(ItemTags.PLANKS)) for (AvatarBook.Way w : e.getValue()) if (w.with().size() == 1 && w.with().getFirst().test(new ItemStack(log)) && AvatarBook.make(c, w)) return e.getKey();
                }
            }
            if (slot >= 0) return c.inventory.getItem(slot).getItem();
        }
        return null;
    }

    /** The first part of a finished house that is not there and could be put there now. */
    private static AvatarHouse.Part missing(CloneEntity c, ServerLevel level, AvatarMind m, Job j, AvatarBook book) {
        if (m.homeStyle >= AvatarHouse.HOMESTEAD) return AvatarBase.missing(c, level, m, j, book);
        BlockPos home = BlockPos.of(m.home);
        if (!level.isLoaded(home) || !home.closerThan(c.blockPosition(), 200)) return null;
        for (AvatarHouse.Part p : AvatarHouse.plan(m.homeStyle)) {
            if (!AvatarHouse.late(p.role()) && p.role() != AvatarHouse.Role.WINDOW) continue;
            BlockPos at = world(m, p.x(), p.y(), p.z());
            if (j.bad.contains(at.asLong()) || !level.getBlockState(at).canBeReplaced()) continue;
            if (material(c, book, look(m, p), standing(level, m, AvatarHouse.Role.TABLE) != null, p.role()) != null) return p;
        }
        return null;
    }

    private static boolean build(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        AvatarBook book = AvatarBook.of(level);
        if (!m.hasHome()) {
            j.doing = "looking for a place to live";
            if (settle(c, level, i, m, maker)) {
                if (m.homeStyle < AvatarHouse.HOMESTEAD) choose(c, m);
                say(maker, i, "settle", "This is a good place. I will build here.");
                j.count = 1;
            } else if (j.age % 12 == 0) stroll(c, level, j);
            return j.age < 200;
        }
        if (m.homeStyle >= AvatarHouse.HOMESTEAD) return AvatarBase.build(c, level, i, m, j, maker);
        if (!level.dimension().location().toString().equals(m.homeDim)) return false;
        List<AvatarHouse.Part> plan = AvatarHouse.plan(m.homeStyle);
        boolean fix = m.built >= plan.size();
        j.doing = fix ? "furnishing its " + AvatarHouse.NAMES[m.homeStyle] : "building its " + AvatarHouse.NAMES[m.homeStyle] + " (" + m.built * 100 / plan.size() + "%)";
        AvatarHouse.Part p = fix ? missing(c, level, m, j, book) : plan.get(m.built);
        if (p == null) return false;
        BlockPos at = world(m, p.x(), p.y(), p.z());
        BlockPos door = world(m, 0, 1, -3);
        BlockPos stand = p.role() == AvatarHouse.Role.FLOOR || fix ? at                 // walls and roof are built from inside: on top of its own wall it would only be in the way
                : world(m, Math.clamp(p.x(), 2 - AvatarHouse.half(m.homeStyle), AvatarHouse.half(m.homeStyle) - 2), 1, Math.clamp(p.z(), 2, AvatarHouse.depth(m.homeStyle) - 2));
        double flat = Math.hypot(at.getX() + 0.5 - c.getX(), at.getZ() + 0.5 - c.getZ());
        if (flat > 6.5 || Math.abs(at.getY() - c.getY()) > 12) {
            go(c, level, j, new BlockPos(stand.getX(), BlockPos.of(m.home).getY() + 1, stand.getZ()), 2);
            return !lost(j);
        }
        BlockState now = level.getBlockState(at), state = look(m, p);
        if (now.is(state.getBlock()) || fix && !now.canBeReplaced()) { if (!fix) m.built++; j.count++; return true; }
        if (!now.canBeReplaced()) {
            if (now.hasBlockEntity() || !wild(now)) { if (!fix) m.built++; else j.bad.add(at.asLong()); return true; }      // not its to clear: it builds round it
            tool(c, now);
            if (dig(c, level, j, at, maker) < 0) { if (++j.wait > 4) return false; }
            return true;
        }
        if (p.role() == AvatarHouse.Role.FLOOR) {
            BlockPos under = at.below();                                         // a footing where the ground falls away
            for (int k = 0; k < 3 && level.getBlockState(under).canBeReplaced(); k++) under = under.below();
            under = under.above();
            if (!under.equals(at) && !under.equals(at.above())) {
                int slot = find(c, s -> s.is(ItemTags.STONE_CRAFTING_MATERIALS) || s.is(Items.DIRT));
                if (slot >= 0) { if (AvatarHands.place(c, level, maker, under, block(c.inventory.getItem(slot)))) take(c, slot, 1); else if (++j.wait > 30) return false; return true; }
            }
        }
        Item with = material(c, book, state, true, p.role());
        if (with == null) {
            if (AvatarHouse.optional(p.role()) || AvatarHouse.late(p.role())) { if (!fix) m.built++; return true; }
            return false;                                                          // it needs more wood or stone first
        }
        if (with != state.getBlock().asItem() && with instanceof BlockItem other && p.role() != AvatarHouse.Role.TORCH) {
            BlockState s = other.getBlock().defaultBlockState();
            var way = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
            state = s.hasProperty(way) ? s.setValue(way, turned(m, p.face())) : s;
        }
        AvatarHands.face(c, at);
        boolean two = p.role() == AvatarHouse.Role.BED || p.role() == AvatarHouse.Role.DOOR;
        BlockPos second = p.role() == AvatarHouse.Role.BED ? at.relative(turned(m, p.face())) : at.above();
        if (two && !level.getBlockState(second).canBeReplaced()) { if (!fix) m.built++; else j.bad.add(at.asLong()); return true; }
        if (!AvatarHands.place(c, level, maker, at, state)) {
            if (AvatarHands.spent(level)) return true;
            if (c.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(at))) climb(c, level, door);      // it stood in its own way
            if (++j.wait > 6) { j.wait = 0; if (!fix) m.built++; else j.bad.add(at.asLong()); }
            return true;
        }
        if (two) level.getBlockState(at).getBlock().setPlacedBy(level, at, level.getBlockState(at), c, new ItemStack(with));
        AvatarKit.use(c, with, 1);
        j.wait = 0;
        j.count++;
        if (!fix && ++m.built >= plan.size()) {
            say(maker, i, "home", "My %s is finished. Come and see it some time: %s %s %s.", AvatarHouse.NAMES[m.homeStyle], at.getX(), at.getY(), at.getZ());
            com.newuniverse.nusmp.quests.NusmpEvents.fire(maker, "avatarpath.home");
            m.run(Need.FUN, 30);
        }
        return !fix || j.count < 8;
    }

    // ------------------------------------------------------------------ crafting
    private static final String[][] LIST = {                                                      // what every settler makes, in this order; the first that can be made counts
            {"minecraft:crafting_table"}, {"minecraft:diamond_pickaxe", "minecraft:iron_pickaxe", "minecraft:stone_pickaxe", "minecraft:wooden_pickaxe"},
            {"minecraft:diamond_axe", "minecraft:iron_axe", "minecraft:stone_axe", "minecraft:wooden_axe"}, {"minecraft:furnace"}, {"minecraft:torch"}, {"minecraft:chest"},
            {"minecraft:iron_hoe", "minecraft:stone_hoe", "minecraft:wooden_hoe"}, {"minecraft:bucket"}, {"minecraft:fishing_rod"}, {"minecraft:flint_and_steel"}, {"minecraft:glass_bottle"},
            {"minecraft:blaze_powder"}, {"minecraft:brewing_stand"}, {"minecraft:enchanting_table"}, {"farmersdelight:cooking_pot"}, {"minecraft:bowl"}, {"minecraft:bread"}, {"minecraft:arrow"}};

    private static boolean enough(CloneEntity c, ServerLevel level, AvatarMind m, Item it) {
        int n = AvatarKit.count(c, it);
        if (it == Items.TORCH) return n >= 16;
        if (it == Items.GLASS_BOTTLE || it == Items.BOWL) return n >= 3;
        if (it == Items.ARROW) return n >= 32 || !(c.getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem);
        if (it == Items.BREAD) return n >= 8;
        if (it == Items.CRAFTING_TABLE) return n > 0 || standing(level, m, AvatarHouse.Role.TABLE) != null;
        if (it == Items.FURNACE) return n > 0 || standing(level, m, AvatarHouse.Role.FURNACE) != null;
        if (it == Items.CHEST) return n > 1 || standing(level, m, AvatarHouse.Role.CHEST) != null;
        if (it == Items.BREWING_STAND) return n > 0 || standing(level, m, AvatarHouse.Role.BREW) != null;
        if (it == Items.ENCHANTING_TABLE) return n > 0 || standing(level, m, AvatarHouse.Role.ENCHANT) != null;
        if (it == Items.BUCKET) return n > 0 || AvatarKit.count(c, Items.WATER_BUCKET) > 0;
        if (it instanceof TieredItem t) return has(c, s -> s.getItem().getClass() == it.getClass() && ((TieredItem) s.getItem()).getTier().getAttackDamageBonus() >= t.getTier().getAttackDamageBonus());
        return n > 0;
    }

    private static boolean craft(CloneEntity c, ServerLevel level, AvatarMind m, Job j) {
        j.doing = "crafting";
        AvatarBook book = AvatarBook.of(level);
        BlockPos home = standing(level, m, AvatarHouse.Role.TABLE);
        boolean table = AvatarKit.count(c, Items.CRAFTING_TABLE) > 0;
        if (!table && home != null && home.closerThan(c.blockPosition(), 100)) {
            if (!go(c, level, j, home, 3)) return !lost(j);
            table = true;
        }
        if (j.phase < LIST.length) {
            for (String id : LIST[j.phase]) {
                Item it = AvatarBook.item(id);
                if (it == Items.AIR) continue;
                if (enough(c, level, m, it)) break;
                int n = it == Items.TORCH ? 16 : it == Items.CHEST ? 2 : it == Items.GLASS_BOTTLE || it == Items.BOWL ? 3 : it == Items.ARROW ? 32 : 1;
                if (book.obtain(c, it, Math.min(n, AvatarKit.count(c, it) + n), table, 3, new int[]{AvatarBook.TRIES})) {
                    c.swing(InteractionHand.MAIN_HAND);
                    j.count++;
                    break;
                }
            }
            j.phase++;
            return true;
        }
        // then through the book for better gear: 40 recipes a look
        for (int k = 0; k < 40; k++) {
            if (j.wait >= book.gear.size() || !table) { j.bookAt = level.getGameTime() + 2400; j.count = Math.max(1, j.count); return false; }
            AvatarBook.Way w = book.gear.get(j.wait++);
            if (!better(c, w.out()) || !AvatarBook.can(c, w)) continue;
            if (AvatarBook.make(c, w)) {
                AvatarHands.wear(c);
                AvatarHands.draw(c);
                c.swing(InteractionHand.MAIN_HAND);
                j.count++;
                m.xp += 1;
                return true;
            }
        }
        return true;
    }

    /** Would it use this rather than what it has? */
    private static boolean better(CloneEntity c, ItemStack out) {
        if (BuiltInRegistries.ITEM.getKey(out.getItem()).getPath().contains("elytra")) return false;
        EquipmentSlot slot = c.getEquipmentSlotForItem(out);
        if (slot.isArmor()) return AvatarHands.armour(out, slot) > AvatarHands.armour(c.getItemBySlot(slot), slot) + 0.4;
        if (out.getItem() instanceof PickaxeItem || out.getItem() instanceof net.minecraft.world.item.HoeItem || out.getItem() instanceof net.minecraft.world.item.ShovelItem) return false;      // the list sees to those
        double mine = 0;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            mine = Math.max(mine, AvatarHands.damage(s) * (AvatarKit.own(s) ? 1.4 : 1));
        }
        return AvatarHands.damage(out) > mine + 0.4;
    }

    // ------------------------------------------------------------------ hunting
    private static boolean hunt(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "hunting";
        if (j.phase == 1) {                                                          // the fight is over (a target ends this look earlier)
            if (j.at != null && !go(c, level, j, j.at, 2) && j.stuck < 10) return true;
            j.phase = 0;
            j.at = null;
            if (++j.count >= 4) { m.run(Need.FUN, 25); return false; }
        }
        boolean food = new Bag(c, AvatarBook.of(level)).food < 24;
        Mob best = null;
        double near = Double.MAX_VALUE;
        Map<net.minecraft.world.entity.EntityType<?>, Integer> herd = new HashMap<>();
        List<Mob> all = level.getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(28, 8, 28), e -> e.isAlive() && e != c && (e instanceof Enemy || e instanceof Animal));
        for (Mob e : all) if (e instanceof Animal) herd.merge(e.getType(), 1, Integer::sum);
        for (Mob e : all) {
            if (!AvatarCombat.mayHurt(c, e) || e.hasCustomName() || e.isLeashed() || e.isBaby() || e.isPersistenceRequired() && e instanceof Animal) continue;
            if (e instanceof net.minecraft.world.entity.OwnableEntity pet && pet.getOwnerUUID() != null) continue;
            if (e instanceof Animal && (herd.get(e.getType()) < 3 || !meat(e))) continue;                             // it leaves enough to breed
            if (e instanceof Enemy && (e instanceof net.minecraft.world.entity.monster.Creeper || !e.isAggressive() && m.drive(AvatarMind.Drive.BOLD) < 45 || e.getMaxHealth() > c.getMaxHealth() * 2)) continue;
            double d = e.distanceToSqr(c) * (food == e instanceof Animal ? 0.3 : 1);
            if (d < near && c.getSensing().hasLineOfSight(e)) { near = d; best = e; }
        }
        if (best == null) {
            if (++j.wait > 4) return false;
            if (j.wait % 2 == 1) stroll(c, level, j);
            return j.age < 60 || j.count > 0;
        }
        AvatarHands.draw(c);
        j.at = best.blockPosition();
        j.phase = 1;
        m.xp += best instanceof Enemy ? 2 : 0.5f;
        c.setTarget(best);
        return true;
    }

    static boolean meat(Mob e) {
        var t = e.getType();
        return t.is(Tags.EntityTypes.BOSSES) ? false : e instanceof net.minecraft.world.entity.animal.Cow || e instanceof net.minecraft.world.entity.animal.Pig || e instanceof net.minecraft.world.entity.animal.Sheep
                || e instanceof net.minecraft.world.entity.animal.Chicken || e instanceof net.minecraft.world.entity.animal.Rabbit;
    }

    // ------------------------------------------------------------------ growing and gathering
    private static final int BED = 2;                                                               // the garden: 5 x 5 round one block of water

    /** Its fields, cell by cell: water first, then hoe, sow and reap. Every row of a field gets another crop as long as it has seeds of several kinds. */
    private static boolean farm(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "tending its " + (m.homeStyle >= AvatarHouse.HOMESTEAD ? "fields" : "garden");
        List<AvatarHouse.Part> cells = AvatarHouse.fields(m.homeStyle);
        if (j.phase == 10_000) return fetch(c, level, j, maker);
        for (int k = 0; k < cells.size() && j.phase == 0; k++) {
            AvatarHouse.Part w = cells.get(k);
            BlockPos mid = world(m, w.x(), 0, w.z());
            if (w.role() != AvatarHouse.Role.WATER || level.isLoaded(mid) && level.getFluidState(mid).is(net.minecraft.tags.FluidTags.WATER) || j.bad.contains(mid.asLong())) continue;
            if (!go(c, level, j, mid.above(), 4)) return !lost(j);
            int slot = find(c, s -> s.is(Items.WATER_BUCKET));
            if (slot < 0) {
                if (AvatarKit.count(c, Items.BUCKET) == 0) { if (m.garden) break; return false; }
                j.phase = 10_000;
                j.spot = null;
                return fetch(c, level, j, maker);
            }
            BlockState s = level.getBlockState(mid);
            if (!s.isAir() && !s.canBeReplaced()) {
                if (!s.is(BlockTags.DIRT) && !s.is(Blocks.FARMLAND)) { j.bad.add(mid.asLong()); return true; }
                return dig(c, level, j, mid, maker) >= 0;
            }
            if (level.getBlockState(mid.below()).canBeReplaced() || !AvatarHands.place(c, level, maker, mid, Blocks.WATER.defaultBlockState())) { if (++j.wait > 6) { j.wait = 0; j.bad.add(mid.asLong()); } return true; }
            take(c, slot, 1);
            AvatarKit.store(c, new ItemStack(Items.BUCKET));
            m.garden = true;
            return true;
        }
        if (j.phase == 0) { m.garden = true; j.phase = 1; }
        List<Item> kinds = new ArrayList<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null && seed(c.inventory.getItem(n)) && !kinds.contains(c.inventory.getItem(n).getItem())) kinds.add(c.inventory.getItem(n).getItem());
        kinds.sort(java.util.Comparator.comparing(it -> BuiltInRegistries.ITEM.getKey(it).toString()));
        for (int looked = 0; looked < 6; looked++) {
            if (j.phase > cells.size()) { m.run(Need.FUN, 8); return false; }
            AvatarHouse.Part cell = cells.get(j.phase - 1);
            BlockPos at = world(m, cell.x(), 0, cell.z()), top = at.above();
            j.phase++;
            if (cell.role() == AvatarHouse.Role.WATER || !level.isLoaded(at)) continue;
            BlockState soil = level.getBlockState(at), crop = level.getBlockState(top);
            boolean dirt = soil.is(Blocks.DIRT) || soil.is(Blocks.GRASS_BLOCK), sow = soil.is(Blocks.FARMLAND) && crop.isAir() && !kinds.isEmpty();
            if (!ripe(crop) && !dirt && !sow) continue;
            if (Math.hypot(at.getX() + 0.5 - c.getX(), at.getZ() + 0.5 - c.getZ()) > 6 && !go(c, level, j, top, 4)) { if (!lost(j)) j.phase--; else j.stuck = 0; return true; }
            if (ripe(crop)) { if (AvatarJobs.harvest(c, level, top, crop, maker)) { j.count++; m.xp += 0.2f; c.swing(InteractionHand.MAIN_HAND); } return true; }
            if (dirt) {
                if (!crop.isAir()) { if (wild(crop) && !crop.is(BlockTags.LOGS)) { j.phase--; if (dig(c, level, j, top, maker) < 0) { j.digging = 0; j.phase++; } return true; } continue; }
                if (!AvatarHands.hold(c, s -> s.is(ItemTags.HOES) ? 1 : 0)) continue;
                if (AvatarHands.spent(level)) { j.phase--; return true; }
                if (!AvatarHands.turn(c, level, maker, at, Blocks.FARMLAND.defaultBlockState(), net.minecraft.sounds.SoundEvents.HOE_TILL)) continue;
                c.getMainHandItem().hurtAndBreak(1, c, EquipmentSlot.MAINHAND);
                AvatarPathService.syncGear(c);
                j.phase--;                                                         // and sown at the next look
                j.count++;
                return true;
            }
            Item want = kinds.get(Math.floorMod(cell.z(), kinds.size()));
            int slot = find(c, s -> s.is(want));
            if (AvatarHands.spent(level)) { j.phase--; return true; }
            if (slot >= 0 && AvatarHands.place(c, level, maker, top, block(c.inventory.getItem(slot)))) { take(c, slot, 1); j.count++; return true; }
        }
        return true;
    }

    /** Fills its bucket at the nearest water. */
    private static boolean fetch(CloneEntity c, ServerLevel level, Job j, ServerPlayer maker) {
        j.doing = "fetching water";
        int slot = find(c, s -> s.is(Items.BUCKET));
        if (slot < 0) return false;
        if (j.spot == null) {
            if (j.search == null) j.search = new Search(c.blockPosition(), 1, 1, s -> s.is(Blocks.WATER) && s.getFluidState().isSource());
            if (!j.search.step(level)) return true;
            if (j.search.found.isEmpty()) return false;
            j.spot = j.search.found.getFirst();
        }
        if (!go(c, level, j, j.spot, 4)) return !lost(j);
        take(c, slot, 1);
        AvatarKit.store(c, new ItemStack(Items.WATER_BUCKET));
        c.playSound(net.minecraft.sounds.SoundEvents.BUCKET_FILL, 1, 1);
        j.phase = 0;
        j.count++;
        return true;
    }

    static boolean ripe(BlockState s) {
        if (s.getBlock() instanceof CropBlock crop) return crop.isMaxAge(s);
        return s.getBlock() instanceof net.minecraft.world.level.block.NetherWartBlock && s.getValue(net.minecraft.world.level.block.NetherWartBlock.AGE) == net.minecraft.world.level.block.NetherWartBlock.MAX_AGE;
    }

    /** Berries, melons, mushrooms, wild plants of any mod, seeds out of the grass, sand for glass. */
    private static boolean wildFood(BlockState s) {
        if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.MELON) || s.is(Blocks.PUMPKIN) || s.is(Blocks.BROWN_MUSHROOM) || s.is(Blocks.RED_MUSHROOM)) return true;
        if (s.getBlock() instanceof SweetBerryBushBlock) return s.getValue(SweetBerryBushBlock.AGE) == 3;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        return id.getNamespace().equals("farmersdelight") && id.getPath().startsWith("wild_") || id.getNamespace().equals("tensura") && id.getPath().startsWith("hipokute");
    }

    private static boolean forage(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "gathering plants";
        if (j.search == null) j.search = new Search(c.blockPosition(), 1, 1, s -> wildFood(s) || s.is(Blocks.SAND) && AvatarKit.count(c, Items.SAND) < 12);
        if (j.todo.isEmpty() && j.phase == 0) {
            if (!j.search.step(level)) return true;
            int sand = 0, grass = 0;
            for (BlockPos p : j.search.found) {
                BlockState s = level.getBlockState(p);
                if (j.bad.contains(p.asLong()) || s.is(Blocks.SAND) && (!level.getBlockState(p.above()).isAir() || sand++ > 4) || s.is(Blocks.SHORT_GRASS) && grass++ > 12) continue;
                if (j.todo.size() < 18) j.todo.add(p);
            }
            j.phase = 1;
            if (j.todo.isEmpty()) stroll(c, level, j);
        }
        if (j.todo.isEmpty()) return false;
        BlockPos p = j.todo.peek();
        BlockState s = level.getBlockState(p);
        if (!wildFood(s) && !s.is(Blocks.SAND)) { j.todo.poll(); return true; }
        if (!go(c, level, j, p, 3)) { if (j.stuck > 20) { j.bad.add(p.asLong()); j.todo.poll(); } return true; }
        if (s.getBlock() instanceof SweetBerryBushBlock) {                         // picked, not torn out
            j.todo.poll();
            if (!AvatarHands.mayTouch(level, maker, p)) return true;
            level.setBlockAndUpdate(p, s.setValue(SweetBerryBushBlock.AGE, 1));
            AvatarKit.store(c, new ItemStack(Items.SWEET_BERRIES, 2 + c.getRandom().nextInt(2)));
            c.swing(InteractionHand.MAIN_HAND);
            j.count++;
            return true;
        }
        int r = dig(c, level, j, p, maker);
        if (r != 0) { j.todo.poll(); if (r > 0) j.count++; }
        return true;
    }

    // ------------------------------------------------------------------ fishing
    private static boolean fish(CloneEntity c, ServerLevel level, AvatarMind m, Job j) {
        j.doing = "fishing";
        if (j.phase == 0) {
            if (j.search == null) j.search = new Search(c.blockPosition(), 1, 1, s -> s.is(Blocks.WATER) && s.getFluidState().isSource());
            if (!j.search.step(level)) return true;
            for (BlockPos p : j.search.found) {
                if (!level.getBlockState(p.above()).isAir() || !level.getBlockState(p.below()).is(Blocks.WATER) || j.bad.contains(p.asLong())) continue;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos bank = p.relative(d, j.dry ? 1 : 2);
                    for (int dy = 0; dy <= 1 && j.at == null; dy++) if (AvatarHands.stand(level, bank.above(dy))) { j.at = p; j.spot = bank.above(dy); }
                }
                if (j.at != null) break;
            }
            if (j.at == null) { stroll(c, level, j); return false; }
            j.phase = 1;
        }
        if (j.phase == 1) {
            if (!go(c, level, j, j.spot, 1)) { if (lost(j)) j.bad.add(j.at.asLong()); return !lost(j); }
            j.phase = 2;
        }
        if (!AvatarHands.hold(c, s -> s.getItem() instanceof FishingRodItem ? 1 : 0)) return false;
        AvatarHands.face(c, j.at);
        walk(c, c.blockPosition(), 1);
        ItemStack rod = c.getMainHandItem();
        if (c.fishing == null) {
            if (j.count >= 6 || m.need(Need.REST) < 10) { m.run(Need.FUN, 30); return false; }
            c.swing(InteractionHand.MAIN_HAND, true);
            c.fishing = new NonPlayerFishingHook(c, level, j.at, EnchantmentHelper.getFishingLuckBonus(level, rod, c), (int) (EnchantmentHelper.getFishingTimeReduction(level, rod, c) * 20));
            level.addFreshEntity(c.fishing);
            level.playSound(null, c.blockPosition(), net.minecraft.sounds.SoundEvents.FISHING_BOBBER_THROW, net.minecraft.sounds.SoundSource.NEUTRAL, 0.5f, 0.5f);
            j.wait = 0;
            return true;
        }
        boolean bite = c.fishing.isBiting() || c.fishing.getNibble() > 0;
        if (!bite && j.wait == 6 && c.fishing.isAlive() && level.getFluidState(c.fishing.blockPosition()).isEmpty() && level.getFluidState(c.fishing.blockPosition().below()).isEmpty()) {      // it fell short, on the bank: closer
            c.fishing.discard();
            c.fishing = null;
            if (j.dry) j.bad.add(j.at.asLong());
            j.dry = true;
            j.at = null;
            j.search = null;
            j.phase = 0;
            return true;
        }
        if (!bite && c.fishing.isAlive() && ++j.wait < 90) return true;
        c.swing(InteractionHand.MAIN_HAND, true);
        int wear = c.fishing.isAlive() ? c.fishing.retrieve(rod) : 0;
        if (wear > 0) rod.hurtAndBreak(wear, c, EquipmentSlot.MAINHAND);
        AvatarPathService.syncGear(c);
        c.fishing = null;
        j.count++;
        if (bite) {
            m.xp += 1;
            m.run(Need.FUN, 6);
            Item other = tide(c, level, j.at);
            if (other != null && c.getRandom().nextFloat() < 0.6f) AvatarKit.store(c, new ItemStack(other));
        }
        return true;
    }

    /** A fish of the Tide mod that lives in this water, or null when Tide is not there. */
    private static Item tide(CloneEntity c, ServerLevel level, BlockPos at) {
        if (!net.neoforged.fml.ModList.get().isLoaded("tide")) return null;
        var biome = level.getBiome(at);
        String water = at.getY() < 30 ? "underground" : biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN) || biome.is(net.minecraft.tags.BiomeTags.IS_BEACH) ? "saltwater" : "freshwater";
        List<ResourceLocation> all = new ArrayList<>(level.getServer().getResourceManager().listResources("fishing/fish/" + water, r -> r.getNamespace().equals("tide") && r.getPath().endsWith(".json")).keySet());
        if (all.isEmpty()) return null;
        String path = all.get(c.getRandom().nextInt(all.size())).getPath();
        Item it = AvatarBook.item("tide:" + path.substring(path.lastIndexOf('/') + 1, path.length() - 5));
        return it == Items.AIR ? null : it;
    }

    // ------------------------------------------------------------------ fire and pot
    /** Its furnace, or any fire within 12 blocks, or its own spot when it carries a furnace; null = nothing to cook on. */
    private static BlockPos fire(ServerLevel level, AvatarMind m, CloneEntity c) {
        BlockPos own = standing(level, m, AvatarHouse.Role.FURNACE);
        if (own != null && own.closerThan(c.blockPosition(), 200)) return own;
        return AvatarKit.count(c, Items.FURNACE) > 0 || AvatarKit.count(c, Items.CAMPFIRE) > 0 ? c.blockPosition() : null;
    }

    /** Heat for so many things out of what burns in its bag, dearest coal last. */
    private static boolean burn(CloneEntity c, int things) {
        int slot = find(c, s -> s.is(ItemTags.COALS));
        if (slot < 0) slot = find(c, s -> s.getBurnTime(RecipeType.SMELTING) > 0 && (s.is(ItemTags.PLANKS) || s.is(ItemTags.SAPLINGS) || s.is(Items.STICK)));
        if (slot < 0) slot = find(c, s -> s.is(ItemTags.LOGS));
        if (slot < 0) return false;
        int each = Math.max(1, c.inventory.getItem(slot).getBurnTime(RecipeType.SMELTING)), need = Math.max(1, (things * 200 + each - 1) / each);
        take(c, slot, Math.min(need, c.inventory.getItem(slot).getCount()));
        return true;
    }

    private static boolean cook(CloneEntity c, ServerLevel level, AvatarMind m, Job j) {
        j.doing = "cooking";
        BlockPos fire = fire(level, m, c);
        if (fire == null) return false;
        if (!go(c, level, j, fire, 3)) return !lost(j);
        AvatarHands.face(c, fire);
        AvatarBook book = AvatarBook.of(level);
        if (j.phase == 0) {                                                         // first what only needs heat
            int slot = find(c, s -> raw(book, s) || (s.is(Tags.Items.RAW_MATERIALS) || s.is(Tags.Items.ORES) || s.is(Items.SAND)) && !book.fired(s).isEmpty()
                    || s.is(ItemTags.LOGS) && AvatarKit.count(c, Items.COAL) + AvatarKit.count(c, Items.CHARCOAL) + AvatarKit.count(c, Items.TORCH) < 4 && s.getCount() > 8 && !book.fired(s).isEmpty());
            if (slot < 0) { j.phase = 1; j.wait = 0; return true; }
            j.doing = c.inventory.getItem(slot).has(DataComponents.FOOD) ? "cooking" : "smelting";
            if (++j.wait < 6) { if (j.wait % 2 == 0) com.newuniverse.nusmp.particle.fx.Fx.spray(level, com.newuniverse.nusmp.particle.fx.FxThemes.WORLD, com.newuniverse.nusmp.particle.fx.FxOld.SMOKE, fire.getX() + 0.5, fire.getY() + 1, fire.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0); return true; }
            j.wait = 0;
            ItemStack s = c.inventory.getItem(slot), out = book.fired(s);
            int n = Math.min(8, s.is(ItemTags.LOGS) ? 4 : s.getCount());
            if (!burn(c, n)) { j.phase = 1; return true; }
            take(c, slot, n);
            ItemStack made = out.copyWithCount(Math.min(out.getMaxStackSize(), out.getCount() * n));
            if (!AvatarKit.store(c, made)) c.spawnAtLocation(made);
            m.xp += 0.15f * n;
            j.count++;
            return true;
        }
        // then a dish: 40 recipes a look, the most filling one it can make
        boolean pot = AvatarKit.count(c, AvatarBook.item(AvatarBook.POT.toString())) > 0, table = AvatarKit.count(c, Items.CRAFTING_TABLE) > 0 || standing(level, m, AvatarHouse.Role.TABLE) != null;
        for (int k = 0; k < 40; k++) {
            if (j.wait >= book.meals.size()) { m.run(Need.FUN, 5); return false; }
            AvatarBook.Way w = book.meals.get(j.wait++);
            if (w.bench() == AvatarBook.Bench.POT && !pot || w.bench() == AvatarBook.Bench.TABLE && !table || worth(w.out(), false, true) < 4 || !better(w) || !AvatarBook.can(c, w)) continue;
            AvatarBook.make(c, w);
            c.swing(InteractionHand.MAIN_HAND);
            m.xp += 0.5f;
            if (++j.count > 6) { m.run(Need.FUN, 10); return false; }
            return true;
        }
        return true;
    }

    /** Is the dish worth more than what goes into it? */
    private static boolean better(AvatarBook.Way w) {
        double in = 0;
        for (var i : w.with()) {
            ItemStack[] kinds = i.getItems();
            if (kinds.length == 0) return false;
            if (kinds[0].is(Tags.Items.GEMS) || kinds[0].is(Tags.Items.INGOTS) || kinds[0].is(Tags.Items.NUGGETS) || kinds[0].is(Tags.Items.STORAGE_BLOCKS)) return false;
            FoodProperties f = kinds[0].get(DataComponents.FOOD);
            if (f != null) in += f.nutrition();
        }
        FoodProperties f = w.out().get(DataComponents.FOOD);
        return f != null && f.nutrition() * w.out().getCount() >= in;
    }

    // ------------------------------------------------------------------ craft of the wise
    private static boolean enchant(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "enchanting";
        BlockPos at = standing(level, m, AvatarHouse.Role.ENCHANT);
        if (at == null) return false;
        if (!go(c, level, j, at, 3)) return !lost(j);
        AvatarHands.face(c, at);
        if (++j.wait < 8) return true;
        int cost = Math.min(30, m.level()), lapis = cost >= 20 ? 3 : cost >= 10 ? 2 : 1;
        if (cost < 3 || AvatarKit.count(c, Items.LAPIS_LAZULI) < lapis) return false;
        AvatarPathService.syncGear(c);
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (!s.isEnchantable() || s.is(Items.BOOK) || s.getCount() != 1) continue;
            ItemStack out = EnchantmentHelper.enchantItem(c.getRandom(), s.copy(), cost, level.registryAccess(),
                    level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE));
            if (!out.isEnchanted()) continue;
            c.inventory.setItem(n, out);
            AvatarKit.use(c, Items.LAPIS_LAZULI, lapis);
            m.xp = Math.max(0, m.xp - 6 * (float) Math.pow(m.level(), 2) * 0.35f);
            level.playSound(null, at, net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
            say(maker, i, "enchanted", "I enchanted my %s.", out.getHoverName().getString());
            m.run(Need.FUN, 25);
            j.count++;
            return false;
        }
        return false;
    }

    private static boolean brew(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "brewing";
        BlockPos at = standing(level, m, AvatarHouse.Role.BREW);
        if (at == null) return false;
        if (!go(c, level, j, at, 3)) return !lost(j);
        AvatarHands.face(c, at);
        if (++j.wait % 8 != 0) return true;
        AvatarBook book = AvatarBook.of(level);
        int empty = find(c, s -> s.is(Items.GLASS_BOTTLE));
        if (empty >= 0 && j.phase == 0) {                                          // water: from its garden, its bucket or a pond nearby
            j.phase = 1;
            boolean wet = has(c, s -> s.is(Items.WATER_BUCKET)) || m.garden;
            if (wet) for (int n = Math.min(3, c.inventory.getItem(empty).getCount()); n > 0; n--) { take(c, empty, 1); AvatarKit.store(c, PotionContents.createItemStack(Items.POTION, Potions.WATER)); }
            return true;
        }
        for (AvatarBook.Way w : book.potions) if (AvatarBook.can(c, w) && !harmful(w.out())) {        // Tensura's refining: magic herbs into potions
            AvatarBook.make(c, w);
            m.xp += 1;
            m.run(Need.FUN, 10);
            return ++j.count < 4;
        }
        var brewing = level.potionBrewing();
        if (AvatarKit.count(c, Items.BLAZE_POWDER) == 0) return false;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack flask = c.inventory.getItem(n);
            if (c.getSlotFromId(n) != null || !flask.is(Items.POTION) || AvatarKit.own(flask)) continue;
            for (int k = 0; k < c.inventory.getContainerSize(); k++) {
                ItemStack with = c.inventory.getItem(k);
                if (k == n || with.isEmpty() || c.getSlotFromId(k) != null || !brewing.hasMix(flask, with)) continue;
                ItemStack out = brewing.mix(with, flask.copyWithCount(1));
                if (out.isEmpty() || harmful(out) || flask.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER) && !with.is(Items.NETHER_WART)) continue;
                int done = 0;
                for (int q = 0; q < c.inventory.getContainerSize() && done < 3; q++) {              // up to three flasks of a kind, as on a stand
                    ItemStack f = c.inventory.getItem(q);
                    if (q == n || c.getSlotFromId(q) != null || !ItemStack.isSameItemSameComponents(f, flask)) continue;
                    c.inventory.setItem(q, out.copy());
                    done++;
                }
                if (done < 3) c.inventory.setItem(n, out.copy());
                take(c, k, 1);
                if (c.getRandom().nextInt(6) == 0) AvatarKit.use(c, Items.BLAZE_POWDER, 1);
                level.playSound(null, at, net.minecraft.sounds.SoundEvents.BREWING_STAND_BREW, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
                m.xp += 1.5f;
                m.run(Need.FUN, 12);
                return ++j.count < 6;
            }
        }
        return false;
    }

    private static boolean harmful(ItemStack s) {
        for (MobEffectInstance e : s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return true;
        return false;
    }

    // ------------------------------------------------------------------ the chest
    private static boolean store(CloneEntity c, ServerLevel level, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "putting things away";
        BlockPos at = standing(level, m, AvatarHouse.Role.CHEST);
        if (at == null) return false;
        if (!go(c, level, j, at, 3)) return !lost(j);
        BlockState s = level.getBlockState(at);
        Container chest = s.getBlock() instanceof net.minecraft.world.level.block.ChestBlock b ? net.minecraft.world.level.block.ChestBlock.getContainer(b, s, level, at, true) : null;
        if (chest == null) return false;
        boolean full = false;
        Map<Item, Integer> kept = new HashMap<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack x = c.inventory.getItem(n);
            if (x.isEmpty() || c.getSlotFromId(n) != null || AvatarKit.own(x)) continue;
            int limit = !keep(x) ? 0 : x.isDamageableItem() ? 2 : x.is(ItemTags.STONE_CRAFTING_MATERIALS) || x.is(ItemTags.LOGS) || x.is(ItemTags.PLANKS) ? 128 : 64;
            int had = kept.merge(x.getItem(), x.getCount(), Integer::sum);
            if (had <= limit) continue;
            ItemStack give = x.copyWithCount(Math.min(x.getCount(), had - limit)), rest = give.copy();
            for (int k = 0; k < chest.getContainerSize() && !rest.isEmpty(); k++) {
                ItemStack there = chest.getItem(k);
                if (there.isEmpty()) { chest.setItem(k, rest.copy()); rest.setCount(0); }
                else if (ItemStack.isSameItemSameComponents(there, rest)) {
                    int add = Math.min(rest.getCount(), there.getMaxStackSize() - there.getCount());
                    if (add > 0) { there.grow(add); rest.shrink(add); }
                }
            }
            take(c, n, give.getCount() - rest.getCount());
            if (!rest.isEmpty()) {
                full = true;
                if (rest.is(ItemTags.STONE_CRAFTING_MATERIALS) || rest.is(ItemTags.DIRT) || rest.is(Tags.Items.GRAVELS) || rest.is(Tags.Items.STONES)) take(c, n, rest.getCount());     // plain rubble is thrown away, not dropped
            }
            j.count++;
        }
        chest.setChanged();
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.CHEST_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.5f, 1);
        if (full) j.tired.put(Goal.STORE, level.getGameTime() + 6000);
        return false;
    }

    // ------------------------------------------------------------------ out into the world
    private static boolean explore(CloneEntity c, ServerLevel level, AvatarMind m, Job j) {
        j.doing = "exploring";
        if (j.at == null) {
            BlockPos from = m.hasHome() && level.dimension().location().toString().equals(m.homeDim) ? BlockPos.of(m.home) : c.blockPosition();
            double a = c.getRandom().nextDouble() * Math.PI * 2, far = 80 + c.getRandom().nextInt(60 + m.drive(AvatarMind.Drive.CURIOUS) * 2);
            BlockPos to = BlockPos.containing(c.getX() + Math.cos(a) * far, c.getY(), c.getZ() + Math.sin(a) * far);
            if (!to.closerThan(from, AvatarPathConfig.roam())) to = from;
            j.at = level.getWorldBorder().clampToBounds(to);
        }
        BlockPos flat = new BlockPos(j.at.getX(), c.getBlockY(), j.at.getZ());
        double d = Math.hypot(flat.getX() - c.getX(), flat.getZ() - c.getZ());
        if (d < 8) {
            m.run(Need.FUN, 45);
            m.xp += 2;
            j.count = 1;
            return false;
        }
        if (j.stuck > 24) { m.run(Need.FUN, 15); return false; }
        if (j.heading != null) j.heading = flat;                                   // the height follows the ground, the way stays the same
        go(c, level, j, flat, 6);
        m.run(Need.FUN, 0.2f);
        return true;
    }

    private static boolean visit(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, Job j, ServerPlayer maker) {
        j.doing = "visiting you";
        if (maker.level() != level) return false;
        if (c.distanceToSqr(maker) > 16) {
            if (j.stuck > 40 || j.age > 500) return false;
            BlockPos at = maker.blockPosition();
            if (j.heading != null && j.heading.closerThan(at, 12)) at = j.heading;
            go(c, level, j, at, 3);
            return true;
        }
        c.getLookControl().setLookAt(maker, 60, 60);
        m.run(Need.COMPANY, 100);
        j.count = 1;
        String built = m.done.isEmpty() ? "" : m.done.entrySet().stream().max(Map.Entry.comparingByValue()).map(e -> e.getKey().name().toLowerCase(java.util.Locale.ROOT)).orElse("");
        say(maker, i, "visit", m.bond > 60 ? "I wanted to see you." : m.bond < 0 ? "I am only passing by." : built.isEmpty() ? "Just looking in on you." : "All is well. Mostly %s, these days.", built);
        return false;
    }

    /** One line for the admins: what drives it, how it feels and what it is at. */
    static String describe(AvatarRoster.Individual i) {
        AvatarMind m = i.mind;
        Job j = JOBS.get(i.id);
        StringBuilder s = new StringBuilder(i.name + ": " + m.first.displayName + " and " + m.second.displayName + "; ");
        for (AvatarMind.Drive d : AvatarMind.Drive.values()) s.append(d.name().toLowerCase(java.util.Locale.ROOT)).append(' ').append(m.drive(d)).append(", ");
        for (Need n : Need.values()) s.append(n.name().toLowerCase(java.util.Locale.ROOT)).append(' ').append((int) m.need(n)).append(", ");
        s.append("bond ").append((int) m.bond).append(" (").append(m.feeling()).append("), grudge ").append(m.grudge).append(", alone ").append(m.neglect / 60).append(" min, level ").append(m.level());
        s.append(m.hasHome() ? ", " + AvatarHouse.NAMES[m.homeStyle] + " at " + BlockPos.of(m.home).toShortString() + " " + m.built + "/" + AvatarHouse.plan(m.homeStyle).size() : ", no home");
        if (j != null && j.goal != null) s.append(", now ").append(j.goal).append(' ').append(j.phase).append(" (").append(j.doing).append(')');
        return s.append(", done ").append(m.done).toString();
    }
}

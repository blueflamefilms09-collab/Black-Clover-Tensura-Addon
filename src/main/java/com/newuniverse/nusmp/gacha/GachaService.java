package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (6.11.0): the server half of the Unlimited Gacha. Every rule is decided here: the sender must hold the skill, asks are rate limited, a roll is paid in mana first, then drawn with the server RNG, and only the result is
 * sent. Cost: a roll is a handful of arithmetic and one item lookup; at most 10 results per packet; the follower upkeep is one pass per second per holder over at most 4 entries (respawns capped at 2 per pass); nothing
 * is ever scanned or loaded in the world. Forgotten on logout and when the server stops.
 */
public final class GachaService {
    private GachaService() {}

    private static final Map<UUID, Long> LAST_ACT = new HashMap<>();
    private static final Map<UUID, Map<String, Integer>> OUT = new HashMap<>();
    private static final int[] FOLLOWER_PCT = {0, 0, 0, 35, 50, 70, 100, 100, 0};
    private static final String[] JUNK_E = {"minecraft:stick", "minecraft:rotten_flesh", "minecraft:string", "minecraft:dead_bush", "minecraft:flint", "minecraft:bowl", "minecraft:wooden_sword", "minecraft:wooden_pickaxe", "minecraft:wooden_axe",
            "minecraft:wooden_shovel", "minecraft:leather_boots", "minecraft:leather_helmet", "minecraft:bread", "minecraft:apple", "minecraft:carrot", "minecraft:potato", "minecraft:wheat", "minecraft:cobblestone", "minecraft:oak_planks", "minecraft:coal"};
    private static final String[] BASIC_N = {"minecraft:stone_sword", "minecraft:stone_pickaxe", "minecraft:stone_axe", "minecraft:stone_shovel", "minecraft:chainmail_helmet", "minecraft:chainmail_chestplate", "minecraft:chainmail_leggings",
            "minecraft:chainmail_boots", "minecraft:golden_sword", "minecraft:golden_pickaxe", "minecraft:golden_axe", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:iron_nugget", "minecraft:gold_nugget", "minecraft:copper_ingot",
            "minecraft:cooked_beef", "minecraft:cooked_porkchop", "minecraft:cooked_chicken", "minecraft:baked_potato", "minecraft:arrow", "minecraft:bone", "minecraft:redstone", "minecraft:lapis_lazuli", "minecraft:bow", "minecraft:shield"};
    private static final String[] JUNK = {"minecraft:stick", "minecraft:rotten_flesh", "minecraft:string", "minecraft:dead_bush", "minecraft:flint", "minecraft:bowl"};

    public static boolean has(ServerPlayer p) {
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            return sk.getSkill(NUSkills.UNLIMITED_GACHA.getId()).isPresent() || sk.getSkill(NUSkills.UNLIMITED_GACHA_ULTIMATE.getId()).isPresent();
        } catch (RuntimeException e) { return false; }
    }

    /** The stage this player plays at (docs/unlimited_gacha.md): the Ultimate once held, else the weak Unique; the old single stage while the server setting gachaStages is off. */
    public static GachaStageRules.Table stage(ServerPlayer p) {
        boolean ult = false;
        try { ult = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.UNLIMITED_GACHA_ULTIMATE.getId()).isPresent(); } catch (RuntimeException ignored) { /* no skill list: the weak stage */ }
        return GachaStageRules.table(GachaStageRules.stageOf(NUConfig.GACHA_STAGES.get(), ult), NUConfig.GACHA_UNIQUE_CEILING.get(), NUConfig.GACHA_UNIQUE_COST_MULT.get());
    }

    /** Rolling masters the Gift: mastery per roll (setting gachaMasteryPerRoll) on the skill the player holds, so the Unique can evolve. */
    private static void grow(ServerPlayer p, int rolls) {
        double per = NUConfig.GACHA_MASTERY_PER_ROLL.get();
        if (per <= 0 || rolls <= 0) return;
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            ManasSkillInstance inst = sk.getSkill(NUSkills.UNLIMITED_GACHA_ULTIMATE.getId()).or(() -> sk.getSkill(NUSkills.UNLIMITED_GACHA.getId())).orElse(null);
            if (inst != null) {
                GachaState s = st(p);
                long day = GachaRules.dayOf(System.currentTimeMillis());
                if (s.meta("md") != day + 1) { s.setMeta("md", day + 1); s.setMeta("mg", 0L); }          // meta 0 is "unset", so the day is stored plus one
                double gain = GachaRules.masteryGain(per, rolls, inst.getMaxMastery(), s.meta("mg") / 100.0, NUConfig.GACHA_MASTERY_DAILY_PCT.get());
                if (gain > 0) { inst.addMasteryPoint(p, gain); inst.markDirty(); s.setMeta("mg", s.meta("mg") + Math.round(gain * 100)); }
            }
        } catch (RuntimeException | LinkageError ignored) {
            // no mastery without the skill list
        }
    }

    /** The player's mastery of the Gift as 0..1 (0 when the skill or the player is missing). */
    private static double masteryOf(ServerPlayer p) {
        if (p == null) return 0.0;
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            ManasSkillInstance inst = sk.getSkill(NUSkills.UNLIMITED_GACHA_ULTIMATE.getId()).or(() -> sk.getSkill(NUSkills.UNLIMITED_GACHA.getId())).orElse(null);
            return inst == null ? 0.0 : inst.getMastery() / Math.max(1, inst.getMaxMastery());
        } catch (RuntimeException | LinkageError e) { return 0.0; }
    }

    /** Admin tools (rule 23, {@code /multiverse gacha}): the player's record. */
    public static GachaState adminState(ServerPlayer p) { return st(p); }

    private static GachaState st(ServerPlayer p) { return GachaData.get(p.getServer()).of(p.getUUID()); }

    /** 6.42.0: the shared rule (density.MagicDensity): the place, the server override (game rule animeMultiverseDensityOverride) and the player's wide switch. */
    public static int density(ServerPlayer p) {
        return com.newuniverse.nusmp.density.MagicDensity.resolve(place(p), com.newuniverse.nusmp.NUGameRules.densityOverride(p.level()), st(p).meta("wide") != 0L);
    }

    private static int place(ServerPlayer p) {
        boolean deep = p.level().getBiome(p.blockPosition()).is(ResourceLocation.withDefaultNamespace("deep_dark"));
        return com.newuniverse.nusmp.density.MagicDensity.placeTier(p.level().dimension().location().getPath(), deep, p.blockPosition().getY());
    }

    private static boolean widePays(ServerPlayer p) {
        return com.newuniverse.nusmp.density.MagicDensity.widePays(place(p), com.newuniverse.nusmp.NUGameRules.densityOverride(p.level()), st(p).meta("wide") != 0L);
    }

    private static boolean act(ServerPlayer p) {
        long now = p.level().getGameTime();
        Long last = LAST_ACT.get(p.getUUID());
        if (last != null && now - last < 10) return false;
        LAST_ACT.put(p.getUUID(), now);
        return true;
    }

    /** The skill's key press: modes 0 roll (sneak = ten), 4 roll ten, 1 summon the selected card (or recall it), 2 collection screen, 3 recall all. */
    public static void press(ServerPlayer p, int mode) {
        if (!has(p)) return;
        switch (mode) {
            case 0 -> onReq(p, p.isShiftKeyDown() ? GachaNet.ROLL10 : GachaNet.ROLL, 0);
            case 1 -> { GachaState s = st(p); GachaCards.Card c = GachaCards.ALL.get(s.selected()); onReq(p, s.active(c.id()) ? GachaNet.RECALL : GachaNet.SUMMON, s.selected()); }
            case 2 -> onReq(p, GachaNet.OPEN, 0);
            case 5 -> toggleSense(p);                                                   // 6.77.0 (owner): Mana Sense is a mode of Unlimited Gacha, not a separate skill
            case 4 -> onReq(p, GachaNet.ROLL10, 0);                                   // 6.40.0: its own mode, so the choice of one or ten is on the mode wheel
            default -> onReq(p, GachaNet.RECALL, 255);
        }
    }

    /** 6.60.0: Open Density as the skill's own Tensura toggle (owner): on = the richest-place draw for three times the magicule, off = the place decides. Same state as the screen button. */
    public static void setWide(ServerPlayer p, boolean on) {
        if (p.getServer() == null || !has(p)) return;
        st(p).setMeta("wide", on ? 1L : 0L);
        p.displayClientMessage(Component.literal(on ? "Open Density on: you draw as if at the richest place, for three times the magicule." : "Open Density off: the place decides again.").withStyle(ChatFormatting.AQUA), true);
    }

    public static void onReq(ServerPlayer p, int kind, int arg) {
        if (kind < 0 || kind > GachaNet.MAX_KIND || p.getServer() == null || !has(p) || !act(p)) return;
        GachaState s = st(p);
        switch (kind) {
            case GachaNet.OPEN -> { sendView(p, true); GachaStageRules.Table t = stage(p); p.displayClientMessage(Component.literal(t.label() + (t.stage() == GachaStageRules.Stage.LEGACY ? "" : " (best draw " + GachaRules.Rarity.of(t.ceiling()) + ", " + t.capTotal() + " followers)")).withStyle(t.stage() == GachaStageRules.Stage.ULTIMATE ? ChatFormatting.GOLD : ChatFormatting.GRAY), true); }
            case GachaNet.ROLL -> roll(p, 1);
            case GachaNet.ROLL10 -> roll(p, GachaRules.TEN);
            case GachaNet.SUMMON -> { if (arg < GachaCards.ALL.size()) summon(p, arg, true); }
            case GachaNet.RECALL -> { if (arg == 255) recallAll(p); else if (arg < GachaCards.ALL.size()) recall(p, GachaCards.ALL.get(arg).id()); }
            case GachaNet.SELECT -> { if (arg < GachaCards.ALL.size()) s.select(arg); }
            case GachaNet.WIDE -> { boolean on = s.meta("wide") == 0L; s.setMeta("wide", on ? 1L : 0L); p.displayClientMessage(Component.literal(on ? "Open Density on: you draw as if at the richest place, for three times the magicule." : "Open Density off: the place decides again.").withStyle(ChatFormatting.AQUA), true); }
            case GachaNet.ORDER -> { if (arg <= 3) { s.setOrder(arg); for (GachaFollowerEntity f : followers(p)) f.setOrder(arg); } }
            default -> { }
        }
        if (kind != GachaNet.OPEN) sendView(p, false);
    }

    // ---------------------------------------------------------------- rolls
    private static void roll(ServerPlayer p, int n) {
        GachaState s = st(p);
        long now = p.level().getGameTime();
        int today = GachaRules.dayOf(System.currentTimeMillis());
        if (now < s.lastRoll()) { p.displayClientMessage(Component.literal("The Gift is still settling (" + (s.lastRoll() - now + 19) / 20 + " s).").withStyle(ChatFormatting.GRAY), true); return; }
        GachaStageRules.Table tbl = stage(p);
        if (s.rollsToday(today) + n > tbl.dailyCap()) { p.displayClientMessage(Component.literal("Today's rolls are used up.").withStyle(ChatFormatting.GRAY), true); return; }
        if (!pay(p, n, tbl)) { p.displayClientMessage(Component.literal("Not enough magicule for the roll.").withStyle(ChatFormatting.RED), true); return; }
        s.setLastRoll(now + (n == GachaRules.TEN ? GachaRules.TEN_COOLDOWN_TICKS : GachaRules.SINGLE_COOLDOWN_TICKS));
        int d = density(p);
        List<GachaNet.Result> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            s.countRoll(today);
            GachaRules.Rarity r = GachaRules.roll(p.getRandom().nextInt(10000), d, s.pityUr(), s.pitySur(), p.getRandom().nextInt(10000), GachaStageRules.rates(tbl.stage()));
            GachaRules.Rarity floor = tbl.stage() == GachaStageRules.Stage.ULTIMATE ? GachaRules.Rarity.SSR : GachaRules.Rarity.SR;      // 6.69.0 (owner): an Ultimate ten-roll gives at least SSR
            if (n == GachaRules.TEN && i == n - 1 && out.stream().noneMatch(x -> x.rarity() >= floor.ordinal())) r = GachaRules.tenGuarantee(r, d, floor);
            r = pity(s, tbl.stage(), r);                                                      // 6.70.0: stage pity (GachaStageRules.pity)
            r = GachaStageRules.clamp(r, tbl);                                                // the weak stage cannot draw above its ceiling (docs/unlimited_gacha.md)
            s.setPity(GachaRules.nextPity(r, d, s.pityUr(), s.pitySur()));
            out.add(award(p, s, r));
        }
        grow(p, n);
        GachaNet.send(p, new GachaNet.Reveal(d, out));
    }

    private static GachaRules.Rarity pity(GachaState s, GachaStageRules.Stage st, GachaRules.Rarity r) {
        int n = GachaStageRules.pity(st).length;
        if (n == 0) return r;
        int[] c = new int[n];
        for (int k = 0; k < n; k++) c[k] = (int) s.meta("pf" + k);
        int out = GachaStageRules.applyPity(st, r.ordinal(), c);
        for (int k = 0; k < n; k++) s.setMeta("pf" + k, c[k]);
        return GachaRules.Rarity.of(out);
    }

    private static GachaNet.Result award(ServerPlayer p, GachaState s, GachaRules.Rarity r) {
        int ord = r.ordinal();
        if (GachaRules.isFollower(r) && p.getRandom().nextInt(100) < FOLLOWER_PCT[ord]) {
            List<GachaCards.Card> pool = GachaCards.of(r);
            if (!pool.isEmpty()) {
                GachaCards.Card c = pool.get(p.getRandom().nextInt(pool.size()));
                GachaState.Got got = s.add(c.id(), r);
                if (got == GachaState.Got.NEW && r.ordinal() >= GachaRules.Rarity.UR.ordinal()) p.getServer().getPlayerList().broadcastSystemMessage(Component.literal(p.getName().getString() + " drew " + c.name() + " (" + r + ")!").withStyle(ChatFormatting.GOLD), false);
                if (NUConfig.GACHA_WIP_CARDS.get() && GachaCards.isWip(GachaCards.index(c.id()))) p.sendSystemMessage(Component.literal("[Gacha] " + c.name() + " is a work in progress: the card is yours, but it does not summon anything yet.").withStyle(ChatFormatting.YELLOW));
                return new GachaNet.Result(ord, GachaCards.index(c.id()), got.ordinal(), c.name(), ItemStack.EMPTY);
            }
        }
        if (r == GachaRules.Rarity.EX) { s.addShards(5000); give(p, new ItemStack(Items.NETHER_STAR, 3)); return new GachaNet.Result(ord, -1, 3, "Genesis Draw: 3 Nether Stars, 5000 Fate Shards", new ItemStack(Items.NETHER_STAR, 3)); }
        ItemStack st = itemFor(p, r);
        String shown = st.getCount() + "x " + st.getHoverName().getString(); ItemStack seen = st.copy();      // 6.77.0 (owner: "0 times air"): read the name BEFORE give(), the inventory empties the stack it takes
        give(p, st);
        return new GachaNet.Result(ord, -1, 3, shown.length() > 80 ? shown.substring(0, 80) : shown, seen);
    }

    /** Admin test ({@code /multiverse gacha show}): the menu and the animation of one prize; nothing is paid or given. */
    static void show(ServerPlayer p, GachaRules.Rarity r) {
        ItemStack st = r == GachaRules.Rarity.EX ? new ItemStack(Items.NETHER_STAR, 3) : itemFor(p, r);
        sendView(p, true);
        GachaNet.send(p, new GachaNet.Reveal(density(p), List.of(new GachaNet.Result(r.ordinal(), -1, 3, r == GachaRules.Rarity.EX ? "Genesis Draw: 3 Nether Stars, 5000 Fate Shards" : st.getCount() + "x " + r, st))));
    }

    private static void give(ServerPlayer p, ItemStack st) { if (!p.getInventory().add(st)) p.drop(st, false); }

    private static ItemStack itemFor(ServerPlayer p, GachaRules.Rarity r) {
        if (r == GachaRules.Rarity.E || r == GachaRules.Rarity.N) {                                       // 6.68.0 (owner): Error = garbage (sticks, wood tools, scraps, plain food); N = basic gear (stone, leather, chainmail, gold) and cooked food
            String[] list = r == GachaRules.Rarity.E ? JUNK_E : BASIC_N;
            var it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(list[p.getRandom().nextInt(list.length)]));
            ItemStack b = new ItemStack(it == Items.AIR ? Items.BREAD : it);
            if (b.getMaxStackSize() > 1) b.setCount(1 + p.getRandom().nextInt(Math.min(r == GachaRules.Rarity.E ? 4 : 8, b.getMaxStackSize())));
            return b;
        }
        ItemStack st = GachaPool.pick(p.getRandom(), r);                                                  // 6.51.0: relics first; base Minecraft / Tensura / own items; no contracts, orbs, skills or Grimoires (GachaPoolRules)
        if (st.isEmpty()) return new ItemStack(Items.BREAD);
        if (r == GachaRules.Rarity.N && st.getMaxStackSize() > 1) st.setCount(1 + p.getRandom().nextInt(Math.min(8, st.getMaxStackSize())));
        return st;
    }

    /** What n rolls cost this player here and now, in magicule. */
    private static double price(ServerPlayer p, int n, GachaStageRules.Table tbl) { return GachaStageRules.cost(tbl, EnergyHelper.getMaxMagicule(p), n) * (widePays(p) ? com.newuniverse.nusmp.density.MagicDensity.WIDE_COST_MULT : 1); }

    private static boolean pay(ServerPlayer p, int n, GachaStageRules.Table tbl) {
        if (p.isCreative()) return true;
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return false;
        double c = price(p, n, tbl);
        if (ex.getMagicule() < c) return false;
        ex.setMagicule(ex.getMagicule() - c);
        ex.markDirty();
        return true;
    }

    // ---------------------------------------------------------------- followers
    private static double ep(ServerPlayer p) {
        try { return EnergyHelper.getMaxEP(p); } catch (RuntimeException | LinkageError e) { return 0.0; }
    }

    private static Map<String, Integer> mine(UUID id) { return OUT.computeIfAbsent(id, k -> new HashMap<>()); }

    public static List<GachaFollowerEntity> followers(ServerPlayer p) {
        List<GachaFollowerEntity> l = new ArrayList<>();
        if (!(p.level() instanceof ServerLevel lv)) return l;
        for (Integer id : mine(p.getUUID()).values()) if (lv.getEntity(id) instanceof GachaFollowerEntity f && f.isAlive()) l.add(f);
        return l;
    }

    private static int total() { return OUT.values().stream().mapToInt(Map::size).sum(); }

    public static boolean summon(ServerPlayer p, int idx, boolean tell) {
        GachaState s = st(p);
        GachaCards.Card c = GachaCards.ALL.get(idx);
        long now = p.level().getGameTime();
        if (!s.owns(c.id())) return false;
        if (NUConfig.GACHA_WIP_CARDS.get() && GachaCards.isWip(idx)) { if (tell) p.displayClientMessage(Component.literal(c.name() + " is a work in progress: it cannot be summoned yet.").withStyle(ChatFormatting.YELLOW), true); return false; }
        if (s.recovering(c.id(), now)) { if (tell) p.displayClientMessage(Component.literal(c.name() + " is recovering (" + s.recoverLeft(c.id(), now) / 20 + " s).").withStyle(ChatFormatting.GRAY), true); return false; }
        Map<String, Integer> m = mine(p.getUUID());
        if (m.containsKey(c.id()) && p.level() instanceof ServerLevel lv0 && lv0.getEntity(m.get(c.id())) != null) return false;
        int high = 0, low = 0;
        for (String id : m.keySet()) { if (GachaCards.ALL.get(GachaCards.index(id)).rarity().ordinal() >= GachaRules.Rarity.UR.ordinal()) high++; else low++; }
        GachaStageRules.Table tbl = stage(p);
        if (!GachaStageRules.fits(tbl, c.rarity(), high, low) || total() >= GachaRules.SERVER_MAX) { if (tell) p.displayClientMessage(Component.literal("You cannot command another follower right now.").withStyle(ChatFormatting.GRAY), true); return false; }
        if (!(p.level() instanceof ServerLevel level)) return false;
        GachaFollowerEntity f = GachaEntities.FOLLOWER.get().create(level);
        if (f == null) return false;
        f.setup(p.getUUID(), idx, Math.max(0, s.stars(c.id())), GachaStageRules.effectiveEp(tbl, ep(p)));
        double a = p.getRandom().nextDouble() * Math.PI * 2;
        f.moveTo(p.getX() + Math.cos(a) * 2, p.getY(), p.getZ() + Math.sin(a) * 2, p.getYRot(), 0f);
        f.tame(p);                                                                           // 6.26.0: a Tensura subordinate of the player (right-click orders, equipment screen)
        f.setOrder(s.order());
        level.addFreshEntity(f);
        m.put(c.id(), f.getId());
        s.setActive(c.id(), true);
        FollowerPerks.speak(f, false);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "gacha.summon", c.id());                 // 6.50.0: advancements
        return true;
    }

    public static void recall(ServerPlayer p, String cardId) {
        Integer id = mine(p.getUUID()).remove(cardId);
        if (id != null && p.level() instanceof ServerLevel lv) { Entity e = lv.getEntity(id); if (e != null) e.discard(); }
        st(p).setActive(cardId, false);
    }

    public static void recallAll(ServerPlayer p) { for (String id : List.copyOf(mine(p.getUUID()).keySet())) recall(p, id); for (String id : st(p).activeIds()) st(p).setActive(id, false); }

    /** A follower fell: the card goes recovering instead of being lost. */
    static void onDown(GachaFollowerEntity f) {
        MinecraftServer server = f.getServer();
        if (server == null || f.owner() == null) return;
        GachaCards.Card c = f.cardInfo();
        mine(f.owner()).remove(c.id());
        GachaState s = GachaData.get(server).of(f.owner());
        s.setActive(c.id(), false);
        long wait = GachaRules.recoverTicks(c.rarity().ordinal(), masteryOf(server.getPlayerList().getPlayer(f.owner())), s.trust(c.id()));
        s.setRecover(c.id(), server.overworld().getGameTime() + wait);
        FollowerPerks.speak(f, true);
        ServerPlayer o = server.getPlayerList().getPlayer(f.owner());
        if (o != null) { o.displayClientMessage(Component.literal(c.name() + " fell and is recovering (" + wait / 1200 + " min).").withStyle(ChatFormatting.GRAY), false); sendView(o, false); }
    }

    /** 6.77.0 (owner): Mana Sense folded into Unlimited Gacha: a mode that switches the density read-out on or off (meta "sense"). */
    static void toggleSense(ServerPlayer p) {
        if (!has(p)) return;
        boolean on = st(p).meta("sense") == 0L;
        st(p).setMeta("sense", on ? 1L : 0L);
        p.displayClientMessage(Component.literal(on ? "Mana Sense on: the action bar shows the mana density." : "Mana Sense off.").withStyle(ChatFormatting.AQUA), true);
    }

    /** Once a second per holder: (1) the old separate Mana Sense skill (6.70.0) is taken back and its toggle moves into the Gacha's own switch, (2) a login clears a stale Open Density switch (owner: density read 6 / 6 on
     *  spawn), (3) while Mana Sense is on, every 3 s the action bar shows the density. One meta read per holder per second. */
    static void senseTick(ServerPlayer p) {
        if (p.tickCount % 20 != 0 || !has(p)) return;
        if (p.tickCount >= 60 && p.tickCount < 80 && st(p).meta("wide") != 0L) st(p).setMeta("wide", 0L);
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            var old = sk.getSkill(NUSkills.MANA_SENSE_GACHA.getId());
            if (old.isPresent()) { if (old.get().isToggled()) st(p).setMeta("sense", 1L); sk.forgetSkill(NUSkills.MANA_SENSE_GACHA.getId()); }
        } catch (RuntimeException e) { /* skill system not ready: try again next time */ }
        if (p.tickCount % 60 == 0 && st(p).meta("sense") != 0L) {
            int d = density(p);
            p.displayClientMessage(Component.literal("Mana density " + d + " / 6" + (st(p).meta("wide") != 0L ? " (Open Density)" : d >= 6 ? " (richest)" : d <= 1 ? " (thin)" : "")).withStyle(ChatFormatting.AQUA), true);
        }
    }

    /** Once a second per holder: keeps the flagged followers out in the player's own dimension and within 64 blocks (a missing one comes back beside the owner). */
    public static void playerTick(ServerPlayer p) {
        if (p.tickCount % 20 != 0 || p.getServer() == null) return;
        senseTick(p);
        GachaState s = GachaData.get(p.getServer()).of(p.getUUID());
        List<String> want = s.activeIds();
        if (want.isEmpty()) return;
        if (!has(p)) { recallAll(p); return; }
        Map<String, Integer> m = mine(p.getUUID());
        int spawned = 0;
        for (String id : want) {
            Integer eid = m.get(id);
            Entity e = eid == null || !(p.level() instanceof ServerLevel lv) ? null : lv.getEntity(eid);
            if (e != null && e.isAlive() && e.distanceToSqr(p) <= 4096.0) continue;
            if (e != null) e.discard();
            m.remove(id);
            int idx = GachaCards.index(id);
            if (idx >= 0 && spawned < 2 && summon(p, idx, false)) spawned++;
        }
    }

    public static void onLogout(ServerPlayer p) {
        Map<String, Integer> m = OUT.remove(p.getUUID());
        if (m != null && p.level() instanceof ServerLevel lv) for (Integer id : m.values()) { Entity e = lv.getEntity(id); if (e != null) e.discard(); }
        LAST_ACT.remove(p.getUUID());
    }

    public static void clear() { OUT.clear(); LAST_ACT.clear(); GachaPool.clear(); }
    public static int outCount() { return total(); }

    // ---------------------------------------------------------------- the card
    public static void sendView(ServerPlayer p, boolean open) {
        if (p.getServer() == null) return;
        GachaState s = st(p);
        long now = p.level().getGameTime();
        List<GachaNet.Slot> slots = new ArrayList<>();
        for (GachaCards.Card c : GachaCards.ALL) slots.add(new GachaNet.Slot(s.stars(c.id()), (int) (s.recoverLeft(c.id(), now) / 20), s.active(c.id())));
        GachaStageRules.Table tbl = stage(p);
        double mp = 0, max = 0, one = 0, ten = 0;
        try { var ex = TensuraStorages.getExistenceFrom(p); if (ex != null) mp = ex.getMagicule(); max = EnergyHelper.getMaxMagicule(p); one = price(p, 1, tbl); ten = price(p, GachaRules.TEN, tbl); } catch (RuntimeException | LinkageError ignored) { }
        List<Integer> pity = new ArrayList<>();
        for (int k = 0; k < GachaStageRules.pity(tbl.stage()).length; k++) pity.add((int) s.meta("pf" + k));
        GachaNet.send(p, new GachaNet.View(open, density(p), tbl.dailyCap() - s.rollsToday(GachaRules.dayOf(System.currentTimeMillis())), (int) Math.min(Integer.MAX_VALUE, s.shards()), s.pityUr(), s.pitySur(),
                s.selected(), s.order(), (int) Math.max(0, (s.lastRoll() - now + 19) / 20), (int) mp, (int) max, slots, s.meta("wide") != 0L,
                new GachaNet.More(tbl.stage().ordinal(), tbl.ceiling(), tbl.dailyCap(), tbl.tenPays(), mp, max, one, ten, pity)));
    }
}

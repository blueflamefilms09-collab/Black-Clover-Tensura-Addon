package com.newuniverse.nusmp.skill;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.skill.rules.SummonerEchoRules;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Blank Card and Astrel's discovery (pack file 4), all decided on the server and kept per player in the player's own data. A boss a player kills opens a 60 s window and drops a Blank Card 25 % of the time;
 * using the card within the window catches the echo (at most 3 kept); using it with echoes kept calls one as a Rank A follower for 90 s (one at a time, then 10 min of waiting). The echo is a guest follower
 * outside the card cap: it drops nothing and gives no boss rewards. Sleeping under the open sky with a Rank A card of each of the 10 types and echoes of 5 worlds finds Astrel.
 * Settings: summonerEcho (server), summonerEchoBosses (comma list of entity ids; empty = any boss). Cost: one NBT check per boss death, one follower per player at most.
 */
public final class SummonerEcho {
    private SummonerEcho() {}
    static final String K_FELL = "nusmp_echo_fell", K_FELL_TYPE = "nusmp_echo_type", K_FELL_NAME = "nusmp_echo_name", K_FELL_DIM = "nusmp_echo_dim", K_SAVED = "nusmp_echo_saved", K_WORLDS = "nusmp_echo_worlds", K_WAIT = "nusmp_echo_wait", K_LIVE = "nusmp_echo_live";

    // ---------------------------------------------------------------- a boss falls
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !NUConfig.summonerEcho()) return;
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide || !(v instanceof Mob m)) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).toString();
        boolean follower = SkillTargets.isSummon(m) || m.getPersistentData().getBoolean(SummonerEchoMarks.ECHO);
        if (!SummonerEchoRules.isBoss(v.getType().is(Tags.EntityTypes.BOSSES), v.getMaxHealth(), follower, id, NUConfig.summonerEchoBosses())) return;
        dropCrystals(p, v);
        CompoundTag d = p.getPersistentData();
        d.putLong(K_FELL, p.level().getGameTime()); d.putString(K_FELL_TYPE, id); d.putString(K_FELL_NAME, v.getName().getString()); d.putString(K_FELL_DIM, p.level().dimension().location().toString());
        p.displayClientMessage(Component.literal("An echo of " + v.getName().getString() + " lingers. A Blank Card can catch it for 60 seconds."), true);
        if (p.getRandom().nextDouble() < SummonerEchoRules.DROP_CHANCE) {
            ItemStack s = new ItemStack(NUItems.BLANK_CARD.get());
            if (!p.getInventory().add(s)) p.drop(s, false);
        }
    }

    // ---------------------------------------------------------------- Summoning Crystals from bosses and dungeons
    /** A boss killed by a player drops Summoning Crystals into the killer's inventory: the rank grows with the boss's health (150 = Rank E, doubling each rank up to S), 1 to 3 of it and 2 to 5 of the rank below. One check per boss death. */
    static void dropCrystals(ServerPlayer p, LivingEntity boss) {
        float hp = boss.getMaxHealth();
        int rank = Math.max(3, Math.min(8, 3 + (int) Math.floor(Math.log(Math.max(1f, hp) / SummonerEchoRules.BOSS_HEALTH) / Math.log(2))));
        int n = 1 + p.getRandom().nextInt(3), low = 2 + p.getRandom().nextInt(4);
        GrimoireServer.giveCrystals(p, rank, n);
        GrimoireServer.giveCrystals(p, rank - 1, low);
        p.displayClientMessage(Component.literal("The fallen boss leaves Summoning Crystals of rank " + "HGFEDCBAS".charAt(rank) + "."), true);
    }

    /** Dungeon boss rooms and treasuries (and the hidden caches) of the mod also hold Summoning Crystals: a boss room holds ranks D to S, a treasury ranks E to A, by weight (the lower rank is the more common). */
    public static void onLoot(net.neoforged.neoforge.event.LootTableLoadEvent e) {
        var id = e.getName();
        if (!id.getNamespace().equals("anime_multiverse")) return;
        String path = id.getPath();
        int lo, hi;
        if (path.startsWith("pocket/") && path.endsWith("/boss")) { lo = 5; hi = 8; }
        else if ((path.startsWith("pocket/") && path.endsWith("/treasury")) || path.equals("chests/hidden_cache") || path.equals("chests/labyrinth_pedestal")) { lo = 3; hi = 6; }
        else return;
        var pool = net.minecraft.world.level.storage.loot.LootPool.lootPool().setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1));
        for (int r = lo; r <= hi; r++) pool.add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(com.newuniverse.nusmp.item.NUItems.SUMMON_CRYSTALS[r].get()).setWeight(hi - r + 1)
                .apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(1, 3))));
        if (path.startsWith("pocket/")) {                                          // a tomb pays only inside the open tomb, like every other pool of its tables
            String[] at = path.split("/");
            pool.when(() -> new com.newuniverse.nusmp.labyrinth.mega.rift.pocket.InPocketCondition(at[1], com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketRules.stageOf(at[2])));
        }
        e.getTable().addPool(pool.build());
    }

    /**
     * Your own log showed a follower ("Hayate · Beast H") die with the message "crazed to death" within seconds: a damage type of another mod (Tensura's), not one of ours. A follower is a card creature the
     * Summoner controls, so it takes no damage of that kind: the blow is cancelled before it lands (server side, one string check per hit on a follower, nothing for anyone else).
     */
    public static void onFollowerHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof com.newuniverse.nusmp.skill.summon.SummonBeast) || e.getEntity().level().isClientSide) return;
        if (e.getSource().getEntity() == null && e.getSource().getDirectEntity() == null && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { e.setCanceled(true); return; }   // no attacker = the "random damage" of the test logs: ignored (the void and /kill still work)
        String id = e.getSource().getMsgId();
        if (id != null && (id.contains("craz") || id.contains("insan") || id.contains("madness"))) e.setCanceled(true);
    }

    /**
     * Tensura's soul damage (Insanity and the like) never goes through the hurt events above: it takes soul health and plays the hit sound itself, every two seconds. A follower takes none without an
     * attacker, nor from its own side; an enemy's soul attack still lands. True = stop it before the sound.
     */
    public static boolean ignoresSoulHurt(net.minecraft.world.entity.LivingEntity victim, net.minecraft.world.entity.Entity attacker) {
        return victim instanceof com.newuniverse.nusmp.skill.summon.SummonBeast b && (attacker == null || attacker == b || b.isAlliedTo(attacker));
    }

    /**
     * 7.5.4 logs still showed "crazed to death": that kill never passes the damage event above (Tensura ends the creature directly), so it is stopped at the death itself.
     * Only attacker-less deaths; /kill and the void still work. One check per follower death.
     */
    public static void onFollowerDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity() instanceof com.newuniverse.nusmp.skill.summon.SummonBeast b) || b.level().isClientSide) return;
        var src = e.getSource();
        String id = src.getMsgId();
        if (src.getEntity() != null || src.getDirectEntity() != null || "genericKill".equals(id) || "outOfWorld".equals(id)) return;
        e.setCanceled(true);
        b.setHealth(b.getMaxHealth());
        var soul = b.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH);
        var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(b);
        if (soul != null && ex != null) { ex.setSpiritualHealth(soul.getValue()); ex.markDirty(); }
        for (var fx : java.util.List.copyOf(b.getActiveEffects())) if (fx.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) b.removeEffect(fx.getEffect());
        org.slf4j.LoggerFactory.getLogger("anime_multiverse").debug("follower saved from attacker-less death: {}", id);
    }

    // ---------------------------------------------------------------- the card in hand
    /** Right-click with a Blank Card. Returns true when the card was used up. */
    public static boolean use(ServerPlayer p) {
        if (!NUConfig.summonerEcho()) { say(p, "Echoes are switched off on this server."); return false; }
        CompoundTag d = p.getPersistentData();
        long now = p.level().getGameTime();
        if (SummonerEchoRules.inWindow(now, d.getLong(K_FELL)) && d.getLong(K_FELL) > 0) {                       // catch
            ListTag saved = d.getList(K_SAVED, 10);
            if (saved.size() >= SummonerEchoRules.MAX_SAVED) { say(p, "The book already holds " + SummonerEchoRules.MAX_SAVED + " echoes. Call one first."); return false; }
            CompoundTag c = new CompoundTag(); c.putString("type", d.getString(K_FELL_TYPE)); c.putString("name", d.getString(K_FELL_NAME)); c.putString("dim", d.getString(K_FELL_DIM));
            saved.add(c); d.put(K_SAVED, saved);
            ListTag worlds = d.getList(K_WORLDS, 8); boolean have = false;
            for (int i = 0; i < worlds.size(); i++) if (worlds.getString(i).equals(c.getString("dim"))) have = true;
            if (!have && worlds.size() < 64) { worlds.add(StringTag.valueOf(c.getString("dim"))); d.put(K_WORLDS, worlds); }
            d.putLong(K_FELL, 0L);
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.echo");
            say(p, "The card now holds the echo of " + c.getString("name") + " (" + saved.size() + "/" + SummonerEchoRules.MAX_SAVED + ").");
            return true;
        }
        ListTag saved = d.getList(K_SAVED, 10);
        boolean live = Summons.hasMarked(p, SummonerEchoMarks.ECHO);
        if (!SummonerEchoRules.mayCall(now, d.getLong(K_WAIT), saved.size(), live)) { say(p, saved.isEmpty() ? "The card is blank. Use it within 60 seconds of a boss falling." : live ? "An echo is already fighting for you." : "The card is still cooling down (" + Math.max(0, (d.getLong(K_WAIT) - now) / 20) + " s)."); return false; }
        CompoundTag c = saved.getCompound(saved.size() - 1);
        Tier tier = tierOf(p);
        if (Summons.echo(p, c.getString("type"), c.getString("name"), tier, SummonerEchoRules.LIFE_TICKS) == null) { say(p, "The echo would not come."); return false; }
        saved.remove(saved.size() - 1); d.put(K_SAVED, saved);
        d.putLong(K_WAIT, now + SummonerEchoRules.LIFE_TICKS + SummonerEchoRules.WAIT_TICKS);
        return false;                                                       // the card stays: the echo is taken out of the book, not out of the card
    }

    private static Tier tierOf(ServerPlayer p) {
        var inst = SummonerSkill.holder(p);
        return inst != null && inst.getSkill() instanceof NUSkill n ? n.tier(inst, p) : Tier.BASE;
    }

    private static void say(ServerPlayer p, String s) { p.displayClientMessage(Component.literal(s), true); }

    // ---------------------------------------------------------------- Astrel: sleep under the open sky
    public static void onWake(PlayerWakeUpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide || !NUConfig.summonerEcho()) return;
        if (!p.level().canSeeSky(p.blockPosition().above())) return;
        if (GrimoireServer.count(p, "astrel") > 0) return;
        CompoundTag d = p.getPersistentData();
        Set<String> worlds = new HashSet<>(); ListTag w = d.getList(K_WORLDS, 8); for (int i = 0; i < w.size(); i++) worlds.add(w.getString(i));
        if (!SummonerEchoRules.astrelReady(rankAByType(p), worlds)) return;
        GrimoireServer.addCard(p, "astrel", 1);
        p.sendSystemMessage(Component.literal("A voice between the stars asks: \"Whom do you fight for?\" Astrel, the Star Between, joins your book."));
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.astrel");
    }

    static boolean[] rankAByType(ServerPlayer p) {
        boolean[] has = new boolean[SummonerEchoRules.TYPES];
        int[] need = SummonerEchoRules.neededRanks(GrimoireCatalog.TYPE, GrimoireCatalog.RANK);
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) {
            int t = GrimoireCatalog.TYPE[i];
            if (t >= 0 && t < has.length && GrimoireCatalog.RANK[i] >= need[t] && GrimoireServer.count(p, GrimoireCatalog.IDS[i]) > 0) has[t] = true;
        }
        return has;
    }

    // ---------------------------------------------------------------- admin: /multiverse summoner echo ...
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("summoner").then(Commands.literal("echo").requires(s -> s.hasPermission(2))
                .then(Commands.literal("give").executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0; p.getInventory().add(new ItemStack(NUItems.BLANK_CARD.get())); return 1; }))
                .then(Commands.literal("window").executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    CompoundTag d = p.getPersistentData(); d.putLong(K_FELL, Math.max(1, p.level().getGameTime())); d.putString(K_FELL_TYPE, "minecraft:ender_dragon"); d.putString(K_FELL_NAME, "Test Boss"); d.putString(K_FELL_DIM, p.level().dimension().location().toString());
                    c.getSource().sendSuccess(() -> Component.literal("A boss echo is open for 60 s."), true); return 1; }))
                .then(Commands.literal("world").then(Commands.argument("dimension", StringArgumentType.greedyString()).executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    ListTag w = p.getPersistentData().getList(K_WORLDS, 8); w.add(StringTag.valueOf(StringArgumentType.getString(c, "dimension"))); p.getPersistentData().put(K_WORLDS, w);
                    c.getSource().sendSuccess(() -> Component.literal("Echo worlds: " + w.size()), true); return 1; })))
                .then(Commands.literal("crystal").then(Commands.argument("rank", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 8)).executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    GrimoireServer.giveCrystals(p, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "rank"), 16); c.getSource().sendSuccess(() -> Component.literal("16 Summoning Crystals of rank " + "HGFEDCBAS".charAt(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "rank"))), true); return 1; })))
                .then(Commands.literal("plants").executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    for (var it : new net.minecraft.world.item.Item[]{NUItems.VERDANT_HERB.get(), NUItems.MANA_FRUIT.get(), NUItems.CLEANSING_LEAF.get(), NUItems.VIGOR_SEED.get()}) p.getInventory().add(new ItemStack(it, 4));
                    c.getSource().sendSuccess(() -> Component.literal("4 of each plant item."), true); return 1; }))
                .then(Commands.literal("clear").executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    for (String k : new String[]{K_FELL, K_FELL_TYPE, K_FELL_NAME, K_FELL_DIM, K_SAVED, K_WORLDS, K_WAIT, K_LIVE}) p.getPersistentData().remove(k);
                    c.getSource().sendSuccess(() -> Component.literal("Echoes cleared."), true); return 1; }))
                .then(Commands.literal("status").executes(c -> { if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0; CompoundTag d = p.getPersistentData();
                    c.getSource().sendSuccess(() -> Component.literal("saved " + d.getList(K_SAVED, 10).size() + ", worlds " + d.getList(K_WORLDS, 8).size() + ", wait " + Math.max(0, (d.getLong(K_WAIT) - p.level().getGameTime()) / 20) + " s"), false); return 1; })));
    }
}

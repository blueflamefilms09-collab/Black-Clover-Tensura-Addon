package com.newuniverse.nusmp.npcquest;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Why: everything about a character's contract is decided here on the server: what the player has, whether it may be accepted, how far it is, and the reward. State lives in the player's
 * persisted data (kept on death): {@code <id>: count at accept} while active, {@code done_<id>} after. Nothing ticks; a press is allowed once in five ticks.
 */
public final class NpcContractService {
    private NpcContractService() {}

    private static final String KEY = "nusmp_npc_contracts";
    private static final Map<UUID, Long> NEXT = new ConcurrentHashMap<>();

    public static void init(IEventBus modBus) {
        modBus.addListener(NpcContractNet::register);
        NeoForge.EVENT_BUS.addListener(NpcContractService::commands);
        SelfTests.register("npcquest.flow", NpcContractService::selfTest);
    }

    private static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
        CompoundTag t = root.getCompound(KEY);
        root.put(KEY, t);
        return t;
    }

    /** Shift + right-click on a character: true when a contract window was opened (else the character talks as before). */
    public static boolean tryOpen(ServerPlayer p, ArcNpcEntity npc) {
        if (!p.isShiftKeyDown() || !NUGameRules.npcQuests(p.level())) return false;
        NpcContracts.Contract c = NpcContracts.get(npc.characterId());
        if (c == null) return false;
        send(p, npc.getId(), npc.getDisplayName().getString(), c);
        return true;
    }

    /** The window of a character, without the sneaking (the screenshot scene). */
    public static void open(ServerPlayer p, ArcNpcEntity npc) {
        NpcContracts.Contract c = NpcContracts.get(npc.characterId());
        if (c != null) send(p, npc.getId(), npc.getDisplayName().getString(), c);
    }

    private static void send(ServerPlayer p, int entity, String name, NpcContracts.Contract c) {
        if (p.connection == null) return;
        PacketDistributor.sendToPlayer(p, view(p, entity, name, c));
    }

    static void press(ServerPlayer p, NpcContractNet.Press press) {
        long now = p.level().getGameTime();
        if (p.isSpectator() || !p.isAlive() || !NUGameRules.npcQuests(p.level()) || now < NEXT.getOrDefault(p.getUUID(), 0L)) return;
        NEXT.put(p.getUUID(), now + 5);
        NpcContracts.Contract c = NpcContracts.get(press.id());
        Entity e = p.level().getEntity(press.entity());
        if (c == null || !(e instanceof ArcNpcEntity npc) || !npc.characterId().equals(c.id()) || p.distanceToSqr(npc) > 8 * 8) return;
        advance(p, c);
        send(p, npc.getId(), npc.getDisplayName().getString(), c);
    }

    /** Accepts an offered contract or hands in a finished one; true when something happened. */
    static boolean advance(ServerPlayer p, NpcContracts.Contract c) {
        NpcContractNet.View v = view(p, -1, "", c);
        CompoundTag d = data(p);
        if (v.state() == NpcContracts.OFFER) {
            d.putInt(c.id(), c.goal().give() ? 0 : NusmpEvents.count(p, c.goal().key(), c.goal().arg()));
            tell(p, "Contract accepted: " + c.title() + " - " + c.task() + ".");
            return true;
        }
        if (v.state() != NpcContracts.READY) return false;
        if (c.goal().give() && !take(p, c.goal().arg(), c.goal().count())) return false;
        complete(p, c);
        return true;
    }

    private static void complete(ServerPlayer p, NpcContracts.Contract c) {
        CompoundTag d = data(p);
        d.remove(c.id());
        d.putBoolean("done_" + c.id(), true);
        for (NpcContracts.Stack r : c.rewards()) {
            ItemStack s = new ItemStack(item(r.item()), r.count());
            if (!s.isEmpty() && !p.getInventory().add(s)) p.drop(s, false);
        }
        p.giveExperiencePoints(c.xp());
        NusmpEvents.fire(p, "npcquest.done", c.id());
        tell(p, "Contract complete: " + c.title() + ".");
    }

    private static void tell(ServerPlayer p, String text) {
        if (p.connection != null) p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
    }

    static NpcContractNet.View view(ServerPlayer p, int entity, String name, NpcContracts.Contract c) {
        CompoundTag d = data(p);
        boolean done = d.getBoolean("done_" + c.id()), active = d.contains(c.id());
        List<NpcContractNet.Row> rows = new ArrayList<>();
        boolean met = true;
        for (NpcContracts.Need n : c.needs()) {
            NpcContractNet.Row r = row(p, n);
            met &= r.ok();
            rows.add(r);
        }
        NpcContracts.Goal g = c.goal();
        int progress = !active ? 0 : g.give() ? (int) Math.min(g.count(), have(p, g.arg())) : Math.min(g.count(), Math.max(0, NusmpEvents.count(p, g.key(), g.arg()) - d.getInt(c.id())));
        List<NpcContractNet.Reward> rewards = c.rewards().stream().map(r -> new NpcContractNet.Reward(r.item(), r.count())).toList();
        return new NpcContractNet.View(entity, c.id(), name, c.title(), c.quote(), c.task(), rows, rewards, c.xp(), NpcContracts.state(done, active, met, progress, g.count()), progress, g.count());
    }

    private static NpcContractNet.Row row(ServerPlayer p, NpcContracts.Need n) {
        switch (n.kind()) {
            case "grim" -> {
                int leaves = GrimoirePages.grimoireOf(p).map(i -> GrimoirePages.coverOf(i).tier).orElse(0);
                String name = n.count() <= 3 ? "A grimoire" : n.count() == 4 ? "A four-leaf grimoire" : "A five-leaf grimoire";
                return new NpcContractNet.Row("anime_multiverse:grimoire", name, leaves >= n.count() ? "You carry yours" : leaves == 0 ? "You have no grimoire" : "Yours has " + leaves + " leaves", leaves >= n.count());
            }
            case "magic" -> {
                MagicType m = MagicType.lookup(n.id());
                var book = m == null ? null : com.newuniverse.nusmp.skill.NUSkills.bookFor(m);
                boolean has = book != null && SkillAPI.getSkillsFrom(p).getSkill(book.getRegistryName()).isPresent();
                return new NpcContractNet.Row("minecraft:enchanted_book", words(n.id()) + " Magic", has ? "You know this magic" : "You have not learned this magic", has);
            }
            case "tier" -> {
                boolean ultimate = n.id().equals("ultimate"), has = false;
                for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) {
                    if (i.getSkill() instanceof Skill s && (s.getType() == Skill.SkillType.ULTIMATE || !ultimate && s.getType() == Skill.SkillType.UNIQUE)) has = true;
                }
                return new NpcContractNet.Row("minecraft:nether_star", ultimate ? "An Ultimate Skill" : "A Unique or Ultimate Skill", has ? "You have one" : "You have none yet", has);
            }
            default -> {
                long have = have(p, n.id());
                String name = new ItemStack(item(n.id())).getHoverName().getString();
                return new NpcContractNet.Row(n.id(), n.count() > 1 ? n.count() + " " + name : name, have >= n.count() ? "In your inventory" : "Not in your inventory", have >= n.count());
            }
        }
    }

    private static String words(String id) {
        StringBuilder b = new StringBuilder();
        for (String w : id.split("_")) b.append(b.isEmpty() ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return b.toString();
    }

    private static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }

    private static long have(ServerPlayer p, String id) { return com.newuniverse.nusmp.elite.hub.QuestService.countItem(p, id); }

    private static boolean take(ServerPlayer p, String id, int n) { return com.newuniverse.nusmp.elite.hub.QuestService.removeItem(p, id, n); }

    // ------------------------------------------------------------------ admin
    /** {@code /multiverse npcquest open|complete|reset <character>} and {@code status} (permission 2), on the admin themselves. */
    private static void commands(RegisterCommandsEvent e) {
        var id = (com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack>) (c, b) -> SharedSuggestionProvider.suggest(NpcContracts.all().keySet(), b);
        e.getDispatcher().register(Commands.literal("multiverse").then(Commands.literal("npcquest").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(c -> {
                    CompoundTag d = data(c.getSource().getPlayerOrException());
                    c.getSource().sendSuccess(() -> Component.literal("Contracts (active: count at accept; done_*): " + (d.isEmpty() ? "none" : d.toString())), false);
                    return 1;
                }))
                .then(Commands.literal("open").then(Commands.argument("character", StringArgumentType.word()).suggests(id).executes(c -> admin(c.getSource(), StringArgumentType.getString(c, "character"), 0))))
                .then(Commands.literal("complete").then(Commands.argument("character", StringArgumentType.word()).suggests(id).executes(c -> admin(c.getSource(), StringArgumentType.getString(c, "character"), 1))))
                .then(Commands.literal("reset").then(Commands.argument("character", StringArgumentType.word()).suggests(id).executes(c -> admin(c.getSource(), StringArgumentType.getString(c, "character"), 2))))));
    }

    private static int admin(CommandSourceStack src, String id, int what) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        NpcContracts.Contract c = NpcContracts.get(id);
        if (c == null) {
            src.sendFailure(Component.literal("No contract for '" + id + "'."));
            return 0;
        }
        if (what == 0) send(p, -1, words(id), c);
        else if (what == 1) complete(p, c);
        else {
            data(p).remove(id);
            data(p).remove("done_" + id);
            src.sendSuccess(() -> Component.literal("Contract of " + id + " reset."), false);
        }
        return 1;
    }

    private static SelfTests.Result selfTest(MinecraftServer server) {
        ServerPlayer p = SelfTests.standIn(server.overworld(), "contract_tester", 0.5, 200, 0.5);
        NpcContracts.Contract c = NpcContracts.get("charmy_pappitson");
        data(p).remove(c.id());
        data(p).remove("done_" + c.id());
        for (NpcContracts.Contract every : NpcContracts.all().values()) {
            for (NpcContracts.Stack r : every.rewards()) if (item(r.item()) == net.minecraft.world.item.Items.AIR) return SelfTests.Result.fail(every.id() + ": no item " + r.item());
            for (NpcContracts.Need n : every.needs()) {
                if (n.kind().equals("item") && item(n.id()) == net.minecraft.world.item.Items.AIR) return SelfTests.Result.fail(every.id() + ": no item " + n.id());
                if (n.kind().equals("magic") && MagicType.lookup(n.id()) == null) return SelfTests.Result.fail(every.id() + ": no magic " + n.id());
            }
        }
        NpcContractNet.View locked = view(p, -1, "", c);
        if (locked.state() != NpcContracts.LOCKED || advance(p, c)) return SelfTests.Result.fail("a contract opened without a grimoire");
        data(p).putInt(c.id(), 0);
        p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.COOKED_BEEF, 32));
        if (!advance(p, c) || !data(p).getBoolean("done_" + c.id())) return SelfTests.Result.fail("a finished delivery could not be handed in");
        if (have(p, "minecraft:cooked_beef") != 0 || have(p, "anime_multiverse:magic_stone") < 16) return SelfTests.Result.fail("the hand-in took or paid wrongly");
        if (advance(p, c)) return SelfTests.Result.fail("a contract paid twice");
        p.getInventory().clearContent();
        data(p).remove("done_" + c.id());
        return SelfTests.Result.ok(NpcContracts.all().size() + " contracts");
    }
}

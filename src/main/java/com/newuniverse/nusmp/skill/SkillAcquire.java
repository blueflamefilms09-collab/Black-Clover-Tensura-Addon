package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.UUID;

/**
 * Why (6.58.0): "skill acquired" for the quest system and the server-wide announcement of OP skills.
 * ManasCore's UNLOCK_SKILL event fires BEFORE the skill is stored (and another mod may still veto it), so the listener only queues (player, skill); on the next server tick the skill is
 * checked to really be held, and only then, the first time this player ever gets it, {@code NusmpEvents} "skill.acquired" (and "skill.acquired|path") fires and, for a skill in {@link OpSkills},
 * every player gets a chat line (game rule animeMultiverseSkillAnnounce, default on).
 * Cost: one queue push per unlock, at most 64 queued at once (extra ones are dropped, they are caught by the next unlock), one hand-over per tick; nothing at all while the queue is empty.
 * Per-player state is the player's own persistent data list "nusmp_skill_seen" (keyed by the player entity, so it follows the UUID and survives death through the clone copy of persistent data).
 * Admin test: /skilltest grant <player> <skill> (animeMultiverseAdminSkillTest tools) unlocks through the same event; revoke then grant again does not repeat the announcement (use /data remove on nusmp_skill_seen to reset).
 */
public final class SkillAcquire {
    private SkillAcquire() {}

    /** On a skill instance that is only borrowed for a while: no quest, no announcement. */
    public static final String LENT = "nusmpLent";

    static final String SEEN = "nusmp_skill_seen";
    private record Pending(UUID player, String path) {}
    private static final ArrayDeque<Pending> QUEUE = new ArrayDeque<>();
    private static boolean done;

    public static synchronized void register(IEventBus gameBus) {
        if (done) return;
        done = true;
        SkillEvents.UNLOCK_SKILL.register((instance, owner, message) -> {
            try {
                if (owner instanceof ServerPlayer sp && instance != null && !sp.level().isClientSide && !instance.getOrCreateTag().getBoolean(LENT)) {
                    synchronized (QUEUE) { if (QUEUE.size() < 64) QUEUE.add(new Pending(sp.getUUID(), instance.getSkillId().getPath())); }
                }
            } catch (RuntimeException ignored) { /* a hook never breaks the unlock */ }
            return dev.architectury.event.EventResult.pass();
        });
        gameBus.addListener(SkillAcquire::onTick);
    }

    private static void onTick(ServerTickEvent.Post e) {
        Pending p;
        synchronized (QUEUE) { p = QUEUE.poll(); }
        if (p == null) return;
        try {
            ServerPlayer sp = e.getServer().getPlayerList().getPlayer(p.player());
            if (sp == null) return;
            ManasSkillInstance held = SkillAPI.getSkillsFrom(sp).getSkill(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", p.path())).orElse(null);
            if (held == null || !markSeen(sp, p.path())) return;
            com.newuniverse.nusmp.quests.NusmpEvents.fire(sp, "skill.acquired");
            com.newuniverse.nusmp.quests.NusmpEvents.fire(sp, "skill.acquired", p.path());
            if (OpSkills.isOp(p.path()) && sp.serverLevel().getGameRules().getBoolean(com.newuniverse.nusmp.NUGameRules.SKILL_ANNOUNCE))
            {
                String who = sp.getGameProfile().getName();
                net.minecraft.network.chat.MutableComponent msg = Component.literal("[Multiverse] " + (who.length() > 32 ? who.substring(0, 32) : who) + " has awakened ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                // 6.60.0: the skill's own name in its own colours, not plain gold
                msg.append(held.getSkill() instanceof NUSkill ns ? ns.getName().copy().withStyle(ChatFormatting.BOLD) : Component.literal(OpSkills.line("", p.path()).replace(" has awakened ", "").replace("!", "")).withStyle(ChatFormatting.YELLOW));
                msg.append(Component.literal("!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                e.getServer().getPlayerList().broadcastSystemMessage(msg, false);
            }
        } catch (RuntimeException ex) { /* the skill list may not exist yet: the next unlock tries again */ }
    }

    /** Fires a quest event once per player and key/arg (for "first time" milestones such as the first tomoe). Server only, cheap: one list scan. */
    public static void once(ServerPlayer p, String key, String arg) {
        if (p != null && markSeen(p, arg == null ? key : key + "|" + arg)) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, key, arg);
    }

    /** True the first time this player gets this skill (and records it). */
    static boolean markSeen(Player p, String path) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) pd.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag root = pd.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(SEEN, Tag.TAG_LIST)) root.put(SEEN, new ListTag());
        ListTag l = root.getList(SEEN, Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(path)) return false;
        l.add(StringTag.valueOf(path));
        return true;
    }
}

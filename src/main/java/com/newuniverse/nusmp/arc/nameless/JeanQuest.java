package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.arc.arena.ArcArenaTravel;
import com.newuniverse.nusmp.arc.story.ArcStory;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the server half of Jean du Vix's quest. The dialogue system already walks a character through offer, done and told ({@code TalkPlan}); this class adds the two things it does not do:
 * it COUNTS the favour (undead put down by the player while the favour is offered, saved on the player so a restart keeps it) and it carries the group UP (a sneaking right click on Jean once the
 * favour is thanked takes him and the players near him, at most eight, to the Floating Island arena where Nameless waits). Everything is keyed by player UUID on the server; per kill one tag
 * read and at most one write; nothing per tick. The ascent uses the arena travel that already carries a party to a boss.
 */
public final class JeanQuest {
    private JeanQuest() {}

    private static final String KEY = "nm_jean_kills";

    private static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static int kills(ServerPlayer p) { return data(p).getInt(KEY); }

    public static void register(net.neoforged.bus.api.IEventBus bus) { bus.addListener(JeanQuest::onDeath); }

    /** An undead falls to a player while Jean's favour is offered: one more counted; at the goal the quest stage becomes DONE. */
    static void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead.level().isClientSide || !dead.getType().is(EntityTypeTags.UNDEAD)) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        int stage = ArcStory.questStage(p, JeanDuVix.ID);
        if (stage != JeanQuestMath.OFFERED) return;
        int goal = NamelessConfig.jeanKills();
        int have = JeanQuestMath.addKill(stage, kills(p), goal);
        data(p).putInt(KEY, have);
        if (JeanQuestMath.stageAfter(stage, have, goal) == JeanQuestMath.DONE) {
            ArcStory.setQuestStage(p, JeanDuVix.ID, JeanQuestMath.DONE);
            p.sendSystemMessage(Component.literal("Jean's favour is done. Go and tell him.").withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (have % 4 == 0) {
            p.sendSystemMessage(Component.literal("Jean's favour: " + have + " / " + goal + " undead.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** A sneaking right click on Jean: when the player may go up, takes them and the players near Jean to the island. Returns true when it handled the click. */
    public static boolean tryAscend(ServerPlayer p, ArcNpcEntity npc) {
        if (!p.isShiftKeyDown() || !JeanDuVix.ID.equals(npc.characterId()) || !NamelessConfig.enabled()) return false;
        int stage = ArcStory.questStage(p, JeanDuVix.ID);
        if (!JeanQuestMath.mayAscend(stage, NamelessConfig.jeanKills())) {
            p.sendSystemMessage(Component.literal("Jean: \"Not yet. Do me my favour first, and then we shall talk about the sky.\"").withStyle(ChatFormatting.GRAY));
            return true;
        }
        double range = NamelessConfig.jeanPartyRange();
        List<ServerPlayer> others = new ArrayList<>();
        for (ServerPlayer o : p.serverLevel().players()) {
            if (o != p && !o.isSpectator() && o.distanceToSqr(npc) <= range * range && others.size() < JeanQuestMath.MAX_PARTY - 1) others.add(o);
        }
        boolean ok = ascend(p, others);
        if (!ok) p.sendSystemMessage(Component.literal("Jean: \"The way is shut at the moment. Try again in a little while.\"").withStyle(ChatFormatting.GRAY));
        return true;
    }

    /** Carries the player and the companions to the Floating Island arena (also the admin door). */
    public static boolean ascend(ServerPlayer p, List<ServerPlayer> companions) {
        boolean ok = ArcArenaTravel.enter(p, companions, NamelessBoss.CHARACTER);
        if (ok) {
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "nameless.ascend");
            for (ServerPlayer c : companions) com.newuniverse.nusmp.quests.NusmpEvents.fire(c, "nameless.ascend");
        }
        return ok;
    }

    /** Admin: forget the favour (stage none, progress 0). */
    public static void reset(ServerPlayer p) {
        data(p).putInt(KEY, 0);
        ArcStory.setQuestStage(p, JeanDuVix.ID, JeanQuestMath.NONE);
    }

    /** Admin: finish the favour (stage told, so Jean takes the player up). */
    public static void finish(ServerPlayer p) {
        data(p).putInt(KEY, NamelessConfig.jeanKills());
        ArcStory.setQuestStage(p, JeanDuVix.ID, JeanQuestMath.TOLD);
    }
}

package com.newuniverse.nusmp.shishou.system;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (owner, 7.x): the Lady's Consolidation as the anime shows it: she names the skills you hardly use, asks "may I?", and on your yes turns them into Evolution points. The offer is a chat line with two click targets
 * ({@code /multiverse shishou consolidate yes|no}); it expires after a minute, only the wielder can answer, and the skills are checked again before anything is taken. Server side; one pass over the player's own skill list
 * when she makes an offer; a pending offer per wielder (UUID, cleared at logout).
 */
public final class SystemConsolidate {
    private SystemConsolidate() {}

    private record Offer(List<ResourceLocation> ids, int points, long until) {}

    private static final Map<UUID, Offer> PENDING = new HashMap<>();

    private static final Map<UUID, Long> NEXT_OFFER = new HashMap<>();
    private static final String DONE = "nusmp_consolidated";

    public static void forget(UUID id) { PENDING.remove(id); NEXT_OFFER.remove(id); }

    private static net.minecraft.nbt.ListTag done(ServerPlayer p) {
        net.minecraft.nbt.CompoundTag pd = p.getPersistentData();
        if (!pd.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, net.minecraft.nbt.Tag.TAG_COMPOUND)) pd.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, new net.minecraft.nbt.CompoundTag());
        net.minecraft.nbt.CompoundTag root = pd.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        if (!root.contains(DONE, net.minecraft.nbt.Tag.TAG_LIST)) root.put(DONE, new net.minecraft.nbt.ListTag());
        return root.getList(DONE, net.minecraft.nbt.Tag.TAG_STRING);
    }

    private static boolean wasDone(ServerPlayer p, String id) {
        net.minecraft.nbt.ListTag l = done(p);
        for (int k = 0; k < l.size(); k++) if (l.getString(k).equals(id)) return true;
        return false;
    }

    private static int tier(ManasSkillInstance i) {
        if (i.getSkill() instanceof Skill s) return switch (s.getType().name()) { case "COMMON" -> 0; case "EXTRA" -> 1; case "UNIQUE" -> 2; default -> 3; };
        return 3;
    }

    /** She looks through the wielder's skills and makes an offer. */
    public static void propose(ServerPlayer p) {
        if (!SystemService.wielder(p) || p.getServer() == null) return;
        long now = p.level().getGameTime();
        Long next = NEXT_OFFER.get(p.getUUID());
        if (next != null && now < next) { p.sendSystemMessage(Component.literal("《I have only just looked. Give me " + ((next - now) / 20) + " seconds.》").withStyle(ChatFormatting.GRAY)); return; }
        Skills sk;
        try { sk = SkillAPI.getSkillsFrom(p); } catch (RuntimeException e) { return; }
        List<ConsolidateRules.Candidate> all = new ArrayList<>();
        for (ManasSkillInstance i : sk.getLearnedSkills()) {
            if (i.getSkill() == null || i.getSkill().getRegistryName() == null) continue;
            int max = Math.max(1, i.getMaxMastery());
            if (wasDone(p, i.getSkill().getRegistryName().toString())) continue;               // a skill pays out once, even if it is learned again
            all.add(new ConsolidateRules.Candidate(i.getSkill().getRegistryName().toString(), tier(i), i.getMastery() / max));
        }
        List<ConsolidateRules.Candidate> offer = ConsolidateRules.offer(all);
        if (offer.isEmpty()) { p.sendSystemMessage(Component.literal("《Nothing of yours is fully mastered yet, or I have already taken it. Master a skill first.》").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)); return; }
        List<ResourceLocation> ids = new ArrayList<>();
        StringBuilder names = new StringBuilder();
        for (ConsolidateRules.Candidate c : offer) { ids.add(ResourceLocation.parse(c.id())); if (names.length() > 0) names.append(", "); names.append(ResourceLocation.parse(c.id()).getPath().replace('_', ' ')); }
        int pts = ConsolidateRules.total(offer);
        NEXT_OFFER.put(p.getUUID(), now + ConsolidateRules.OFFER_REST_TICKS);
        PENDING.put(p.getUUID(), new Offer(ids, pts, now + ConsolidateRules.PENDING_TICKS));
        LadyTalk.say(p, LadyTalk.Cat.CONSOLIDATE, now);
        Component yes = Component.literal("[Take them]").withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse shishou consolidate yes")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Scrap these skills for " + pts + " Evolution points"))));
        Component no = Component.literal("[Keep them]").withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse shishou consolidate no")));
        p.sendSystemMessage(Component.literal("《Hardly used: " + names + ". Turning them into +" + pts + " Evolution points. ").withStyle(ChatFormatting.AQUA).append(yes).append(Component.literal(" ")).append(no).append(Component.literal("》").withStyle(ChatFormatting.AQUA)));
    }

    /** The answer to the offer. */
    public static void answer(ServerPlayer p, boolean yes) {
        Offer o = PENDING.remove(p.getUUID());
        MinecraftServer server = p.getServer();
        if (o == null || server == null || !SystemService.wielder(p) || p.level().getGameTime() > o.until()) { p.sendSystemMessage(Component.literal("《There is no offer open. Ask me again with Consolidation.》").withStyle(ChatFormatting.GRAY)); return; }
        if (!yes) { p.sendSystemMessage(Component.literal("《Fine. Hoard away.》").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)); return; }
        Skills sk = SkillAPI.getSkillsFrom(p);
        int gained = 0;
        for (ResourceLocation id : o.ids()) {
            ManasSkillInstance i = sk.getSkill(id).orElse(null);
            if (i == null) continue;
            int t = tier(i);
            if (t > 2 || ConsolidateRules.protectedId(id.toString()) || wasDone(p, id.toString())) continue;
            if (i.getMastery() / Math.max(1, i.getMaxMastery()) < ConsolidateRules.FULL_MASTERY) continue;   // checked again: the mastery must still be full
            done(p).add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
            sk.forgetSkill(id, Component.literal("Consolidated: " + id.getPath().replace('_', ' ')).withStyle(ChatFormatting.GRAY));
            gained += ConsolidateRules.points(t);
        }
        SystemState st = SystemData.get(server).state();
        st.givePoints(gained);
        st.announce("《Consolidation: +" + gained + " Evolution points.》");
        SystemData.get(server).touch();
        p.sendSystemMessage(Component.literal("《Done. +" + gained + " Evolution points. Spend them well.》").withStyle(ChatFormatting.AQUA));
        SystemLadyVoice.say(p, "consolidation_complete", 100L);
        SystemService.sendView(p, false, 2);
    }
}

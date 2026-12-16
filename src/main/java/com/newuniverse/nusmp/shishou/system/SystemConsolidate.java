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

    public static void forget(UUID id) { PENDING.remove(id); }

    private static int tier(ManasSkillInstance i) {
        if (i.getSkill() instanceof Skill s) return switch (s.getType().name()) { case "COMMON" -> 0; case "EXTRA" -> 1; case "UNIQUE" -> 2; default -> 3; };
        return 3;
    }

    /** She looks through the wielder's skills and makes an offer. */
    public static void propose(ServerPlayer p) {
        if (!SystemService.wielder(p) || p.getServer() == null) return;
        long now = p.level().getGameTime();
        Skills sk;
        try { sk = SkillAPI.getSkillsFrom(p); } catch (RuntimeException e) { return; }
        List<ConsolidateRules.Candidate> all = new ArrayList<>();
        for (ManasSkillInstance i : sk.getLearnedSkills()) {
            if (i.getSkill() == null || i.getSkill().getRegistryName() == null) continue;
            int max = Math.max(1, i.getMaxMastery());
            all.add(new ConsolidateRules.Candidate(i.getSkill().getRegistryName().toString(), tier(i), i.getMastery() / max));
        }
        List<ConsolidateRules.Candidate> offer = ConsolidateRules.offer(all);
        if (offer.isEmpty()) { p.sendSystemMessage(Component.literal("《I looked through all of it. Everything you have, you actually use. I am almost offended.》").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)); return; }
        List<ResourceLocation> ids = new ArrayList<>();
        StringBuilder names = new StringBuilder();
        for (ConsolidateRules.Candidate c : offer) { ids.add(ResourceLocation.parse(c.id())); if (names.length() > 0) names.append(", "); names.append(ResourceLocation.parse(c.id()).getPath().replace('_', ' ')); }
        int pts = ConsolidateRules.total(offer);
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
            if (t > 2 || ConsolidateRules.protectedId(id.toString())) continue;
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

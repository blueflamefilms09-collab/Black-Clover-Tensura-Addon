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
        Component merge = Component.literal("[Make a better skill]").withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse shishou consolidate merge")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Pour their mastery into your strongest skill that is not mastered yet"))));
        Component no = Component.literal("[Keep them]").withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse shishou consolidate no")));
        p.sendSystemMessage(Component.literal("《Hardly used: " + names + ". Points (+" + pts + ") or one better skill? ").withStyle(ChatFormatting.AQUA).append(yes).append(Component.literal(" ")).append(merge).append(Component.literal(" ")).append(no).append(Component.literal("》").withStyle(ChatFormatting.AQUA)));
    }

    /** The answer to the offer. */
    public static void answer(ServerPlayer p, boolean yes) { answer(p, yes ? "yes" : "no"); }

    /** The answer to the offer: {@code yes} turns the skills into Evolution points, {@code merge} pours their mastery into the wielder's best unfinished skill, anything else keeps them. */
    public static void answer(ServerPlayer p, String choice) {
        boolean yes = "yes".equalsIgnoreCase(choice), merge = "merge".equalsIgnoreCase(choice);
        Offer o = PENDING.remove(p.getUUID());
        MinecraftServer server = p.getServer();
        if (o == null || server == null || !SystemService.wielder(p) || p.level().getGameTime() > o.until()) { p.sendSystemMessage(Component.literal("《There is no offer open. Ask me again with Consolidation.》").withStyle(ChatFormatting.GRAY)); return; }
        if (!yes && !merge) { p.sendSystemMessage(Component.literal("《Fine. Hoard away.》").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)); return; }
        Skills sk = SkillAPI.getSkillsFrom(p);
        if (merge) { mergeInto(p, sk, o, server); return; }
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

    /** She turns the offered skills into one better skill: their mastery goes into the wielder's best unfinished skill (see {@link ConsolidateRules#pickTarget}). Checked again here; nothing is taken without a target. */
    private static void mergeInto(ServerPlayer p, Skills sk, Offer o, MinecraftServer server) {
        List<ConsolidateRules.Candidate> chosen = new ArrayList<>();
        List<ConsolidateRules.Target> all = new ArrayList<>();
        List<String> merging = new ArrayList<>();
        for (ResourceLocation id : o.ids()) merging.add(id.toString());
        for (ManasSkillInstance i : sk.getLearnedSkills()) {
            if (i.getSkill() == null || i.getSkill().getRegistryName() == null) continue;
            String id = i.getSkill().getRegistryName().toString();
            int max = Math.max(1, i.getMaxMastery());
            all.add(new ConsolidateRules.Target(id, tier(i), i.getMastery() / max, i.isMastered(p)));
            if (merging.contains(id) && tier(i) <= 2 && !ConsolidateRules.protectedId(id)) chosen.add(new ConsolidateRules.Candidate(id, tier(i), i.getMastery() / max));
        }
        ConsolidateRules.Target target = ConsolidateRules.pickTarget(all, merging);
        if (target == null || chosen.isEmpty()) { p.sendSystemMessage(Component.literal("《Nothing to merge them into: everything you have is already mastered. Take the points instead.》").withStyle(ChatFormatting.GRAY)); PENDING.put(p.getUUID(), o); return; }
        ManasSkillInstance dest = sk.getSkill(ResourceLocation.parse(target.id())).orElse(null);
        if (dest == null) return;
        double share = ConsolidateRules.mergeTotal(chosen);
        for (ConsolidateRules.Candidate c : chosen) sk.forgetSkill(ResourceLocation.parse(c.id()), Component.literal("Merged: " + ResourceLocation.parse(c.id()).getPath().replace('_', ' ')).withStyle(ChatFormatting.GRAY));
        dest.addMasteryPoint(p, share * Math.max(1, dest.getMaxMastery()));
        dest.markDirty();
        String name = ResourceLocation.parse(target.id()).getPath().replace('_', ' ');
        SystemState st = SystemData.get(server).state();
        st.announce("《Consolidation: " + chosen.size() + " skills merged into " + name + " (+" + Math.round(share * 100) + "% mastery).》");
        SystemData.get(server).touch();
        p.sendSystemMessage(Component.literal("《Done. " + name + " is stronger: +" + Math.round(share * 100) + "% of its mastery. You are welcome.》").withStyle(ChatFormatting.AQUA));
        SystemLadyVoice.say(p, "consolidation_complete", 100L);
        SystemService.sendView(p, false, 2);
    }
}

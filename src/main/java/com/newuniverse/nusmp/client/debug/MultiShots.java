package com.newuniverse.nusmp.client.debug;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.newuniverse.nusmp.client.blackcat.SaiyanTailClient;
import com.newuniverse.nusmp.saiyan.SaiyanRaces;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import com.newuniverse.nusmp.skill.SaiyanMoveSkill;
import com.newuniverse.nusmp.skill.SaiyanSignatureSkill;
import com.newuniverse.nusmp.skill.SaiyanTraitSkills;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Why: one real client of the several that tools/ci/multiplayer.py starts against one dedicated server. The script tells it what to do with a system message "MP|word|argument" and reads what this
 * player sees from the log. CI only: {@code -Danime_multiverse.clientshot} with {@code CLIENTSHOT_SCENE=multi}.
 */
final class MultiShots {
    private MultiShots() {}

    private static int ticks;

    static void init() {
        NeoForge.EVENT_BUS.addListener(MultiShots::tick);
        NeoForge.EVENT_BUS.addListener(MultiShots::heard);
        ClientShot.say("mp ready");
    }

    private static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            if (mc.screen != null) ClientShot.closeScreen(mc);
            ticks = 0;
        } else if (++ticks > 60 && !(mc.screen instanceof ConnectScreen)) {
            ticks = 0;
            String to = "127.0.0.1:25565";
            ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(to), new ServerData("mp", to, ServerData.Type.OTHER), false, null);
        }
    }

    private static void heard(ClientChatReceivedEvent.System e) {
        String s = e.getMessage().getString();
        if (!s.startsWith("MP|")) return;
        e.setCanceled(true);
        String[] w = s.split("\\|", 3);
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> act(mc, w[1], w.length > 2 ? w[2] : ""));
    }

    private static void act(Minecraft mc, String word, String arg) {
        if (mc.player == null) return;
        switch (word) {
            case "say" -> mc.player.connection.sendChat(arg);
            case "evolve" -> RaceAPI.raceEvolutionPacket(SaiyanRaces.id(arg));
            case "use" -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            case "shot" -> ClientShot.shot(mc, "mp_" + arg);
            case "chat" -> mc.gui.getChat().clearMessages(false);
            case "rejoin" -> { mc.level.disconnect(); mc.disconnect(new TitleScreen()); }
            case "report" -> ClientShot.say("mp report " + arg + " " + report(mc));
            default -> ClientShot.say("mp unknown " + word);
        }
    }

    private static JsonObject report(Minecraft mc) {
        JsonObject out = new JsonObject();
        var race = RaceAPI.getRaceFrom(mc.player).getRace();
        String step = race.map(r -> r.getRaceId().getPath()).orElse("none");
        out.addProperty("race", step);
        out.addProperty("health", mc.player.getHealth());
        out.addProperty("max", mc.player.getMaxHealth());
        var skills = SkillAPI.getSkillsFrom(mc.player);
        var have = new TreeSet<String>();
        for (var m : List.of(SaiyanMoveSkill.ALL, SaiyanSignatureSkill.ALL, SaiyanTraitSkills.ALL)) for (var h : m.values()) if (skills.getSkill(h.getId()).isPresent()) have.add(h.getId().getPath());
        var want = new TreeSet<String>();
        if (SaiyanTree.of(step) != null) for (var l : List.of(SaiyanMoveSkill.upTo(step), SaiyanSignatureSkill.upTo(step), SaiyanTraitSkills.upTo(step))) for (var k : l) want.add(k.getRegistryName().getPath());
        out.add("have", array(have));
        out.add("want", array(want));
        JsonObject tails = new JsonObject();          // what this player sees on everybody in sight
        for (var p : mc.level.players()) tails.addProperty(p.getGameProfile().getName(), SaiyanTailClient.shown(p.getUUID()));
        out.add("tails", tails);
        return out;
    }

    private static JsonArray array(TreeSet<String> s) { JsonArray a = new JsonArray(); s.forEach(a::add); return a; }
}

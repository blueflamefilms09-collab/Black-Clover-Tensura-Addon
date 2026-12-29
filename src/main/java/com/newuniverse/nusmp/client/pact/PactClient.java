package com.newuniverse.nusmp.client.pact;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.skill.pact.PactNet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Client half of the deal skills: keeps the last data the server sent (the desk, the list, a book), opens the scroll or the book, shows a result as a toast and a voice line as a subtitle. Decides nothing: every press is
 * only an ask to the server, which checks it all again.
 */
public final class PactClient {
    private PactClient() {}

    static volatile CompoundTag desk = new CompoundTag(), list = new CompoundTag(), book = new CompoundTag(), peek = new CompoundTag();
    static volatile String toast = "";
    static volatile long toastAt;
    private static Map<String, String[]> lines;

    public static void init() { PactNet.clientTell = PactClient::onTell; }

    static void send(CompoundTag t) {
        if (Minecraft.getInstance().getConnection() != null) PacketDistributor.sendToServer(new PactNet.Ask(t));
    }

    static void ask(String op) { CompoundTag t = new CompoundTag(); t.putString("op", op); send(t); }

    private static long lastPeek;

    /** The desk asks which skills the named partner has (only while he is online), at most about twice a second. */
    static void peekFor(String name) {
        long now = System.currentTimeMillis();
        if (name == null || name.length() < 3 || now - lastPeek < 400) return;
        lastPeek = now;
        CompoundTag t = new CompoundTag();
        t.putString("op", "peek"); t.putString("name", name);
        send(t);
    }

    static void toast(String s) { toast = s; toastAt = System.currentTimeMillis(); }

    private static void onTell(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        switch (t.getString("op")) {
            case "open" -> {
                int page = t.getInt("page");
                if (page == 3) { mc.setScreen(new PactVaultScreen(t.getBoolean("ult"))); return; }
                mc.setScreen(new PactScreen(PactScreen.HOME, t.getBoolean("ult"), t.getBoolean("maker"), t.getInt("voice"), t.getInt("lang"), t.getInt("vol"), t.getBoolean("off")));
            }
            case "desk" -> desk = t;
            case "list" -> list = t;
            case "peek" -> peek = t;
            case "book" -> { book = t; mc.setScreen(new PactBookScreen(t)); }
            case "result" -> {
                String text = t.getString("text");
                if (!t.getBoolean("ok")) toast(text.isEmpty() ? t.getString("why") : text);
                else switch (t.getString("for")) {
                    case "write" -> { toast("The book is in your hand. Hand it over."); if (mc.screen instanceof PactScreen) mc.setScreen(null); }
                    case "sign" -> { toast("Signed."); if (mc.screen instanceof PactBookScreen) mc.setScreen(null); }
                    case "refuse" -> { toast("Refused."); if (mc.screen instanceof PactBookScreen) mc.setScreen(null); }
                    default -> { }
                }
                if (mc.screen instanceof PactScreen) ask("list");
            }
            case "line" -> subtitle(t.getString("id"), t.getInt("lang"));
            default -> { }
        }
    }

    /** The text of a voice line (always shown; the recording plays only when it exists). */
    private static void subtitle(String id, int lang) {
        Map<String, String[]> m = lines();
        String[] l = m.get(id);
        if (l == null) return;
        String text = l[lang == 1 ? 1 : 0];
        if (text == null || text.isEmpty()) return;
        String who = id.startsWith("pact_lady") ? "Akeno" : id.startsWith("pact_elder") ? "Master Wu" : "D'Arby";
        Minecraft.getInstance().player.displayClientMessage(Component.literal(who + ": ").withStyle(ChatFormatting.GOLD).append(Component.literal(text).withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE)), false);   // a chat message, no recording yet
    }

    private static Map<String, String[]> lines() {
        Map<String, String[]> m = lines;
        if (m != null) return m;
        m = new HashMap<>();
        try (InputStream in = PactClient.class.getResourceAsStream("/assets/anime_multiverse/pact_lines.json")) {
            if (in != null) {
                JsonArray a = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
                for (JsonElement e : a) {
                    JsonObject o = e.getAsJsonObject();
                    m.put(o.get("id").getAsString(), new String[]{o.has("en") ? o.get("en").getAsString() : "", o.has("ja") ? o.get("ja").getAsString() : ""});
                }
            }
        } catch (java.io.IOException | RuntimeException e) { /* no subtitles, nothing breaks */ }
        lines = m;
        return m;
    }

    /** The texts of the first-use explanation, one for each part of the skill (the voice says them, the page repeats them). */
    static String[] help() {
        return new String[]{"Make a Deal: choose what they give and what they get. You receive a book with your name in it.",
                "Hand the book to them (right click on them, or throw it). They read it and sign, or they do not.",
                "What you promise is locked away. When they sign, everything changes hands in one step. A partner who breaks a deal owes you a debt."};
    }
}

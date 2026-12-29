package com.newuniverse.nusmp.skill.pact;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The voice of the deal skills (pack, "The voice"): the Dealer (man), the Lady, the Old Master, in English or Japanese, chosen by each player and saved on the server. The server picks the line id from the player's
 * own settings and sends ONE tiny message to that player only; the client shows the subtitle from {@code pact_lines.json} (always) and plays the recording when the file exists. Until the owner has chosen the voices the
 * recordings do not exist and the line is text only, nothing breaks. Limits: one line in 4 seconds for a player (a warning or a broken deal goes first), {@code idle} once in 10 minutes, {@code low_health} once in 5.
 * Memory: two small numbers per player who heard a line, dropped at logout.
 */
public final class PactVoice {
    private PactVoice() {}

    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final Map<String, Long> BY_EVENT = new HashMap<>();
    private static final String[] VOICES = {"gent", "lady", "elder"};

    private static String file(String event) {
        return switch (event) {
            case "written" -> "offer_sent";
            case "broken" -> "broken_by_target";
            case "ended" -> "ended_agreed";
            default -> event;
        };
    }

    private static boolean first(String e) { return e.equals("warning") || e.equals("broken_by_target") || e.equals("cannot_break"); }

    public static void forget(UUID who) {
        LAST.remove(who);
        BY_EVENT.keySet().removeIf(k -> k.startsWith(who + "|"));
    }

    /** Says a line to one player in his own voice and language. Returns true when it was sent. Never throws. */
    public static boolean say(ServerPlayer p, String event) {
        try {
            if (p == null || p.connection == null || !PactConfig.enabled()) return false;
            MinecraftServer server = p.getServer();
            if (server == null) return false;
            PactStore.Player data = PactStore.get(server).player(p.getUUID());
            if (data.voice < 0 || data.voice > 2) return false;
            String ev = file(event);
            long now = server.getTickCount();
            Long last = LAST.get(p.getUUID());
            if (last != null && now - last < 80 && !first(ev)) return false;
            long cool = ev.equals("idle") ? 12000 : ev.equals("low_health") ? 6000 : 0;
            String key = p.getUUID() + "|" + ev;
            Long lastEv = BY_EVENT.get(key);
            if (cool > 0 && lastEv != null && now - lastEv < cool) return false;
            LAST.put(p.getUUID(), now);
            BY_EVENT.put(key, now);
            CompoundTag t = new CompoundTag();
            t.putString("op", "line");
            t.putString("id", "pact_" + VOICES[data.voice] + "_" + ev);
            t.putInt("lang", data.lang);
            t.putInt("vol", data.volume);
            PactNet.toClient(p, t);
            if (data.lang == 0 && PactSounds.has(t.getString("id"))) PactSounds.play(p, t.getString("id"), data.volume);
            return true;
        } catch (RuntimeException noConnection) {
            return false;
        }
    }
}

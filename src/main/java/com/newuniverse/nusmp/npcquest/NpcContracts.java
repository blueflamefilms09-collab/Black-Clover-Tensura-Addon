package com.newuniverse.nusmp.npcquest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: shift + right-click on a story character offers that character's one contract (owner, 7.91.0), and it is the only way to take it, with or without FTB Quests. This is the table and the
 * pure rules; {@link NpcContractService} asks the game what the player has. Needs: {@code grim:<leaves>}, {@code magic:<id>}, {@code item:<id>*n}, {@code tier:unique|ultimate}. Goals:
 * {@code event:<key>:<arg or ->:<n>} (counted from the moment of accepting) or {@code give:<item>*n} (taken at the hand-in). Rewards: {@code <item>*n} separated by spaces.
 */
public final class NpcContracts {
    private NpcContracts() {}

    public record Need(String kind, String id, int count) {}
    public record Goal(String key, String arg, int count, boolean give) {}
    public record Stack(String item, int count) {}
    public record Contract(String id, String title, String quote, String task, List<Need> needs, Goal goal, List<Stack> rewards, int xp) {}

    public static final int LOCKED = 0, OFFER = 1, ACTIVE = 2, READY = 3, DONE = 4;

    private static final Map<String, Contract> ALL = new LinkedHashMap<>();

    public static Contract get(String id) { return ALL.get(id); }
    public static Map<String, Contract> all() { return ALL; }

    /** {@code progress} and {@code goalCount}: how far an accepted contract is. */
    public static int state(boolean done, boolean active, boolean needsMet, int progress, int goalCount) {
        if (done) return DONE;
        if (active) return progress >= goalCount ? READY : ACTIVE;
        return needsMet ? OFFER : LOCKED;
    }

    static Stack stack(String s) {
        int star = s.indexOf('*');
        String id = star < 0 ? s : s.substring(0, star);
        return new Stack(id.indexOf(':') < 0 ? "anime_multiverse:" + id : id, star < 0 ? 1 : Integer.parseInt(s.substring(star + 1)));
    }

    static Need need(String s) {
        String[] p = s.split(":", 2);
        return switch (p[0]) {
            case "grim" -> new Need("grim", "", Integer.parseInt(p[1]));
            case "magic", "tier" -> new Need(p[0], p[1], 1);
            case "item" -> { Stack k = stack(p[1]); yield new Need("item", k.item(), k.count()); }
            default -> throw new IllegalArgumentException("unknown need " + s);
        };
    }

    static Goal goal(String s) {
        if (s.startsWith("give:")) {
            Stack k = stack(s.substring(5));
            return new Goal("", k.item(), k.count(), true);
        }
        String[] p = s.split(":");
        return new Goal(p[1], p[2].equals("-") ? null : p[2], Integer.parseInt(p[3]), false);
    }

    private static void c(String id, String title, String quote, String task, String needs, String goal, String rewards, int xp) {
        List<Need> n = new ArrayList<>();
        for (String s : needs.split(" ")) n.add(need(s));
        List<Stack> r = new ArrayList<>();
        for (String s : rewards.split(" ")) r.add(stack(s));
        if (ALL.put(id, new Contract(id, title, quote, task, List.copyOf(n), goal(goal), List.copyOf(r), xp)) != null) throw new IllegalStateException("two contracts for " + id);
    }

    static {
        // Black Bulls
        c("asta", "Never Give Up", "No magic? So what! Pick up a sword and come with me, and we will not lose!", "Cut down the chain mage Revchi Salik", "grim:3 item:demon_slayer_sword", "event:arc.defeated:revchi_salik:1", "magic_stone*32 devil_horn", 250);
        c("noelle_silva", "The Sea Temple's Trial", "It is not that I need your help. I am only letting you come along.", "Defeat the Spawn of Charybdis", "grim:3 magic:water item:tide_gate_sigil", "event:realm.boss:charybdis_spawn:1", "magic_stone*48 mana_core", 300);
        c("yami_sukehiro", "Surpass Your Limits", "Right here. Right now. Go past what you think you can do.", "Defeat the Vice Captain Mars", "grim:4 tier:unique", "event:arc.defeated:mars:1", "magic_stone*64 mana_core*2", 500);
        c("finral_roulacase", "A Door Out of Trouble", "I only do the travelling part. You can do the fighting part. Deal?", "Go down ten dungeon stairs", "grim:3", "event:mega.stairs:-:10", "magic_stone*24 minecraft:ender_pearl*8", 120);
        c("magna_swing", "A Delinquent's Lesson", "A man pays back what he owes. Show me some guts!", "Cast 60 spells", "grim:3 magic:flame", "event:spell.cast:-:60", "magic_stone*24 minecraft:blaze_powder*16", 120);
        c("luck_voltia", "Fight Me!", "Are you strong? You look strong. Let's find out!", "Defeat three floor wardens", "grim:3", "event:labyrinth.warden_defeated:-:3", "magic_stone*32 minecraft:golden_apple*4", 180);
        c("charmy_pappitson", "A Feast Is Owed", "You cannot save the kingdom hungry. Bring me ingredients!", "Bring 32 cooked beef", "grim:3", "give:minecraft:cooked_beef*32", "magic_stone*16 minecraft:golden_carrot*32", 80);
        c("vanessa_enoteca", "The Red Thread", "Fate likes people who walk up to it. The witches are waiting.", "Defeat the Witch Queen", "grim:3 item:witch_gate_sigil", "event:realm.boss:witch_queen:1", "magic_stone*48 mana_core", 300);
        c("gordon_agrippa", "A Quiet Friend", "I... would like to be friends. Could you help me gather a few things?", "Bring 24 spider eyes", "grim:3", "give:minecraft:spider_eye*24", "magic_stone*24 minecraft:honey_bottle*8", 100);
        c("zora_ideale", "Turn It Back On Them", "I do not trust nobles. I trust results. Get me one.", "Defeat the smoke mage Lotus Whomalt", "grim:3", "event:arc.defeated:lotus_whomalt:1", "magic_stone*32 shadow_key", 220);
        c("gauche_adlai", "For Marie", "If anything touches my sister, I will end it. Make the roads safe.", "Kill three dungeon elites", "grim:3", "event:mega.elite:-:3", "magic_stone*32 minecraft:glass*32", 180);
        c("grey", "Under the Mask", "I... um... there is a puzzle I cannot solve alone.", "Solve three dungeon puzzles", "grim:3", "event:mega.puzzle:-:3", "magic_stone*32 minecraft:experience_bottle*16", 180);
        c("secre_swallowtail", "The Sealed Past", "Five hundred years is long enough to wait. Help me finish it.", "Defeat the elf leader Patolli", "grim:4 tier:unique", "event:arc.defeated:patolli:1", "magic_stone*64 mana_core*2", 500);
        c("nacht_faust", "Devil Union", "If you cannot bargain with a devil, you will not last. Prove you can.", "Defeat the devil Megicula", "grim:4 tier:unique item:devil_horn", "event:arc.defeated:megicula:1", "magic_stone*96 mana_core*3", 800);
        // The kingdom
        c("julius_novachrono", "The Wizard King's Request", "Show me your magic! All of it! I have been looking forward to this.", "Defeat the devil Lucifero", "grim:5 tier:ultimate", "event:arc.defeated:lucifero:1", "magic_stone*128 mana_core*4", 1500);
        c("marx_francois", "Paper and Evidence", "The Wizard King is missing again, and somebody must do the real work.", "Bring 16 books", "grim:3", "give:minecraft:book*16", "magic_stone*24 chronicle_sigil", 100);
        c("yuno", "A Rival's Measure", "I will be Wizard King. Show me you are worth running against.", "Defeat the Royal Knights Examiner", "grim:4", "event:arc.defeated:royal_examiner:1", "magic_stone*64 mana_core", 400);
        c("mimosa_vermillion", "Field Medicine", "Please be careful out there. Actually, bring me herbs before you go.", "Bring 24 sweet berries", "grim:3", "give:minecraft:sweet_berries*24", "magic_stone*16 minecraft:golden_apple*6", 80);
        c("klaus_lunettes", "Proper Procedure", "A dungeon is cleared by method, not by shouting. Demonstrate method.", "Go down five dungeon stairs", "grim:3", "event:mega.stairs:-:5", "magic_stone*24 minecraft:compass", 100);
        c("william_vangeance", "Behind the Golden Mask", "There is someone I must stop, and I cannot do it myself.", "Defeat Rhya the Disloyal", "grim:4 tier:unique", "event:arc.defeated:rhya:1", "magic_stone*64 mana_core*2", 500);
        c("fuegoleon_vermillion", "The Lion's Flame", "A leader walks first into the fire. Walk with me.", "Defeat Fana the Hateful", "grim:4 magic:flame", "event:arc.defeated:fana:1", "magic_stone*64 mana_core*2", 450);
        c("leopold_vermillion", "A Burning Rivalry", "Let us train until the sun gives up! Then we train some more!", "Cast 100 spells", "grim:3", "event:spell.cast:-:100", "magic_stone*24 minecraft:blaze_rod*8", 120);
        c("mereoleona_vermillion", "Into the Wild", "Too soft! Come back when you have been hit a few times.", "Defeat Vetto the Despair", "grim:4 tier:unique", "event:arc.defeated:vetto:1", "magic_stone*64 mana_core*2", 500);
        c("nozel_silva", "Royal Standards", "A royal does not ask twice. Return with a result or do not return.", "Defeat Rades Spirito", "grim:4", "event:arc.defeated:rades_spirito:1", "magic_stone*48 mana_core", 350);
        c("solid_silva", "Beneath My Notice", "Fine. Do this chore for me, and tell nobody I asked.", "Bring 16 prismarine shards", "grim:3", "give:minecraft:prismarine_shard*16", "magic_stone*24 minecraft:heart_of_the_sea", 100);
        c("charlotte_roselei", "The Blue Rose's Order", "I will judge you by your work, not your talk.", "Defeat Heath Grice", "grim:3", "event:arc.defeated:heath_grice:1", "magic_stone*32 minecraft:golden_apple*6", 220);
        c("jack_the_ripper", "Something Sharp", "I want to cut something tough. Find me the tough one.", "Defeat Morris Libardirt", "grim:4", "event:arc.defeated:morris_libardirt:1", "magic_stone*48 mana_core", 350);
        c("dorothy_unsworth", "Sweet Dreams", "Zzz... if you wake me, make it worth a dream.", "Bring 16 glowstone dust", "grim:3", "give:minecraft:glowstone_dust*16", "magic_stone*24 minecraft:experience_bottle*16", 100);
        c("kahono", "A Song for the Temple", "Sing with me! Or at least keep the monsters away while I sing.", "Enter the Hidden Sea Temple and defeat what stirs there", "grim:3 item:tide_gate_sigil", "event:realm.boss:charybdis_spawn:1", "magic_stone*48 minecraft:nautilus_shell*4", 250);
        c("kiato", "The Dancer's Way", "Tradition is a river, not a wall. Keep up with it.", "Bring 24 kelp", "grim:3", "give:minecraft:kelp*24", "magic_stone*16 minecraft:turtle_helmet", 80);
        // Orario
        c("hestia", "For the Familia", "I believe in you! Now go and believe in yourself, underground.", "Go down five dungeon stairs", "grim:3", "event:mega.stairs:-:5", "magic_stone*24 minecraft:bread*32", 100);
        c("bell_cranel", "First Steps Forward", "I want to get stronger too. Could we do it together?", "Defeat two floor wardens", "grim:3", "event:labyrinth.warden_defeated:-:2", "magic_stone*24 minecraft:golden_apple*3", 120);
        c("ais_wallenstein", "The Sword Princess", "Stronger. I want to see you get stronger.", "Kill five dungeon elites", "grim:3 item:demon_slayer_sword", "event:mega.elite:-:5", "magic_stone*48 mana_core", 350);
        c("eina_tulle", "Adventurers Do Not Adventure", "Please come back alive. And please file the report.", "Solve two dungeon puzzles", "grim:3", "event:mega.puzzle:-:2", "magic_stone*24 minecraft:map", 100);
        c("liliruca_arde", "A Supporter's Cut", "Lili carries, you fight, and we split it fairly. Mostly.", "Bring 16 magic stones", "grim:3", "give:magic_stone*16", "minecraft:emerald*16 minecraft:golden_apple*4", 120);
        c("welf_crozzo", "Forged for You", "Bring me good iron and I will show you what a smith can do.", "Bring 32 iron ingots", "grim:3", "give:minecraft:iron_ingot*32", "magic_stone*24 minecraft:anvil", 140);
    }
}

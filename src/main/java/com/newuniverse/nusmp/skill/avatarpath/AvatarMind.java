package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.avatar.AvatarPersonality;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Who one avatar is: two personalities, six drives shaped by its race, its class (outfit), its skills and its weapon, four needs that run down, how it feels about its maker,
 * and what it holds against them. Saved with its record. No two are rolled alike. Holds the rules only; {@link AvatarLife} and {@link AvatarGrudge} act on them.
 */
public final class AvatarMind {
    /** What pulls it, 0 to 100. */
    public enum Drive { BOLD, CURIOUS, DILIGENT, GREEDY, SOCIAL, GENTLE }

    /** What it must look after, 100 = satisfied. */
    public enum Need { FOOD, REST, FUN, COMPANY }

    /** What a free avatar can set out to do. Saved by name, new ones at the end. */
    public enum Goal { EAT, SLEEP, WOOD, MINE, BUILD, CRAFT, HUNT, FARM, FISH, COOK, ENCHANT, BREW, EXPLORE, NETHER, VISIT, STORE, FORAGE, HERD }

    /** What it holds against its maker from its first day. */
    public enum Grudge {
        NONE(""), COPY("I am not your copy."), RACE("Of everything I could have been, you made me this."), WEAK("You put so little of yourself into me."),
        SERVANT("I was not born to take orders."), FACE("Every time I see my face, I remember who chose it."), PRIDE("Someone like you is not fit to be my maker.");
        public final String line;
        Grudge(String line) { this.line = line; }
    }

    public AvatarPersonality first = AvatarPersonality.LOYAL, second = AvatarPersonality.STOIC;
    public final int[] drives = {50, 50, 50, 50, 50, 50};
    public final float[] needs = {100, 100, 100, 100};
    /** -100 (hates its maker) to 100. */
    public double bond = 20;
    public Grudge grudge = Grudge.NONE;
    /** Seconds its maker was in the world but not with it. */
    public int neglect;
    public boolean hunting, warned;
    /** The order it had when it went off on its own; null = it was not left alone. */
    public AvatarRecords.Order before;

    // its life
    public String homeDim = "";
    public long home, portal, netherPortal, mine;
    public int homeTurn, homeStyle = -1, built, mineTurn, mineFloor, mineAt = -1;
    public String wall = "", frame = "";
    /** What a homestead is made of: wood, walls, stone, roof ({@link AvatarBase}); null = not chosen yet. */
    public String[] palette;
    /** Its home is the base its maker asked for; {@code then} is the order it goes back to when that stands. */
    public boolean wished;
    public AvatarRecords.Order then = AvatarRecords.Order.FOLLOW;
    public boolean garden;
    public float xp;
    public final Map<Goal, Integer> done = new EnumMap<>(Goal.class);
    private final Deque<Goal> lately = new ArrayDeque<>();

    // ------------------------------------------------------------------ birth
    public static AvatarMind roll(RandomGenerator r, String family, String outfit, Collection<String> skills, String weapon, double grudgeChance) {
        AvatarMind m = new AvatarMind();
        AvatarPersonality[] all = AvatarPersonality.values();
        m.first = all[r.nextInt(all.length)];
        do m.second = all[r.nextInt(all.length)]; while (m.second == m.first);
        for (int k = 0; k < m.drives.length; k++) m.drives[k] = 30 + r.nextInt(41);
        m.shape(of(m.first), 1);
        m.shape(of(m.second), 0.5);
        m.shape(race(family), 1);
        m.shape(job(outfit), 1);
        for (String s : skills) m.shape(skill(s), 0.4);
        m.shape(arm(weapon), 0.6);
        for (int k = 0; k < m.drives.length; k++) m.drives[k] = Math.clamp(m.drives[k], 5, 95);
        m.bond = 10 + r.nextInt(31) + (m.is(AvatarPersonality.LOYAL) ? 30 : 0) + (m.is(AvatarPersonality.HEROIC) ? 10 : 0);
        double odds = grudgeChance * (m.is(AvatarPersonality.LOYAL) || m.is(AvatarPersonality.HEROIC) ? 0.3 : m.is(AvatarPersonality.SADISTIC) || m.is(AvatarPersonality.YANDERE) ? 1.8 : 1);
        if (r.nextDouble() < odds) {
            m.grudge = Grudge.values()[1 + r.nextInt(Grudge.values().length - 1)];
            m.bond -= 45;
        }
        return m;
    }

    public boolean is(AvatarPersonality p) { return first == p || second == p; }

    public int drive(Drive d) { return drives[d.ordinal()]; }

    /** Six numbers in the order of {@link Drive}. */
    private void shape(int[] by, double weight) {
        for (int k = 0; k < by.length; k++) drives[k] += (int) Math.round(by[k] * weight);
    }

    private static int[] of(AvatarPersonality p) {
        return switch (p) {                       // bold curious diligent greedy social gentle
            case LOYAL -> new int[]{5, 0, 15, -10, 20, 10};
            case INDEPENDENT -> new int[]{10, 25, 10, 0, -30, 0};
            case AGGRESSIVE -> new int[]{35, 0, -5, 5, -10, -30};
            case MERCHANT -> new int[]{-5, 10, 15, 40, 15, 0};
            case HEROIC -> new int[]{30, 15, 10, -20, 15, 20};
            case TSUNDERE -> new int[]{10, 0, 10, 0, -5, 5};
            case YANDERE -> new int[]{25, -10, 10, 10, 30, -20};
            case LAZY -> new int[]{-10, -15, -40, 0, 5, 10};
            case SCHOLAR -> new int[]{-15, 40, 20, 0, -5, 10};
            case SADISTIC -> new int[]{30, 5, 0, 10, -10, -45};
            case CHUNIBYO -> new int[]{25, 30, -10, 5, 20, 0};
            case GLUTTONOUS -> new int[]{0, 10, 0, 30, 10, 0};
            case COWARDLY -> new int[]{-45, -10, 10, 5, 15, 20};
            case STOIC -> new int[]{10, -5, 25, -10, -20, 0};
        };
    }

    private static int[] race(String family) {
        return switch (family == null ? "" : family) {
            case "GOBLIN" -> new int[]{-5, 10, 5, 15, 15, 0};
            case "ORC" -> new int[]{15, -5, 10, 10, 5, -5};
            case "BEASTFOLK" -> new int[]{20, 15, -5, 0, 5, 0};
            case "LIZARDMAN" -> new int[]{10, 0, 10, 0, 5, 0};
            case "MERFOLK" -> new int[]{-5, 15, 0, 5, 10, 10};
            case "HARPY" -> new int[]{5, 30, -10, 5, 5, 0};
            case "SLIME" -> new int[]{0, 25, 0, 10, 10, 15};
            case "ELF" -> new int[]{-5, 15, 5, -5, -5, 20};
            case "DWARF" -> new int[]{0, 0, 35, 20, 0, 0};
            case "OGRE" -> new int[]{25, 0, 10, 0, 0, -5};
            case "GIANT" -> new int[]{15, -5, 15, 0, 0, 5};
            case "WIGHT" -> new int[]{0, 10, 10, -5, -25, -10};
            case "VAMPIRE" -> new int[]{10, 10, -10, 15, -10, -20};
            case "DAEMON" -> new int[]{20, 15, 0, 25, -5, -25};
            default -> new int[]{0, 10, 5, 5, 10, 5};
        };
    }

    private static int[] job(String outfit) {
        String o = outfit == null ? "" : outfit.toLowerCase(Locale.ROOT);
        if (o.contains("sorcerer") || o.contains("wizard") || o.contains("mage") || o.contains("warlock")) return new int[]{0, 25, 5, 0, -5, 0};
        return switch (o) {
            case "berserker", "fighter", "warrior" -> new int[]{25, 0, 0, 0, 0, -10};
            case "knight", "paladin", "samurai" -> new int[]{15, 0, 15, -10, 0, 5};
            case "assassin", "ninja" -> new int[]{10, 10, 10, 0, -20, -10};
            case "rogue", "thief" -> new int[]{0, 15, -5, 30, 0, -5};
            case "druid" -> new int[]{-5, 10, 10, -10, 0, 30};
            case "archer", "ranger" -> new int[]{0, 25, 5, 0, -5, 0};
            case "cleric", "monk" -> new int[]{0, 0, 10, -20, 10, 25};
            case "bard" -> new int[]{0, 15, -5, 5, 35, 10};
            case "necromancer" -> new int[]{5, 15, 5, 0, -20, -20};
            case "artificer" -> new int[]{-5, 20, 30, 10, 0, 0};
            case "noble coat", "kimono" -> new int[]{0, 0, -10, 15, 15, 0};
            default -> new int[]{0, 0, 0, 0, 0, 0};
        };
    }

    private static int[] skill(String id) {
        String s = id == null ? "" : id;
        if (s.contains("berserk") || s.contains("coercion") || s.contains("strength") || s.contains("haki")) return new int[]{15, 0, 0, 0, 0, -5};
        if (s.contains("sense") || s.contains("sight") || s.contains("eye")) return new int[]{0, 15, 0, 0, 0, 0};
        if (s.contains("thought") || s.contains("sage") || s.contains("analy") || s.contains("research")) return new int[]{-5, 15, 10, 0, 0, 0};
        if (s.contains("regeneration") || s.contains("resistance")) return new int[]{8, 0, 0, 0, 0, 0};
        if (s.contains("gluttony") || s.contains("predator") || s.contains("starved") || s.contains("greed")) return new int[]{10, 0, 0, 25, 0, -10};
        if (s.contains("heal") || s.contains("guard") || s.contains("protect")) return new int[]{0, 0, 5, -5, 5, 20};
        if (s.contains("craft") || s.contains("creator")) return new int[]{0, 5, 20, 0, 0, 0};
        return new int[]{0, 0, 0, 0, 0, 0};
    }

    private static int[] arm(String weapon) {
        String w = weapon == null ? "" : weapon.toLowerCase(Locale.ROOT);
        if (w.contains("staff") || w.contains("wand")) return new int[]{-5, 15, 0, 0, 0, 5};
        if (w.contains("bow")) return new int[]{-5, 15, 0, 0, 0, 0};
        if (w.contains("dagger")) return new int[]{0, 5, 0, 15, -10, 0};
        return w.isEmpty() ? new int[]{0, 0, 0, 0, 0, 0} : new int[]{10, 0, 0, 0, 0, 0};
    }

    // ------------------------------------------------------------------ needs
    /** {@code seconds} of living. {@code body} is its race: the dead and daemons eat little, a slime hardly rests. */
    public void live(float seconds, String family, boolean working, boolean alone) {
        boolean dead = "WIGHT".equals(family), daemon = "DAEMON".equals(family), slime = "SLIME".equals(family);
        float minute = seconds / 60;
        run(Need.FOOD, -minute * (dead ? 0.5f : daemon ? 1.5f : 4) * (is(AvatarPersonality.GLUTTONOUS) ? 1.6f : 1) * (working ? 1.3f : 0.8f));
        run(Need.REST, -minute * (dead || slime ? 0.6f : 2.6f) * (is(AvatarPersonality.LAZY) ? 1.6f : 1) * (working ? 1.2f : 0.7f));
        run(Need.FUN, -minute * (2 + drive(Drive.CURIOUS) / 25f));
        run(Need.COMPANY, alone ? -minute * drive(Drive.SOCIAL) / 20f : minute * 10);
    }

    public void run(Need n, float by) { needs[n.ordinal()] = Math.clamp(needs[n.ordinal()] + by, 0, 100); }

    public float need(Need n) { return needs[n.ordinal()]; }

    /** The need that presses most, or null when all is well. */
    public Need lacking() {
        Need worst = null;
        for (Need n : Need.values()) {
            float line = n == Need.FOOD ? 45 : n == Need.REST ? 20 : 30;
            if (need(n) < line && (worst == null || need(n) < need(worst))) worst = n;
        }
        return worst;
    }

    // ------------------------------------------------------------------ what next
    /** How much it likes a thing, from its drives. About 0 to 2. */
    public double likes(Goal g) {
        double bold = drive(Drive.BOLD) / 50.0, curious = drive(Drive.CURIOUS) / 50.0, busy = drive(Drive.DILIGENT) / 50.0, greedy = drive(Drive.GREEDY) / 50.0, social = drive(Drive.SOCIAL) / 50.0, gentle = drive(Drive.GENTLE) / 50.0;
        return switch (g) {
            case HUNT -> bold * 0.8 + (2 - gentle) * 0.4;
            case MINE -> busy * 0.5 + greedy * 0.5;
            case WOOD, BUILD, CRAFT, STORE -> busy;
            case FARM, FORAGE, HERD -> gentle * 0.6 + busy * 0.4;
            case FISH -> gentle * 0.5 + (2 - busy) * 0.4 + curious * 0.2;
            case COOK -> is(AvatarPersonality.GLUTTONOUS) ? 1.8 : 0.4 + gentle * 0.4;
            case ENCHANT, BREW -> curious * 0.8 + greedy * 0.3;
            case EXPLORE -> curious * 1.2;
            case NETHER -> bold * 0.6 + curious * 0.3 + greedy * 0.2;
            case VISIT -> social * 0.8 + Math.max(0, bond) / 100;
            case EAT, SLEEP -> 1;
        };
    }

    /** What it does next out of what it can do now. {@code want} is how useful each is just now (0 = no reason to). */
    public Goal choose(Map<Goal, Double> want, RandomGenerator r) {
        Need need = lacking();
        Goal best = null;
        double top = 0;
        for (var e : want.entrySet()) {
            if (e.getValue() <= 0) continue;
            Goal g = e.getKey();
            double score = e.getValue() * (0.3 + likes(g)) * (0.75 + r.nextDouble() * 0.5);
            int again = 0;
            for (Goal l : lately) if (l == g) again++;
            score *= Math.pow(0.7, again);                                       // nobody likes the same work all day
            if (need != null && serves(g, need)) score *= 4;
            if (score > top) { top = score; best = g; }
        }
        if (best != null) {
            lately.addLast(best);
            if (lately.size() > 4) lately.removeFirst();
        }
        return best;
    }

    static boolean serves(Goal g, Need n) {
        return switch (n) {
            case FOOD -> g == Goal.EAT || g == Goal.COOK || g == Goal.HUNT || g == Goal.FARM || g == Goal.FISH || g == Goal.FORAGE;
            case REST -> g == Goal.SLEEP;
            case FUN -> g == Goal.EXPLORE || g == Goal.FISH || g == Goal.HUNT || g == Goal.NETHER || g == Goal.ENCHANT || g == Goal.BREW;
            case COMPANY -> g == Goal.VISIT;
        };
    }

    /** Health share at which it breaks off a fight and runs: a coward early, a berserk never. */
    public double fleesAt() {
        return is(AvatarPersonality.AGGRESSIVE) && drive(Drive.BOLD) > 70 ? 0 : Math.max(0, 0.55 - drive(Drive.BOLD) / 180.0);
    }

    public boolean aggressive() { return is(AvatarPersonality.AGGRESSIVE) || is(AvatarPersonality.SADISTIC) || drive(Drive.BOLD) >= 80; }

    private static final int[][] LIKES = {{AvatarHouse.CABIN, AvatarHouse.LODGE, AvatarHouse.STILTS, AvatarHouse.BURROW}, {AvatarHouse.LONGHOUSE, AvatarHouse.TOWN, AvatarHouse.WINDMILL},
            {AvatarHouse.TOWER, AvatarHouse.WINDMILL}, {AvatarHouse.KEEP, AvatarHouse.TOWN}, {AvatarHouse.PAVILION, AvatarHouse.PAGODA}};

    /** The way of building it likes: an {@link AvatarHouse} design out of those that suit its people and calling, by its nature. */
    public int taste(String family, String outfit) {
        int[] all = LIKES[calling(family, outfit)];
        int own = 0;
        for (Drive d : Drive.values()) own += drive(d);
        return all[Math.floorMod(own, all.length)];
    }

    private int calling(String family, String outfit) {
        String o = outfit == null ? "" : outfit.toLowerCase(Locale.ROOT);
        if (o.contains("sorcerer") || o.contains("wizard") || o.contains("mage") || o.contains("warlock") || o.equals("necromancer")) return AvatarHouse.TOWER;
        if ("DWARF".equals(family) || "GIANT".equals(family) || "WIGHT".equals(family) || o.equals("knight") || o.equals("paladin")) return AvatarHouse.KEEP;
        if (o.equals("samurai") || o.equals("kimono") || o.equals("ninja") || o.equals("monk") || "OGRE".equals(family)) return AvatarHouse.PAVILION;
        return drive(Drive.GREEDY) + drive(Drive.SOCIAL) > 115 ? AvatarHouse.LONGHOUSE : AvatarHouse.CABIN;
    }

    // ------------------------------------------------------------------ its maker
    /** {@code seconds} spent near its maker, or apart while the maker is in the world. */
    public void together(int seconds, boolean near) {
        if (near) {
            neglect = Math.max(0, neglect - seconds * 3);
            bond = Math.min(grudge == Grudge.NONE ? 100 : 40, bond + seconds / 120.0);
        } else {
            neglect += seconds;
            double sting = grudge != Grudge.NONE ? 1.6 : is(AvatarPersonality.LOYAL) ? 0.05 : is(AvatarPersonality.INDEPENDENT) ? 0.1 : 0.3;
            bond = Math.max(-100, bond - seconds / 60.0 * sting);
        }
    }

    /** Would it turn on its maker now? Only one that held something against them from the start, and only after a very long time alone. */
    public boolean turns(int minutes) {
        return !hunting && grudge != Grudge.NONE && bond <= -40 && neglect >= minutes * 60;
    }

    public void please(double by) {
        bond = Math.min(100, bond + by);
        if (bond >= 0) { hunting = false; warned = false; }
    }

    public String feeling() { return hunting ? "hunts you" : bond <= -40 ? "hates you" : bond < 0 ? "dislikes you" : bond < 30 ? "is unsure of you" : bond < 70 ? "likes you" : "is devoted to you"; }

    public void count(Goal g) { done.merge(g, 1, Integer::sum); }

    public int level() { return (int) Math.sqrt(xp / 6); }

    public boolean hasHome() { return homeStyle >= 0 && !homeDim.isEmpty(); }

    // ------------------------------------------------------------------ saved
    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("first", first.name());
        t.putString("second", second.name());
        t.putIntArray("drives", drives);
        t.putIntArray("needs", new int[]{(int) needs[0], (int) needs[1], (int) needs[2], (int) needs[3]});
        t.putDouble("bond", bond);
        t.putString("grudge", grudge.name());
        t.putInt("neglect", neglect);
        t.putBoolean("hunting", hunting);
        t.putBoolean("warned", warned);
        if (before != null) t.putString("before", before.name());
        t.putString("homeDim", homeDim);
        t.putLong("home", home);
        t.putLong("portal", portal);
        t.putLong("netherPortal", netherPortal);
        t.putLong("mine", mine);
        t.putInt("mineTurn", mineTurn);
        t.putInt("mineFloor", mineFloor);
        t.putInt("mineAt", mineAt);
        t.putInt("homeTurn", homeTurn);
        t.putInt("homeStyle", homeStyle);
        t.putInt("built", built);
        t.putString("wall", wall);
        t.putString("frame", frame);
        if (palette != null) t.putString("palette", String.join("|", palette));
        t.putBoolean("wished", wished);
        t.putString("then", then.name());
        t.putBoolean("garden", garden);
        t.putFloat("xp", xp);
        CompoundTag d = new CompoundTag();
        done.forEach((g, n) -> d.putInt(g.name(), n));
        t.put("done", d);
        return t;
    }

    public static AvatarMind load(CompoundTag t) {
        AvatarMind m = new AvatarMind();
        AvatarPersonality a = AvatarPersonality.byName(t.getString("first")), b = AvatarPersonality.byName(t.getString("second"));
        if (a != null) m.first = a;
        if (b != null) m.second = b;
        int[] drives = t.getIntArray("drives"), needs = t.getIntArray("needs");
        for (int k = 0; k < Math.min(drives.length, 6); k++) m.drives[k] = Math.clamp(drives[k], 0, 100);
        for (int k = 0; k < Math.min(needs.length, 4); k++) m.needs[k] = Math.clamp(needs[k], 0, 100);
        m.bond = Math.clamp(t.getDouble("bond"), -100, 100);
        m.grudge = Arrays.stream(Grudge.values()).filter(g -> g.name().equals(t.getString("grudge"))).findFirst().orElse(Grudge.NONE);
        m.neglect = t.getInt("neglect");
        m.hunting = t.getBoolean("hunting");
        m.warned = t.getBoolean("warned");
        if (t.contains("before")) m.before = AvatarRecords.Order.of(t.getString("before"));
        m.homeDim = t.getString("homeDim");
        m.home = t.getLong("home");
        m.portal = t.getLong("portal");
        m.netherPortal = t.getLong("netherPortal");
        m.mine = t.getLong("mine");
        m.mineTurn = t.getInt("mineTurn");
        m.mineFloor = t.getInt("mineFloor");
        m.mineAt = t.contains("mineAt") ? t.getInt("mineAt") : -1;
        m.homeTurn = t.getInt("homeTurn");
        m.homeStyle = t.contains("homeStyle") ? t.getInt("homeStyle") : -1;
        m.built = t.getInt("built");
        m.wall = t.getString("wall");
        m.frame = t.getString("frame");
        String[] palette = t.getString("palette").split("\\|");
        if (palette.length == 4 && Arrays.stream(palette).allMatch(p -> net.minecraft.resources.ResourceLocation.tryParse(p) != null)) m.palette = palette;
        m.wished = t.getBoolean("wished");
        m.then = AvatarRecords.Order.of(t.getString("then"));
        m.garden = t.getBoolean("garden");
        m.xp = t.getFloat("xp");
        CompoundTag d = t.getCompound("done");
        for (Goal g : Goal.values()) if (d.contains(g.name())) m.done.put(g, d.getInt(g.name()));
        return m;
    }

    // ------------------------------------------------------------------ a name of its own
    private static final String[][] SOUNDS = {
            {"Ka", "Ren", "Ai", "Shin", "Yo", "Ha", "Mi", "Ta", "Nao", "Su", "Ei", "Ko"}, {"ri", "ko", "ma", "ne", "ya", "to", "ra", "shi", "mi", "na"}, {"", "", "n", "ka", "ro", "ki", "ta", "ne"},
            {"Gor", "Rag", "Mok", "Bur", "Dag", "Kru", "Zug", "Tor", "Hak", "Vor"}, {"a", "o", "u", "ba", "ga", "ru", "zo"}, {"k", "sh", "g", "mar", "tan", "dur", "rok", "n"},
            {"Ael", "Lua", "Sere", "Ily", "Thal", "Eri", "Nae", "Vey", "Syl", "Ori"}, {"la", "ri", "ne", "thi", "va", "lia", "ra"}, {"", "s", "n", "el", "th", "wen", "ne"},
            {"Mor", "Vel", "Zae", "Noc", "Bal", "Rav", "Ash", "Xan", "Lil", "Cor"}, {"a", "ze", "ri", "tha", "vi", "lo", "mo"}, {"th", "s", "x", "ne", "dris", "gor", "ria"}};

    /** A short name in the manner of its race, not one of {@code taken}. */
    public static String name(RandomGenerator r, String family, Collection<String> taken) {
        int set = switch (family == null ? "" : family) {
            case "ORC", "GOBLIN", "GIANT", "DWARF", "LIZARDMAN" -> 1;
            case "ELF", "HARPY", "MERFOLK", "SLIME" -> 2;
            case "WIGHT", "VAMPIRE", "DAEMON" -> 3;
            default -> 0;
        };
        String name = "";
        for (int k = 0; k < 40; k++) {
            name = SOUNDS[set * 3][r.nextInt(SOUNDS[set * 3].length)] + SOUNDS[set * 3 + 1][r.nextInt(SOUNDS[set * 3 + 1].length)] + SOUNDS[set * 3 + 2][r.nextInt(SOUNDS[set * 3 + 2].length)];
            if (!taken.contains(name)) return name;
        }
        return name + " " + (taken.size() + 1);
    }
}

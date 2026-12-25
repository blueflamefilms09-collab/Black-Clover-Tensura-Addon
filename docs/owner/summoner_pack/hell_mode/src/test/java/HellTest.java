import com.google.gson.JsonParser;
import com.newuniverse.nusmp.skillshop.SkillPool;
import com.newuniverse.nusmp.skill.summon.hell.*;
import java.nio.file.*;
import java.util.*;

/** Plain test without Minecraft: java HellTest [skill_shop/rules.json] [list of all skill ids, one per line] */
public final class HellTest {
    static void ok(boolean b, String s) { if (!b) throw new AssertionError(s); }
    public static void main(String[] a) throws Exception {
        double g = 0, w = 0; for (int l = 1; l <= 5000; l++) { ok(HellRules.growth(l) >= g && HellRules.power(l) > w && HellRules.need(l + 1) > HellRules.need(l), "always up " + l); g = HellRules.growth(l); w = HellRules.power(l); }
        ok(Math.abs(HellRules.growth(1) - .2) < 1e-9 && Math.abs(HellRules.growth(100) - 1.5) < 1e-9 && HellRules.growth(0) > 0, "growth"); ok(Math.abs(HellRules.power(100) - HellRules.power(101)) < .01, "no jump at 100");
        HellRules.State s = new HellRules.State(1, 0); double all = 0; for (int l = 1; l < 100; l++) all += HellRules.need(l); s = HellRules.add(s, all + 1e-6); ok(s.level() == 100, "level 100 but " + s); ok(HellRules.add(s, Double.NaN).equals(s) && HellRules.add(s, -5).equals(s), "bad points");
        ok(HellRules.points(0, 5, true) == 0 && HellRules.points(1e9, 1, false) == 50 && HellRules.points(1, 1e9, false) == .5, "points"); ok(HellRules.startLevel(0, false) == 1 && HellRules.startLevel(1, true) == 100, "start");
        for (int l : new int[]{1, 10, 25, 50, 73, 75, 100, 200, 1000}) System.out.printf(Locale.ROOT, "level %d: growth %.0f%%, followers %.0f%%, next level %.0f points%n", l, 100 * HellRules.growth(l), 100 * HellRules.power(l), HellRules.need(l)); System.out.printf("points to level 100: %.0f%n", all);
        UUID me = new UUID(0, 1), friend = new UUID(0, 2), other = new UUID(0, 3); java.util.function.Predicate<UUID> team = friend::equals; var T = BookViewers.Who.TEAM;
        ok(BookViewers.may(me, me, BookViewers.Who.OWNER, team) && BookViewers.may(me, friend, T, team) && !BookViewers.may(me, other, T, team) && !BookViewers.may(me, friend, BookViewers.Who.OWNER, team) && BookViewers.may(me, other, BookViewers.Who.EVERYONE, team), "viewers");
        SkillPool r = SkillPool.read(JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject()); Set<String> ids = new HashSet<>(); for (String x : Files.readAllLines(Path.of(a[1]))) if (!x.isBlank()) ids.add(x.strip());
        List<String> now = r.forSale(ids); ids.add("skill_of_tomorrow"); List<String> sale = r.forSale(ids);
        ok(sale.contains("skill_of_tomorrow") && sale.contains("summoner") && sale.contains("book_maker") && !sale.contains("all_fiction") && !sale.contains("lord_of_summons") && !sale.contains("ki") && sale.stream().noneMatch(x -> x.startsWith("grimoire_")), "for sale " + sale);
        ok(r.mayBuy("summoner", ids, Set.of()) && !r.mayBuy("summoner", ids, Set.of("summoner")) && !r.mayBuy("summoner", ids, Set.of("lord_of_summons")) && !r.mayBuy("ki", ids, Set.of()) && !r.mayBuy("not_a_skill", ids, Set.of()), "buying");
        System.out.println(ids.size() - 1 + " skills in the mod, " + now.size() + " for sale: " + now); System.out.println("ALL OK");
    }
}

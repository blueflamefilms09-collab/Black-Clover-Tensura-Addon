package com.newuniverse.nusmp.skill.pact;

import java.util.List;
import java.util.function.Function;

/** The one honest sentence about a deal ("Flex gives you Spearhead for ever. You give Flex 5 % health for 10 days."). Pure text, English fallback; the screens translate the pieces by lang keys where they have them. */
public final class PactWords {
    private PactWords() {}

    public static String duration(long hours) {
        if (hours <= 0) return "for ever";
        if (hours % 24 == 0) { long d = hours / 24; return "for " + d + (d == 1 ? " day" : " days"); }
        return "for " + hours + (hours == 1 ? " hour" : " hours");
    }

    /** nameOf turns an item or skill id into the name the player sees. */
    public static String good(PactGood g, Function<String, String> nameOf) {
        String n = nameOf == null ? g.id() : nameOf.apply(g.id());
        return switch (g.kind()) {
            case ITEM -> (int) g.amount() + " x " + n;
            case ATTRIBUTE -> trim(g.amount()) + " % " + attrName(g.id()) + " " + duration(g.hours());
            case SKILL -> n + switch (g.how()) {
                case GIVE -> " for ever";
                case LEND -> " (lent " + duration(g.hours()) + ")";
                case COPY -> " (a copy " + duration(g.hours()) + ")";
            };
            case DEAL_POWER -> trim(g.amount()) + " % of the power from deals";
        };
    }

    public static String attrName(String id) {
        return switch (id) {
            case "health" -> "health";
            case "armor" -> "armour";
            case "toughness" -> "toughness";
            case "attack" -> "attack";
            case "speed" -> "speed";
            case "luck" -> "luck";
            case "magicule" -> "magicule";
            case "aura" -> "aura";
            case "magicule_regen" -> "magicule recovery";
            case "aura_regen" -> "aura recovery";
            case "magic_defence" -> "magic defence";
            case "spiritual_health" -> "spiritual health";
            default -> id;
        };
    }

    private static String trim(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10) / 10.0); }

    private static String list(List<PactGood> gs, Function<String, String> nameOf) {
        if (gs.isEmpty()) return "nothing";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < gs.size(); i++) {
            if (i > 0) sb.append(i == gs.size() - 1 ? " and " : ", ");
            sb.append(good(gs.get(i), nameOf));
        }
        return sb.toString();
    }

    /** From the partner's side: "Flex gives you ... You give Flex ...". */
    public static String sentence(PactDeal d, Function<String, String> nameOf) {
        String maker = d.makerName.isEmpty() ? "The maker" : d.makerName;
        return maker + " gives you " + list(d.targetGets, nameOf) + ". You give " + maker + " " + list(d.targetGives, nameOf) + ".";
    }
}

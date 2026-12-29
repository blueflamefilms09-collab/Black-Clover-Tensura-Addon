package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactNet;
import com.newuniverse.nusmp.skill.pact.PactPower;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Silver Tongue (Unique) and, as its subclass, Mephisto, Maestro of Bargains (Ultimate, class GOD): a Deal Maker in the way of the typical Deal Maker skill, with a contract book that goes from hand to hand
 * (docs/owner/silver_tongue_pack/SILVER_TONGUE.md). The server decides everything: the skill only asks {@link PactNet} to open the page; the rules are in {@code skill/pact}. Modes (append-only): 0 Make a Deal,
 * 1 Contract Book, 2 End a Deal, 3 Storage. The extra powers are appended after them in later steps and only listed while the SERVER setting pactTricks is on. With silverTongue off every mode says so and does nothing.
 */
public class SilverTongueSkill extends NUSkill implements io.github.manasmods.tensura.ability.subclass.ISpatialStorage {
    static final SkillText TEXT = SkillText.of("silver_tongue", "Silver Tongue",
            "Unique. A deal maker: write a contract book (Make a Deal), hand it to somebody, and when they sign, everything in it changes hands at once. Contract Book lists your deals, End a Deal ends the ones with a way out, Storage keeps what waits for you. The more deals you keep, the stronger you are.");

    public static final int DEAL = 0, BOOK = 1, END = 2, STORAGE = 3;

    public SilverTongueSkill() { this(SkillType.UNIQUE, TEXT, false); }

    protected SilverTongueSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    /** True for Mephisto: the pages, the books and the limits of the second stage. */
    public boolean second() { return ultimate; }

    /** Mode order (append only): 0-3 the deal modes; Mephisto 4 Enter Mind; then the powers that are built and switched on. */
    private java.util.List<PactPower> powers() {
        java.util.List<PactPower> out = new java.util.ArrayList<>();
        for (PactPower p : PactPower.of(ultimate)) if (PactMephisto.built(p)) out.add(p);
        return out;
    }

    private int first() { return ultimate ? 5 : 4; }

    @Override public int getModes(ManasSkillInstance instance) { return PactConfig.tricks() ? first() + powers().size() : first(); }

    @Override
    public int getMaxMastery() { return ultimate ? super.getMaxMastery() : 1000; }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        if (ultimate && mode == 4) return "silver_tongue.enter_mind";
        if (mode >= first() && mode - first() < powers().size()) return "silver_tongue." + powers().get(mode - first()).id;
        return "silver_tongue." + switch (mode) {
            case BOOK -> "contract_book";
            case END -> "end_deal";
            case STORAGE -> "storage";
            default -> "deal_creation";
        };
    }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
        if (ultimate && mode == 4) return SkillMsg.mode("silver_tongue.enter_mind", "Enter Mind");
        if (mode >= first() && mode - first() < powers().size()) { String id = powers().get(mode - first()).id; return SkillMsg.mode("silver_tongue." + id, java.util.Arrays.stream(id.split("_")).map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1)).collect(java.util.stream.Collectors.joining(" "))); }
        return switch (mode) {
            case BOOK -> SkillMsg.mode("silver_tongue.contract_book", "Contract Book");
            case END -> SkillMsg.mode("silver_tongue.end_deal", "End a Deal");
            case STORAGE -> SkillMsg.mode("silver_tongue.storage", "Storage");
            default -> SkillMsg.mode("silver_tongue.deal_creation", "Make a Deal");
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!PactConfig.enabled()) {
            p.displayClientMessage(SkillMsg.t("pact.off", "Silver Tongue is switched off on this server."), true);
            return;
        }
        if (ultimate && mode == 4) {
            if (inst0(instance, p) && PactMephisto.enterMind(p)) { PactFight.stamp(instance, mode, 2400, 10_000, p); }
            return;
        }
        if (mode >= first() && mode - first() < powers().size()) { PactFight.cast(p, instance, powers().get(mode - first()), mode, ultimate); return; }
        PactNet.open(p, mode, ultimate);
    }

    private static boolean inst0(ManasSkillInstance i, ServerPlayer p) { return !i.onCoolDown(4); }

    /** Mephisto: the second stage. */
    public static final class Mephisto extends SilverTongueSkill {
        static final SkillText MEPHISTO_TEXT = SkillText.of("mephisto", "Mephisto, Maestro of Bargains",
                "Ultimate. Silver Tongue evolved. Deals on a black contract book, 200 running deals, a bigger storage, and a tenfold stronger deal maker.");

        public Mephisto() { super(SkillType.ULTIMATE, MEPHISTO_TEXT, true); }

        @Override public UltimateClass ultimateClass() { return UltimateClass.GOD; }
    }

    /** Storage like the Predator's (owner): Tensura's own spatial storage, see {@link PactSpatial}. */
    @Override
    public io.github.manasmods.tensura.menu.container.SpatialStorageContainer getSpatialStorage(ManasSkillInstance instance, net.minecraft.core.HolderLookup.Provider registries) {
        return com.newuniverse.nusmp.skill.pact.PactSpatial.container(instance, registries, ultimate);
    }
}

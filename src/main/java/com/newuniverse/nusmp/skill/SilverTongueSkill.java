package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactNet;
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
public class SilverTongueSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("silver_tongue", "Silver Tongue",
            "Unique. A deal maker: write a contract book (Make a Deal), hand it to somebody, and when they sign, everything in it changes hands at once. Contract Book lists your deals, End a Deal ends the ones with a way out, Storage keeps what waits for you. The more deals you keep, the stronger you are.");

    public static final int DEAL = 0, BOOK = 1, END = 2, STORAGE = 3;

    public SilverTongueSkill() { this(SkillType.UNIQUE, TEXT, false); }

    protected SilverTongueSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    /** True for Mephisto: the pages, the books and the limits of the second stage. */
    public boolean second() { return ultimate; }

    @Override public int getModes(ManasSkillInstance instance) { return 4; }

    @Override
    public int getMaxMastery() { return ultimate ? super.getMaxMastery() : 1000; }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return "silver_tongue." + switch (mode) {
            case BOOK -> "contract_book";
            case END -> "end_deal";
            case STORAGE -> "storage";
            default -> "deal_creation";
        };
    }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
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
        PactNet.open(p, mode, ultimate);
    }

    /** Mephisto: the second stage. */
    public static final class Mephisto extends SilverTongueSkill {
        static final SkillText MEPHISTO_TEXT = SkillText.of("mephisto", "Mephisto, Maestro of Bargains",
                "Ultimate. Silver Tongue evolved. Deals on a black contract book, 200 running deals, a bigger storage, and a tenfold stronger deal maker.");

        public Mephisto() { super(SkillType.ULTIMATE, MEPHISTO_TEXT, true); }

        @Override public UltimateClass ultimateClass() { return UltimateClass.GOD; }
    }
}

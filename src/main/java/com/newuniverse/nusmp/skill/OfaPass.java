package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaBoot;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Who holds One For All (one at a time unless the game rule says otherwise), how it is got (a boss's 1% Strand of Hair), passed on, and Hold Together. */
public final class OfaPass {
    private OfaPass() {}

    private static final long DAY = 86_400_000L, AWAY = 14 * DAY;
    /** Pending offers: friend -> giver and when it lapses. */
    private static final Map<UUID, Offer> OFFERS = new HashMap<>();
    private record Offer(UUID from, long until) {}

    static final class Data extends SavedData {
        UUID holder;
        long seen, passed;
        int past;

        static Data get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null), "nusmp_one_for_all");
        }

        private static Data load(CompoundTag tag, HolderLookup.Provider provider) {
            Data d = new Data();
            if (tag.hasUUID("Holder")) d.holder = tag.getUUID("Holder");
            d.seen = tag.getLong("Seen");
            d.passed = tag.getLong("Passed");
            d.past = tag.getInt("Past");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
            if (holder != null) tag.putUUID("Holder", holder);
            tag.putLong("Seen", seen);
            tag.putLong("Passed", passed);
            tag.putInt("Past", past);
            return tag;
        }
    }

    /** +2% damage for each past holder, 8 at most. */
    static double legacy(ServerPlayer p) { return 1 + 0.02 * Math.min(8, Data.get(p.getServer()).past); }

    /** True when someone may still come to hold it. */
    public static boolean free(MinecraftServer server) {
        if (!NUGameRules.ofaOneHolder(server.overworld())) return true;
        Data d = Data.get(server);
        return d.holder == null || System.currentTimeMillis() - d.seen > AWAY;
    }

    private static void holds(ServerPlayer p) {
        Data d = Data.get(p.getServer());
        d.holder = p.getUUID();
        d.seen = System.currentTimeMillis();
        d.setDirty();
    }

    /** Once every 30 s from each player: keeps the record true (also after an admin grant or removal). */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % 20 == 0) LastEmbersSkill.expire(p);
        if (p.tickCount % 600 != 20) return;
        Data d = Data.get(p.getServer());
        if (OneForAllSkill.of(p) != null) holds(p);
        else if (p.getUUID().equals(d.holder)) { d.holder = null; d.setDirty(); }
    }

    /** Gives the first skill at 0% mastery. False when it cannot be learned. */
    public static boolean grant(ServerPlayer p) {
        if (OneForAllSkill.of(p) != null) return false;
        var skills = SkillAPI.getSkillsFrom(p);
        if (!skills.learnSkill(NUSkills.ONE_FOR_ALL.get().createDefaultInstance(), Component.empty())) return false;
        skills.getSkill(NUSkills.LAST_EMBERS.getId()).ifPresent(i -> skills.forgetSkill(i.getSkillId()));
        holds(p);
        return true;
    }

    /** The Strand of Hair was eaten. */
    public static boolean eat(ServerPlayer p) {
        if (OneForAllSkill.of(p) != null || !free(p.getServer()) || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) {
            SkillUtil.fail(p, SkillMsg.t("ofa.hair_no", "Nothing happens. Someone already holds it."));
            return false;
        }
        if (!grant(p)) return false;
        NusmpEvents.fire(p, "ofa.deed", "hair");
        return true;
    }

    /** Any boss drops the hair at 1%, only while nobody holds the skill. */
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !BalanceLaw.isBoss(e.getEntity()) || p.getRandom().nextFloat() >= 0.01f || !free(p.getServer())
                || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) return;
        var at = e.getEntity().position();
        p.level().addFreshEntity(new ItemEntity(p.level(), at.x, at.y + 0.5, at.z, new ItemStack(OfaBoot.STRAND_OF_HAIR.get())));
    }

    /** {@code /ofa pass <friend>}: only from 100% mastery (or evolved), once a day, the friend must say yes. */
    public static int offer(ServerPlayer from, ServerPlayer to) {
        ManasSkillInstance i = OneForAllSkill.of(from);
        if (i == null || from == to || !OneForAllSkill.evolved(i) && NUSkill.masteryFrac(i) < 1.0) { SkillUtil.fail(from, SkillMsg.t("ofa.pass_master", "You can pass it on at 100%% mastery.")); return 0; }
        if (OneForAllSkill.of(to) != null || from.level() != to.level() || from.distanceTo(to) > 8) { SkillUtil.fail(from, SkillMsg.t("ofa.pass_near", "Your friend must be within 8 blocks and not hold it.")); return 0; }
        if (System.currentTimeMillis() - Data.get(from.getServer()).passed < DAY) { SkillUtil.fail(from, SkillMsg.t("ofa.pass_day", "It was passed on less than a day ago.")); return 0; }
        OFFERS.put(to.getUUID(), new Offer(from.getUUID(), from.level().getGameTime() + 600));
        to.sendSystemMessage(SkillMsg.t("ofa.pass_offer", "%s offers you One For All. Type /ofa accept within 30 seconds.", from.getName()));
        from.sendSystemMessage(SkillMsg.t("ofa.pass_sent", "Offered. You will keep only the Last Embers."));
        return 1;
    }

    public static int accept(ServerPlayer to) {
        Offer o = OFFERS.remove(to.getUUID());
        ServerPlayer from = o == null ? null : to.getServer().getPlayerList().getPlayer(o.from);
        ManasSkillInstance old = from == null ? null : OneForAllSkill.of(from);
        if (old == null || to.level().getGameTime() > o.until || from.level() != to.level() || from.distanceTo(to) > 8) { SkillUtil.fail(to, SkillMsg.t("ofa.pass_gone", "There is no offer to accept.")); return 0; }
        int embers = Math.max(1, Math.round(OneForAllSkill.safe(old) * 0.75f));
        if (!grant(to)) return 0;
        var skills = SkillAPI.getSkillsFrom(from);
        skills.forgetSkill(old.getSkillId());
        var left = NUSkills.LAST_EMBERS.get().createDefaultInstance();
        LastEmbersSkill.start(left, embers);
        skills.learnSkill(left, Component.empty());
        Data d = Data.get(to.getServer());
        d.past++;
        d.passed = System.currentTimeMillis();
        holds(to);
        NusmpEvents.fire(from, "ofa.deed", "passed");
        NusmpEvents.fire(to, "ofa.deed", "handed");
        return 1;
    }

    /** Hold Together (from 40%): under 30% health, 12 s of 20% less damage and no slows; rests 90 s. Never heals. */
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getHealth() - e.getAmount() > p.getMaxHealth() * 0.3f) return;
        CompoundTag d = p.getPersistentData();
        long now = p.level().getGameTime(), rest = d.getLong("nusmp_ofa_together_rest");
        boolean running = now < d.getLong("nusmp_ofa_together") && d.getLong("nusmp_ofa_together") - now <= 240;
        if (!running) {
            var i = OneForAllSkill.of(p);
            if (i == null || OneForAllSkill.grown(i) < 0.40 || rest > now && rest - now <= 1800 || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) return;
            d.putLong("nusmp_ofa_together", now + 240);
            d.putLong("nusmp_ofa_together_rest", now + 1800);
            p.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
            SkillUtil.actionbar(p, SkillMsg.t("ofa.together", "Hold Together!"));
        }
        e.setAmount(e.getAmount() * 0.8f);
    }
}

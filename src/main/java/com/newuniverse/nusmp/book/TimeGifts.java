package com.newuniverse.nusmp.book;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.book.TimeRules.Gift;
import com.newuniverse.nusmp.book.ext.AttributeEvents;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Time Magic (owner, 2026-12-29): the buff pages are gifts that stay (minutes at first, always with full mastery), Chrono Anastasis takes back the blows that would hit its caster and can give them to
 * everyone around, and a time mage's hit sometimes steals two seconds. Settings: {@code serverconfig/anime_multiverse/time-magic-server.toml}.
 *
 * <p>Cost: once a second three effects per time mage; a hit costs one random number, and the skill look-up only when it comes up. No entities, no block scans; a return draws at most ten swords.
 */
public final class TimeGifts {
    private TimeGifts() {}

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue GIFTS, WARD;
    private static final ModConfigSpec.IntValue GIFT_SECONDS, STEAL_SECONDS, STEAL_REST;
    private static final ModConfigSpec.DoubleValue STEAL_CHANCE;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("timeMagic");
        GIFTS = b.comment("Time Acceleration, Borrowed Future and Borrowed Second are passives: they last giftSeconds, and always with full mastery (casting the page then switches it off and on). false = the short buffs from before.")
                .define("gifts", true);
        GIFT_SECONDS = b.comment("Seconds a gift lasts before full mastery.").defineInRange("giftSeconds", 300, 1, 86400);
        WARD = b.comment("Chrono Anastasis also takes back the blows that would hit its caster, and gives them to the foes around when the page is cast again. false = only the turning back of the area.")
                .define("anastasisWard", true);
        STEAL_CHANCE = b.comment("Chance of a time mage's hit to steal time. 0 = never.").defineInRange("stealChance", 0.15, 0, 1);
        STEAL_SECONDS = b.comment("Seconds that are stolen.").defineInRange("stealSeconds", 2, 1, 60);
        STEAL_REST = b.comment("Seconds until the same foe can be robbed again.").defineInRange("stealRestSeconds", 10, 0, 3600);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/time-magic-server.toml");
        AttributeEvents.incoming(TimeGifts::onIncoming);
        AttributeEvents.damaged(TimeGifts::onDamaged);
        SelfTests.register("timemagic.gifts", TimeGifts::giftTest);
        SelfTests.register("timemagic.ward", TimeGifts::wardTest);
        SelfTests.register("timemagic.steal", TimeGifts::stealTest);
    }

    static Optional<ManasSkillInstance> time(ServerPlayer p) { return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.BOOK_TIME.getId()); }

    // ---------------------------------------------------------------- the gifts
    private static final String OFF = "GiftsOff";

    static boolean active(ManasSkillInstance i, ServerPlayer p, Gift g) {
        CompoundTag t = i.getOrCreateTag();
        return read(GIFTS) && TimeRules.active(i.isMastered(p), (t.getInt(OFF) & g.bit()) != 0, t.getLong(g.key()), p.level().getGameTime());
    }

    /** The page of a gift was cast: it starts, or with full mastery it goes off and on. False = the settings want the old buff. */
    static boolean cast(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, Gift g) {
        if (!read(GIFTS)) return false;
        CompoundTag t = i.getOrCreateTag();
        String key = "anime_multiverse.time_gift.";
        if (i.isMastered(p)) {
            t.putInt(OFF, t.getInt(OFF) ^ g.bit());
            boolean on = active(i, p, g);
            tell(p, Component.translatable(key + (on ? "on" : "off"), name(g)));
            if (!on) return true;
        } else {
            t.putLong(g.key(), p.level().getGameTime() + read(GIFT_SECONDS) * 20L);
            tell(p, Component.translatable(key + "for", name(g), read(GIFT_SECONDS) / 60, read(GIFT_SECONDS) % 60));
        }
        b.castCircle(p, 0.8f);
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.TIME_ACCEL, p, p.position().add(0, 1, 0), 0, 40, 1.0f);
        run(i, p, g);
        return true;
    }

    /** For the page in {@code pages15.Batch6}. */
    public static boolean borrowedSecond(GrimoireBook b, ManasSkillInstance i, ServerPlayer p) { return cast(b, i, p, Gift.SECOND); }

    private static Component name(Gift g) { return Component.translatable("anime_multiverse.time_gift." + g.page); }

    private static void tell(ServerPlayer p, Component c) { p.displayClientMessage(c.copy().withStyle(ChatFormatting.GOLD), true); }

    /** Every tick of a player with Time Magic (TimeBook.onTick). */
    static void tick(ManasSkillInstance i, ServerPlayer p) {
        if (p.tickCount % 20 == 0) for (Gift g : Gift.values()) if (active(i, p, g)) run(i, p, g);
        if (p.tickCount % (i.isMastered(p) ? TimeRules.SECOND_EVERY_MASTERED : TimeRules.SECOND_EVERY) == 0 && active(i, p, Gift.SECOND)) {
            hurry(p, 1);
            if (p.getHealth() < p.getMaxHealth()) BalanceLaw.heal(p, i.isMastered(p) ? 2f : 1f);
        }
    }

    private static void run(ManasSkillInstance i, ServerPlayer p, Gift g) {
        int more = i.isMastered(p) ? 1 : 0;
        switch (g) {
            case ACCELERATION -> { lend(p, MobEffects.MOVEMENT_SPEED, 1 + more); lend(p, MobEffects.DIG_SPEED, 1 + more); }
            case FUTURE -> lend(p, MobEffects.DAMAGE_BOOST, more);      // and the blows it sees coming: onIncoming
            case SECOND -> { }                                        // every few seconds: tick
        }
    }

    private static void lend(ServerPlayer p, Holder<MobEffect> e, int level) { p.addEffect(new MobEffectInstance(e, 50, level, true, false, true)); }

    /** Every cooldown of the player's grimoires runs {@code seconds} further. The Ultimate keeps its own clock. */
    private static void hurry(ServerPlayer p, int seconds) {
        for (ManasSkillInstance s : new ArrayList<>(SkillAPI.getSkillsFrom(p).getLearnedSkills())) {
            if (!(s.getSkill() instanceof GrimoireBook b)) continue;
            List<BookPage> pages = b.pages();
            boolean any = false;
            for (int m = 0; m < pages.size(); m++) {
                int cd = s.getCoolDown(m);
                if (cd <= 0 || pages.get(m).id().startsWith("ultimate_")) continue;
                s.setCoolDown(TimeRules.sooner(cd, seconds), m);
                any = true;
            }
            if (any) s.markDirty();
        }
    }

    private static void delay(ServerPlayer p, int seconds) {
        for (ManasSkillInstance s : new ArrayList<>(SkillAPI.getSkillsFrom(p).getLearnedSkills())) {
            boolean any = false;
            for (int m = 0; m < Math.max(1, s.getModes()); m++) {
                int cd = s.getCoolDown(m);
                if (cd <= 0) continue;
                s.setCoolDown(TimeRules.later(cd, seconds), m);
                any = true;
            }
            if (any) s.markDirty();
        }
    }

    // ---------------------------------------------------------------- Chrono Anastasis: the ward and the return
    private static final String WARD_TAG = "nusmp_time_ward", UNTIL = "U", LEFT = "N", HELD = "H", BLOWS = "nusmp_time_blows";

    static void openWard(ManasSkillInstance i, ServerPlayer p) {
        if (!read(WARD)) return;
        int ticks = i.isMastered(p) ? TimeRules.WARD_TICKS_MASTERED : TimeRules.WARD_TICKS;
        CompoundTag w = new CompoundTag();
        w.putLong(UNTIL, p.level().getGameTime() + ticks);
        w.putInt(LEFT, TimeRules.SWORDS);
        p.getPersistentData().put(WARD_TAG, w);
        art(p, c -> VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.TIME_ACCEL, p, p.position().add(0, 1, 0), 0, ticks, 1f));
        tell(p, Component.translatable("anime_multiverse.time_ward.open", ticks / 20));
    }

    /** Runs the ward's effects as those of its own line in spell_arts.txt; the drawing with the twelve swords belongs to the new look (newLooks.time). */
    private static void art(ServerPlayer p, java.util.function.Consumer<SpellArts.Cast> send) {
        SpellArts.Cast cast = SpellArts.of("book_time", "chrono_anastasis_ward", p.getYRot());
        SpellArts.during(cast, () -> { send.accept(cast); return true; });
    }

    private static boolean warded(CompoundTag w, long now) { return now < w.getLong(UNTIL) && w.getInt(LEFT) > 0; }

    /** The page again while the blows are held (free, before the cooldown is asked). Sneaking on a fresh cast goes the same way with the wounds of the last thirty seconds. */
    static boolean recast(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, String page) {
        if (!"chrono_anastasis".equals(page) || !read(WARD)) return false;
        CompoundTag w = p.getPersistentData().getCompound(WARD_TAG);
        int held = w.getInt(HELD);
        if (held <= 0 || p.level().getGameTime() > w.getLong(UNTIL) + TimeRules.RETURN_WAIT) return false;
        p.getPersistentData().remove(WARD_TAG);
        giveBack(b, i, p, held);
        return true;
    }

    static boolean canRecast(ServerPlayer p, String page) {
        CompoundTag w = p.getPersistentData().getCompound(WARD_TAG);
        return "chrono_anastasis".equals(page) && read(WARD) && w.getInt(HELD) > 0 && p.level().getGameTime() <= w.getLong(UNTIL) + TimeRules.RETURN_WAIT;
    }

    /** Sneak + cast: the wounds of the last thirty seconds go back. Null = the plain spell. */
    static Boolean recall(GrimoireBook b, ManasSkillInstance i, ServerPlayer p) {
        if (!read(WARD) || !p.isShiftKeyDown()) return null;
        int blows = TimeRules.fresh(p.getPersistentData().getLongArray(BLOWS), p.level().getGameTime());
        if (blows == 0) { GrimoireBook.fail(p, "No blow of the last thirty seconds to give back."); return false; }
        p.getPersistentData().remove(BLOWS);
        giveBack(b, i, p, blows);
        return true;
    }

    private static void giveBack(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int blows) {
        ServerLevel level = p.serverLevel();
        int mode = -1;
        List<BookPage> pages = b.pages();
        for (int m = 0; m < pages.size() && mode < 0; m++) if ("chrono_anastasis".equals(pages.get(m).id())) mode = m;
        b.castCircle(p, 1.2f);
        int swords = Math.min(TimeRules.SWORDS, blows);
        art(p, c -> {
            VfxSpawn.send(level, VfxShape.TIME_REWIND, p.position().add(0, 0.1, 0), p.position().add(0, 2, 0), 0, 30, 2.2f);
            VfxSpawn.stop(level, c, p.position(), p, 0);
            VfxSpawn.extra(level, c, SpellLooks.BURST, null, p.position().add(0, 1, 0), 20, 12 + swords);
        });
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.6f, 0.8f);
        int hit = 0;
        for (LivingEntity t : GrimoireBook.around(p, p.position(), i.isMastered(p) ? 14 : 10)) {
            if (hit++ >= TimeRules.RETURN_FOES) break;
            Vec3 at = t.getBoundingBox().getCenter();
            art(p, c -> {
                VfxSpawn.send(level, VfxShape.LIGHTNING_SPEAR, at.add(0, 7, 0), at, 0xFFFFD66E, 10, 1.0f);
                VfxSpawn.extra(level, c, SpellLooks.BURST, null, t.position().add(0, 1, 0), 26, swords);
            });
            b.hurt(i, p, t, mode, TimeRules.returned(blows));
        }
        tell(p, Component.translatable("anime_multiverse.time_ward.back", Math.min(blows, TimeRules.RETURN_BLOWS), Math.min(hit, TimeRules.RETURN_FOES)));
    }

    // ---------------------------------------------------------------- blows
    private static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getSource().getEntity() == null || e.getSource().getEntity() == p || e.getAmount() <= 0) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        long now = p.level().getGameTime();
        CompoundTag data = p.getPersistentData();
        if (data.contains(WARD_TAG)) {
            CompoundTag w = data.getCompound(WARD_TAG);
            if (warded(w, now)) {
                w.putInt(LEFT, w.getInt(LEFT) - 1);
                w.putInt(HELD, w.getInt(HELD) + 1);
                e.setCanceled(true);
                art(p, c -> {
                    VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.TIME_REWIND, p, p.position().add(0, 1, 0), 0, 14, 0.7f);
                    VfxSpawn.stop(p.serverLevel(), c, p.position(), p, 0);
                    VfxSpawn.extra(p.serverLevel(), c, SpellLooks.ZONE, p, p.position(), (int) (w.getLong(UNTIL) - now), 1 + w.getInt(HELD));
                });
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 0.6f);
                if (w.getInt(LEFT) == 0) tell(p, Component.translatable("anime_multiverse.time_ward.spent"));
                return;
            }
            if (now > w.getLong(UNTIL) + TimeRules.RETURN_WAIT) data.remove(WARD_TAG);
        }
        float roll = p.getRandom().nextFloat();
        if (roll >= 0.2f || !read(GIFTS)) return;
        time(p).filter(i -> active(i, p, Gift.FUTURE) && roll < (i.isMastered(p) ? 0.2f : 0.1f)).ifPresent(i -> {
            e.setCanceled(true);
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.TIME_ACCEL, p, p.position().add(0, 1, 0), 0, 12, 0.8f);
        });
    }

    private static void onDamaged(LivingDamageEvent.Post e) {
        if (e.getNewDamage() <= 0) return;
        if (e.getEntity() instanceof ServerPlayer hurt && e.getSource().getEntity() != null && e.getSource().getEntity() != hurt && read(WARD) && time(hurt).isPresent())
            hurt.getPersistentData().putLongArray(BLOWS, TimeRules.remember(hurt.getPersistentData().getLongArray(BLOWS), hurt.level().getGameTime()));
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p || !e.getEntity().isAlive()) return;
        if (p.getRandom().nextDouble() >= read(STEAL_CHANCE) || e.getEntity().isAlliedTo(p) || time(p).isEmpty()) return;
        steal(p, e.getEntity());
    }

    // ---------------------------------------------------------------- the theft
    private static final String ROBBED = "nusmp_time_robbed", ROBBER = "nusmp_time_robber";

    /** Takes the seconds; false = this foe (or this mage, once a second) has just had its turn. */
    static boolean steal(ServerPlayer p, LivingEntity foe) {
        long now = p.level().getGameTime();
        if (now < foe.getPersistentData().getLong(ROBBED) || now < p.getPersistentData().getLong(ROBBER)) return false;
        foe.getPersistentData().putLong(ROBBED, now + read(STEAL_REST) * 20L);
        p.getPersistentData().putLong(ROBBER, now + 20);
        int seconds = read(STEAL_SECONDS);
        foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, seconds * 20, 2), p);
        if (foe instanceof ServerPlayer other) {
            delay(other, seconds);
            tell(other, Component.translatable("anime_multiverse.time_steal.lost", seconds));
        }
        hurry(p, seconds);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, seconds * 20, 3, true, false, true));
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.TIME_REWIND, foe, foe.position().add(0, 1, 0), 0, 18, 0.6f);
        p.serverLevel().playSound(null, foe.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.3f);
        tell(p, Component.translatable("anime_multiverse.time_steal.won", seconds));
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "page.unlocked", "time_thief");
        return true;
    }

    // ---------------------------------------------------------------- admin: /multiverse timemagic gifts|ward|blows|steal <player>
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        var root = Commands.literal("timemagic").requires(s -> s.hasPermission(2));
        for (String what : List.of("gifts", "ward", "blows", "steal"))
            root.then(Commands.literal(what).then(Commands.argument("player", EntityArgument.player()).executes(c -> admin(c.getSource(), what, EntityArgument.getPlayer(c, "player")))));
        return root;
    }

    private static int admin(CommandSourceStack s, String what, ServerPlayer p) {
        ManasSkillInstance i = time(p).orElse(null);
        if (i == null) { s.sendFailure(Component.literal(p.getScoreboardName() + " has no Time Magic")); return 0; }
        String said;
        switch (what) {
            case "gifts" -> {
                for (Gift g : Gift.values()) i.getOrCreateTag().putLong(g.key(), p.level().getGameTime() + read(GIFT_SECONDS) * 20L);
                i.getOrCreateTag().putInt(OFF, 0);
                i.markDirty();
                said = "all three gifts run";
            }
            case "ward" -> { openWard(i, p); said = "the ward stands"; }
            case "blows" -> {
                long now = p.level().getGameTime();
                p.getPersistentData().putLongArray(BLOWS, new long[]{now, now, now, now, now, now});
                said = "six blows remembered: sneak and cast Chrono Anastasis";
            }
            default -> {
                LivingEntity t = GrimoireBook.target(p, 24);
                if (t == null) { s.sendFailure(Component.literal("look at a foe")); return 0; }
                t.getPersistentData().remove(ROBBED);
                p.getPersistentData().remove(ROBBER);
                said = steal(p, t) ? "stole from " + t.getScoreboardName() : "nothing stolen";
            }
        }
        s.sendSuccess(() -> Component.literal(p.getScoreboardName() + ": " + said), true);
        return 1;
    }

    // ---------------------------------------------------------------- self-tests
    private static ManasSkillInstance learned(ServerPlayer p) {
        com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(SkillAPI.getSkillsFrom(p), com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.BOOK_TIME.get()), Component.empty());
        return time(p).orElse(null);
    }

    private static SelfTests.Result giftTest(MinecraftServer server) {
        if (!read(GIFTS)) return SelfTests.Result.ok("timeMagic.gifts is off on this server");
        ServerPlayer p = SelfTests.standIn(server.overworld(), "time_gifts", 0.5, 250, 0.5);
        ManasSkillInstance i = learned(p);
        if (i == null || !(i.getSkill() instanceof GrimoireBook b)) return SelfTests.Result.fail("the stand-in cannot learn Time Magic");
        i.setMastery(0);
        i.getOrCreateTag().putInt(OFF, 0);
        for (Gift g : Gift.values()) i.getOrCreateTag().remove(g.key());
        boolean before = active(i, p, Gift.ACCELERATION);
        cast(b, i, p, Gift.ACCELERATION);
        boolean runs = active(i, p, Gift.ACCELERATION) && p.hasEffect(MobEffects.MOVEMENT_SPEED);
        i.setMastery(b.getMaxMastery());
        boolean always = active(i, p, Gift.FUTURE);
        cast(b, i, p, Gift.FUTURE);
        boolean off = !active(i, p, Gift.FUTURE);
        return !before && runs && always && off ? SelfTests.Result.ok("a gift starts with its page, always runs with full mastery and can be switched off")
                : SelfTests.Result.fail("before " + before + ", cast " + runs + ", mastered " + always + ", switched off " + off);
    }

    private static SelfTests.Result wardTest(MinecraftServer server) {
        if (!read(WARD)) return SelfTests.Result.ok("timeMagic.anastasisWard is off on this server");
        ServerLevel level = server.overworld();
        ServerPlayer p = SelfTests.standIn(level, "time_ward", 0.5, 250, 0.5);
        ManasSkillInstance i = learned(p);
        Pig pig = EntityType.PIG.create(level);
        if (i == null || pig == null || !(i.getSkill() instanceof GrimoireBook b)) return SelfTests.Result.fail("no Time Magic or no pig");
        openWard(i, p);
        int stopped = 0;
        for (int k = 0; k < TimeRules.SWORDS + 1; k++) {
            LivingIncomingDamageEvent e = new LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(pig), 5f));
            onIncoming(e);
            if (e.isCanceled()) stopped++;
        }
        boolean back = recast(b, i, p, "chrono_anastasis"), twice = recast(b, i, p, "chrono_anastasis");
        // the thirteenth blow may still be seen coming by Borrowed Future
        return stopped >= TimeRules.SWORDS && back && !twice ? SelfTests.Result.ok("twelve blows are taken back and given back once") : SelfTests.Result.fail("stopped " + stopped + ", back " + back + ", twice " + twice);
    }

    private static SelfTests.Result stealTest(MinecraftServer server) {
        ServerLevel level = server.overworld();
        ServerPlayer p = SelfTests.standIn(level, "time_steal", 0.5, 250, 0.5);
        ManasSkillInstance i = learned(p);
        Pig pig = EntityType.PIG.create(level);
        if (i == null || pig == null) return SelfTests.Result.fail("no Time Magic or no pig");
        p.getPersistentData().remove(ROBBER);
        i.setCoolDown(9, 0);
        boolean first = steal(p, pig), second = steal(p, pig);
        int left = i.getCoolDown(0);
        i.setCoolDown(0, 0);
        return first && !second && pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && left <= 9 - read(STEAL_SECONDS)
                ? SelfTests.Result.ok("two seconds change hands, once per foe") : SelfTests.Result.fail("first " + first + ", second " + second + ", cooldown 9 -> " + left);
    }
}

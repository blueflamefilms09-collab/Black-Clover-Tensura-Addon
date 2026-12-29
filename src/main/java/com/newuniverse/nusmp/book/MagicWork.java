package com.newuniverse.nusmp.book;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the spells of a magic DO, as in the anime, each magic behind its own switch ({@link MagicWorkConfig}, all off): the hooks of {@link GrimoireBook}, the extra line of a page's text and
 * {@code /multiverse functions}. With a switch off every page is what it was.
 */
public final class MagicWork {
    private MagicWork() {}

    private static final Map<String, ModConfigSpec.BooleanValue> SWITCHES = new LinkedHashMap<>();
    static { SWITCHES.put("cotton", MagicWorkConfig.COTTON); SWITCHES.put("food", MagicWorkConfig.FOOD); SWITCHES.put("blood", MagicWorkConfig.BLOOD); SWITCHES.put("aim", MagicWorkConfig.AIM); }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, MagicWorkConfig.SPEC, "anime_multiverse/magic-functions-server.toml");
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener((GrimoireCastEvent.Pre e) -> { if (CottonWork.asleep(e.player())) { GrimoireBook.fail(e.player(), "You are asleep in the wool."); e.setCanceled(true); } });
        bus.addListener((AttackEntityEvent e) -> { if (!e.getEntity().level().isClientSide && CottonWork.asleep(e.getEntity())) e.setCanceled(true); });
        bus.addListener((GrimoireCastEvent.Post e) -> {
            ModConfigSpec.BooleanValue s = owner(e.book(), e.page().id());
            if (s == null || !MagicWorkConfig.on(s)) return;
            if (s == MagicWorkConfig.COTTON) CottonWork.cast(e.player(), e.page().id());
            else if (s == MagicWorkConfig.FOOD) FoodWork.cast(e.player(), e.page().id());
            else BloodWork.cast(e.book(), e.instance(), e.player(), e.page().id());
        });
        MagicWorkSelfTests.register();
    }

    /** The switch a page belongs to, or null. */
    private static ModConfigSpec.BooleanValue owner(GrimoireBook b, String page) {
        return b.getRegistryName() == null ? null : SWITCHES.get(MagicWorkRules.magic(b.getRegistryName().getPath(), page));
    }

    /** After a page has hurt somebody ({@link GrimoireBook#hurtAs}). */
    static void hit(GrimoireBook b, io.github.manasmods.manascore.skill.api.ManasSkillInstance i, ServerPlayer p, LivingEntity t, int mode) {
        BookPage page = b.page(mode);
        if (page == null || !t.isAlive()) return;
        ModConfigSpec.BooleanValue s = owner(b, page.id());
        if (s == null || !MagicWorkConfig.on(s)) return;
        if (s == MagicWorkConfig.COTTON) CottonWork.hit(t, page.id());
        else if (s == MagicWorkConfig.FOOD) FoodWork.hit(p, t, page.id());
        else BloodWork.hit(b, i, p, t, page.id(), mode);
    }

    /** The strength of a hit before it lands. */
    static float raw(GrimoireBook b, ServerPlayer p, int mode, float raw) {
        BookPage page = b.magic == com.newuniverse.nusmp.blackclover.MagicType.FOOD && FoodWork.on() ? b.page(mode) : null;
        return page == null ? raw : FoodWork.raw(p, page.id(), raw);
    }

    /** The line a page's description ends with while its magic works that way, or null. {@code key}: {@code anime_multiverse.page.book_cotton.sheep_cook}. */
    public static Component line(String key) {
        String[] part = key.split("\\.");
        if (part.length != 4 || !MagicWorkRules.PAGES.contains(part[2] + "/" + part[3])) return null;
        ModConfigSpec.BooleanValue s = SWITCHES.get(MagicWorkRules.magic(part[2], part[3]));
        return s == null || !MagicWorkConfig.on(s) ? null : Component.translatable("anime_multiverse.page_work." + part[2] + "." + part[3]);
    }

    // ---------------------------------------------------------------- admin: /multiverse functions | functions <magic> <true|false> | functions try <what>
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        var root = Commands.literal("functions").requires(s -> s.hasPermission(2)).executes(c -> {
            SWITCHES.forEach((name, s) -> c.getSource().sendSuccess(() -> Component.literal(name + ": " + (MagicWorkConfig.on(s) ? "as in the anime" : "as before")), false));
            return 1;
        });
        SWITCHES.forEach((name, s) -> root.then(Commands.literal(name).then(Commands.argument("on", BoolArgumentType.bool()).executes(c -> {
            s.set(BoolArgumentType.getBool(c, "on"));
            MagicWorkConfig.SPEC.save();
            c.getSource().sendSuccess(() -> Component.literal(name + " works " + (MagicWorkConfig.on(s) ? "as in the anime" : "as before") + ". The page texts follow when a player joins again."), true);
            return 1;
        }))));
        var attempt = Commands.literal("try");
        for (String what : List.of("sleep", "wool", "plate", "eat", "puppet", "net", "cocoon")) attempt.then(Commands.literal(what).executes(c -> attempt(c.getSource(), what)));
        return root.then(attempt);
    }

    /** Shows one function without the page, the switch or its rest: on whoever is looked at, the plate on the admin. */
    private static int attempt(CommandSourceStack src, String what) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (what.equals("plate")) {
            CottonWork.serve(p.serverLevel(), p.position().add(p.getViewVector(1f).multiply(1, 0, 1).normalize().scale(4)), List.of(p), f -> CottonWork.refresh(f, MagicWorkRules.PLATE_MANA));
            return 1;
        }
        if (what.equals("eat")) {
            int n = FoodWork.eat(p, p.getEyePosition(), 8, MagicWorkRules.FEAST_SPELLS, MagicWorkRules.BANQUET_MANA), pay = n > 0 ? 0 : FoodWork.ate(p, 1);
            src.sendSuccess(() -> Component.literal(n > 0 ? n + " spells within 8 blocks were eaten." : "Nothing flies here: you are well fed as if you had eaten one, for " + MagicWorkRules.FED / 20 + " s."), false);
            return n + pay;
        }
        if (what.equals("net")) { BloodWork.net(p, GrimoireBook.aim(p, 24), 4); return 1; }
        LivingEntity t = GrimoireBook.target(p, 16);
        if (t == null) { src.sendFailure(Component.literal("Look at a creature within 16 blocks.")); return 0; }
        if (what.equals("puppet")) { BloodWork.puppet(p, t, MagicWorkRules.PUPPET_MAX, near -> near.hurt(p.damageSources().playerAttack(p), 1f)); return 1; }
        CottonWork.rest(t);
        boolean done = what.equals("cocoon") ? BloodWork.mend(t, MagicWorkRules.COCOON_HEAL) : what.equals("sleep") ? CottonWork.sleep(t, 60, true) > 0 : CottonWork.stick(t);
        src.sendSuccess(() -> Component.literal(what + ": " + (done ? "done" : "nothing happened")).withStyle(ChatFormatting.GRAY), false);
        return done ? 1 : 0;
    }
}

package com.newuniverse.nusmp.skill.ofa;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.OneForAllSkill;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The one entry point of One For All: the Sore Arm effect, the packet, no fall damage under Full Cowl, {@code /oneforall info|power <player> [percent]} (permission 2) and the self-test. */
public final class OfaBoot {
    private OfaBoot() {}

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, NUSMP.MODID);

    private static final class Sore extends MobEffect { Sore() { super(MobEffectCategory.HARMFUL, 0xB03030); } }

    public static final DeferredHolder<MobEffect, MobEffect> SORE_ARM = EFFECTS.register("sore_arm", () -> new Sore()
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "sore_arm_hit"), -0.3, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "sore_arm_slow"), -0.2, Operation.ADD_MULTIPLIED_TOTAL));

    private static final net.neoforged.neoforge.registries.DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);

    private static final class Hair extends net.minecraft.world.item.Item {
        Hair() {
            super(new net.minecraft.world.item.Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().alwaysEdible().build()));
        }

        /** Eaten only if it can take; otherwise the hair stays. */
        @Override
        public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity eater) {
            if (eater instanceof ServerPlayer p && com.newuniverse.nusmp.skill.OfaPass.eat(p) && !p.isCreative()) stack.shrink(1);
            return stack;
        }
    }

    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> STRAND_OF_HAIR = ITEMS.register("strand_of_hair", Hair::new);

    private static boolean done;

    public static synchronized void init(IEventBus modBus) {
        if (done) return;
        done = true;
        EFFECTS.register(modBus);
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaPass::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaPass::onIncoming);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("ofa")
                .then(Commands.literal("pass").then(Commands.argument("friend", EntityArgument.player()).executes(c -> com.newuniverse.nusmp.skill.OfaPass.offer(c.getSource().getPlayerOrException(), EntityArgument.getPlayer(c, "friend")))))
                .then(Commands.literal("accept").executes(c -> com.newuniverse.nusmp.skill.OfaPass.accept(c.getSource().getPlayerOrException())))));
        modBus.addListener(OfaNet::registerPayloads);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            com.newuniverse.nusmp.skill.OfaWhip.tick(p);
            com.newuniverse.nusmp.skill.OfaFloat.tick(p);
            com.newuniverse.nusmp.skill.OfaSense.tick(p);
            com.newuniverse.nusmp.skill.OfaSmoke.tick(p);
            com.newuniverse.nusmp.skill.OfaFaJin.tick(p);
            com.newuniverse.nusmp.skill.OfaGear.tick(p);
            com.newuniverse.nusmp.skill.OfaOverdrive.tick(p);
            com.newuniverse.nusmp.skill.OfaPass.tick(p);
            if (p.tickCount % 10 == 0) OneForAllSkill.cowlTick(p);
        });
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaSense::onIncoming);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaSmoke::onTarget);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaSmoke::onExplosion);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaFaJin::onIncoming);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaGear::onIncoming);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.OfaGear::onShot);
        NeoForge.EVENT_BUS.addListener((LivingFallEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            if (p.getPersistentData().getLong(com.newuniverse.nusmp.skill.OfaWhip.GRACE) > p.level().getGameTime()) { e.setCanceled(true); return; }
            var i = OneForAllSkill.of(p);
            if (i != null && i.isToggled() && OneForAllSkill.power(i) >= OfaRules.FALL_FREE_FROM && com.newuniverse.nusmp.NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("oneforall").requires(s -> s.hasPermission(2))
                .then(Commands.literal("info").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    var i = OneForAllSkill.of(p);
                    c.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + (i == null ? ": no One For All" : ": power " + OneForAllSkill.power(i) + "%, mastery " + (int) i.getMastery() + "/" + i.getMaxMastery())), false);
                    return i == null ? 0 : 1;
                })))
                .then(Commands.literal("give").then(Commands.argument("player", EntityArgument.player()).executes(c -> com.newuniverse.nusmp.skill.OfaPass.grant(EntityArgument.getPlayer(c, "player")) ? 1 : 0)))
                .then(Commands.literal("power").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("percent", IntegerArgumentType.integer(OfaRules.MIN, OfaRules.MAX)).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    var i = OneForAllSkill.of(p);
                    if (i == null) return 0;
                    OneForAllSkill.setPower(i, p, IntegerArgumentType.getInteger(c, "percent"));
                    return 1;
                }))))));
        SelfTests.register("ofa.skill", s -> {
            var skill = NUSkills.ONE_FOR_ALL.get();
            if (!"one_for_all".equals(skill.getRegistryName().getPath())) return Result.fail("wrong id");
            var i = skill.createDefaultInstance();
            if (OneForAllSkill.power(i) != OfaRules.MIN) return Result.fail("wrong starting power");
            if (OneForAllSkill.safe(i) != OfaRules.MIN || OneForAllSkill.safe(NUSkills.ONE_FOR_ALL_PLUS_ULTRA.get().createDefaultInstance()) != 45) return Result.fail("wrong safe power");
            if (SORE_ARM.get().getCategory() != MobEffectCategory.HARMFUL) return Result.fail("no Sore Arm");
            if (!com.newuniverse.nusmp.skill.SkillEvolution.hasPath("one_for_all", "one_for_all_plus_ultra")) return Result.fail("One For All does not evolve");
            return Result.ok("power " + OfaRules.MIN + ", Sore Arm registered");
        });
    }
}

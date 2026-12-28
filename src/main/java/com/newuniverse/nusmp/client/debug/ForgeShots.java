package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.avatar.item.AvatarItems;
import com.newuniverse.nusmp.avatar.item.SoulForgeBlocks;
import com.newuniverse.nusmp.client.soulforge.ForgeMenuScreen;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** The Soul Forge scene of the CI screenshot run (commit token [shot-forge]): a real forge, used like a player does: missing, soul given, ready, forged, done, small windows. CI only, client only. */
final class ForgeShots {
    private ForgeShots() {}

    private static int step = -1;

    private static void server(Minecraft mc, Player p, Consumer<ServerPlayer> c) {
        var s = mc.getSingleplayerServer();
        if (s != null) s.execute(() -> { try { var sp = s.getPlayerList().getPlayer(p.getUUID()); if (sp != null) c.accept(sp); } catch (RuntimeException | LinkageError e) { ClientShot.say("forge: " + e); } });
    }
    private static void learn(ServerPlayer sp, ManasSkill k, double part) {
        var i = k.createDefaultInstance(); i.getOrCreateTag().putBoolean("NoMagiculeCost", true); i.setMastery((int) (i.getMaxMastery() * part)); SkillAPI.getSkillsFrom(sp).learnSkill(i);
    }
    private static void use(ServerPlayer sp) {
        BlockPos at = sp.blockPosition().east(2); sp.serverLevel().setBlockAndUpdate(at, SoulForgeBlocks.SOUL_FORGE.get().defaultBlockState());
        sp.gameMode.useItemOn(sp, sp.level(), sp.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), net.minecraft.core.Direction.UP, at, false));
    }
    private static void click(ForgeMenuScreen m, double x, double y) { double s = Math.min(m.width / 480.0, m.height / 270.0); m.mouseClicked((m.width - 480 * s) / 2 + x * s, (m.height - 270 * s) / 2 + y * s, 0); }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s < 1) mc.getToasts().clear();
        if (s == -1) {
            for (String c : new String[]{"clear @s", "kill @e[type=!minecraft:player]", "time set noon"}) mc.player.connection.sendCommand(c);
            server(mc, p, sp -> {
                var cmd = sp.createCommandSourceStack().withPermission(2); var run = sp.server.getCommands();
                run.performPrefixedCommand(cmd, "gamemode creative @s"); run.performPrefixedCommand(cmd, "attribute @s tensura:max_magicule base set 1000000");
                var ex = TensuraStorages.getExistenceFrom(sp); if (ex != null) { ex.setMagicule(1.0e6); ex.markDirty(); }
                learn(sp, NUSkills.SUMMONER.get(), 1); learn(sp, NUSkills.BOOK_MAKER.get(), .74); learn(sp, NUSkills.ARGONAUT.get(), .31); learn(sp, NUSkills.HELL_WALKER.get(), 1); learn(sp, NUSkills.UNLIMITED_GACHA.get(), .12); learn(sp, NUSkills.SWORD_SAINT.get(), .5); learn(sp, NUSkills.CREATOR_OF_AVATARS.get(), 1);
                run.performPrefixedCommand(cmd, "gamemode survival @s"); sp.setHealth(sp.getMaxHealth());
                sp.getInventory().add(AvatarItems.coreStack()); sp.getInventory().add(new ItemStack(Items.ENDER_EYE, 3));
            });
            return 40;
        }
        if (s == 0) { server(mc, p, ForgeShots::use); return 40; }
        if (!(mc.screen instanceof ForgeMenuScreen m)) { ClientShot.say("forge: the screen is not open at step " + s); return 0; }
        switch (s) {
            case 1 -> { ClientShot.shot(mc, "forge_01_missing"); click(m, 322, 207); return 30; }
            case 2 -> { ClientShot.shot(mc, "forge_02_soul_given"); m.keyPressed(264, 0, 0); return 30; }
            case 3 -> { ClientShot.shot(mc, "forge_03_second_skill"); m.keyPressed(265, 0, 0); m.onClose(); server(mc, p, sp -> { sp.getInventory().add(new ItemStack(Items.ENDER_EYE, 5)); use(sp); }); return 50; }
            case 4 -> { ClientShot.shot(mc, "forge_04_ready"); m.mouseScrolled(0, 0, 0, -1); m.mouseScrolled(0, 0, 0, -1); return 5; }
            case 5 -> { ClientShot.shot(mc, "forge_05_scrolled"); m.mouseScrolled(0, 0, 0, 1); m.mouseScrolled(0, 0, 0, 1); click(m, 290, 236); return 14; }
            case 6 -> { ClientShot.shot(mc, "forge_06_gathering"); return 10; }
            case 7 -> { ClientShot.shot(mc, "forge_07_strike"); return 40; }
            case 8 -> { ClientShot.shot(mc, "forge_08_changed"); click(m, 290, 236); return 40; }
            case 9 -> { ClientShot.shot(mc, "forge_09_after"); server(mc, p, sp -> ClientShot.say("forge: Lord of Summons owned " + SkillAPI.getSkillsFrom(sp).getSkill(NUSkills.LORD_OF_SUMMONS.get().getRegistryName()).isPresent())); mc.getWindow().setWindowed(854, 480); return 40; }
            case 10 -> { ClientShot.shot(mc, "forge_10_small_window"); mc.getWindow().setWindowed(1280, 900); return 40; }
            case 11 -> { ClientShot.shot(mc, "forge_11_tall_window"); mc.getWindow().setWindowed(1280, 720); ClientShot.closeScreen(mc); return 10; }
            default -> { return 0; }
        }
    }
}

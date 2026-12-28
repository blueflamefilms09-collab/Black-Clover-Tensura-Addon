package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.PartyHeroSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Commit token [shot-party] (owner rule 28): every move of Cecile's and Dogora's kits cast at a standing husk, one picture each, and the log says whether the cast landed (its cooldown started).
 * Client debug only (-Pclientshot).
 */
final class PartyShots {
    private PartyShots() {}

    private record Cast(String name, DeferredHolder<io.github.manasmods.manascore.skill.api.ManasSkill, PartyHeroSkill> skill, int mode, String item) {}

    private static Cast[] casts;
    private static int i;
    private static boolean pressed, late;
    private static net.minecraft.world.phys.Vec3 home, camHome;

    private static String group(Cast c) { return c.name().substring(0, c.name().lastIndexOf('_')); }

    private static Cast[] build() {
        var out = new java.util.ArrayList<Cast>();
        add(out, "cecile_extra", NUSkills.SMALL_METEOR, 4, "anime_multiverse:emberwake_staff");
        add(out, "cecile_unique", NUSkills.GREAT_MAGE, 7, "anime_multiverse:emberwake_staff");
        add(out, "cecile_ult", NUSkills.MAGIC_EMPEROR, 8, "anime_multiverse:emberwake_staff");
        add(out, "dogora_extra", NUSkills.FULL_MIGHT, 4, "minecraft:netherite_axe");
        add(out, "dogora_unique", NUSkills.BERSERK_AXE, 6, "minecraft:netherite_axe");
        add(out, "dogora_ult", NUSkills.ANNIHILATION_EMPEROR, 8, "minecraft:netherite_axe");
        add(out, "krena_extra", NUSkills.LIMIT_BREAK, 4, "minecraft:netherite_sword");
        add(out, "krena_unique", NUSkills.SWORD_SAINT, 6, "minecraft:netherite_sword");
        add(out, "krena_ult", NUSkills.HEAVENLY_RIDER_EMPEROR, 8, "minecraft:netherite_sword");
        add(out, "keel_extra", NUSkills.DROPS_OF_GOD, 4, "anime_multiverse:emberwake_staff");
        add(out, "keel_unique", NUSkills.SAINT, 6, "anime_multiverse:emberwake_staff");
        add(out, "keel_ult", NUSkills.HOLY_EMPEROR, 7, "anime_multiverse:emberwake_staff");
        all(out, "sophie_0", NUSkills.GREAT_SPIRIT_MANIFESTATION, "anime_multiverse:emberwake_staff");
        all(out, "sophie_1", NUSkills.SPIRIT_CALLER, "anime_multiverse:emberwake_staff");
        all(out, "sophie_2", NUSkills.SPIRIT_MASTER, "anime_multiverse:emberwake_staff");
        all(out, "formar_0", NUSkills.ARROW_OF_LIGHT, "minecraft:bow");
        all(out, "formar_1", NUSkills.EAGLE_BOW, "minecraft:bow");
        all(out, "formar_2", NUSkills.BOW_EMPEROR, "minecraft:bow");
        all(out, "merle_0", NUSkills.COMBINE, "anime_multiverse:emberwake_staff");
        all(out, "merle_1", NUSkills.GOLEM_PILOT, "anime_multiverse:emberwake_staff");
        all(out, "merle_2", NUSkills.MAGIC_ROCK_EMPEROR, "anime_multiverse:emberwake_staff");
        all(out, "luke_0", NUSkills.HELL_OF_HUNGER, "anime_multiverse:emberwake_staff");
        all(out, "luke_1", NUSkills.CURSE_SPIRIT_USER, "anime_multiverse:emberwake_staff");
        all(out, "luke_2", NUSkills.ONMYOJI, "anime_multiverse:emberwake_staff");
        all(out, "rosalina_0", NUSkills.MERMAID_SONGSTRESS, "anime_multiverse:emberwake_staff");
        all(out, "rosalina_1", NUSkills.SONG_PRINCESS, "anime_multiverse:emberwake_staff");
        all(out, "rosalina_2", NUSkills.SONG_EMPEROR, "anime_multiverse:emberwake_staff");
        all(out, "igunomas_0", NUSkills.OVERLORDS_FIERCE_SLASH, "minecraft:trident");
        all(out, "igunomas_1", NUSkills.FISH_WORLD_KING, "minecraft:trident");
        all(out, "shia_0", NUSkills.BEAST_GOD_FIST, "anime_multiverse:emberwake_staff");
        return out.toArray(Cast[]::new);
    }

    private static void all(java.util.List<Cast> out, String name, DeferredHolder<io.github.manasmods.manascore.skill.api.ManasSkill, PartyHeroSkill> skill, String item) {
        add(out, name, skill, com.newuniverse.nusmp.skill.PartyTable.byId(skill.getId().getPath()).moves().length, item);
    }

    private static void add(java.util.List<Cast> out, String name, DeferredHolder<io.github.manasmods.manascore.skill.api.ManasSkill, PartyHeroSkill> skill, int modes, String item) {
        for (int m = 0; m < modes; m++) out.add(new Cast(name + "_" + m, skill, m, item));
    }

    /** Ticks to wait before the next call, or 0 when every picture is taken. */
    static int next(Minecraft mc, Player p) {
        if (casts == null) {
            var all = build();                               // the last two moves of each friend's top skill: enough to see every look in the game
            casts = java.util.Arrays.stream(all).filter(c -> group(c).matches(".*(_ult|_2)|igunomas_1|shia_0") && java.util.Arrays.stream(all).filter(o -> group(o).equals(group(c)) && o.mode() > c.mode()).count() < 2).toArray(Cast[]::new);
            mc.options.hideGui = true;                       // no chat, titles or held shield over the picture
            mc.options.setCameraType(CameraType.FIRST_PERSON);   // the camera is a stand beside the player, see side()
            ClientShot.onServer(mc, p, sp -> {
                for (String c : new String[]{"time set 13000", "weather clear", "effect give @s minecraft:resistance infinite 4 true", "effect give @s minecraft:night_vision infinite 0 true", "tp @s ~ ~ ~ 0 0"})
                    sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c);
            });
            return 40;
        }
        if (i >= casts.length) { mc.options.hideGui = false; mc.setCameraEntity(p); return 0; }
        Cast c = casts[i];
        if (!pressed) {
            mc.gui.getChat().clearMessages(false);
            mc.getToasts().clear();
            ClientShot.onServer(mc, p, sp -> {
                var cmd = sp.createCommandSourceStack().withPermission(2).withSuppressedOutput();
                var run = sp.server.getCommands();
                // back to the start: with the camera elsewhere the client never tells the server it fell after a dash
                if (home == null) home = sp.position();
                sp.connection.teleport(home.x, home.y, home.z, 0, 0);
                run.performPrefixedCommand(cmd, "kill @e[tag=shot]");
                run.performPrefixedCommand(cmd, "kill @e[type=item]");
                run.performPrefixedCommand(cmd, "item replace entity @s weapon.mainhand with " + c.item());
                run.performPrefixedCommand(cmd, "item replace entity @s weapon.offhand with minecraft:shield");
                run.performPrefixedCommand(cmd, "execute at @s rotated ~ 0 run summon minecraft:husk ^ ^ ^3 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"shot\"],attributes:[{id:\"minecraft:generic.max_health\",base:1000}],Health:1000f}");
                var max = sp.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE);
                if (max != null) max.setBaseValue(1_000_000);                                                  // a fresh player cannot afford the big moves
                var e = TensuraStorages.getExistenceFrom(sp);
                e.setMagicule(EnergyHelper.getMaxMagicule(sp));
                e.markDirty();
                var skills = SkillAPI.getSkillsFrom(sp);
                if (skills.getSkill(c.skill().getId()).isEmpty()) skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(c.skill().get()), net.minecraft.network.chat.Component.literal("Screenshot test"));
                var inst = skills.getSkill(c.skill().getId()).orElse(null);
                if (inst == null) { ClientShot.say("party: " + c.name() + " could not be learned"); return; }
                inst.setMastery(inst.getMaxMastery());
                inst.setCoolDown(0, c.mode());
                double was = sp.getY();
                c.skill().get().onPressed(inst, sp, 0, c.mode());
                inst.markDirty();
                ClientShot.say("party: " + c.name() + " " + c.skill().get().getModeId(inst, c.mode()) + (inst.onCoolDown(c.mode()) ? " CAST" : " DID NOT CAST") + String.format(java.util.Locale.ROOT, " up=%.2f", sp.getY() - was));
            });
            side(mc, p);
            pressed = true;
            return 6;
        }
        mc.gui.getChat().clearMessages(false);
        if (!late && casts.length < 60) { ClientShot.shot(mc, "party_" + c.name()); late = true; return 10; }   // a bolt is in the air early, a meteor lands later: two pictures
        ClientShot.shot(mc, "party_" + c.name() + (late ? "_late" : ""));
        late = false;
        pressed = false;
        i++;
        return 30;
    }

    /** Side view (the player faces +Z): from behind, the player's own body hides the target and the effects. */
    private static void side(Minecraft mc, Player p) {
        if (camHome == null) camHome = p.position();   // the start, not where a dash left her
        var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, camHome.x - 12, camHome.y + 0.6, camHome.z + 5);
        cam.setYRot(-90);
        cam.yRotO = cam.yBodyRot = cam.yBodyRotO = cam.yHeadRotO = -90;
        cam.setYHeadRot(-90);
        cam.xo = cam.xOld = cam.getX(); cam.yo = cam.yOld = cam.getY(); cam.zo = cam.zOld = cam.getZ();
        mc.setCameraEntity(cam);
    }
}

package com.newuniverse.nusmp.multiverse;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.mana.Heritage;
import com.newuniverse.nusmp.multiverse.ClassRules.Effect;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.stream.Collectors;

/** 7.24.0: the game side of {@link ClassRules}: reads the data file at world load and {@code /reload}, and the server smoke test {@code class.rules}. */
public final class ClassRulesBoot {
    private ClassRulesBoot() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "tower/class_rules.json");

    public static void register() {
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener((ResourceManagerReloadListener) ClassRulesBoot::load));
        SelfTests.register("class.rules", ClassRulesBoot::test);
    }

    private static void load(ResourceManager manager) {
        ClassRules.Table table = ClassRules.BUILT_IN;
        try (BufferedReader r = manager.openAsReader(FILE)) {
            table = ClassRules.parse(r.lines().collect(Collectors.joining("\n")));
        } catch (IOException | RuntimeException e) {
            LOG.warn("[anime_multiverse] {} is not usable, the built-in social class numbers are used: {}", FILE, e.toString());
        }
        ClassRules.install(table);
    }

    /** On a stand-in player: no class effect before a grimoire, each class's numbers on the real attributes and on an EP gain after it, and nothing left behind. */
    private static Result test(MinecraftServer server) {
        if (server.getResourceManager().getResource(FILE).isEmpty()) return Result.fail(FILE + " is not in the build");
        if (!MultiverseConfig.classRework()) return Result.ok("skipped: class.rework is off");
        ServerLevel level = server.overworld();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos());
        ServerPlayer p = SelfTests.standIn(level, "class1", at.x, at.y, at.z);
        try {
            MultiverseProfile.setAccepted(p, false, "");
            MultiverseProfile.setSocialClass(p, SocialClass.COMMONER);
            Heritage.refresh(p);
            for (Effect e : Effect.values()) if (Heritage.social(p, e) != e.neutral) return Result.fail("a player no grimoire accepted already has " + e.id);
            double health = p.getAttributeValue(Attributes.MAX_HEALTH);
            double magicule = p.getAttributeValue(TensuraAttributes.MAGICULE_GAIN), aura = p.getAttributeValue(TensuraAttributes.AURA_GAIN);
            MultiverseProfile.setAccepted(p, true, "the self-test");
            for (SocialClass c : SocialClass.values()) {
                MultiverseProfile.setSocialClass(p, c);
                Heritage.refresh(p);
                double ep = 1 + Heritage.social(p, Effect.EP_GAIN);
                String wrong = off(p, TensuraAttributes.MAGICULE_GAIN, magicule * ep);
                if (wrong == null) wrong = off(p, TensuraAttributes.AURA_GAIN, aura * ep);
                if (wrong == null) wrong = off(p, Attributes.MAX_HEALTH, (health + Heritage.social(p, Effect.HEALTH)) * (1 + Heritage.social(p, Effect.HEALTH_SHARE)));
                if (wrong != null) return Result.fail(c.displayName + ": " + wrong);
                double before = TensuraBridge.baseMaxEp(p);
                TensuraBridge.addBaseEp(p, 1000);
                double gained = TensuraBridge.baseMaxEp(p) - before;
                if (Math.abs(gained - 1000 * ep) > 1) return Result.fail(c.displayName + ": a gain of 1000 EP became " + gained);
            }
            MultiverseProfile.setAccepted(p, false, "");
            Heritage.refresh(p);
            String left = off(p, Attributes.MAX_HEALTH, health);
            if (left == null) left = off(p, TensuraAttributes.MAGICULE_GAIN, magicule);
            if (left != null) return Result.fail("a class effect stayed on: " + left);
            return Result.ok("no effect before a grimoire; the four classes change EP gain and health as the table says, and nothing stays behind");
        } finally {
            MultiverseProfile.setAccepted(p, false, "");
            MultiverseProfile.setSocialClass(p, SocialClass.COMMONER);
            Heritage.refresh(p);
        }
    }

    private static String off(ServerPlayer p, Holder<Attribute> a, double want) {
        double is = p.getAttributeValue(a);
        return Math.abs(is - want) < 0.01 ? null : a.getRegisteredName() + " is " + is + " instead of " + want;
    }
}

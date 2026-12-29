package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.SkillMsg;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.List;

/**
 * What an avatar asks to see. It has one wish at a time; it comes true by itself when the avatar (or its maker inside it) is in that place, close to it, or has gone through the portal to it.
 * Cost: one look per loaded avatar per 5 s: 5 biome reads, or the structure lists of at most 49 chunks that are already loaded. Nothing is ever loaded or searched for.
 */
final class AvatarQuests {
    private AvatarQuests() {}

    static final long KARMA = 25_000, NEXT_MS = 600_000;
    private static final int NEAR_CHUNKS = 3, NEAR_BLOCKS = 32;

    /** {@code places}: "#tag" = a biome tag, "=id" = a biome, "@id" = a dimension, "%id" = a structure, "%#tag" = a structure tag. Any one of them will do. */
    record Quest(String id, String line, String hint, String... places) {}

    static final List<Quest> ALL = List.of(
            new Quest("ocean", "I want to see the ocean.", "Any ocean or beach", "#minecraft:is_ocean", "#minecraft:is_beach"),
            new Quest("mountain", "Take me up a mountain.", "Any mountain biome", "#minecraft:is_mountain"),
            new Quest("snow", "I have never touched snow.", "Any snowy biome", "#c:is_snowy"),
            new Quest("desert", "How hot is a desert, really?", "A desert or badlands", "=minecraft:desert", "#minecraft:is_badlands"),
            new Quest("jungle", "I want to hear a jungle at night.", "Any jungle", "#minecraft:is_jungle"),
            new Quest("village", "Let me meet the people of a village.", "Near any village", "%#minecraft:village"),
            new Quest("labyrinth", "Take me to the Labyrinth.", "Through a labyrinth portal, or near its entrance", "@tensura:labyrinth", "@anime_multiverse:labyrinth", "@anime_multiverse:mega_dungeon",
                    "%tensura:labyrinth/labyrinth_tree", "%anime_multiverse:mega_gateway"),
            new Quest("nether", "I want to walk where the fire never dies.", "Through a Nether portal", "@minecraft:the_nether"),
            new Quest("end", "Show me the place where the sky ends.", "Through the End portal", "@minecraft:the_end"),
            new Quest("hell", "They say there is a gate to Hell. Show me.", "Near a Hell Gate, or through it", "@tensura:hell", "%tensura:hell/hell_gate"));

    static Quest of(String id) {
        return ALL.stream().filter(q -> q.id.equals(id)).findFirst().orElse(null);
    }

    static Component line(Quest q) { return SkillMsg.t("avatarpath.quest." + q.id, q.line); }

    static Component hint(Quest q) { return SkillMsg.t("avatarpath.quest." + q.id + ".hint", q.hint); }

    /** Could this wish come true on this server at all? */
    private static boolean possible(MinecraftServer server, Quest q) {
        for (String at : q.places) {
            if (at.startsWith("@") ? level(server, at) != null : at.startsWith("%") ? at.startsWith("%#") || server.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(ResourceLocation.parse(at.substring(1))) : true)
                return true;
        }
        return false;
    }

    private static ServerLevel level(MinecraftServer server, String at) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(at.substring(1))));
    }

    /** A new wish, not the one it had. */
    static void assign(MinecraftServer server, AvatarRoster.Individual i) {
        List<Quest> pool = ALL.stream().filter(q -> !q.id.equals(i.quest) && possible(server, q)).toList();
        if (pool.isEmpty()) return;
        i.quest = pool.get(server.overworld().getRandom().nextInt(pool.size())).id;
        i.questAt = 0;
        AvatarRoster.get(server).setDirty();
    }

    /** Is this spot what the wish asks for, or close enough to see it? */
    static boolean here(ServerLevel level, BlockPos pos, Quest q) {
        for (String at : q.places) {
            char kind = at.charAt(0);
            if (kind == '@' && level.dimension().location().toString().equals(at.substring(1))) return true;
            if (kind == '#' || kind == '=') {
                for (BlockPos near : List.of(pos, pos.north(NEAR_BLOCKS), pos.south(NEAR_BLOCKS), pos.east(NEAR_BLOCKS), pos.west(NEAR_BLOCKS)))
                    if (level.isLoaded(near) && (kind == '=' ? level.getBiome(near).is(ResourceLocation.parse(at.substring(1)))
                            : level.getBiome(near).is(TagKey.create(Registries.BIOME, ResourceLocation.parse(at.substring(1)))))) return true;
            }
            if (kind == '%' && structure(level, pos, at.substring(1))) return true;
        }
        return false;
    }

    private static boolean structure(ServerLevel level, BlockPos pos, String want) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
        for (int x = -NEAR_CHUNKS; x <= NEAR_CHUNKS; x++)
            for (int z = -NEAR_CHUNKS; z <= NEAR_CHUNKS; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx + x, cz + z);
                if (chunk == null) continue;
                for (var e : chunk.getAllReferences().entrySet()) {
                    if (e.getValue().isEmpty()) continue;
                    var holder = registry.wrapAsHolder(e.getKey());
                    if (want.startsWith("#") ? holder.is(TagKey.create(Registries.STRUCTURE, ResourceLocation.parse(want.substring(1)))) : holder.is(ResourceLocation.parse(want))) return true;
                }
            }
        return false;
    }

    /** One look: gives a wish when it is time for one, or lets the one it has come true. {@code body} is null while its maker is inside it. */
    static boolean check(ServerPlayer p, AvatarRoster.Individual i, CloneEntity body, ServerLevel level, BlockPos pos) {
        if (!AvatarPathConfig.quests() || p == null) return false;
        Quest q = of(i.quest);
        if (q == null) {
            if (System.currentTimeMillis() < i.questAt) return false;
            assign(p.server, i);
            q = of(i.quest);
            if (q != null) p.sendSystemMessage(Component.literal("<" + i.name + "> ").append(line(q)));
            return false;
        }
        if (!here(level, pos, q)) return false;
        complete(p, i, body, q);
        return true;
    }

    static void complete(ServerPlayer p, AvatarRoster.Individual i, CloneEntity body, Quest q) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        i.quest = "";
        i.questAt = System.currentTimeMillis() + (AvatarPathConfig.fastTest() ? 0 : NEXT_MS);
        i.questsDone++;
        o.karma += KARMA;
        double gain = EnergyHelper.getMaxEP(p) * 0.01;
        if (body != null) AvatarGrowth.grow(body, gain, AvatarRules.avatarEpCap(EnergyHelper.getMaxEP(p), o.god));
        else i.gain += gain;
        AvatarRoster.get(p.server).setDirty();
        NusmpEvents.fire(p, "avatarpath.quest", q.id);
        p.playNotifySound(net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.6f, 1.2f);
        p.sendSystemMessage(SkillMsg.t("avatarpath.quest_done", "Quest complete: %s \"%s\" (+%s Karma, +%s existence for the avatar)", i.name, line(q), KARMA, (long) gain));
    }
}

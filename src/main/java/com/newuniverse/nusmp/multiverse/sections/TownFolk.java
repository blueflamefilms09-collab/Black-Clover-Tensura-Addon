package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSpawner;
import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.31.0): the people of Clover Town. They are the mod's EXISTING Black Clover characters (no new named NPC, so nothing here needs a Blockbench preview first): the
 * first {@value #MAX} Black Clover NPCs of the roster each stand on one post of the town's streets, one instance each, placed only while a player is within 64 blocks,
 * only where the ground is loaded, and counted every pass (5 s) so a character is never made twice. They carry their own mark, so the Hub's NPC pass never touches them.
 * Cost: one box scan of the town per pass while a player is near; at most {@value #MAX} entities in the whole town.
 */
final class TownFolk {
    private TownFolk() {}

    static final String MARK = "nusmp_town_folk";
    static final int MAX = 8, NEAR = 64;

    static void pass(ServerLevel san) {
        for (Section s : SectionRules.ALL) {
            if (!s.town() || !s.id().equals("clover_town") || !SectionService.isBuilt(s)) continue;
            boolean near = false;
            for (ServerPlayer p : san.players()) if (SectionRules.inside(s, p.getX(), p.getZ(), NEAR)) { near = true; break; }
            if (!near) continue;
            List<ArcCharacter> cast = new ArrayList<>();
            for (ArcCharacter c : ArcRoster.npcs()) if ("Black Clover".equals(c.source()) && cast.size() < MAX) cast.add(c);
            AABB box = new AABB(s.cx() - s.radius(), san.getMinBuildHeight(), s.cz() - s.radius(), s.cx() + s.radius(), san.getMaxBuildHeight(), s.cz() + s.radius());
            List<ArcNpcEntity> here = san.getEntitiesOfClass(ArcNpcEntity.class, box, n -> n.isAlive() && n.getPersistentData().getBoolean(MARK));
            int[][] posts = TownLayout.posts(s);
            for (int i = 0; i < cast.size() && i < posts.length; i++) {
                ArcCharacter c = cast.get(i);
                boolean there = false;
                for (ArcNpcEntity n : here) if (c.id().equals(n.characterId())) { there = true; break; }
                if (there) continue;
                int x = posts[i][0], z = posts[i][1];
                if (!san.hasChunkAt(new BlockPos(x, 64, z))) continue;                          // never load a chunk for a villager
                int y = san.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                ArcNpcEntity npc = ArcSpawner.spawnNpc(san, c, new Vec3(x + 0.5, y, z + 0.5), 0f);
                if (npc != null) npc.getPersistentData().putBoolean(MARK, true);
            }
        }
    }
}

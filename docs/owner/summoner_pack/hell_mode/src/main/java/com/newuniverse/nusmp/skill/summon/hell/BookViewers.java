package com.newuniverse.nusmp.skill.summon.hell;

import com.newuniverse.nusmp.avatar.FtbTeamHelper;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;

/** Who may see the open grimoire in a Summoner's hand: the owner and the own team. FtbTeamHelper asks FTB Teams if it is there, and the mod's own squads. The server decides and sends nothing to others. */
public final class BookViewers {
    private BookViewers() {}
    public enum Who { TEAM, EVERYONE, OWNER }
    public static boolean may(UUID owner, UUID viewer, Who rule, Predicate<UUID> sameTeam) { return owner.equals(viewer) || rule == Who.EVERYONE || rule == Who.TEAM && sameTeam.test(viewer); }
    /** Ask again once a second: a player who leaves the team must get the "book closed" packet. */
    public static List<ServerPlayer> of(ServerPlayer owner, Who rule) { return owner.server.getPlayerList().getPlayers().stream().filter(v -> v.level() == owner.level() && v.distanceToSqr(owner) < 96 * 96 && may(owner.getUUID(), v.getUUID(), rule, u -> FtbTeamHelper.sameTeam(owner.getUUID(), u))).toList(); }
}

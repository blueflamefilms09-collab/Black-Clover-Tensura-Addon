package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** The sound of a party cast: a vanilla sound picked by what the move is called (nothing is added to the jar). One sound a cast, heard by those nearby. */
final class PartySounds {
    private PartySounds() {}

    private static boolean any(String move, String words) {
        for (String w : words.split(" ")) if (move.contains(w)) return true;
        return false;
    }

    static void play(ServerPlayer p, String hero, String move) {
        if (!NUConfig.summonSounds()) return;
        SoundEvent s; float volume = 0.8f, pitch = 1f;
        if (any(move, "meteor exploding blast break quake dive cannon rocket")) { s = SoundEvents.GENERIC_EXPLODE.value(); volume = 0.7f; pitch = 0.9f; }
        else if (any(move, "lightning")) { s = SoundEvents.LIGHTNING_BOLT_IMPACT; volume = 0.6f; pitch = 1.3f; }
        else if (any(move, "fire flame phoenix dragon kagutsuchi molten wyrm")) { s = SoundEvents.BLAZE_SHOOT; pitch = 0.8f; }
        else if (any(move, "ice hush guard_break mirror")) s = SoundEvents.GLASS_BREAK;
        else if (any(move, "tide whirlpool water riptide swamp spring")) s = SoundEvents.TRIDENT_RIPTIDE_1.value();
        else if (hero.equals("rosalina")) { s = SoundEvents.NOTE_BLOCK_CHIME.value(); volume = 1f; pitch = 0.8f + p.getRandom().nextFloat() * 0.5f; }
        else if (any(move, "tear drops heal dawn blessing cure purify cleanse prayer herb garden wisp repair")) { s = SoundEvents.AMETHYST_BLOCK_CHIME; volume = 1.2f; pitch = 1.1f; }
        else if (any(move, "wall sanctuary shell shield rock_shell ward riposte earth")) s = SoundEvents.BEACON_ACTIVATE;
        else if (hero.equals("formar")) { s = SoundEvents.ARROW_SHOOT; volume = 1f; pitch = 0.9f; }
        else if (any(move, "roar beast_form tiger bear panther")) { s = SoundEvents.RAVAGER_ROAR; volume = 0.5f; pitch = 1.3f; }
        else if (any(move, "slash sword claws sweep slaughter asura peerless thrust cut cleave fists blow bash")) { s = SoundEvents.PLAYER_ATTACK_SWEEP; volume = 1f; pitch = 0.8f; }
        else if (hero.equals("merle")) { s = SoundEvents.IRON_GOLEM_ATTACK; pitch = 0.8f; }
        else if (hero.equals("luke")) { s = SoundEvents.WITHER_SHOOT; volume = 0.4f; pitch = 0.7f; }
        else if (any(move, "wind gale step charge flying karma roll")) s = SoundEvents.BREEZE_SHOOT;
        else if (any(move, "abyss gravity")) { s = SoundEvents.PORTAL_TRIGGER; volume = 0.25f; pitch = 1.6f; }
        else { s = SoundEvents.ILLUSIONER_CAST_SPELL; volume = 0.6f; }
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, volume, pitch);
    }
}

package com.newuniverse.nusmp.saiyan;

import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.config.api.Comment;
import io.github.manasmods.manascore.config.api.ManasConfig;
import io.github.manasmods.tensura.config.race.RaceConfig;

/** Why: the tree's numbers in {@code config/anime_multiverse/saiyan_races.toml}, read like Tensura's own race numbers (a changed stat needs a restart). Defaults are {@link SaiyanTree}'s. */
public class SaiyanTreeConfig extends ManasConfig {
    @Comment("false = the Saiyan has no further evolutions and a Human can not become a Half-Saiyan (the races stay registered so saves load).")
    public boolean tree = true;

    @Comment("true = only a Human can take the Saiyan blood from the vial or a wish, and the higher Saiyan steps can not be wished for. false = any race, as before.")
    public boolean humansOnly = true;
    @Comment("Chance (0 to 1) that the Goku boss drops a Saiyan Blood Vial.")
    public double vialDropChance = 0.25;

    @Comment("false = the race gives and applies no race skills.")
    public boolean traits = true;

    @Comment("true = the step in the tree opens forms (at once, God, Blue and Ultra Instinct without the Son Goku Ultimate) and other branches stay locked. false = every form is earned the old way.")
    public boolean formsByBranch = true;

    @Comment("true = a player with an old race stage (Primal, Divine, Autonomous Martial God) moves to the matching tree step at login, and the old stages stop adding buffs. false = old stages as before.")
    public boolean carryOldStages = true;

    @Comment("true = each step of the tree gives one skill you press (an existing Saiyan move, without its old training or Son Goku lock). false = the moves stay on the old keys and locks only.")
    public boolean moveSkills = true;

    @Comment("true = a Saiyan's Ki is Tensura AURA (battle aura, not magic): Saiyan moves, forms and Dragon Ball skills are paid in aura and the race has a big aura pool and a small magicule pool. false = Ki is the magicule pool, as before.")
    public boolean kiUsesAura = true;

    @Comment("true = each step of the tree also gives its signature move from the show as a Unique skill (paid in aura).")
    public boolean signatureSkills = true;

    @Comment("The tree steps that have their monkey tail (each step's tail looks different). Evolving to a step that is not listed takes it away. Empty = no tails.")
    public java.util.List<String> tailSteps = new java.util.ArrayList<>(java.util.List.of("saiyan", "elite_saiyan", "super_saiyan_blood", "primal_saiyan", "primal_king", "half_saiyan"));

    @Comment("true = a Dragon Ball wish can move a Saiyan to another step of the same tier (another branch). The old branch's skills are lost.")
    public boolean branchWish = true;

    @Comment("false = Ki Blast is only a mode of the Saiyan Prodigy skill. true = the first step also gives Ki Blast as a skill of its own (Unique), as before.")
    public boolean kiBlastOwnSkill = false;

    @Comment("true = every Saiyan move but Ki Blast has a real wait. false = the short waits, as before.")
    public boolean longCooldowns = true;

    @Comment("Seconds of using the Saiyan Prodigy for one mastery point. 1 = as before.")
    public int prodigyMasterySeconds = 30;

    @Comment("true = Ki Sense feels only players and people, and outlines them. false = every creature, as before.")
    public boolean kiSenseBattleWill = true;

    @Comment("true = the flight trail is one smooth ribbon that stays on the flyer. false = separate straight pieces, as before.")
    public boolean smoothFlightTrail = true;

    @Comment("true = the first three flight tiers fly a little faster. false = the old speeds.")
    public boolean quickerEarlyFlight = true;

    @Comment("true = Ki attacks and signature moves deal their own damage type (anime_multiverse:saiyan_ki: ignores armour, is not magic). false = magic or a plain blow, as before.")
    public boolean kiDamageType = true;

    @Comment("true = Saiyan attacks also hurt creatures that are not hostile (animals, villagers, golems, target dummies), never pets, summons or team mates. false = hostile creatures only, as before.")
    public boolean hitCalm = true;

    @Comment("true = pressing a Saiyan move wakes the Ki of a Saiyan who never sat still for it. false = the move only answers that the Ki sleeps, as before.")
    public boolean moveAwakens = true;

    @Comment("A signature move never costs more than this percent of the Saiyan's full aura, so a new Saiyan can use it too. 100 = the full price, as before.")
    public double signatureAuraCap = 25;

    @Comment("true = each evolution step gives the Ki moves a least strength, however low the Battle Power is (one fifth of full strength per tier of the tree). false = Battle Power alone, as before.")
    public boolean stepStrength = true;

    @Comment("true = the active form also raises a hit on a player that the balance law had cut, up to the PvP limit per hit (animeMultiversePvpHitCapPercent). false = as before.")
    public boolean formsInPvp = true;

    public Stats saiyan = new Stats(0);
    public Stats elite_saiyan = new Stats(1);
    public Stats super_saiyan_blood = new Stats(2);
    public Stats primal_saiyan = new Stats(3);
    public Stats legendary_saiyan = new Stats(4);
    public Stats divine_saiyan = new Stats(5);
    public Stats primal_king = new Stats(6);
    public Stats true_legendary = new Stats(7);
    public Stats ultra_instinct_saiyan = new Stats(8);
    public Stats ultra_ego_saiyan = new Stats(9);
    public Stats half_saiyan = new Stats(10);
    public Stats hidden_potential_saiyan = new Stats(11);
    public Stats beast_saiyan = new Stats(12);

    public String getFileName() { return "anime_multiverse/saiyan_races"; }

    public static SaiyanTreeConfig get() { return ConfigRegistry.getConfig(SaiyanTreeConfig.class); }

    public static boolean enabled() { return get().tree; }

    /** The stats of the node at this place in {@link SaiyanTree#ALL}. */
    public Stats stats(SaiyanTree.Node n) {
        return new Stats[] {saiyan, elite_saiyan, super_saiyan_blood, primal_saiyan, legendary_saiyan, divine_saiyan, primal_king, true_legendary, ultra_instinct_saiyan, ultra_ego_saiyan,
                half_saiyan, hidden_potential_saiyan, beast_saiyan}[SaiyanTree.ALL.indexOf(n)];
    }

    public static class Stats extends RaceConfig.Default {
        public double epRequirement, minAura, maxAura, minMagicule, maxMagicule, size, maxHealth, maxSpiritualHealth, attack, attackSpeed, knockbackResistance, movementSpeed, swimSpeed;

        public Stats() {}

        Stats(int index) {
            SaiyanTree.Node n = SaiyanTree.ALL.get(index);
            int t = n.tier();
            epRequirement = n.ep();
            double magic = n.aura() >= 40_000 ? n.aura() : n.aura() / 10;      // the step's old magicule share
            minMagicule = maxMagicule = n.aura() / 20;                       // a Saiyan is no mage: the rest of that share is aura (same total EP)
            minAura = maxAura = n.aura() + magic - n.aura() / 20;
            maxHealth = n.health();
            maxSpiritualHealth = n.health() * 6;
            attack = n.attack();
            attackSpeed = new double[] {0.1, 0.3, 0.45, 0.65, 0.9}[t - 1];
            knockbackResistance = 0.1 * (t - 1);
            movementSpeed = new double[] {0.02, 0.06, 0.08, 0.1, 0.13}[t - 1];
            swimSpeed = new double[] {0.2, 0.4, 0.6, 0.8, 1.0}[t - 1];
        }

        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }
}

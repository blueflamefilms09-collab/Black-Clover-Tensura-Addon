package com.newuniverse.nusmp.blackclover;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.newuniverse.nusmp.skill.GrimoireMagicSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import net.minecraft.ChatFormatting;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /anime_multiverse grimoire info <player>
 * /anime_multiverse grimoire roll <player>          (rolls again, normal odds)
 * /anime_multiverse grimoire give <player> <3|4|5>  (guaranteed grimoire)
 * /anime_multiverse grimoire condition <player> <pristine|handled|worn|ruined|own>  (looks only)
 * /anime_multiverse grimoire book <player> <magic> [second magic]  (an unbound book of any magic or of two that merged, to look at its cover and its page sign)
 * /anime_multiverse grimoire canon <player> <owner>  (the book of a named owner)
 * /anime_multiverse grimoire sealcolor <player> <gold|blue|blue_gold|blue_silver>  (looks only)
 * /anime_multiverse grimoire reset <player>         (removes it; they roll again automatically)
 */
public final class GrimoireCommand {
    private GrimoireCommand() {}

    /** The conditions a grimoire can be set to; {@code own} gives it back the one its owner drew. */
    private static final java.util.List<String> CONDITIONS = java.util.List.of("pristine", "handled", "worn", "ruined", "own");

    /** An unbound book of one magic, or of the magic born of two. */
    private static int book(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> ctx, String with) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        MagicType magic = MagicType.lookup(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "magic")), second = with == null ? null : MagicType.lookup(with);
        if (magic == null || with != null && (second == null || second == magic)) { ctx.getSource().sendFailure(Component.literal(magic != null && second == magic ? "Two different magics, please." : "Unknown magic.")); return 0; }
        var stack = GrimoireItem.createUnbound(GrimoireCover.THREE_LEAF, magic, null);
        if (second != null) GrimoireItem.setFusion(stack, magic.name() + ":" + second.name(), com.newuniverse.nusmp.wizard.BornMagic.nameOf(magic, second));
        EntityArgument.getPlayer(ctx, "player").getInventory().placeItemBackInInventory(stack);
        ctx.getSource().sendSuccess(() -> Component.literal("Gave a grimoire of " + magic.name().toLowerCase(java.util.Locale.ROOT) + (second == null ? "" : " and " + second.name().toLowerCase(java.util.Locale.ROOT))), true);
        return 1;
    }

    /** The grimoire of a magic, by its name ("chain"), or null. */
    private static com.newuniverse.nusmp.book.GrimoireBook bookOf(String magic) {
        for (var h : NUSkills.BOOKS) if (h.getId().getPath().equalsIgnoreCase("book_" + magic)) return h.get();
        return null;
    }

    public static void register(RegisterCommandsEvent event) {
        // Players: accept a devil contract (only while holding a Devil Contract).
        event.getDispatcher().register(Commands.literal("devilpact").then(Commands.literal("accept")
                .then(Commands.argument("price", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, b) -> { b.suggest("maxhp"); b.suggest("seal"); b.suggest("tax"); b.suggest("half"); b.suggest("eye_left"); b.suggest("eye_right"); return b.buildFuture(); })
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            var contract = com.newuniverse.nusmp.item.NUItems.DEVIL_CONTRACT.get();
                            net.minecraft.world.item.ItemStack held = p.getMainHandItem().is(contract) ? p.getMainHandItem() : p.getOffhandItem();
                            if (!held.is(contract)) { ctx.getSource().sendFailure(Component.literal("Hold a Devil Contract.")); return 0; }
                            String price = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "price");
                            if (!com.newuniverse.nusmp.book.ForbiddenMagic.bind(p, price)) return 0;
                            held.shrink(1);
                            return 1;
                        }))));
        event.getDispatcher().register(Commands.literal("anime_multiverse").requires(s -> s.hasPermission(2))
                .then(Commands.literal("grimoire")
                        .then(Commands.literal("info").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            var skills = SkillAPI.getSkillsFrom(p);
                            var inst = NUSkills.allGrimoireSkillIds().stream().map(skills::getSkill)
                                    .filter(java.util.Optional::isPresent).map(java.util.Optional::get).findFirst();
                            String soul = NightmareSouls.soulTypeOf(p);
                            String text = p.getName().getString() + " | soul type: " + (soul == null ? "not assigned" : soul)
                                    + " | rolled: " + GrimoireAcceptance.hasRolled(p) + " | "
                                    + inst.map(i -> GrimoireMagicSkill.describe(p, i)).orElse("no grimoire");
                            ctx.getSource().sendSuccess(() -> Component.literal(text), false);
                            return 1;
                        })))
                        .then(Commands.literal("pick").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("page", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(ctx -> {
                            ServerPlayer t = EntityArgument.getPlayer(ctx, "player");
                            boolean done = com.newuniverse.nusmp.grimoireone.SpellPick.pick(t, com.newuniverse.nusmp.grimoireone.SpellPick.slot(t), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "page"));
                            if (done) ctx.getSource().sendSuccess(() -> Component.literal("Picked."), true);
                            else ctx.getSource().sendFailure(Component.literal("Refused: no grimoire on a slot, a sealed or missing page, or grimoire.spellPicker is off."));
                            return done ? 1 : 0;
                        }))))
                        .then(Commands.literal("despair").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {    // the death roll, forced
                            boolean done = com.newuniverse.nusmp.grimoire.LeafRules.despair(EntityArgument.getPlayer(ctx, "player"), 0.0);
                            if (done) ctx.getSource().sendSuccess(() -> Component.literal("The grimoire darkened."), true);
                            else ctx.getSource().sendFailure(Component.literal("No four-leaf or double-spade grimoire (or the chance is 0)."));
                            return done ? 1 : 0;
                        })))
                        .then(Commands.literal("cover").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {      // canon leaves: cover, meaning, leaf power, cost, luck, devil share
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            var g = GrimoirePages.grimoireOf(p);
                            if (g.isEmpty()) { ctx.getSource().sendFailure(Component.literal(p.getName().getString() + " has no grimoire.")); return 0; }
                            String text = com.newuniverse.nusmp.grimoire.CanonLeaves.describe(p, GrimoirePages.coverOf(g.get()));
                            ctx.getSource().sendSuccess(() -> Component.literal(text), false);
                            return 1;
                        })))
                        .then(Commands.literal("roll").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            int leaves = GrimoireAcceptance.roll(p, NightmareSouls.soulTypeOf(p));
                            ctx.getSource().sendSuccess(() -> Component.literal("Rolled: " + (leaves == 0 ? "no grimoire" : leaves + " leaves")), true);
                            return leaves;
                        })))
                        .then(Commands.literal("give").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("leaves", IntegerArgumentType.integer(3, 5)).executes(ctx -> {
                                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                    GrimoireAcceptance.grant(p, IntegerArgumentType.getInteger(ctx, "leaves"), NightmareSouls.soulTypeOf(p));
                                    return 1;
                                }))))
                        .then(Commands.literal("setcover").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("cover", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> { for (GrimoireCover g : GrimoireCover.values()) b.suggest(g.name().toLowerCase()); return b.buildFuture(); })
                                        .executes(ctx -> {
                                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                            GrimoireCover cover = GrimoireCover.byName(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "cover").toUpperCase(), 3);
                                            var g = GrimoirePages.grimoireOf(p);
                                            if (g.isEmpty()) { ctx.getSource().sendFailure(Component.literal("No grimoire.")); return 0; }
                                            Devil devil = Devil.byName(g.get().getOrCreateTag().getString("Devil"));
                                            if (cover.isForbidden() && devil == null) devil = GrimoireAcceptance.randomDevil(p.getRandom());
                                            GrimoireAcceptance.grantExact(p, cover, GrimoirePages.magicOf(g.get()), cover.isForbidden() ? devil : null);
                                            return 1;
                                        }))))
                        .then(Commands.literal("book").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("magic", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(MagicType.values()).filter(m -> !m.removed()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                                        .executes(ctx -> book(ctx, null))
                                        .then(Commands.argument("second", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(MagicType.values()).filter(m -> !m.removed()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                                                .executes(ctx -> book(ctx, com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "second")))))))
                        .then(Commands.literal("canon").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("owner", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.newuniverse.nusmp.grimoire.CanonBook.values()).map(com.newuniverse.nusmp.grimoire.CanonBook::id), b))
                                        .executes(ctx -> {
                                            var owner = com.newuniverse.nusmp.grimoire.CanonBook.byId(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "owner"));
                                            if (owner == null) { ctx.getSource().sendFailure(Component.literal("Unknown owner.")); return 0; }
                                            EntityArgument.getPlayer(ctx, "player").getInventory().placeItemBackInInventory(GrimoireItem.createCanon(owner));
                                            ctx.getSource().sendSuccess(() -> Component.literal("Gave the grimoire of " + owner.owner), true);
                                            return 1;
                                        }))))
                        .then(Commands.literal("condition").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("condition", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> { for (String s : CONDITIONS) b.suggest(s); return b.buildFuture(); })
                                        .executes(ctx -> {
                                            int n = CONDITIONS.indexOf(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "condition"));
                                            if (n < 0) { ctx.getSource().sendFailure(Component.literal("One of " + CONDITIONS)); return 0; }
                                            int books = GrimoireItem.mark(EntityArgument.getPlayer(ctx, "player"), GrimoireItem.CONDITION, n == 4 ? -1 : n);
                                            ctx.getSource().sendSuccess(() -> Component.literal(books + " grimoire(s) now " + CONDITIONS.get(n)), true);
                                            return books;
                                        }))))
                        .then(Commands.literal("page").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("page", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                            String arg = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "page").trim();
                                            var g = GrimoirePages.grimoireOf(p);
                                            if (g.isPresent() && g.get().getSkill() instanceof com.newuniverse.nusmp.book.GrimoireBook book) {
                                                int mode = -1;
                                                try { mode = Integer.parseInt(arg) - 1; } catch (NumberFormatException ignored) {
                                                    for (int m = 0; m < book.familyCount(); m++) {
                                                        var pg = book.page(m);
                                                        if (pg.id().equalsIgnoreCase(arg) || pg.name().equalsIgnoreCase(arg)) mode = m;
                                                    }
                                                }
                                                if (mode >= 0 && mode < book.familyCount()) {
                                                    com.newuniverse.nusmp.book.GrimoireBook.unlock(g.get(), mode);
                                                    String name = book.page(mode).name();
                                                    ctx.getSource().sendSuccess(() -> Component.literal("Unlocked page: " + name), true);
                                                    return 1;
                                                }
                                                StringBuilder list = new StringBuilder("Pages: ");
                                                for (int m = 0; m < book.familyCount(); m++) list.append(m + 1).append("=").append(book.page(m).id()).append(m + 1 < book.familyCount() ? ", " : "");
                                                ctx.getSource().sendFailure(Component.literal("No page '" + arg + "'. " + list));
                                                return 0;
                                            }
                                            var rl = net.minecraft.resources.ResourceLocation.tryParse(arg);
                                            var skill = rl == null ? null : SkillAPI.getSkillRegistry().get(rl);
                                            if (skill == null) { ctx.getSource().sendFailure(Component.literal("Unknown page: " + arg)); return 0; }
                                            GrimoirePages.grant(p, skill);
                                            return 1;
                                        }))))
                        .then(Commands.literal("crafted").then(Commands.argument("player", EntityArgument.player())                    // the crafted Reinforcement spells: write one, all four, or wipe them, without the page
                                .then(crafted("give", true)).then(crafted("take", false))))
                        .then(Commands.literal("sealcolor").then(Commands.argument("player", EntityArgument.player())                  // the colour of a player's Sealing Magic (players pick their own with /sealcolor)
                                .then(Commands.argument("color", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(com.newuniverse.nusmp.seal.SealTint.values()).map(t -> t.id), b))
                                        .executes(ctx -> {
                                            var tint = com.newuniverse.nusmp.seal.SealTint.byId(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "color"));
                                            if (tint == null) { ctx.getSource().sendFailure(Component.literal("One of gold, blue, blue_gold, blue_silver")); return 0; }
                                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                            com.newuniverse.nusmp.seal.SealColor.set(p, tint);
                                            ctx.getSource().sendSuccess(() -> Component.literal("Seals of " + p.getName().getString() + ": " + tint.label), true);
                                            return 1;
                                        }))))
                        .then(Commands.literal("mix").then(Commands.argument("player", EntityArgument.player())                        // shows the six forms two magics make together; no damage, nothing is learned
                                .then(Commands.argument("first", com.mojang.brigadier.arguments.StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(MagicType.values()).filter(m -> !m.removed()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                                        .then(Commands.argument("second", com.mojang.brigadier.arguments.StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(MagicType.values()).filter(m -> !m.removed()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                                                .executes(ctx -> {
                                                    String[] n = {com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "first"), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "second")};
                                                    MagicType[] m = new MagicType[2];
                                                    for (int i = 0; i < 2; i++) for (MagicType t : MagicType.values()) if (t.name().equalsIgnoreCase(n[i])) m[i] = t;
                                                    if (m[0] == null || m[1] == null || m[0] == m[1]) { ctx.getSource().sendFailure(Component.literal("Name two different magics, e.g. eye briar")); return 0; }
                                                    com.newuniverse.nusmp.book.SignatureSpell.show(EntityArgument.getPlayer(ctx, "player"), m[0], m[1]);
                                                    ctx.getSource().sendSuccess(() -> Component.literal("Showing " + m[0].word + " + " + m[1].word + (com.newuniverse.nusmp.vfx.MixSpells.has(m[0].name(), m[1].name()) ? ": " + String.join(", ", com.newuniverse.nusmp.vfx.MixSpells.name(m[0].name(), m[1].name(), 0), com.newuniverse.nusmp.vfx.MixSpells.name(m[0].name(), m[1].name(), 1), com.newuniverse.nusmp.vfx.MixSpells.name(m[0].name(), m[1].name(), 2)) + ", then the six old forms" : "") + " (visual.solidMixes in anime_multiverse/grimoire-client.toml chooses the 3D look of the old forms)" + (com.newuniverse.nusmp.wizard.MagicFlavors.neverMix(m[0], m[1]) ? ". Fire and water: no player is given this mix (wizard.fireAndWaterNeverMix)" : "")), false);
                                                    return 1;
                                                })))))
                        .then(Commands.literal("show").then(Commands.argument("player", EntityArgument.player())                       // casts any page of any magic at once: no grimoire, cost, cooldown or learning. It is the real spell: it hits
                                .then(Commands.argument("magic", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(MagicType.values()).filter(m -> !m.removed()).map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                                        .then(Commands.argument("page", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .suggests((c, b) -> { var k = bookOf(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "magic")); for (int m = 0; k != null && m < k.pages().size(); m++) b.suggest(k.page(m).id()); return b.buildFuture(); })
                                                .executes(ctx -> {
                                                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                                    String page = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "page");
                                                    var k = bookOf(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "magic"));
                                                    for (int m = 0; k != null && m < k.pages().size(); m++) {
                                                        var pg = k.page(m);
                                                        if (!pg.id().equalsIgnoreCase(page)) continue;
                                                        final int mode = m;
                                                        com.newuniverse.nusmp.balance.BalanceLaw.endControl(p);
                                                        boolean ok = com.newuniverse.nusmp.core.magic.profile.SafeCast.run(k.magicId(), p.level().getGameTime(), p, () -> pg.cast().cast(k, k.createDefaultInstance(), p, mode));
                                                        ctx.getSource().sendSuccess(() -> Component.literal((ok ? "Showing " : "Nothing to aim at for ") + pg.name()), false);
                                                        return ok ? 1 : 0;
                                                    }
                                                    ctx.getSource().sendFailure(Component.literal("No such magic or page."));
                                                    return 0;
                                                })))))
                        .then(Commands.literal("turn").then(Commands.argument("player", EntityArgument.player())                       // opens a floating grimoire at a spell, to look at its pages; unlocks nothing
                                .then(Commands.argument("page", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(com.newuniverse.nusmp.book.GrimoireSummon.pagesOf(EntityArgument.getPlayer(c, "player")), b))
                                        .executes(ctx -> {
                                            String page = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "page");
                                            if (!com.newuniverse.nusmp.book.GrimoireSummon.turnTo(EntityArgument.getPlayer(ctx, "player"), page)) { ctx.getSource().sendFailure(Component.literal("No floating grimoire with the page '" + page + "'.")); return 0; }
                                            ctx.getSource().sendSuccess(() -> Component.literal("The grimoire turns to " + page), true);
                                            return 1;
                                        }))))
                        .then(Commands.literal("spirit").then(Commands.literal("release")
                                .then(Commands.argument("spirit", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> { for (String n : new String[]{"Salamander", "Undine", "Sylph", "Gnome"}) b.suggest(n); return b.buildFuture(); })
                                        .executes(ctx -> {
                                            String sp = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "spirit");
                                            boolean ok = com.newuniverse.nusmp.book.SpiritSlots.get(ctx.getSource().getServer()).release(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal(ok ? sp + " is free to choose a new mage." : sp + " had no mage."), true);
                                            return ok ? 1 : 0;
                                        }))))
                        .then(Commands.literal("awaken_anti").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            boolean ok = com.newuniverse.nusmp.antimagic.AntiMagic.awaken(p);   // 0.48: inside the Anti-Magic grimoire
                            ctx.getSource().sendSuccess(() -> Component.literal(ok ? "Awakened " + p.getName().getString() : "Already awakened"), true);
                            return ok ? 1 : 0;
                        })))
                        .then(Commands.literal("spirit_info").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            var tr = com.newuniverse.nusmp.book.SpiritBond.trait(com.newuniverse.nusmp.book.ForbiddenMagic.data(p).getString("nusmp_spirit_trait"));
                            String msg = !com.newuniverse.nusmp.book.SpiritBond.bonded(p) ? p.getName().getString() + " has no spirit bond."
                                    : p.getName().getString() + ": trait " + (tr == null ? "?" : tr.name()) + ", trust " + com.newuniverse.nusmp.book.SpiritBond.trust(p)
                                    + "/100, fatigue stage " + com.newuniverse.nusmp.book.SpiritBond.fatigue(p)
                                    + (com.newuniverse.nusmp.book.SpiritBond.incarnate(p) ? ", incarnated as " + com.newuniverse.nusmp.book.SpiritBond.trueName(p) : "");
                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                            return 1;
                        })))
                        .then(Commands.literal("spirit_trust").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(-100, 100)).executes(ctx -> {
                                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                    com.newuniverse.nusmp.book.SpiritBond.addTrust(p, IntegerArgumentType.getInteger(ctx, "amount"), "admin");
                                    ctx.getSource().sendSuccess(() -> Component.literal("Trust now " + com.newuniverse.nusmp.book.SpiritBond.trust(p)), true);
                                    return 1;
                                }))))
                        .then(Commands.literal("spirit_body").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("kind", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> { for (var k : com.newuniverse.nusmp.entity.ElementalSpiritLordEntity.Kind.values()) b.suggest(k.name().toLowerCase()); return b.buildFuture(); })
                                        .executes(ctx -> {                                                                             // 0.102: admin: call a Black Clover Spirit Lord's body
                                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                            var k = com.newuniverse.nusmp.entity.ElementalSpiritLordEntity.Kind.byName(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "kind").toUpperCase());
                                            com.newuniverse.nusmp.entity.ElementalSpiritLordEntity.toggle(p, k, true);
                                            return 1;
                                        }))))
                        .then(Commands.literal("spirit_lord").then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("kind", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((c, b) -> { for (var k : com.newuniverse.nusmp.entity.SpiritLordEntity.Kind.values()) b.suggest(k.name().toLowerCase()); return b.buildFuture(); })
                                        .executes(ctx -> {
                                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                                            var k = com.newuniverse.nusmp.entity.SpiritLordEntity.Kind.byName(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "kind").toUpperCase());
                                            com.newuniverse.nusmp.entity.SpiritLordEntity.toggle(p, k);
                                            return 1;
                                        }))))
                        .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                            com.newuniverse.nusmp.rebirth.GrimoireErasure.skills(p);                          // the same erasure the Sigil of Rebirth starts from
                            ctx.getSource().sendSuccess(() -> Component.literal("Reset " + p.getName().getString() + "'s grimoire."), true);
                            return 1;
                        })))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> crafted(String word, boolean known) {
        var root = Commands.literal(word).then(Commands.literal("all").executes(ctx -> crafted(ctx, null, known)));
        for (var m : com.newuniverse.nusmp.book.CraftedSpells.Metal.values()) root.then(Commands.literal(m.key()).executes(ctx -> crafted(ctx, m, known)));
        return root;
    }

    private static int crafted(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> ctx, com.newuniverse.nusmp.book.CraftedSpells.Metal metal, boolean known)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
        com.newuniverse.nusmp.book.CraftedSpells.set(p, metal, known);
        int n = com.newuniverse.nusmp.book.CraftedSpells.count(p);
        ctx.getSource().sendSuccess(() -> Component.literal(p.getName().getString() + " has " + n + " of 4 Reinforcement spells"), true);
        return 1;
    }
}

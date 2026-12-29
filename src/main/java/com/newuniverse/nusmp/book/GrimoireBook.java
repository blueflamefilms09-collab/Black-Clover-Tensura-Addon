package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.blackclover.TimeStop;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.magic.Element;
import io.github.manasmods.tensura.ability.magic.spiritual.SpiritualMagic;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A grimoire = a Tensura UNIQUE skill (gold name, Unique list). The book item is only the key.
 * Select a page and release the Tensura skill key to cast immediately. Cost goes
 * through getMagiculeCost + EnergyHelper.isOutOfEnergy, damage through createSource with Tensura
 * damage types, cooldowns through instance.setCoolDown(cooldown, mode) only after a successful cast.
 *
 * Modes: the family's pages (mode 0 unlocked, the rest open by mastery: multiverse.MasteryPages), then Spirit Dive
 * (element books, Spirit Lord gate) and Devil Union (five-leaf / triple-spade covers only).
 */
public abstract class GrimoireBook extends Skill {
    public static final int CAST_TICKS = 20, CAST_TICKS_MASTERED = 8;
    public final MagicType magic;
    public final int color;
    private final ResourceLocation icon;
    /** Guide P3 #17: the page list is built completely, then published through ONE volatile field, so the client and server threads of a single-player game never see a half built or mixed list. */
    private record PageCache(int version, boolean fifteen, boolean ultimate, List<BookPage> pages) {}
    private volatile PageCache cache;

    protected GrimoireBook(MagicType magic, int color) {
        this(magic, color, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/grimoire/" + magic.name().toLowerCase() + ".png"));
    }

    protected GrimoireBook(MagicType magic, int color, ResourceLocation icon) {
        super(Skill.SkillType.UNIQUE);
        this.magic = magic;
        this.color = color;
        this.icon = icon;
    }

    /** 0.47: a book of another Tensura skill class (Kotodama is God-class: ULTIMATE). */
    protected GrimoireBook(MagicType magic, int color, Skill.SkillType type) {
        super(type);
        this.magic = magic;
        this.color = color;
        this.icon = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/grimoire/" + magic.name().toLowerCase() + ".png");
    }

    // ---------------------------------------------------------------- 1.27.0: what a book calls itself (a merged book answers dynamically)
    /** The magic this book casts RIGHT NOW: its fixed magic (the retired merged-magic skills answer a placeholder). */
    public MagicType magicNow() { return magic; }

    /**
     * 5.94.0: the character whose grimoire the local player holds, by magic name ("WIND" -> "Yuno"), filled by the client every second (a name only, no game state). The skill
     * menu shows "Yuno's Wind Magic" instead of "Wind Magic" while it is the Yuno book; a plain grimoire keeps its name. Empty on a dedicated server.
     */
    public static volatile java.util.Map<String, String> canonOwners = java.util.Map.of();

    @Override
    public net.minecraft.network.chat.MutableComponent getName() {
        net.minecraft.network.chat.MutableComponent base = super.getName();
        String who = magic == null ? null : canonOwners.get(magic.name());
        return who == null || base.getString().contains("'s ") ? base : net.minecraft.network.chat.Component.literal(who + "'s ").append(base);   // the hero grimoires already carry a name
    }

    /** The id the fault guard and the profile registry know this book by: "FLAME", or "merged:flame+water" for a merged book. */
    public String magicId() { return magic.name(); }

    /** How the book names its magic in messages and chants. */
    public String magicLabel() { return magic.displayName; }

    /** The glow colour of this book's chant circle (a merged book blends its parents'). */
    public int colorNow() { return color; }

    /** The colour this player's spells of the book are sent in (Sealing Magic: the one they picked). */
    protected int colorFor(ServerPlayer p) { return color; }

    /** 1.27.0: changes whenever the book's family pages change (a merged book whose definition changed); fixed for every other book, so their page list is built once. */
    protected int pagesVersion() { return 0; }

    /** 1.27.0: does this book get the universal pages (Devil Union, Summon, Store / Draw Weapon, Mana Strike / Zone, the wizard's spells)? Not the Forbidden book, not a merged book. */
    protected boolean universalPages() { return !(this instanceof ForbiddenBook); }

    /** 1.27.0: whose floating grimoire flips its pages when the player switches spell (null = any). */
    protected MagicType summonMagic() { return this instanceof ForbiddenBook ? null : magic; }

    /** Does learning this book hand over a physical grimoire item? (Not for a merged book: its parents' grimoires stay the keys.) */
    protected boolean givesGrimoireItem() { return !(this instanceof ForbiddenBook); }

    /** The family's own pages, mode order (mode 0 = starter). */
    protected abstract List<BookPage> familyPages();

    /** Tensura damage type for this book. */
    public abstract ResourceKey<DamageType> damageType();

    /** Element for Spirit Dive, or null if this book has no spirit. */
    public Element spiritElement() { return null; }
    public String spiritName() { return null; }

    // ---------------------------------------------------------------- pages / modes
    public final List<BookPage> pages() {
        int version = pagesVersion();
        boolean fifteen = com.newuniverse.nusmp.book.pages15.Pages15.enabled();
        boolean ultimate = com.newuniverse.nusmp.ultimate.UltimatePages.enabled();      // Ultimate Magic (ultimate.enabled): a book list is rebuilt when the setting flips
        PageCache c = cache;
        if (c == null || version != c.version() || fifteen != c.fifteen() || ultimate != c.ultimate()) {
            List<BookPage> l = new ArrayList<>(familyAll());
            if (spiritElement() != null) {
                l.add(BookPage.signature("spirit_dive", "Spirit Dive", GrimoireBook::spiritDive).withCooldown(0));
                l.add(BookPage.signature("spirit_channeling", "Spirit Burst", GrimoireBook::channel));
            }
            if (universalPages()) l.add(BookPage.signature("devil_union", "Devil Union", GrimoireBook::devilUnion));
            // base ability, last so every existing page keeps its mode number: free, instant, no chant
            if (universalPages()) l.add(new BookPage(SUMMON_ID, "Summon Grimoire", "Summon Grimoire", 0, 0, 0, (b, i, p, m) -> true));
            if (universalPages()) {                                                 // 0.54: as in the show, a weapon goes back into the book and comes out again
                l.add(new BookPage(STORE_ID, "Store Weapon", "Store Weapon", 0, 0, 0, (b, i, p, m) -> true));
                l.add(new BookPage(DRAW_ID, "Draw Weapon", "Draw Weapon", 0, 0, 0, (b, i, p, m) -> true));
                // 1.5.0: the Mana Zone in every grimoire (appended last, so no mode number moves)
                l.add(new BookPage(STRIKE_ID, "-", "-", 0, 0, 0, (b, i, p, m) -> false));   // Mana Strike was scrapped (owner): an empty, hidden page holds its number so no other mode moves
                l.add(new BookPage(ZONE_ID, "Mana Zone", "Mana Zone", 0, 0, 0, (b, i, p, m) -> true));
                l.addAll(SignatureSpell.pages());                                       // 1.16.0: the wizard's own spells, appended last
                l.add(com.newuniverse.nusmp.mana.zone.ManaZoneActions.volleyPage());     // 1.99.0: the Mana Zone's offence and its pressurised space, appended after everything (late-game gate: see usable)
                l.add(com.newuniverse.nusmp.mana.zone.ManaZoneActions.spacePage());
                l.add(com.newuniverse.nusmp.mana.zone.TrueMagic.page());                 // 1.99.0: True Magic (Mana Method): the real element from a rune array, natural attributes only, same late-game gate
                l.addAll(com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.pages());   // 3.0.0: the spirit control pages (Summon / Release, Combat Mode, the spirit's abilities), appended after everything; hidden unless a spirit of this magic answers the player
                l.addAll(com.newuniverse.nusmp.mana.method.ManaMethodPages.pages());       // Mana Method: the Mana Method pages (Flame, Water, Wind, Earth and True Magic Rune), appended after the spirit pages; late-game gate, see usable
                l.addAll(CraftedSpells.pages());                                          // the four crafted Reinforcement spells, last; hidden until the player wrote them
            }
            c = new PageCache(version, fifteen, ultimate, l);
            cache = c;
        }
        return c.pages();
    }

    public int familyCount() { return familyAll().size(); }

    private record FamilyCache(List<BookPage> base, boolean fifteen, boolean ultimate, List<BookPage> all) {}
    private volatile FamilyCache family;
    /** The family's pages followed by the pages the character spell sets of the squad captains / Spade / Heart / Diamond / Seabed append to this book (book.CharacterPagesRest; the same list when none). */
    private List<BookPage> familyAll() {
        List<BookPage> f = familyPages();
        boolean fifteen = com.newuniverse.nusmp.book.pages15.Pages15.enabled();      // server setting magic.pagesFifteen: false = the old lists
        boolean ultimate = com.newuniverse.nusmp.ultimate.UltimatePages.enabled();
        FamilyCache fc = family;
        if (fc != null && fc.base() == f && fc.fifteen() == fifteen && fc.ultimate() == ultimate) return fc.all();
        if (getRegistryName() == null) return f;
        List<BookPage> built = com.newuniverse.nusmp.ultimate.UltimatePages.append(getRegistryName().getPath(), com.newuniverse.nusmp.book.pages15.Pages15.append(getRegistryName().getPath(), BasicPages.append(getRegistryName().getPath(), CharacterPagesRest.append(getRegistryName().getPath(), f))));      // Ultimate Magic (ultimate.UltimatePages): the Ultimate is the very last family page of its book; basic grimoires (docs/magic/basic_grimoires.md): the generic anime pages go next to last; the "15 spells for every grimoire" pages (book.pages15) go last of all
        family = new FamilyCache(f, fifteen, ultimate, built);
        return built;
    }

    /**
     * Anything besides mastery, rank and race that a page waits for before it can open (0.34): character spells, Charmy's
     * Cotton / Food half. Null = nothing; otherwise who or what it waits for, shown to the player once.
     */
    public String pageBlock(ServerPlayer p, ManasSkillInstance inst, int mode) {
        com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit spirit = com.newuniverse.nusmp.spirithold.SpiritHold.spiritOf(this, mode);
        if (spirit != null && !com.newuniverse.nusmp.spirithold.SpiritHold.open(p, spirit)) return "the spirit " + spirit.title;      // a spirit's page waits for the spirit itself
        String ultimateBlock = com.newuniverse.nusmp.ultimate.UltimatePages.block(this, page(mode), p, inst);      // Ultimate Magic: the late-game gate of its page
        if (ultimateBlock != null) return ultimateBlock;
        String block = CharacterSpells.block(this, page(mode), p);
        return block != null ? block : com.newuniverse.nusmp.star.StarPages.block(this, page(mode), p);      // Star nodes: the new Star pages wait for the Grinberryall heir (docs/vfx_remake/star_ingame.md)
    }
    public BookPage page(int mode) { return mode >= 0 && mode < pages().size() ? pages().get(mode) : null; }
    private boolean isDive(int mode) { return page(mode) != null && (page(mode).id().equals("spirit_dive") || page(mode).id().equals("spirit_channeling")); }
    private boolean isUnion(int mode) { return page(mode) != null && page(mode).id().equals("devil_union"); }
    public static final String SUMMON_ID = "summon_grimoire";
    private boolean isSummon(int mode) { return page(mode) != null && page(mode).id().equals(SUMMON_ID); }
    /** 0.54: the last two pages of every grimoire: put the weapon in your hand back into the book, and draw a stored one (anim.WeaponStore). */
    public static final String STORE_ID = "store_weapon", DRAW_ID = "draw_weapon";
    private boolean isStore(int mode) { return page(mode) != null && page(mode).id().equals(STORE_ID); }
    /** 1.5.0: the universal pages (mana.ManaLaw). */
    public static final String STRIKE_ID = "mana_strike", ZONE_ID = "mana_zone";
    private boolean isManaZone(int mode) { return page(mode) != null && page(mode).id().equals(ZONE_ID); }
    /** 1.99.0: the Mana Zone page and the two pages that need it are LATE-GAME: not selectable, listed or castable until the gate (mana.zone.ManaZoneGate) is open. */
    private boolean isZoneGated(int mode) {
        BookPage pg = page(mode);
        return pg != null && (pg.id().equals(ZONE_ID) || pg.id().equals(com.newuniverse.nusmp.mana.zone.ManaZoneActions.VOLLEY_ID) || pg.id().equals(com.newuniverse.nusmp.mana.zone.ManaZoneActions.SPACE_ID)
                || pg.id().equals(com.newuniverse.nusmp.mana.zone.TrueMagic.ID));
    }
    /** 5.23.0: the pages paused by manaMethod.pausedForRework: the True Magic page and the Rune Field (the five Mana Method pages are paused through ManaMethodConfig.enabled). */
    private boolean isRuneRework(int mode) {
        BookPage pg = page(mode);
        return pg != null && (pg.id().equals(com.newuniverse.nusmp.mana.zone.TrueMagic.ID) || pg.id().equals("rune_field"));
    }
    /** The five Mana Method pages (mana.method.ManaMethodPages). */
    private boolean isMethodPage(int mode) { return page(mode) != null && com.newuniverse.nusmp.mana.method.ManaMethodPages.isPage(page(mode).id()); }
    /** 3.0.0: the two toggle pages of the spirit control plane (Summon / Release Spirit, Combat Mode) act on the key press; the ability pages are ordinary casts. */
    private boolean isSpiritToggle(int mode) { return page(mode) != null && com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.isInstant(page(mode).id()); }
    private boolean isSpiritPage(int mode) { return page(mode) != null && com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.isPage(page(mode).id()); }
    private boolean isDrawWeapon(int mode) { return page(mode) != null && page(mode).id().equals(DRAW_ID); }
    /** Pages that act on the key press itself without magicule cost or a cooldown. */
    private boolean instant(int mode) {
        return isSummon(mode) || isStore(mode) || isDrawWeapon(mode) || isManaZone(mode) || isSpiritToggle(mode)
                || this instanceof LegionBook && page(mode) != null && page(mode).id().equals(LegionBook.CHESSBOARD_ID);
    }

    public static boolean isUnlocked(ManasSkillInstance i, int mode) {
        return (mode == 0 || PageBits.has(i.getOrCreateTag(), PageBits.UNLOCKED, mode)) && !(i.getSkill() instanceof GrimoireBook b && com.newuniverse.nusmp.spirithold.SpiritHold.shut(i, b, mode)) && !com.newuniverse.nusmp.charset.CharacterSets.hidden(i, mode);      // character spell sets: a page the bound character never used (or a signature spell, in the basic book) is not in the grimoire
    }

    public static void unlock(ManasSkillInstance i, int mode) {
        PageBits.set(i.getOrCreateTag(), PageBits.UNLOCKED, mode);      // 64 bits: modes 32-63 live in "Unlocked2" (book.UnlockMask), so a 33rd page never aliases the first
        i.markDirty();
    }

    /** Closes a page again (the devil's seal, a forbidden death): clears its bit in both ints. */
    public static void relock(ManasSkillInstance i, int mode) {
        PageBits.clear(i.getOrCreateTag(), PageBits.UNLOCKED, mode);
        i.markDirty();
    }

    /** Can this mode be selected/cast right now? */
    public boolean usable(ManasSkillInstance i, LivingEntity e, int mode) {
        if (mode < familyCount()) return isUnlocked(i, mode);
        if (isDive(mode)) return e instanceof ServerPlayer p ? spiritGateOpen(p) : (e instanceof net.minecraft.world.entity.player.Player cp ? hasSpirit(cp) || com.newuniverse.nusmp.spirithold.SpiritHold.answered(i) : true);      // 5.87.0: the client's own player asks hasSpirit too, so the page is not drawn without the spirit
        if (isUnion(mode)) return cover(i).isForbidden();
        if (isMethodPage(mode)) return com.newuniverse.nusmp.mana.method.ManaMethodPages.usable(this, i, e, page(mode).id());      // Mana Method: the Mana Method pages: 3.8.0 the server setting manaMethod.access (mastery of this grimoire / the Rune State / the Mana Zone gate) and the user's own element; manaMethod.enabled
        if (com.newuniverse.nusmp.mana.method.ManaMethodConfig.paused() && isRuneRework(mode)) return false;      // 5.23.0: the rune spells are paused while they are remade
        if (isZoneGated(mode)) return com.newuniverse.nusmp.mana.zone.ManaZoneManager.gateOpenFor(e);      // 1.99.0: before the instant-page rule below, which used to make the Mana Zone open to everyone
        if (isSpiritPage(mode)) return com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.usable(this, i, e, page(mode).id());      // 3.0.0: shown only while a spirit of this book's magic answers the player (asked after the Mana Zone gate)
        if (isStore(mode)) return com.newuniverse.nusmp.anim.WeaponStore.allowed(this);      // 5.86.0: only Sword Magic and Anti-Magic store weapons
        if (isDrawWeapon(mode)) return com.newuniverse.nusmp.anim.WeaponStore.allowed(this) || com.newuniverse.nusmp.anim.WeaponStore.hasStored(i);
        if (page(mode) != null && CraftedSpells.isPage(page(mode).id())) return CraftedSpells.usable(i, e, page(mode).id());
        if (instant(mode)) return true;
        if (page(mode) != null && page(mode).id().equals(STRIKE_ID)) return false;     // scrapped: never selectable or castable
        if (page(mode) != null && SignatureSpell.isSig(page(mode).id()))                // 1.16.0: the Signature Spell for every wizard, the born spells for a fused book
            return page(mode).id().equals(SignatureSpell.SIG_ID) || SignatureSpell.fused(i);
        return false;
    }

    @Override public ResourceLocation getSkillIcon() { return icon; }
    @Override public int getModes(ManasSkillInstance instance) { return pages().size(); }

    /** The instance names itself with the bound character in front of the magic ("Rades Spirito's Soul Corpse Magic"): see {@link GrimoireSkillInstance}. */
    @Override public io.github.manasmods.tensura.ability.TensuraSkillInstance createDefaultInstance() { return new GrimoireSkillInstance(this); }

    @Override
    public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) {
        int n = pages().size();
        int next = 0;
        for (int step = 1; step <= n; step++) {
            int m = Math.floorMod(mode + (reverse ? -step : step), n);
            if (usable(instance, entity, m)) { next = m; break; }
        }
        // switching spells while the grimoire is summoned flips its pages (server tells everyone watching)
        if (next != mode && entity instanceof ServerPlayer sp) GrimoireSummon.onSpellSwitch(sp, summonMagic(), getModeId(instance, next), reverse);
        return next;
    }

    /** Flips the summoned grimoire to a page picked from the spell book or wheel. */
    public void turnTo(ServerPlayer p, ManasSkillInstance i, int mode) { GrimoireSummon.onSpellSwitch(p, summonMagic(), getModeId(i, mode), false); }

    @Override public String getModeId(ManasSkillInstance instance, int mode) { BookPage p = page(mode); return p == null ? "none" : p.id(); }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
        BookPage p = page(mode);
        if (p == null) return Component.literal("?");
        if (p.id().equals(STRIKE_ID)) return Component.literal("-").withStyle(ChatFormatting.DARK_GRAY);
        if (com.newuniverse.nusmp.charset.CharacterSets.hidden(instance, mode)) return Component.literal("-").withStyle(ChatFormatting.DARK_GRAY);      // character spell sets: not a page of this grimoire at all
        if (com.newuniverse.nusmp.spirithold.SpiritHold.shut(instance, this, mode)) return Component.literal("Sealed Page (" + spiritName() + ")").withStyle(ChatFormatting.DARK_GRAY);
        if (mode < familyCount() && !isUnlocked(instance, mode)) return Component.literal("Sealed Page").withStyle(ChatFormatting.DARK_GRAY);
        if (mode >= familyCount() && !usable(instance, null, mode)) return Component.literal(com.newuniverse.nusmp.core.discovery.DiscoveryRules.QUESTION).withStyle(ChatFormatting.DARK_GRAY);   // 1.27.0: a base page that cannot be used yet stays hidden
        int cd = instance.getCoolDown(mode);   // ManasCore cooldowns are in seconds
        String shown = isSpiritPage(mode) ? com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.label(instance, p) : SignatureSpell.pageName(instance, p);      // 3.0.0: the spirit pages name themselves from the instance's SpiritUi tag                           // 1.16.0: a signature page shows the wizard's own spell name
        return Component.literal(cd > 0 ? shown + " (" + cd + "s)" : shown);
    }

    // ---------------------------------------------------------------- cost & cast loop
    @Override
    public double getMagiculeCost(LivingEntity entity, ManasSkillInstance instance, int mode) {
        BookPage p = page(mode);
        if (p == null) return 0;
        double pct = p.costPercent(), floor = p.costFloor();
        if (com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.isAbilityPage(p.id())) { double[] sc = com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.cost(this, entity, p.id()); pct = sc[0]; floor = sc[1]; }      // 3.0.0: an ability page asks the price of the spirit's ability
        double c = BalanceLaw.cappedCost(entity, pct, floor, com.newuniverse.nusmp.NUConfig.GRIMOIRE_COST_CAP.get()) * cover(instance).cost * com.newuniverse.nusmp.grimoire.GrimoireLeafPower.costFactor(cover(instance)) * com.newuniverse.nusmp.grimoire.CanonLeaves.costFactor(cover(instance), entity);      // 4.84.0: a higher cover asks more mana; canon leaves: the level overreach and the devil's share (x1 when off)
        if (pct <= 0 && floor <= 0) return 0;                       // e.g. Anti-Magic costs nothing
        if (cover(instance).kingdom == com.newuniverse.nusmp.blackclover.Kingdom.HEART && pct >= 20) c *= 0.85; // Mana Method
        if (entity instanceof ServerPlayer sp) c *= com.newuniverse.nusmp.item.MagicGear.costMult(sp) * (1 + ForbiddenMagic.manaTax(sp)) * com.newuniverse.nusmp.mana.ManaLaw.costMult(sp);   // 1.5.0
        if (entity instanceof ServerPlayer mp && com.newuniverse.nusmp.mana.method.ManaMethodPages.isPage(p.id())) c *= com.newuniverse.nusmp.mana.method.ManaMethodPages.costFactor(mp, p.id(), mode);      // 3.6.0: a Mana Method page costs by the charge of the release that is being cast
        if (entity instanceof ServerPlayer solomon) c = com.newuniverse.nusmp.entity.veldanava.skills.SolomonHooks.spellCost(solomon, c);      // 3.18.0: Solomon's Realm of Magic (free) and mastered Infinite Grimoire (half); unchanged for everyone else
        return c;
    }

    @Override public int getMaxHeldTime(ManasSkillInstance instance, LivingEntity entity) { return 200; }

    public int castTicks(ManasSkillInstance i, LivingEntity e) { return com.newuniverse.nusmp.entity.veldanava.skills.SolomonHooks.chantTicks(e, i.isMastered(e) ? CAST_TICKS_MASTERED : CAST_TICKS); }      // 3.18.0: Solomon's Infinite Grimoire / Realm of Magic shorten the chant (the base number for everyone else)

    /** Utility pages act on press; spell pages wait for release so the cast fires only after the key is let go. */
    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof ServerPlayer p)) return;
        if (!instant(mode)) {
            GrimoireSummon.onCast(p, this, getModeId(instance, mode));
            instance.getOrCreateTag().putInt("ChargeMode", mode);
            instance.getOrCreateTag().putInt("PressMode", mode + 1);      // 4.29.2: the page the key went down on (+1, 0 = none): scrolling to another page while the key is held must not cast on release
            instance.getOrCreateTag().putInt("ChargeTicks", 0);
            instance.markDirty();
            if (CastHoldFx.pressed(instance, p.level().getGameTime()) && com.newuniverse.nusmp.firecast.FireCasting.chants(this, p, mode)) com.newuniverse.nusmp.anim.CastAnim.play(p, com.newuniverse.nusmp.anim.CastAnim.CHANT);   // 1.27.0: a repeated press does not replay the chant (the fire styles: Mereoleona does not chant)
        }
        if (isSummon(mode)) { GrimoireSummon.toggle(p, this); return; }
        if (isSpiritToggle(mode)) { com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.press(p, this, instance, page(mode).id()); return; }      // 3.0.0: Summon / Release Spirit and Combat Mode
        if (isStore(mode)) { com.newuniverse.nusmp.anim.WeaponStore.store(p, this, instance); return; }
        if (isDrawWeapon(mode)) { com.newuniverse.nusmp.anim.WeaponStore.draw(p, this, instance); return; }
        if (isManaZone(mode)) {
            boolean wasOn = com.newuniverse.nusmp.mana.ManaLaw.zoneActive(p);
            if (com.newuniverse.nusmp.mana.ManaLaw.toggleZone(p) && !wasOn) com.newuniverse.nusmp.entity.zogratis.LuciusCapabilities.onManaZone(p);      // 1.45.0: switching the zone ON is a massive channel to the god-tier Lucius
            return;
        }
        if (instant(mode)) {
            if (this instanceof LegionBook && page(mode) != null && page(mode).id().equals(LegionBook.CHESSBOARD_ID))
                LegionArts.toggleChessboard(p);
            return;
        }
    }

    @Override
    public boolean onHeld(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int mode) {
        if (!(entity instanceof ServerPlayer p) || instant(mode)) return true;
        int charge = Math.min(castTicks(instance, p), Math.max(0, heldTicks));
        var held = instance.getOrCreateTag();
        boolean changed = held.getInt("ChargeMode") != mode || held.getInt("ChargeTicks") != charge;      // guide P3 #14: a full charge held on sends nothing
        held.putInt("ChargeMode", mode);
        held.putInt("ChargeTicks", charge);
        if (changed || !com.newuniverse.nusmp.NUConfig.gfDirtyOnChange()) instance.markDirty();
        // 1.27.0: one continuous hold circle (start once, grow with the charge, keep-alive) instead of a new circle every 4 ticks; none for a page that cannot be cast
        CastHoldFx.held(instance, p, colorNow(), charge, castTicks(instance, p), castReady(instance, p, mode));
        if (magic == MagicType.SCALE) com.newuniverse.nusmp.scalecast.ScaleCastKit.onHeld(p);      // Scale casting: the Scale stays out while a page is held
        if (com.newuniverse.nusmp.entity.zogratis.LuciusCapabilities.fightOn())          // 1.45.0: a heavy page held long enough is a massive channel to the god-tier Lucius
            com.newuniverse.nusmp.entity.zogratis.LuciusCapabilities.onGrimoireHold(p, page(mode), charge, castTicks(instance, p), castReady(instance, p, mode));
        com.newuniverse.nusmp.firecast.FireCasting.held(this, instance, p, heldTicks, mode);      // fire casting: Leopold's spiral winds while the key is held (nothing for every other caster)
        if (isMethodPage(mode)) com.newuniverse.nusmp.mana.method.RuneHold.onHeld(this, instance, p, heldTicks, mode);      // 3.5.0: the Mana Method measures the hold (hold-to-charge)
        return true;
    }

    @Override
    public void onRelease(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int keyNumber, int mode) {
        if (!(entity instanceof ServerPlayer player) || instant(mode)) return;
        int pressed = instance.getOrCreateTag().getInt("PressMode");
        instance.getOrCreateTag().putInt("PressMode", 0);
        if (pressed != 0 && pressed - 1 != mode) {                                     // 4.29.2: the wheel changed the page during the hold: that release only ends the hold, it is not a cast
            instance.getOrCreateTag().putInt("ChargeTicks", 0);
            instance.markDirty();
            CastHoldFx.released(instance, player, colorNow(), false, 0, 0f);
            return;
        }
        if (com.newuniverse.nusmp.firecast.FireCasting.release(this, instance, player, heldTicks, mode)) return;      // fire casting: Mereoleona readies the page (the fists release it); Leopold fixes his spiral level
        long now = player.level().getGameTime();
        long pendingUntil = instance.getOrCreateTag().getLong("PendingCastUntil");
        int charge = Math.min(castTicks(instance, player), Math.max(0, heldTicks));
        float chargePower = charge / (float) castTicks(instance, player);
        int windup = instance.isMastered(player) ? 4 : 7;
        // 1.27.0: the hold circle ends (or a tap gets its one release circle) even when an earlier cast is still winding up; none for a page that cannot be cast
        CastHoldFx.released(instance, player, colorNow(), pendingUntil <= now && castReady(instance, player, mode), windup, chargePower);
        if (com.newuniverse.nusmp.entity.zogratis.LuciusCapabilities.fightOn())          // 1.45.0: releasing a heavy page that was held long enough is a launched devastating attack
            com.newuniverse.nusmp.entity.zogratis.LuciusCapabilities.onGrimoireRelease(player, page(mode), charge, castTicks(instance, player), castReady(instance, player, mode));
        if (pendingUntil > now) return;
        if (isMethodPage(mode)) com.newuniverse.nusmp.mana.method.RuneHold.onRelease(this, instance, player, mode, heldTicks);      // 3.5.0: the Mana Method keeps the charge of this release for the cast that follows
        long castAt = now + windup;
        instance.getOrCreateTag().putLong("PendingCastUntil", castAt);
        instance.getOrCreateTag().putFloat("MagicBuildUp", chargePower);
        instance.getOrCreateTag().putLong("MagicBuildUpUntil", castAt + 60);
        instance.getOrCreateTag().putInt("ChargeTicks", 0);
        instance.markDirty();
        com.newuniverse.nusmp.anim.CastAnim.play(player, com.newuniverse.nusmp.anim.CastAnim.CHANT);        // (the client ignores it while the chant already plays)
        SpellRuntime.later(player.serverLevel(), windup, () -> {
            if (instance.getOrCreateTag().getLong("PendingCastUntil") != castAt) return;
            instance.getOrCreateTag().putLong("PendingCastUntil", 0);
            instance.markDirty();
            com.newuniverse.nusmp.anim.CastAnim.stop(player);
            if (player.isAlive()) castPage(instance, player, mode);
        });
    }

    /** 1.27.0: whether castPage would get past its checks right now (no side effects): the circles of a held key are only shown for a page that can be cast. */
    private boolean castReady(ManasSkillInstance instance, ServerPlayer player, int mode) {
        return castReadyBase(instance, player, mode) && com.newuniverse.nusmp.firecast.FireCasting.ready(this, player, mode);      // fire casting: no hold circle for a page the style would refuse (Magna without the bat, Mereoleona's fists)
    }

    private boolean castReadyBase(ManasSkillInstance instance, ServerPlayer player, int mode) {
        BookPage p = page(mode);
        if (p == null) return false;
        if (com.newuniverse.nusmp.entity.zogratis.SpellSeal.sealed(player) || !usable(instance, player, mode) || !holdingBook(player)) return false;
        if (p.weaponTag() != null && !com.newuniverse.nusmp.item.WeaponMagicHelper.holdsAny(player, p.weaponTag())) return false;
        if (BladeNeeds.refuse(this, instance, player, p) != null) return false;
        if (player.getPersistentData().getLong("nusmp_sealed_until") > player.level().getGameTime()) return false;
        return !instance.onCoolDown(mode) || TimeGifts.canRecast(player, p.id());
    }

    /** Fire casting: whether the page could be cast right now (the hold's check), for the styles in {@code firecast}. */
    public boolean chargeReady(ManasSkillInstance instance, ServerPlayer player, int mode) { return castReadyBase(instance, player, mode); }

    /** Fire casting: casts the page the way a key release does (cost, cooldown, mastery, animation), for a style that releases it itself (Mereoleona's finisher punch). */
    public void castFromStyle(ManasSkillInstance instance, ServerPlayer player, int mode) { castPage(instance, player, mode); }

    private void castPage(ManasSkillInstance instance, ServerPlayer player, int mode) {
        BookPage p = page(mode);
        if (p == null) return;
        if (com.newuniverse.nusmp.entity.zogratis.SpellSeal.sealed(player)) { fail(player, com.newuniverse.nusmp.entity.zogratis.SpellSeal.MESSAGE); return; }   // 1.20.0: Spatial Mana Domination
        if (!usable(instance, player, mode)) { fail(player, "That page is still sealed."); return; }
        if (!holdingBook(player)) { fail(player, "Your pages are sealed shut. Summon your " + magicLabel() + " grimoire first (Summon Grimoire)."); return; }
        if (p.weaponTag() != null && !com.newuniverse.nusmp.item.WeaponMagicHelper.holdsAny(player, p.weaponTag())) {
            fail(player, "You must hold the required weapon to cast " + p.name() + ".");
            return;
        }
        String blade = BladeNeeds.refuse(this, instance, player, p);      // a page of a sword the player does not have
        if (blade != null) { fail(player, blade); return; }
        if (player.getPersistentData().getLong("nusmp_sealed_until") > player.level().getGameTime()) { fail(player, "Your grimoire has been sealed!"); return; }
        String styleRefusal = com.newuniverse.nusmp.firecast.FireCasting.refuse(this, player, mode);      // fire casting: Magna needs his bat (nothing for every other caster)
        if (styleRefusal != null) { fail(player, styleRefusal); return; }
        if (ArmourCast.beforeCast(player, this, instance, p.id())) return;      // 1.99.0: the armour page of a worn armour only takes it off (free, no cooldown, no spell)
        if (TimeGifts.recast(this, instance, player, p.id())) return;      // Chrono Anastasis again: the blows it holds go back (free)
        if (instance.onCoolDown(mode)) { fail(player, p.name() + " is recharging (" + instance.getCoolDown(mode) + "s)."); return; }
        // 1.27.0: a magic whose code faulted is on a short recovery cooldown (checked BEFORE any mana is spent), and its cast runs
        // inside SafeCast: an exception in one magic's spell or effect code can not crash the server tick (core.magic.profile.SafeCast)
        long gameTime = player.level().getGameTime();
        if (com.newuniverse.nusmp.core.magic.profile.SafeCast.blocked(magicId(), gameTime)) {
            fail(player, magicLabel() + " is recovering (" + (com.newuniverse.nusmp.core.magic.profile.SafeCast.ticksLeft(magicId(), gameTime) + 19) / 20 + "s).");
            return;
        }
        instance.getOrCreateTag().putBoolean("ManaZone", false);
        if (com.newuniverse.nusmp.NUConfig.gfCastEvent() && net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new GrimoireCastEvent.Pre(this, player, instance, p, mode)).isCanceled()) return;      // guide P2 #6: a listener may refuse the cast before it is paid
        if (EnergyHelper.isOutOfEnergy(player, instance, mode)) return;
        com.newuniverse.nusmp.labyrinth.mega.flow.FlowCasts.beforeCast(player, magicId(), p.id());      // 1.55.0: the Rukh flow: this tick's damage comes from this page
        // Mana Zone upgrade: with a zone open and an aim sent, ZoneCast.around casts the page from the zone, at the aimed point (the plain cast when there is none)
        boolean castOk;
        com.newuniverse.nusmp.devil.DevilM1.begin(player);      // 5.99.0: what this cast puts on a foe lasts longer with a devil let in (cleared right after the cast)
        try { castOk = com.newuniverse.nusmp.core.magic.profile.SafeCast.run(magicId(), gameTime, player, () -> com.newuniverse.nusmp.mana.zone.ZoneCast.around(player, mode, p.id(), () -> com.newuniverse.nusmp.sylph.SylphCasting.run(this, p, player, mode, () -> com.newuniverse.nusmp.undine.UndineCasting.run(this, p, instance, player, mode)))); } finally { com.newuniverse.nusmp.devil.DevilM1.end(); }
        if (!castOk) { com.newuniverse.nusmp.anim.CastAnim.play(player, com.newuniverse.nusmp.anim.CastAnim.FAIL); return; }
        ArmourCast.afterCast(player, this, instance, p.id(), mode);      // 1.99.0: only an armour page equips; every other page leaves the armour layer alone (book.ArmourPolicy)
        MagicType castMagic = magicNow();
        if (castMagic == MagicType.SCALE) com.newuniverse.nusmp.scalecast.ScaleCastKit.onCast(player);      // Scale casting (docs/magic/scale_casting.md): the floating Scale weighs the foe, the weighing animation starts
        String clip = castMagic == MagicType.KEY ? com.newuniverse.nusmp.anim.CastAnim.KEY_TURN
                : castMagic == MagicType.DICE || castMagic == MagicType.GAME ? com.newuniverse.nusmp.anim.CastAnim.DICE_TOSS
                : com.newuniverse.nusmp.ultimate.UltimateManager.pageClip(player, p.id(), com.newuniverse.nusmp.anim.CastAnim.releaseFor(p));      // Ultimate Magic: the cast that just began keeps the wind-up pose of the caster's kingdom
        String styledClip = com.newuniverse.nusmp.firecast.FireCasting.releaseClip(this, player, mode, clip);      // fire casting: the style's own release clip (the bat swing started at the toss)
        if (styledClip != null) com.newuniverse.nusmp.anim.CastAnim.play(player, styledClip);
        shout(player, p.incantation());
        if (p.cooldown() > 0) {
            int ticks = (int) (p.cooldown() * com.newuniverse.nusmp.mana.ManaLaw.cooldownMult(player) * com.newuniverse.nusmp.item.MagicGear.cooldownMult(player) * com.newuniverse.nusmp.NUGameRules.spellCooldown(player.level()));   // 0.48: 40% shorter by default
            instance.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(ticks), mode);
        }
        addMasteryPoint(instance, player);
        com.newuniverse.nusmp.skill.MasteryBoost.extra(instance, player, 1.0);
        com.newuniverse.nusmp.grimoire.CanonLeaves.afterCast(player, cover(instance));      // canon leaves: a five-leaf or higher cover's devil takes a little health when the cast leaves the mana low
        if (com.newuniverse.nusmp.NUConfig.gfCastEvent()) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new GrimoireCastEvent.Post(this, player, instance, p, mode));      // guide P2 #6: the features that follow a cast listen (GrimoireCastListeners)
        else GrimoireCastListeners.afterCast(this, player, instance, p, mode);      // the old direct calls (SERVER guide_fixes.grimoireCastEvent = false)
        exhaustion(player);
        instance.markDirty();
    }

    // ---------------------------------------------------------------- shared spell helpers
    public static GrimoireCover cover(ManasSkillInstance i) { return GrimoirePages.coverOf(i); }
    public double masteryFrac(ManasSkillInstance i) { return Math.min(1.0, i.getMastery() / (double) Math.max(1, getMaxMastery())); }

    /** Spirit Dive makes this book's spells 20% bigger. */
    public static float size(ManasSkillInstance i, LivingEntity e) {
        float s = e.level().getGameTime() < i.getOrCreateTag().getLong("DiveUntil") ? 1.2f : 1f;
        return s * buildUpMultiplier(i, e) * (float) com.newuniverse.nusmp.firecast.FireCasting.sizeMult(e);      // fire casting: Leopold's charged spiral (1 for every other caster)
    }

    private static float buildUpMultiplier(ManasSkillInstance instance, LivingEntity entity) {
        if (entity.level().getGameTime() > instance.getOrCreateTag().getLong("MagicBuildUpUntil")) return 1f;
        return 1f + Math.max(0f, Math.min(1f, instance.getOrCreateTag().getFloat("MagicBuildUp"))) * 0.2f;
    }
    public static boolean inUnion(ManasSkillInstance i, LivingEntity e) { return inDevilState(e); }

    /** Devil Union (element books) or Devil Dive (Forbidden book) is active on this entity. */
    public static boolean inDevilState(LivingEntity e) { return e.level().getGameTime() < e.getPersistentData().getLong("nusmp_devil_until"); }

    public static void startDevilState(ServerPlayer p, int ticks) {
        p.getPersistentData().putLong("nusmp_devil_until", p.level().getGameTime() + ticks);
        p.getPersistentData().putLong("nusmp_devil_paid", p.level().getGameTime());
    }

    /** Balance-law damage through a Tensura damage source (+10% pierce during Devil Union). */
    public void hurt(ManasSkillInstance i, ServerPlayer caster, LivingEntity target, int mode, float raw) {
        hurtAs(i, caster, target, mode, raw, damageType());
    }

    /** 0.45: {@link #hurt} through a chosen Tensura damage type (Dice elements, Light), same multipliers. */
    public void hurtAs(ManasSkillInstance i, ServerPlayer caster, LivingEntity target, int mode, float raw, ResourceKey<DamageType> type) {
        if (target == caster || target.isAlliedTo(caster)) return;
        raw = MagicWork.raw(this, caster, mode, raw);
        float dealt = pageDamage(i, caster, target, mode, raw);
        target.hurt(createSource(i, caster, type, mode), dealt);
        MagicWork.hit(this, i, caster, target, mode);
    }

    /**
     * Guide P2 #7: the one multiplier block of {@link #hurtAs} and {@link #hurtDirect} (they used to carry identical copies): the cover, Devil Union, the build-up, fire casting, a worn armour of this
     * magic, the magic gear, the Dark / Shadow bonus against devils, the grimoire buff, then the balance law and its caps. Remembers the hit for Copy Memory. The amount is unchanged.
     */
    private float pageDamage(ManasSkillInstance i, ServerPlayer caster, LivingEntity target, int mode, float raw) {
        float r = raw * (float) cover(i).damage * (float) com.newuniverse.nusmp.grimoire.GrimoireLeafPower.factor(cover(i)) * (inUnion(i, caster) ? 1.1f : 1f)     // 4.83.0: leaf power, the cover changes the power a lot
                * buildUpMultiplier(i, caster) * (float) com.newuniverse.nusmp.firecast.FireCasting.damageMult(caster)      // fire casting: Leopold's charged spiral (1 for every other caster)
                * ArmourState.spellBoost(caster, magic)                                       // 1.99.0: a worn armour of this magic lends the spell half of its attack bonus (it never equips)
                * (float) com.newuniverse.nusmp.item.MagicGear.damageMult(caster, magic)
                * (float) com.newuniverse.nusmp.grimoire.CanonLeaves.hitFactor(cover(i), caster);      // canon leaves: the luck cover's lucky hit and the mastery bonus (x1 when off)
        // Dark Magic is Arcane Stage: strong against devils and devil-tainted mages.
        if ((magic == MagicType.DARK || magic == MagicType.SHADOW) && (inDevilState(target)
                || (target instanceof ServerPlayer tp && GrimoirePages.grimoireOf(tp).map(g -> cover(g).isForbidden()).orElse(false)))) r *= 1.25f;
        r *= BalanceLaw.grimoireMult();      // 3.90: the grimoire buff (SERVER grimoireDamageMultiplier); the late-game scaling comes once, inside BalanceLaw.damage
        com.newuniverse.nusmp.blackclover.CopyMemory.remember(target, this, mode);
        float out = BalanceLaw.damage(caster, target, r, masteryFrac(i));
        return out + com.newuniverse.nusmp.devil.DevilM1.spellExtra(caster, target, out);      // 5.99.0: a devil let in adds its own damage to the spell (0 without a contract; docs/devil_m1.md)
    }

    /**
     * 3.5.0 (Mana Method, True Magic): {@link #hurtAs} through a ready-made damage source (a vanilla physical / environmental type attributed to the caster) instead of a Tensura magic type.
     * The multipliers and the balance law's caps are the same as {@link #hurtAs}; only the damage type differs. Returns whether the target took the damage.
     */
    public boolean hurtDirect(ManasSkillInstance i, ServerPlayer caster, LivingEntity target, int mode, float raw, net.minecraft.world.damagesource.DamageSource source) {
        if (target == caster || target.isAlliedTo(caster)) return false;
        return target.hurt(source, pageDamage(i, caster, target, mode, raw));
    }

    public static LivingEntity target(ServerPlayer p, double range) {
        LivingEntity zoneTarget = com.newuniverse.nusmp.mana.zone.ZoneCast.targetOverride(p);      // Mana Zone upgrade: the foe the caster aimed at inside the zone
        if (zoneTarget != null) return zoneTarget;
        Vec3 start = p.getEyePosition(), end = start.add(p.getViewVector(1f).scale(range));
        HitResult wall = p.level().clip(new net.minecraft.world.level.ClipContext(start, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, start, end,
                p.getBoundingBox().expandTowards(end.subtract(start)).inflate(1), e -> e instanceof LivingEntity && e.isAlive() && e != p);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    /** Point under the crosshair (block hit or max range). */
    public static Vec3 aim(ServerPlayer p, double range) {
        Vec3 zoneAim = com.newuniverse.nusmp.mana.zone.ZoneCast.aimOverride(p);      // Mana Zone upgrade: the point aimed at inside the zone
        if (zoneAim != null) return zoneAim;
        return MagicWorkConfig.on(MagicWorkConfig.AIM) ? aimAt(p, range) : p.pick(range, 1f, false).getLocation();
    }

    /** Point under the crosshair that looks past creatures: where the caster travels to, where a held foe is dragged, and everything that is no spell (weapons, relics). */
    public static Vec3 spot(ServerPlayer p, double range) {
        Vec3 zoneAim = com.newuniverse.nusmp.mana.zone.ZoneCast.aimOverride(p);
        return zoneAim != null ? zoneAim : p.pick(range, 1f, false).getLocation();
    }

    /** The feet of the creature under the crosshair, else the point {@link #aim} always gave. */
    static Vec3 aimAt(ServerPlayer p, double range) {
        LivingEntity t = target(p, range);
        return t != null ? t.position() : p.pick(range, 1f, false).getLocation();
    }

    public static List<LivingEntity> around(ServerPlayer p, Vec3 c, double r0) {
        final double r = com.newuniverse.nusmp.devil.DevilM1.radius(p, r0);      // 5.99.0: a devil let in widens the spell
        AshTraps.area(p, c, r);
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r),
                e -> e != p && e.isAlive() && !e.isSpectator() && !e.isAlliedTo(p) && e.distanceToSqr(c) <= r * r);
    }

    /** Entities within 'width' of the segment a->b. */
    public static List<LivingEntity> along(ServerPlayer p, Vec3 a, Vec3 b, double width) {
        width = com.newuniverse.nusmp.devil.DevilM1.radius(p, width);      // 5.99.0: a devil let in widens the beam
        a = com.newuniverse.nusmp.mana.zone.ZoneCast.fromOverride(p, a);      // Mana Zone upgrade: a beam that starts at the hand starts at the zone-cast origin
        AshTraps.beam(p, a, b, width);
        List<LivingEntity> out = new ArrayList<>();
        Vec3 ab = b.subtract(a);
        double len2 = Math.max(1e-6, ab.lengthSqr());
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(width + 1),
                e -> e != p && e.isAlive() && !e.isAlliedTo(p))) {
            Vec3 c = e.getBoundingBox().getCenter();
            double t = Math.max(0, Math.min(1, c.subtract(a).dot(ab) / len2));
            if (a.add(ab.scale(t)).distanceTo(c) <= width + e.getBbWidth() / 2) out.add(e);
        }
        return out;
    }

    /** Hard control gate (shared 12 s lock). */
    public static boolean control(ServerPlayer p) {
        if (BalanceLaw.beginControl(p)) return true;
        fail(p, "Your control magic needs " + (BalanceLaw.controlCooldownLeft(p) + 19) / 20 + "s.");
        return false;
    }

    // ---------------------------------------------------------------- VFX helpers
    public void vfx(ServerPlayer p, VfxShape shape, Vec3 from, Vec3 to, int ticks, float power) {
        if (shape != null) vfx(p, shape, colorFor(p), from, to, ticks, power);              // null = the spell brings its own picture (BriarArts.with)
    }

    /** The same in another colour than the book's. */
    public void vfx(ServerPlayer p, VfxShape shape, int color, Vec3 from, Vec3 to, int ticks, float power) {
        long seed = p.serverLevel().random.nextLong(), tag = com.newuniverse.nusmp.vfx.SpellLooks.casting;
        if (tag != 0 && shape.name().startsWith("PAINT")) seed = tag | seed & 0xFFFFFFL;                  // not the chant circle
        vfx(p, shape, color, from, to, ticks, power, seed);
    }

    /** The same with a seed that says something (SolidSpells.CHAIN_VIPER). */
    public void vfx(ServerPlayer p, VfxShape shape, int color, Vec3 from, Vec3 to, int ticks, float power, long seed) {
        VfxSpawn.send(p.serverLevel(), new com.newuniverse.nusmp.vfx.VfxPayload(shape.ordinal(), com.newuniverse.nusmp.mana.zone.ZoneCast.fromOverride(p, com.newuniverse.nusmp.sylph.SylphCasting.origin(p, com.newuniverse.nusmp.undine.UndineCasting.origin(p, com.newuniverse.nusmp.firecast.FireCasting.origin(p, from)))), to, color, ticks, power, -1, seed));      // fire casting: a spell's own start moves to the emitter (the ball, the fist, the Salamander's mouth)
    }

    /** The same in the book's own colour. */
    public void vfx(ServerPlayer p, VfxShape shape, Vec3 from, Vec3 to, int ticks, float power, long seed) { vfx(p, shape, colorFor(p), from, to, ticks, power, seed); }

    /** Spinning magic circle under the caster in this book's color (every cast). */
    public void castCircle(ServerPlayer p, float power) {
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.MAGIC_CIRCLE, p, p.position().add(0, 1, 0), colorFor(p), 24, power);
    }

    /** Circle burst on impact. */
    public void impact(ServerPlayer p, Vec3 at, float power) {
        VfxSpawn.send(p.serverLevel(), VfxShape.MAGIC_CIRCLE_EXPLOSION, at, at.add(0, 1, 0), colorFor(p), 20, power);
    }

    /** Element index for the spirit effects: 0 fire, 1 water, 2 wind, 3 earth. */
    public int spiritVariant() {
        Element e = spiritElement();
        return e == Element.WATER ? 1 : e == Element.WIND ? 2 : e == Element.EARTH ? 3 : 0;
    }

    /** Sends a spec-driven spirit effect (the server reports where; the client builds the look). */
    public void spiritFx(ServerPlayer p, VfxShape shape, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, float power, boolean follow) {
        VfxSpawn.send(p.serverLevel(), new com.newuniverse.nusmp.vfx.VfxPayload(shape.ordinal(), from, to, spiritVariant(), 0, power,
                follow ? p.getId() : -1, p.getRandom().nextLong()));
    }

    // ---------------------------------------------------------------- Spirit Dive / Devil Union
    public boolean spiritGateOpen(ServerPlayer p) {
        Element el = spiritElement();
        if (el == null) return false;
        var spirit = TensuraStorages.getSpiritFrom(p);
        if (SpiritDiveConfig.requireLord() && (spirit == null || spirit.getSpiritLevel(el) != SpiritualMagic.SpiritLevel.LORD)) return false;   // 4.99.0: the Lord level is only required with spiritDive.requireLordLevel
        com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit s = com.newuniverse.nusmp.spirithold.SpiritHoldRules.byName(spiritName());
        return s != null && com.newuniverse.nusmp.spirithold.SpiritHold.held(p, s);                                               // the spirit's own slot or bond, or a Tensura spirit of the element nobody else has claimed (5.87.0: never the grimoire alone)
    }

    /** 5.87.0: does this player hold a spirit of this book's element (any level above none)? Safe on the client for the own player (the storage is synced). */
    public boolean hasSpirit(net.minecraft.world.entity.player.Player p) {
        Element el = spiritElement();
        if (el == null) return false;
        var spirit = TensuraStorages.getSpiritFrom(p);
        if (spirit == null) return false;
        var lv = spirit.getSpiritLevel(el);
        return lv != null;                                                                // none is null; ordinal 0 is LESSER, a real spirit
    }

    /** 0.38: the transformation armour this book's Spirit Dive puts on (null = none): Sylph's wind, Salamander's fire. */
    public com.newuniverse.nusmp.blackclover.ModeArmor.Mode diveArmor() {
        if (SpiritDivePieces.LOOK) return null;                    // 1.99.0: the four dives draw Aura.SPIRIT_DIVE (client.aura.SpiritDiveAura); the older overlays below stay registered
        if (this instanceof WindBook) return com.newuniverse.nusmp.blackclover.ModeArmor.Mode.WIND_SPIRIT_DIVE;
        if (this instanceof FireBook) return com.newuniverse.nusmp.blackclover.ModeArmor.Mode.FIRE_SPIRIT_DIVE;
        if (this instanceof WaterBook) return com.newuniverse.nusmp.blackclover.ModeArmor.Mode.VALKYRIE;       // 1.99.0: Noelle's Valkyrie plates and avian water wings are Undine's dive
        return null;
    }

    /** 1.99.0: the mode number of the Spirit Dive page of this book, or -1. */
    private int diveIndex() {
        List<BookPage> l = pages();
        for (int k = 0; k < l.size(); k++) if (SpiritDiveForm.PAGE.equals(l.get(k).id())) return k;
        return -1;
    }

    private static boolean spiritDive(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
        long now = p.level().getGameTime();
        if (now < i.getOrCreateTag().getLong("DiveUntil")) {       // recast ends it early, lock still applies
            i.getOrCreateTag().putLong("DiveUntil", now);
            i.setCoolDown(60, mode);                                   // seconds
            if (b.diveArmor() != null) com.newuniverse.nusmp.blackclover.ModeArmor.stop(p, b.diveArmor());
            SpiritDiveForm.end(p, b);                                  // 1.99.0: the form's stats and its look go with the dive
            return false;
        }
        if (!SpiritBond.willAnswer(p)) { fail(p, b.spiritName() + " will not answer you. Earn back its trust."); return false; }
        SpiritSlots slots = SpiritSlots.get(p.getServer());
        if (!p.getUUID().equals(slots.owner(b.spiritName())) && com.newuniverse.nusmp.relics.djinn.Bonds.refuse(p, com.newuniverse.nusmp.relics.djinn.Bonds.Kind.SPIRIT, "a spirit bond")) return false;   // 1.24.0: one bond
        if (slots.owner(b.spiritName()) == null && !com.newuniverse.nusmp.item.MagicGear.consumeSpiritCharm(p)) {
            fail(p, "You need a Spirit Charm to reach " + b.spiritName() + " the first time.");
            return false;
        }
        if (!slots.claim(b.spiritName(), p.getUUID())) {
            fail(p, b.spiritName() + " has already chosen a mage.");
            return false;
        }
        SpiritBond.bond(p, b.spiritName());
        SpiritBond.addTrust(p, 2, "spirit_dive");
        SpiritBond.heavyUse(p);
        i.getOrCreateTag().putLong("DiveUntil", now + 160);
        if (b.diveArmor() != null) com.newuniverse.nusmp.blackclover.ModeArmor.start(p, b.diveArmor(), 160);   // 0.38: the Spirit Dive armour overlay
        SpiritDiveForm.begin(p, b, i);                                // 1.99.0: the dive is a FORM (stats, ambient intake, held while the upkeep is paid; book.ArmourPolicy)
        i.setCoolDown(3, mode);                                       // seconds: long enough not to end the dive by accident; the 60 s spirit lock starts when the dive ends (recast or upkeep failure)
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position().add(0, 1, 0), b.color, 160, 1.0F);
        p.getServer().getPlayerList().broadcastSystemMessage(Component.literal(p.getName().getString() + " dives with " + b.spiritName() + "!")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.MAGIC_CIRCLE_EXPLOSION, p, p.position().add(0, 1, 0), b.color, 30, 2.0F);
        return true;
    }

    /** Spirit Channeling release: 25%+ Overdrive dash, 50%+ Spirit Nova, 100% Spirit Sovereign's Cataclysm. */
    private static boolean channel(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
        if (!SpiritBond.willAnswer(p)) { fail(p, b.spiritName() + " will not answer you."); return false; }
        int gauge = 50;
        SpiritBond.heavyUse(p);
        net.minecraft.world.phys.Vec3 eye = p.getEyePosition(), from = p.position();
        if (gauge < 50) {          // Elemental Overdrive: a dash cloaked in the element
            net.minecraft.world.phys.Vec3 dir = p.getViewVector(1f).multiply(1, 0, 1).normalize(), dest = from;
            for (double d = 8; d >= 1; d -= 0.5) {
                net.minecraft.world.phys.Vec3 c = from.add(dir.scale(d));
                if (p.level().noCollision(p, p.getBoundingBox().move(c.subtract(from)))) { dest = c; break; }
            }
            for (LivingEntity t : along(p, from.add(0, 1, 0), dest.add(0, 1, 0), 1.5)) b.hurt(i, p, t, mode, 10f);
            p.teleportTo(dest.x, dest.y, dest.z);
            b.spiritFx(p, VfxShape.FX_SPIRIT_OVERDRIVE, from, dest, 1f, false);
        } else if (gauge < 100) {  // Spirit Nova: an 8-block burst that destroys projectiles
            for (var pr : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, p.getBoundingBox().inflate(8)))
                if (pr.getOwner() != p) pr.discard();
            for (LivingEntity t : around(p, from, 8)) {
                b.hurt(i, p, t, mode, 14f);
                net.minecraft.world.phys.Vec3 away = t.position().subtract(from).normalize();
                t.knockback(1.8, -away.x, -away.z);
            }
            b.spiritFx(p, VfxShape.FX_SPIRIT_NOVA, from, from, 1.2f, false);
        } else {                   // Cataclysm: 6 s as a living conduit of the element
            i.getOrCreateTag().putLong("CataclysmUntil", p.level().getGameTime() + 120);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 120, 2));
            com.newuniverse.nusmp.blackclover.TimedModifiers.apply(p, net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE,
                    ResourceLocation.fromNamespaceAndPath("anime_multiverse", "cataclysm_kb"), 1.0, 120);
            b.spiritFx(p, VfxShape.FX_SPIRIT_CATACLYSM, from, from, 1.2f, true);
            SpellRuntime.zone(p.serverLevel(), 120, 10, age -> {
                for (LivingEntity t : around(p, p.position(), 4 * size(i, p))) b.hurt(i, p, t, mode, 6f);
            });
            p.getServer().getPlayerList().broadcastSystemMessage(Component.literal(p.getName().getString() + " becomes a living conduit of " + b.spiritName() + "!")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
        }
        return true;
    }

    private static boolean devilUnion(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
        if (p.hasEffect(com.newuniverse.nusmp.entity.zogratis.ZogratisEffects.PURIFIED)) { fail(p, "Lucius's Soul Purge has stripped your devil's power for now."); return false; }   // 1.20.0
        startDevilState(p, 160);
        p.getPersistentData().putString("nusmp_devil_src", "union");
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "devil.union");
        p.getServer().getPlayerList().broadcastSystemMessage(Component.literal(p.getName().getString() + " has entered Devil Union.")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.DEVIL_CIRCLE, p, p.position().add(0, 1, 0), 0xFFB01010, 40, 2.0F);
        VfxSpawn.send(p.serverLevel(), VfxShape.ANTI_MAGIC_SLASH, p.getEyePosition(), p.getEyePosition().add(p.getViewVector(1f).scale(4)), 0xFF2A0A18, 18, 2.0F);
        return true;
    }

    @Override public boolean canTick(ManasSkillInstance instance, LivingEntity entity) { return true; }

    @Override
    public void onTick(ManasSkillInstance i, LivingEntity e) {
        if (e instanceof ServerPlayer p) second(i, p);
    }

    /**
     * 0.48: the book's once-a-second upkeep. ManasCore only ticks the skills it treats as active (a grimoire sitting in the skill list
     * may never tick, which left Cotton / Food grimoires unrolled), so our own player tick ({@link #onPlayerTick}) drives it too;
     * whichever comes first in a second runs it, the other skips.
     */
    public void second(ManasSkillInstance i, ServerPlayer p) {
        long now = p.level().getGameTime();
        var stamp = i.getOrCreateTag();
        long last = stamp.getLong("SecondAt");
        if (last <= now && now - last < 20) return;
        stamp.putLong("SecondAt", now);
        if (this instanceof LegionBook) LegionArts.updateChessboard(i, p);
        // Spirit Dive upkeep: magicule each second; ends if the Lord contract is lost.
        if (now < i.getOrCreateTag().getLong("DiveUntil") && !com.newuniverse.nusmp.relics.Severance.isSevered(p)) {      // 1.45.0: severed, the upkeep waits (nothing is drained, nothing ends)
            SpiritDiveUpkeep.Verdict verdict = diveVerdict(p);      // one decision (book.SpiritDiveUpkeep): the gate, then the pay (a creative player pays nothing)
            if (verdict != SpiritDiveUpkeep.Verdict.HOLD) {
                org.slf4j.LoggerFactory.getLogger("anime_multiverse").info("anime_multiverse spirit dive ended: {} ({}, creative={})", verdict.reason(), p.getGameProfile().getName(), p.isCreative());
                i.getOrCreateTag().putLong("DiveUntil", now);
                if (diveArmor() != null) com.newuniverse.nusmp.blackclover.ModeArmor.stop(p, diveArmor());
                SpiritDiveForm.end(p, this);
                if (diveIndex() >= 0) i.setCoolDown(60, diveIndex());     // 1.99.0: the spirit lock starts when the dive ends
                fail(p, "The spirit slips away.");
            } else {
                SpiritDiveForm.second(p, this, i, now);                    // 1.99.0: the ambient intake, and the dive held while the upkeep is paid
            }
        }
        // Devil Union: HP drain; at the price floor it ends and you're stunned 2 s.
        if (inDevilState(p) && !(this instanceof ForbiddenBook) && "union".equals(p.getPersistentData().getString("nusmp_devil_src"))) {
            if (p.getHealth() <= 6f) {
                p.getPersistentData().putLong("nusmp_devil_until", now);
                TimeStop.freeze(p, 40);
                fail(p, "The devil lets go. You collapse.");
            } else {
                p.hurt(p.damageSources().magic(), (float) com.newuniverse.nusmp.item.MagicGear.selfDamageMult(p));
            }
        }
        manaSense(p);
        com.newuniverse.nusmp.spiritcontrol.SpiritControlPages.sync(this, i, p);      // 3.0.0: the SpiritUi tag that names the spirit pages (only a change is written)
        CraftedSpells.sync(i, p);
        tickBook(i, p);
    }

    /** Per-second hook for subclasses. */
    protected void tickBook(ManasSkillInstance i, ServerPlayer p) {}

    /** Every second: each grimoire book the player has gets its upkeep (see {@link #second}). */
    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_BOOK_GRIMOIRE = com.newuniverse.nusmp.perf.PerfProbe.section("s.book.grimoire");   // 1.99.0: performance probe (off by default: one flag read)

    public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onPlayerTick0(e);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_BOOK_GRIMOIRE, t0);
        }
    }

    private static void onPlayerTick0(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p);
        if (p.tickCount % 10 == 3) {
            skills.getSkill(com.newuniverse.nusmp.skill.NUSkills.BOOK_LEGION.getId())
                    .ifPresent(i -> LegionArts.updateChessboard(i, p));
        }
        if (p.tickCount % 20 != 3) return;
        for (var h : com.newuniverse.nusmp.skill.NUSkills.BOOKS)
            skills.getSkill(h.getId()).ifPresent(i -> { if (i.getSkill() instanceof GrimoireBook b) b.second(i, p); });
    }

    /** The upkeep of this second: HOLD (the magicules are paid) or the reason the dive ends. */
    private SpiritDiveUpkeep.Verdict diveVerdict(ServerPlayer p) {
        if (!spiritGateOpen(p)) return SpiritDiveUpkeep.Verdict.GATE_CLOSED;
        double need = SpiritDiveUpkeep.cost(EnergyHelper.getMaxMagicule(p));
        if (p.isCreative() || need <= 0.0) return SpiritDiveUpkeep.Verdict.HOLD;
        return drain(p, need) ? SpiritDiveUpkeep.Verdict.HOLD : SpiritDiveUpkeep.Verdict.NO_MAGICULE;
    }

    private static boolean drain(ServerPlayer p, double amount) {
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null || ex.getMagicule() < amount) return false;
        ex.setMagicule(ex.getMagicule() - amount);
        ex.markDirty();
        return true;
    }

    // ---------------------------------------------------------------- mana (Black Clover rules on Tensura magicule)
    /** Heart Kingdom Magic Stages: Stage 9 (new) to Stage 0 (mastered). Anti-Magic and devils are Arcane Stage. */
    public String stage(ManasSkillInstance i) {
        if (magic == MagicType.ANTI_MAGIC || this instanceof ForbiddenBook) return "Arcane Stage";
        return "Stage " + (9 - (int) Math.round(masteryFrac(i) * 9));
    }

    /** Spending your mana to nearly nothing exhausts you (Black Clover: empty mana = collapse). */
    private static void exhaustion(ServerPlayer p) { com.newuniverse.nusmp.mana.ManaLaw.exhaust(p); }   // 1.5.0: mana is life force (mana.ManaLaw)

    /** Mana Skin: while you hold at least half your magicule, incoming damage is reduced 10%. */
    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, net.minecraft.world.damagesource.DamageSource source,
                                 io.github.manasmods.manascore.network.api.util.Changeable<Float> amount) {
        var ex = TensuraStorages.getExistenceFrom(owner);
        if (ex != null && ex.getMagicule() >= EnergyHelper.getMaxMagicule(owner) * 0.5) amount.set(amount.get() * 0.9f);
        if (owner.getPersistentData().getLong("nusmp_misfortune_until") > owner.level().getGameTime()) amount.set(amount.get() * 1.1f);
        if (owner.level().getGameTime() < i.getOrCreateTag().getLong("CataclysmUntil")) {   // living conduit: a spiritual body
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) || source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                    || source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING) || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) amount.set(0f);
            else if (!com.newuniverse.nusmp.antimagic.AntiMagic.isMagic(source)) amount.set(amount.get() * 0.7f);
        }
        return true;
    }

    /** Five-sided diamond: a fortune ward negates one lethal blow per day. */
    @Override
    public boolean onDeath(ManasSkillInstance i, LivingEntity owner, net.minecraft.world.damagesource.DamageSource source) {
        if (!(owner instanceof ServerPlayer p) || cover(i) != GrimoireCover.FIVE_SIDED) return true;
        if (source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) return true;
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLong("nusmp_fortune_ready")) return true;
        p.getPersistentData().putLong("nusmp_fortune_ready", now + 24000);
        p.setHealth(8f);
        p.displayClientMessage(Component.literal("Good Fortune turns the blow aside.").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
        impact(p, p.position().add(0, 1, 0), 1f);
        return false;
    }

    /** Wind-derived mages (wind, lightning, storm, mist) sense mana: hostiles hunting you glow. */
    protected void manaSense(ServerPlayer p) {
        if (p.tickCount % 100 != 0) return;
        if (magic != MagicType.WIND && magic != MagicType.LIGHTNING && magic != MagicType.STORM && magic != MagicType.MIST) return;
        for (net.minecraft.world.entity.Mob m : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(16))) {
            if (m.getTarget() == p) m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 40, 0, true, false));
        }
    }

    /** Granting this skill (acceptance, admin or /tensura) always hands over the matching grimoire. */
    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (entity instanceof ServerPlayer p && givesGrimoireItem()) GrimoireKeeper.ensureGrimoire(p, this, instance);
    }

    @Override
    public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onForgetSkill(instance, entity);
        if (entity instanceof ServerPlayer p) com.newuniverse.nusmp.anim.WeaponStore.giveBack(p, instance);
    }

    // ---------------------------------------------------------------- misc
    /**
     * Casting needs your grimoire of this book's magic summoned (0.24; the Forbidden book accepts any of yours). Holding it, or having
     * it on the hotbar, is not enough. The Anti-Magic exception: the Anti-Magic Lord's Black Form toggle and the demon swords work
     * without a summoned book (they are the swords drawn from it), but the Anti-Magic book's pages still need it out.
     */
    protected boolean holdingBook(ServerPlayer p) {
        return GrimoireSummon.isFloating(p, this instanceof ForbiddenBook ? null : magic);
    }

    public static void fail(ServerPlayer p, String msg) {
        p.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.RED), true);
        com.newuniverse.nusmp.anim.CastAnim.play(p, com.newuniverse.nusmp.anim.CastAnim.FAIL);                 // 0.54: the fizzle flinch
    }

    private void shout(ServerPlayer p, String incantation) {
        String label = com.newuniverse.nusmp.grimoire.CanonNaming.named(CanonSkillSync.canonOf(p, magic.name()), magicLabel());     // the character's name in front of the magic
        Component line = Component.literal(label + ": " + incantation + "!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        for (ServerPlayer other : p.serverLevel().players()) if (other.distanceToSqr(p) < 32 * 32) other.displayClientMessage(line, true);
    }

    public static ServerLevel level(ServerPlayer p) { return p.serverLevel(); }
}

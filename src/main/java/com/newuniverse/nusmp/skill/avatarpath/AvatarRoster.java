package com.newuniverse.nusmp.skill.avatarpath;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: a record outlives the body (owner's spec, section 5). The world keeps one record per avatar, by the owner's UUID; the body in the world is only its manifestation.
 * Invariant: {@code out} true = the body (its items, wounds, growth) is in the world and {@code body} is the last copy of it; false = {@code body} is the avatar itself.
 */
public final class AvatarRoster extends SavedData {
    private static final String NAME = "nusmp_avatar_path";

    public static final class Individual {
        public UUID id;
        /** The UUID of the current body in the world. */
        public UUID entity;
        public int birth, generation;
        public String name = "";
        public boolean out;
        public AvatarRecords.Order order = AvatarRecords.Order.FOLLOW;
        /** Clock time in ms when a destroyed avatar's place opens; 0 = alive. */
        public long lostUntil;
        /** Race family name, evolutions done, persona, and the time a killed avatar stops waiting (0 = not waiting). */
        public String family = "HUMAN";
        public int evolutions;
        /** Chosen looks: hair and eye colour (0 = the race's own) and height in percent. */
        public int hair, eyes, size = 100, build = 100;
        /** Its hairstyle, outfit and cloth colours. */
        public AvatarLooks.Style style = AvatarLooks.Style.NONE;
        public AvatarRecords.Persona persona = AvatarRecords.Persona.CALM;
        public long pendingUntil;
        /** Its maker is inside it right now. */
        public boolean possessed;
        /** The skills picked for it, when {@link #chosen}; otherwise the server's default list. */
        public boolean chosen;
        public final List<String> skills = new ArrayList<>();
        /** Traits still to choose from (kept, so leaving cannot reroll) and the traits it has. */
        public final List<String> offer = new ArrayList<>(), traits = new ArrayList<>();
        /** Karma deeds done, by thing, for the smaller repeat points. */
        public final java.util.Map<String, Integer> deeds = new java.util.HashMap<>();
        public String lastBiome = "", lastDimension = "";
        public CompoundTag body = new CompoundTag();
        public String dimension = "";
        public long pos;

        /** Who it is, how it feels and what it has built. */
        public AvatarMind mind = new AvatarMind();

        /** The order it takes up again once healed, while it retreats on its own; null = none. */
        public AvatarRecords.Order resume;

        /** The race id its body has now (it changes as it evolves), so it can be drawn while its maker wears it. */
        public String race = "";
        /** Existence won while its maker wore it, added to its body when it stands on its own again. */
        public double gain;
        /** The place it wishes to see now (AvatarQuests id, "" = none), when it may wish again, and how many came true. */
        public String quest = "";
        public long questAt;
        public int questsDone;
        /** The weapon chosen for it: kind and quality ({@link AvatarLooks#weapon}). */
        public int weapon;
        /** The beast it was shaped around (AvatarEssence, "" = none), and from a heart (2) or lesser parts (1); the strength is only read at birth. */
        public String essence = "";
        public int essenceStrength;
        /** Not in the world yet: on its way to a far landing place. */
        public boolean landing;
        /** Its maker was told that its bag is full; not saved. */
        public boolean full;

        public boolean lost() { return lostUntil > 0; }
    }

    public static final class Owner {
        public int nextBirth = 1;
        /** The maker holds God of Avatars. Kept here so the numbers are right while they are offline. */
        public boolean god;
        /** The avatars whose strength the real body wears now (two at most). */
        public final List<String> projectedFrom = new ArrayList<>();
        public UUID selected;
        public long karma, hourStart, hourEarned, projectReadyAt, projectUntil;
        public double projectHealth = 1;
        public final java.util.EnumSet<AvatarRules.Unlock> bought = java.util.EnumSet.noneOf(AvatarRules.Unlock.class);
        /** Skills lent to the real body by Projection, taken back when it ends. */
        public final List<String> projected = new ArrayList<>();
        public final net.minecraft.world.SimpleContainer cloud = new net.minecraft.world.SimpleContainer(27);
        public final Map<UUID, Individual> avatars = new LinkedHashMap<>();
    }

    private final Map<UUID, Owner> owners = new HashMap<>();

    public static AvatarRoster get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(AvatarRoster::new, AvatarRoster::load), NAME);
    }

    /** The owner's records, with the places of long destroyed avatars freed. */
    public Owner owner(UUID id, long now) {
        Owner o = owners.computeIfAbsent(id, k -> new Owner());
        if (o.avatars.values().removeIf(i -> i.lost() && i.lostUntil <= now)) setDirty();
        return o;
    }

    /** True when this player has a record at all (asking never creates one). */
    public boolean knows(UUID id) { return owners.containsKey(id); }

    public Individual find(UUID owner, UUID avatar) {
        Owner o = owners.get(owner);
        return o == null ? null : o.avatars.get(avatar);
    }

    public void clear(UUID owner) {
        if (owners.remove(owner) != null) setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        owners.forEach((uuid, o) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("owner", uuid);
            t.putInt("nextBirth", o.nextBirth);
            t.putBoolean("god", o.god);
            t.put("projectedFrom", strings(o.projectedFrom));
            if (o.selected != null) t.putUUID("selected", o.selected);
            ListTag avatars = new ListTag();
            for (Individual i : o.avatars.values()) {
                CompoundTag a = new CompoundTag();
                a.putUUID("id", i.id);
                if (i.entity != null) a.putUUID("entity", i.entity);
                a.putInt("birth", i.birth);
                a.putInt("generation", i.generation);
                a.putString("name", i.name);
                a.putInt("hair", i.hair);
                a.putInt("eyes", i.eyes);
                a.putIntArray("style", i.style.ints());
                a.putInt("size", i.size);
                a.putInt("build", i.build);
                a.putBoolean("out", i.out);
                a.putString("order", i.order.name());
                if (i.resume != null) a.putString("resume", i.resume.name());
                a.putLong("lostUntil", i.lostUntil);
                a.put("body", i.body);
                a.putString("dimension", i.dimension);
                a.putLong("pos", i.pos);
                a.putString("family", i.family);
                a.putInt("evolutions", i.evolutions);
                a.putString("persona", i.persona.name());
                a.putLong("pendingUntil", i.pendingUntil);
                a.putBoolean("possessed", i.possessed);
                a.putBoolean("chosen", i.chosen);
                a.put("skills", strings(i.skills));
                a.put("offer", strings(i.offer));
                a.put("traits", strings(i.traits));
                CompoundTag deeds = new CompoundTag();
                i.deeds.forEach(deeds::putInt);
                a.put("deeds", deeds);
                a.putString("lastBiome", i.lastBiome);
                a.putString("lastDimension", i.lastDimension);
                a.putString("race", i.race);
                a.putDouble("gain", i.gain);
                a.putString("quest", i.quest);
                a.putString("essence", i.essence);
                a.putLong("questAt", i.questAt);
                a.putInt("questsDone", i.questsDone);
                a.putInt("weapon", i.weapon);
                a.put("mind", i.mind.save());
                avatars.add(a);
            }
            t.put("avatars", avatars);
            t.putLong("karma", o.karma);
            t.putLong("hourStart", o.hourStart);
            t.putLong("hourEarned", o.hourEarned);
            t.putLong("projectReadyAt", o.projectReadyAt);
            t.putLong("projectUntil", o.projectUntil);
            t.putDouble("projectHealth", o.projectHealth);
            t.put("bought", strings(o.bought.stream().map(Enum::name).toList()));
            t.put("projected", strings(o.projected));
            t.put("cloud", net.minecraft.world.ContainerHelper.saveAllItems(new CompoundTag(), o.cloud.getItems(), registries));
            list.add(t);
        });
        tag.put("owners", list);
        return tag;
    }

    public static AvatarRoster load(CompoundTag tag, HolderLookup.Provider registries) {
        AvatarRoster r = new AvatarRoster();
        for (Tag raw : tag.getList("owners", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) raw;
            Owner o = new Owner();
            o.nextBirth = Math.max(1, t.getInt("nextBirth"));
            if (t.hasUUID("selected")) o.selected = t.getUUID("selected");
            o.god = t.getBoolean("god");
            o.projectedFrom.addAll(strings(t, "projectedFrom"));
            o.karma = t.getLong("karma");
            o.hourStart = t.getLong("hourStart");
            o.hourEarned = t.getLong("hourEarned");
            o.projectReadyAt = t.getLong("projectReadyAt");
            o.projectUntil = t.getLong("projectUntil");
            o.projectHealth = t.getDouble("projectHealth");
            for (String s : strings(t, "bought"))
                for (AvatarRules.Unlock u : AvatarRules.Unlock.values()) if (u.name().equals(s)) o.bought.add(u);
            o.projected.addAll(strings(t, "projected"));
            net.minecraft.world.ContainerHelper.loadAllItems(t.getCompound("cloud"), o.cloud.getItems(), registries);
            for (Tag rawAvatar : t.getList("avatars", Tag.TAG_COMPOUND)) {
                CompoundTag a = (CompoundTag) rawAvatar;
                Individual i = new Individual();
                i.id = a.getUUID("id");
                if (a.hasUUID("entity")) i.entity = a.getUUID("entity");
                i.birth = a.getInt("birth");
                i.generation = a.getInt("generation");
                i.name = a.getString("name");
                i.hair = a.getInt("hair");
                i.eyes = a.getInt("eyes");
                i.style = AvatarLooks.Style.of(a.getIntArray("style"));
                i.size = a.contains("size") ? a.getInt("size") : 100;
                i.build = a.contains("build") ? a.getInt("build") : 100;
                i.out = a.getBoolean("out");
                i.order = AvatarRecords.Order.of(a.getString("order"));
                if (a.contains("resume")) i.resume = AvatarRecords.Order.of(a.getString("resume"));
                i.lostUntil = a.getLong("lostUntil");
                i.body = a.getCompound("body");
                i.dimension = a.getString("dimension");
                i.pos = a.getLong("pos");
                if (a.contains("family")) i.family = a.getString("family");
                i.evolutions = a.getInt("evolutions");
                i.persona = AvatarRecords.Persona.of(a.getString("persona"));
                i.pendingUntil = a.getLong("pendingUntil");
                i.possessed = a.getBoolean("possessed");
                i.chosen = a.getBoolean("chosen");
                i.skills.addAll(strings(a, "skills"));
                i.offer.addAll(strings(a, "offer"));
                i.traits.addAll(strings(a, "traits"));
                CompoundTag deeds = a.getCompound("deeds");
                for (String k : deeds.getAllKeys()) i.deeds.put(k, deeds.getInt(k));
                i.lastBiome = a.getString("lastBiome");
                i.lastDimension = a.getString("lastDimension");
                i.race = a.getString("race");
                i.gain = a.getDouble("gain");
                i.quest = a.getString("quest");
                i.essence = a.getString("essence");
                i.questAt = a.getLong("questAt");
                i.questsDone = a.getInt("questsDone");
                i.weapon = a.getInt("weapon");
                // one from before minds: it gets a character of its own, but holds nothing against anybody
                i.mind = a.contains("mind") ? AvatarMind.load(a.getCompound("mind")) : AvatarMind.roll(new java.util.Random(i.id.getLeastSignificantBits()), i.family, AvatarLooks.OUTFITS[Math.floorMod(i.style.outfit(), AvatarLooks.OUTFITS.length)], i.traits, "", 0);
                o.avatars.put(i.id, i);
            }
            r.owners.put(t.getUUID("owner"), o);
        }
        return r;
    }

    private static ListTag strings(java.util.Collection<String> values) {
        ListTag l = new ListTag();
        values.forEach(v -> l.add(net.minecraft.nbt.StringTag.valueOf(v)));
        return l;
    }

    private static List<String> strings(CompoundTag t, String key) {
        ListTag l = t.getList(key, Tag.TAG_STRING);
        List<String> out = new ArrayList<>();
        for (int n = 0; n < l.size(); n++) out.add(l.getString(n));
        return out;
    }

    /** The owner's records in birth order. */
    public static List<Individual> list(Owner o) {
        return new ArrayList<>(o.avatars.values());
    }
}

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
        public CompoundTag body = new CompoundTag();
        public String dimension = "";
        public long pos;

        public boolean lost() { return lostUntil > 0; }
    }

    public static final class Owner {
        public int nextBirth = 1;
        public UUID selected;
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
            if (o.selected != null) t.putUUID("selected", o.selected);
            ListTag avatars = new ListTag();
            for (Individual i : o.avatars.values()) {
                CompoundTag a = new CompoundTag();
                a.putUUID("id", i.id);
                if (i.entity != null) a.putUUID("entity", i.entity);
                a.putInt("birth", i.birth);
                a.putInt("generation", i.generation);
                a.putString("name", i.name);
                a.putBoolean("out", i.out);
                a.putString("order", i.order.name());
                a.putLong("lostUntil", i.lostUntil);
                a.put("body", i.body);
                a.putString("dimension", i.dimension);
                a.putLong("pos", i.pos);
                avatars.add(a);
            }
            t.put("avatars", avatars);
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
            for (Tag rawAvatar : t.getList("avatars", Tag.TAG_COMPOUND)) {
                CompoundTag a = (CompoundTag) rawAvatar;
                Individual i = new Individual();
                i.id = a.getUUID("id");
                if (a.hasUUID("entity")) i.entity = a.getUUID("entity");
                i.birth = a.getInt("birth");
                i.generation = a.getInt("generation");
                i.name = a.getString("name");
                i.out = a.getBoolean("out");
                i.order = AvatarRecords.Order.of(a.getString("order"));
                i.lostUntil = a.getLong("lostUntil");
                i.body = a.getCompound("body");
                i.dimension = a.getString("dimension");
                i.pos = a.getLong("pos");
                o.avatars.put(i.id, i);
            }
            r.owners.put(t.getUUID("owner"), o);
        }
        return r;
    }

    /** The owner's records in birth order. */
    public static List<Individual> list(Owner o) {
        return new ArrayList<>(o.avatars.values());
    }
}

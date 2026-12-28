package com.newuniverse.nusmp.cloak;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** What a cloak looks like ({@link CloakRules}) and what is sewn into it ({@link CloakCores}), as a data component. Cleaned whenever one is made, so no file, command or packet can bring a bad one in. */
public record CloakDesign(int cut, long badge, List<String> cores) {
    public CloakDesign { cut = CloakRules.clean(cut); cores = CloakCores.clean(cores, CloakCores.MOST); }

    public static final CloakDesign PLAIN = new CloakDesign(CloakRules.PLAIN, 0, List.of());
    public static final Codec<CloakDesign> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("cut").forGetter(CloakDesign::cut), Codec.LONG.optionalFieldOf("badge", 0L).forGetter(CloakDesign::badge),
            Codec.STRING.listOf(0, 8).optionalFieldOf("cores", List.of()).forGetter(CloakDesign::cores)).apply(i, CloakDesign::new));
    public static final StreamCodec<FriendlyByteBuf, CloakDesign> STREAM = StreamCodec.of(CloakDesign::write, CloakDesign::read);

    private static void write(FriendlyByteBuf b, CloakDesign d) { b.writeInt(d.cut); b.writeLong(d.badge); b.writeByte(d.cores.size()); for (String c : d.cores) b.writeUtf(c, 80); }
    private static CloakDesign read(FriendlyByteBuf b) {
        int cut = b.readInt(); long badge = b.readLong(); int n = b.readUnsignedByte(); if (n > CloakCores.MOST) throw new io.netty.handler.codec.DecoderException("cores: " + n);
        String[] c = new String[n]; for (int i = 0; i < n; i++) c[i] = b.readUtf(80);
        return new CloakDesign(cut, badge, List.of(c));
    }

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, NUSMP.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CloakDesign>> TYPE = COMPONENTS.registerComponentType("cloak_design", b -> b.persistent(CODEC).networkSynchronized(STREAM));

    public static CloakDesign of(ItemStack s) { CloakDesign d = s.get(TYPE.get()); return d == null ? PLAIN : d; }
    public ItemStack on(ItemStack s) { s.set(TYPE.get(), this); return s; }
}

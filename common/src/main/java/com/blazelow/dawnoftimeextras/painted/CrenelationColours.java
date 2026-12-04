package com.blazelow.dawnoftimeextras.painted;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record CrenelationColours(int body, int line, int circle, int arrow) {
    public static final CrenelationColours DEFAULT = new CrenelationColours(0xB4544D, 0x2C9AE6, 0x3EA9F3, 0x8DA547);

    public static final Codec<CrenelationColours> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("body").forGetter(CrenelationColours::body),
            Codec.INT.fieldOf("line").forGetter(CrenelationColours::line),
            Codec.INT.fieldOf("circle").forGetter(CrenelationColours::circle),
            Codec.INT.fieldOf("arrow").forGetter(CrenelationColours::arrow)
    ).apply(instance, CrenelationColours::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrenelationColours> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, CrenelationColours::body,
            ByteBufCodecs.INT, CrenelationColours::line,
            ByteBufCodecs.INT, CrenelationColours::circle,
            ByteBufCodecs.INT, CrenelationColours::arrow,
            CrenelationColours::new);

    private static final java.util.Map<net.minecraft.world.level.block.Block, CrenelationColours> DEFAULTS = new java.util.HashMap<>();

    private static DataComponentType<CrenelationColours> type;

    public static void setDefault(net.minecraft.world.level.block.Block block, CrenelationColours colours) {
        DEFAULTS.put(block, colours);
    }

    public static CrenelationColours forBlock(net.minecraft.world.level.block.Block block) {
        return DEFAULTS.getOrDefault(block, DEFAULT);
    }

    public static CrenelationColours uniform(int rgb) {
        return new CrenelationColours(rgb, rgb, rgb, rgb);
    }

    public static DataComponentType<CrenelationColours> register() {
        if (type == null) {
            type = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                    ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, "crenelation_colours"),
                    DataComponentType.<CrenelationColours>builder().persistent(CODEC)
                            .networkSynchronized(STREAM_CODEC).cacheEncoding().build());
        }
        return type;
    }

    public static DataComponentType<CrenelationColours> type() {
        return type;
    }

    public int get(int part) {
        return switch (part) {
            case 0 -> body;
            case 1 -> line;
            case 2 -> circle;
            default -> arrow;
        };
    }

    public CrenelationColours with(int part, int rgb) {
        int value = rgb & 0xFFFFFF;
        return switch (part) {
            case 0 -> new CrenelationColours(value, line, circle, arrow);
            case 1 -> new CrenelationColours(body, value, circle, arrow);
            case 2 -> new CrenelationColours(body, line, value, arrow);
            default -> new CrenelationColours(body, line, circle, value);
        };
    }
}

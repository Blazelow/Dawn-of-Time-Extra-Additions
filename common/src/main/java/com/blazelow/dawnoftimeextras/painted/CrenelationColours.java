package com.blazelow.dawnoftimeextras.painted;


public record CrenelationColours(int body, int line, int circle, int arrow) {
    public static final CrenelationColours DEFAULT = new CrenelationColours(0xB4544D, 0x2C9AE6, 0x3EA9F3, 0x8DA547);

    private static final java.util.Map<net.minecraft.world.level.block.Block, CrenelationColours> DEFAULTS = new java.util.HashMap<>();

    public static void setDefault(net.minecraft.world.level.block.Block block, CrenelationColours colours) {
        DEFAULTS.put(block, colours);
    }

    public static CrenelationColours forBlock(net.minecraft.world.level.block.Block block) {
        return DEFAULTS.getOrDefault(block, DEFAULT);
    }

    public static CrenelationColours uniform(int rgb) {
        return new CrenelationColours(rgb, rgb, rgb, rgb);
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

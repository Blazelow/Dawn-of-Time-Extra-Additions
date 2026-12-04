package com.blazelow.dawnoftimeextras;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public enum StoneKind implements StringRepresentable {
    PLASTERED("plastered"),
    QUARTZ("quartz"),
    STONE("stone"),
    LIMESTONE("limestone"),
    DEEPSLATE("deepslate"),
    TUFF("tuff"),
    GRANITE("granite"),
    ANDESITE("andesite"),
    DIORITE("diorite"),
    BASALT("basalt"),
    CALCITE("calcite"),
    DRIPSTONE("dripstone"),
    NETHERRACK("netherrack"),
    BLACKSTONE("blackstone"),
    END_STONE("end_stone"),
    PRISMARINE("prismarine"),
    DARK_PRISMARINE("dark_prismarine"),
    SANDSTONE("sandstone"),
    PURPUR("purpur"),
    RED_SANDSTONE("red_sandstone");

    public static final EnumProperty<StoneKind> MATERIAL = EnumProperty.create("material", StoneKind.class);

    private final String name;

    StoneKind(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public static StoneKind of(ItemStack stack) {
        FenceMaterial material = FenceMaterial.of(stack);
        if (material == null) {
            return null;
        }
        for (StoneKind kind : values()) {
            if (kind.name().equals(material.name())) {
                return kind;
            }
        }
        return null;
    }
}

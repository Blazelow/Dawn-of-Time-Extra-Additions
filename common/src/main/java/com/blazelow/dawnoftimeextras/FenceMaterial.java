package com.blazelow.dawnoftimeextras;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum FenceMaterial implements StringRepresentable {
    QUARTZ("quartz", false),
    STONE("stone", false),
    LIMESTONE("limestone", false),
    DEEPSLATE("deepslate", false),
    TUFF("tuff", false),
    GRANITE("granite", false),
    ANDESITE("andesite", false),
    DIORITE("diorite", false),
    BASALT("basalt", false),
    CALCITE("calcite", false),
    DRIPSTONE("dripstone", false),
    NETHERRACK("netherrack", false),
    BLACKSTONE("blackstone", false),
    END_STONE("end_stone", false),
    PRISMARINE("prismarine", false),
    DARK_PRISMARINE("dark_prismarine", false),
    SANDSTONE("sandstone", false),
    PURPUR("purpur", false),
    RED_SANDSTONE("red_sandstone", false),
    MARBLE("marble", false);

    private final String name;
    private final String[] candidates;
    private Item item = Items.AIR;

    FenceMaterial(String name, boolean unused) {
        this.name = name;
        this.candidates = name.equals("quartz")
                ? new String[]{"minecraft:quartz_block"}
                : name.equals("limestone")
                ? new String[]{"dawnoftimebuilder:limestone", "dawnoftimebuilder:limestone_bricks"}
                : new String[]{"minecraft:" + name, "minecraft:" + name + "_block", "dawnoftimebuilder:" + name};
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Item item() {
        if (item == Items.AIR) {
            for (String candidate : candidates) {
                Item found = BuiltInRegistries.ITEM.get(ResourceLocation.parse(candidate));
                if (found != Items.AIR) {
                    item = found;
                    break;
                }
            }
        }
        return item;
    }

    public static FenceMaterial of(ItemStack stack) {
        for (FenceMaterial material : values()) {
            Item item = material.item();
            if (item != Items.AIR && stack.is(item)) {
                return material;
            }
        }
        return null;
    }
}

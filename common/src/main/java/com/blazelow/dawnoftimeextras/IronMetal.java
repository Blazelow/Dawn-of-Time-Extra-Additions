package com.blazelow.dawnoftimeextras;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum IronMetal implements StringRepresentable {
    IRON("iron", "iron_ingot"),
    GOLD("gold", "gold_ingot"),
    DIAMOND("diamond", "diamond"),
    NETHERITE("netherite", "netherite_ingot");

    private final String name;
    private final ResourceLocation item;

    IronMetal(String name, String item) {
        this.name = name;
        this.item = ResourceLocation.withDefaultNamespace(item);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Item item() {
        return BuiltInRegistries.ITEM.get(item);
    }

    public static IronMetal of(ItemStack stack) {
        for (IronMetal metal : values()) {
            Item item = metal.item();
            if (item != Items.AIR && stack.is(item)) {
                return metal;
            }
        }
        return null;
    }
}

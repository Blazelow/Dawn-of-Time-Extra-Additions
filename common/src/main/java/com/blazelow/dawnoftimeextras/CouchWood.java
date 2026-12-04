package com.blazelow.dawnoftimeextras;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum CouchWood implements StringRepresentable {
    OAK("oak"),
    SPRUCE("spruce"),
    BIRCH("birch"),
    JUNGLE("jungle"),
    ACACIA("acacia"),
    DARK_OAK("dark_oak"),
    MANGROVE("mangrove"),
    CHERRY("cherry"),
    BAMBOO("bamboo"),
    CRIMSON("crimson"),
    WARPED("warped"),
    CHARRED_SPRUCE("charred_spruce");

    private final String name;
    private final ResourceLocation planks;

    CouchWood(String name) {
        this.name = name;
        this.planks = name.equals("charred_spruce")
                ? ResourceLocation.fromNamespaceAndPath("dawnoftimebuilder", "charred_spruce_planks")
                : ResourceLocation.withDefaultNamespace(name + "_planks");
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Item planks() {
        return BuiltInRegistries.ITEM.get(planks);
    }

    public static CouchWood of(ItemStack stack) {
        for (CouchWood wood : values()) {
            Item item = wood.planks();
            if (item != net.minecraft.world.item.Items.AIR && stack.is(item)) {
                return wood;
            }
        }
        return null;
    }
}

package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.CrenelationColours;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;

public final class ItemData {
    public static int diffuse(net.minecraft.world.item.DyeColor colour) {
        float[] c = colour.getTextureDiffuseColors();
        return 0xFF000000 | ((int) (c[0] * 255) << 16) | ((int) (c[1] * 255) << 8) | (int) (c[2] * 255);
    }


    private static final String STATE = "BlockStateTag";
    private static final String MODEL = "CustomModelData";
    private static final String COLOURS = "dotea_colours";

    private ItemData() {
    }

    public static <T extends Comparable<T>> void setState(ItemStack stack, Property<T> property, T value) {
        stack.getOrCreateTagElement(STATE).putString(property.getName(), property.getName(value));
    }

    public static <T extends Comparable<T>> T state(ItemStack stack, Property<T> property) {
        CompoundTag tag = stack.getTagElement(STATE);
        if (tag == null || !tag.contains(property.getName())) {
            return null;
        }
        return property.getValue(tag.getString(property.getName())).orElse(null);
    }

    public static boolean flag(ItemStack stack, Property<Boolean> property) {
        return Boolean.TRUE.equals(state(stack, property));
    }

    public static void setModel(ItemStack stack, int value) {
        stack.getOrCreateTag().putInt(MODEL, value);
    }

    public static boolean hasColour(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color");
    }

    public static int colour(ItemStack stack, int fallback) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color") ? display.getInt("color") : fallback;
    }

    public static void setColour(ItemStack stack, int rgb) {
        stack.getOrCreateTagElement("display").putInt("color", rgb & 0xFFFFFF);
    }

    public static CrenelationColours colours(ItemStack stack, CrenelationColours fallback) {
        CompoundTag tag = stack.getTagElement(COLOURS);
        if (tag == null) {
            return fallback;
        }
        return new CrenelationColours(tag.getInt("Body"), tag.getInt("Line"), tag.getInt("Circle"), tag.getInt("Arrow"));
    }

    public static void setColours(ItemStack stack, CrenelationColours colours) {
        CompoundTag tag = stack.getOrCreateTagElement(COLOURS);
        tag.putInt("Body", colours.body());
        tag.putInt("Line", colours.line());
        tag.putInt("Circle", colours.circle());
        tag.putInt("Arrow", colours.arrow());
    }
}

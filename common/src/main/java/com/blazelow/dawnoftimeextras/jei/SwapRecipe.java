package com.blazelow.dawnoftimeextras.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SwapRecipe(ItemStack block, List<ItemStack> tools, List<ItemStack> results) {
}

package com.blazelow.dawnoftimeextras.painted;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class CrenelationPaintingRecipe extends CustomRecipe {
    private static final int[][] OFFSETS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    private static RecipeSerializer<CrenelationPaintingRecipe> serializer;

    public CrenelationPaintingRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static RecipeSerializer<CrenelationPaintingRecipe> register() {
        if (serializer == null) {
            serializer = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
                    ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, "crenelation_painting"),
                    new SimpleCraftingRecipeSerializer<>(CrenelationPaintingRecipe::new));
        }
        return serializer;
    }

    private static boolean isCrenelation(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof net.minecraft.world.item.BlockItem item
                && com.blazelow.dawnoftimeextras.DawnOfTimeExtras.DYED_BLOCKS.contains(item.getBlock());
    }

    private static int[] locate(CraftingInput input) {
        int found = 0;
        int cx = -1;
        int cy = -1;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (isCrenelation(input.getItem(x, y))) {
                    found++;
                    cx = x;
                    cy = y;
                }
            }
        }
        return found == 1 ? new int[]{cx, cy} : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int[] centre = locate(input);
        if (centre == null) {
            return false;
        }
        int dyes = 0;
        int items = 0;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    items++;
                }
            }
        }
        for (int[] offset : OFFSETS) {
            int x = centre[0] + offset[0];
            int y = centre[1] + offset[1];
            if (x >= 0 && y >= 0 && x < input.width() && y < input.height()
                    && input.getItem(x, y).getItem() instanceof DyeItem) {
                dyes++;
            }
        }
        return dyes > 0 && items == dyes + 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        int[] centre = locate(input);
        ItemStack source = input.getItem(centre[0], centre[1]);
        CrenelationColours current = source.getOrDefault(CrenelationColours.type(),
                CrenelationColours.forBlock(net.minecraft.world.level.block.Block.byItem(source.getItem())));
        for (int part = 0; part < OFFSETS.length; part++) {
            int x = centre[0] + OFFSETS[part][0];
            int y = centre[1] + OFFSETS[part][1];
            if (x >= 0 && y >= 0 && x < input.width() && y < input.height()
                    && input.getItem(x, y).getItem() instanceof DyeItem dye) {
                current = current.with(part, dye.getDyeColor().getTextureDiffuseColor());
            }
        }
        ItemStack result = source.copyWithCount(1);
        result.set(CrenelationColours.type(), current);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer;
    }
}

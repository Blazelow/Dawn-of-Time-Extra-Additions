package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.Registrar;

import com.blazelow.dawnoftimeextras.ItemData;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class CrenelationPaintingRecipe extends CustomRecipe {
    private static final int[][] OFFSETS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    private static RecipeSerializer<CrenelationPaintingRecipe> serializer;

    public CrenelationPaintingRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    public static RecipeSerializer<CrenelationPaintingRecipe> register() {
        if (serializer == null) {
            serializer = Registrar.register(BuiltInRegistries.RECIPE_SERIALIZER,
                    new ResourceLocation(DecorationCatalog.MOD_ID, "crenelation_painting"),
                    new SimpleCraftingRecipeSerializer<>(CrenelationPaintingRecipe::new));
        }
        return serializer;
    }

    private static ItemStack at(CraftingContainer input, int x, int y) {
        return input.getItem(x + y * input.getWidth());
    }

    private static boolean isCrenelation(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof net.minecraft.world.item.BlockItem item
                && com.blazelow.dawnoftimeextras.DawnOfTimeExtras.DYED_BLOCKS.contains(item.getBlock());
    }

    private static int[] locate(CraftingContainer input) {
        int found = 0;
        int cx = -1;
        int cy = -1;
        for (int y = 0; y < input.getHeight(); y++) {
            for (int x = 0; x < input.getWidth(); x++) {
                if (isCrenelation(at(input, x, y))) {
                    found++;
                    cx = x;
                    cy = y;
                }
            }
        }
        return found == 1 ? new int[]{cx, cy} : null;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        int[] centre = locate(input);
        if (centre == null) {
            return false;
        }
        int dyes = 0;
        int items = 0;
        for (int y = 0; y < input.getHeight(); y++) {
            for (int x = 0; x < input.getWidth(); x++) {
                if (!at(input, x, y).isEmpty()) {
                    items++;
                }
            }
        }
        for (int[] offset : OFFSETS) {
            int x = centre[0] + offset[0];
            int y = centre[1] + offset[1];
            if (x >= 0 && y >= 0 && x < input.getWidth() && y < input.getHeight()
                    && at(input, x, y).getItem() instanceof DyeItem) {
                dyes++;
            }
        }
        return dyes > 0 && items == dyes + 1;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        int[] centre = locate(input);
        ItemStack source = at(input, centre[0], centre[1]);
        CrenelationColours current = ItemData.colours(source,
                CrenelationColours.forBlock(net.minecraft.world.level.block.Block.byItem(source.getItem())));
        for (int part = 0; part < OFFSETS.length; part++) {
            int x = centre[0] + OFFSETS[part][0];
            int y = centre[1] + OFFSETS[part][1];
            if (x >= 0 && y >= 0 && x < input.getWidth() && y < input.getHeight()
                    && at(input, x, y).getItem() instanceof DyeItem dye) {
                current = current.with(part, ItemData.diffuse(dye.getDyeColor()));
            }
        }
        ItemStack result = source.copyWithCount(1);
        ItemData.setColours(result, current);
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

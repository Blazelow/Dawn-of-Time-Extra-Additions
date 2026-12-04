package com.blazelow.dawnoftimeextras.jei;

import com.blazelow.dawnoftimeextras.CouchWood;
import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.FenceMaterial;
import com.blazelow.dawnoftimeextras.StoneFancyFenceBlock;
import com.blazelow.dawnoftimeextras.StoneSwap;
import com.blazelow.dawnoftimeextras.WoodCouchBlock;
import com.blazelow.dawnoftimeextras.WoodFancyFenceBlock;
import com.blazelow.dawnoftimeextras.WoodFootstoolBlock;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class DawnOfTimeExtrasJei implements IModPlugin {
    private static final String[] STONE_FAMILIES = {"roman_stone_fancy_fence", "roman_coffer", "roman_coffer_slab", "roman_pillar", "roman_stone_big_flower_pot",
            "roman_sandstone_column", "roman_sandstone_sided_column", "roman_column", "roman_sided_column", "persian_crenelation"};

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "jei");
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, id));
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        for (Item template : DawnOfTimeExtras.DYEABLE_TEMPLATE_ITEMS) {
            registration.registerSubtypeInterpreter(template, new ISubtypeInterpreter<ItemStack>() {
                @Override
                public Object getSubtypeData(ItemStack stack, UidContext context) {
                    return stack.getOrDefault(net.minecraft.core.component.DataComponents.DYED_COLOR,
                            new net.minecraft.world.item.component.DyedItemColor(0xFFFFFF, false)).rgb();
                }

                @Override
                public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                    return Integer.toString(stack.getOrDefault(net.minecraft.core.component.DataComponents.DYED_COLOR,
                            new net.minecraft.world.item.component.DyedItemColor(0xFFFFFF, false)).rgb());
                }
            });
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SwapCategory(registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(net.minecraft.world.item.Items.BRUSH)));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<SwapRecipe> recipes = new ArrayList<>();
        for (String id : new String[]{"roman_couch", "roman_footstool", "roman_wood_fancy_fence"}) {
            Block block = block(id);
            List<ItemStack> tools = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            for (CouchWood wood : CouchWood.values()) {
                tools.add(new ItemStack(wood.planks()));
                results.add(switch (id) {
                    case "roman_couch" -> ((WoodCouchBlock) block).stackOf(wood);
                    case "roman_footstool" -> ((WoodFootstoolBlock) block).stackOf(wood);
                    default -> ((WoodFancyFenceBlock) block).stackOf(wood);
                });
            }
            recipes.add(new SwapRecipe(new ItemStack(block), tools, results));
        }
        for (String id : STONE_FAMILIES) {
            Block block = block(id);
            List<ItemStack> tools = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            for (FenceMaterial material : FenceMaterial.values()) {
                Item item = material.item();
                if (item == Items.AIR) {
                    continue;
                }
                tools.add(new ItemStack(item));
                results.add(StoneSwap.stack(block, block.defaultBlockState().setValue(StoneFancyFenceBlock.MATERIAL, material), 1));
            }
            recipes.add(new SwapRecipe(new ItemStack(block), tools, results));
        }
        registration.addRecipes(SwapCategory.TYPE, recipes);
    }
}

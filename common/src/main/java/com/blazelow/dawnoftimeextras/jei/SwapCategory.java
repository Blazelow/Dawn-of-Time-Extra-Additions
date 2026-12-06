package com.blazelow.dawnoftimeextras.jei;

import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SwapCategory implements IRecipeCategory<SwapRecipe> {
    public static final RecipeType<SwapRecipe> TYPE = RecipeType.create(DawnOfTimeExtras.MOD_ID, "swap", SwapRecipe.class);
    private static final int WIDTH = 116;
    private static final int HEIGHT = 36;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableStatic arrow;

    public SwapCategory(IGuiHelper helper, ItemStack iconStack) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, iconStack);
        this.arrow = helper.getRecipeArrow();
    }

    @Override
    public RecipeType<SwapRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("dotea.jei.swap");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SwapRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, 10, 10).addItemStack(recipe.block());
        builder.addSlot(RecipeIngredientRole.INPUT, 42, 10).addItemStacks(recipe.tools());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 10).addItemStacks(recipe.results());
    }

    @Override
    public void draw(SwapRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 62, 10);
    }
}

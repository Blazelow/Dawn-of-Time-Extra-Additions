package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.DecorationCatalog;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DyeableTemplateItem extends Item {
    public DyeableTemplateItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        DyeColor colour = DecorationCatalog.nearest(
                ItemData.colour(stack, 0xFFFFFF));
        return Component.translatable(getDescriptionId(stack), Component.translatable("color.minecraft." + colour.getName()));
    }
}

package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.DecorationCatalog;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class DyeableTemplateItem extends Item {
    public DyeableTemplateItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        DyeColor colour = DecorationCatalog.nearest(
                stack.getOrDefault(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFFF, false)).rgb());
        return Component.translatable(getDescriptionId(stack), Component.translatable("color.minecraft." + colour.getName()));
    }
}

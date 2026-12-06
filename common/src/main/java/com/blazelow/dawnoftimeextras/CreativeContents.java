package com.blazelow.dawnoftimeextras;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

public final class CreativeContents {
    private CreativeContents() {
    }

    public static CreativeModeTab build(CreativeModeTab.Builder builder) {
        List<ItemLike> allItems = DawnOfTimeExtras.tabItems();
        CreativeModeTab tab = builder
                .icon(() -> new ItemStack(DawnOfTimeExtras.TAB_ICON))
                .title(Component.translatable("itemGroup.dotea.extra_additions"))
                .displayItems((parameters, output) -> allItems.forEach(item -> {
                    if (item instanceof Item template && DawnOfTimeExtras.DYEABLE_TEMPLATE_ITEMS.contains(template)) {
                        for (DyeColor colour : DyeColor.values()) {
                            ItemStack stack = new ItemStack(template);
                            ItemData.setColour(stack, ItemData.diffuse(colour) & 0xFFFFFF);
                            output.accept(stack);
                        }
                    } else {
                        output.accept(item);
                    }
                }))
                .build();
        DawnOfTimeExtras.EXTRA_ADDITIONS_TAB = tab;
        return tab;
    }
}

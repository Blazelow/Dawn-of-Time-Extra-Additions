package com.blazelow.dawnoftimeextras;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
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
                            stack.set(DataComponents.DYED_COLOR,
                                    new DyedItemColor(colour.getTextureDiffuseColor() & 0xFFFFFF, false));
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

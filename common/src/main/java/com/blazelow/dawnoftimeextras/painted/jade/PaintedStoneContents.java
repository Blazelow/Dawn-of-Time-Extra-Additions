package com.blazelow.dawnoftimeextras.painted.jade;

import com.blazelow.dawnoftimeextras.painted.DecorationCatalog;
import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PaintedStoneContents implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, "painted_stone_contents");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof PaintedStoneBlockEntity stone)) {
            return;
        }
        boolean header = false;
        for (DecorationCatalog.Entry entry : DecorationCatalog.entries()) {
            int count = (int) stone.decorations().values().stream().filter(entry.item()::equals).count();
            if (count == 0) {
                continue;
            }
            if (!header) {
                tooltip.add(Component.translatable("dotea.jade.contains"));
                header = true;
            }
            tooltip.add(Component.literal(count + "× ").append(DecorationCatalog.stackFor(entry.item())
                    .orElse(ItemStack.EMPTY).getHoverName()));
        }
    }
}

package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class DawnOfTimeExtrasFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PaintedStoneBlockEntity.setFactory(FabricPaintedStoneBlockEntity::new);
        DawnOfTimeExtras.init();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "extra_additions"),
                CreativeContents.build(FabricItemGroup.builder()));
    }
}

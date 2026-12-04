package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(DawnOfTimeExtras.MOD_ID)
public class DawnOfTimeExtrasNeoForge {
    public DawnOfTimeExtrasNeoForge(IEventBus modBus) {
        PaintedStoneBlockEntity.setFactory(NeoPaintedStoneBlockEntity::new);
        modBus.addListener(this::onRegister);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DawnOfTimeExtrasNeoForgeClient.init(modBus);
        }
    }

    private void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            DawnOfTimeExtras.init();
        }
        if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            DawnOfTimeExtras.init();
            event.register(Registries.CREATIVE_MODE_TAB,
                    ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "extra_additions"),
                    () -> CreativeContents.build(CreativeModeTab.builder()));
        }
    }
}

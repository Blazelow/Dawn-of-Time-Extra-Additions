package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

@Mod(DawnOfTimeExtras.MOD_ID)
public class DawnOfTimeExtrasNeoForge {
    public DawnOfTimeExtrasNeoForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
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
                    new ResourceLocation(DawnOfTimeExtras.MOD_ID, "extra_additions"),
                    () -> CreativeContents.build(CreativeModeTab.builder()));
        }
    }
}

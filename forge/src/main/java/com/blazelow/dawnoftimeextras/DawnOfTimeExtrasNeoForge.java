package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod(DawnOfTimeExtras.MOD_ID)
public class DawnOfTimeExtrasNeoForge {
    private record Pending(ResourceLocation id, Object value) {
    }

    private final Map<ResourceKey<?>, List<Pending>> pending = new HashMap<>();

    public DawnOfTimeExtrasNeoForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        PaintedStoneBlockEntity.setFactory(NeoPaintedStoneBlockEntity::new);
        Registrar.setHandler(new Registrar.Handler() {
            @Override
            public <V, T extends V> T register(Registry<V> registry, ResourceLocation id, T value) {
                pending.computeIfAbsent(registry.key(), key -> new ArrayList<>()).add(new Pending(id, value));
                return value;
            }
        });
        modBus.addListener(this::onRegister);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DawnOfTimeExtrasNeoForgeClient.init(modBus);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void onRegister(RegisterEvent event) {
        DawnOfTimeExtras.init();
        List<Pending> entries = pending.remove(event.getRegistryKey());
        if (entries != null) {
            for (Pending entry : entries) {
                event.register((ResourceKey) event.getRegistryKey(), entry.id(), () -> entry.value());
            }
        }
        if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            event.register(Registries.CREATIVE_MODE_TAB,
                    new ResourceLocation(DawnOfTimeExtras.MOD_ID, "extra_additions"),
                    () -> CreativeContents.build(CreativeModeTab.builder()));
        }
    }
}

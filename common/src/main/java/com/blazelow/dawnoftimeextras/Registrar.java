package com.blazelow.dawnoftimeextras;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public final class Registrar {
    public interface Handler {
        <V, T extends V> T register(Registry<V> registry, ResourceLocation id, T value);
    }

    private static Handler handler = new Handler() {
        @Override
        public <V, T extends V> T register(Registry<V> registry, ResourceLocation id, T value) {
            return Registry.register(registry, id, value);
        }
    };

    private Registrar() {
    }

    public static void setHandler(Handler replacement) {
        handler = replacement;
    }

    public static <V, T extends V> T register(Registry<V> registry, ResourceLocation id, T value) {
        return handler.register(registry, id, value);
    }
}

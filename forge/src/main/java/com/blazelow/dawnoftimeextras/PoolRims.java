package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.PoolQuads;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelEvent;

public final class PoolRims {
    private PoolRims() {
    }

    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        PoolQuads.rimModels().forEach(model -> event.register(model));
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        PoolQuads.Rims rims = PoolQuads.rims(model -> event.getModels().get(model));
        event.getModels().replaceAll((key, model) -> {
            if (!key.getNamespace().equals(DawnOfTimeExtras.MOD_ID) || ModelKeys.inventory(key)) {
                return model;
            }
            if (key.getPath().equals("german_pool")) {
                return new PoolModel(model, rims.pool());
            }
            if (key.getPath().equals("german_small_pool")) {
                return new PoolModel(model, rims.small());
            }
            return model;
        });
    }
}

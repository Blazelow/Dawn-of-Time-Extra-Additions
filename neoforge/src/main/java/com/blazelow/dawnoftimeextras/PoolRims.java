package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.PoolQuads;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class PoolRims {
    private PoolRims() {
    }

    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        PoolQuads.rimModels().forEach(model -> event.register(ModelResourceLocation.standalone(model)));
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        PoolQuads.Rims rims = PoolQuads.rims(model -> event.getModels().get(ModelResourceLocation.standalone(model)));
        event.getModels().replaceAll((key, model) -> {
            if (!key.id().getNamespace().equals(DawnOfTimeExtras.MOD_ID) || key.variant().equals("inventory")) {
                return model;
            }
            if (key.id().getPath().equals("german_pool")) {
                return new PoolModel(model, rims.pool());
            }
            if (key.id().getPath().equals("german_small_pool")) {
                return new PoolModel(model, rims.small());
            }
            return model;
        });
    }
}

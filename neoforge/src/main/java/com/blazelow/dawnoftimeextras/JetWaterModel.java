package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.JetQuads;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class JetWaterModel extends BakedModelWrapper<BakedModel> {
    private final TextureAtlasSprite water;

    private JetWaterModel(BakedModel original, TextureAtlasSprite water) {
        super(original);
        this.water = water;
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        TextureAtlasSprite water = event.getTextureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS,
                ResourceLocation.withDefaultNamespace("block/water_still")));
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ModelResourceLocation key = entry.getKey();
            if (key.id().getNamespace().equals(DawnOfTimeExtras.MOD_ID) && key.id().getPath().equals("german_water_jet")
                    && !key.variant().equals("inventory")) {
                event.getModels().put(key, new JetWaterModel(entry.getValue(), water));
            }
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        return JetQuads.apply(super.getQuads(state, side, rand, data, renderType), water);
    }
}

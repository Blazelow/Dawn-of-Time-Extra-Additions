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
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

public class JetWaterModel extends BakedModelWrapper<BakedModel> {
    private final TextureAtlasSprite water;

    private JetWaterModel(BakedModel original, TextureAtlasSprite water) {
        super(original);
        this.water = water;
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        TextureAtlasSprite water = ModelKeys.sprite(new ResourceLocation("block/water_still"));
        for (Map.Entry<ResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ResourceLocation key = entry.getKey();
            if (key.getNamespace().equals(DawnOfTimeExtras.MOD_ID) && key.getPath().equals("german_water_jet")
                    && !ModelKeys.inventory(key)) {
                event.getModels().put(key, new JetWaterModel(entry.getValue(), water));
            }
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        return JetQuads.apply(super.getQuads(state, side, rand, data, renderType), water);
    }
}

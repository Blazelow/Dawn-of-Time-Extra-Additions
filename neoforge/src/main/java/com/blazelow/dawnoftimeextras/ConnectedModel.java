package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.ConnectedQuads;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class ConnectedModel extends BakedModelWrapper<BakedModel> {
    public static final ModelProperty<Integer> NEIGHBOURS = new ModelProperty<>();

    private final ConnectedQuads connected;

    public ConnectedModel(BakedModel original, String group) {
        super(original);
        this.connected = new ConnectedQuads(group);
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ModelResourceLocation key = entry.getKey();
            if (!key.id().getNamespace().equals(DawnOfTimeExtras.MOD_ID) || key.variant().equals("inventory")) {
                continue;
            }
            if (ConnectedQuads.connects(key.id().getPath())) {
                event.getModels().put(key, new ConnectedModel(entry.getValue(), key.id().getPath()));
            }
        }
    }

    public static void onStitched(TextureAtlasStitchedEvent event) {
        if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
            ConnectedQuads.clearTiles();
        }
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        data = super.getModelData(level, pos, state, data);
        return data.derive().with(NEIGHBOURS, connected.mask(level, pos)).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
        Integer mask = data.get(NEIGHBOURS);
        return mask == null ? quads : connected.apply(quads, mask);
    }
}

package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.PoolQuads;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class PoolModel extends BakedModelWrapper<BakedModel> {
    public static final ModelProperty<Integer> OPEN_SIDES = new ModelProperty<>();

    private final Map<FenceMaterial, Map<Direction, List<BakedQuad>>> rims;

    public PoolModel(BakedModel original, Map<FenceMaterial, Map<Direction, List<BakedQuad>>> rims) {
        super(original);
        this.rims = rims;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        data = super.getModelData(level, pos, state, data);
        return data.derive().with(OPEN_SIDES, PoolQuads.openSides(level, pos, state)).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        List<BakedQuad> base = super.getQuads(state, side, rand, data, renderType);
        Integer mask = data.get(OPEN_SIDES);
        if (state == null || side != null || mask == null || (renderType != null && renderType != RenderType.solid())) {
            return base;
        }
        return PoolQuads.append(base, rims, state, mask);
    }
}

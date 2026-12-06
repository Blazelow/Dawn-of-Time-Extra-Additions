package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import java.util.Map;

public class NeoPaintedStoneBlockEntity extends PaintedStoneBlockEntity {
    public static final ModelProperty<Map<Direction, ResourceLocation>> DECORATIONS = new ModelProperty<>();

    public NeoPaintedStoneBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void requestRenderData() {
        requestModelDataUpdate();
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(DECORATIONS, Map.copyOf(decorations())).build();
    }
}

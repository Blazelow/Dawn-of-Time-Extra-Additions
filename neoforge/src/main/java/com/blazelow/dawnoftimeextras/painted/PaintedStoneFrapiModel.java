package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.client.PaintedQuads;
import com.blazelow.dawnoftimeextras.client.PaintedQuads.Decoration;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

final class PaintedStoneFrapiModel extends PaintedStoneBakedModel implements FabricBakedModel {

    private PaintedStoneFrapiModel(BakedModel original, Map<ResourceLocation, Decoration> decorations) {
        super(original, decorations);
    }

    static BakedModel wrap(BakedModel original, Map<ResourceLocation, Decoration> decorations) {
        return new PaintedStoneFrapiModel(original, decorations);
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        context.bakedModelConsumer().accept(originalModel, state);
        if (!(view.getBlockEntity(pos) instanceof PaintedStoneBlockEntity stone)) {
            return;
        }
        List<BakedQuad> quads = new ArrayList<>();
        for (Direction side : Direction.values()) {
            stone.get(side).map(decorations::get).ifPresent(decoration -> PaintedQuads.addCubeFace(quads, decoration, side));
        }
        if (!quads.isEmpty()) {
            context.bakedModelConsumer().accept(new DecorationModel(originalModel, quads), state);
        }
    }

    private static final class DecorationModel extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> quads;

        private DecorationModel(BakedModel base, List<BakedQuad> quads) {
            super(base);
            this.quads = quads;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
            List<BakedQuad> out = new ArrayList<>();
            if (side != null) {
                for (BakedQuad quad : quads) {
                    if (quad.getDirection() == side) {
                        out.add(quad);
                    }
                }
            }
            return out;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
            return getQuads(state, side, random);
        }
    }
}

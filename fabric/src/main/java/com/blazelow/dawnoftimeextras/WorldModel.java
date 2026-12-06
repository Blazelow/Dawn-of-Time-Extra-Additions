package com.blazelow.dawnoftimeextras;

import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Supplier;

final class WorldModel extends ForwardingBakedModel {
    private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST};

    interface Logic {
        Pass prepare(BlockAndTintGetter view, BlockState state, BlockPos pos);
    }

    interface Pass {
        List<BakedQuad> apply(List<BakedQuad> quads, Direction side);
    }

    private final Logic logic;
    private final boolean water;

    WorldModel(BakedModel original, boolean water, Logic logic) {
        this.wrapped = original;
        this.water = water;
        this.logic = logic;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        RenderMaterial normal = renderer.materialFinder().find();
        RenderMaterial translucent = water ? renderer.materialFinder().blendMode(BlendMode.TRANSLUCENT).find() : normal;
        Pass pass = logic.prepare(view, state, pos);
        QuadEmitter emitter = context.getEmitter();
        for (Direction side : SIDES) {
            for (BakedQuad quad : pass.apply(wrapped.getQuads(state, side, random.get()), side)) {
                emitter.fromVanilla(quad, water && quad.getTintIndex() >= 0 ? translucent : normal, side);
                emitter.emit();
            }
        }
    }
}

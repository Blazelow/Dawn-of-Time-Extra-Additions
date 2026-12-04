package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.NeoPaintedStoneBlockEntity;
import com.blazelow.dawnoftimeextras.client.PaintedQuads;
import com.blazelow.dawnoftimeextras.client.PaintedQuads.Decoration;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PaintedStoneBakedModel extends BakedModelWrapper<BakedModel> {
    final Map<ResourceLocation, Decoration> decorations;
    private final boolean shaped;

    PaintedStoneBakedModel(BakedModel original, Map<ResourceLocation, Decoration> decorations) {
        this(original, decorations, false);
    }

    PaintedStoneBakedModel(BakedModel original, Map<ResourceLocation, Decoration> decorations, boolean shaped) {
        super(original);
        this.decorations = decorations;
        this.shaped = shaped;
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, Decoration> shared = PaintedQuads.bake(texture -> event.getTextureGetter()
                .apply(new Material(TextureAtlas.LOCATION_BLOCKS, texture)));
        for (String id : PaintedQuads.SHAPED_BLOCK_IDS) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, id));
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation key = BlockModelShaper.stateToModelLocation(state);
                BakedModel original = event.getModels().get(key);
                if (original != null) {
                    event.getModels().put(key, new PaintedStoneBakedModel(original, shared, true));
                }
            }
        }
        for (String id : PaintedQuads.BLOCK_IDS) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, id));
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation key = BlockModelShaper.stateToModelLocation(state);
                BakedModel original = event.getModels().get(key);
                if (original != null) {
                    event.getModels().put(key, fabricRendererPresent() ? PaintedStoneFrapiModel.wrap(original, shared) : new PaintedStoneBakedModel(original, shared));
                }
            }
        }
    }

    private static boolean fabricRendererPresent() {
        try {
            Class.forName("net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel", false,
                    PaintedStoneBakedModel.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
        List<BakedQuad> base = originalModel.getQuads(state, side, random);
        if (!shaped && side == null || (renderType != null && renderType != RenderType.cutout())) {
            return base;
        }
        Map<Direction, ResourceLocation> faces = data.get(NeoPaintedStoneBlockEntity.DECORATIONS);
        if (faces == null) {
            return base;
        }
        if (shaped) {
            return PaintedQuads.shaped(decorations, base, faces);
        }
        ResourceLocation template = faces.get(side);
        Decoration decoration = template == null ? null : decorations.get(template);
        if (decoration == null) {
            return base;
        }
        List<BakedQuad> quads = new ArrayList<>(base);
        PaintedQuads.addCubeFace(quads, decoration, side);
        return quads;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.cutout());
    }
}

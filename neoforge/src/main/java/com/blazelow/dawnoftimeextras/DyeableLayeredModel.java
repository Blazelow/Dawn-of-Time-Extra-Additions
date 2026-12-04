package com.blazelow.dawnoftimeextras;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import com.blazelow.dawnoftimeextras.client.DyeableQuads;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DyeableLayeredModel extends BakedModelWrapper<BakedModel> {
    private final ResourceLocation source;
    private final TextureAtlasSprite fabric;
    private final TextureAtlasSprite frame;
    private final TextureAtlasSprite gold;

    DyeableLayeredModel(BakedModel original, ResourceLocation source, TextureAtlasSprite fabric, TextureAtlasSprite frame,
                        TextureAtlasSprite gold) {
        super(original);
        this.source = source;
        this.fabric = fabric;
        this.frame = frame;
        this.gold = gold;
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ModelResourceLocation key = entry.getKey();
            if (!key.id().getNamespace().equals(DawnOfTimeExtras.MOD_ID)) {
                continue;
            }
            String texture = DawnOfTimeExtras.LAYERED_MODEL_IDS.get(key.id().getPath());
            if (texture == null) {
                continue;
            }
            ResourceLocation base = ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "block/" + texture);
            TextureAtlasSprite fabric = event.getTextureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS,
                    base.withSuffix("_fabric")));
            TextureAtlasSprite frame = event.getTextureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS,
                    base.withSuffix("_frame")));
            TextureAtlasSprite gold = DyeableQuads.optional(event.getTextureGetter().apply(
                    new Material(TextureAtlas.LOCATION_BLOCKS, base.withSuffix("_gold"))));
            event.getModels().put(key, new DyeableLayeredModel(entry.getValue(), base, fabric, frame, gold));
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return DyeableQuads.layer(originalModel.getQuads(state, side, random), source, fabric, frame, gold);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
        return DyeableQuads.layer(originalModel.getQuads(state, side, random, data, renderType), source, fabric, frame, gold);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        originalModel.applyTransform(context, pose, leftHand);
        return this;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return List.of(this);
    }
}

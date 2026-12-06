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
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DyeableLayeredModel extends BakedModelWrapper<BakedModel> {
    private final ResourceLocation source;
    private TextureAtlasSprite fabric;
    private TextureAtlasSprite frame;
    private TextureAtlasSprite gold;

    DyeableLayeredModel(BakedModel original, ResourceLocation source) {
        super(original);
        this.source = source;
    }

    private void sprites() {
        if (fabric == null) {
            fabric = ModelKeys.sprite(source.withSuffix("_fabric"));
            frame = ModelKeys.sprite(source.withSuffix("_frame"));
            gold = DyeableQuads.optional(ModelKeys.sprite(source.withSuffix("_gold")));
        }
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ResourceLocation key = entry.getKey();
            if (!key.getNamespace().equals(DawnOfTimeExtras.MOD_ID)) {
                continue;
            }
            String texture = DawnOfTimeExtras.LAYERED_MODEL_IDS.get(key.getPath());
            if (texture == null) {
                continue;
            }
            ResourceLocation base = new ResourceLocation(DawnOfTimeExtras.MOD_ID, "block/" + texture);
            event.getModels().put(key, new DyeableLayeredModel(entry.getValue(), base));
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        sprites();
        return DyeableQuads.layer(originalModel.getQuads(state, side, random), source, fabric, frame, gold);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
        sprites();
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

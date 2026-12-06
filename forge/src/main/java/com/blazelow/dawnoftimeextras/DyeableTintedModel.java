package com.blazelow.dawnoftimeextras;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import com.blazelow.dawnoftimeextras.client.DyeableQuads;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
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

public class DyeableTintedModel extends BakedModelWrapper<BakedModel> {
    public DyeableTintedModel(BakedModel original) {
        super(original);
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ResourceLocation, BakedModel> entry : new ArrayList<>(event.getModels().entrySet())) {
            ResourceLocation key = entry.getKey();
            if (key.getNamespace().equals(DawnOfTimeExtras.MOD_ID)
                    && DawnOfTimeExtras.TINTED_MODEL_IDS.contains(key.getPath())) {
                event.getModels().put(entry.getKey(), new DyeableTintedModel(entry.getValue()));
            }
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return DyeableQuads.tint(originalModel.getQuads(state, side, random));
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
        return DyeableQuads.tint(originalModel.getQuads(state, side, random, data, renderType));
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

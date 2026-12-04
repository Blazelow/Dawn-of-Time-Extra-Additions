package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class StoneSwap {
    private StoneSwap() {
    }

    public static ItemStack stack(Block block, BlockState state, int count) {
        FenceMaterial material = state.getValue(StoneFancyFenceBlock.MATERIAL);
        ItemStack stack = new ItemStack(block, count);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(StoneFancyFenceBlock.MATERIAL, material));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(material.ordinal() + 1));
        return stack;
    }

    public static ItemInteractionResult use(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                            boolean allowSandstone) {
        FenceMaterial material = FenceMaterial.of(stack);
        if (material == null || material == state.getValue(StoneFancyFenceBlock.MATERIAL)
                || (!allowSandstone && material == FenceMaterial.SANDSTONE)) {
            return null;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(StoneFancyFenceBlock.MATERIAL, material), 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }
}

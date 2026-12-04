package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class WoodSwap {
    private WoodSwap() {
    }

    public static ItemStack stack(Block block, CouchWood wood) {
        ItemStack stack = new ItemStack(block);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(WoodCouchBlock.WOOD, wood));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(wood.ordinal() + 1));
        return stack;
    }

    public static ItemInteractionResult use(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                            boolean spruce) {
        CouchWood wood = CouchWood.of(held);
        if (wood == null || wood == state.getValue(WoodCouchBlock.WOOD)) {
            return null;
        }
        if (wood == CouchWood.SPRUCE && !spruce) {
            return null;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(WoodCouchBlock.WOOD, wood), 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }
}

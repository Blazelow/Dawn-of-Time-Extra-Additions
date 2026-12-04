package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public final class StonePaint {
    private StonePaint() {
    }

    public static ItemInteractionResult use(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                            Set<StoneKind> allowed) {
        BlockState next;
        if (held.getItem() instanceof DyeItem dye) {
            next = DyeableBlocks.painted(state, dye.getDyeColor())
                    .setValue(StoneKind.MATERIAL, StoneKind.PLASTERED);
            if (next == state) {
                return ItemInteractionResult.SUCCESS;
            }
        } else {
            StoneKind kind = StoneKind.of(held);
            if (kind == null || !allowed.contains(kind)) {
                return null;
            }
            next = state.setValue(StoneKind.MATERIAL, kind).setValue(DyeableBlocks.COLOUR, DyeColor.WHITE)
                    .setValue(DyeableBlocks.PAINTED_WHITE, false);
            if (next == state) {
                return null;
            }
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, next, 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    public static ItemStack stack(Block block, BlockState state) {
        DyeColor colour = state.getValue(DyeableBlocks.COLOUR);
        StoneKind kind = state.getValue(StoneKind.MATERIAL);
        ItemStack stack = new ItemStack(block);
        BlockItemStateProperties properties = BlockItemStateProperties.EMPTY
                .with(DyeableBlocks.COLOUR, colour).with(StoneKind.MATERIAL, kind);
        if (DyeableBlocks.paintedWhite(state)) {
            properties = properties.with(DyeableBlocks.PAINTED_WHITE, true);
        }
        stack.set(DataComponents.BLOCK_STATE, properties);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(kind.ordinal() + 1));
        return stack;
    }
}

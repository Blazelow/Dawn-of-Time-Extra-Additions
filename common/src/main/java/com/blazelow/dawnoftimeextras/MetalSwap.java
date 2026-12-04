package com.blazelow.dawnoftimeextras;

import java.util.Set;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;

public final class MetalSwap {
    public static final EnumProperty<IronMetal> METAL = EnumProperty.create("metal", IronMetal.class);

    private MetalSwap() {
    }

    public static ItemStack stack(Block block, BlockState state, int count) {
        IronMetal metal = state.getValue(METAL);
        ItemStack stack = new ItemStack(block, count);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(METAL, metal));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(metal.ordinal() + 1));
        return stack;
    }

    public static ItemInteractionResult use(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                            Set<IronMetal> allowed) {
        IronMetal metal = IronMetal.of(held);
        if (metal == null || metal == state.getValue(METAL) || !allowed.contains(metal)) {
            return null;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(METAL, metal), 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }
}

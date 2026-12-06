package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dawnoftime.dawnoftime.block.templates.PlateBlock;

import java.util.List;

public class StoneFancyFenceBlock extends PlateBlock {
    public static final EnumProperty<FenceMaterial> MATERIAL = EnumProperty.create("material", FenceMaterial.class);

    public StoneFancyFenceBlock(BlockBehaviour.Properties properties, VoxelShape[] shapes) {
        super(properties, shapes);
        this.registerDefaultState(this.defaultBlockState().setValue(MATERIAL, FenceMaterial.MARBLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MATERIAL);
    }

    public ItemStack stackOf(FenceMaterial material) {
        ItemStack stack = new ItemStack(this);
        ItemData.setState(stack, MATERIAL, material);
        ItemData.setModel(stack, material.ordinal() + 1);
        return stack;
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return stackOf(state.getValue(MATERIAL));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(stackOf(state.getValue(MATERIAL)));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        FenceMaterial material = FenceMaterial.of(stack);
        if (material == null || material == state.getValue(MATERIAL)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(MATERIAL, material), 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult itemResult = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (!itemResult.passes()) {
            return itemResult.result();
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}

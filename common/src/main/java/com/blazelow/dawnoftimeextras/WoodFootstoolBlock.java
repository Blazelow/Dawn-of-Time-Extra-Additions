package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.dawnoftime.dawnoftime.block.roman.BirchFootstoolBlock;

import java.util.List;

public class WoodFootstoolBlock extends BirchFootstoolBlock {
    public WoodFootstoolBlock(BlockBehaviour.Properties properties, float pixelsYOffset) {
        super(properties, pixelsYOffset);
        this.registerDefaultState(this.defaultBlockState().setValue(WoodCouchBlock.WOOD, CouchWood.BIRCH));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WoodCouchBlock.WOOD);
    }

    public ItemStack stackOf(CouchWood wood) {
        ItemStack stack = new ItemStack(this);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(WoodCouchBlock.WOOD, wood));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(wood.ordinal() + 1));
        return stack;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return stackOf(state.getValue(WoodCouchBlock.WOOD));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(stackOf(state.getValue(WoodCouchBlock.WOOD)));
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        CouchWood wood = CouchWood.of(stack);
        if (wood == null || wood == state.getValue(WoodCouchBlock.WOOD)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(WoodCouchBlock.WOOD, wood), 3);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }
}

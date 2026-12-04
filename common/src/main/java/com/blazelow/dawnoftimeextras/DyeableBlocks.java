package com.blazelow.dawnoftimeextras;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public final class DyeableBlocks {
    public static final EnumProperty<DyeColor> COLOUR = EnumProperty.create("colour", DyeColor.class);

    public static final BooleanProperty PAINTED_WHITE = BooleanProperty.create("painted_white");

    private DyeableBlocks() {
    }

    public static ItemInteractionResult dye(ItemStack stack, Level level, Player player, BlockPos... positions) {
        if (!(stack.getItem() instanceof DyeItem dye)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        DyeColor colour = dye.getDyeColor();
        boolean changed = false;
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (!state.hasProperty(COLOUR)) {
                continue;
            }
            BlockState next = painted(state, colour);
            if (next != state) {
                level.setBlock(pos, next, 3);
                changed = true;
            }
        }
        if (changed && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    public static BlockState painted(BlockState state, DyeColor colour) {
        BlockState next = state.setValue(COLOUR, colour);
        return next.hasProperty(PAINTED_WHITE) ? next.setValue(PAINTED_WHITE, colour == DyeColor.WHITE) : next;
    }

    public static boolean paintedWhite(BlockState state) {
        return state.hasProperty(PAINTED_WHITE) && state.getValue(PAINTED_WHITE);
    }

    public static int rgb(BlockState state) {
        return paintedWhite(state) && state.getValue(COLOUR) == DyeColor.WHITE
                ? rgb(DyeColor.WHITE) : rgb(state.getBlock(), state.getValue(COLOUR));
    }

    public static int rgb(net.minecraft.world.level.block.Block block, DyeColor colour) {
        Integer original = colour == DyeColor.WHITE ? DawnOfTimeExtras.ORIGINAL_TINTS.get(block) : null;
        return original != null ? original : rgb(colour);
    }

    public static int altRgb(net.minecraft.world.level.block.Block block, DyeColor colour) {
        Integer fixed = DawnOfTimeExtras.ORIGINAL_ALT_TINTS.get(block);
        if (fixed != null && fixed == 0xFFFFFF) {
            return 0xFFFFFF;
        }
        Integer original = colour == DyeColor.WHITE ? fixed : null;
        return original != null ? original : rgb(colour);
    }

    public static int altRgb(ItemStack stack) {
        net.minecraft.world.level.block.Block block = stack.getItem() instanceof net.minecraft.world.item.BlockItem bi ? bi.getBlock() : null;
        return altRgb(block, of(stack));
    }

    public static int rgb(DyeColor colour) {
        return colour.getTextureDiffuseColor() & 0xFFFFFF;
    }

    public static int rgb(ItemStack stack) {
        net.minecraft.world.level.block.Block block = stack.getItem() instanceof net.minecraft.world.item.BlockItem bi ? bi.getBlock() : null;
        BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);
        boolean white = properties != null && Boolean.TRUE.equals(properties.get(PAINTED_WHITE));
        return white && of(stack) == DyeColor.WHITE ? rgb(DyeColor.WHITE) : rgb(block, of(stack));
    }

    public static DyeColor of(ItemStack stack) {
        BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);
        DyeColor colour = properties == null ? null : properties.get(COLOUR);
        return colour == null ? DyeColor.WHITE : colour;
    }
}

package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;

public enum ItemInteractionResult {
    SUCCESS,
    CONSUME,
    CONSUME_PARTIAL,
    PASS_TO_DEFAULT_BLOCK_INTERACTION,
    SKIP_DEFAULT_BLOCK_INTERACTION,
    FAIL;

    public InteractionResult result() {
        return switch (this) {
            case SUCCESS -> InteractionResult.SUCCESS;
            case CONSUME, CONSUME_PARTIAL -> InteractionResult.CONSUME;
            case FAIL, SKIP_DEFAULT_BLOCK_INTERACTION -> InteractionResult.FAIL;
            case PASS_TO_DEFAULT_BLOCK_INTERACTION -> InteractionResult.PASS;
        };
    }

    public boolean passes() {
        return this == PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}

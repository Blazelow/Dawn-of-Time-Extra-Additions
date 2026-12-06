package com.blazelow.dawnoftimeextras;

import net.minecraft.world.level.block.state.properties.IntegerProperty;

public interface Basin {
    IntegerProperty levelProperty();

    int maxLevel();

    int faucetLevel();
}

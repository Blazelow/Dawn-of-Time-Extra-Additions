package com.blazelow.dawnoftimeextras.painted.jade;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class PaintedStoneJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PaintedStoneContents.INSTANCE, PaintedStoneBlock.class);
        registration.registerBlockComponent(MaterialContents.INSTANCE, net.minecraft.world.level.block.Block.class);
    }
}

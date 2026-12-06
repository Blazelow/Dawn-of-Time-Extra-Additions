package com.blazelow.dawnoftimeextras.mixin;

import com.blazelow.dawnoftimeextras.IrisBridge;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumWaterMixin {
    @Unique
    private int dawnoftimeextras$mode;

    @Unique
    private boolean dawnoftimeextras$water;

    @Inject(method = "renderModel", at = @At("HEAD"), require = 0, remap = false)
    private void dawnoftimeextras$beginModel(BakedModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        this.dawnoftimeextras$mode = IrisBridge.modeOf(state);
    }

    @Inject(method = "renderModel", at = @At("TAIL"), require = 0, remap = false)
    private void dawnoftimeextras$endModel(BakedModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        this.dawnoftimeextras$mode = 0;
    }

    @Inject(method = "processQuad", at = @At("HEAD"), require = 0, remap = false)
    private void dawnoftimeextras$beginQuad(@Coerce Object quad, CallbackInfo ci) {
        this.dawnoftimeextras$water = this.dawnoftimeextras$mode != 0 && IrisBridge.begin(this, quad, this.dawnoftimeextras$mode);
    }

    @Inject(method = "processQuad", at = @At("RETURN"), require = 0, remap = false)
    private void dawnoftimeextras$endQuad(@Coerce Object quad, CallbackInfo ci) {
        if (this.dawnoftimeextras$water) {
            this.dawnoftimeextras$water = false;
            IrisBridge.end(this);
        }
    }
}

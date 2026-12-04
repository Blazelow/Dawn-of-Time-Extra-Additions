package com.blazelow.dawnoftimeextras.mixin;

import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.IrisBridge;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings", remap = false)
public abstract class IrisWaterMixin {
    private static final String[] WATER_BLOCKS = {"german_pool", "german_small_pool", "german_faucet", "water_flowing_trickle", "german_water_jet"};

    @ModifyVariable(method = "setBlockStateIds", at = @At("HEAD"), argsOnly = true, require = 0, remap = false)
    private Object2IntMap<BlockState> dawnoftimeextras$treatBasinsAsWater(Object2IntMap<BlockState> ids) {
        if (ids == null || !IrisBridge.packUsesWholeBlock()) {
            return ids;
        }
        BlockState water = Blocks.WATER.defaultBlockState();
        if (!ids.containsKey(water)) {
            return ids;
        }
        int id = ids.getInt(water);
        for (String name : WATER_BLOCKS) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, name));
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (!ids.containsKey(state)) {
                    ids.put(state, id);
                }
            }
        }
        return ids;
    }
}

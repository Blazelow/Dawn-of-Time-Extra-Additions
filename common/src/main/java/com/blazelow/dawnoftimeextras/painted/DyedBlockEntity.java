package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.Registrar;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DyedBlockEntity extends BlockEntity {
    private static BlockEntityType<DyedBlockEntity> type;

    private CrenelationColours colours;

    public DyedBlockEntity(BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.colours = CrenelationColours.forBlock(state.getBlock());
    }

    public static BlockEntityType<DyedBlockEntity> register(Block... blocks) {
        type = Registrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                new ResourceLocation(DecorationCatalog.MOD_ID, "dyed"),
                BlockEntityType.Builder.of(DyedBlockEntity::new, blocks).build(null));
        return type;
    }

    public CrenelationColours colours() {
        return colours;
    }

    public int colour(int part) {
        return colours.get(part);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Body", colours.body());
        tag.putInt("Line", colours.line());
        tag.putInt("Circle", colours.circle());
        tag.putInt("Arrow", colours.arrow());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CrenelationColours d = CrenelationColours.forBlock(getBlockState().getBlock());
        colours = new CrenelationColours(
                tag.contains("Body") ? tag.getInt("Body") : d.body(),
                tag.contains("Line") ? tag.getInt("Line") : d.line(),
                tag.contains("Circle") ? tag.getInt("Circle") : d.circle(),
                tag.contains("Arrow") ? tag.getInt("Arrow") : d.arrow());
        if (level != null && level.isClientSide()) {
            Minecraft.getInstance().levelRenderer.setBlocksDirty(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

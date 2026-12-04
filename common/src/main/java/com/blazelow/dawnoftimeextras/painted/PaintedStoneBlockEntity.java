package com.blazelow.dawnoftimeextras.painted;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

public class PaintedStoneBlockEntity extends BlockEntity {
    public static final int FORMAT_VERSION = 1;

    private static BlockEntityType<PaintedStoneBlockEntity> type;
    private static BiFunction<BlockPos, BlockState, PaintedStoneBlockEntity> factory = PaintedStoneBlockEntity::new;

    private final Map<Direction, ResourceLocation> decorations = new EnumMap<>(Direction.class);

    protected PaintedStoneBlockEntity(BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void setFactory(BiFunction<BlockPos, BlockState, PaintedStoneBlockEntity> replacement) {
        factory = replacement;
    }

    public static PaintedStoneBlockEntity create(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    protected void requestRenderData() {
    }

    public static BlockEntityType<PaintedStoneBlockEntity> register(Block... blocks) {
        type = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(DecorationCatalog.MOD_ID, "pre_columbian_painted_stone"),
                BlockEntityType.Builder.of(PaintedStoneBlockEntity::create, blocks).build(null));
        return type;
    }

    public Map<Direction, ResourceLocation> decorations() {
        return Collections.unmodifiableMap(decorations);
    }

    public Optional<ResourceLocation> get(Direction face) {
        return Optional.ofNullable(decorations.get(face));
    }

    public void apply(Direction face, ResourceLocation template) {
        ResourceLocation previous = decorations.put(face, template);
        if (!template.equals(previous)) {
            changed();
        }
    }

    public Optional<ResourceLocation> take(Direction face) {
        ResourceLocation removed = decorations.remove(face);
        if (removed != null) {
            changed();
        }
        return Optional.ofNullable(removed);
    }

    private void changed() {
        setChanged();
        requestRenderData();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FormatVersion", FORMAT_VERSION);
        CompoundTag faces = new CompoundTag();
        for (Map.Entry<Direction, ResourceLocation> entry : decorations.entrySet()) {
            faces.putString(entry.getKey().getSerializedName(), entry.getValue().toString());
        }
        tag.put("Faces", faces);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        decorations.clear();
        CompoundTag faces = tag.getCompound("Faces");
        for (Direction face : Direction.values()) {
            String key = face.getSerializedName();
            if (faces.contains(key, Tag.TAG_STRING)) {
                ResourceLocation template = ResourceLocation.tryParse(faces.getString(key));
                if (template != null) {
                    decorations.put(face, template);
                }
            }
        }
        requestRenderData();
        refreshRender();
    }

    private void refreshRender() {
        if (level != null && level.isClientSide()) {
            Minecraft.getInstance().levelRenderer.setBlocksDirty(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

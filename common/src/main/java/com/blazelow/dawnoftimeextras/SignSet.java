package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class SignSet {

    public static final List<SignSet> ALL = new ArrayList<>();

    private static final ResourceLocation RED_PAINTED = ResourceLocation.fromNamespaceAndPath("dawnoftimebuilder", "red_painted_timber_frame");

    private static final Map<String, SignSet> BY_WOOD = new HashMap<>();

    private final String wood;
    private final boolean primary;
    private Item signItem;
    private Item hangingSignItem;

    public final Block sign;
    public final Block wallSign;
    public final Block hangingSign;
    public final Block wallHangingSign;

    public final BlockEntityType<SetSignBlockEntity> signEntity;
    public final BlockEntityType<SetHangingSignBlockEntity> hangingSignEntity;

    public SignSet(String name, BlockSetType setType, MapColor colour) {
        this(name, setType, colour, null, true);
    }

    public SignSet(String name, BlockSetType setType, MapColor colour, String wood, boolean primary) {
        this.wood = wood;
        this.primary = primary;
        WoodType woodType = WoodType.register(
                new WoodType(DawnOfTimeExtras.MOD_ID + ":" + name, setType));

        this.sign = new StandingSignBlock(woodType, properties(colour)) {
            @Override
            protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                      Player player, InteractionHand hand, BlockHitResult hit) {
                ItemInteractionResult swapped = swap(SignSet.this, 0, stack, state, level, pos, player);
                return swapped != null ? swapped : super.useItemOn(stack, state, level, pos, player, hand, hit);
            }

            @Override
            public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
                return pick(SignSet.this, 0);
            }

            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new SetSignBlockEntity(signEntity, pos, state);
            }
        };
        this.wallSign = new WallSignBlock(woodType, properties(colour).dropsLike(this.sign)) {
            @Override
            protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                      Player player, InteractionHand hand, BlockHitResult hit) {
                ItemInteractionResult swapped = swap(SignSet.this, 1, stack, state, level, pos, player);
                return swapped != null ? swapped : super.useItemOn(stack, state, level, pos, player, hand, hit);
            }

            @Override
            public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
                return pick(SignSet.this, 1);
            }

            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new SetSignBlockEntity(signEntity, pos, state);
            }
        };
        this.hangingSign = new CeilingHangingSignBlock(woodType, properties(colour)) {
            @Override
            protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                      Player player, InteractionHand hand, BlockHitResult hit) {
                ItemInteractionResult swapped = swap(SignSet.this, 2, stack, state, level, pos, player);
                return swapped != null ? swapped : super.useItemOn(stack, state, level, pos, player, hand, hit);
            }

            @Override
            public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
                return pick(SignSet.this, 2);
            }

            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new SetHangingSignBlockEntity(hangingSignEntity, pos, state);
            }
        };
        this.wallHangingSign = new WallHangingSignBlock(woodType, properties(colour).dropsLike(this.hangingSign)) {
            @Override
            protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                      Player player, InteractionHand hand, BlockHitResult hit) {
                ItemInteractionResult swapped = swap(SignSet.this, 3, stack, state, level, pos, player);
                return swapped != null ? swapped : super.useItemOn(stack, state, level, pos, player, hand, hit);
            }

            @Override
            public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
                return pick(SignSet.this, 3);
            }

            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new SetHangingSignBlockEntity(hangingSignEntity, pos, state);
            }
        };

        BlockEntityType<SetSignBlockEntity>[] signHolder = new BlockEntityType[1];
        signHolder[0] = BlockEntityType.Builder
                .of((pos, state) -> new SetSignBlockEntity(signHolder[0], pos, state), sign, wallSign)
                .build(null);
        this.signEntity = signHolder[0];

        BlockEntityType<SetHangingSignBlockEntity>[] hangingHolder = new BlockEntityType[1];
        hangingHolder[0] = BlockEntityType.Builder
                .of((pos, state) -> new SetHangingSignBlockEntity(hangingHolder[0], pos, state),
                        hangingSign, wallHangingSign)
                .build(null);
        this.hangingSignEntity = hangingHolder[0];

        register(name + "_sign", sign);
        register(name + "_wall_sign", wallSign);
        register(name + "_hanging_sign", hangingSign);
        register(name + "_wall_hanging_sign", wallHangingSign);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name + "_sign"), signEntity);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name + "_hanging_sign"), hangingSignEntity);

        if (primary) {
            signItem = Registry.register(BuiltInRegistries.ITEM, id(name + "_sign"),
                    new SignItem(new Item.Properties().stacksTo(16), sign, wallSign));
            hangingSignItem = Registry.register(BuiltInRegistries.ITEM, id(name + "_hanging_sign"),
                    new HangingSignItem(hangingSign, wallHangingSign, new Item.Properties().stacksTo(16)));
        }
        if (wood != null) {
            BY_WOOD.put(wood, this);
        }

        ALL.add(this);
    }

    public boolean isPrimary() {
        return primary;
    }

    private Block block(int kind) {
        return switch (kind) {
            case 0 -> sign;
            case 1 -> wallSign;
            case 2 -> hangingSign;
            default -> wallHangingSign;
        };
    }

    private static ItemStack pick(SignSet from, int kind) {
        SignSet owner = from.primary || from.wood == null ? from : BY_WOOD.get("charred_spruce");
        return new ItemStack(kind < 2 ? owner.signItem : owner.hangingSignItem);
    }

    private static ItemInteractionResult swap(SignSet from, int kind, ItemStack stack, BlockState state, Level level,
                                              BlockPos pos, Player player) {
        if (from.wood == null || stack.isEmpty()) {
            return null;
        }
        String key;
        if (BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(RED_PAINTED)) {
            key = "red_painted";
        } else {
            CouchWood wood = CouchWood.of(stack);
            if (wood == null) {
                return null;
            }
            key = wood.getSerializedName();
        }
        SignSet to = BY_WOOD.get(key);
        if (to == null || to == from) {
            return null;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        BlockState next = to.block(kind).defaultBlockState();
        for (Property property : state.getProperties()) {
            if (next.hasProperty(property)) {
                next = next.setValue(property, state.getValue(property));
            }
        }
        BlockEntity old = level.getBlockEntity(pos);
        CompoundTag data = old == null ? null : old.saveWithoutMetadata(level.registryAccess());
        level.setBlock(pos, next, 3);
        BlockEntity fresh = level.getBlockEntity(pos);
        if (data != null && fresh != null) {
            fresh.loadWithComponents(data, level.registryAccess());
            fresh.setChanged();
            level.sendBlockUpdated(pos, next, next, 3);
        }
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of()
                .mapColor(colour)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASS)
                .noCollission()
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    private static void register(String name, Block block) {
        Registry.register(BuiltInRegistries.BLOCK, id(name), block);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, name);
    }

    public static class SetSignBlockEntity extends SignBlockEntity {
        public SetSignBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }
    }

    public static class SetHangingSignBlockEntity extends SignBlockEntity {
        public SetHangingSignBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        public int getTextLineHeight() {
            return 9;
        }

        @Override
        public int getMaxTextLineWidth() {
            return 60;
        }

        @Override
        public SoundEvent getSignInteractionFailedSoundEvent() {
            return SoundEvents.WAXED_HANGING_SIGN_INTERACT_FAIL;
        }
    }
}

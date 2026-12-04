package com.blazelow.dawnoftimeextras;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;

public abstract class WaterTrickleBase extends Block {
    public static final EnumProperty<WaterEnd> END = EnumProperty.create("water_end", WaterEnd.class);
    public static final BooleanProperty UNSTABLE = BlockStateProperties.UNSTABLE;

    protected WaterTrickleBase(BlockBehaviour.Properties properties) {
        super(properties.pushReaction(PushReaction.DESTROY).lightLevel(state -> 1));
    }

    public abstract boolean[] output(BlockState state);

    protected abstract BlockState inherit(BlockState current, BlockState above);

    protected abstract BlockState flowing(boolean[] trickles);

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(UNSTABLE)) {
            level.scheduleTick(pos, this, 5);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction == Direction.UP && neighbourState.getBlock() instanceof WaterTrickleBase) {
            if (!level.isClientSide()) {
                level.scheduleTick(pos, this, 5);
            }
            return state.setValue(UNSTABLE, true);
        }
        if (direction == Direction.DOWN) {
            if (!level.isClientSide()) {
                level.scheduleTick(pos, this, 5);
            }
            return state.setValue(END, endOf(level, neighbourPos, neighbourState)).setValue(UNSTABLE, true);
        }
        return state;
    }

    protected static WaterEnd endOf(BlockGetter level, BlockPos bottomPos, BlockState bottomState) {
        if (bottomState.getBlock() instanceof WaterTrickleBase) {
            return WaterEnd.STRAIGHT;
        }
        return level.getFluidState(bottomPos).isEmpty() ? WaterEnd.FADE : WaterEnd.SPLASH;
    }

    protected BlockState updateTrickle(Level level, BlockState current, BlockPos bottomPos, BlockState bottomState, BlockState aboveState) {
        current = current.setValue(END, endOf(level, bottomPos, bottomState));
        if (aboveState.getBlock() instanceof WaterTrickleBase) {
            return inherit(current, aboveState);
        }
        return inherit(current, this.defaultBlockState());
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        state = state.setValue(UNSTABLE, false);
        BlockPos bottomPos = pos.below();
        BlockState bottomState = level.getBlockState(bottomPos);
        BlockState aboveState = level.getBlockState(pos.above());
        if (bottomState.getBlock() instanceof WaterTrickleBase below) {
            BlockState updated = below.inherit(bottomState, state);
            if (updated.getValue(UNSTABLE)) {
                level.setBlock(bottomPos, bottomState.setValue(UNSTABLE, true), 10);
            }
        } else if (bottomState.canBeReplaced() && level.getFluidState(bottomPos).getType().equals(Fluids.EMPTY)) {
            bottomState = createFlowing(bottomState, output(state), level, bottomPos);
        } else if (bottomState.getBlock() instanceof LiquidBlockContainer container
                && container.canPlaceLiquid(null, level, bottomPos, bottomState, Fluids.WATER)) {
            container.placeLiquid(level, bottomPos, bottomState, Fluids.WATER.getSource(false));
        }
        level.setBlock(pos, updateTrickle(level, state, bottomPos, bottomState, aboveState), 10);
    }

    protected BlockState createFlowing(BlockState current, boolean[] trickles, Level level, BlockPos pos) {
        int count = 0;
        for (boolean trickle : trickles) {
            if (trickle) {
                count++;
            }
        }
        if (count > 0) {
            BlockState state = flowing(trickles);
            level.setBlock(pos, state, 10);
            return state;
        }
        return current;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        boolean[] trickles = output(state);
        WaterRicochet.spawn(level, pos, trickles, random);
        if (state.getValue(END) == WaterEnd.SPLASH) {
            spawn(level, pos, trickles[0], random, 0.5, 0.4, 4);
            spawn(level, pos, trickles[1], random, 0.6, 0.5, 4);
            spawn(level, pos, trickles[2], random, 0.5, 0.6, 4);
            spawn(level, pos, trickles[3], random, 0.5, 0.6, 4);
            spawn(level, pos, trickles[4], random, 0.5, 0.5, 4);
        } else {
            BlockState below = level.getBlockState(pos.below());
            if (below.getBlock() instanceof PoolBlock pool && below.getValue(PoolBlock.LEVEL) > pool.faucetLevel()) {
                spawn(level, pos, trickles[0], random, 0.5, 0.4, 1);
                spawn(level, pos, trickles[1], random, 0.6, 0.5, 1);
                spawn(level, pos, trickles[2], random, 0.5, 0.6, 1);
                spawn(level, pos, trickles[3], random, 0.5, 0.6, 1);
                spawn(level, pos, trickles[4], random, 0.5, 0.5, 1);
            }
        }
    }

    private static void spawn(Level level, BlockPos pos, boolean on, RandomSource random, double xOffset, double zOffset, int count) {
        if (!on) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double spread = 0.75;
            level.addParticle(ParticleTypes.BUBBLE_POP, true,
                    pos.getX() + xOffset + (random.nextDouble() * spread - spread / 2.0), pos.getY() + 0.1,
                    pos.getZ() + zOffset + (random.nextDouble() * spread - spread / 2.0), 0.0125, 0.075, 0.0125);
            spread = 0.6;
            level.addParticle(ParticleTypes.CLOUD, true,
                    pos.getX() + xOffset + (random.nextDouble() * spread - spread / 2.0), pos.getY(),
                    pos.getZ() + zOffset + (random.nextDouble() * spread - spread / 2.0), 5.0E-4, 0.01, 5.0E-4);
        }
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }
}

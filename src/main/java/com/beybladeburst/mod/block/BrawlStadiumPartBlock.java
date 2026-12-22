package com.beybladeburst.mod.block;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lightweight structural block forming the 11x11 octagonal footprint of the WBBA 6-Player Brawl Stadium.
 * Holds no BlockEntity; stores (ox, oz) offset back to the center BeystadiumBlock.
 */
public class BrawlStadiumPartBlock extends Block {
    public static final int HALF_SPAN = 5;
    public static final IntegerProperty OFFSET_X = IntegerProperty.create("ox", 0, HALF_SPAN * 2);
    public static final IntegerProperty OFFSET_Z = IntegerProperty.create("oz", 0, HALF_SPAN * 2);

    private static final VoxelShape INNER_DISH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 3.2, 16.0);
    private static final VoxelShape MID_SLOPE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);
    private static final VoxelShape OUTER_RIM_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.5, 16.0);

    public BrawlStadiumPartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(OFFSET_X, HALF_SPAN)
                .setValue(OFFSET_Z, HALF_SPAN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OFFSET_X, OFFSET_Z);
    }

    public static BlockPos getCenterPos(BlockPos partPos, BlockState state) {
        int dx = state.getValue(OFFSET_X) - HALF_SPAN;
        int dz = state.getValue(OFFSET_Z) - HALF_SPAN;
        return partPos.offset(-dx, 0, -dz);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int dx = state.getValue(OFFSET_X) - HALF_SPAN;
        int dz = state.getValue(OFFSET_Z) - HALF_SPAN;
        double dist = Math.hypot(dx, dz);
        if (dist <= 2.35) {
            return INNER_DISH_SHAPE;
        }
        if (dist <= 3.95) {
            return MID_SLOPE_SHAPE;
        }
        return OUTER_RIM_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityCtx && entityCtx.getEntity() instanceof BeybladeEntity) {
            return Shapes.empty();
        }
        return getShape(state, level, pos, context);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos centerPos = getCenterPos(pos, state);
        BlockState centerState = level.getBlockState(centerPos);
        if (centerState.getBlock() instanceof BeystadiumBlock stadium) {
            return stadium.handleStadiumInteraction(centerState, level, centerPos, player);
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos centerPos = getCenterPos(pos, state);
            if (level.getBlockState(centerPos).getBlock() instanceof BeystadiumBlock) {
                level.destroyBlock(centerPos, !player.isCreative());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos centerPos = getCenterPos(pos, state);
            if (level.getBlockState(centerPos).getBlock() instanceof BeystadiumBlock) {
                level.destroyBlock(centerPos, true);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return ModItems.WBBA_BRAWL_STADIUM.get().getDefaultInstance();
    }
}

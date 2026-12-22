package com.beybladeburst.mod.block;

import com.beybladeburst.mod.menu.BeybladeWorkbenchMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * 1x2 Beyblade Workbench multiblock (LEFT and RIGHT halves) for crafting
 * Beyblade Heads (Energy Layers), Bodies (Forge Discs), Drivers (Performance Tips),
 * and assembling complete playable 3D Beyblades.
 */
public class BeybladeWorkbenchBlock extends Block {
    public enum WorkbenchPart implements StringRepresentable {
        LEFT("left"),
        RIGHT("right");

        private final String serialized;

        WorkbenchPart(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<WorkbenchPart> PART = EnumProperty.create("part", WorkbenchPart.class);

    private static final VoxelShape BENCH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

    public BeybladeWorkbenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, WorkbenchPart.LEFT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BENCH_SHAPE;
    }

    private static BlockPos getOtherHalfPos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction offset = state.getValue(PART) == WorkbenchPart.LEFT
                ? facing.getClockWise()
                : facing.getCounterClockWise();
        return pos.relative(offset);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos pos = context.getClickedPos();
        BlockPos rightPos = pos.relative(facing.getClockWise());
        Level level = context.getLevel();
        if (!level.getBlockState(rightPos).canBeReplaced(context)) {
            Player player = context.getPlayer();
            if (player != null && !level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("Need a clear 1x2 space to place the Beyblade Workbench!").withStyle(ChatFormatting.RED),
                        true
                );
            }
            return null;
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(PART, WorkbenchPart.LEFT);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && state.getValue(PART) == WorkbenchPart.LEFT) {
            BlockPos rightPos = getOtherHalfPos(pos, state);
            level.setBlock(rightPos, state.setValue(PART, WorkbenchPart.RIGHT), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos otherPos = getOtherHalfPos(pos, state);
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(PART) != state.getValue(PART)) {
                // Remove the other half cleanly without dropping a second item
                level.removeBlock(otherPos, false);
                if (state.getValue(PART) == WorkbenchPart.RIGHT && !player.isCreative()) {
                    popResource(level, pos, this.asItem().getDefaultInstance());
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos otherPos = getOtherHalfPos(pos, state);
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(PART) != state.getValue(PART)) {
                level.removeBlock(otherPos, false);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockPos anchorPos = state.getValue(PART) == WorkbenchPart.LEFT ? pos : getOtherHalfPos(pos, state);
            serverPlayer.openMenu(
                    new SimpleMenuProvider(
                            (containerId, inv, p) -> new BeybladeWorkbenchMenu(containerId, inv, anchorPos),
                            Component.translatable("container.beybladeburst.workbench")
                    ),
                    buf -> buf.writeBlockPos(anchorPos)
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("1x2 Workshop Bench — Craft & Upgrade Head, Body & Driver parts!").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Assemble parts shapelessly in ANY Crafting Table!").withStyle(ChatFormatting.GRAY));
    }
}

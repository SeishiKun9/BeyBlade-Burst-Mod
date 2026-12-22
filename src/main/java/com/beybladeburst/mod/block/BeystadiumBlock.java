package com.beybladeburst.mod.block;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Giant anime-scale WBBA Tournament Beystadium (7x7 octagonal multiblock footprint, ~7.5 blocks across).
 * Modes:
 *   - NONE: newly placed; right-click first to choose TRAINING or PVP
 *   - TRAINING: stamina test mode; tracks exact spin time & stamina %, right-click stadium to stop early
 *   - PVP: competitive 1v1 match (1 Beyblade per Blader, max 2 active, Burst +2 / Ring-Out +1 / Survivor +1)
 */
public class BeystadiumBlock extends Block implements EntityBlock {
    public enum StadiumMode implements StringRepresentable {
        NONE("none"),
        TRAINING("training"),
        PVP("pvp");

        private final String serialized;

        StadiumMode(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }

        public StadiumMode nextMode() {
            return switch (this) {
                case NONE -> TRAINING;
                case TRAINING -> PVP;
                case PVP -> TRAINING;
            };
        }
    }

    public static final EnumProperty<StadiumMode> MODE = EnumProperty.create("mode", StadiumMode.class);

    public static final float VISUAL_SCALE = 2.55f;
    public static final double INNER_DISH_RADIUS = 2.68;
    public static final double POCKET_RINGOUT_RADIUS = 2.82;
    public static final double ARENA_SEARCH_RADIUS = 3.85;

    private static final VoxelShape CENTER_PIT_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.8, 16.0);

    public BeystadiumBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MODE, StadiumMode.NONE));
    }

    public static boolean isFootprintOffset(int dx, int dz) {
        int ax = Math.abs(dx);
        int az = Math.abs(dz);
        return ax <= BeystadiumPartBlock.HALF_SPAN
                && az <= BeystadiumPartBlock.HALF_SPAN
                && !(ax == BeystadiumPartBlock.HALF_SPAN && az == BeystadiumPartBlock.HALF_SPAN);
    }

    public static AABB getArenaBox(BlockPos centerPos) {
        return new AABB(
                centerPos.getX() - 3.6, centerPos.getY() - 0.5, centerPos.getZ() - 3.6,
                centerPos.getX() + 4.6, centerPos.getY() + 2.5, centerPos.getZ() + 4.6
        );
    }

    public static BlockPos findStadiumCenter(Level level, Vec3 pos) {
        BlockPos base = BlockPos.containing(pos);
        // Fast O(1) check if standing directly above/inside a center or part block
        for (int dy = -2; dy <= 1; dy++) {
            BlockPos probe = base.offset(0, dy, 0);
            BlockState st = level.getBlockState(probe);
            if (st.getBlock() instanceof BeystadiumBlock) {
                return probe;
            }
            if (st.getBlock() instanceof BeystadiumPartBlock) {
                BlockPos center = BeystadiumPartBlock.getCenterPos(probe, st);
                if (level.getBlockState(center).getBlock() instanceof BeystadiumBlock) {
                    return center;
                }
            }
        }
        // Radius fallback for Beyblades flying just above the outer rim
        for (int dy = -2; dy <= 1; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos p = base.offset(dx, dy, dz);
                    if (level.getBlockState(p).getBlock() instanceof BeystadiumBlock) {
                        double cx = p.getX() + 0.5;
                        double cz = p.getZ() + 0.5;
                        if (Math.hypot(pos.x - cx, pos.z - cz) <= ARENA_SEARCH_RADIUS) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BeystadiumBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CENTER_PIT_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        for (int dx = -BeystadiumPartBlock.HALF_SPAN; dx <= BeystadiumPartBlock.HALF_SPAN; dx++) {
            for (int dz = -BeystadiumPartBlock.HALF_SPAN; dz <= BeystadiumPartBlock.HALF_SPAN; dz++) {
                if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                    continue;
                }
                BlockPos target = origin.offset(dx, 0, dz);
                if (!level.getBlockState(target).canBeReplaced(context)) {
                    Player player = context.getPlayer();
                    if (player != null && !level.isClientSide) {
                        player.displayClientMessage(
                                Component.literal("Need a clear 7x7 area to place the WBBA Tournament Beystadium!")
                                        .withStyle(ChatFormatting.RED),
                                true
                        );
                    }
                    return null;
                }
            }
        }
        return this.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) {
            return;
        }
        BlockState partBase = ModBlocks.WBBA_BEYSTADIUM_PART.get().defaultBlockState();
        for (int dx = -BeystadiumPartBlock.HALF_SPAN; dx <= BeystadiumPartBlock.HALF_SPAN; dx++) {
            for (int dz = -BeystadiumPartBlock.HALF_SPAN; dz <= BeystadiumPartBlock.HALF_SPAN; dz++) {
                if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                    continue;
                }
                BlockPos target = pos.offset(dx, 0, dz);
                BlockState part = partBase
                        .setValue(BeystadiumPartBlock.OFFSET_X, dx + BeystadiumPartBlock.HALF_SPAN)
                        .setValue(BeystadiumPartBlock.OFFSET_Z, dz + BeystadiumPartBlock.HALF_SPAN);
                level.setBlock(target, part, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            for (int dx = -BeystadiumPartBlock.HALF_SPAN; dx <= BeystadiumPartBlock.HALF_SPAN; dx++) {
                for (int dz = -BeystadiumPartBlock.HALF_SPAN; dz <= BeystadiumPartBlock.HALF_SPAN; dz++) {
                    if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                        continue;
                    }
                    BlockPos target = pos.offset(dx, 0, dz);
                    if (level.getBlockState(target).getBlock() instanceof BeystadiumPartBlock) {
                        level.removeBlock(target, false);
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return handleStadiumInteraction(state, level, pos, player);
    }

    /**
     * Shared right-click handler called by both the center block and all 44 outer 7x7 part blocks.
     */
    public InteractionResult handleStadiumInteraction(BlockState state, Level level, BlockPos centerPos, Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        if (main.getItem() instanceof LauncherItem && off.getItem() instanceof BeybladeItem) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            StadiumMode current = state.getValue(MODE);

            if (current == StadiumMode.TRAINING) {
                List<BeybladeEntity> active = level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        getArenaBox(centerPos),
                        b -> b.isAlive() && b.getSpinState() != BeybladeEntity.STATE_BURST && b.getSpinState() != BeybladeEntity.STATE_STOP
                );
                if (!active.isEmpty()) {
                    for (BeybladeEntity bey : active) {
                        bey.stopFromTrainingStadium(player);
                    }
                    level.playSound(null, centerPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, 0.8f);
                    return InteractionResult.CONSUME;
                }
            }

            // Don't accidentally toggle TRAINING/PVP mode when the player clicks the stadium holding a loaded Launcher!
            if (current != StadiumMode.NONE
                    && main.getItem() instanceof LauncherItem
                    && LauncherItem.getLoadedBeybladeId(main) != null) {
                player.displayClientMessage(
                        Component.literal("Hold Shift + Right-Click and release on LET IT RIP! to launch! (Use empty hand to switch Stadium mode)")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
                return InteractionResult.CONSUME;
            }

            StadiumMode next = current.nextMode();
            level.setBlock(centerPos, state.setValue(MODE, next), Block.UPDATE_ALL);
            level.playSound(null, centerPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.65f, next == StadiumMode.PVP ? 1.35f : 1.0f);

            Component msg = next == StadiumMode.PVP
                    ? Component.literal("Stadium Mode set to PVP (1v1 Match — Burst +2 / Ring-Out +1 / Survivor +1)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                    : Component.literal("Stadium Mode set to TRAINING (Stamina Test — Right-Click stadium to stop)").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            player.displayClientMessage(msg, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium_modes").withStyle(ChatFormatting.GRAY));
    }

    public static double getBowlFloorY(double distFromCenter) {
        double norm = Math.min(1.05, Math.max(0.0, distFromCenter / INNER_DISH_RADIUS));
        return 0.185 + 0.29 * (norm * norm);
    }

    public static boolean isInRingOutPocket(double dx, double dz) {
        double deg = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
        return Math.abs(angleDiff(deg, 45.0)) < 22.0
                || Math.abs(angleDiff(deg, 180.0)) < 22.0
                || Math.abs(angleDiff(deg, 315.0)) < 22.0;
    }

    private static double angleDiff(double a, double b) {
        return ((a - b + 540.0) % 360.0) - 180.0;
    }
}

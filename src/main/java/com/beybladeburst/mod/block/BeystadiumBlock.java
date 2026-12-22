package com.beybladeburst.mod.block;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.LauncherItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Show-accurate Anime WBBA Tournament Beystadium (3x3 block arena centered on this block).
 * Modes:
 *   - NONE: newly placed; right-click first to choose TRAINING or PVP
 *   - TRAINING: stamina test mode; tracks exact spin time & stamina %, right-click stadium to stop early
 *   - PVP: competitive 1v1 match (1 Beyblade per Blader, max 2 active, Burst +2 / Ring-Out +1 / Survivor +1)
 */
public class BeystadiumBlock extends Block {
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

    private static final VoxelShape CENTER_PIT_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.35, 16.0);

    public static final double INNER_DISH_RADIUS = 1.08;
    public static final double POCKET_RINGOUT_RADIUS = 1.18;
    public static final double ARENA_SEARCH_RADIUS = 1.65;

    public BeystadiumBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MODE, StadiumMode.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CENTER_PIT_SHAPE;
    }

    /**
     * Right-click the stadium:
     *   - If holding Launcher (Main) + Beyblade (Offhand): PASS so the Beyblade loads onto the Launcher.
     *   - If in TRAINING mode with active spinning Beyblade(s): STOP them and report their stamina test duration!
     *   - Otherwise: choose / toggle stadium mode (NONE -> TRAINING -> PVP -> TRAINING).
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        // Don't intercept when player is loading a Beyblade onto a Launcher in their hands
        if (main.getItem() instanceof LauncherItem && off.getItem() instanceof BeybladeItem) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            StadiumMode current = state.getValue(MODE);

            // In TRAINING mode, right-clicking the stadium while a Beyblade is spinning stops the stamina test!
            if (current == StadiumMode.TRAINING) {
                AABB arenaBox = new AABB(
                        pos.getX() - 1.5, pos.getY() - 0.5, pos.getZ() - 1.5,
                        pos.getX() + 2.5, pos.getY() + 2.0, pos.getZ() + 2.5
                );
                List<BeybladeEntity> active = level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        arenaBox,
                        b -> b.isAlive() && b.getSpinState() != BeybladeEntity.STATE_BURST && b.getSpinState() != BeybladeEntity.STATE_STOP
                );
                if (!active.isEmpty()) {
                    for (BeybladeEntity bey : active) {
                        bey.stopFromTrainingStadium(player);
                    }
                    level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, 0.8f);
                    return InteractionResult.CONSUME;
                }
            }

            StadiumMode next = current.nextMode();
            level.setBlock(pos, state.setValue(MODE, next), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.65f, next == StadiumMode.PVP ? 1.35f : 1.0f);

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
        double r = Math.min(1.15, Math.max(0.0, distFromCenter));
        return 0.08 + 0.145 * (r * r);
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

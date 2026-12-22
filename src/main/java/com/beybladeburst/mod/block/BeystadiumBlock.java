package com.beybladeburst.mod.block;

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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Show-accurate Anime WBBA Tournament Beystadium (3x3 block arena centered on this block).
 * Supports two server-authoritative arena modes:
 *   - TRAINING: solo practice, free launching, unlimited testing
 *   - PVP: competitive 1v1 match (1 Beyblade per blader, max 2 active, Burst +2 / Ring-Out +1 / Survivor +1)
 */
public class BeystadiumBlock extends Block {
    public enum StadiumMode implements StringRepresentable {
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

        public StadiumMode toggled() {
            return this == TRAINING ? PVP : TRAINING;
        }
    }

    public static final EnumProperty<StadiumMode> MODE = EnumProperty.create("mode", StadiumMode.class);

    private static final VoxelShape CENTER_PIT_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.35, 16.0);

    public static final double INNER_DISH_RADIUS = 1.08;
    public static final double POCKET_RINGOUT_RADIUS = 1.18;
    public static final double ARENA_SEARCH_RADIUS = 1.65;

    public BeystadiumBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MODE, StadiumMode.TRAINING));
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
     * Right-click with an empty hand (or sneak-right-click) to switch between TRAINING and PVP modes.
     * Avoids intercepting normal right-click launches when holding a Launcher + Beyblade.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean holdingLaunchGear = main.getItem() instanceof LauncherItem || main.getItem() instanceof BeybladeItem
                || off.getItem() instanceof LauncherItem || off.getItem() instanceof BeybladeItem;
        if (holdingLaunchGear && !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            StadiumMode next = state.getValue(MODE).toggled();
            level.setBlock(pos, state.setValue(MODE, next), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, next == StadiumMode.PVP ? 1.35f : 0.95f);

            Component msg = next == StadiumMode.PVP
                    ? Component.literal("Stadium Mode: PVP (1v1 Match — 1 Bey per Blader, Burst +2 / Ring-Out +1 / Survivor +1)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                    : Component.literal("Stadium Mode: TRAINING (Solo Practice & Free Launch)").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            player.displayClientMessage(msg, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium_modes").withStyle(ChatFormatting.GRAY));
    }

    /**
     * Concave bowl height curve matching the 3-tier sunken dark octagonal WBBA arena geometry.
     */
    public static double getBowlFloorY(double distFromCenter) {
        double r = Math.min(1.15, Math.max(0.0, distFromCenter));
        return 0.08 + 0.145 * (r * r);
    }

    /**
     * Checks whether a Beyblade offset (dx, dz) from the stadium center has entered one of the
     * 3 perimeter Ring-Out Pocket sectors: NE (45°), South (180°), or NW (315°).
     */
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

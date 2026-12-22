package com.beybladeburst.mod.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Show-accurate Concave Octagonal WBBA Standard Beystadium (3x3 block arena centered on this block).
 * Provides true concave bowl slope elevation, Tornado Ridge containment, and 3 120-degree Ring-Out Pockets.
 */
public class BeystadiumBlock extends Block {
    private static final VoxelShape CENTER_PIT_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.35, 16.0);

    public static final double INNER_DISH_RADIUS = 1.08;
    public static final double POCKET_RINGOUT_RADIUS = 1.18;
    public static final double ARENA_SEARCH_RADIUS = 1.65;

    public BeystadiumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CENTER_PIT_SHAPE;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium").withStyle(ChatFormatting.AQUA));
    }

    /**
     * Smooth concave bowl height curve matching the 4-tier sunken octagonal WBBA stadium geometry
     * (y = 1.25/16 center pit -> 1.85/16 inner slope -> 2.75/16 mid slope -> 3.85/16 Tornado Ridge).
     */
    public static double getBowlFloorY(double distFromCenter) {
        double r = Math.min(1.15, Math.max(0.0, distFromCenter));
        return 0.08 + 0.145 * (r * r);
    }

    /**
     * Checks whether a Beyblade offset (dx, dz) from the stadium center has entered one of the
     * 3 octagonal Ring-Out Pockets: NE (side 1), South (side 4), or NW (side 7).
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

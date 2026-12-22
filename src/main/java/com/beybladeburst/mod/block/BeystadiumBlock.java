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
 * Show-accurate WBBA Standard Beystadium (3x3 block visual arena centered on this block).
 * Provides concave bowl slope physics, Tornado Ridge containment, and 3 Ring-Out Pockets
 * consumed server-side by BeybladeEntity.
 */
public class BeystadiumBlock extends Block {
    private static final VoxelShape BOWL_FLOOR_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.75, 16.0);

    // Arena dimensions relative to stadium block center (cx = pos.getX() + 0.5, cz = pos.getZ() + 0.5)
    public static final double BOWL_FLOOR_Y = 0.175;
    public static final double INNER_DISH_RADIUS = 1.12;
    public static final double POCKET_RINGOUT_RADIUS = 1.26;
    public static final double ARENA_SEARCH_RADIUS = 1.65;

    public BeystadiumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BOWL_FLOOR_SHAPE;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.beybladeburst.stadium").withStyle(ChatFormatting.AQUA));
    }

    /**
     * Checks whether a Beyblade offset (dx, dz) from the stadium center has entered one of the
     * 3 iconic WBBA Standard Beystadium Corner Ring-Out Pockets (NW, NE, or South pocket).
     */
    public static boolean isInRingOutPocket(double dx, double dz) {
        boolean nwPocket = dx < -0.58 && dz < -0.58;
        boolean nePocket = dx > 0.58 && dz < -0.58;
        boolean southPocket = Math.abs(dx) < 0.42 && dz > 0.92;
        return nwPocket || nePocket || southPocket;
    }
}

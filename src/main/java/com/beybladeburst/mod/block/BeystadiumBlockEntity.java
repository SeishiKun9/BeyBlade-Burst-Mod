package com.beybladeburst.mod.block;

import com.beybladeburst.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Center BlockEntity for the giant 7x7 Anime WBBA Tournament Beystadium.
 * Exists only on the single center block so BeystadiumBlockEntityRenderer can render the
 * full ~7.5-block-wide arena without hitting Minecraft's 3x3 baked block JSON bounds.
 */
public class BeystadiumBlockEntity extends BlockEntity {
    public BeystadiumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WBBA_BEYSTADIUM.get(), pos, state);
    }
}

package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.block.BeyLauncherWorkbenchBlock;
import com.beybladeburst.mod.block.BeybladeWorkbenchBlock;
import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumPartBlock;
import com.beybladeburst.mod.block.BrawlStadiumPartBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BeybladeBurstMod.MOD_ID);

    public static final DeferredBlock<BeystadiumBlock> WBBA_BEYSTADIUM = BLOCKS.register(
            "wbba_beystadium",
            () -> new BeystadiumBlock(BlockBehaviour.Properties.of()
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 7)
                    .pushReaction(PushReaction.BLOCK)
                    .noOcclusion())
    );

    public static final DeferredBlock<BeystadiumPartBlock> WBBA_BEYSTADIUM_PART = BLOCKS.register(
            "wbba_beystadium_part",
            () -> new BeystadiumPartBlock(BlockBehaviour.Properties.of()
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 5)
                    .pushReaction(PushReaction.BLOCK)
                    .noLootTable()
                    .noOcclusion())
    );

    public static final DeferredBlock<BeystadiumBlock> WBBA_BRAWL_STADIUM = BLOCKS.register(
            "wbba_brawl_stadium",
            () -> new BeystadiumBlock(
                    BlockBehaviour.Properties.of()
                            .strength(2.0f, 8.0f)
                            .sound(SoundType.METAL)
                            .lightLevel(state -> 9)
                            .pushReaction(PushReaction.BLOCK)
                            .noOcclusion(),
                    BrawlStadiumPartBlock.HALF_SPAN,
                    BeystadiumBlock.BRAWL_VISUAL_SCALE,
                    BeystadiumBlock.BRAWL_INNER_DISH_RADIUS,
                    BeystadiumBlock.BRAWL_POCKET_RINGOUT_RADIUS,
                    BeystadiumBlock.BRAWL_SEARCH_RADIUS,
                    BeystadiumBlock.BRAWL_MAX_PLAYERS,
                    true
            )
    );

    public static final DeferredBlock<BrawlStadiumPartBlock> WBBA_BRAWL_STADIUM_PART = BLOCKS.register(
            "wbba_brawl_stadium_part",
            () -> new BrawlStadiumPartBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f, 8.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 6)
                    .pushReaction(PushReaction.BLOCK)
                    .noLootTable()
                    .noOcclusion())
    );

    public static final DeferredBlock<BeybladeWorkbenchBlock> BEYBLADE_WORKBENCH = BLOCKS.register(
            "beyblade_workbench",
            () -> new BeybladeWorkbenchBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 4)
                    .pushReaction(PushReaction.BLOCK)
                    .noOcclusion())
    );

    public static final DeferredBlock<BeyLauncherWorkbenchBlock> BEY_LAUNCHER_WORKBENCH = BLOCKS.register(
            "bey_launcher_workbench",
            () -> new BeyLauncherWorkbenchBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 4)
                    .noOcclusion())
    );

    private ModBlocks() {}
}

package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BeybladeBurstMod.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeystadiumBlockEntity>> WBBA_BEYSTADIUM =
            BLOCK_ENTITIES.register(
                    "wbba_beystadium",
                    () -> BlockEntityType.Builder.of(
                            BeystadiumBlockEntity::new,
                            ModBlocks.WBBA_BEYSTADIUM.get(),
                            ModBlocks.WBBA_BRAWL_STADIUM.get()
                    ).build(null)
            );

    private ModBlockEntities() {}
}

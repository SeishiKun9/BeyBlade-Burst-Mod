package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.entity.BladerNpcEntity;
import com.beybladeburst.mod.entity.RefereeNpcEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, BeybladeBurstMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<BeybladeEntity>> BEYBLADE =
            ENTITIES.register("beyblade", () -> EntityType.Builder.<BeybladeEntity>of(BeybladeEntity::new, MobCategory.MISC)
                    .sized(0.68f, 0.36f)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("beyblade"));

    public static final DeferredHolder<EntityType<?>, EntityType<BladerNpcEntity>> BLADER_NPC =
            ENTITIES.register("blader_npc", () -> EntityType.Builder.<BladerNpcEntity>of(BladerNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("blader_npc"));

    public static final DeferredHolder<EntityType<?>, EntityType<RefereeNpcEntity>> REFEREE_NPC =
            ENTITIES.register("referee_npc", () -> EntityType.Builder.<RefereeNpcEntity>of(RefereeNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("referee_npc"));

    private ModEntities() {}
}

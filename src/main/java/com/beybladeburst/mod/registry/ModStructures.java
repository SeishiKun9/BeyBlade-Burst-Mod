package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.worldgen.WbbaBattleArenaPiece;
import com.beybladeburst.mod.worldgen.WbbaBattleArenaStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, BeybladeBurstMod.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, BeybladeBurstMod.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<WbbaBattleArenaStructure>> WBBA_BATTLE_ARENA =
            STRUCTURE_TYPES.register("wbba_battle_arena", () -> () -> WbbaBattleArenaStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> WBBA_BATTLE_ARENA_PIECE =
            STRUCTURE_PIECE_TYPES.register("wbba_battle_arena_piece", () -> WbbaBattleArenaPiece::new);

    private ModStructures() {}
}

package com.beybladeburst.mod.worldgen;

import com.beybladeburst.mod.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Overworld WBBA Beyblade Battle Arena structure.
 * Places on flat open terrain via surface height sampling across the 47x47 footprint.
 */
public class WbbaBattleArenaStructure extends Structure {
    public static final MapCodec<WbbaBattleArenaStructure> CODEC = simpleCodec(WbbaBattleArenaStructure::new);

    public WbbaBattleArenaStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int blockX = context.chunkPos().getMinBlockX();
        int blockZ = context.chunkPos().getMinBlockZ();

        // Sample center and 4 corners of the 47x47 arena to pick a grounded surface height
        int centerX = blockX + WbbaBattleArenaPiece.WIDTH / 2;
        int centerZ = blockZ + WbbaBattleArenaPiece.DEPTH / 2;
        int yCenter = context.chunkGenerator().getFirstOccupiedHeight(
                centerX, centerZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int yNW = context.chunkGenerator().getFirstOccupiedHeight(
                blockX + 2, blockZ + 2, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int yNE = context.chunkGenerator().getFirstOccupiedHeight(
                blockX + WbbaBattleArenaPiece.WIDTH - 3, blockZ + 2, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int ySW = context.chunkGenerator().getFirstOccupiedHeight(
                blockX + 2, blockZ + WbbaBattleArenaPiece.DEPTH - 3, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int ySE = context.chunkGenerator().getFirstOccupiedHeight(
                blockX + WbbaBattleArenaPiece.WIDTH - 3, blockZ + WbbaBattleArenaPiece.DEPTH - 3, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int minY = Math.min(yCenter, Math.min(Math.min(yNW, yNE), Math.min(ySW, ySE)));
        int maxY = Math.max(yCenter, Math.max(Math.max(yNW, yNE), Math.max(ySW, ySE)));
        int minBuild = context.heightAccessor().getMinBuildHeight();

        // Reject only sheer cliffs (>18 block drop), void/uninitialized ground, or open ocean/river water
        if (minY <= minBuild + 1 || (maxY - minY) > 18) {
            return Optional.empty();
        }
        var centerCol = context.chunkGenerator().getBaseColumn(centerX, centerZ, context.heightAccessor(), context.randomState());
        if (!centerCol.getBlock(yCenter).getFluidState().isEmpty() || !centerCol.getBlock(yCenter - 1).getFluidState().isEmpty()) {
            return Optional.empty();
        }

        // Works in both normal Overworld terrain AND Superflat worlds (floor at local y=1 sits flush with ground!)
        int originY = ((minY + maxY) / 2) - 1;
        BlockPos stubPos = new BlockPos(blockX, originY, blockZ);
        return Optional.of(new GenerationStub(stubPos, builder ->
                builder.addPiece(new WbbaBattleArenaPiece(blockX, originY, blockZ))
        ));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.WBBA_BATTLE_ARENA.get();
    }
}

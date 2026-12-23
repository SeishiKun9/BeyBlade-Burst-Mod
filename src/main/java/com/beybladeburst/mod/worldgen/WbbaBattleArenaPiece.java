package com.beybladeburst.mod.worldgen;

import com.beybladeburst.mod.block.BeyLauncherWorkbenchBlock;
import com.beybladeburst.mod.block.BeybladeWorkbenchBlock;
import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumPartBlock;
import com.beybladeburst.mod.block.BrawlStadiumPartBlock;
import com.beybladeburst.mod.entity.BladerNpcEntity;
import com.beybladeburst.mod.entity.RefereeNpcEntity;
import com.beybladeburst.mod.registry.ModBlocks;
import com.beybladeburst.mod.registry.ModEntities;
import com.beybladeburst.mod.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.List;

/**
 * Programmatic 47x17x47 WBBA Beyblade Battle Arena structure piece containing:
 *   - 3 giant 11x11 6-Player Brawl Stadiums (North Championship Wing)
 *   - 5 standard 7x7 1v1 Tournament Stadiums (Mid & South Wings)
 *   - Central Workshop Bay with 1x2 Beyblade Workbench, Crafting Table, and Bey Launcher Workbench
 *   - 20 battling Blader NPCs stationed around all 8 stadiums (chunk-safe single spawn)
 */
public class WbbaBattleArenaPiece extends StructurePiece {
    public static final int WIDTH = 47;
    public static final int HEIGHT = 17;
    public static final int DEPTH = 47;

    private record StadiumSlot(int x, int z, boolean brawl) {}
    private record NpcStation(int sx, int sz, int standX, int standZ, String name, int variant, String beyId, int delay) {}
    private record RefereeStation(int sx, int sz, int standX, int standZ, boolean brawl) {}

    // 8 WBBA Referees (1 per Stadium — stationed cleanly in the clipped octagonal corners right beside each court!)
    private static final List<RefereeStation> REFEREE_STATIONS = List.of(
            new RefereeStation(9, 11, 4, 16, true),
            new RefereeStation(23, 11, 18, 16, true),
            new RefereeStation(37, 11, 32, 16, true),
            new RefereeStation(9, 24, 6, 27, false),
            new RefereeStation(23, 24, 20, 27, false),
            new RefereeStation(37, 24, 34, 27, false),
            new RefereeStation(10, 35, 13, 38, false),
            new RefereeStation(36, 35, 33, 38, false)
    );

    // 3x 1v6 Brawl Stadiums (11x11) + 5x 1v1 Stadiums (7x7) — zero overlap, generous 3-4 block walkways!
    private static final List<StadiumSlot> STADIUMS = List.of(
            // North Wing: 3x 6-Player Brawl Stadiums (halfSpan = 5 -> x=4..14, 18..28, 32..42; z=6..16)
            new StadiumSlot(9, 11, true),
            new StadiumSlot(23, 11, true),
            new StadiumSlot(37, 11, true),
            // Mid Wing: 3x 1v1 Standard Stadiums (halfSpan = 3 -> x=6..12, 20..26, 34..40; z=21..27)
            new StadiumSlot(9, 24, false),
            new StadiumSlot(23, 24, false),
            new StadiumSlot(37, 24, false),
            // South Wing flanking Central Workshop: 2x 1v1 Standard Stadiums (x=7..13, 33..39; z=32..38)
            new StadiumSlot(10, 35, false),
            new StadiumSlot(36, 35, false)
    );

    // 20 Battling Blader NPCs across all 8 stadiums (Attack / Defense / Stamina mix for live King-of-Center battles!)
    private static final List<NpcStation> NPC_STATIONS = List.of(
            // Brawl Court #1 (9, 11) — 4 NPCs (2 slots open for players!)
            new NpcStation(9, 11, 3, 11, "Blader Sora", 0, "victory_valkyrie_boost_variable", 20),
            new NpcStation(9, 11, 15, 11, "Blader Daiki", 1, "emperor_forneus_0_yard", 28),
            new NpcStation(9, 11, 9, 5, "Blader Ren", 2, "drain_fafnir_8_nothing", 36),
            new NpcStation(9, 11, 9, 17, "Blader Kaito", 3, "lost_longinus_nine_spiral", 44),

            // Brawl Court #2 Center Stage (23, 11) — 4 NPCs (2 slots open for players!)
            new NpcStation(23, 11, 17, 11, "Blader Haru", 0, "cho_z_valkyrie_zenith_evolution", 18),
            new NpcStation(23, 11, 29, 11, "Blader Akira", 1, "perfect_phoenix_0_atomic", 26),
            new NpcStation(23, 11, 23, 5, "Blader Yuto", 2, "archer_hercules_13_eternal", 34),
            new NpcStation(23, 11, 23, 17, "Blader Kenji", 3, "buster_xcalibur_1dash_sword", 42),

            // Brawl Court #3 (37, 11) — 4 NPCs (2 slots open for players!)
            new NpcStation(37, 11, 31, 11, "Blader Riku", 0, "strike_god_valkyrie_6vortex_ultimate_reboot", 22),
            new NpcStation(37, 11, 43, 11, "Blader Leo", 1, "kreis_satan_2glaive_loop", 30),
            new NpcStation(37, 11, 37, 5, "Blader Toma", 2, "geist_fafnir_8dash_absorb", 38),
            new NpcStation(37, 11, 37, 17, "Blader Shin", 3, "nightmare_longinus_destroy", 46),

            // 1v1 Court #1 (9, 24) — 2 NPCs actively battling!
            new NpcStation(9, 24, 5, 24, "Blader Kai", 0, "god_valkyrie_6vortex_reboot", 25),
            new NpcStation(9, 24, 13, 24, "Blader Jun", 1, "revive_phoenix_10_friction", 35),

            // 1v1 Court #2 (23, 24) — 2 NPCs actively battling (Defense vs Stamina King-of-Center showcase!)
            new NpcStation(23, 24, 19, 24, "Blader Taro", 1, "orb_egis_outer_quest", 24),
            new NpcStation(23, 24, 27, 24, "Blader Shun", 2, "air_knight_12expand_eternal", 32),

            // 1v1 Court #3 (37, 24) — 2 NPCs actively battling!
            new NpcStation(37, 24, 33, 24, "Blader Masa", 3, "bloody_longinus_13_jolt", 26),
            new NpcStation(37, 24, 41, 24, "Blader Nao", 2, "zillion_zeus_infinity_weight", 34),

            // 1v1 Courts #4 & #5 near South Entrance — 1 Challenger NPC each waiting for the Player!
            new NpcStation(10, 35, 6, 35, "Arena Ace Hiro", 0, "winning_valkyrie_12_volcanic", 40),
            new NpcStation(36, 35, 40, 35, "Arena Ace Zane", 1, "dead_phoenix_0_atomic", 40)
    );

    public WbbaBattleArenaPiece(int originX, int originY, int originZ) {
        super(
                ModStructures.WBBA_BATTLE_ARENA_PIECE.get(),
                0,
                new BoundingBox(originX, originY, originZ, originX + WIDTH - 1, originY + HEIGHT - 1, originZ + DEPTH - 1)
        );
        this.setOrientation(Direction.SOUTH);
    }

    public WbbaBattleArenaPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.WBBA_BATTLE_ARENA_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        // BoundingBox & orientation are saved automatically by StructurePiece
    }

    private void setWorldBlock(ServerLevelAccessor level, BoundingBox chunkBox, int lx, int ly, int lz, BlockState state) {
        BlockPos pos = new BlockPos(this.boundingBox.minX() + lx, this.boundingBox.minY() + ly, this.boundingBox.minZ() + lz);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void fillColumnDownWorld(ServerLevelAccessor level, BoundingBox chunkBox, int lx, int lz, BlockState state) {
        int wx = this.boundingBox.minX() + lx;
        int wz = this.boundingBox.minZ() + lz;
        int startY = this.boundingBox.minY() - 1;
        if (!chunkBox.isInside(wx, this.boundingBox.minY(), wz)) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(wx, startY, wz);
        int minBuild = level.getMinBuildHeight() + 1;
        for (int depth = 0; depth < 24 && cursor.getY() >= minBuild; depth++) {
            BlockState existing = level.getBlockState(cursor);
            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(cursor, state, Block.UPDATE_CLIENTS);
            cursor.move(Direction.DOWN);
        }
    }

    /**
     * Builds the entire 47x17x47 WBBA Battle Arena instantly at (originX, originY, originZ) for the Creative Builder item.
     */
    public static void buildInstantAt(ServerLevelAccessor level, int originX, int originY, int originZ) {
        WbbaBattleArenaPiece piece = new WbbaBattleArenaPiece(originX, originY, originZ);
        piece.buildIntoLevel(level, piece.getBoundingBox());
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos pivot
    ) {
        buildIntoLevel(level, chunkBox);
    }

    private void buildIntoLevel(ServerLevelAccessor level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deep = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState deepBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState pillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
        BlockState blue = Blocks.BLUE_CONCRETE.defaultBlockState();
        BlockState red = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState glass = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState andesite = Blocks.POLISHED_ANDESITE.defaultBlockState();

        // 1. Foundation, Floor & Interior Air Volume
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean border = x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1;
                setWorldBlock(level, chunkBox, x, 0, z, deepBricks);

                // Downward foundation support under outer walls and interior structural grid so arena never floats
                if (border || (x % 4 == 0 && z % 4 == 0)) {
                    fillColumnDownWorld(level, chunkBox, x, z, deepBricks);
                }

                // Styled Arena Floor at y = 1
                BlockState floor;
                if (border) {
                    floor = deep;
                } else if (z == 18 || z == 19 || x == 23) {
                    floor = (x % 4 == 0 || z % 4 == 0) ? lantern : quartz;
                } else if (x >= 18 && x <= 28 && z >= 32 && z <= 39) {
                    // Workshop Bay floor accent
                    floor = ((x == 18 || x == 28) && (z == 32 || z == 39)) ? lantern : andesite;
                } else if (z <= 17) {
                    // North Brawl Wing subtle crimson-slate court flooring
                    floor = ((x + z) % 8 == 0) ? lantern : ((x == 16 || x == 30) ? red : deep);
                } else {
                    // South 1v1 Wing subtle blue-slate court flooring
                    floor = ((x + z) % 8 == 0) ? lantern : ((x == 16 || x == 30) ? blue : deep);
                }
                setWorldBlock(level, chunkBox, x, 1, z, floor);

                // Clear full interior air (y = 2..13)
                for (int y = 2; y <= 13; y++) {
                    if (!border) {
                        setWorldBlock(level, chunkBox, x, y, z, air);
                    }
                }
            }
        }

        // 2. Perimeter Coliseum Walls (y = 2..13) with Panoramic Glass & Grand South Entrance Gate
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean onXEdge = x == 0 || x == WIDTH - 1;
                boolean onZEdge = z == 0 || z == DEPTH - 1;
                if (!onXEdge && !onZEdge) {
                    continue;
                }
                boolean southGate = (z == DEPTH - 1) && (x >= 20 && x <= 26);
                boolean pillarCol = (onXEdge && z % 6 == 0) || (onZEdge && x % 6 == 0) || (onXEdge && onZEdge);

                for (int y = 2; y <= 13; y++) {
                    if (southGate && y <= 7) {
                        setWorldBlock(level, chunkBox, x, y, z, air);
                        continue;
                    }
                    if (southGate && y == 8) {
                        setWorldBlock(level, chunkBox, x, y, z, gold);
                        continue;
                    }
                    BlockState wall;
                    if (pillarCol) {
                        wall = (y == 12) ? lantern : pillar;
                    } else if (y <= 3) {
                        wall = deep;
                    } else if (y == 4) {
                        wall = (z == 0) ? red : blue;
                    } else if (y >= 5 && y <= 10) {
                        // North stage has a solid WBBA championship emblem backdrop behind the 3 Brawl arenas
                        if (z == 0 && x >= 17 && x <= 29) {
                            wall = (y == 7 || y == 8) ? gold : ((x % 2 == 0) ? red : blue);
                        } else {
                            wall = glass;
                        }
                    } else if (y == 11) {
                        wall = quartz;
                    } else if (y == 12) {
                        wall = (x % 3 == 0 || z % 3 == 0) ? lantern : deep;
                    } else {
                        wall = deepBricks;
                    }
                    setWorldBlock(level, chunkBox, x, y, z, wall);
                }
            }
        }

        // 3. Stepped Coliseum Roof, Skylight & Hanging Floodlight Trusses (y = 14..16)
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean rim1 = x <= 2 || x >= WIDTH - 3 || z <= 2 || z >= DEPTH - 3;
                boolean rim2 = x <= 6 || x >= WIDTH - 7 || z <= 6 || z >= DEPTH - 7;
                boolean truss = (x == 16 || x == 30 || z == 18 || z == 30);

                if (rim1) {
                    setWorldBlock(level, chunkBox, x, 14, z, deepBricks);
                    setWorldBlock(level, chunkBox, x, 15, z, (x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1) ? quartz : air);
                    setWorldBlock(level, chunkBox, x, 16, z, air);
                } else if (rim2 || truss) {
                    setWorldBlock(level, chunkBox, x, 14, z, air);
                    setWorldBlock(level, chunkBox, x, 15, z, truss && (x + z) % 4 == 0 ? lantern : quartz);
                    setWorldBlock(level, chunkBox, x, 16, z, deep);
                } else {
                    setWorldBlock(level, chunkBox, x, 14, z, air);
                    setWorldBlock(level, chunkBox, x, 15, z, air);
                    setWorldBlock(level, chunkBox, x, 16, z, glass);
                }
            }
        }

        // 4. Place All 8 Multiblock Stadiums (3x 1v6 Brawl + 5x 1v1 Standard) in PVP Mode!
        for (StadiumSlot slot : STADIUMS) {
            placeMultiblockStadium(level, chunkBox, slot.x(), 2, slot.z(), slot.brawl());
        }

        // 5. Central Workshop Bay: 1x2 Beyblade Workbench + Crafting Table + Bey Launcher Workbench!
        BlockState wbLeft = ModBlocks.BEYBLADE_WORKBENCH.get().defaultBlockState()
                .setValue(BeybladeWorkbenchBlock.FACING, Direction.NORTH)
                .setValue(BeybladeWorkbenchBlock.PART, BeybladeWorkbenchBlock.WorkbenchPart.LEFT);
        BlockState wbRight = ModBlocks.BEYBLADE_WORKBENCH.get().defaultBlockState()
                .setValue(BeybladeWorkbenchBlock.FACING, Direction.NORTH)
                .setValue(BeybladeWorkbenchBlock.PART, BeybladeWorkbenchBlock.WorkbenchPart.RIGHT);
        BlockState launcherBench = ModBlocks.BEY_LAUNCHER_WORKBENCH.get().defaultBlockState()
                .setValue(BeyLauncherWorkbenchBlock.FACING, Direction.NORTH);

        setWorldBlock(level, chunkBox, 20, 2, 35, wbLeft);
        setWorldBlock(level, chunkBox, 21, 2, 35, wbRight);
        setWorldBlock(level, chunkBox, 23, 2, 35, Blocks.CRAFTING_TABLE.defaultBlockState());
        setWorldBlock(level, chunkBox, 25, 2, 35, launcherBench);

        // Decorative Workshop Backdrop Arch (z = 33, behind benches facing South Entrance)
        for (int wx = 19; wx <= 27; wx++) {
            setWorldBlock(level, chunkBox, wx, 2, 33, (wx == 19 || wx == 27) ? pillar : deep);
            setWorldBlock(level, chunkBox, wx, 3, 33, (wx == 23) ? lantern : ((wx == 19 || wx == 27) ? pillar : quartz));
            setWorldBlock(level, chunkBox, wx, 4, 33, (wx == 20 || wx == 26) ? lantern : gold);
        }

        // 6. Spawn All 20 Battling Blader NPCs (strictly once per station inside owning chunkBox!)
        for (NpcStation st : NPC_STATIONS) {
            BlockPos standWorld = new BlockPos(
                    this.boundingBox.minX() + st.standX(),
                    this.boundingBox.minY() + 2,
                    this.boundingBox.minZ() + st.standZ()
            );
            if (!chunkBox.isInside(standWorld)) {
                continue;
            }
            BlockPos stadiumWorld = new BlockPos(
                    this.boundingBox.minX() + st.sx(),
                    this.boundingBox.minY() + 2,
                    this.boundingBox.minZ() + st.sz()
            );
            BladerNpcEntity npc = ModEntities.BLADER_NPC.get().create(level.getLevel());
            if (npc != null) {
                npc.moveTo(standWorld.getX() + 0.5, standWorld.getY(), standWorld.getZ() + 0.5, 0.0f, 0.0f);
                npc.configureForArena(stadiumWorld, standWorld, st.name(), st.variant(), st.beyId(), st.delay());
                level.addFreshEntityWithPassengers(npc);
            }
        }

        // 7. Spawn 8 WBBA Referees (1 per Stadium — offers PvNPC vs. Pure PVP confirmation GUI!)
        for (RefereeStation ref : REFEREE_STATIONS) {
            BlockPos standWorld = new BlockPos(
                    this.boundingBox.minX() + ref.standX(),
                    this.boundingBox.minY() + 2,
                    this.boundingBox.minZ() + ref.standZ()
            );
            if (!chunkBox.isInside(standWorld)) {
                continue;
            }
            BlockPos stadiumWorld = new BlockPos(
                    this.boundingBox.minX() + ref.sx(),
                    this.boundingBox.minY() + 2,
                    this.boundingBox.minZ() + ref.sz()
            );
            RefereeNpcEntity referee = ModEntities.REFEREE_NPC.get().create(level.getLevel());
            if (referee != null) {
                referee.moveTo(standWorld.getX() + 0.5, standWorld.getY(), standWorld.getZ() + 0.5, 0.0f, 0.0f);
                referee.configureForStadium(stadiumWorld, standWorld, ref.brawl());
                level.addFreshEntityWithPassengers(referee);
            }
        }
    }

    private void placeMultiblockStadium(ServerLevelAccessor level, BoundingBox chunkBox, int cx, int cy, int cz, boolean brawl) {
        BeystadiumBlock centerBlock = brawl ? ModBlocks.WBBA_BRAWL_STADIUM.get() : ModBlocks.WBBA_BEYSTADIUM.get();
        BlockState centerState = centerBlock.defaultBlockState().setValue(BeystadiumBlock.MODE, BeystadiumBlock.StadiumMode.PVP);
        setWorldBlock(level, chunkBox, cx, cy, cz, centerState);

        int halfSpan = centerBlock.getHalfSpan();
        BlockState partBase = brawl
                ? ModBlocks.WBBA_BRAWL_STADIUM_PART.get().defaultBlockState()
                : ModBlocks.WBBA_BEYSTADIUM_PART.get().defaultBlockState();

        for (int dx = -halfSpan; dx <= halfSpan; dx++) {
            for (int dz = -halfSpan; dz <= halfSpan; dz++) {
                if ((dx == 0 && dz == 0) || !centerBlock.isFootprintOffset(dx, dz)) {
                    continue;
                }
                BlockState part = brawl
                        ? partBase.setValue(BrawlStadiumPartBlock.OFFSET_X, dx + BrawlStadiumPartBlock.HALF_SPAN)
                                  .setValue(BrawlStadiumPartBlock.OFFSET_Z, dz + BrawlStadiumPartBlock.HALF_SPAN)
                        : partBase.setValue(BeystadiumPartBlock.OFFSET_X, dx + BeystadiumPartBlock.HALF_SPAN)
                                  .setValue(BeystadiumPartBlock.OFFSET_Z, dz + BeystadiumPartBlock.HALF_SPAN);
                setWorldBlock(level, chunkBox, cx + dx, cy, cz + dz, part);
            }
        }
    }
}

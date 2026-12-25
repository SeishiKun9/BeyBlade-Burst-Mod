package com.beybladeburst.mod.block;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModBlocks;
import com.beybladeburst.mod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Giant anime-scale WBBA Tournament Beystadium (7x7 octagonal multiblock footprint, ~7.5 blocks across).
 * Modes:
 *   - NONE: newly placed; right-click first to choose TRAINING or PVP
 *   - TRAINING: stamina test mode; tracks exact spin time & stamina %, right-click stadium to stop early
 *   - PVP: competitive 1v1 match (1 Beyblade per Blader, max 2 active, Burst +2 / Ring-Out +1 / Survivor +1)
 */
public class BeystadiumBlock extends Block implements EntityBlock {
    public enum StadiumMode implements StringRepresentable {
        NONE("none"),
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

        public StadiumMode nextMode() {
            return switch (this) {
                case NONE -> TRAINING;
                case TRAINING -> PVP;
                case PVP -> TRAINING;
            };
        }
    }

    public static final EnumProperty<StadiumMode> MODE = EnumProperty.create("mode", StadiumMode.class);

    public static final float VISUAL_SCALE = 2.55f;
    public static final double INNER_DISH_RADIUS = 2.68;
    public static final double POCKET_RINGOUT_RADIUS = 2.82;
    public static final double ARENA_SEARCH_RADIUS = 3.85;

    public static final float BRAWL_VISUAL_SCALE = 4.05f;
    public static final double BRAWL_INNER_DISH_RADIUS = 4.25;
    public static final double BRAWL_POCKET_RINGOUT_RADIUS = 4.45;
    public static final double BRAWL_SEARCH_RADIUS = 5.85;
    public static final int BRAWL_MAX_PLAYERS = 6;

    private final int halfSpan;
    private final float visualScale;
    private final double innerDishRadius;
    private final double pocketRingoutRadius;
    private final double searchRadius;
    private final int maxPlayers;
    private final boolean brawlArena;

    private static final List<String> BOT_SPARRING_IDS = List.of(
            "victory_valkyrie_boost_variable",
            "lost_longinus_nine_spiral",
            "draciel_shield_central_press",
            "zillion_zeus_infinity_weight",
            "kreis_satan_2glaive_loop",
            "drain_fafnir_8_nothing",
            "strike_god_valkyrie_6vortex_ultimate_reboot",
            "nightmare_longinus_destroy",
            "dragoon_fantom_gravity_variable",
            "emperor_forneus_0_yard",
            "archer_hercules_13_eternal",
            "geist_fafnir_8dash_absorb",
            "cho_z_valkyrie_zenith_evolution",
            "perfect_phoenix_0_atomic",
            "air_knight_12expand_eternal",
            "buster_xcalibur_1dash_sword",
            "spriggan_requiem_0_zeta",
            "cho_z_spriggan_0wall_zeta_dash",
            "cho_z_achilles_00_dimension",
            "hell_salamander_12_operate"
    );

    private static final VoxelShape CENTER_PIT_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.8, 16.0);

    public BeystadiumBlock(Properties properties) {
        this(properties, BeystadiumPartBlock.HALF_SPAN, VISUAL_SCALE, INNER_DISH_RADIUS, POCKET_RINGOUT_RADIUS, ARENA_SEARCH_RADIUS, 2, false);
    }

    public BeystadiumBlock(
            Properties properties,
            int halfSpan,
            float visualScale,
            double innerDishRadius,
            double pocketRingoutRadius,
            double searchRadius,
            int maxPlayers,
            boolean brawlArena
    ) {
        super(properties);
        this.halfSpan = halfSpan;
        this.visualScale = visualScale;
        this.innerDishRadius = innerDishRadius;
        this.pocketRingoutRadius = pocketRingoutRadius;
        this.searchRadius = searchRadius;
        this.maxPlayers = maxPlayers;
        this.brawlArena = brawlArena;
        this.registerDefaultState(this.stateDefinition.any().setValue(MODE, StadiumMode.NONE));
    }

    public int getHalfSpan() {
        return halfSpan;
    }

    public float getVisualScale() {
        return visualScale;
    }

    public double getInnerDishRadius() {
        return innerDishRadius;
    }

    public double getPocketRingoutRadius() {
        return pocketRingoutRadius;
    }

    public double getSearchRadius() {
        return searchRadius;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public boolean isBrawlArena() {
        return brawlArena;
    }

    public boolean isFootprintOffset(int dx, int dz) {
        int ax = Math.abs(dx);
        int az = Math.abs(dz);
        if (ax > halfSpan || az > halfSpan) {
            return false;
        }
        if (brawlArena) {
            return (ax + az) <= (halfSpan * 2 - 2);
        }
        return !(ax == halfSpan && az == halfSpan);
    }

    public static BeystadiumBlock getStadiumAt(Level level, BlockPos centerPos) {
        if (level == null || centerPos == null) {
            return null;
        }
        return level.getBlockState(centerPos).getBlock() instanceof BeystadiumBlock st ? st : null;
    }

    public static double getInnerDishRadius(Level level, BlockPos centerPos) {
        BeystadiumBlock st = getStadiumAt(level, centerPos);
        return st != null ? st.innerDishRadius : INNER_DISH_RADIUS;
    }

    public static AABB getArenaBox(BlockPos centerPos) {
        return new AABB(
                centerPos.getX() - 3.6, centerPos.getY() - 0.5, centerPos.getZ() - 3.6,
                centerPos.getX() + 4.6, centerPos.getY() + 2.5, centerPos.getZ() + 4.6
        );
    }

    public static AABB getArenaBox(Level level, BlockPos centerPos) {
        BeystadiumBlock st = getStadiumAt(level, centerPos);
        double pad = st != null ? (st.halfSpan + 0.7) : 3.6;
        return new AABB(
                centerPos.getX() - pad, centerPos.getY() - 0.5, centerPos.getZ() - pad,
                centerPos.getX() + 1.0 + pad, centerPos.getY() + 2.8, centerPos.getZ() + 1.0 + pad
        );
    }

    public static BlockPos findStadiumCenter(Level level, Vec3 pos) {
        BlockPos base = BlockPos.containing(pos);
        // Fast O(1) check if standing directly above/inside a center or part block
        for (int dy = -2; dy <= 1; dy++) {
            BlockPos probe = base.offset(0, dy, 0);
            BlockState st = level.getBlockState(probe);
            if (st.getBlock() instanceof BeystadiumBlock) {
                return probe;
            }
            if (st.getBlock() instanceof BeystadiumPartBlock) {
                BlockPos center = BeystadiumPartBlock.getCenterPos(probe, st);
                if (level.getBlockState(center).getBlock() instanceof BeystadiumBlock) {
                    return center;
                }
            }
            if (st.getBlock() instanceof BrawlStadiumPartBlock) {
                BlockPos center = BrawlStadiumPartBlock.getCenterPos(probe, st);
                if (level.getBlockState(center).getBlock() instanceof BeystadiumBlock) {
                    return center;
                }
            }
        }
        // Radius fallback for Beyblades flying just above the outer rim (covers both 7x7 and 11x11 arenas)
        for (int dy = -2; dy <= 1; dy++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos p = base.offset(dx, dy, dz);
                    if (level.getBlockState(p).getBlock() instanceof BeystadiumBlock stadium) {
                        double cx = p.getX() + 0.5;
                        double cz = p.getZ() + 0.5;
                        if (Math.hypot(pos.x - cx, pos.z - cz) <= stadium.searchRadius) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BeystadiumBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CENTER_PIT_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        int size = halfSpan * 2 + 1;
        for (int dx = -halfSpan; dx <= halfSpan; dx++) {
            for (int dz = -halfSpan; dz <= halfSpan; dz++) {
                if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                    continue;
                }
                BlockPos target = origin.offset(dx, 0, dz);
                if (!level.getBlockState(target).canBeReplaced(context)) {
                    Player player = context.getPlayer();
                    if (player != null && !level.isClientSide) {
                        String arenaName = brawlArena ? "WBBA 6-Player Brawl Stadium" : "WBBA Tournament Beystadium";
                        player.displayClientMessage(
                                Component.literal("Need a clear " + size + "x" + size + " area to place the " + arenaName + "!")
                                        .withStyle(ChatFormatting.RED),
                                true
                        );
                    }
                    return null;
                }
            }
        }
        return this.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) {
            return;
        }
        BlockState partBase = brawlArena
                ? ModBlocks.WBBA_BRAWL_STADIUM_PART.get().defaultBlockState()
                : ModBlocks.WBBA_BEYSTADIUM_PART.get().defaultBlockState();
        for (int dx = -halfSpan; dx <= halfSpan; dx++) {
            for (int dz = -halfSpan; dz <= halfSpan; dz++) {
                if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                    continue;
                }
                BlockPos target = pos.offset(dx, 0, dz);
                BlockState part = brawlArena
                        ? partBase.setValue(BrawlStadiumPartBlock.OFFSET_X, dx + BrawlStadiumPartBlock.HALF_SPAN)
                                  .setValue(BrawlStadiumPartBlock.OFFSET_Z, dz + BrawlStadiumPartBlock.HALF_SPAN)
                        : partBase.setValue(BeystadiumPartBlock.OFFSET_X, dx + BeystadiumPartBlock.HALF_SPAN)
                                  .setValue(BeystadiumPartBlock.OFFSET_Z, dz + BeystadiumPartBlock.HALF_SPAN);
                level.setBlock(target, part, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            for (int dx = -halfSpan; dx <= halfSpan; dx++) {
                for (int dz = -halfSpan; dz <= halfSpan; dz++) {
                    if ((dx == 0 && dz == 0) || !isFootprintOffset(dx, dz)) {
                        continue;
                    }
                    BlockPos target = pos.offset(dx, 0, dz);
                    Block b = level.getBlockState(target).getBlock();
                    if ((brawlArena && b instanceof BrawlStadiumPartBlock) || (!brawlArena && b instanceof BeystadiumPartBlock)) {
                        level.removeBlock(target, false);
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return handleStadiumInteraction(state, level, pos, player);
    }

    /**
     * Shared right-click handler called by both the center block and all 44 outer 7x7 part blocks.
     */
    public InteractionResult handleStadiumInteraction(BlockState state, Level level, BlockPos centerPos, Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        if (main.getItem() instanceof LauncherItem && off.getItem() instanceof BeybladeItem) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            StadiumMode current = state.getValue(MODE);

            if (current == StadiumMode.TRAINING) {
                List<BeybladeEntity> active = level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        getArenaBox(level, centerPos),
                        b -> b.isAlive() && !b.isFinishedState()
                );
                if (!active.isEmpty()) {
                    for (BeybladeEntity bey : active) {
                        bey.stopFromTrainingStadium(player);
                    }
                    level.playSound(null, centerPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, 0.8f);
                    return InteractionResult.CONSUME;
                }
            }

            // Don't accidentally toggle TRAINING/PVP mode when the player clicks the stadium holding a loaded Launcher!
            if (current != StadiumMode.NONE
                    && main.getItem() instanceof LauncherItem
                    && LauncherItem.getLoadedBeybladeId(main) != null) {
                player.displayClientMessage(
                        Component.literal("Hold Shift + Right-Click and release on LET IT RIP! to launch! (Use empty hand to switch Stadium mode)")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
                return InteractionResult.CONSUME;
            }

            // SHIFT + RIGHT-CLICK (empty hand) on a PVP stadium spawns WBBA AI Sparring Bots (1 on Standard, up to 5 on 6-Player Brawl)!
            if (current == StadiumMode.PVP && player.isShiftKeyDown() && main.isEmpty()) {
                List<BeybladeEntity> active = level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        getArenaBox(level, centerPos),
                        b -> b.isAlive() && !b.isFinishedState()
                );
                long botCount = active.stream().filter(BeybladeEntity::isAiBot).count();
                if (!brawlArena && botCount > 0 && active.size() == 1) {
                    active.getFirst().discard();
                    level.playSound(null, centerPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, 0.75f);
                    player.displayClientMessage(
                            Component.literal("Dismissed waiting WBBA Bot from PVP Stadium.").withStyle(ChatFormatting.GRAY),
                            true
                    );
                    return InteractionResult.CONSUME;
                }
                if (level.getBlockEntity(centerPos) instanceof BeystadiumBlockEntity stBe
                        && stBe.isLaunchBlocked(level, this)) {
                    player.displayClientMessage(
                            Component.literal("Battle already in progress! Wait until the match is over before adding more Bladers!")
                                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                            true
                    );
                    return InteractionResult.CONSUME;
                }
                int maxBots = brawlArena ? (maxPlayers - 1) : 1;
                if (botCount >= maxBots || active.size() >= maxPlayers) {
                    player.displayClientMessage(
                            Component.literal(brawlArena
                                    ? "6-Player Brawl Arena has " + active.size() + "/" + maxPlayers + " Bladers! Launch yours or Right-Click empty hand to clear!"
                                    : "PVP Stadium already has an active opponent!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return InteractionResult.CONSUME;
                }
                int pickIdx = 0;
                if (level.getBlockEntity(centerPos) instanceof BeystadiumBlockEntity stBe) {
                    pickIdx = stBe.nextBotRosterIndex(BOT_SPARRING_IDS.size());
                }
                BeybladeCatalog.BeybladeSpec botSpec = BeybladeCatalog.getOrDefault(BOT_SPARRING_IDS.get(pickIdx));
                BeybladeEntity bot = ModEntities.BEYBLADE.get().create(level);
                if (bot != null) {
                    double angle = brawlArena
                            ? Math.toRadians(active.size() * 60.0 + 30.0)
                            : ((pickIdx * 1.35) % (Math.PI * 2.0));
                    double dropR = botSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE
                            ? Math.min(1.85, innerDishRadius * 0.34)
                            : innerDishRadius * 0.56;
                    double sx = centerPos.getX() + 0.5 + Math.cos(angle) * dropR;
                    double sz = centerPos.getZ() + 0.5 + Math.sin(angle) * dropR;
                    double sy = centerPos.getY() + getBowlFloorY(level, centerPos, dropR) + 0.35;
                    double spinSign = botSpec.leftSpin() ? -1.0 : 1.0;
                    double tx = -Math.sin(angle) * spinSign;
                    double tz = Math.cos(angle) * spinSign;
                    double spd = botSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.09 : 0.17;
                    String botName = brawlArena ? ("WBBA Bot #" + (botCount + 1)) : "WBBA Bot";
                    bot.setPos(sx, sy, sz);
                    bot.initializeBotLaunch(botSpec, new Vec3(tx * spd, -0.05, tz * spd), botName);
                    level.addFreshEntity(bot);
                    if (level.getBlockEntity(centerPos) instanceof BeystadiumBlockEntity stBe) {
                        stBe.onBeybladeEntered(level, this, active.size() + 1);
                    }
                    level.playSound(null, centerPos, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85f, 1.35f);
                    String slotsTag = brawlArena ? (" [" + (active.size() + 1) + "/" + maxPlayers + "]") : "";
                    bot.announceNearby(Component.literal(
                            "★ " + botName + ": " + botSpec.displayName() + " (" + botSpec.type().label() + ") entered the arena" + slotsTag + "!"
                    ).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                }
                return InteractionResult.CONSUME;
            }

            // Prevent accidental mode toggle mid-PVP battle; dismiss waiting AI Bots cleanly when switching out of PVP!
            if (current == StadiumMode.PVP) {
                List<BeybladeEntity> pvpActive = level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        getArenaBox(level, centerPos),
                        b -> b.isAlive() && !b.isFinishedState()
                );
                boolean hasPlayerBey = pvpActive.stream().anyMatch(b -> !b.isAiBot());
                if (hasPlayerBey) {
                    player.displayClientMessage(
                            Component.literal("Cannot switch Stadium mode while a PVP match is active!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return InteractionResult.CONSUME;
                }
                for (BeybladeEntity strayBot : pvpActive) {
                    if (strayBot.isAiBot()) {
                        strayBot.discard();
                    }
                }
            }

            StadiumMode next = current.nextMode();
            level.setBlock(centerPos, state.setValue(MODE, next), Block.UPDATE_ALL);
            if (level.getBlockEntity(centerPos) instanceof BeystadiumBlockEntity stBe) {
                stBe.resetMatchScore();
            }
            level.playSound(null, centerPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.65f, next == StadiumMode.PVP ? 1.35f : 1.0f);

            Component msg;
            if (next == StadiumMode.PVP) {
                msg = brawlArena
                        ? Component.literal("Brawl Arena Mode: 6-PLAYER BRAWL (Up to 6 Bladers! Shift+Empty-Hand click to add Bots!)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                        : Component.literal("Stadium Mode: PVP (First to 3 pts! Shift+Empty-Hand click to summon WBBA Bot!)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            } else {
                msg = Component.literal("Stadium Mode: TRAINING (Stamina Test — Right-Click stadium to stop)").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            }
            player.displayClientMessage(msg, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (brawlArena) {
            tooltip.add(Component.translatable("tooltip.beybladeburst.brawl_stadium").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.beybladeburst.brawl_stadium_modes").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.beybladeburst.stadium").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.beybladeburst.stadium_modes").withStyle(ChatFormatting.GRAY));
        }
    }

    public static double getBowlFloorY(double distFromCenter) {
        double norm = Math.min(1.05, Math.max(0.0, distFromCenter / INNER_DISH_RADIUS));
        return 0.185 + 0.29 * (norm * norm);
    }

    public static double getBowlFloorY(Level level, BlockPos centerPos, double distFromCenter) {
        BeystadiumBlock st = getStadiumAt(level, centerPos);
        double innerR = st != null ? st.innerDishRadius : INNER_DISH_RADIUS;
        double depth = (st != null && st.brawlArena) ? 0.39 : 0.29;
        double norm = Math.min(1.05, Math.max(0.0, distFromCenter / innerR));
        return 0.195 + depth * (norm * norm);
    }

    public static boolean isInRingOutPocket(double dx, double dz) {
        double deg = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
        return Math.abs(angleDiff(deg, 45.0)) < 15.0
                || Math.abs(angleDiff(deg, 180.0)) < 15.0
                || Math.abs(angleDiff(deg, 315.0)) < 15.0;
    }

    public static boolean isInRingOutPocket(Level level, BlockPos centerPos, double dx, double dz) {
        BeystadiumBlock st = getStadiumAt(level, centerPos);
        if (st != null && st.brawlArena) {
            double deg = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
            for (int p = 0; p < 6; p++) {
                if (Math.abs(angleDiff(deg, 30.0 + p * 60.0)) < 11.0) {
                    return true;
                }
            }
            return false;
        }
        return isInRingOutPocket(dx, dz);
    }

    private static double angleDiff(double a, double b) {
        return ((a - b + 540.0) % 360.0) - 180.0;
    }
}

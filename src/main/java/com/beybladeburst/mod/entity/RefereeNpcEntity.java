package com.beybladeburst.mod.entity;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.beybladeburst.mod.client.ClientScreenOpener;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * WBBA Beyblade Referee NPC stationed at every stadium inside the Battle Arena.
 * Right-click to choose between PvNPC (battle Arena Bladers) or Pure PVP (players only) with confirmation!
 */
public class RefereeNpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<BlockPos> DATA_STADIUM_POS =
            SynchedEntityData.defineId(RefereeNpcEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> DATA_PURE_PVP =
            SynchedEntityData.defineId(RefereeNpcEntity.class, EntityDataSerializers.BOOLEAN);

    private BlockPos standPos = null;

    public RefereeNpcEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STADIUM_POS, BlockPos.ZERO);
        builder.define(DATA_PURE_PVP, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 7.0f));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    public void configureForStadium(BlockPos stadiumPos, BlockPos standPos, boolean isBrawl) {
        this.entityData.set(DATA_STADIUM_POS, stadiumPos.immutable());
        this.standPos = standPos.immutable();
        this.setCustomName(Component.literal(isBrawl ? "WBBA Brawl Referee" : "WBBA Referee"));
        this.setCustomNameVisible(true);
    }

    public BlockPos getHomeStadiumPos() {
        BlockPos p = this.entityData.get(DATA_STADIUM_POS);
        return BlockPos.ZERO.equals(p) ? null : p;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.hasCustomName()) {
            this.setCustomName(Component.literal("WBBA Referee"));
            this.setCustomNameVisible(true);
            this.standPos = this.blockPosition();
        }
        if (this.tickCount % 10 != 0) {
            return;
        }
        BlockPos stPos = getHomeStadiumPos();
        if (stPos == null || !(this.level().getBlockState(stPos).getBlock() instanceof BeystadiumBlock)) {
            stPos = findNearestStadium(12);
            if (stPos != null) {
                this.entityData.set(DATA_STADIUM_POS, stPos);
            }
        }
        if (stPos != null) {
            if (this.level().getBlockEntity(stPos) instanceof BeystadiumBlockEntity stBe) {
                this.entityData.set(DATA_PURE_PVP, stBe.isPurePvpMode());
            }
            this.getLookControl().setLookAt(stPos.getX() + 0.5, stPos.getY() + 0.6, stPos.getZ() + 0.5, 25.0f, 25.0f);
        }
        if (this.standPos != null && this.position().distanceToSqr(Vec3.atBottomCenterOf(this.standPos)) > 2.25) {
            this.getNavigation().moveTo(this.standPos.getX() + 0.5, this.standPos.getY(), this.standPos.getZ() + 0.5, 1.0);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        BlockPos stPos = getHomeStadiumPos();
        if (stPos == null || !(this.level().getBlockState(stPos).getBlock() instanceof BeystadiumBlock stadium)) {
            if (!this.level().isClientSide) {
                player.displayClientMessage(
                        Component.literal("📣 WBBA REFEREE: Place a WBBA Stadium nearby and I will officiate PvNPC or PVP matches!").withStyle(ChatFormatting.YELLOW),
                        false
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (this.level().isClientSide) {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                ClientScreenOpener.openRefereeScreen(stPos, stadium.isBrawlArena(), this.entityData.get(DATA_PURE_PVP));
            }
        } else {
            this.level().playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.NEUTRAL, 0.7f, 1.55f);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    private BlockPos findNearestStadium(int radius) {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = origin.offset(dx, dy, dz);
                    if (this.level().getBlockState(p).getBlock() instanceof BeystadiumBlock) {
                        double dSq = p.distSqr(origin);
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            best = p.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        BlockPos stPos = getHomeStadiumPos();
        if (stPos != null) {
            tag.putInt("HomeX", stPos.getX());
            tag.putInt("HomeY", stPos.getY());
            tag.putInt("HomeZ", stPos.getZ());
        }
        if (standPos != null) {
            tag.putInt("StandX", standPos.getX());
            tag.putInt("StandY", standPos.getY());
            tag.putInt("StandZ", standPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            this.entityData.set(DATA_STADIUM_POS, new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")));
        }
        if (tag.contains("StandX")) {
            this.standPos = new BlockPos(tag.getInt("StandX"), tag.getInt("StandY"), tag.getInt("StandZ"));
        }
    }
}

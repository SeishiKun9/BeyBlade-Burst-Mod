package com.beybladeburst.mod.entity;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Server-authoritative spinning-top entity supporting all 26 Attack-type Beyblades,
 * Training vs PvP WBBA Beystadium rules, concave bowl slope physics,
 * 3 Ring-Out Pockets, head-to-head clashes, and Burst (+2) / Ring-Out (+1) / Survivor (+1) Finishes.
 */
public class BeybladeEntity extends Entity implements GeoEntity {
    public static final int STATE_IDLE = 0;
    public static final int STATE_LAUNCH = 1;
    public static final int STATE_SPIN = 2;
    public static final int STATE_WOBBLE = 3;
    public static final int STATE_RECOIL = 4;
    public static final int STATE_BURST = 5;
    public static final int STATE_STOP = 6;

    private static final EntityDataAccessor<String> DATA_BEYBLADE_ID =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_SPIN_STATE =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STAMINA =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_MAX_STAMINA =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_LEFT_SPIN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_ACTIVE_CMD =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CMD_COOLDOWN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().then("animation.beyblade.idle", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_LAUNCH = RawAnimation.begin().then("animation.beyblade.launch", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_SPIN_RIGHT = RawAnimation.begin().then("animation.beyblade.spin_right", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SPIN_LEFT = RawAnimation.begin().then("animation.beyblade.spin_left", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_WOBBLE = RawAnimation.begin().then("animation.beyblade.wobble", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_RECOIL = RawAnimation.begin().then("animation.beyblade.hit_recoil", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_BURST = RawAnimation.begin().then("animation.beyblade.burst_split", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation ANIM_STOP = RawAnimation.begin().then("animation.beyblade.stop", Animation.LoopType.HOLD_ON_LAST_FRAME);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private UUID ownerUuid = null;
    private String ownerName = "Blader";
    private String lastAttackerLabel = null;
    private float maxStamina = 320.0f;
    private float launchGradeScale = 1.0f;
    private int spinTicks = 0;
    private int launchTicks = 0;
    private int recoilTicks = 0;
    private int knockbackTicks = 0;
    private int commandTicks = 0;
    private int evadeDodgeTicks = 0;
    private int burstClicks = 0;
    private int clashCooldown = 0;
    private int stoppedTicks = 0;

    public BeybladeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
    }

    public void initializeLaunch(
            BeybladeCatalog.BeybladeSpec spec,
            Vec3 initialVel,
            float powerMultiplier,
            float gradeScale,
            Player owner
    ) {
        this.entityData.set(DATA_BEYBLADE_ID, spec.id());
        this.entityData.set(DATA_LEFT_SPIN, spec.leftSpin());
        this.maxStamina = spec.maxStaminaTicks() * powerMultiplier;
        this.launchGradeScale = gradeScale;
        this.entityData.set(DATA_MAX_STAMINA, this.maxStamina);
        this.entityData.set(DATA_STAMINA, this.maxStamina);
        this.entityData.set(DATA_SPIN_STATE, STATE_LAUNCH);
        this.ownerUuid = owner != null ? owner.getUUID() : null;
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(this.ownerUuid));
        this.entityData.set(DATA_ACTIVE_CMD, 0);
        this.entityData.set(DATA_CMD_COOLDOWN, 0);
        this.ownerName = owner != null ? owner.getName().getString() : "Blader";
        this.lastAttackerLabel = null;
        this.spinTicks = 0;
        this.launchTicks = 7;
        this.knockbackTicks = 0;
        this.commandTicks = 0;
        this.evadeDodgeTicks = 0;
        this.burstClicks = 0;
        this.stoppedTicks = 0;
        this.setDeltaMovement(initialVel);
    }

    /**
     * Called when a player right-clicks a TRAINING stadium to stop the active stamina test early.
     */
    public void stopFromTrainingStadium(Player player) {
        float stamina = this.entityData.get(DATA_STAMINA);
        int pct = maxStamina > 0.0f ? Math.round((stamina / maxStamina) * 100.0f) : 0;
        double seconds = spinTicks / 20.0;
        this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
        this.entityData.set(DATA_STAMINA, 0.0f);
        this.setDeltaMovement(Vec3.ZERO);

        announceNearby(Component.literal(
                String.format("[Training Stopped] %s spun for %.1fs (%d%% stamina remaining).", getSpec().displayName(), seconds, pct)
        ).withStyle(ChatFormatting.GREEN));
        returnToOwnerOrDrop(player);
    }

    /**
     * Ends the winning Beyblade's spin cleanly after a PvP round finishes so it returns to its owner too.
     */
    public void finishAfterVictory() {
        this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
        this.entityData.set(DATA_STAMINA, 0.0f);
        this.setDeltaMovement(Vec3.ZERO);
        this.stoppedTicks = 0;
    }

    private void returnToOwnerOrDrop(Player fallback) {
        var itemHolder = ModItems.BEYBLADES.get(getBeybladeId());
        if (itemHolder == null) {
            this.discard();
            return;
        }
        ItemStack returned = itemHolder.get().getDefaultInstance();
        Player target = null;
        if (this.ownerUuid != null && this.level() instanceof ServerLevel sl) {
            target = sl.getServer().getPlayerList().getPlayer(this.ownerUuid);
        }
        if (target == null) {
            target = fallback;
        }
        if (target != null && target.isAlive()) {
            if (!target.getAbilities().instabuild || !target.getInventory().contains(returned)) {
                if (!target.addItem(returned)) {
                    target.drop(returned, false);
                }
            }
            target.level().playSound(null, target.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.45f, 1.35f);
        } else {
            this.spawnAtLocation(returned);
        }
        this.discard();
    }

    public UUID getOwnerUuid() {
        return ownerUuid != null ? ownerUuid : this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public boolean isOwnedBy(UUID uuid) {
        UUID owner = getOwnerUuid();
        return owner != null && owner.equals(uuid);
    }

    public boolean isActiveInStadium() {
        if (!this.isAlive()) {
            return false;
        }
        int st = getSpinState();
        if (st == STATE_STOP || st == STATE_BURST) {
            return false;
        }
        BlockPos stPos = BeystadiumBlock.findStadiumCenter(this.level(), this.position());
        if (stPos == null) {
            return false;
        }
        BeystadiumBlock.StadiumMode mode = getStadiumMode(stPos);
        return mode == BeystadiumBlock.StadiumMode.TRAINING || mode == BeystadiumBlock.StadiumMode.PVP;
    }

    public float getStamina() {
        return this.entityData.get(DATA_STAMINA);
    }

    public float getMaxStamina() {
        return this.entityData.get(DATA_MAX_STAMINA);
    }

    public int getActiveCommand() {
        return this.entityData.get(DATA_ACTIVE_CMD);
    }

    public int getCommandCooldown() {
        return this.entityData.get(DATA_CMD_COOLDOWN);
    }

    /**
     * Server-authoritative execution of Blader Battle Commands (ATTACK / DEFEND / EVADE / STOP).
     */
    public void executeBladerCommand(Player sender, byte cmd) {
        if (this.level().isClientSide || !isOwnedBy(sender.getUUID()) || !isActiveInStadium()) {
            return;
        }
        BlockPos stadiumPos = findNearbyStadium();
        BeystadiumBlock.StadiumMode mode = getStadiumMode(stadiumPos);
        if (stadiumPos == null || mode == null || mode == BeystadiumBlock.StadiumMode.NONE) {
            return;
        }

        if (cmd == BeybladeCommandPayload.CMD_STOP_TRAINING) {
            // Always allow stopping in Training; in PvP only allow recall if no opponent has joined yet
            if (mode == BeystadiumBlock.StadiumMode.TRAINING || findActiveOpponentInStadium(stadiumPos) == null) {
                stopFromTrainingStadium(sender);
            }
            return;
        }

        if (this.entityData.get(DATA_CMD_COOLDOWN) > 0) {
            return;
        }

        double cx = stadiumPos.getX() + 0.5;
        double cz = stadiumPos.getZ() + 0.5;
        double dx = this.getX() - cx;
        double dz = this.getZ() - cz;
        double dist = Math.max(0.08, Math.hypot(dx, dz));
        double rx = dx / dist;
        double rz = dz / dist;
        double spinSign = isLeftSpin() ? -1.0 : 1.0;
        double tx = -rz * spinSign;
        double tz = rx * spinSign;

        float curSta = this.entityData.get(DATA_STAMINA);
        if (cmd == BeybladeCommandPayload.CMD_ATTACK) {
            // Fast real-time strike: sharp telegraph, 0.70s active dash, 1.15s cooldown
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_ATTACK);
            this.entityData.set(DATA_CMD_COOLDOWN, 23);
            this.entityData.set(DATA_STAMINA, Math.max(1.0f, curSta - 9.0f));
            this.commandTicks = 14;
            this.knockbackTicks = 0;

            BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
            Vec3 dashDir;
            if (foe != null) {
                Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ());
                dashDir = toFoe.lengthSqr() > 1e-4 ? toFoe.normalize() : new Vec3(-rx, 0.0, -rz);
            } else {
                dashDir = new Vec3(-rx * 0.78 + tx * 0.62, 0.0, -rz * 0.78 + tz * 0.62).normalize();
            }
            this.setDeltaMovement(dashDir.scale(0.35 + getSpec().attack() * 0.013));
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.18, this.getZ(), 12, 0.18, 0.08, 0.18, 0.05);
                sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.18, this.getZ(), 10, 0.14, 0.08, 0.14, 0.14);
                sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.6f);
            }
        } else if (cmd == BeybladeCommandPayload.CMD_DEFEND) {
            // Tight prediction Counter-Guard window (0.60s active, 1.2s cooldown): punishes predicted ATTACKs hard!
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_DEFEND);
            this.entityData.set(DATA_CMD_COOLDOWN, 24);
            this.entityData.set(DATA_STAMINA, Math.max(1.0f, curSta - 8.0f));
            this.commandTicks = 12;
            this.knockbackTicks = 0;

            this.setDeltaMovement(new Vec3(-rx * 0.10 + tx * 0.05, 0.0, -rz * 0.10 + tz * 0.05));
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.22, this.getZ(), 14, 0.26, 0.05, 0.26, 0.02);
                sl.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9f, 1.35f);
            }
        } else if (cmd == BeybladeCommandPayload.CMD_EVADE) {
            // Razor-sharp 0.45s dodge window (1.1s cooldown): perfect read resets cooldown for an instant counter-attack!
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_EVADE);
            this.entityData.set(DATA_CMD_COOLDOWN, 22);
            this.entityData.set(DATA_STAMINA, Math.max(1.0f, curSta - 7.0f));
            this.commandTicks = 11;
            this.evadeDodgeTicks = 9;
            this.knockbackTicks = 0;

            this.setDeltaMovement(new Vec3(tx * 0.38 - rx * 0.10, 0.0, tz * 0.38 - rz * 0.10));
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.15, this.getZ(), 12, 0.18, 0.06, 0.18, 0.05);
                sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.7f, 1.85f);
            }
        }
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getBeybladeId() {
        return this.entityData.get(DATA_BEYBLADE_ID);
    }

    public BeybladeCatalog.BeybladeSpec getSpec() {
        return BeybladeCatalog.getOrDefault(getBeybladeId());
    }

    public int getSpinState() {
        return this.entityData.get(DATA_SPIN_STATE);
    }

    public boolean isLeftSpin() {
        return this.entityData.get(DATA_LEFT_SPIN);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BEYBLADE_ID, BeybladeCatalog.ALL.getFirst().id());
        builder.define(DATA_SPIN_STATE, STATE_IDLE);
        builder.define(DATA_STAMINA, 320.0f);
        builder.define(DATA_MAX_STAMINA, 320.0f);
        builder.define(DATA_LEFT_SPIN, false);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_ACTIVE_CMD, 0);
        builder.define(DATA_CMD_COOLDOWN, 0);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide) {
            var itemHolder = ModItems.BEYBLADES.get(getBeybladeId());
            if (itemHolder != null) {
                ItemStack stack = itemHolder.get().getDefaultInstance();
                if (!player.addItem(stack)) {
                    this.spawnAtLocation(stack);
                }
            }
            this.discard();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    private BlockPos findNearbyStadium() {
        return BeystadiumBlock.findStadiumCenter(this.level(), this.position());
    }

    private BeystadiumBlock.StadiumMode getStadiumMode(BlockPos stadiumPos) {
        if (stadiumPos == null) {
            return null;
        }
        var state = this.level().getBlockState(stadiumPos);
        return state.getBlock() instanceof BeystadiumBlock ? state.getValue(BeystadiumBlock.MODE) : null;
    }

    public void announceNearby(Component message) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(14.0);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, box)) {
            player.displayClientMessage(message, false);
        }
    }

    private BeybladeEntity findActiveOpponentInStadium(BlockPos stadiumPos) {
        if (stadiumPos == null) {
            return null;
        }
        List<BeybladeEntity> others = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                BeystadiumBlock.getArenaBox(stadiumPos),
                b -> b != this && b.isAlive() && b.getSpinState() != STATE_BURST && b.getSpinState() != STATE_STOP
        );
        return others.isEmpty() ? null : others.getFirst();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        int state = getSpinState();
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        BlockPos stadiumPos = findNearbyStadium();
        BeystadiumBlock.StadiumMode mode = getStadiumMode(stadiumPos);

        Vec3 vel = this.getDeltaMovement().add(0.0, -0.055, 0.0);
        if (this.onGround()) {
            double friction = (state == STATE_STOP || state == STATE_BURST) ? 0.65 : (stadiumPos != null ? 0.976 : 0.94);
            vel = new Vec3(vel.x * friction, Math.max(0.0, vel.y), vel.z * friction);
        }

        if (state == STATE_BURST || state == STATE_STOP) {
            stoppedTicks++;
            this.setDeltaMovement(vel);
            this.move(MoverType.SELF, this.getDeltaMovement());
            // Brief 1.5s pause to show the Burst/Stop finish, then automatically return straight to the owner!
            if (stoppedTicks >= 30) {
                returnToOwnerOrDrop(null);
            }
            return;
        }

        float stamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - 1.0f);
        this.entityData.set(DATA_STAMINA, stamina);
        this.spinTicks++;

        // Live Training Stamina Test HUD every 0.5s on the actionbar
        if (mode == BeystadiumBlock.StadiumMode.TRAINING && this.spinTicks % 10 == 0 && this.ownerUuid != null && this.level() instanceof ServerLevel sl) {
            Player ownerPlayer = sl.getPlayerByUUID(this.ownerUuid);
            if (ownerPlayer != null) {
                int pct = maxStamina > 0.0f ? Math.round((stamina / maxStamina) * 100.0f) : 0;
                ownerPlayer.displayClientMessage(
                        Component.literal(String.format(
                                "Training: %s | Time: %.1fs | Stamina: %d%% ([SHIFT] to stop)",
                                spec.displayName(), spinTicks / 20.0, pct
                        )).withStyle(ChatFormatting.GREEN),
                        true
                );
            }
        }

        if (clashCooldown > 0) {
            clashCooldown--;
        }
        if (knockbackTicks > 0) {
            knockbackTicks--;
        }
        if (evadeDodgeTicks > 0) {
            evadeDodgeTicks--;
        }
        int cd = this.entityData.get(DATA_CMD_COOLDOWN);
        if (cd > 0) {
            this.entityData.set(DATA_CMD_COOLDOWN, cd - 1);
        }
        int activeCmd = this.entityData.get(DATA_ACTIVE_CMD);
        if (commandTicks > 0) {
            commandTicks--;
            if (commandTicks == 0) {
                this.entityData.set(DATA_ACTIVE_CMD, 0);
                activeCmd = 0;
            }
        }

        float spinRatio = maxStamina > 0.0f ? Math.min(1.0f, stamina / maxStamina) : 0.0f;

        // Authentic concave Beystadium orbital physics:
        //   - Smooth bounded orbital speed driven by live RPM (spinRatio) & launch timing grade
        //   - Flower-pattern radial sweep for Attack types at high RPM; spirals into center pit as stamina drains
        //   - Banked Tornado Ridge containment during normal spin (NO self-ring-out!)
        //   - Ring-Out Pockets trigger ONLY when knocked back hard from a real clash!
        if (stadiumPos != null) {
            double cx = stadiumPos.getX() + 0.5;
            double cz = stadiumPos.getZ() + 0.5;
            double dx = this.getX() - cx;
            double dz = this.getZ() - cz;
            double dist = Math.hypot(dx, dz);
            double floorY = stadiumPos.getY() + BeystadiumBlock.getBowlFloorY(dist);

            if (this.getY() <= floorY + 0.12 && vel.y <= 0.05) {
                this.setPos(this.getX(), floorY, this.getZ());
                vel = new Vec3(vel.x, 0.0, vel.z);
                this.setOnGround(true);
            }

            double spinSign = spec.leftSpin() ? -1.0 : 1.0;
            if (dist < 0.06) {
                double ang = this.spinTicks * 0.25 * spinSign;
                dx = Math.cos(ang) * 0.08;
                dz = Math.sin(ang) * 0.08;
                dist = 0.08;
            }

            double rx = dx / dist;
            double rz = dz / dist;
            double tx = -rz * spinSign;
            double tz = rx * spinSign;

            double vRad = vel.x * rx + vel.z * rz;
            double vTan = vel.x * tx + vel.z * tz;

            if (knockbackTicks == 0) {
                // Desired orbital speed & Attack-type flower-pattern target radius based on current RPM
                double maxOrbit = (0.145 + spec.agility() * 0.011) * Math.max(0.75, Math.min(1.30, launchGradeScale));
                double targetTan = maxOrbit * (0.18 + 0.82 * Math.sqrt(spinRatio));

                double baseRadius = BeystadiumBlock.INNER_DISH_RADIUS * (0.10 + 0.62 * spinRatio);
                double flowerWave = spinRatio > 0.28
                        ? Math.sin(this.spinTicks * (0.11 + spec.agility() * 0.008)) * (0.55 * spinRatio)
                        : 0.0;
                double targetRadius = Math.max(0.12, Math.min(BeystadiumBlock.INNER_DISH_RADIUS - 0.35, baseRadius + flowerWave));

                if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                    // Anchor tightly near center pit while guarding
                    targetRadius = 0.45;
                    targetTan *= 0.55;
                } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                    // High-speed evasive orbit along mid-outer Tornado Ridge
                    targetRadius = Math.min(BeystadiumBlock.INNER_DISH_RADIUS - 0.48, 1.85);
                    targetTan *= 1.65;
                } else if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                    targetTan *= 1.30;
                }

                // Smoothly steer tangential velocity & gently restore radial distance toward the flower orbit
                vTan += (targetTan - vTan) * 0.16;
                double radialPull = (targetRadius - dist) * (activeCmd == BeybladeCommandPayload.CMD_DEFEND ? 0.065 : 0.032);
                vRad = vRad * 0.86 + radialPull;

                // Clamp radial speed during normal spin so Beyblade glides gracefully without slamming walls
                double radLimit = activeCmd == BeybladeCommandPayload.CMD_ATTACK ? 0.32 : 0.18;
                vRad = Math.max(-radLimit, Math.min(radLimit, vRad));
                vel = new Vec3(rx * vRad + tx * vTan, vel.y, rz * vRad + tz * vTan);

                // In PvP / multi-Beyblade battles, bias Attack trajectories toward the active opponent (stronger during ATTACK command!)
                if (activeCmd != BeybladeCommandPayload.CMD_DEFEND && activeCmd != BeybladeCommandPayload.CMD_EVADE && spinRatio > 0.25 && clashCooldown == 0) {
                    BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
                    if (foe != null) {
                        Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ());
                        double foeDist = toFoe.length();
                        if (foeDist > 0.45 && foeDist < 4.5) {
                            double hunt = (activeCmd == BeybladeCommandPayload.CMD_ATTACK ? 0.048 : 0.014) + spec.attack() * 0.0012;
                            vel = vel.add(toFoe.x / foeDist * hunt, 0.0, toFoe.z / foeDist * hunt);
                        }
                    }
                }

                // Active command trail particles
                if (activeCmd == BeybladeCommandPayload.CMD_ATTACK && this.spinTicks % 3 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.14, this.getZ(), 2, 0.08, 0.04, 0.08, 0.01);
                } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND && this.spinTicks % 4 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.16, this.getZ(), 2, 0.20, 0.03, 0.20, 0.01);
                } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE && this.spinTicks % 3 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.12, this.getZ(), 2, 0.12, 0.04, 0.12, 0.02);
                }

                // Subtle Tornado Ridge friction sparks during a high-RPM PERFECT launch
                if (launchGradeScale >= 1.3f && spinRatio > 0.65 && dist > 1.75 && this.spinTicks % 6 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.08, this.getZ(), 1, 0.05, 0.02, 0.05, 0.02);
                }
            } else {
                // During clash knockback, apply concave gravity inward while letting heavy hits threaten the Ring-Out Pockets
                double bowlPull = 0.014 * (dist / BeystadiumBlock.INNER_DISH_RADIUS);
                vel = vel.add(-rx * bowlPull, 0.0, -rz * bowlPull);
            }

            double wallRadius = BeystadiumBlock.INNER_DISH_RADIUS - 0.08;
            if (dist >= wallRadius) {
                double outward = vel.x * rx + vel.z * rz;
                boolean knockedOutIntoPocket = knockbackTicks > 0
                        && outward > 0.12
                        && BeystadiumBlock.isInRingOutPocket(dx, dz);

                if (knockedOutIntoPocket) {
                    this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
                    this.entityData.set(DATA_STAMINA, 0.0f);
                    this.setDeltaMovement(Vec3.ZERO);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 12, 0.14, 0.1, 0.14, 0.04);
                        sl.playSound(null, this.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.8f, 0.65f);
                    }
                    announceFinish(mode, stadiumPos, "RING-OUT FINISH", 1, ChatFormatting.RED);
                    return;
                } else {
                    // Smooth banked rim deflection keeps the Beyblade riding the Tornado Ridge instead of ramming
                    double bounce = knockbackTicks > 0 ? 1.55 : 1.15;
                    if (outward > 0.0) {
                        vel = new Vec3(vel.x - bounce * outward * rx, vel.y, vel.z - bounce * outward * rz);
                    }
                    this.setPos(cx + rx * (wallRadius - 0.03), this.getY(), cz + rz * (wallRadius - 0.03));
                }
            }
        } else if (this.onGround() && stamina > 40.0f && (state == STATE_SPIN || state == STATE_LAUNCH)) {
            double speed = Math.hypot(vel.x, vel.z);
            double targetSpeed = 0.09 + spec.agility() * 0.012;
            if (speed > 0.01) {
                double turn = spec.leftSpin() ? 0.14 : -0.14;
                double cos = Math.cos(turn);
                double sin = Math.sin(turn);
                double nx = vel.x * cos - vel.z * sin;
                double nz = vel.x * sin + vel.z * cos;
                double boost = speed < targetSpeed ? 1.03 : 0.99;
                vel = new Vec3(nx * boost, vel.y, nz * boost);
            }
        }

        this.setDeltaMovement(vel);
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.horizontalCollision) {
            this.setDeltaMovement(vel.x * -0.75, vel.y, vel.z * -0.75);
        }

        if (clashCooldown == 0 && stamina > 0.0f) {
            resolveBeybladeClashes(spec, stadiumPos, mode);
        }

        if (launchTicks > 0) {
            launchTicks--;
            if (launchTicks == 0 && getSpinState() == STATE_LAUNCH) {
                this.entityData.set(DATA_SPIN_STATE, STATE_SPIN);
            }
        } else if (recoilTicks > 0) {
            recoilTicks--;
            if (recoilTicks == 0 && getSpinState() == STATE_RECOIL) {
                this.entityData.set(DATA_SPIN_STATE, spinRatio < 0.22f ? STATE_WOBBLE : STATE_SPIN);
            }
        } else if (stamina <= 0.0f) {
            this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
            if (stadiumPos != null) {
                announceFinish(mode, stadiumPos, "SURVIVOR FINISH", 1, ChatFormatting.YELLOW);
            }
        } else if (spinRatio < 0.22f && getSpinState() == STATE_SPIN) {
            this.entityData.set(DATA_SPIN_STATE, STATE_WOBBLE);
        }
    }

    private void announceFinish(
            BeystadiumBlock.StadiumMode mode,
            BlockPos stadiumPos,
            String finishTitle,
            int points,
            ChatFormatting color
    ) {
        String selfLabel = ownerName + "'s " + getSpec().displayName();
        if (mode == BeystadiumBlock.StadiumMode.PVP) {
            BeybladeEntity winner = findActiveOpponentInStadium(stadiumPos);
            String winnerLabel = winner != null
                    ? winner.getOwnerName() + "'s " + winner.getSpec().displayName()
                    : (lastAttackerLabel != null ? lastAttackerLabel : "Opponent");
            announceNearby(Component.literal(
                    "[PVP] " + finishTitle + " (+" + points + " pt" + (points > 1 ? "s" : "") + ")! "
                            + winnerLabel + " defeats " + selfLabel + "!"
            ).withStyle(color, ChatFormatting.BOLD));
            if (winner != null) {
                winner.finishAfterVictory();
            }
        } else {
            double seconds = spinTicks / 20.0;
            announceNearby(Component.literal(
                    String.format("[Training Result] %s lasted %.1fs (%s)!", getSpec().displayName(), seconds, finishTitle)
            ).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        }
    }

    private void resolveBeybladeClashes(BeybladeCatalog.BeybladeSpec selfSpec, BlockPos stadiumPos, BeystadiumBlock.StadiumMode mode) {
        List<BeybladeEntity> others = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                this.getBoundingBox().inflate(0.2),
                other -> other != this && other.isAlive() && other.getSpinState() != STATE_BURST && other.getSpinState() != STATE_STOP
        );
        if (others.isEmpty()) {
            return;
        }
        BeybladeEntity foe = others.getFirst();
        // Real-time PERFECT EVADE prediction: dodging right as an opponent strikes drains their whiff & resets your cooldown to punish!
        if (this.evadeDodgeTicks > 0 || foe.evadeDodgeTicks > 0) {
            BeybladeEntity evader = this.evadeDodgeTicks > 0 ? this : foe;
            BeybladeEntity whiffer = evader == this ? foe : this;
            this.clashCooldown = 7;
            foe.clashCooldown = 7;

            if (whiffer.getActiveCommand() == BeybladeCommandPayload.CMD_ATTACK) {
                // Punish the whiffed attack rush & grant instant counter-attack window to the evader!
                whiffer.entityData.set(DATA_STAMINA, Math.max(1.0f, whiffer.entityData.get(DATA_STAMINA) - 14.0f));
                whiffer.entityData.set(DATA_ACTIVE_CMD, 0);
                whiffer.commandTicks = 0;
                evader.entityData.set(DATA_CMD_COOLDOWN, Math.min(evader.entityData.get(DATA_CMD_COOLDOWN), 4));
                evader.announceNearby(Component.literal(
                        "★ PERFECT EVADE! " + evader.getOwnerName() + " dodged " + whiffer.getOwnerName() + "'s Attack!"
                ).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CLOUD, evader.getX(), evader.getY() + 0.2, evader.getZ(), 10, 0.2, 0.06, 0.2, 0.05);
                sl.playSound(null, evader.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.9f);
            }
            return;
        }

        BeybladeCatalog.BeybladeSpec foeSpec = foe.getSpec();
        int selfCmd = this.getActiveCommand();
        int foeCmd = foe.getActiveCommand();

        Vec3 sep = this.position().subtract(foe.position());
        Vec3 dir = sep.horizontalDistanceSqr() > 1e-4 ? new Vec3(sep.x, 0.0, sep.z).normalize() : new Vec3(1.0, 0.0, 0.0);

        double selfOffense = selfCmd == BeybladeCommandPayload.CMD_ATTACK ? 1.75 : 1.0;
        double foeOffense = foeCmd == BeybladeCommandPayload.CMD_ATTACK ? 1.75 : 1.0;
        double selfDefense = selfCmd == BeybladeCommandPayload.CMD_DEFEND ? 0.22 : 1.0;
        double foeDefense = foeCmd == BeybladeCommandPayload.CMD_DEFEND ? 0.22 : 1.0;

        boolean selfCounterGuard = selfCmd == BeybladeCommandPayload.CMD_DEFEND && foeCmd == BeybladeCommandPayload.CMD_ATTACK;
        boolean foeCounterGuard = foeCmd == BeybladeCommandPayload.CMD_DEFEND && selfCmd == BeybladeCommandPayload.CMD_ATTACK;
        if (selfCounterGuard) {
            selfOffense = 1.85;
            this.announceNearby(Component.literal(
                    "★ COUNTER GUARD! " + this.ownerName + " parried " + foe.ownerName + "'s Attack!"
            ).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        } else if (foeCounterGuard) {
            foeOffense = 1.85;
            foe.announceNearby(Component.literal(
                    "★ COUNTER GUARD! " + foe.ownerName + " parried " + this.ownerName + "'s Attack!"
            ).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        }

        double knockSelf = (0.24 + foeSpec.attack() * 0.032) * foe.launchGradeScale * foeOffense * selfDefense
                / Math.max(0.6, selfSpec.weight() * 0.12);
        double knockFoe = (0.24 + selfSpec.attack() * 0.032) * this.launchGradeScale * selfOffense * foeDefense
                / Math.max(0.6, foeSpec.weight() * 0.12);

        this.setDeltaMovement(dir.scale(knockSelf).add(0.0, 0.07, 0.0));
        foe.setDeltaMovement(dir.scale(-knockFoe).add(0.0, 0.07, 0.0));
        this.knockbackTicks = selfCmd == BeybladeCommandPayload.CMD_DEFEND ? 4 : 20;
        foe.knockbackTicks = foeCmd == BeybladeCommandPayload.CMD_DEFEND ? 4 : 20;

        this.lastAttackerLabel = foe.getOwnerName() + "'s " + foeSpec.displayName();
        foe.lastAttackerLabel = this.getOwnerName() + "'s " + selfSpec.displayName();

        this.applyClashImpact(foeSpec, foeCmd == BeybladeCommandPayload.CMD_ATTACK || foeCounterGuard, selfCmd == BeybladeCommandPayload.CMD_DEFEND, stadiumPos, mode);
        foe.applyClashImpact(selfSpec, selfCmd == BeybladeCommandPayload.CMD_ATTACK || selfCounterGuard, foeCmd == BeybladeCommandPayload.CMD_DEFEND, stadiumPos, mode);

        this.clashCooldown = 8;
        foe.clashCooldown = 8;

        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 mid = this.position().lerp(foe.position(), 0.5).add(0.0, 0.2, 0.0);
            serverLevel.sendParticles(ParticleTypes.CRIT, mid.x, mid.y, mid.z, 10, 0.16, 0.1, 0.16, 0.14);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.45f, 1.6f);
        }
    }

    private void applyClashImpact(
            BeybladeCatalog.BeybladeSpec attacker,
            boolean attackerBoosted,
            boolean defenderGuarding,
            BlockPos stadiumPos,
            BeystadiumBlock.StadiumMode mode
    ) {
        BeybladeCatalog.BeybladeSpec self = getSpec();
        float dmg = (18.0f + attacker.attack() * 3.5f) * (attackerBoosted ? 1.35f : 1.0f) * (defenderGuarding ? 0.35f : 1.0f);
        float nextStamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - dmg);
        this.entityData.set(DATA_STAMINA, nextStamina);

        int clickGain = defenderGuarding ? 0 : ((attacker.burst() >= self.defense() + 5 ? 2 : 1) + (attackerBoosted ? 1 : 0));
        this.burstClicks += clickGain;
        if (this.burstClicks >= self.burstResistanceClicks()) {
            this.entityData.set(DATA_SPIN_STATE, STATE_BURST);
            this.entityData.set(DATA_STAMINA, 0.0f);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.25, this.getZ(), 1, 0, 0, 0, 0);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.9f, 0.9f);
            }
            announceFinish(mode, stadiumPos, "BURST FINISH", 2, ChatFormatting.GOLD);
        } else {
            this.recoilTicks = 5;
            this.entityData.set(DATA_SPIN_STATE, STATE_RECOIL);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("BeybladeId")) {
            this.entityData.set(DATA_BEYBLADE_ID, tag.getString("BeybladeId"));
        }
        this.entityData.set(DATA_SPIN_STATE, tag.getInt("SpinState"));
        this.entityData.set(DATA_STAMINA, tag.getFloat("Stamina"));
        this.maxStamina = tag.contains("MaxStamina") ? tag.getFloat("MaxStamina") : Math.max(1.0f, tag.getFloat("Stamina"));
        this.entityData.set(DATA_MAX_STAMINA, this.maxStamina);
        this.launchGradeScale = tag.contains("LaunchGradeScale") ? tag.getFloat("LaunchGradeScale") : 1.0f;
        this.spinTicks = tag.getInt("SpinTicks");
        this.entityData.set(DATA_LEFT_SPIN, tag.getBoolean("LeftSpin"));
        this.burstClicks = tag.getInt("BurstClicks");
        if (tag.hasUUID("OwnerUuid")) {
            this.ownerUuid = tag.getUUID("OwnerUuid");
            this.entityData.set(DATA_OWNER_UUID, Optional.of(this.ownerUuid));
        }
        if (tag.contains("OwnerName")) {
            this.ownerName = tag.getString("OwnerName");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("BeybladeId", getBeybladeId());
        tag.putInt("SpinState", getSpinState());
        tag.putFloat("Stamina", this.entityData.get(DATA_STAMINA));
        tag.putFloat("MaxStamina", this.maxStamina);
        tag.putFloat("LaunchGradeScale", this.launchGradeScale);
        tag.putInt("SpinTicks", this.spinTicks);
        tag.putBoolean("LeftSpin", isLeftSpin());
        tag.putInt("BurstClicks", this.burstClicks);
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUuid", this.ownerUuid);
        }
        tag.putString("OwnerName", this.ownerName);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spin_controller", 2, this::animationPredicate));
    }

    private PlayState animationPredicate(AnimationState<BeybladeEntity> state) {
        return switch (getSpinState()) {
            case STATE_LAUNCH -> state.setAndContinue(ANIM_LAUNCH);
            case STATE_SPIN -> state.setAndContinue(isLeftSpin() ? ANIM_SPIN_LEFT : ANIM_SPIN_RIGHT);
            case STATE_WOBBLE -> state.setAndContinue(ANIM_WOBBLE);
            case STATE_RECOIL -> state.setAndContinue(ANIM_RECOIL);
            case STATE_BURST -> state.setAndContinue(ANIM_BURST);
            case STATE_STOP -> state.setAndContinue(ANIM_STOP);
            default -> state.setAndContinue(ANIM_IDLE);
        };
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

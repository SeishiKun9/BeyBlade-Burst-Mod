package com.beybladeburst.mod.entity;

import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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

/**
 * Server-authoritative spinning-top entity supporting all 26 Attack-type Beyblades,
 * right/left spin, stadium dashes, head-to-head clashes, and Burst Finishes.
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
    private static final EntityDataAccessor<Boolean> DATA_LEFT_SPIN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().then("animation.beyblade.idle", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_LAUNCH = RawAnimation.begin().then("animation.beyblade.launch", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_SPIN_RIGHT = RawAnimation.begin().then("animation.beyblade.spin_right", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SPIN_LEFT = RawAnimation.begin().then("animation.beyblade.spin_left", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_WOBBLE = RawAnimation.begin().then("animation.beyblade.wobble", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_RECOIL = RawAnimation.begin().then("animation.beyblade.hit_recoil", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_BURST = RawAnimation.begin().then("animation.beyblade.burst_split", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation ANIM_STOP = RawAnimation.begin().then("animation.beyblade.stop", Animation.LoopType.HOLD_ON_LAST_FRAME);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int launchTicks = 0;
    private int recoilTicks = 0;
    private int burstClicks = 0;
    private int clashCooldown = 0;
    private int stoppedTicks = 0;

    public BeybladeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
    }

    public void initializeLaunch(BeybladeCatalog.BeybladeSpec spec, Vec3 initialVel, float powerMultiplier) {
        this.entityData.set(DATA_BEYBLADE_ID, spec.id());
        this.entityData.set(DATA_LEFT_SPIN, spec.leftSpin());
        this.entityData.set(DATA_STAMINA, spec.maxStaminaTicks() * powerMultiplier);
        this.entityData.set(DATA_SPIN_STATE, STATE_LAUNCH);
        this.launchTicks = 7;
        this.burstClicks = 0;
        this.stoppedTicks = 0;
        this.setDeltaMovement(initialVel);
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
        builder.define(DATA_LEFT_SPIN, false);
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

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        int state = getSpinState();
        BeybladeCatalog.BeybladeSpec spec = getSpec();

        // Gravity & basic ground movement
        Vec3 vel = this.getDeltaMovement().add(0.0, -0.055, 0.0);
        if (this.onGround()) {
            double friction = (state == STATE_STOP || state == STATE_BURST) ? 0.65 : 0.94;
            vel = new Vec3(vel.x * friction, Math.max(0.0, vel.y), vel.z * friction);
        }

        if (state == STATE_BURST || state == STATE_STOP) {
            stoppedTicks++;
            this.setDeltaMovement(vel);
            this.move(MoverType.SELF, this.getDeltaMovement());
            // Auto-return as dropped item after resting 20 seconds so worlds stay clean
            if (stoppedTicks > 400) {
                var itemHolder = ModItems.BEYBLADES.get(getBeybladeId());
                if (itemHolder != null) {
                    this.spawnAtLocation(itemHolder.get().getDefaultInstance());
                }
                this.discard();
            }
            return;
        }

        // Drain stamina on server
        float stamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - 1.0f);
        this.entityData.set(DATA_STAMINA, stamina);

        if (clashCooldown > 0) {
            clashCooldown--;
        }

        // Attack-type curved arena banking impulse while actively spinning on ground
        if (this.onGround() && stamina > 40.0f && (state == STATE_SPIN || state == STATE_LAUNCH)) {
            double speed = Math.hypot(vel.x, vel.z);
            double targetSpeed = 0.09 + spec.agility() * 0.016;
            if (speed > 0.01) {
                double turn = (spec.leftSpin() ? 0.14 : -0.14);
                double cos = Math.cos(turn);
                double sin = Math.sin(turn);
                double nx = vel.x * cos - vel.z * sin;
                double nz = vel.x * sin + vel.z * cos;
                double boost = speed < targetSpeed ? 1.04 : 0.99;
                vel = new Vec3(nx * boost, vel.y, nz * boost);
            }
        }

        this.setDeltaMovement(vel);
        this.move(MoverType.SELF, this.getDeltaMovement());

        // Bounce cleanly off stadium / block walls
        if (this.horizontalCollision) {
            this.setDeltaMovement(vel.x * -0.75, vel.y, vel.z * -0.75);
        }

        // Resolve Beyblade-vs-Beyblade collisions authoritatively on server
        if (clashCooldown == 0 && stamina > 0.0f) {
            resolveBeybladeClashes(spec);
        }

        // Update state transitions
        if (launchTicks > 0) {
            launchTicks--;
            if (launchTicks == 0 && getSpinState() == STATE_LAUNCH) {
                this.entityData.set(DATA_SPIN_STATE, STATE_SPIN);
            }
        } else if (recoilTicks > 0) {
            recoilTicks--;
            if (recoilTicks == 0 && getSpinState() == STATE_RECOIL) {
                this.entityData.set(DATA_SPIN_STATE, stamina < 80.0f ? STATE_WOBBLE : STATE_SPIN);
            }
        } else if (stamina <= 0.0f) {
            this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
        } else if (stamina < 80.0f && getSpinState() == STATE_SPIN) {
            this.entityData.set(DATA_SPIN_STATE, STATE_WOBBLE);
        }
    }

    private void resolveBeybladeClashes(BeybladeCatalog.BeybladeSpec selfSpec) {
        List<BeybladeEntity> others = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                this.getBoundingBox().inflate(0.18),
                other -> other != this && other.isAlive() && other.getSpinState() != STATE_BURST && other.getSpinState() != STATE_STOP
        );
        if (others.isEmpty()) {
            return;
        }
        BeybladeEntity foe = others.getFirst();
        BeybladeCatalog.BeybladeSpec foeSpec = foe.getSpec();

        Vec3 sep = this.position().subtract(foe.position());
        Vec3 dir = sep.horizontalDistanceSqr() > 1e-4 ? new Vec3(sep.x, 0.0, sep.z).normalize() : new Vec3(1.0, 0.0, 0.0);

        double knockSelf = (0.14 + foeSpec.attack() * 0.022) / Math.max(0.6, selfSpec.weight() * 0.12);
        double knockFoe = (0.14 + selfSpec.attack() * 0.022) / Math.max(0.6, foeSpec.weight() * 0.12);

        this.setDeltaMovement(dir.scale(knockSelf).add(0.0, 0.06, 0.0));
        foe.setDeltaMovement(dir.scale(-knockFoe).add(0.0, 0.06, 0.0));

        this.applyClashImpact(foeSpec);
        foe.applyClashImpact(selfSpec);

        this.clashCooldown = 8;
        foe.clashCooldown = 8;

        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 mid = this.position().lerp(foe.position(), 0.5).add(0.0, 0.2, 0.0);
            serverLevel.sendParticles(ParticleTypes.CRIT, mid.x, mid.y, mid.z, 8, 0.15, 0.1, 0.15, 0.12);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.45f, 1.6f);
        }
    }

    private void applyClashImpact(BeybladeCatalog.BeybladeSpec attacker) {
        BeybladeCatalog.BeybladeSpec self = getSpec();
        float dmg = 18.0f + attacker.attack() * 3.5f;
        float nextStamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - dmg);
        this.entityData.set(DATA_STAMINA, nextStamina);

        int clickGain = (attacker.burst() >= self.defense() + 5) ? 2 : 1;
        this.burstClicks += clickGain;
        if (this.burstClicks >= self.burstResistanceClicks()) {
            this.entityData.set(DATA_SPIN_STATE, STATE_BURST);
            this.entityData.set(DATA_STAMINA, 0.0f);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.25, this.getZ(), 1, 0, 0, 0, 0);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.9f, 0.9f);
            }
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
        this.entityData.set(DATA_LEFT_SPIN, tag.getBoolean("LeftSpin"));
        this.burstClicks = tag.getInt("BurstClicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("BeybladeId", getBeybladeId());
        tag.putInt("SpinState", getSpinState());
        tag.putFloat("Stamina", this.entityData.get(DATA_STAMINA));
        tag.putBoolean("LeftSpin", isLeftSpin());
        tag.putInt("BurstClicks", this.burstClicks);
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

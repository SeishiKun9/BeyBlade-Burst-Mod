package com.beybladeburst.mod.entity;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import org.joml.Vector3f;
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

    public static final int CENTER_ROLE_NONE = 0;
    public static final int CENTER_ROLE_KING = 1;
    public static final int CENTER_ROLE_CONTENDER = 2;

    public static final int TIMING_NONE = 0;
    public static final int TIMING_WINDUP = 1;
    public static final int TIMING_JUST_GUARD = 2;
    public static final int TIMING_STAGGER = 3;
    public static final int TIMING_RIDGE_DANGER = 4;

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
    private static final EntityDataAccessor<Integer> DATA_ACTIVE_SKILL =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CMD_COOLDOWN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CMD_MAX_COOLDOWN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BURST_CLICKS =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_HEALTH =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_MAX_HEALTH =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DEFENSE_SHIELD =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_RESONANCE =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_IS_BOT =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CENTER_ROLE =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_CALLOUT_TEXT =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_CALLOUT_COLOR =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_REACT_COOLDOWN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_REACT_MAX_COOLDOWN =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TIMING_STATE =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BALANCE_MODE =
            SynchedEntityData.defineId(BeybladeEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().then("animation.beyblade.idle", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_LAUNCH = RawAnimation.begin().then("animation.beyblade.launch", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_SPIN_RIGHT = RawAnimation.begin().then("animation.beyblade.spin_right", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SPIN_LEFT = RawAnimation.begin().then("animation.beyblade.spin_left", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_WOBBLE = RawAnimation.begin().then("animation.beyblade.wobble", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_RECOIL = RawAnimation.begin().then("animation.beyblade.hit_recoil", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_BURST = RawAnimation.begin().then("animation.beyblade.burst_split", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation ANIM_STOP = RawAnimation.begin().then("animation.beyblade.stop", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation ANIM_SKILL_RUSH = RawAnimation.begin().then("animation.beyblade.skill_rush", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_FLASH = RawAnimation.begin().then("animation.beyblade.skill_flash", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_SABER = RawAnimation.begin().then("animation.beyblade.skill_saber", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DRAGON = RawAnimation.begin().then("animation.beyblade.skill_dragon_upper", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_SCYTHE = RawAnimation.begin().then("animation.beyblade.skill_scythe", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_QUAKE = RawAnimation.begin().then("animation.beyblade.skill_quake", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_SPRING = RawAnimation.begin().then("animation.beyblade.skill_spring", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_REBOOT = RawAnimation.begin().then("animation.beyblade.skill_reboot", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEFEND = RawAnimation.begin().then("animation.beyblade.skill_defend", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_CHAIN = RawAnimation.begin().then("animation.beyblade.skill_defend_chain", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_ROLLER = RawAnimation.begin().then("animation.beyblade.skill_defend_roller", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_CYCLONE = RawAnimation.begin().then("animation.beyblade.skill_defend_cyclone", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_LOCK = RawAnimation.begin().then("animation.beyblade.skill_defend_lock", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_ARMOR = RawAnimation.begin().then("animation.beyblade.skill_defend_armor", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_DEF_ANCHOR = RawAnimation.begin().then("animation.beyblade.skill_defend_anchor", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_EVADE = RawAnimation.begin().then("animation.beyblade.skill_evade", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_WINDUP_COIL = RawAnimation.begin().then("animation.beyblade.windup_coil", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_JUST_PARRY = RawAnimation.begin().then("animation.beyblade.just_parry", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ANIM_STAGGER_TILT = RawAnimation.begin().then("animation.beyblade.stagger_tilt", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_SPIN_STEAL = RawAnimation.begin().then("animation.beyblade.skill_spin_steal", Animation.LoopType.LOOP);
    private static final RawAnimation ANIM_SKILL_BALANCE_SHIFT = RawAnimation.begin().then("animation.beyblade.skill_balance_shift", Animation.LoopType.LOOP);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private UUID ownerUuid = null;
    private String ownerName = "Blader";
    private String lastAttackerOwner = null;
    private String lastAttackerLabel = null;
    private float maxStamina = 320.0f;
    private float maxHealth = 150.0f;
    private float launchGradeScale = 1.0f;
    private int spinTicks = 0;
    private int launchTicks = 0;
    private int recoilTicks = 0;
    private int knockbackTicks = 0;
    private int commandTicks = 0;
    private int skillElapsedTicks = 0;
    private double skillDirX = 1.0;
    private double skillDirZ = 0.0;
    private int evadeDodgeTicks = 0;
    private int defendJustTicks = 0;
    private int windupTicks = 0;
    private int staggerTicks = 0;
    private BeybladeCatalog.BeybladeSkill activeSkill = null;
    private int burstClicks = 0;
    private int clashCooldown = 0;
    private int stoppedTicks = 0;
    private int hitStopTicks = 0;
    private int botAiTicks = 18;
    private int calloutTicks = 0;
    private boolean awakenedStrikeActive = false;
    private boolean resonanceAnnounced = false;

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
        initializeLaunch(spec, initialVel, powerMultiplier, gradeScale, owner, BeybladeCatalog.BalanceMode.ATTACK);
    }

    public void initializeLaunch(
            BeybladeCatalog.BeybladeSpec spec,
            Vec3 initialVel,
            float powerMultiplier,
            float gradeScale,
            Player owner,
            BeybladeCatalog.BalanceMode balanceMode
    ) {
        BeybladeCatalog.BalanceMode mode = balanceMode != null ? balanceMode : BeybladeCatalog.BalanceMode.ATTACK;
        this.entityData.set(DATA_BEYBLADE_ID, spec.id());
        this.entityData.set(DATA_BALANCE_MODE, mode.id());
        boolean effLeftSpin = BeybladeCatalog.isDualSpinBalance(spec.id())
                ? (mode == BeybladeCatalog.BalanceMode.STAMINA)
                : spec.leftSpin();
        this.entityData.set(DATA_LEFT_SPIN, effLeftSpin);

        // Apply Balance Mode shifts to live stamina & structural HP!
        int staBonus = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                ? (mode == BeybladeCatalog.BalanceMode.STAMINA ? 2 : (mode == BeybladeCatalog.BalanceMode.ATTACK ? -1 : 0))
                : 0;
        int hpBonus = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                ? (mode == BeybladeCatalog.BalanceMode.ATTACK ? 0 : 1)
                : 0;
        this.maxStamina = (480.0f + Math.max(1, spec.stamina() + staBonus) * 115.0f + spec.weight() * 22.0f) * powerMultiplier;
        this.maxHealth = 240.0f + Math.max(1, spec.health() + hpBonus) * 38.0f;
        this.launchGradeScale = gradeScale;
        this.entityData.set(DATA_MAX_STAMINA, this.maxStamina);
        this.entityData.set(DATA_STAMINA, this.maxStamina);
        this.entityData.set(DATA_MAX_HEALTH, this.maxHealth);
        this.entityData.set(DATA_HEALTH, this.maxHealth);
        this.entityData.set(DATA_DEFENSE_SHIELD, 100.0f);
        float startRes = gradeScale >= 1.30f ? 24.0f : (gradeScale >= 1.05f ? 10.0f : 0.0f);
        this.entityData.set(DATA_RESONANCE, startRes);
        this.entityData.set(DATA_IS_BOT, false);
        this.entityData.set(DATA_CENTER_ROLE, CENTER_ROLE_NONE);
        this.entityData.set(DATA_CALLOUT_TEXT, "");
        this.entityData.set(DATA_CALLOUT_COLOR, 0xFFFFE066);
        this.entityData.set(DATA_REACT_COOLDOWN, 0);
        this.entityData.set(DATA_REACT_MAX_COOLDOWN, 34);
        this.entityData.set(DATA_TIMING_STATE, TIMING_NONE);
        this.entityData.set(DATA_SPIN_STATE, STATE_LAUNCH);
        this.ownerUuid = owner != null ? owner.getUUID() : null;
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(this.ownerUuid));
        this.entityData.set(DATA_ACTIVE_CMD, 0);
        this.entityData.set(DATA_ACTIVE_SKILL, -1);
        this.entityData.set(DATA_CMD_COOLDOWN, 0);
        this.entityData.set(DATA_CMD_MAX_COOLDOWN, 56);
        this.ownerName = owner != null ? owner.getName().getString() : "Blader";
        this.lastAttackerOwner = null;
        this.lastAttackerLabel = null;
        this.spinTicks = 0;
        this.launchTicks = 7;
        this.knockbackTicks = 0;
        this.commandTicks = 0;
        this.skillElapsedTicks = 0;
        this.evadeDodgeTicks = 0;
        this.defendJustTicks = 0;
        this.windupTicks = 0;
        this.staggerTicks = 0;
        this.activeSkill = null;
        this.burstClicks = 0;
        this.entityData.set(DATA_BURST_CLICKS, 0);
        this.stoppedTicks = 0;
        this.hitStopTicks = 0;
        this.calloutTicks = 0;
        this.awakenedStrikeActive = false;
        this.resonanceAnnounced = false;
        this.setDeltaMovement(initialVel);

        // Anime Launch Rip-Blast ring VFX on touchdown (brighter on GREAT/PERFECT rips!)
        if (this.level() instanceof ServerLevel sl) {
            int ringPts = gradeScale >= 1.15f ? 14 : 8;
            double rad = gradeScale >= 1.15f ? 0.52 : 0.36;
            for (int i = 0; i < ringPts; i++) {
                double ang = (Math.PI * 2.0 * i) / ringPts;
                sl.sendParticles(
                        gradeScale >= 1.15f ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CLOUD,
                        this.getX() + Math.cos(ang) * rad,
                        this.getY() + 0.14,
                        this.getZ() + Math.sin(ang) * rad,
                        1, 0.03, 0.02, 0.03, 0.06
                );
            }
            if (gradeScale >= 1.15f) {
                sl.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 0.22, this.getZ(), 1, 0, 0, 0, 0);
            }
        }
    }

    /**
     * Spawns a reactive WBBA AI Sparring Bot inside a PVP stadium for solo practice and Best-of-3 duels.
     */
    public void initializeBotLaunch(BeybladeCatalog.BeybladeSpec spec, Vec3 initialVel, String botLabel) {
        BeybladeCatalog.BalanceMode botMode = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                ? BeybladeCatalog.BalanceMode.byId(this.random.nextInt(3))
                : BeybladeCatalog.BalanceMode.ATTACK;
        initializeLaunch(spec, initialVel, 1.38f, 1.00f, null, botMode);
        this.ownerName = botLabel;
        this.entityData.set(DATA_IS_BOT, true);
        this.botAiTicks = 48;
    }

    /**
     * Launches a reactive AI Beyblade owned by an Arena Blader NPC (never drops free items on stop/burst).
     */
    public void initializeNpcLaunch(BeybladeCatalog.BeybladeSpec spec, Vec3 initialVel, String npcName, UUID npcUuid) {
        initializeBotLaunch(spec, initialVel, npcName);
        this.ownerUuid = npcUuid;
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(npcUuid));
    }

    public boolean isAiBot() {
        return this.entityData.get(DATA_IS_BOT);
    }

    public float getResonance() {
        return this.entityData.get(DATA_RESONANCE);
    }

    private void addResonance(float baseGain) {
        float hpRatio = this.entityData.get(DATA_HEALTH) / Math.max(1.0f, this.maxHealth);
        float lastStandMult = hpRatio <= 0.28f ? 1.35f : 1.0f;
        float prev = this.entityData.get(DATA_RESONANCE);
        float next = Math.min(100.0f, prev + baseGain * lastStandMult);
        this.entityData.set(DATA_RESONANCE, next);
        if (next >= 100.0f && !this.resonanceAnnounced) {
            this.resonanceAnnounced = true;
            showMoveCallout("✦ RESONANCE 100% — NEXT SKILL AWAKENED!", 0xFFFFD844, 44);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 0.25, this.getZ(), 18, 0.30, 0.16, 0.30, 0.12);
                sl.playSound(null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9f, 1.65f);
            }
        }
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
        // AI Sparring Bots never drop free Beyblade items or parts!
        if (isAiBot()) {
            this.discard();
            return;
        }
        Player target = null;
        if (this.ownerUuid != null && this.level() instanceof ServerLevel sl) {
            target = sl.getServer().getPlayerList().getPlayer(this.ownerUuid);
        }
        if (target == null) {
            target = fallback;
        }

        // BURST FINISH: return the 3 separate 3D parts (Head, Body, Driver) so the Blader must reassemble them!
        if (getSpinState() == STATE_BURST) {
            BeybladeCatalog.BeybladeSpec spec = getSpec();
            ItemStack head = BeybladePartItem.createPart(BeybladePartItem.PartKind.HEAD, spec);
            ItemStack body = BeybladePartItem.createPart(BeybladePartItem.PartKind.BODY, spec);
            ItemStack driver = BeybladePartItem.createPart(BeybladePartItem.PartKind.DRIVER, spec);
            if (target != null && target.isAlive()) {
                for (ItemStack part : List.of(head, body, driver)) {
                    if (!target.addItem(part)) {
                        target.drop(part, false);
                    }
                }
                target.level().playSound(null, target.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.55f, 1.15f);
                target.displayClientMessage(
                        Component.literal("💥 Your " + spec.displayName()
                                + " BURST into 3 parts (Head, Body, Driver)! Reassemble them in your Crafting Grid or Crafting Table.")
                                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                        false
                );
            } else {
                this.spawnAtLocation(head);
                this.spawnAtLocation(body);
                this.spawnAtLocation(driver);
            }
            this.discard();
            return;
        }

        var itemHolder = ModItems.BEYBLADES.get(getBeybladeId());
        if (itemHolder == null) {
            this.discard();
            return;
        }
        ItemStack returned = itemHolder.get().getDefaultInstance();
        if (getSpec().type() == BeybladeCatalog.BeybladeType.BALANCE) {
            BeybladeItem.setBalanceMode(returned, getBalanceMode());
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

    public int getActiveSkillIndex() {
        return this.entityData.get(DATA_ACTIVE_SKILL);
    }

    public int getCommandCooldown() {
        return this.entityData.get(DATA_CMD_COOLDOWN);
    }

    public int getCommandMaxCooldown() {
        return this.entityData.get(DATA_CMD_MAX_COOLDOWN);
    }

    public int getReactCooldown() {
        return this.entityData.get(DATA_REACT_COOLDOWN);
    }

    public int getReactMaxCooldown() {
        return this.entityData.get(DATA_REACT_MAX_COOLDOWN);
    }

    public int getTimingState() {
        return this.entityData.get(DATA_TIMING_STATE);
    }

    public BeybladeCatalog.BalanceMode getBalanceMode() {
        return BeybladeCatalog.BalanceMode.byId(this.entityData.get(DATA_BALANCE_MODE));
    }

    /** Effective combat archetype: Balance types dynamically act as Attack, Defense, or Stamina based on their Mode! */
    public BeybladeCatalog.BeybladeType getEffectiveType() {
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        return spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                ? getBalanceMode().asEffectiveType()
                : spec.type();
    }

    public int effectiveAttack() {
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        if (spec.type() != BeybladeCatalog.BeybladeType.BALANCE) return spec.attack();
        return switch (getBalanceMode()) {
            case ATTACK -> spec.attack() + 2;
            case DEFENSE, STAMINA -> Math.max(1, spec.attack() - 1);
        };
    }

    public int effectiveDefense() {
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        if (spec.type() != BeybladeCatalog.BeybladeType.BALANCE) return spec.defense();
        return switch (getBalanceMode()) {
            case DEFENSE -> spec.defense() + 2;
            case ATTACK, STAMINA -> Math.max(1, spec.defense() - 1);
        };
    }

    public int effectiveSpeed() {
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        if (spec.type() != BeybladeCatalog.BeybladeType.BALANCE) return spec.speed();
        return switch (getBalanceMode()) {
            case ATTACK -> spec.speed() + 2;
            case DEFENSE -> Math.max(1, spec.speed() - 1);
            case STAMINA -> spec.speed();
        };
    }

    public int getBurstClicks() {
        return this.entityData.get(DATA_BURST_CLICKS);
    }

    public float getBeyHealth() {
        return this.entityData.get(DATA_HEALTH);
    }

    public float getBeyMaxHealth() {
        return Math.max(1.0f, this.entityData.get(DATA_MAX_HEALTH));
    }

    public float getDefenseShield() {
        return this.entityData.get(DATA_DEFENSE_SHIELD);
    }

    public int getCenterRole() {
        return this.entityData.get(DATA_CENTER_ROLE);
    }

    public void setCenterRole(int role) {
        if (this.entityData.get(DATA_CENTER_ROLE) != role) {
            this.entityData.set(DATA_CENTER_ROLE, role);
        }
    }

    public boolean isCenterKing() {
        return getCenterRole() == CENTER_ROLE_KING;
    }

    public boolean isCenterContender() {
        return getCenterRole() == CENTER_ROLE_CONTENDER;
    }

    public String getCalloutText() {
        return this.entityData.get(DATA_CALLOUT_TEXT);
    }

    public int getCalloutColor() {
        return this.entityData.get(DATA_CALLOUT_COLOR);
    }

    /**
     * Displays a sleek top-of-screen Battle HUD callout banner instead of spamming Minecraft chat over stats.
     */
    public void showMoveCallout(String text, int rgb, int durationTicks) {
        this.entityData.set(DATA_CALLOUT_TEXT, text);
        this.entityData.set(DATA_CALLOUT_COLOR, 0xFF000000 | (rgb & 0x00FFFFFF));
        this.calloutTicks = Math.max(15, durationTicks);
    }

    public void onClaimedCenterStage() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.18, this.getZ(), 10, 0.22, 0.06, 0.22, 0.03);
        }
        showMoveCallout("👑 CENTER STAGE CLAIMED — " + getSpec().displayName(), 0xFFFFD844, 34);
    }

    public void onStoleCenterStage(String previousKingLabel) {
        addResonance(16.0f);
        this.entityData.set(DATA_DEFENSE_SHIELD, Math.min(100.0f, this.entityData.get(DATA_DEFENSE_SHIELD) + 18.0f));
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 0.25, this.getZ(), 16, 0.28, 0.12, 0.28, 0.08);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85f, 1.45f);
        }
        showMoveCallout("👑 CENTER STOLEN!! " + ownerName + " took Center Stage! (+Resonance)", 0xFFFFD844, 42);
    }

    private static Vector3f rgbToVec(int rgb) {
        return new Vector3f(((rgb >> 16) & 0xFF) / 255.0f, ((rgb >> 8) & 0xFF) / 255.0f, (rgb & 0xFF) / 255.0f);
    }

    /**
     * Server-authoritative execution of Blader Battle Commands & unique anime per-Beyblade Skills.
     */
    public void executeBladerCommand(Player sender, byte cmd, byte skillIndex) {
        if (this.level().isClientSide || !isActiveInStadium()) {
            return;
        }
        if (sender != null && !isOwnedBy(sender.getUUID())) {
            return;
        }
        if (sender == null && !isAiBot()) {
            return;
        }
        BlockPos stadiumPos = findNearbyStadium();
        BeystadiumBlock.StadiumMode mode = getStadiumMode(stadiumPos);
        if (stadiumPos == null || mode == null || mode == BeystadiumBlock.StadiumMode.NONE) {
            return;
        }

        if (cmd == BeybladeCommandPayload.CMD_STOP_TRAINING) {
            if (sender != null && (mode == BeystadiumBlock.StadiumMode.TRAINING || findActiveOpponentInStadium(stadiumPos) == null)) {
                stopFromTrainingStadium(sender);
            }
            return;
        }

        BeybladeCatalog.BeybladeSpec spec = getSpec();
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

        // Split Real-Time Cooldowns:
        //   - Attack / Special Skills use DATA_CMD_COOLDOWN
        //   - Instant Parry Guard & Evade / Ridge Recovery use DATA_REACT_COOLDOWN so reflexes are NEVER locked out!
        boolean isNamedDefendSkill = cmd == BeybladeCommandPayload.CMD_DEFEND
                && skillIndex >= 0
                && spec.type().hasDefendSkills()
                && spec.getDefendSkill(skillIndex) != null;
        boolean usesReactionCd = cmd == BeybladeCommandPayload.CMD_EVADE
                || (cmd == BeybladeCommandPayload.CMD_DEFEND && !isNamedDefendSkill);

        // Enforce real-time Stagger vulnerability (first ~0.7s after being Just-Parried / Just-Evaded)
        if (this.staggerTicks > 12) {
            return;
        }
        if (this.staggerTicks > 0 && !usesReactionCd) {
            return;
        }

        if (usesReactionCd) {
            if (this.entityData.get(DATA_REACT_COOLDOWN) > 0) {
                return;
            }
        } else {
            if (this.entityData.get(DATA_CMD_COOLDOWN) > 0) {
                return;
            }
        }

        float curSta = this.entityData.get(DATA_STAMINA);
        DustParticleOptions auraPrimary = new DustParticleOptions(rgbToVec(spec.primaryTrailRgb()), 1.55f);
        DustParticleOptions auraSecondary = new DustParticleOptions(rgbToVec(spec.secondaryTrailRgb()), 1.35f);

        if (cmd == BeybladeCommandPayload.CMD_ATTACK) {
            BeybladeCatalog.BeybladeSkill skill = spec.type().hasAttackSkills() ? spec.getAttackSkill(skillIndex) : null;
            // Proper tactical cooldowns (Tier 1 ~2.6s, Tier 2 ~3.6s, Tier 3 Ultimate ~4.8s; AI Bots 1.35x slower!)
            int baseCd = skill != null ? Math.round(skill.cooldownTicks() * 2.25f) + (skillIndex * 10) : 42;
            int cd = isAiBot() ? Math.round(baseCd * 1.35f) : baseCd;
            int active = (skill != null ? skill.activeTicks() : 14) + (skill != null ? 7 : 0);
            float cost = skill != null ? skill.staminaCost() : 9.0f;
            float gain = skill != null ? skill.staminaGain() : 0.0f;
            float baseDash = skill != null ? skill.dashSpeed() : (0.33f + spec.attack() * 0.012f);
            float speed = baseDash * (0.86f + spec.speed() * 0.020f);

            boolean awakened = skill != null && this.entityData.get(DATA_RESONANCE) >= 100.0f;
            if (awakened) {
                this.entityData.set(DATA_RESONANCE, 0.0f);
                this.resonanceAnnounced = false;
                gain += this.maxStamina * 0.12f;
                speed *= 1.15f;
            }
            this.awakenedStrikeActive = awakened;
            this.activeSkill = skill;
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_ATTACK);
            this.entityData.set(DATA_ACTIVE_SKILL, skill != null ? (int) skillIndex : -1);
            this.entityData.set(DATA_CMD_COOLDOWN, cd);
            this.entityData.set(DATA_CMD_MAX_COOLDOWN, cd);
            this.entityData.set(DATA_STAMINA, Math.min(this.maxStamina, Math.max(1.0f, curSta - cost + gain)));
            this.commandTicks = active;
            this.skillElapsedTicks = 0;
            // Crisp 7-tick (0.35s) readable wind-up telegraph so real-time parrying & dodging feels fair!
            this.windupTicks = skill != null ? 7 : 3;
            this.defendJustTicks = 0;
            this.evadeDodgeTicks = 0;
            this.staggerTicks = 0;
            this.knockbackTicks = 0;

            BeybladeEntity foe = isCenterContender()
                    ? findCenterKingOrNearestOpponent(stadiumPos)
                    : findActiveOpponentInStadium(stadiumPos);
            Vec3 dashDir;
            if (foe != null) {
                Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ());
                dashDir = toFoe.lengthSqr() > 1e-4 ? toFoe.normalize() : new Vec3(-rx, 0.0, -rz);
            } else {
                dashDir = new Vec3(-rx * 0.72 + tx * 0.69, 0.0, -rz * 0.72 + tz * 0.69).normalize();
            }
            this.skillDirX = dashDir.x;
            this.skillDirZ = dashDir.z;

            // Defense contender pressing [1] launches a dedicated Center-Steal Shove straight at the Center King!
            if (skill == null && isCenterContender()) {
                speed *= 1.18f;
                showMoveCallout("⚔ CENTER STEAL CHARGE!", 0xFFFFAA44, 30);
            }

            // Brief real-time coil flash before the strike snaps forward (gives opponents a readable 0.25s parry/evade window!)
            BeybladeCatalog.SkillStyle style = skill != null ? skill.style() : BeybladeCatalog.SkillStyle.RUSH_LAUNCH;
            if (this.windupTicks >= 5) {
                this.setDeltaMovement(new Vec3(tx * 0.14 - dashDir.x * 0.05, 0.0, tz * 0.14 - dashDir.z * 0.05));
            } else {
                this.setDeltaMovement(dashDir.scale(speed));
            }

            if (skill != null) {
                String prefix = awakened ? "✦ AWAKENED " : "★ ";
                showMoveCallout(prefix + skill.name().toUpperCase() + "!!", awakened || skillIndex == 2 ? 0xFFFFD844 : spec.primaryTrailRgb(), 34);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(auraPrimary, this.getX(), this.getY() + 0.18, this.getZ(), awakened ? 28 : 18, 0.24, 0.10, 0.24, 0.05);
                sl.sendParticles(auraSecondary, this.getX(), this.getY() + 0.22, this.getZ(), awakened ? 20 : 12, 0.20, 0.12, 0.20, 0.06);
                if (awakened) {
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 0.22, this.getZ(), 16, 0.32, 0.12, 0.32, 0.10);
                }
                sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.18, this.getZ(), 10, 0.16, 0.08, 0.16, 0.14);
                float pitch = skillIndex == 2 ? 1.85f : (skillIndex == 1 ? 1.60f : 1.40f);
                sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.95f, pitch);
                if (style == BeybladeCatalog.SkillStyle.REBOOT_SURGE) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.85f, 1.75f);
                } else if (style == BeybladeCatalog.SkillStyle.SABER_CHARGE) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.65f, 1.9f);
                } else if (skillIndex == 2) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.75f, 1.45f);
                }
            }
        } else if (cmd == BeybladeCommandPayload.CMD_DEFEND) {
            BeybladeCatalog.BeybladeSkill skill = isNamedDefendSkill ? spec.getDefendSkill(skillIndex) : null;
            int baseCd = skill != null ? Math.round(skill.cooldownTicks() * 2.25f) + (skillIndex * 10) : 34;
            int cd = isAiBot() ? Math.round(baseCd * 1.35f) : baseCd;
            int active = skill != null ? skill.activeTicks() : 14;
            float cost = skill != null ? skill.staminaCost() : 7.0f;
            float gain = skill != null ? skill.staminaGain() : 0.0f;

            boolean awakenedDef = skill != null && this.entityData.get(DATA_RESONANCE) >= 100.0f;
            if (awakenedDef) {
                this.entityData.set(DATA_RESONANCE, 0.0f);
                this.resonanceAnnounced = false;
                gain += this.maxStamina * 0.12f;
                active += 5;
            }
            this.awakenedStrikeActive = awakenedDef;
            this.activeSkill = skill;
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_DEFEND);
            this.entityData.set(DATA_ACTIVE_SKILL, skill != null ? (int) skillIndex : -1);
            if (usesReactionCd) {
                this.entityData.set(DATA_REACT_COOLDOWN, cd);
                this.entityData.set(DATA_REACT_MAX_COOLDOWN, cd);
            } else {
                this.entityData.set(DATA_CMD_COOLDOWN, cd);
                this.entityData.set(DATA_CMD_MAX_COOLDOWN, cd);
            }
            this.entityData.set(DATA_STAMINA, Math.min(this.maxStamina, Math.max(1.0f, curSta - cost + gain)));
            this.commandTicks = active;
            this.skillElapsedTicks = 0;
            this.windupTicks = 0;
            this.evadeDodgeTicks = 0;
            // Responsive 8-tick (0.40s) real-time JUST PARRY window right on guard activation!
            this.defendJustTicks = 8;
            this.knockbackTicks = 0;

            // Refill Defense Shield on guard activation & tighten burst lock on BAHAMUT_LOCK!
            float nextShield = Math.min(100.0f, this.entityData.get(DATA_DEFENSE_SHIELD) + (awakenedDef ? 55.0f : (spec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 34.0f : 22.0f)));
            this.entityData.set(DATA_DEFENSE_SHIELD, nextShield);
            if (skill != null && skill.style() == BeybladeCatalog.SkillStyle.BAHAMUT_LOCK) {
                float healHp = this.maxHealth * (awakenedDef ? 0.24f : 0.18f);
                float newHp = Math.min(this.maxHealth, this.entityData.get(DATA_HEALTH) + healHp);
                this.entityData.set(DATA_HEALTH, newHp);
                syncBurstClicksFromHealth(spec, newHp);
            }

            // Pull cleanly toward center stage on defend activation!
            this.setDeltaMovement(new Vec3(-rx * 0.14 + tx * 0.05, 0.0, -rz * 0.14 + tz * 0.05));
            if (skill != null) {
                String prefix = awakenedDef ? "✦ AWAKENED " : "★ ";
                showMoveCallout(prefix + skill.name().toUpperCase() + "!!", awakenedDef || skillIndex == 2 ? 0xFFFFD844 : 0xFF66EEFF, 34);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(auraPrimary, this.getX(), this.getY() + 0.18, this.getZ(), 16, 0.28, 0.08, 0.28, 0.03);
                sl.sendParticles(auraSecondary, this.getX(), this.getY() + 0.22, this.getZ(), 10, 0.24, 0.06, 0.24, 0.02);
                sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.22, this.getZ(), 12, 0.26, 0.05, 0.26, 0.02);
                sl.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.95f, skillIndex == 2 ? 1.55f : 1.30f);
                if (skill != null && skill.style() == BeybladeCatalog.SkillStyle.ARMOR_BURST) {
                    sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.22, this.getZ(), 18, 0.34, 0.08, 0.34, 0.06);
                    sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7f, 1.45f);
                } else if (skill != null && skill.style() == BeybladeCatalog.SkillStyle.SUCTION_ANCHOR) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.75f, 1.25f);
                }
            }
        } else if (cmd == BeybladeCommandPayload.CMD_EVADE) {
            double innerR = BeystadiumBlock.getInnerDishRadius(this.level(), stadiumPos);
            boolean ridgeRecovery = this.knockbackTicks > 0 && dist > innerR * 0.64;
            int baseEvadeCd = Math.max(26, 36 - (spec.speed() / 2));
            int evadeCd = isAiBot() ? Math.round(baseEvadeCd * 1.35f) : baseEvadeCd;
            double evadeBurst = (ridgeRecovery ? 0.34 : 0.26) + spec.speed() * 0.015;
            this.activeSkill = null;
            this.entityData.set(DATA_ACTIVE_CMD, (int) BeybladeCommandPayload.CMD_EVADE);
            this.entityData.set(DATA_ACTIVE_SKILL, -1);
            this.entityData.set(DATA_REACT_COOLDOWN, evadeCd);
            this.entityData.set(DATA_REACT_MAX_COOLDOWN, evadeCd);
            this.entityData.set(DATA_STAMINA, Math.max(1.0f, curSta - (ridgeRecovery ? 14.0f : 7.0f)));
            this.commandTicks = 11;
            this.windupTicks = 0;
            this.defendJustTicks = 0;
            // Responsive 8-tick (0.40s) real-time JUST EVADE window!
            this.evadeDodgeTicks = 8;
            this.knockbackTicks = 0;

            if (ridgeRecovery) {
                // Anime TORNADO RIDGE RECOVERY: grip the outer wall at the last second & whip back into orbit!
                this.setDeltaMovement(new Vec3(tx * evadeBurst - rx * 0.24, 0.0, tz * evadeBurst - rz * 0.24));
                addResonance(12.0f);
                showMoveCallout("🌀 TORNADO RIDGE RECOVERY!!", 0xFF66EEFF, 32);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.14, this.getZ(), 18, 0.22, 0.08, 0.22, 0.14);
                    sl.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_2.value(), SoundSource.PLAYERS, 0.75f, 1.75f);
                }
            } else {
                this.setDeltaMovement(new Vec3(tx * evadeBurst - rx * 0.10, 0.0, tz * evadeBurst - rz * 0.10));
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.15, this.getZ(), 12, 0.18, 0.06, 0.18, 0.05);
                    sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.7f, 1.85f);
                }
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
        builder.define(DATA_ACTIVE_SKILL, -1);
        builder.define(DATA_CMD_COOLDOWN, 0);
        builder.define(DATA_CMD_MAX_COOLDOWN, 24);
        builder.define(DATA_BURST_CLICKS, 0);
        builder.define(DATA_HEALTH, 150.0f);
        builder.define(DATA_MAX_HEALTH, 150.0f);
        builder.define(DATA_DEFENSE_SHIELD, 100.0f);
        builder.define(DATA_RESONANCE, 0.0f);
        builder.define(DATA_IS_BOT, false);
        builder.define(DATA_CENTER_ROLE, CENTER_ROLE_NONE);
        builder.define(DATA_CALLOUT_TEXT, "");
        builder.define(DATA_CALLOUT_COLOR, 0xFFFFE066);
        builder.define(DATA_REACT_COOLDOWN, 0);
        builder.define(DATA_REACT_MAX_COOLDOWN, 16);
        builder.define(DATA_TIMING_STATE, TIMING_NONE);
        builder.define(DATA_BALANCE_MODE, 0);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide) {
            int st = getSpinState();
            boolean stopped = st == STATE_STOP || st == STATE_BURST;
            if (isAiBot()) {
                if (!stopped) {
                    player.displayClientMessage(
                            Component.literal("You can't grab an opponent's spinning Beyblade mid-battle!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return InteractionResult.FAIL;
                }
                this.discard();
                return InteractionResult.SUCCESS;
            }
            // Prevent stealing another Blader's actively spinning or bursted Beyblade!
            if (getOwnerUuid() != null && !isOwnedBy(player.getUUID()) && !player.isCreative()) {
                player.displayClientMessage(
                        Component.literal("You can't grab " + ownerName + "'s Beyblade!").withStyle(ChatFormatting.RED),
                        true
                );
                return InteractionResult.FAIL;
            }
            returnToOwnerOrDrop(player);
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
        // Prevent chat spam from autonomous NPC-vs-NPC arena battles unless a real player is fighting in this stadium!
        if (isAiBot()) {
            BlockPos stPos = findNearbyStadium();
            if (stPos != null) {
                boolean hasPlayerBey = findActiveBeysInStadium(stPos).stream().anyMatch(b -> !b.isAiBot());
                if (!hasPlayerBey) {
                    return;
                }
            }
        }
        AABB box = this.getBoundingBox().inflate(14.0);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, box)) {
            player.displayClientMessage(message, false);
        }
    }

    private List<BeybladeEntity> findActiveBeysInStadium(BlockPos stadiumPos) {
        if (stadiumPos == null) {
            return List.of();
        }
        return this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                BeystadiumBlock.getArenaBox(this.level(), stadiumPos),
                b -> b.isAlive() && b.getSpinState() != STATE_BURST && b.getSpinState() != STATE_STOP
        );
    }

    private BeybladeEntity findActiveOpponentInStadium(BlockPos stadiumPos) {
        if (stadiumPos == null) {
            return null;
        }
        List<BeybladeEntity> others = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                BeystadiumBlock.getArenaBox(this.level(), stadiumPos),
                b -> b != this && b.isAlive() && b.getSpinState() != STATE_BURST && b.getSpinState() != STATE_STOP
        );
        BeybladeEntity nearest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BeybladeEntity other : others) {
            double dSq = this.distanceToSqr(other);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                nearest = other;
            }
        }
        return nearest;
    }

    private BeybladeEntity findCenterKingOrNearestOpponent(BlockPos stadiumPos) {
        if (stadiumPos != null && this.level().getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe) {
            UUID kingUuid = stBe.getCenterKingUuid();
            if (kingUuid != null && !kingUuid.equals(this.getUUID())) {
                for (BeybladeEntity b : findActiveBeysInStadium(stadiumPos)) {
                    if (kingUuid.equals(b.getUUID())) {
                        return b;
                    }
                }
            }
        }
        return findActiveOpponentInStadium(stadiumPos);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            spawnAnimeAuraTrail();
            return;
        }

        int state = getSpinState();
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        BlockPos stadiumPos = findNearbyStadium();
        BeystadiumBlock.StadiumMode mode = getStadiumMode(stadiumPos);

        // Safety net: never lose a Beyblade to the void or an infinite stuck spin
        if (this.getY() < this.level().getMinBuildHeight() - 4 || this.spinTicks > 3600) {
            returnToOwnerOrDrop(null);
            return;
        }

        Vec3 vel = this.getDeltaMovement().add(0.0, -0.055, 0.0);
        if (this.onGround()) {
            double friction = (state == STATE_STOP || state == STATE_BURST) ? 0.65 : (stadiumPos != null ? 0.976 : 0.94);
            vel = new Vec3(vel.x * friction, Math.max(0.0, vel.y), vel.z * friction);
        }

        if (state == STATE_BURST || state == STATE_STOP) {
            stoppedTicks++;
            if (this.calloutTicks > 0) {
                this.calloutTicks--;
                if (this.calloutTicks == 0) {
                    this.entityData.set(DATA_CALLOUT_TEXT, "");
                }
            }
            if (stadiumPos != null) {
                double d = Math.hypot(this.getX() - (stadiumPos.getX() + 0.5), this.getZ() - (stadiumPos.getZ() + 0.5));
                double floorY = stadiumPos.getY() + BeystadiumBlock.getBowlFloorY(this.level(), stadiumPos, d);
                if (this.getY() <= floorY + 0.14 && vel.y <= 0.05) {
                    this.setPos(this.getX(), floorY, this.getZ());
                    vel = new Vec3(vel.x * 0.72, 0.0, vel.z * 0.72);
                    this.setOnGround(true);
                }
            }
            this.setDeltaMovement(vel);
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (state == STATE_BURST && this.level() instanceof ServerLevel sl) {
                // Mid-air flying-part sparks & double stadium-floor metallic clatter synced to burst_split keyframes
                if (stoppedTicks <= 10 && stoppedTicks % 2 == 0) {
                    double spread = 0.18 + stoppedTicks * 0.06;
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.35 + stoppedTicks * 0.04, this.getZ(), 6, spread, 0.18, spread, 0.08);
                    sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.25, this.getZ(), 3, spread, 0.12, spread, 0.04);
                } else if (stoppedTicks == 16) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 0.55f, 1.65f);
                    sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.12, this.getZ(), 8, 0.45, 0.05, 0.45, 0.06);
                } else if (stoppedTicks == 24) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 0.42f, 1.90f);
                }
            }
            // Hold 2.4s on Burst Finish so the full 3-part explosion & clatter play out before returning parts; 1.5s for Stop
            int holdTicks = state == STATE_BURST ? 48 : 30;
            if (stoppedTicks >= holdTicks) {
                returnToOwnerOrDrop(null);
            }
            return;
        }

        // Dramatic 2-tick anime Hit-Stop freeze on heavy Special Move / Clash Lock / Guard Crush impacts!
        if (this.hitStopTicks > 0) {
            this.hitStopTicks--;
            return;
        }

        // Authoritative once-per-tick King of Center Stage resolution (strictly ONE Beyblade can hold Center Stage!)
        if (stadiumPos != null && this.level().getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe) {
            stBe.resolveCenterStage(this.level(), findActiveBeysInStadium(stadiumPos));
        } else {
            setCenterRole(CENTER_ROLE_NONE);
        }

        // King of Center Stage enjoys spin conservation & balance recovery; tuned for thrilling 35-75s anime duels!
        BeybladeCatalog.BeybladeType effType = getEffectiveType();
        boolean holdingCenter = isCenterKing();
        float drainRate;
        if (holdingCenter) {
            drainRate = effType == BeybladeCatalog.BeybladeType.STAMINA ? 0.56f
                    : (effType == BeybladeCatalog.BeybladeType.DEFENSE ? 0.62f : 0.68f);
        } else {
            drainRate = effType == BeybladeCatalog.BeybladeType.STAMINA ? 0.64f : 0.76f;
        }
        float stamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - drainRate);
        this.entityData.set(DATA_STAMINA, stamina);
        this.spinTicks++;

        // Smooth Defense Shield / Balance recovery scaled directly by effective Defense (+ Center King bonus)
        float shieldRegen = 0.18f + effectiveDefense() * 0.042f
                + (holdingCenter ? 0.22f : 0.0f);
        float curShield = this.entityData.get(DATA_DEFENSE_SHIELD);
        if (curShield < 100.0f) {
            this.entityData.set(DATA_DEFENSE_SHIELD, Math.min(100.0f, curShield + shieldRegen));
        }

        if (this.calloutTicks > 0) {
            this.calloutTicks--;
            if (this.calloutTicks == 0) {
                this.entityData.set(DATA_CALLOUT_TEXT, "");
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
        if (defendJustTicks > 0) {
            defendJustTicks--;
        }
        if (windupTicks > 0) {
            windupTicks--;
        }
        if (staggerTicks > 0) {
            staggerTicks--;
        }
        int cd = this.entityData.get(DATA_CMD_COOLDOWN);
        if (cd > 0) {
            this.entityData.set(DATA_CMD_COOLDOWN, cd - 1);
        }
        int rcd = this.entityData.get(DATA_REACT_COOLDOWN);
        if (rcd > 0) {
            this.entityData.set(DATA_REACT_COOLDOWN, rcd - 1);
        }
        int activeCmd = this.entityData.get(DATA_ACTIVE_CMD);
        if (commandTicks > 0) {
            if (windupTicks == 0) {
                skillElapsedTicks++;
            }
            commandTicks--;
            if (commandTicks == 0) {
                this.entityData.set(DATA_ACTIVE_CMD, 0);
                this.entityData.set(DATA_ACTIVE_SKILL, -1);
                this.activeSkill = null;
                this.awakenedStrikeActive = false;
                this.skillElapsedTicks = 0;
                this.windupTicks = 0;
                activeCmd = 0;
            }
        }

        // Sync live real-time timing state to client for crisp visual timing windows!
        int liveTiming = TIMING_NONE;
        if (stadiumPos != null && knockbackTicks > 0) {
            double dCur = Math.hypot(this.getX() - (stadiumPos.getX() + 0.5), this.getZ() - (stadiumPos.getZ() + 0.5));
            float hpRat = this.entityData.get(DATA_HEALTH) / Math.max(1.0f, this.maxHealth);
            float staRat = this.entityData.get(DATA_STAMINA) / Math.max(1.0f, this.maxStamina);
            boolean vulnerableToRingOut = hpRat <= 0.48f || staRat <= 0.40f || this.entityData.get(DATA_DEFENSE_SHIELD) <= 18.0f;
            if (vulnerableToRingOut && dCur > BeystadiumBlock.getInnerDishRadius(this.level(), stadiumPos) * 0.64) {
                liveTiming = TIMING_RIDGE_DANGER;
            }
        }
        if (liveTiming == TIMING_NONE) {
            if (staggerTicks > 0) {
                liveTiming = TIMING_STAGGER;
            } else if (windupTicks > 0 && activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                liveTiming = TIMING_WINDUP;
            } else if (defendJustTicks > 0 && activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                liveTiming = TIMING_JUST_GUARD;
            }
        }
        if (this.entityData.get(DATA_TIMING_STATE) != liveTiming) {
            this.entityData.set(DATA_TIMING_STATE, liveTiming);
        }

        // Reactive WBBA AI Bot brain for solo 1v1 PvP sparring!
        if (isAiBot() && stadiumPos != null && mode == BeystadiumBlock.StadiumMode.PVP) {
            tickAiBotBrain(stadiumPos, spec);
        }

        float spinRatio = maxStamina > 0.0f ? Math.min(1.0f, stamina / maxStamina) : 0.0f;

        // Authentic concave Beystadium orbital physics:
        //   - Smooth bounded orbital speed driven by live RPM (spinRatio) & launch timing grade
        //   - Flower-pattern radial sweep for Attack types at high RPM; spirals into center pit as stamina drains
        //   - Banked Tornado Ridge containment during normal spin (NO self-ring-out!)
        //   - Ring-Out Pockets trigger ONLY when knocked back hard from a real clash!
        if (stadiumPos != null) {
            double innerDishRadius = BeystadiumBlock.getInnerDishRadius(this.level(), stadiumPos);
            double cx = stadiumPos.getX() + 0.5;
            double cz = stadiumPos.getZ() + 0.5;
            double dx = this.getX() - cx;
            double dz = this.getZ() - cz;
            double dist = Math.hypot(dx, dz);
            double floorY = stadiumPos.getY() + BeystadiumBlock.getBowlFloorY(this.level(), stadiumPos, dist);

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
                if (activeCmd == BeybladeCommandPayload.CMD_ATTACK && this.windupTicks > 0) {
                    // Brief 5-tick readable coil-up telegraph before launching the strike!
                    vel = new Vec3(tx * 0.14 - rx * 0.03, vel.y, tz * 0.14 - rz * 0.03);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.22, this.getZ(), 4, 0.16, 0.06, 0.16, 0.05);
                    }
                } else if (activeCmd == BeybladeCommandPayload.CMD_ATTACK && this.activeSkill != null) {
                    // Execute authentic multi-phase anime attack trajectory!
                    vel = applyAnimeSkillTrajectory(this.activeSkill, stadiumPos, vel, cx, cz, dx, dz, dist, rx, rz, tx, tz, spinSign);
                } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND && this.activeSkill != null) {
                    // Execute authentic anime Defense Skill movement (center-lock anchor, roller barrier, armor shockwave, emperor drift!)
                    vel = applyDefenseSkillTrajectory(this.activeSkill, stadiumPos, vel, dist, rx, rz, tx, tz);
                } else if (effType == BeybladeCatalog.BeybladeType.DEFENSE) {
                    // Defense-Type (or Balance in Defense Mode): Only 1 Beyblade can hold Center Stage!
                    // If Center is vacant or owned by us -> lock dead center; if another Bey owns Center -> orbit Contender Ring & charge to STEAL!
                    boolean counterPatrol = isCounterDefenseStyle(spec.id());
                    boolean contender = isCenterContender();
                    double targetRadius;
                    if (contender) {
                        targetRadius = Math.min(innerDishRadius * 0.44, 1.32) + 0.18 * spinRatio;
                    } else {
                        targetRadius = counterPatrol ? (0.30 + 0.22 * spinRatio) : (0.10 + 0.16 * spinRatio);
                    }
                    double maxOrbit = (contender ? 0.125 : (counterPatrol ? 0.105 : 0.068)) + effectiveSpeed() * 0.008;
                    double targetTan = maxOrbit * (0.25 + 0.75 * Math.sqrt(spinRatio));

                    if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                        targetRadius = contender ? 0.92 : 0.14;
                        targetTan *= 0.45;
                    } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                        targetRadius = Math.min(innerDishRadius - 0.55, innerDishRadius * 0.62);
                        targetTan *= 1.80;
                    }

                    vTan += (targetTan - vTan) * 0.18;
                    double radialPull = (targetRadius - dist) * (activeCmd == BeybladeCommandPayload.CMD_DEFEND ? 0.11 : 0.072);
                    vRad = vRad * 0.80 + radialPull;
                    vRad = Math.max(-0.20, Math.min(0.20, vRad));
                    vel = new Vec3(rx * vRad + tx * vTan, vel.y, rz * vRad + tz * vTan);

                    // Contender Center-Steal Rush: periodically lunge straight into the Center King to knock them off the throne!
                    if (contender && activeCmd == 0 && spinRatio > 0.18 && clashCooldown == 0
                            && ((this.spinTicks + this.getId() * 11) % 44) < 13) {
                        BeybladeEntity king = findCenterKingOrNearestOpponent(stadiumPos);
                        if (king != null) {
                            Vec3 toKing = new Vec3(king.getX() - this.getX(), 0.0, king.getZ() - this.getZ());
                            double kDist = toKing.length();
                            if (kDist > 0.25) {
                                double lunge = 0.036 + spec.weight() * 0.0022;
                                vel = vel.add(toKing.x / kDist * lunge, 0.0, toKing.z / kDist * lunge);
                            }
                        }
                    } else if (!contender && counterPatrol && activeCmd == 0 && spinRatio > 0.22 && clashCooldown == 0) {
                        // Counter-defense types (Forneus, Phoenix, Quetzalcoatl) snap to intercept close attackers while guarding center!
                        BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
                        if (foe != null) {
                            double foeFromCenter = Math.hypot(foe.getX() - cx, foe.getZ() - cz);
                            if (foeFromCenter < 1.85) {
                                Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ());
                                double foeDist = toFoe.length();
                                if (foeDist > 0.35) {
                                    vel = vel.add(toFoe.x / foeDist * 0.015, 0.0, toFoe.z / foeDist * 0.015);
                                }
                            }
                        }
                    }
                } else if (effType == BeybladeCatalog.BeybladeType.STAMINA) {
                    // Stamina-Type (or Balance in Stamina Mode): Smooth Center Stage holder OR Contender Ring spin-steal challenger!
                    boolean contender = isCenterContender();
                    double maxOrbit = ((contender ? 0.130 : 0.110) + effectiveSpeed() * 0.009) * Math.max(0.80, Math.min(1.25, launchGradeScale));
                    double targetTan = maxOrbit * (0.22 + 0.78 * Math.sqrt(spinRatio));
                    double targetRadius = contender
                            ? (Math.min(innerDishRadius * 0.46, 1.38) + 0.22 * spinRatio)
                            : (0.26 + 0.28 * spinRatio);

                    if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                        targetRadius = contender ? 0.96 : 0.24;
                        targetTan *= 0.65;
                    } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                        targetRadius = Math.min(innerDishRadius - 0.50, innerDishRadius * 0.68);
                        targetTan *= 1.65;
                    }

                    vTan += (targetTan - vTan) * 0.17;
                    double radialPull = (targetRadius - dist) * 0.055;
                    vRad = vRad * 0.84 + radialPull;
                    vRad = Math.max(-0.18, Math.min(0.18, vRad));
                    vel = new Vec3(rx * vRad + tx * vTan, vel.y, rz * vRad + tz * vTan);

                    // Stamina contender periodically dives in to spin-steal & bump the Center King off the spot!
                    if (contender && activeCmd == 0 && spinRatio > 0.16 && clashCooldown == 0
                            && ((this.spinTicks + this.getId() * 13) % 48) < 13) {
                        BeybladeEntity king = findCenterKingOrNearestOpponent(stadiumPos);
                        if (king != null) {
                            Vec3 toKing = new Vec3(king.getX() - this.getX(), 0.0, king.getZ() - this.getZ());
                            double kDist = toKing.length();
                            if (kDist > 0.25) {
                                double lunge = 0.032 + spec.speed() * 0.0018;
                                vel = vel.add(toKing.x / kDist * lunge, 0.0, toKing.z / kDist * lunge);
                            }
                        }
                    }
                } else {
                    // Desired orbital speed & Attack-type (or Balance in Attack Mode) flower-pattern target radius!
                    double maxOrbit = (0.140 + effectiveSpeed() * 0.012) * Math.max(0.75, Math.min(1.30, launchGradeScale));
                    double targetTan = maxOrbit * (0.18 + 0.82 * Math.sqrt(spinRatio));

                    double baseRadius = innerDishRadius * (0.10 + 0.62 * spinRatio);
                    double flowerWave = spinRatio > 0.28
                            ? Math.sin(this.spinTicks * (0.10 + spec.speed() * 0.008)) * (innerDishRadius * 0.21 * spinRatio)
                            : 0.0;
                    double targetRadius = Math.max(0.12, Math.min(innerDishRadius - 0.35, baseRadius + flowerWave));

                    if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                        targetRadius = 0.45;
                        targetTan *= 0.55;
                    } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                        targetRadius = Math.min(innerDishRadius - 0.48, innerDishRadius * 0.72);
                        targetTan *= 1.65;
                    }

                    vTan += (targetTan - vTan) * 0.16;
                    double radialPull = (targetRadius - dist) * (activeCmd == BeybladeCommandPayload.CMD_DEFEND ? 0.065 : 0.032);
                    vRad = vRad * 0.86 + radialPull;
                    vRad = Math.max(-0.18, Math.min(0.18, vRad));
                    vel = new Vec3(rx * vRad + tx * vTan, vel.y, rz * vRad + tz * vTan);

                    if (activeCmd != BeybladeCommandPayload.CMD_DEFEND && activeCmd != BeybladeCommandPayload.CMD_EVADE && spinRatio > 0.18 && clashCooldown == 0) {
                        BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
                        if (foe != null) {
                            Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ());
                            double foeDist = toFoe.length();
                            if (foeDist > 0.35 && foeDist < innerDishRadius * 2.0) {
                                // Active anime clash magnetism: Attack Beys aggressively dive in for continuous high-speed clashes!
                                double divePulse = ((this.spinTicks + this.getId() * 7) % 36) < 16 ? 1.85 : 1.0;
                                double hunt = (0.018 + effectiveSpeed() * 0.0014 + effectiveAttack() * 0.0008) * divePulse;
                                vel = vel.add(toFoe.x / foeDist * hunt, 0.0, toFoe.z / foeDist * hunt);
                            }
                        }
                    }
                }

                // Active command trail particles
                if (activeCmd == BeybladeCommandPayload.CMD_DEFEND && this.spinTicks % 4 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.16, this.getZ(), 2, 0.20, 0.03, 0.20, 0.01);
                } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE && this.spinTicks % 3 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.12, this.getZ(), 2, 0.12, 0.04, 0.12, 0.02);
                }

                // Subtle Tornado Ridge friction sparks during a high-RPM PERFECT launch
                if (launchGradeScale >= 1.3f && spinRatio > 0.65 && dist > innerDishRadius * 0.66 && this.spinTicks % 6 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.08, this.getZ(), 1, 0.05, 0.02, 0.05, 0.02);
                }
            } else {
                // During clash knockback, apply concave gravity inward while letting heavy hits threaten the Ring-Out Pockets
                double bowlPull = 0.014 * (dist / innerDishRadius);
                vel = vel.add(-rx * bowlPull, 0.0, -rz * bowlPull);
                // Rim-scrape danger sparks when knocked near the Ring-Out Pocket edge!
                if (dist > innerDishRadius * 0.77 && this.spinTicks % 2 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.08, this.getZ(), 2, 0.08, 0.02, 0.08, 0.04);
                }
            }

            double wallRadius = innerDishRadius - 0.08;
            if (dist >= wallRadius) {
                double outward = vel.x * rx + vel.z * rz;
                float curHpRatio = this.entityData.get(DATA_HEALTH) / Math.max(1.0f, this.maxHealth);
                float wallShield = this.entityData.get(DATA_DEFENSE_SHIELD);
                // ZERO cheap 1-shot Ring-Outs! Ring-Out Finish ONLY triggers after real battle wear (<=48% HP, <=40% Stamina, or broken Shield <=18%)
                // AND a truly massive outward blast (>0.34) directly into a Ring-Out Pocket!
                boolean ringOutVulnerable = curHpRatio <= 0.48f || spinRatio <= 0.40f || wallShield <= 18.0f;
                boolean knockedOutIntoPocket = knockbackTicks > 0
                        && ringOutVulnerable
                        && outward > 0.34
                        && BeystadiumBlock.isInRingOutPocket(this.level(), stadiumPos, dx, dz);

                if (knockedOutIntoPocket) {
                    this.entityData.set(DATA_SPIN_STATE, STATE_STOP);
                    this.entityData.set(DATA_STAMINA, 0.0f);
                    this.stoppedTicks = 0;
                    this.setDeltaMovement(Vec3.ZERO);
                    showMoveCallout("💥 RING-OUT FINISH!!", 0xFFFF5555, 34);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 12, 0.14, 0.1, 0.14, 0.04);
                        sl.playSound(null, this.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.8f, 0.65f);
                    }
                    announceFinish(mode, stadiumPos, "RING-OUT FINISH", 1, ChatFormatting.RED);
                    return;
                } else {
                    // Dramatic Anime RIM REBOUND when blasted hard into the outer wall while still healthy!
                    if (knockbackTicks > 0 && outward > 0.24) {
                        float rimHpDmg = 18.0f;
                        float nextHp = Math.max(1.0f, this.entityData.get(DATA_HEALTH) - rimHpDmg);
                        this.entityData.set(DATA_HEALTH, nextHp);
                        this.entityData.set(DATA_DEFENSE_SHIELD, Math.max(0.0f, wallShield - 14.0f));
                        this.entityData.set(DATA_STAMINA, Math.max(5.0f, this.entityData.get(DATA_STAMINA) - 18.0f));
                        syncBurstClicksFromHealth(spec, nextHp);
                        this.knockbackTicks = Math.min(this.knockbackTicks, 5);
                        if (this.level() instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.16, this.getZ(), 10, 0.16, 0.08, 0.16, 0.06);
                            sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.18, this.getZ(), 10, 0.18, 0.08, 0.18, 0.12);
                            sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.45f, 1.55f);
                        }
                        showMoveCallout("⚡ RIM REBOUND!!", 0xFFFFAA33, 22);
                    }
                    // Smooth banked rim deflection rockets the Beyblade back across the bowl to keep clashing!
                    double bounce = knockbackTicks > 0 ? 1.65 : 1.15;
                    if (outward > 0.0) {
                        vel = new Vec3(vel.x - bounce * outward * rx + tx * 0.10, vel.y, vel.z - bounce * outward * rz + tz * 0.10);
                    }
                    this.setPos(cx + rx * (wallRadius - 0.06), this.getY(), cz + rz * (wallRadius - 0.06));
                }
            }
        } else if (this.onGround() && stamina > 40.0f && (state == STATE_SPIN || state == STATE_LAUNCH)) {
            double speed = Math.hypot(vel.x, vel.z);
            double targetSpeed = 0.09 + spec.speed() * 0.012;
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

        // Stable velocity clamping (prevents stadium rim tunneling & runaway orbital launches)
        double maxHoriz = knockbackTicks > 0 ? 0.68 : 0.56;
        double curHoriz = Math.hypot(vel.x, vel.z);
        if (curHoriz > maxHoriz) {
            double s = maxHoriz / curHoriz;
            vel = new Vec3(vel.x * s, vel.y, vel.z * s);
        }
        if (stadiumPos != null && this.getY() > stadiumPos.getY() + 1.35 && vel.y > 0.0) {
            vel = new Vec3(vel.x, 0.0, vel.z);
        }

        // Anti-overlap separation so two spinning Beyblades (e.g. Defense center duels) never clip inside each other
        if (stadiumPos != null && stamina > 0.0f) {
            vel = applyAntiOverlapSeparation(vel);
        }

        this.setDeltaMovement(vel);
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.horizontalCollision && stadiumPos == null) {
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

    private boolean isSimultaneousRingOut(BlockPos stadiumPos) {
        if (stadiumPos == null || this.knockbackTicks <= 0) {
            return false;
        }
        double innerR = BeystadiumBlock.getInnerDishRadius(this.level(), stadiumPos);
        double dx = this.getX() - (stadiumPos.getX() + 0.5);
        double dz = this.getZ() - (stadiumPos.getZ() + 0.5);
        double dist = Math.hypot(dx, dz);
        if (dist < innerR * 0.72) {
            return false;
        }
        Vec3 v = this.getDeltaMovement();
        double outward = (v.x * dx + v.z * dz) / Math.max(0.05, dist);
        float hpRat = this.entityData.get(DATA_HEALTH) / Math.max(1.0f, this.maxHealth);
        float staRat = this.entityData.get(DATA_STAMINA) / Math.max(1.0f, this.maxStamina);
        boolean vuln = hpRat <= 0.48f || staRat <= 0.40f || this.entityData.get(DATA_DEFENSE_SHIELD) <= 18.0f;
        return vuln && outward > 0.28 && BeystadiumBlock.isInRingOutPocket(this.level(), stadiumPos, dx, dz);
    }

    private void announceTie(
            BeystadiumBlock.StadiumMode mode,
            BlockPos stadiumPos,
            BeybladeEntity rival,
            String tieReason
    ) {
        String labelA = this.ownerName + "'s " + this.getSpec().displayName();
        String labelB = rival != null ? (rival.ownerName + "'s " + rival.getSpec().displayName()) : "Opponent";

        this.showMoveCallout("⚖ " + tieReason + " — TIE!!", 0xFFFFE044, 46);
        if (rival != null) {
            rival.showMoveCallout("⚖ " + tieReason + " — TIE!!", 0xFFFFE044, 46);
        }

        if (this.level() instanceof ServerLevel sl) {
            double mx = rival != null ? (this.getX() + rival.getX()) * 0.5 : this.getX();
            double my = this.getY() + 0.30;
            double mz = rival != null ? (this.getZ() + rival.getZ()) * 0.5 : this.getZ();
            spawnClashShockwaveRing(sl, mx, my, mz, 0.72, true);
            sl.sendParticles(ParticleTypes.FLASH, mx, my + 0.1, mz, 1, 0, 0, 0, 0);
            sl.playSound(null, this.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.95f, 1.15f);
            sl.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.55f, 1.45f);
        }

        if (mode != BeystadiumBlock.StadiumMode.PVP) {
            return;
        }
        BeystadiumBlock stadium = BeystadiumBlock.getStadiumAt(this.level(), stadiumPos);
        boolean isBrawl = stadium != null && stadium.isBrawlArena();
        List<BeybladeEntity> remaining = findActiveBeysInStadium(stadiumPos).stream()
                .filter(b -> b != this && b != rival)
                .toList();

        if (isBrawl && remaining.size() >= 2) {
            announceNearby(Component.literal(
                    "[BRAWL] ⚖ " + tieReason + "! " + labelA + " & " + labelB
                            + " eliminated SIMULTANEOUSLY! (" + remaining.size() + " Bladers remain!)"
            ).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
            return;
        }
        if (isBrawl && remaining.size() == 1) {
            BeybladeEntity champ = remaining.getFirst();
            String champLabel = champ.getOwnerName() + "'s " + champ.getSpec().displayName();
            announceNearby(Component.literal(
                    "[BRAWL] ⚖ " + tieReason + "! Both " + labelA + " & " + labelB + " are OUT!"
            ).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
            announceNearby(Component.literal(
                    "🏆 BRAWL CHAMPION: " + champLabel + " IS THE LAST BLADER STANDING!!"
            ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            if (stadiumPos != null && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, stadiumPos.getX() + 0.5, stadiumPos.getY() + 1.0, stadiumPos.getZ() + 0.5, 50, 1.8, 0.7, 1.8, 0.22);
                sl.playSound(null, stadiumPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
            champ.finishAfterVictory();
            return;
        }

        announceNearby(Component.literal(
                (isBrawl ? "[BRAWL] " : "[PVP] ") + "⚖ SIMULTANEOUS FINISH (" + tieReason + ") — DRAW / TIE! "
                        + labelA + " vs " + labelB + " (0 pts — REMATCH!)"
        ).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        if (!isBrawl && stadiumPos != null && this.level().getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe) {
            String scoreLine = stBe.recordTie(this.ownerName, rival != null ? rival.ownerName : "Blader 2");
            announceNearby(Component.literal("▸ " + scoreLine).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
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
            if (stadiumPos != null && this.level().getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe
                    && stBe.wasRoundRecentlyResolved(this.level())) {
                return;
            }
            BeystadiumBlock stadium = BeystadiumBlock.getStadiumAt(this.level(), stadiumPos);
            boolean isBrawl = stadium != null && stadium.isBrawlArena();
            List<BeybladeEntity> remaining = findActiveBeysInStadium(stadiumPos).stream()
                    .filter(b -> b != this)
                    .toList();

            // Multi-Blader Brawl: eliminate one by one until ONLY 1 Brawl Champion stands!
            if (remaining.size() > 1) {
                String killerLabel = lastAttackerLabel != null ? lastAttackerLabel : "The Arena";
                announceNearby(Component.literal(
                        "[BRAWL] " + finishTitle + "! " + selfLabel + " ELIMINATED by " + killerLabel
                                + "! (" + remaining.size() + " Bladers remain!)"
                ).withStyle(color, ChatFormatting.BOLD));
                if (lastAttackerOwner != null) {
                    for (BeybladeEntity b : remaining) {
                        if (lastAttackerOwner.equals(b.getOwnerName())) {
                            b.addResonance(25.0f);
                            break;
                        }
                    }
                }
                return;
            }

            BeybladeEntity winner = remaining.isEmpty() ? null : remaining.getFirst();

            // Simultaneous Finish / TIE detection: if the last rival is also spinning out or flying into a pocket at the same instant -> DRAW!
            if (winner != null && "SURVIVOR FINISH".equals(finishTitle) && winner.getStamina() <= 10.0f) {
                winner.entityData.set(DATA_SPIN_STATE, STATE_STOP);
                winner.entityData.set(DATA_STAMINA, 0.0f);
                winner.stoppedTicks = 0;
                winner.setDeltaMovement(Vec3.ZERO);
                announceTie(mode, stadiumPos, winner, "SIMULTANEOUS SPIN-OUT");
                return;
            }
            if (winner != null && "RING-OUT FINISH".equals(finishTitle) && winner.isSimultaneousRingOut(stadiumPos)) {
                winner.entityData.set(DATA_SPIN_STATE, STATE_STOP);
                winner.entityData.set(DATA_STAMINA, 0.0f);
                winner.stoppedTicks = 0;
                winner.setDeltaMovement(Vec3.ZERO);
                announceTie(mode, stadiumPos, winner, "DOUBLE RING-OUT");
                return;
            }
            String winnerLabel = winner != null
                    ? winner.getOwnerName() + "'s " + winner.getSpec().displayName()
                    : (lastAttackerLabel != null ? lastAttackerLabel : "Opponent");
            if (isBrawl) {
                announceNearby(Component.literal(
                        "[BRAWL] " + finishTitle + "! " + winnerLabel + " knocked out " + selfLabel + "!"
                ).withStyle(color, ChatFormatting.BOLD));
                announceNearby(Component.literal(
                        "🏆 BRAWL CHAMPION: " + winnerLabel + " IS THE LAST BLADER STANDING!!"
                ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                if (stadiumPos != null && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, stadiumPos.getX() + 0.5, stadiumPos.getY() + 1.0, stadiumPos.getZ() + 0.5, 50, 1.8, 0.7, 1.8, 0.22);
                    sl.playSound(null, stadiumPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
                }
            } else {
                announceNearby(Component.literal(
                        "[PVP] " + finishTitle + " (+" + points + " pt" + (points > 1 ? "s" : "") + ")! "
                                + winnerLabel + " defeats " + selfLabel + "!"
                ).withStyle(color, ChatFormatting.BOLD));
                if (stadiumPos != null && (winner != null || lastAttackerOwner != null)
                        && this.level().getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe) {
                    String winPlayer = winner != null ? winner.getOwnerName() : lastAttackerOwner;
                    BeystadiumBlockEntity.MatchScoreResult res = stBe.recordRoundWin(winPlayer, this.ownerName, points);
                    announceNearby(Component.literal(
                            (res.matchWon() ? "🏆 " : "▸ ") + res.summary()
                    ).withStyle(res.matchWon() ? ChatFormatting.GOLD : ChatFormatting.YELLOW, ChatFormatting.BOLD));
                    if (res.matchWon() && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, stadiumPos.getX() + 0.5, stadiumPos.getY() + 0.9, stadiumPos.getZ() + 0.5, 40, 1.2, 0.6, 1.2, 0.2);
                        sl.playSound(null, stadiumPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
                    }
                }
            }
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
        // Pick the nearest colliding Beyblade deterministically (important in 6-Player Brawl pileups!)
        BeybladeEntity foe = others.getFirst();
        double bestDistSq = this.distanceToSqr(foe);
        for (int i = 1; i < others.size(); i++) {
            BeybladeEntity cand = others.get(i);
            double dSq = this.distanceToSqr(cand);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                foe = cand;
            }
        }
        // Real-time PERFECT EVADE prediction: dodging right as an opponent strikes drains their whiff & resets your cooldown to punish!
        if (this.evadeDodgeTicks > 0 || foe.evadeDodgeTicks > 0) {
            BeybladeEntity evader = this.evadeDodgeTicks > 0 ? this : foe;
            BeybladeEntity whiffer = evader == this ? foe : this;
            this.clashCooldown = 7;
            foe.clashCooldown = 7;

            if (whiffer.getActiveCommand() == BeybladeCommandPayload.CMD_ATTACK) {
                // Real-time JUST EVADE: whiff-staggers the attacker (1.1s Punish Window!) & resets evader's Attack Skill CD!
                whiffer.entityData.set(DATA_STAMINA, Math.max(1.0f, whiffer.entityData.get(DATA_STAMINA) - 18.0f));
                whiffer.entityData.set(DATA_ACTIVE_CMD, 0);
                whiffer.commandTicks = 0;
                whiffer.windupTicks = 0;
                whiffer.staggerTicks = 26;
                whiffer.knockbackTicks = 4;
                evader.entityData.set(DATA_CMD_COOLDOWN, evader.entityData.get(DATA_CMD_COOLDOWN) / 2);
                evader.addResonance(22.0f);
                evader.showMoveCallout("⚡ JUST EVADE!! PUNISH WINDOW OPEN!", 0xFF78FF88, 36);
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

        double selfOffense = selfCmd == BeybladeCommandPayload.CMD_ATTACK
                ? (this.activeSkill != null ? this.activeSkill.knockMult() : 1.75) : 1.0;
        double foeOffense = foeCmd == BeybladeCommandPayload.CMD_ATTACK
                ? (foe.activeSkill != null ? foe.activeSkill.knockMult() : 1.75) : 1.0;
        if (this.awakenedStrikeActive) {
            selfOffense *= 1.35;
        }
        if (foe.awakenedStrikeActive) {
            foeOffense *= 1.35;
        }
        double selfDefense = computeDefenseKnockMult(selfSpec, selfCmd, this.activeSkill);
        double foeDefense = computeDefenseKnockMult(foeSpec, foeCmd, foe.activeSkill);

        // Build Resonance on every clash!
        this.addResonance(14.0f);
        foe.addResonance(14.0f);

        // Opposite-Spin Equalization (Left-Spin vs Right-Spin transfers subtle spin energy to the slower spinner!)
        if (this.isLeftSpin() != foe.isLeftSpin()) {
            float selfRatio = this.getStamina() / Math.max(1.0f, this.maxStamina);
            float foeRatio = foe.getStamina() / Math.max(1.0f, foe.maxStamina);
            if (selfRatio + 0.08f < foeRatio) {
                this.entityData.set(DATA_STAMINA, Math.min(this.maxStamina, this.getStamina() + 7.5f));
                foe.entityData.set(DATA_STAMINA, Math.max(1.0f, foe.getStamina() - 4.0f));
            } else if (foeRatio + 0.08f < selfRatio) {
                foe.entityData.set(DATA_STAMINA, Math.min(foe.maxStamina, foe.getStamina() + 7.5f));
                this.entityData.set(DATA_STAMINA, Math.max(1.0f, this.getStamina() - 4.0f));
            }
        }

        // Spin-Steal rule for Stamina-type Attack & Defend skills
        applySpinStealIfActive(this, foe);
        applySpinStealIfActive(foe, this);

        // GUARD CRUSH: Tier-3 Ultimate or Awakened Attack shatters a depleted Defense Shield (<35%)!
        boolean selfGuardCrushed = selfCmd == BeybladeCommandPayload.CMD_DEFEND && foeCmd == BeybladeCommandPayload.CMD_ATTACK
                && this.entityData.get(DATA_DEFENSE_SHIELD) < 35.0f
                && (foe.awakenedStrikeActive || foe.getActiveSkillIndex() == 2);
        boolean foeGuardCrushed = foeCmd == BeybladeCommandPayload.CMD_DEFEND && selfCmd == BeybladeCommandPayload.CMD_ATTACK
                && foe.entityData.get(DATA_DEFENSE_SHIELD) < 35.0f
                && (this.awakenedStrikeActive || this.getActiveSkillIndex() == 2);

        if (selfGuardCrushed) {
            selfDefense = 1.25;
            this.entityData.set(DATA_DEFENSE_SHIELD, 0.0f);
            foe.addResonance(18.0f);
            this.showMoveCallout("💥 GUARD CRUSHED!!", 0xFFFF5555, 36);
            foe.showMoveCallout("💥 GUARD CRUSH!! Shattered " + this.ownerName + "'s Guard!", 0xFFFF5555, 36);
        } else if (foeGuardCrushed) {
            foeDefense = 1.25;
            foe.entityData.set(DATA_DEFENSE_SHIELD, 0.0f);
            this.addResonance(18.0f);
            foe.showMoveCallout("💥 GUARD CRUSHED!!", 0xFFFF5555, 36);
            this.showMoveCallout("💥 GUARD CRUSH!! Shattered " + foe.ownerName + "'s Guard!", 0xFFFF5555, 36);
        }

        // ANIME CLASH LOCK: Real-time live momentum contest (RPM x Attack x Weight decides the clash winner!)
        boolean clashLock = selfCmd == BeybladeCommandPayload.CMD_ATTACK && foeCmd == BeybladeCommandPayload.CMD_ATTACK;
        if (clashLock) {
            this.addResonance(16.0f);
            foe.addResonance(16.0f);
            double selfPower = (this.getStamina() / Math.max(1.0f, this.maxStamina))
                    * (selfSpec.attack() + selfSpec.weight() * 0.7) * (this.awakenedStrikeActive ? 1.35 : 1.0);
            double foePower = (foe.getStamina() / Math.max(1.0f, foe.maxStamina))
                    * (foeSpec.attack() + foeSpec.weight() * 0.7) * (foe.awakenedStrikeActive ? 1.35 : 1.0);
            if (selfPower > foePower * 1.06) {
                selfOffense *= 1.26;
                foeOffense *= 0.84;
                this.showMoveCallout("⚔ CLASH LOCK WON!! OVERPOWERED!", 0xFFFFD844, 34);
                foe.showMoveCallout("⚔ CLASH LOCK LOST!!", 0xFFFF8844, 30);
            } else if (foePower > selfPower * 1.06) {
                foeOffense *= 1.26;
                selfOffense *= 0.84;
                foe.showMoveCallout("⚔ CLASH LOCK WON!! OVERPOWERED!", 0xFFFFD844, 34);
                this.showMoveCallout("⚔ CLASH LOCK LOST!!", 0xFFFF8844, 30);
            } else {
                this.showMoveCallout("⚔ CLASH LOCK!! EVEN COLLISION!", 0xFFFFD844, 32);
                foe.showMoveCallout("⚔ CLASH LOCK!! EVEN COLLISION!", 0xFFFFD844, 32);
            }
        }

        // REAL-TIME COUNTER-HIT / PUNISH WINDOW: striking an opponent during their Attack Wind-Up or Whiff Stagger!
        boolean selfCounterHit = selfCmd == BeybladeCommandPayload.CMD_ATTACK && (foe.staggerTicks > 0 || foe.windupTicks > 0);
        boolean foeCounterHit = foeCmd == BeybladeCommandPayload.CMD_ATTACK && (this.staggerTicks > 0 || this.windupTicks > 0);
        if (selfCounterHit) {
            selfOffense *= 1.28;
            foe.staggerTicks = 0;
            foe.windupTicks = 0;
            this.addResonance(20.0f);
            this.showMoveCallout("💥 COUNTER HIT!! (+28% IMPACT)", 0xFFFFA833, 36);
        }
        if (foeCounterHit) {
            foeOffense *= 1.28;
            this.staggerTicks = 0;
            this.windupTicks = 0;
            foe.addResonance(20.0f);
            foe.showMoveCallout("💥 COUNTER HIT!! (+28% IMPACT)", 0xFFFFA833, 36);
        }

        // REAL-TIME JUST PARRY (defend pressed within 6 ticks / 0.30s before impact) vs Standard Guard!
        boolean selfCounterGuard = !selfGuardCrushed && selfCmd == BeybladeCommandPayload.CMD_DEFEND && foeCmd == BeybladeCommandPayload.CMD_ATTACK;
        boolean foeCounterGuard = !foeGuardCrushed && foeCmd == BeybladeCommandPayload.CMD_DEFEND && selfCmd == BeybladeCommandPayload.CMD_ATTACK;
        boolean selfJustParry = selfCounterGuard && this.defendJustTicks > 0;
        boolean foeJustParry = foeCounterGuard && foe.defendJustTicks > 0;

        if (selfCounterGuard) {
            selfOffense = this.activeSkill != null ? Math.max(1.85, this.activeSkill.knockMult()) : 1.85;
            if (selfJustParry) {
                selfOffense *= 1.38;
                selfDefense *= 0.25;
                foe.staggerTicks = 22;
                this.entityData.set(DATA_CMD_COOLDOWN, this.entityData.get(DATA_CMD_COOLDOWN) / 2);
                this.addResonance(26.0f);
                this.showMoveCallout("⚡ JUST PARRY!! STAGGERED OPPONENT!", 0xFF66FFFF, 38);
            } else {
                this.addResonance(16.0f);
                this.showMoveCallout("★ COUNTER GUARD! Parried " + foe.ownerName + "!", 0xFF66EEFF, 32);
            }
            if (this.awakenedStrikeActive) {
                selfOffense *= 1.28;
            }
            if (selfSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE) {
                this.entityData.set(DATA_DEFENSE_SHIELD, Math.min(100.0f, this.entityData.get(DATA_DEFENSE_SHIELD) + (selfJustParry ? 24.0f : 15.0f)));
            }
            applyDefenseParryBonus(this, foe);
        } else if (foeCounterGuard) {
            foeOffense = foe.activeSkill != null ? Math.max(1.85, foe.activeSkill.knockMult()) : 1.85;
            if (foeJustParry) {
                foeOffense *= 1.38;
                foeDefense *= 0.25;
                this.staggerTicks = 22;
                foe.entityData.set(DATA_CMD_COOLDOWN, foe.entityData.get(DATA_CMD_COOLDOWN) / 2);
                foe.addResonance(26.0f);
                foe.showMoveCallout("⚡ JUST PARRY!! STAGGERED OPPONENT!", 0xFF66FFFF, 38);
            } else {
                foe.addResonance(16.0f);
                foe.showMoveCallout("★ COUNTER GUARD! Parried " + this.ownerName + "!", 0xFF66EEFF, 32);
            }
            if (foe.awakenedStrikeActive) {
                foeOffense *= 1.28;
            }
            if (foeSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE) {
                foe.entityData.set(DATA_DEFENSE_SHIELD, Math.min(100.0f, foe.entityData.get(DATA_DEFENSE_SHIELD) + (foeJustParry ? 24.0f : 15.0f)));
            }
            applyDefenseParryBonus(foe, this);
        }

        // ATTACK FIRST-STRIKE MOMENTUM: Early high-RPM Attack hits pack +12% burst/knockback threat!
        double selfFirstStrike = (this.getEffectiveType() == BeybladeCatalog.BeybladeType.ATTACK
                && this.spinTicks <= 100
                && this.entityData.get(DATA_STAMINA) / Math.max(1.0f, this.maxStamina) > 0.78f) ? 1.12 : 1.0;
        double foeFirstStrike = (foe.getEffectiveType() == BeybladeCatalog.BeybladeType.ATTACK
                && foe.spinTicks <= 100
                && foe.entityData.get(DATA_STAMINA) / Math.max(1.0f, foe.maxStamina) > 0.78f) ? 1.12 : 1.0;

        // STAMINA PASSIVE SPIN-EQUALIZATION: Stamina types (and Balance in Stamina Mode!) siphon spin from faster opponents!
        float selfRatioNow = this.entityData.get(DATA_STAMINA) / Math.max(1.0f, this.maxStamina);
        float foeRatioNow = foe.entityData.get(DATA_STAMINA) / Math.max(1.0f, foe.maxStamina);
        boolean oppositeSpin = this.isLeftSpin() != foe.isLeftSpin();
        if (this.getEffectiveType() == BeybladeCatalog.BeybladeType.STAMINA && foeRatioNow > selfRatioNow) {
            float siphon = oppositeSpin ? 9.0f : 4.5f;
            this.entityData.set(DATA_STAMINA, Math.min(this.maxStamina, this.entityData.get(DATA_STAMINA) + siphon));
            foe.entityData.set(DATA_STAMINA, Math.max(5.0f, foe.entityData.get(DATA_STAMINA) - siphon * 0.55f));
        }
        if (foe.getEffectiveType() == BeybladeCatalog.BeybladeType.STAMINA && selfRatioNow > foeRatioNow) {
            float siphon = oppositeSpin ? 9.0f : 4.5f;
            foe.entityData.set(DATA_STAMINA, Math.min(foe.maxStamina, foe.entityData.get(DATA_STAMINA) + siphon));
            this.entityData.set(DATA_STAMINA, Math.max(5.0f, this.entityData.get(DATA_STAMINA) - siphon * 0.55f));
        }

        // CENTER-STEAL CHALLENGE MOMENTUM: Contenders challenging the Center King pack +16% shove to contest the throne!
        double selfCenterStealBoost = (this.isCenterContender() && foe.isCenterKing()) ? 1.16 : 1.0;
        double foeCenterStealBoost = (foe.isCenterContender() && this.isCenterKing()) ? 1.16 : 1.0;

        // Progressive Smash-style knockback scaling:
        // Healthy Beys (100% HP) stay tight in the bowl for rapid back-and-forth anime clashes (0.58x);
        // weakened Beys (<=40% HP) fly harder toward the Ring-Out Pockets (up to 1.18x) for thrilling finishes!
        float selfHpFrac = this.entityData.get(DATA_HEALTH) / Math.max(1.0f, this.maxHealth);
        float foeHpFrac = foe.entityData.get(DATA_HEALTH) / Math.max(1.0f, foe.maxHealth);
        double selfKbScale = 0.56 + (1.0 - selfHpFrac) * 0.64;
        double foeKbScale = 0.56 + (1.0 - foeHpFrac) * 0.64;

        double knockSelf = (0.19 + foe.effectiveAttack() * 0.024) * selfKbScale * foe.launchGradeScale * foeOffense * foeFirstStrike * foeCenterStealBoost * selfDefense
                / Math.max(0.78, 0.60 + selfSpec.weight() * 0.065 + this.effectiveDefense() * 0.055);
        double knockFoe = (0.19 + this.effectiveAttack() * 0.024) * foeKbScale * this.launchGradeScale * selfOffense * selfFirstStrike * selfCenterStealBoost * foeDefense
                / Math.max(0.78, 0.60 + foeSpec.weight() * 0.065 + foe.effectiveDefense() * 0.055);

        double selfLift = computeClashLift(foe.activeSkill, foeCmd);
        double foeLift = computeClashLift(this.activeSkill, selfCmd);

        this.setDeltaMovement(dir.scale(knockSelf).add(0.0, selfLift, 0.0));
        foe.setDeltaMovement(dir.scale(-knockFoe).add(0.0, foeLift, 0.0));
        this.knockbackTicks = (selfCmd == BeybladeCommandPayload.CMD_DEFEND && !selfGuardCrushed) ? 3 : (selfSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 12 : 20);
        foe.knockbackTicks = (foeCmd == BeybladeCommandPayload.CMD_DEFEND && !foeGuardCrushed) ? 3 : (foeSpec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 12 : 20);

        // 2-tick dramatic anime Hit-Stop freeze on massive collisions, Just Parries & Counter Hits!
        if (clashLock || selfGuardCrushed || foeGuardCrushed || selfJustParry || foeJustParry || selfCounterHit || foeCounterHit || selfOffense >= 2.0 || foeOffense >= 2.0) {
            this.hitStopTicks = 2;
            foe.hitStopTicks = 2;
        }

        this.lastAttackerOwner = foe.getOwnerName();
        this.lastAttackerLabel = foe.getOwnerName() + "'s " + foeSpec.displayName();
        foe.lastAttackerOwner = this.getOwnerName();
        foe.lastAttackerLabel = this.getOwnerName() + "'s " + selfSpec.displayName();

        int foeExtraBurst = ((foe.activeSkill != null && (foeCmd == BeybladeCommandPayload.CMD_ATTACK || foeCounterGuard)) ? foe.activeSkill.extraBurstClicks() : (foeCounterGuard ? 1 : 0))
                + (foe.awakenedStrikeActive ? 1 : 0) + (selfGuardCrushed ? 1 : 0) + (foeJustParry || foeCounterHit ? 1 : 0);
        int selfExtraBurst = ((this.activeSkill != null && (selfCmd == BeybladeCommandPayload.CMD_ATTACK || selfCounterGuard)) ? this.activeSkill.extraBurstClicks() : (selfCounterGuard ? 1 : 0))
                + (this.awakenedStrikeActive ? 1 : 0) + (foeGuardCrushed ? 1 : 0) + (selfJustParry || selfCounterHit ? 1 : 0);

        boolean selfBursted = this.applyClashImpact(foeSpec, foe.effectiveAttack(), foeCmd == BeybladeCommandPayload.CMD_ATTACK || foeCounterGuard, selfCmd == BeybladeCommandPayload.CMD_DEFEND && !selfGuardCrushed, selfJustParry, foeExtraBurst, stadiumPos, mode);
        boolean foeBursted = foe.applyClashImpact(selfSpec, this.effectiveAttack(), selfCmd == BeybladeCommandPayload.CMD_ATTACK || selfCounterGuard, foeCmd == BeybladeCommandPayload.CMD_DEFEND && !foeGuardCrushed, foeJustParry, selfExtraBurst, stadiumPos, mode);

        this.clashCooldown = 12;
        foe.clashCooldown = 12;

        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 mid = this.position().lerp(foe.position(), 0.5).add(0.0, 0.2, 0.0);
            boolean megaHit = clashLock || selfGuardCrushed || foeGuardCrushed || selfJustParry || foeJustParry
                    || selfCounterHit || foeCounterHit || this.awakenedStrikeActive || foe.awakenedStrikeActive;
            serverLevel.sendParticles(ParticleTypes.CRIT, mid.x, mid.y, mid.z, megaHit ? 22 : 12, 0.20, 0.12, 0.20, 0.16);
            if (megaHit) {
                spawnClashShockwaveRing(serverLevel, mid.x, mid.y, mid.z, clashLock ? 0.68 : 0.52, true);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, mid.x, mid.y, mid.z, 18, 0.24, 0.12, 0.24, 0.18);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.55f, 1.75f);
            } else {
                spawnClashShockwaveRing(serverLevel, mid.x, mid.y, mid.z, 0.36, false);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.48f, 1.6f);
            }
        }

        // Resolve Burst Finishes atomically so a Double Burst properly awards a SIMULTANEOUS TIE instead of double-scoring!
        if (selfBursted && foeBursted) {
            this.announceTie(mode, stadiumPos, foe, "DOUBLE BURST");
        } else if (selfBursted) {
            this.announceFinish(mode, stadiumPos, "BURST FINISH", 2, ChatFormatting.GOLD);
        } else if (foeBursted) {
            foe.announceFinish(mode, stadiumPos, "BURST FINISH", 2, ChatFormatting.GOLD);
        }
    }

    private static void spawnClashShockwaveRing(ServerLevel sl, double cx, double cy, double cz, double radius, boolean intense) {
        int points = intense ? 14 : 8;
        for (int i = 0; i < points; i++) {
            double ang = (Math.PI * 2.0 * i) / points;
            double ox = Math.cos(ang) * radius;
            double oz = Math.sin(ang) * radius;
            sl.sendParticles(
                    intense ? ((i & 1) == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FLAME) : ParticleTypes.CRIT,
                    cx + ox, cy, cz + oz,
                    1, 0.02, 0.02, 0.02, 0.04
            );
        }
        if (intense) {
            sl.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.08, cz, 6, 0.22, 0.12, 0.22, 0.10);
        }
    }

    /**
     * Multi-phase anime attack trajectory choreography inside the WBBA Beystadium.
     */
    private Vec3 applyAnimeSkillTrajectory(
            BeybladeCatalog.BeybladeSkill skill,
            BlockPos stadiumPos,
            Vec3 vel,
            double cx,
            double cz,
            double dx,
            double dz,
            double dist,
            double rx,
            double rz,
            double tx,
            double tz,
            double spinSign
    ) {
        int t = this.skillElapsedTicks;
        double speed = skill.dashSpeed();
        double innerDishRadius = BeystadiumBlock.getInnerDishRadius(this.level(), stadiumPos);
        BeybladeEntity foe = isCenterContender()
                ? findCenterKingOrNearestOpponent(stadiumPos)
                : findActiveOpponentInStadium(stadiumPos);
        Vec3 targetVec = foe != null
                ? new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ())
                : new Vec3(-rx * 0.85 + tx * 0.52, 0.0, -rz * 0.85 + tz * 0.52);
        Vec3 toTarget = targetVec.lengthSqr() > 1e-4 ? targetVec.normalize() : new Vec3(-rx, 0.0, -rz);

        switch (skill.style()) {
            case RUSH_LAUNCH -> {
                // Iconic 3-hit zig-zag star barrage snapping across the opponent at ticks 1, 7, 14!
                if (t == 7 || t == 14) {
                    double snapAngle = (t == 7 ? 0.85 : -0.70) * spinSign;
                    double cos = Math.cos(snapAngle);
                    double sin = Math.sin(snapAngle);
                    this.skillDirX = toTarget.x * cos - toTarget.z * sin;
                    this.skillDirZ = toTarget.x * sin + toTarget.z * cos;
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.16, this.getZ(), 8, 0.12, 0.06, 0.12, 0.12);
                        sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, 1.75f);
                    }
                }
                return new Vec3(this.skillDirX * speed, vel.y, this.skillDirZ * speed);
            }
            case FLASH_WHIP -> {
                // Phase 1 (ticks 1..10): Blast onto upper Tornado Ridge & whip around the rim building insane speed!
                // Phase 2 (ticks 11..22): Snap straight across the bowl like a lightning bolt into the opponent!
                if (t <= 10) {
                    double rimPull = (innerDishRadius * 0.84 - dist) * 0.16;
                    double whipTan = speed * 1.15;
                    return new Vec3(rx * rimPull + tx * whipTan, vel.y, rz * rimPull + tz * whipTan);
                } else {
                    if (t == 11) {
                        this.skillDirX = toTarget.x;
                        this.skillDirZ = toTarget.z;
                        if (this.level() instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.2, this.getZ(), 14, 0.2, 0.1, 0.2, 0.15);
                            sl.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.85f, 1.7f);
                        }
                    }
                    double bolt = speed * 1.25;
                    return new Vec3(this.skillDirX * bolt, vel.y, this.skillDirZ * bolt);
                }
            }
            case SABER_CHARGE -> {
                // Phase 1 (ticks 1..4): Coiled sword-alignment lock!
                // Phase 2 (ticks 5..14): Unstoppable dead-straight linear broadsword thrust!
                // Phase 3 (ticks 15..20): Double/Triple Impact reverse slash!
                if (t <= 4) {
                    this.skillDirX = toTarget.x;
                    this.skillDirZ = toTarget.z;
                    return new Vec3(vel.x * 0.35, vel.y, vel.z * 0.35);
                } else if (t <= 14) {
                    if (t == 5 && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.18, this.getZ(), 14, 0.2, 0.08, 0.2, 0.06);
                        sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.6f, 1.85f);
                    }
                    double thrust = speed * 1.18;
                    return new Vec3(this.skillDirX * thrust, vel.y, this.skillDirZ * thrust);
                } else {
                    if (t == 15) {
                        this.skillDirX = toTarget.x;
                        this.skillDirZ = toTarget.z;
                        if (this.level() instanceof ServerLevel sl) {
                            sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8f, 1.65f);
                        }
                    }
                    return new Vec3(this.skillDirX * speed, vel.y, this.skillDirZ * speed);
                }
            }
            case DRAGON_SPIRAL -> {
                // Phase 1 (ticks 1..11): Tightening left-spin icy vortex spiral closing in!
                // Phase 2 (ticks 12..22): Rising Metal Dragon Uppercut surge!
                if (t <= 11) {
                    double targetR = Math.max(0.55, innerDishRadius * 0.74 - t * (innerDishRadius * 0.05));
                    double rad = (targetR - dist) * 0.14;
                    double tan = speed * 0.92;
                    return new Vec3(rx * rad + tx * tan, vel.y, rz * rad + tz * tan);
                } else {
                    double lift = (t == 12) ? 0.16 : vel.y;
                    if (t == 12 && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.2, this.getZ(), 12, 0.22, 0.12, 0.22, 0.05);
                        sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.45f, 1.85f);
                    }
                    double surge = speed * 1.12;
                    return new Vec3(toTarget.x * surge, lift, toTarget.z * surge);
                }
            }
            case SCYTHE_REAP -> {
                // Wide crescent-moon flanking arc (ticks 1..10), then reverse crescent Double Strike (ticks 11..20)!
                double side = t <= 10 ? 1.0 : -1.0;
                if (t == 11 && this.level() instanceof ServerLevel sl) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85f, 1.9f);
                }
                double perpX = -toTarget.z * side;
                double perpZ = toTarget.x * side;
                double arc = (t <= 10) ? Math.cos((t / 10.0) * Math.PI) * 0.65 : Math.cos(((t - 10) / 10.0) * Math.PI) * 0.55;
                Vec3 dir = new Vec3(toTarget.x + perpX * arc, 0.0, toTarget.z + perpZ * arc).normalize();
                return new Vec3(dir.x * speed, vel.y, dir.z * speed);
            }
            case QUAKE_HOP -> {
                // Erratic multi-bounce airborne Quake-tip hop-slam (or towering Leopard Pounce!)
                double vy = vel.y;
                if (t == 8 || t == 15) {
                    vy = 0.25;
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.08, this.getZ(), 10, 0.28, 0.04, 0.28, 0.04);
                        sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5f, 1.25f);
                    }
                }
                return new Vec3(toTarget.x * (speed * 0.90), vy, toTarget.z * (speed * 0.90));
            }
            case SPRING_BOUND -> {
                // Phase 1 (ticks 1..7): Fast initial clash -> Phase 2 (8..11): Bound-blade coil back -> Phase 3 (12..20): 1.32x rebound!
                if (t <= 7) {
                    return new Vec3(toTarget.x * speed, vel.y, toTarget.z * speed);
                } else if (t <= 11) {
                    if (t == 8 && this.level() instanceof ServerLevel sl) {
                        sl.playSound(null, this.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.7f, 1.85f);
                    }
                    return new Vec3(-toTarget.x * 0.16, vel.y, -toTarget.z * 0.16);
                } else {
                    if (t == 12 && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.18, this.getZ(), 14, 0.2, 0.1, 0.2, 0.18);
                        sl.playSound(null, this.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.75f, 1.65f);
                    }
                    double rebound = speed * 1.30;
                    return new Vec3(toTarget.x * rebound, vel.y, toTarget.z * rebound);
                }
            }
            case REBOOT_SURGE -> {
                // Phase 1 (ticks 1..7): Driver retracts & drops into center pit -> Phase 2 (8..24): Awakened turbo overdrive!
                if (t <= 7) {
                    return new Vec3(-rx * 0.15 + tx * 0.10, vel.y, -rz * 0.15 + tz * 0.10);
                } else {
                    if (t == 8 && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.22, this.getZ(), 18, 0.35, 0.08, 0.35, 0.06);
                        sl.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.65f);
                    }
                    double turbo = speed * 1.15;
                    Vec3 dir = new Vec3(toTarget.x * 0.78 + tx * 0.45, 0.0, toTarget.z * 0.78 + tz * 0.45).normalize();
                    return new Vec3(dir.x * turbo, vel.y, dir.z * turbo);
                }
            }
            case METEOR_ORBIT -> {
                // High-speed elliptical comet slingshot (ticks 1..9) -> diagonal meteor dive through center (ticks 10..20)!
                if (t <= 9) {
                    double rimPull = (innerDishRadius * 0.78 - dist) * 0.15;
                    return new Vec3(rx * rimPull + tx * (speed * 1.12), vel.y, rz * rimPull + tz * (speed * 1.12));
                } else {
                    if (t == 10 && this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.22, this.getZ(), 12, 0.2, 0.1, 0.2, 0.08);
                        sl.playSound(null, this.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.7f, 1.55f);
                    }
                    double dive = speed * 1.20;
                    return new Vec3(toTarget.x * dive, vel.y, toTarget.z * dive);
                }
            }
            default -> {
                return new Vec3(toTarget.x * speed, vel.y, toTarget.z * speed);
            }
        }
    }

    private static boolean isCounterDefenseStyle(String beyId) {
        return beyId.equals("emperor_forneus_0_yard")
                || beyId.equals("revive_phoenix_10_friction")
                || beyId.equals("dead_phoenix_0_atomic")
                || beyId.equals("perfect_phoenix_0_atomic")
                || beyId.equals("quad_quetzalcoatl_jerk_press")
                || beyId.equals("draciel_shield_central_press")
                || beyId.equals("gargoyle_8_massive");
    }

    private static double computeDefenseKnockMult(
            BeybladeCatalog.BeybladeSpec spec,
            int cmd,
            BeybladeCatalog.BeybladeSkill skill
    ) {
        if (cmd == BeybladeCommandPayload.CMD_DEFEND) {
            if (skill != null) {
                return switch (skill.style()) {
                    case SUCTION_ANCHOR -> 0.08;
                    case ARMOR_BURST -> 0.12;
                    case CHAIN_FORTRESS, BAHAMUT_LOCK -> 0.14;
                    case ROLLER_PARRY, CYCLONE_WALL -> 0.18;
                    default -> 0.22;
                };
            }
            return spec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.16 : 0.22;
        }
        return spec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.68 : 1.0;
    }

    private static double computeClashLift(BeybladeCatalog.BeybladeSkill skill, int cmd) {
        if (skill == null) {
            return 0.07;
        }
        if (cmd == BeybladeCommandPayload.CMD_DEFEND && skill.style() == BeybladeCatalog.SkillStyle.CYCLONE_WALL) {
            return 0.22;
        }
        if (cmd == BeybladeCommandPayload.CMD_DEFEND && skill.style() == BeybladeCatalog.SkillStyle.ARMOR_BURST) {
            return 0.18;
        }
        if (cmd == BeybladeCommandPayload.CMD_ATTACK
                && (skill.style() == BeybladeCatalog.SkillStyle.DRAGON_SPIRAL || skill.style() == BeybladeCatalog.SkillStyle.QUAKE_HOP)) {
            return 0.16;
        }
        return 0.07;
    }

    private void tickAiBotBrain(BlockPos stadiumPos, BeybladeCatalog.BeybladeSpec spec) {
        if (this.botAiTicks > 0) {
            this.botAiTicks--;
            return;
        }
        // Occasional real-time Tornado Ridge Recovery when sliding toward a Ring-Out Pocket!
        if (getTimingState() == TIMING_RIDGE_DANGER && this.entityData.get(DATA_REACT_COOLDOWN) == 0) {
            if (this.random.nextInt(100) < 35) {
                executeBladerCommand(null, BeybladeCommandPayload.CMD_EVADE, (byte) 0);
            }
            this.botAiTicks = 14;
            return;
        }
        if (this.entityData.get(DATA_CMD_COOLDOWN) > 0) {
            return;
        }
        BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
        if (foe == null) {
            this.botAiTicks = 12;
            return;
        }
        int foeCmd = foe.getActiveCommand();
        double foeDist = Math.hypot(foe.getX() - this.getX(), foe.getZ() - this.getZ());

        // Fair, human-paced AI reaction window: bots NEVER 100% input-read players!
        if (foeCmd == BeybladeCommandPayload.CMD_ATTACK && foeDist < 2.8 && this.entityData.get(DATA_REACT_COOLDOWN) == 0) {
            int roll = this.random.nextInt(100);
            if (getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE) {
                if (roll < 38) {
                    byte slot = (byte) (this.getResonance() >= 100.0f ? 2 : this.random.nextInt(3));
                    executeBladerCommand(null, BeybladeCommandPayload.CMD_DEFEND, slot);
                }
            } else if (roll < 20) {
                executeBladerCommand(null, BeybladeCommandPayload.CMD_EVADE, (byte) 0);
            } else if (roll < 34) {
                executeBladerCommand(null, BeybladeCommandPayload.CMD_DEFEND, (byte) -1);
            } else if (roll < 46) {
                // Occasional dramatic head-on Clash Lock!
                executeBladerCommand(null, BeybladeCommandPayload.CMD_ATTACK, (byte) this.random.nextInt(3));
            }
            this.botAiTicks = 36 + this.random.nextInt(26);
            return;
        }

        // Proactive skill usage with fair 2.2s - 3.6s pacing between moves so players can read & counter!
        BeybladeCatalog.BeybladeType aiType = getEffectiveType();
        if (aiType == BeybladeCatalog.BeybladeType.DEFENSE) {
            if (isCenterContender() && this.random.nextInt(100) < 48) {
                executeBladerCommand(null, BeybladeCommandPayload.CMD_ATTACK, (byte) (spec.type().hasAttackSkills() ? this.random.nextInt(3) : 0));
                this.botAiTicks = 44 + this.random.nextInt(28);
            } else if (foeDist < 2.4 || this.getResonance() >= 100.0f) {
                byte slot = (byte) (this.getResonance() >= 100.0f ? 2 : this.random.nextInt(3));
                executeBladerCommand(null, BeybladeCommandPayload.CMD_DEFEND, slot);
                this.botAiTicks = 46 + this.random.nextInt(28);
            } else {
                this.botAiTicks = 18;
            }
        } else if (aiType == BeybladeCatalog.BeybladeType.STAMINA) {
            byte slot = (byte) (this.getResonance() >= 100.0f ? 2 : this.random.nextInt(3));
            byte cmd;
            if (isCenterContender()) {
                cmd = this.random.nextInt(100) < 65 ? BeybladeCommandPayload.CMD_ATTACK : BeybladeCommandPayload.CMD_DEFEND;
            } else {
                cmd = (foeDist < 1.6 || this.random.nextBoolean())
                        ? BeybladeCommandPayload.CMD_DEFEND
                        : BeybladeCommandPayload.CMD_ATTACK;
            }
            executeBladerCommand(null, cmd, slot);
            this.botAiTicks = 44 + this.random.nextInt(28);
        } else {
            byte slot = (byte) (this.getResonance() >= 100.0f ? 2 : this.random.nextInt(3));
            executeBladerCommand(null, BeybladeCommandPayload.CMD_ATTACK, slot);
            this.botAiTicks = 42 + this.random.nextInt(28);
        }
    }

    private Vec3 applyAntiOverlapSeparation(Vec3 vel) {
        List<BeybladeEntity> overlapping = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                this.getBoundingBox().inflate(0.22),
                other -> other != this && other.isAlive() && other.getSpinState() != STATE_BURST && other.getSpinState() != STATE_STOP
        );
        if (overlapping.isEmpty()) {
            return vel;
        }
        double addX = 0.0;
        double addZ = 0.0;
        for (BeybladeEntity other : overlapping) {
            double sx = this.getX() - other.getX();
            double sz = this.getZ() - other.getZ();
            double d = Math.hypot(sx, sz);
            // Enforce strict single-occupant Center Stage: non-kings cannot passively park on top of the Center King!
            double minSep = (other.isCenterKing() && !this.isCenterKing() && this.getActiveCommand() != BeybladeCommandPayload.CMD_ATTACK)
                    ? 0.62 : 0.46;
            if (d < minSep) {
                double nx = d > 1e-3 ? (sx / d) : Math.cos(this.getId() * 1.7 + this.spinTicks * 0.4);
                double nz = d > 1e-3 ? (sz / d) : Math.sin(this.getId() * 1.7 + this.spinTicks * 0.4);
                double push = (minSep - d) * 0.24;
                addX += nx * push;
                addZ += nz * push;
            }
        }
        return vel.add(addX, 0.0, addZ);
    }

    private void syncBurstClicksFromHealth(BeybladeCatalog.BeybladeSpec self, float health) {
        int maxLocks = self.burstResistanceClicks();
        float lostRatio = Math.max(0.0f, Math.min(1.0f, 1.0f - (health / Math.max(1.0f, this.maxHealth))));
        this.burstClicks = health <= 0.0f ? maxLocks : Math.min(maxLocks - 1, (int) Math.floor(lostRatio * maxLocks));
        this.entityData.set(DATA_BURST_CLICKS, this.burstClicks);
    }

    private void applyDefenseParryBonus(BeybladeEntity defender, BeybladeEntity attacker) {
        if (defender.activeSkill == null) {
            return;
        }
        if (defender.activeSkill.style() == BeybladeCatalog.SkillStyle.ROLLER_PARRY) {
            float bonus = Math.max(10.0f, defender.activeSkill.staminaGain() * 0.65f);
            defender.entityData.set(DATA_STAMINA, Math.min(defender.maxStamina, defender.entityData.get(DATA_STAMINA) + bonus));
            defender.entityData.set(DATA_DEFENSE_SHIELD, Math.min(100.0f, defender.entityData.get(DATA_DEFENSE_SHIELD) + 20.0f));
            attacker.entityData.set(DATA_STAMINA, Math.max(1.0f, attacker.entityData.get(DATA_STAMINA) - 10.0f));
        } else if (defender.activeSkill.style() == BeybladeCatalog.SkillStyle.ARMOR_BURST && defender.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLAME, defender.getX(), defender.getY() + 0.22, defender.getZ(), 20, 0.36, 0.10, 0.36, 0.08);
            sl.playSound(null, defender.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.55f, 1.55f);
        }
    }

    /**
     * Anime Defense Skill movement choreography inside the WBBA Beystadium (center-stage fortress, rollers, cyclone, armor shockwave, suction anchor).
     */
    private Vec3 applyDefenseSkillTrajectory(
            BeybladeCatalog.BeybladeSkill skill,
            BlockPos stadiumPos,
            Vec3 vel,
            double dist,
            double rx,
            double rz,
            double tx,
            double tz
    ) {
        int t = this.skillElapsedTicks;
        // If another Beyblade currently owns Center Stage, a Contender's Defense Skill drives to pry them off the spot!
        if (isCenterContender()) {
            BeybladeEntity king = findCenterKingOrNearestOpponent(stadiumPos);
            if (king != null && t >= 4 && t <= 14) {
                Vec3 toKing = new Vec3(king.getX() - this.getX(), 0.0, king.getZ() - this.getZ());
                double kDist = toKing.length();
                if (kDist > 0.28) {
                    return new Vec3(toKing.x / kDist * 0.22, vel.y, toKing.z / kDist * 0.22);
                }
            }
            double rad = (0.95 - dist) * 0.14;
            return new Vec3(rx * rad + tx * 0.16, vel.y, rz * rad + tz * 0.16);
        }
        return switch (skill.style()) {
            case SUCTION_ANCHOR -> {
                // Orb Egis Quest Suction dead-center lock OR Emperor Forneus tight Emperor Drift sweep!
                boolean isDrift = getBeybladeId().equals("emperor_forneus_0_yard") && t > 6;
                double targetR = isDrift ? 0.48 : 0.08;
                double rad = (targetR - dist) * 0.18;
                double tan = isDrift ? 0.22 : 0.03;
                yield new Vec3(rx * rad + tx * tan, vel.y, rz * rad + tz * tan);
            }
            case ARMOR_BURST -> {
                // Revive / Dead Phoenix: lock center (ticks 1..7) then snap an explosive Armor Crush counter toward foe (ticks 8..18)!
                if (t <= 7) {
                    double rad = (0.18 - dist) * 0.16;
                    yield new Vec3(rx * rad + tx * 0.08, vel.y, rz * rad + tz * 0.08);
                } else {
                    BeybladeEntity foe = findActiveOpponentInStadium(stadiumPos);
                    if (foe != null && Math.hypot(foe.getX() - this.getX(), foe.getZ() - this.getZ()) < 2.2) {
                        Vec3 toFoe = new Vec3(foe.getX() - this.getX(), 0.0, foe.getZ() - this.getZ()).normalize();
                        yield new Vec3(toFoe.x * 0.26, vel.y, toFoe.z * 0.26);
                    }
                    double rad = (0.28 - dist) * 0.14;
                    yield new Vec3(rx * rad + tx * 0.18, vel.y, rz * rad + tz * 0.18);
                }
            }
            case SPIN_STEAL -> {
                // Smooth aerodynamic spin-absorption orbit brushing close to siphon stamina!
                double rad = (0.48 - dist) * 0.14;
                yield new Vec3(rx * rad + tx * 0.16, vel.y, rz * rad + tz * 0.16);
            }
            case ROLLER_PARRY -> {
                // Kreis Satan / Tornado Wyvern tight smooth roller deflection orbit around center stage!
                double rad = (0.36 - dist) * 0.14;
                yield new Vec3(rx * rad + tx * 0.15, vel.y, rz * rad + tz * 0.15);
            }
            case CYCLONE_WALL -> {
                // Blast Jinnius / Shelter Regulus elevated center barrier!
                double rad = (0.22 - dist) * 0.16;
                yield new Vec3(rx * rad + tx * 0.12, vel.y, rz * rad + tz * 0.12);
            }
            default -> {
                // CHAIN_FORTRESS / BAHAMUT_LOCK: unyielding iron center-stage lock!
                double rad = (0.14 - dist) * 0.18;
                yield new Vec3(rx * rad + tx * 0.06, vel.y, rz * rad + tz * 0.06);
            }
        };
    }

    private static void applySpinStealIfActive(BeybladeEntity thief, BeybladeEntity target) {
        if (thief.activeSkill != null && thief.activeSkill.spinStealAmount() > 0.0f) {
            float mult = thief.awakenedStrikeActive ? 1.45f : 1.0f;
            float steal = thief.activeSkill.spinStealAmount() * mult;
            float targetSta = target.entityData.get(DATA_STAMINA);
            float stolen = Math.min(steal, Math.max(0.0f, targetSta - 5.0f));
            if (stolen > 0.5f) {
                target.entityData.set(DATA_STAMINA, targetSta - stolen);
                thief.entityData.set(DATA_STAMINA, Math.min(thief.maxStamina, thief.entityData.get(DATA_STAMINA) + stolen));
                thief.addResonance(8.0f);
                if (thief.level() instanceof ServerLevel sl) {
                    // Visible glowing Spin-Steal energy siphon stream flowing from target -> thief!
                    for (int i = 0; i < 8; i++) {
                        double t = i / 7.0;
                        double sx = target.getX() + (thief.getX() - target.getX()) * t;
                        double sy = target.getY() + 0.18 + Math.sin(t * Math.PI) * 0.24;
                        double sz = target.getZ() + (thief.getZ() - target.getZ()) * t;
                        sl.sendParticles((i & 1) == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.END_ROD, sx, sy, sz, 1, 0.03, 0.03, 0.03, 0.02);
                    }
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, thief.getX(), thief.getY() + 0.22, thief.getZ(), 6, 0.18, 0.10, 0.18, 0.06);
                    sl.playSound(null, thief.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65f, 1.55f);
                }
                if (stolen >= 10.0f) {
                    thief.showMoveCallout("✦ SPIN STEAL! Absorbed Stamina!", 0xFF78FF88, 30);
                }
            }
        }
    }

    /**
     * Renders smooth client-side anime-colored glowing aura ribbon trails behind every spinning Beyblade,
     * intensifying into blazing twin-color anime energy streaks during Special Moves!
     */
    private void spawnAnimeAuraTrail() {
        int st = getSpinState();
        if (st == STATE_STOP || st == STATE_BURST || st == STATE_IDLE) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        float maxSta = Math.max(1.0f, getMaxStamina());
        float ratio = Math.max(0.0f, Math.min(1.0f, getStamina() / maxSta));
        int activeCmd = getActiveCommand();
        int skillIdx = getActiveSkillIndex();

        double moved = Math.hypot(this.getX() - this.xo, this.getZ() - this.zo);
        if (moved < 0.015 && activeCmd == 0) {
            return;
        }

        Vector3f c1 = rgbToVec(spec.primaryTrailRgb());
        Vector3f c2 = rgbToVec(spec.secondaryTrailRgb());
        BeybladeCatalog.BeybladeType effType = getEffectiveType();
        int timing = getTimingState();

        // Balance types shift their secondary energy aura visibly to match their active Mode!
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
            c2 = switch (getBalanceMode()) {
                case ATTACK -> new Vector3f(1.0f, 0.30f, 0.22f);
                case DEFENSE -> new Vector3f(0.24f, 0.82f, 1.0f);
                case STAMINA -> new Vector3f(0.35f, 1.0f, 0.58f);
            };
        }

        // Real-time Timing Visual Cues directly on the spinning Beyblade!
        if (timing == TIMING_WINDUP) {
            DustParticleOptions charge = new DustParticleOptions(new Vector3f(1.0f, 0.90f, 0.32f), 1.45f);
            double a = this.tickCount * 1.45;
            this.level().addParticle(charge, this.getX() + Math.cos(a) * 0.42, this.getY() + 0.16, this.getZ() + Math.sin(a) * 0.42, 0.0, 0.03, 0.0);
            this.level().addParticle(charge, this.getX() - Math.cos(a) * 0.42, this.getY() + 0.16, this.getZ() - Math.sin(a) * 0.42, 0.0, 0.03, 0.0);
            this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.22, this.getZ(), 0.0, 0.04, 0.0);
        } else if (timing == TIMING_JUST_GUARD) {
            DustParticleOptions parry = new DustParticleOptions(new Vector3f(0.45f, 1.0f, 1.0f), 1.55f);
            double a = this.tickCount * 1.6;
            for (int i = 0; i < 4; i++) {
                double pa = a + i * (Math.PI * 0.5);
                this.level().addParticle(parry, this.getX() + Math.cos(pa) * 0.48, this.getY() + 0.18, this.getZ() + Math.sin(pa) * 0.48, 0.0, 0.02, 0.0);
            }
        } else if (timing == TIMING_STAGGER && this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.24, this.getZ(), 0.0, 0.04, 0.0);
            this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY() + 0.20, this.getZ(), 0.0, 0.05, 0.0);
        }

        // Golden King-of-Center crown ring aura spinning around the sole Center Stage holder!
        if (isCenterKing() && this.tickCount % 3 == 0) {
            DustParticleOptions goldRing = new DustParticleOptions(new Vector3f(1.0f, 0.84f, 0.22f), 1.05f);
            double a = this.tickCount * 0.65;
            this.level().addParticle(goldRing, this.getX() + Math.cos(a) * 0.44, this.getY() + 0.08, this.getZ() + Math.sin(a) * 0.44, 0.0, 0.01, 0.0);
            this.level().addParticle(goldRing, this.getX() - Math.cos(a) * 0.44, this.getY() + 0.08, this.getZ() - Math.sin(a) * 0.44, 0.0, 0.01, 0.0);
        }

        // Resonance 100% Awakening Spirit Spire: rising golden + signature helix pillar!
        if (getResonance() >= 100.0f && this.tickCount % 2 == 0) {
            double spinDir = isLeftSpin() ? -1.0 : 1.0;
            double a = this.tickCount * 0.95 * spinDir;
            double h = (this.tickCount % 12) * 0.075;
            DustParticleOptions spirit = new DustParticleOptions(c1, 1.25f);
            this.level().addParticle(spirit, this.getX() + Math.cos(a) * 0.36, this.getY() + 0.14 + h, this.getZ() + Math.sin(a) * 0.36, 0.0, 0.04, 0.0);
            this.level().addParticle(ParticleTypes.END_ROD, this.getX() - Math.cos(a) * 0.32, this.getY() + 0.18 + h * 0.85, this.getZ() - Math.sin(a) * 0.32, 0.0, 0.045, 0.0);
        }

        // Burst-Danger Warning Sparks: red/orange lock-stress sparks when HP <= 32% (final click!)
        float hpRatio = getBeyHealth() / Math.max(1.0f, getBeyMaxHealth());
        if (hpRatio <= 0.32f && this.tickCount % 3 == 0) {
            DustParticleOptions warn = new DustParticleOptions(new Vector3f(1.0f, 0.22f, 0.12f), 1.15f);
            double wa = this.tickCount * 1.3;
            this.level().addParticle(warn, this.getX() + Math.cos(wa) * 0.34, this.getY() + 0.22, this.getZ() + Math.sin(wa) * 0.34, 0.0, 0.03, 0.0);
            if (this.tickCount % 6 == 0) {
                this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.18, this.getZ(), (Math.cos(wa)) * 0.04, 0.05, (Math.sin(wa)) * 0.04);
            }
        }

        // High-RPM Driver friction sparks & directional orbital spin wisps on the stadium floor!
        if (ratio > 0.55f && moved > 0.06 && this.tickCount % 3 == 0) {
            double spinDir = isLeftSpin() ? -1.0 : 1.0;
            double sa = this.tickCount * 1.1 * spinDir;
            this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY() + 0.05, this.getZ(), -Math.cos(sa) * 0.04, 0.03, -Math.sin(sa) * 0.04);
        }

        if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
            BeybladeCatalog.BeybladeSkill curSkill = spec.getAttackSkill(Math.max(0, skillIdx));
            BeybladeCatalog.SkillStyle style = curSkill != null ? curSkill.style() : BeybladeCatalog.SkillStyle.RUSH_LAUNCH;

            // Blazing twin-color anime Special Move ribbon trail tailored to the exact move & archetype!
            float scale = skillIdx == 2 ? 1.72f : 1.35f;
            DustParticleOptions p1 = new DustParticleOptions(c1, scale);
            DustParticleOptions p2 = new DustParticleOptions(c2, scale * 0.94f);
            for (int i = 0; i < 6; i++) {
                double f = i / 6.0;
                double px = this.xo + (this.getX() - this.xo) * f;
                double py = this.yo + (this.getY() - this.yo) * f + 0.14;
                double pz = this.zo + (this.getZ() - this.zo) * f;
                this.level().addParticle((i & 1) == 0 ? p1 : p2, px, py, pz, 0.0, 0.018, 0.0);
            }
            if (style == BeybladeCatalog.SkillStyle.SPIN_STEAL) {
                // Inward-siphoning twin anime Spin-Steal vortex helix!
                double ang = this.tickCount * 1.25 * (isLeftSpin() ? -1.0 : 1.0);
                this.level().addParticle(p1, this.getX() + Math.cos(ang) * 0.46, this.getY() + 0.16, this.getZ() + Math.sin(ang) * 0.46, -Math.cos(ang) * 0.04, 0.02, -Math.sin(ang) * 0.04);
                this.level().addParticle(p2, this.getX() - Math.cos(ang) * 0.46, this.getY() + 0.16, this.getZ() - Math.sin(ang) * 0.46, Math.cos(ang) * 0.04, 0.02, Math.sin(ang) * 0.04);
                if (this.tickCount % 3 == 0) {
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.22, this.getZ(), 0.0, 0.03, 0.0);
                }
            } else if (style == BeybladeCatalog.SkillStyle.DRAGON_SPIRAL) {
                double ang = this.tickCount * 1.15;
                double h = (this.tickCount % 8) * 0.065;
                this.level().addParticle(p1, this.getX() + Math.cos(ang) * 0.38, this.getY() + 0.12 + h, this.getZ() + Math.sin(ang) * 0.38, 0.0, 0.045, 0.0);
                this.level().addParticle(p2, this.getX() - Math.cos(ang) * 0.38, this.getY() + 0.12 + h, this.getZ() - Math.sin(ang) * 0.38, 0.0, 0.045, 0.0);
                if (this.tickCount % 2 == 0) {
                    this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.24, this.getZ(), 0.0, 0.03, 0.0);
                }
            } else if (style == BeybladeCatalog.SkillStyle.SABER_CHARGE) {
                if (this.tickCount % 2 == 0) {
                    this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.18, this.getZ(), 0.0, 0.03, 0.0);
                }
                double a = this.tickCount * 0.9;
                this.level().addParticle(p2, this.getX() + Math.cos(a) * 0.32, this.getY() + 0.22, this.getZ() + Math.sin(a) * 0.32, 0.0, 0.02, 0.0);
            } else if (style == BeybladeCatalog.SkillStyle.REBOOT_SURGE) {
                double ang = this.tickCount * 1.5;
                this.level().addParticle(ParticleTypes.END_ROD, this.getX() + Math.cos(ang) * 0.42, this.getY() + 0.18, this.getZ() + Math.sin(ang) * 0.42, 0.0, 0.035, 0.0);
                this.level().addParticle(ParticleTypes.END_ROD, this.getX() - Math.cos(ang) * 0.42, this.getY() + 0.18, this.getZ() - Math.sin(ang) * 0.42, 0.0, 0.035, 0.0);
            } else if (style == BeybladeCatalog.SkillStyle.FLASH_WHIP || style == BeybladeCatalog.SkillStyle.METEOR_ORBIT) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.18, this.getZ(), 0.0, 0.025, 0.0);
                if (style == BeybladeCatalog.SkillStyle.METEOR_ORBIT && this.tickCount % 2 == 0) {
                    this.level().addParticle(ParticleTypes.FLAME, this.xo, this.yo + 0.16, this.zo, 0.0, 0.02, 0.0);
                }
            } else if (style == BeybladeCatalog.SkillStyle.QUAKE_HOP && this.tickCount % 2 == 0) {
                double a = this.tickCount * 1.3;
                this.level().addParticle(ParticleTypes.FLAME, this.getX() + Math.cos(a) * 0.40, this.getY() + 0.08, this.getZ() + Math.sin(a) * 0.40, 0.0, 0.02, 0.0);
            } else if (this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY() + 0.18, this.getZ(), 0.0, 0.04, 0.0);
            }
        } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
            // Glowing twin-color anime Defense Barrier dome/ring tailored to the active Defense or Balance Skill!
            BeybladeCatalog.BeybladeSkill curDef = spec.getDefendSkill(Math.max(0, skillIdx));
            BeybladeCatalog.SkillStyle dStyle = curDef != null ? curDef.style() : BeybladeCatalog.SkillStyle.FORTRESS;
            boolean usesOwnAura = effType == BeybladeCatalog.BeybladeType.DEFENSE || spec.type() == BeybladeCatalog.BeybladeType.BALANCE || effType == BeybladeCatalog.BeybladeType.STAMINA;
            DustParticleOptions p1 = new DustParticleOptions(usesOwnAura ? c1 : new Vector3f(0.28f, 0.85f, 1.0f), 1.35f);
            DustParticleOptions p2 = new DustParticleOptions(usesOwnAura ? c2 : new Vector3f(0.85f, 0.96f, 1.0f), 1.20f);
            double ang = this.tickCount * 1.0;
            double rad = dStyle == BeybladeCatalog.SkillStyle.ARMOR_BURST ? 0.56 : 0.44;
            int pts = dStyle == BeybladeCatalog.SkillStyle.CHAIN_FORTRESS || dStyle == BeybladeCatalog.SkillStyle.BAHAMUT_LOCK ? 4 : 3;
            for (int i = 0; i < pts; i++) {
                double a = ang + i * (Math.PI * 2.0 / pts);
                double yOff = dStyle == BeybladeCatalog.SkillStyle.CYCLONE_WALL ? 0.16 + ((this.tickCount + i * 2) % 6) * 0.055 : 0.16;
                this.level().addParticle((i & 1) == 0 ? p1 : p2, this.getX() + Math.cos(a) * rad, this.getY() + yOff, this.getZ() + Math.sin(a) * rad, 0.0, 0.02, 0.0);
            }
            if (dStyle == BeybladeCatalog.SkillStyle.ARMOR_BURST && this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.FLAME, this.getX() + Math.cos(-ang) * 0.50, this.getY() + 0.18, this.getZ() + Math.sin(-ang) * 0.50, 0.0, 0.03, 0.0);
            } else if (dStyle == BeybladeCatalog.SkillStyle.ROLLER_PARRY && this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() + Math.cos(-ang) * 0.44, this.getY() + 0.16, this.getZ() + Math.sin(-ang) * 0.44, 0.0, 0.02, 0.0);
            } else if (dStyle == BeybladeCatalog.SkillStyle.SPIN_STEAL && this.tickCount % 3 == 0) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX() + Math.cos(-ang) * 0.42, this.getY() + 0.18, this.getZ() + Math.sin(-ang) * 0.42, 0.0, 0.02, 0.0);
            }
        } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
            // Emerald-white anime speed-dodge wind trail
            DustParticleOptions evadeDust = new DustParticleOptions(new Vector3f(0.45f, 1.0f, 0.65f), 1.22f);
            for (int i = 0; i < 4; i++) {
                double f = i / 4.0;
                double px = this.xo + (this.getX() - this.xo) * f;
                double py = this.yo + (this.getY() - this.yo) * f + 0.14;
                double pz = this.zo + (this.getZ() - this.zo) * f;
                this.level().addParticle(evadeDust, px, py, pz, 0.0, 0.012, 0.0);
            }
        } else if (ratio > 0.22f) {
            // Distinct passive anime aura silhouette by Archetype / Balance Mode!
            DustParticleOptions p1 = new DustParticleOptions(c1, 0.80f + 0.35f * ratio);
            DustParticleOptions p2 = new DustParticleOptions(c2, 0.72f + 0.28f * ratio);
            for (int i = 0; i < 3; i++) {
                double f = i / 3.0;
                double px = this.xo + (this.getX() - this.xo) * f;
                double py = this.yo + (this.getY() - this.yo) * f + 0.12;
                double pz = this.zo + (this.getZ() - this.zo) * f;
                this.level().addParticle((i == 1 && spec.type() == BeybladeCatalog.BeybladeType.BALANCE) ? p2 : p1, px, py, pz, 0.0, 0.008, 0.0);
            }
            if (effType == BeybladeCatalog.BeybladeType.DEFENSE && this.tickCount % 4 == 0) {
                double a = this.tickCount * 0.7;
                this.level().addParticle(p2, this.getX() + Math.cos(a) * 0.36, this.getY() + 0.14, this.getZ() + Math.sin(a) * 0.36, 0.0, 0.01, 0.0);
            } else if (effType == BeybladeCatalog.BeybladeType.STAMINA && this.tickCount % 3 == 0) {
                double a = this.tickCount * 0.85 * (isLeftSpin() ? -1.0 : 1.0);
                this.level().addParticle(p2, this.getX() + Math.cos(a) * 0.34, this.getY() + 0.15, this.getZ() + Math.sin(a) * 0.34, 0.0, 0.012, 0.0);
            } else if (this.tickCount % 3 == 0) {
                this.level().addParticle(p2, this.getX(), this.getY() + 0.16, this.getZ(), 0.0, 0.012, 0.0);
            }
        }
    }

    private boolean applyClashImpact(
            BeybladeCatalog.BeybladeSpec attacker,
            int attackerEffectiveAtk,
            boolean attackerBoosted,
            boolean defenderGuarding,
            boolean justParried,
            int extraBurstClicks,
            BlockPos stadiumPos,
            BeystadiumBlock.StadiumMode mode
    ) {
        BeybladeCatalog.BeybladeSpec self = getSpec();
        float shieldFrac = Math.max(0.0f, Math.min(1.0f, this.entityData.get(DATA_DEFENSE_SHIELD) / 100.0f));
        float passiveShieldMit = 1.0f - (shieldFrac * (getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.26f : 0.14f));
        float guardMult = justParried ? 0.06f
                : (defenderGuarding ? (getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.22f : 0.35f) : passiveShieldMit);

        float staDmg = (9.0f + attackerEffectiveAtk * 1.85f) * (attackerBoosted ? 1.25f : 1.0f) * guardMult;
        float nextStamina = Math.max(0.0f, this.entityData.get(DATA_STAMINA) - staDmg);
        this.entityData.set(DATA_STAMINA, nextStamina);

        // Drain Defense Shield on heavy hits (Just Parry preserves shield; High Defense resists guard break!)
        float shieldDrain = justParried ? 0.0f
                : (((7.5f + attackerEffectiveAtk * 1.05f) * (attackerBoosted ? 1.20f : 1.0f) * (defenderGuarding ? 0.60f : 1.0f))
                        / (1.0f + this.effectiveDefense() * 0.06f));
        this.entityData.set(DATA_DEFENSE_SHIELD, Math.max(0.0f, this.entityData.get(DATA_DEFENSE_SHIELD) - shieldDrain));

        // Deterministic Health (Structural Burst Integrity) damage tuned for epic 16-24 clash anime battles!
        float hpDmg = justParried ? 1.0f
                : (defenderGuarding
                        ? (2.5f + attackerEffectiveAtk * 0.35f) * (getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.45f : 0.70f)
                        : ((7.0f + attackerEffectiveAtk * 1.10f + attacker.burst() * 0.90f + extraBurstClicks * 7.5f)
                                * (attackerBoosted ? 1.20f : 1.0f)
                                / (1.0f + this.effectiveDefense() * 0.075f)));
        float nextHealth = Math.max(0.0f, this.entityData.get(DATA_HEALTH) - hpDmg);
        this.entityData.set(DATA_HEALTH, nextHealth);
        syncBurstClicksFromHealth(self, nextHealth);

        if (nextHealth <= 0.0f) {
            this.entityData.set(DATA_SPIN_STATE, STATE_BURST);
            this.entityData.set(DATA_STAMINA, 0.0f);
            this.stoppedTicks = 0;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.18));
            showMoveCallout("💥 BURST FINISH!!", 0xFFFF4422, 46);
            if (this.level() instanceof ServerLevel serverLevel) {
                double bx = this.getX();
                double by = this.getY() + 0.28;
                double bz = this.getZ();
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, bx, by, bz, 2, 0.14, 0.10, 0.14, 0.0);
                serverLevel.sendParticles(ParticleTypes.FLASH, bx, by + 0.1, bz, 1, 0.0, 0.0, 0.0, 0.0);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, bx, by, bz, 26, 0.32, 0.25, 0.32, 0.24);
                serverLevel.sendParticles(ParticleTypes.FLAME, bx, by, bz, 20, 0.28, 0.20, 0.28, 0.16);
                serverLevel.sendParticles(ParticleTypes.CRIT, bx, by + 0.1, bz, 18, 0.30, 0.22, 0.30, 0.22);
                serverLevel.sendParticles(ParticleTypes.CLOUD, bx, by, bz, 10, 0.22, 0.12, 0.22, 0.08);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.60f, 1.55f);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.NEUTRAL, 0.95f, 1.20f);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_BREAK, SoundSource.NEUTRAL, 0.65f, 1.45f);
            }
            return true;
        } else {
            this.recoilTicks = 5;
            this.entityData.set(DATA_SPIN_STATE, STATE_RECOIL);
            return false;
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
        BeybladeCatalog.BeybladeSpec spec = getSpec();
        this.maxHealth = tag.contains("MaxHealth") ? tag.getFloat("MaxHealth") : spec.maxHealthPoints();
        this.entityData.set(DATA_MAX_HEALTH, this.maxHealth);
        this.entityData.set(DATA_HEALTH, tag.contains("BeyHealth") ? tag.getFloat("BeyHealth") : this.maxHealth);
        this.entityData.set(DATA_DEFENSE_SHIELD, tag.contains("DefenseShield") ? tag.getFloat("DefenseShield") : 100.0f);
        this.entityData.set(DATA_RESONANCE, tag.getFloat("Resonance"));
        this.entityData.set(DATA_IS_BOT, tag.getBoolean("IsBot"));
        this.entityData.set(DATA_BALANCE_MODE, tag.getInt("BalanceMode"));
        this.launchGradeScale = tag.contains("LaunchGradeScale") ? tag.getFloat("LaunchGradeScale") : 1.0f;
        this.spinTicks = tag.getInt("SpinTicks");
        this.entityData.set(DATA_LEFT_SPIN, tag.getBoolean("LeftSpin"));
        this.burstClicks = tag.getInt("BurstClicks");
        this.entityData.set(DATA_BURST_CLICKS, this.burstClicks);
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
        tag.putFloat("BeyHealth", this.entityData.get(DATA_HEALTH));
        tag.putFloat("MaxHealth", this.maxHealth);
        tag.putFloat("DefenseShield", this.entityData.get(DATA_DEFENSE_SHIELD));
        tag.putFloat("Resonance", this.entityData.get(DATA_RESONANCE));
        tag.putBoolean("IsBot", isAiBot());
        tag.putInt("BalanceMode", this.entityData.get(DATA_BALANCE_MODE));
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
        int spinState = getSpinState();
        if (spinState == STATE_BURST) {
            return state.setAndContinue(ANIM_BURST);
        }
        if (spinState == STATE_STOP) {
            return state.setAndContinue(ANIM_STOP);
        }
        if (spinState == STATE_LAUNCH) {
            return state.setAndContinue(ANIM_LAUNCH);
        }
        if (spinState == STATE_RECOIL) {
            return state.setAndContinue(ANIM_RECOIL);
        }

        // Real-time Timing State 3D GeckoLib Animations (Wind-Up Coil, Just-Parry Pop, Stagger Tilt!)
        int timing = getTimingState();
        if (timing == TIMING_STAGGER) {
            return state.setAndContinue(ANIM_STAGGER_TILT);
        }
        if (timing == TIMING_WINDUP) {
            return state.setAndContinue(ANIM_WINDUP_COIL);
        }
        if (timing == TIMING_JUST_GUARD) {
            return state.setAndContinue(ANIM_JUST_PARRY);
        }

        // Play the matching 3D GeckoLib anime animation whenever an Attack / Defense / Stamina / Balance Skill is active!
        int activeCmd = getActiveCommand();
        if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
            int idx = getActiveSkillIndex();
            BeybladeCatalog.BeybladeSkill defSkill = idx >= 0 ? getSpec().getDefendSkill(idx) : null;
            if (defSkill != null) {
                return switch (defSkill.style()) {
                    case CHAIN_FORTRESS -> state.setAndContinue(ANIM_SKILL_DEF_CHAIN);
                    case ROLLER_PARRY -> state.setAndContinue(ANIM_SKILL_DEF_ROLLER);
                    case CYCLONE_WALL -> state.setAndContinue(ANIM_SKILL_DEF_CYCLONE);
                    case BAHAMUT_LOCK -> state.setAndContinue(ANIM_SKILL_DEF_LOCK);
                    case ARMOR_BURST -> state.setAndContinue(ANIM_SKILL_DEF_ARMOR);
                    case SUCTION_ANCHOR -> state.setAndContinue(ANIM_SKILL_DEF_ANCHOR);
                    case SPIN_STEAL -> state.setAndContinue(ANIM_SKILL_SPIN_STEAL);
                    default -> state.setAndContinue(ANIM_SKILL_DEFEND);
                };
            }
            return state.setAndContinue(ANIM_SKILL_DEFEND);
        }
        if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
            return state.setAndContinue(ANIM_SKILL_EVADE);
        }
        if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
            int idx = getActiveSkillIndex();
            BeybladeCatalog.BeybladeSkill skill = idx >= 0 ? getSpec().getAttackSkill(idx) : null;
            if (getSpec().type() == BeybladeCatalog.BeybladeType.BALANCE && idx == 2) {
                return state.setAndContinue(ANIM_SKILL_BALANCE_SHIFT);
            }
            if (skill != null) {
                return switch (skill.style()) {
                    case RUSH_LAUNCH -> state.setAndContinue(ANIM_SKILL_RUSH);
                    case FLASH_WHIP, METEOR_ORBIT -> state.setAndContinue(ANIM_SKILL_FLASH);
                    case SABER_CHARGE -> state.setAndContinue(ANIM_SKILL_SABER);
                    case DRAGON_SPIRAL -> state.setAndContinue(ANIM_SKILL_DRAGON);
                    case SCYTHE_REAP -> state.setAndContinue(ANIM_SKILL_SCYTHE);
                    case QUAKE_HOP -> state.setAndContinue(ANIM_SKILL_QUAKE);
                    case SPRING_BOUND -> state.setAndContinue(ANIM_SKILL_SPRING);
                    case REBOOT_SURGE -> state.setAndContinue(ANIM_SKILL_REBOOT);
                    case SPIN_STEAL -> state.setAndContinue(ANIM_SKILL_SPIN_STEAL);
                    default -> state.setAndContinue(isLeftSpin() ? ANIM_SPIN_LEFT : ANIM_SPIN_RIGHT);
                };
            }
            return state.setAndContinue(ANIM_SKILL_RUSH);
        }

        return switch (spinState) {
            case STATE_SPIN -> state.setAndContinue(isLeftSpin() ? ANIM_SPIN_LEFT : ANIM_SPIN_RIGHT);
            case STATE_WOBBLE -> state.setAndContinue(ANIM_WOBBLE);
            default -> state.setAndContinue(ANIM_IDLE);
        };
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

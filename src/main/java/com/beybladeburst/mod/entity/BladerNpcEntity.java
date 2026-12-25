package com.beybladeburst.mod.entity;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModEntities;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Battling Arena Blader NPC that staffs WBBA Battle Arenas (and adopts nearby stadiums when spawned via Spawn Egg).
 * Holds a real 3D Launcher + loaded Beyblade, battles autonomously in 1v1 and 6-Player Brawl stadiums when
 * players are nearby, and accepts direct 1v1 or Brawl challenges on right-click.
 */
public class BladerNpcEntity extends PathfinderMob {
    public static final int VARIANT_COUNT = 4;

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(BladerNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_SIGNATURE_BEY =
            SynchedEntityData.defineId(BladerNpcEntity.class, EntityDataSerializers.STRING);

    private static final List<String> DEFAULT_NPC_BEYS = List.of(
            "victory_valkyrie_boost_variable",
            "emperor_forneus_0_yard",
            "drain_fafnir_8_nothing",
            "cho_z_valkyrie_zenith_evolution",
            "perfect_phoenix_0_atomic",
            "archer_hercules_13_eternal",
            "lost_longinus_nine_spiral",
            "kreis_satan_2glaive_loop",
            "geist_fafnir_8dash_absorb",
            "buster_xcalibur_1dash_sword",
            "revive_phoenix_10_friction",
            "air_knight_12expand_eternal",
            "spriggan_requiem_0_zeta",
            "cho_z_achilles_00_dimension",
            "cho_z_spriggan_0wall_zeta_dash",
            "hell_salamander_12_operate"
    );

    private static final List<String> DEFAULT_NPC_NAMES = List.of(
            "Blader Sora",
            "Blader Ren",
            "Blader Daiki",
            "Blader Kaito",
            "Blader Haru",
            "Blader Yuto",
            "Blader Akira",
            "Blader Kenji",
            "Blader Riku",
            "Blader Leo",
            "Blader Toma",
            "Blader Shin"
    );

    private BlockPos homeStadiumPos = null;
    private BlockPos standPos = null;
    private int battleCooldown = 30;
    private int pausedTicks = 0;

    public BladerNpcEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
        builder.define(DATA_SIGNATURE_BEY, DEFAULT_NPC_BEYS.getFirst());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0f));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    public int getVariant() {
        return Math.floorMod(this.entityData.get(DATA_VARIANT), VARIANT_COUNT);
    }

    public String getSignatureBeyId() {
        return this.entityData.get(DATA_SIGNATURE_BEY);
    }

    public BeybladeCatalog.BeybladeSpec getSignatureSpec() {
        return BeybladeCatalog.getOrDefault(getSignatureBeyId());
    }

    public void configureForArena(BlockPos stadiumPos, BlockPos standPos, String npcName, int variant, String beyId, int initialDelay) {
        this.homeStadiumPos = stadiumPos.immutable();
        this.standPos = standPos.immutable();
        this.entityData.set(DATA_VARIANT, Math.floorMod(variant, VARIANT_COUNT));
        this.entityData.set(DATA_SIGNATURE_BEY, BeybladeCatalog.getOrDefault(beyId).id());
        this.battleCooldown = Math.max(10, initialDelay);
        this.setCustomName(Component.literal(npcName));
        this.setCustomNameVisible(true);
        equipBladerGear(true);
    }

    public BlockPos getHomeStadiumPos() {
        return homeStadiumPos;
    }

    public void pauseForPlayerChallenge(int ticks) {
        this.pausedTicks = Math.max(this.pausedTicks, ticks);
    }

    public void resumeArenaBattles(int delayTicks) {
        this.pausedTicks = 0;
        this.battleCooldown = Math.max(5, delayTicks);
    }

    private void equipBladerGear(boolean loadedOnLauncher) {
        ItemStack launcher = switch (getVariant()) {
            case 0 -> ModItems.BLUE_LOGGER_LAUNCHER.get().getDefaultInstance();
            case 1 -> ModItems.DARK_LOGGER_LAUNCHER.get().getDefaultInstance();
            case 2 -> ModItems.GOLD_LOGGER_LAUNCHER.get().getDefaultInstance();
            default -> ModItems.SWORD_LAUNCHER.get().getDefaultInstance();
        };
        if (loadedOnLauncher) {
            LauncherItem.setLoadedBeybladeId(launcher, getSignatureBeyId());
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, launcher);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (this.pausedTicks > 0) {
            this.pausedTicks--;
        }
        if (this.battleCooldown > 0) {
            this.battleCooldown--;
        }

        // First-time setup if spawned manually via Spawn Egg
        if (!this.hasCustomName()) {
            int idx = Math.floorMod(this.getId(), DEFAULT_NPC_BEYS.size());
            String name = DEFAULT_NPC_NAMES.get(idx % DEFAULT_NPC_NAMES.size());
            String beyId = DEFAULT_NPC_BEYS.get(idx);
            this.entityData.set(DATA_VARIANT, idx % VARIANT_COUNT);
            this.entityData.set(DATA_SIGNATURE_BEY, beyId);
            this.setCustomName(Component.literal(name));
            this.setCustomNameVisible(true);
            this.standPos = this.blockPosition();
            equipBladerGear(true);
        }

        // Only simulate active stadium battles when a real player is within 34 blocks!
        Player nearestPlayer = this.level().getNearestPlayer(this, 34.0);
        if (nearestPlayer == null) {
            return;
        }

        if (this.tickCount % 5 != 0) {
            return;
        }

        // Resolve or re-bind nearest stadium if spawned manually
        if (this.homeStadiumPos == null || !(this.level().getBlockState(this.homeStadiumPos).getBlock() instanceof BeystadiumBlock)) {
            this.homeStadiumPos = findNearestStadium(12);
            if (this.homeStadiumPos == null) {
                return;
            }
        }

        BlockState stState = this.level().getBlockState(this.homeStadiumPos);
        if (!(stState.getBlock() instanceof BeystadiumBlock stadium)) {
            return;
        }
        if (stState.getValue(BeystadiumBlock.MODE) == BeystadiumBlock.StadiumMode.NONE) {
            this.level().setBlock(this.homeStadiumPos, stState.setValue(BeystadiumBlock.MODE, BeystadiumBlock.StadiumMode.PVP), Block.UPDATE_ALL);
            stState = this.level().getBlockState(this.homeStadiumPos);
        }
        if (stState.getValue(BeystadiumBlock.MODE) != BeystadiumBlock.StadiumMode.PVP) {
            return;
        }
        // Respect WBBA Referee PURE PVP mode: stay stepped back until Referee switches back to PvNPC!
        if (this.level().getBlockEntity(this.homeStadiumPos) instanceof BeystadiumBlockEntity stBe && stBe.isPurePvpMode()) {
            this.getLookControl().setLookAt(this.homeStadiumPos.getX() + 0.5, this.homeStadiumPos.getY() + 0.6, this.homeStadiumPos.getZ() + 0.5, 25.0f, 25.0f);
            return;
        }

        // Stay anchored at assigned rim spot and look into the arena!
        if (this.standPos != null && this.position().distanceToSqr(Vec3.atBottomCenterOf(this.standPos)) > 2.25) {
            this.getNavigation().moveTo(this.standPos.getX() + 0.5, this.standPos.getY(), this.standPos.getZ() + 0.5, 1.0);
        }

        List<BeybladeEntity> active = this.level().getEntitiesOfClass(
                BeybladeEntity.class,
                BeystadiumBlock.getArenaBox(this.level(), this.homeStadiumPos),
                b -> b.isAlive() && !b.isFinishedState()
        );

        BeybladeEntity ownBey = null;
        for (BeybladeEntity b : active) {
            if (b.isOwnedBy(this.getUUID())) {
                ownBey = b;
                break;
            }
        }

        if (ownBey != null) {
            // Watching own Beyblade battle in the arena!
            this.getLookControl().setLookAt(ownBey.getX(), ownBey.getY() + 0.25, ownBey.getZ(), 30.0f, 30.0f);
            if (LauncherItem.getLoadedBeybladeId(this.getMainHandItem()) != null) {
                equipBladerGear(false);
            }
            this.battleCooldown = 75 + this.random.nextInt(45);
            return;
        }

        // Look at stadium center ready to rip!
        this.getLookControl().setLookAt(this.homeStadiumPos.getX() + 0.5, this.homeStadiumPos.getY() + 0.6, this.homeStadiumPos.getZ() + 0.5, 30.0f, 30.0f);
        if (LauncherItem.getLoadedBeybladeId(this.getMainHandItem()) == null) {
            equipBladerGear(true);
        }

        if (this.pausedTicks > 0 || this.battleCooldown > 0) {
            return;
        }

        // Strict match lock: once a battle has begun on this stadium, wait until the match finishes before relaunching!
        if (this.level().getBlockEntity(this.homeStadiumPos) instanceof BeystadiumBlockEntity stBe
                && stBe.isLaunchBlocked(this.level(), stadium)) {
            this.battleCooldown = 15 + this.random.nextInt(25);
            return;
        }

        if (active.size() >= stadium.getMaxPlayers()) {
            this.battleCooldown = 30;
            return;
        }

        // Launch NPC's signature Beyblade into the stadium!
        launchSignatureBey(stadium, active.size());
    }

    private void launchSignatureBey(BeystadiumBlock stadium, int existingCount) {
        BeybladeCatalog.BeybladeSpec spec = getSignatureSpec();
        BeybladeEntity bey = ModEntities.BEYBLADE.get().create(this.level());
        if (bey == null || this.homeStadiumPos == null) {
            return;
        }

        double cx = this.homeStadiumPos.getX() + 0.5;
        double cz = this.homeStadiumPos.getZ() + 0.5;
        double toNpcX = this.getX() - cx;
        double toNpcZ = this.getZ() - cz;
        double angle = Math.hypot(toNpcX, toNpcZ) > 0.25
                ? Math.atan2(toNpcZ, toNpcX)
                : Math.toRadians(existingCount * 60.0 + 30.0);

        double innerR = stadium.getInnerDishRadius();
        double dropR = spec.type() == BeybladeCatalog.BeybladeType.DEFENSE
                ? Math.min(1.65, innerR * 0.36)
                : innerR * 0.55;
        double sx = cx + Math.cos(angle) * dropR;
        double sz = cz + Math.sin(angle) * dropR;
        double sy = this.homeStadiumPos.getY() + BeystadiumBlock.getBowlFloorY(this.level(), this.homeStadiumPos, dropR) + 0.35;

        double spinSign = spec.leftSpin() ? -1.0 : 1.0;
        double tx = -Math.sin(angle) * spinSign;
        double tz = Math.cos(angle) * spinSign;
        double spd = spec.type() == BeybladeCatalog.BeybladeType.DEFENSE ? 0.095 : 0.165;

        String label = this.hasCustomName() ? this.getCustomName().getString() : "Arena Blader";
        bey.setPos(sx, sy, sz);
        bey.initializeNpcLaunch(spec, new Vec3(tx * spd, -0.05, tz * spd), label, this.getUUID());
        this.level().addFreshEntity(bey);
        if (this.level().getBlockEntity(this.homeStadiumPos) instanceof BeystadiumBlockEntity stBe) {
            stBe.onBeybladeEntered(this.level(), stadium, existingCount + 1);
        }
        this.swing(InteractionHand.MAIN_HAND);
        equipBladerGear(false);
        this.battleCooldown = 90 + this.random.nextInt(40);

        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, sx, sy, sz, 6, 0.18, 0.08, 0.18, 0.10);
            sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.45f, 1.35f);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            BeybladeCatalog.BeybladeSpec spec = getSignatureSpec();
            String npcName = this.hasCustomName() ? this.getCustomName().getString() : "Arena Blader";
            if (this.homeStadiumPos != null && this.level().getBlockState(this.homeStadiumPos).getBlock() instanceof BeystadiumBlock stadium) {
                if (this.level().getBlockEntity(this.homeStadiumPos) instanceof BeystadiumBlockEntity stBe && stBe.isPurePvpMode()) {
                    player.displayClientMessage(
                            Component.literal("★ " + npcName + ": \"The WBBA Referee has this court set to PURE PVP! Talk to the Referee to switch back to PvNPC.\"")
                                    .withStyle(ChatFormatting.AQUA),
                            false
                    );
                    return InteractionResult.sidedSuccess(this.level().isClientSide);
                }
                if (!stadium.isBrawlArena()) {
                    // Clear the rival NPC on this 1v1 stadium so the player can step right in for a 1v1!
                    AABB search = BeystadiumBlock.getArenaBox(this.level(), this.homeStadiumPos).inflate(3.0);
                    List<BladerNpcEntity> otherNpcs = this.level().getEntitiesOfClass(
                            BladerNpcEntity.class, search, n -> n != this && this.homeStadiumPos.equals(n.homeStadiumPos)
                    );
                    for (BladerNpcEntity rival : otherNpcs) {
                        rival.pauseForPlayerChallenge(600);
                    }
                    List<BeybladeEntity> active = this.level().getEntitiesOfClass(
                            BeybladeEntity.class,
                            BeystadiumBlock.getArenaBox(this.level(), this.homeStadiumPos),
                            b -> b.isAlive() && !b.isFinishedState()
                    );
                    boolean playerSpinning = active.stream().anyMatch(b -> !b.isAiBot());
                    if (!playerSpinning) {
                        for (BeybladeEntity b : active) {
                            if (b.isAiBot() && !b.isOwnedBy(this.getUUID())) {
                                b.discard();
                            }
                        }
                        if (this.level().getBlockEntity(this.homeStadiumPos) instanceof BeystadiumBlockEntity stBe) {
                            stBe.unlockBattle();
                        }
                    }
                    this.pausedTicks = 0;
                    this.battleCooldown = 10;
                    player.displayClientMessage(
                            Component.literal("★ " + npcName + ": \"Step up! Launch your Beyblade against my "
                                    + spec.displayName() + " (" + spec.type().label() + ") — 1v1 court is yours!\"")
                                    .withStyle(ChatFormatting.GOLD),
                            false
                    );
                } else {
                    List<BeybladeEntity> active = this.level().getEntitiesOfClass(
                            BeybladeEntity.class,
                            BeystadiumBlock.getArenaBox(this.level(), this.homeStadiumPos),
                            b -> b.isAlive() && !b.isFinishedState()
                    );
                    player.displayClientMessage(
                            Component.literal("★ " + npcName + ": \"Jump into this 6-Player Brawl against my "
                                    + spec.displayName() + " (" + spec.type().label() + ")! [" + active.size() + "/6 active]\"")
                                    .withStyle(ChatFormatting.AQUA),
                            false
                    );
                }
            } else {
                player.displayClientMessage(
                        Component.literal("★ " + npcName + ": \"Place a WBBA Stadium nearby and I'll battle you with my "
                                + spec.displayName() + "!\"")
                                .withStyle(ChatFormatting.YELLOW),
                        false
                );
            }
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
        tag.putInt("Variant", getVariant());
        tag.putString("SignatureBey", getSignatureBeyId());
        tag.putInt("BattleCd", battleCooldown);
        if (homeStadiumPos != null) {
            tag.putInt("HomeX", homeStadiumPos.getX());
            tag.putInt("HomeY", homeStadiumPos.getY());
            tag.putInt("HomeZ", homeStadiumPos.getZ());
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
        this.entityData.set(DATA_VARIANT, Math.floorMod(tag.getInt("Variant"), VARIANT_COUNT));
        if (tag.contains("SignatureBey")) {
            this.entityData.set(DATA_SIGNATURE_BEY, BeybladeCatalog.getOrDefault(tag.getString("SignatureBey")).id());
        }
        this.battleCooldown = tag.getInt("BattleCd");
        if (tag.contains("HomeX")) {
            this.homeStadiumPos = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        if (tag.contains("StandX")) {
            this.standPos = new BlockPos(tag.getInt("StandX"), tag.getInt("StandY"), tag.getInt("StandZ"));
        }
    }
}

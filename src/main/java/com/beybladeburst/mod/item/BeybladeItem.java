package com.beybladeburst.mod.item;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Playable 3D Beyblade item. Snaps onto a Main Hand Launcher from Offhand,
 * then launches via timed Hold Shift + Right-Click release.
 */
public class BeybladeItem extends Item {
    private static final String TAG_BALANCE_MODE = "BalanceMode";
    private final BeybladeCatalog.BeybladeSpec spec;

    public BeybladeItem(BeybladeCatalog.BeybladeSpec spec, Properties properties) {
        super(properties);
        this.spec = spec;
    }

    public BeybladeCatalog.BeybladeSpec getSpec() {
        return spec;
    }

    public static BeybladeCatalog.BalanceMode getBalanceMode(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return BeybladeCatalog.BalanceMode.ATTACK;
        }
        CompoundTag tag = data.copyTag();
        return tag.contains(TAG_BALANCE_MODE)
                ? BeybladeCatalog.BalanceMode.byId(tag.getInt(TAG_BALANCE_MODE))
                : BeybladeCatalog.BalanceMode.ATTACK;
    }

    public static void setBalanceMode(ItemStack stack, BeybladeCatalog.BalanceMode mode) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_BALANCE_MODE, mode.id()));
    }

    @Override
    public Component getName(ItemStack stack) {
        Component base = super.getName(stack);
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
            BeybladeCatalog.BalanceMode mode = getBalanceMode(stack);
            return base.copy().append(Component.literal(" [" + mode.label() + "]").withStyle(mode.color()));
        }
        return base;
    }

    public boolean launchFromLoadedLauncher(
            Level level,
            Player player,
            float powerMultiplier,
            LauncherItem.LaunchGrade grade
    ) {
        return launchFromLoadedLauncher(level, player, powerMultiplier, grade, BeybladeCatalog.BalanceMode.ATTACK);
    }

    /**
     * Server-authoritative launch invoked ONLY by a loaded LauncherItem on timed Shift + Right-Click release.
     * Drops the Beyblade cleanly onto the stadium bowl with proper orbital spin velocity scaled by LaunchGrade.
     */
    public boolean launchFromLoadedLauncher(
            Level level,
            Player player,
            float powerMultiplier,
            LauncherItem.LaunchGrade grade,
            BeybladeCatalog.BalanceMode balanceMode
    ) {
        if (level.isClientSide) {
            return true;
        }
        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0, look.z);
        horiz = horiz.lengthSqr() < 1e-4 ? new Vec3(0.0, 0.0, 1.0) : horiz.normalize();
        Vec3 aimPoint = player.position().add(horiz.scale(2.1)).add(0.0, 0.6, 0.0);

        // Search near the player's aim point first, then closer ahead, then right under the player (helps on 11x11 Brawl rims!)
        BlockPos stadiumPos = BeystadiumBlock.findStadiumCenter(level, aimPoint);
        if (stadiumPos == null) {
            stadiumPos = BeystadiumBlock.findStadiumCenter(level, player.position().add(horiz.scale(1.1)));
        }
        if (stadiumPos == null) {
            stadiumPos = BeystadiumBlock.findStadiumCenter(level, player.position());
        }

        BeystadiumBlock.StadiumMode mode = null;
        BeystadiumBlock stadium = null;
        List<BeybladeEntity> activeInStadium = List.of();
        if (stadiumPos != null) {
            BlockState stState = level.getBlockState(stadiumPos);
            stadium = stState.getBlock() instanceof BeystadiumBlock st ? st : null;
            mode = stState.getValue(BeystadiumBlock.MODE);

            if (mode == BeystadiumBlock.StadiumMode.NONE) {
                player.displayClientMessage(
                        Component.literal("Right-Click the stadium first to choose TRAINING or PVP mode!")
                                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD),
                        true
                );
                return false;
            }

            activeInStadium = level.getEntitiesOfClass(
                    BeybladeEntity.class,
                    BeystadiumBlock.getArenaBox(level, stadiumPos),
                    b -> b.isAlive() && !b.isFinishedState()
            );

            if (mode == BeystadiumBlock.StadiumMode.PVP) {
                int maxPlayers = stadium != null ? stadium.getMaxPlayers() : 2;
                String arenaLabel = (stadium != null && stadium.isBrawlArena()) ? "6-Player Brawl Stadium" : "PVP Stadium";
                if (level.getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe
                        && stBe.isLaunchBlocked(level, stadium)) {
                    player.displayClientMessage(
                            Component.literal(arenaLabel + ": Battle already in progress! Wait until the match is over!")
                                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                            true
                    );
                    return false;
                }
                boolean playerAlreadyActive = activeInStadium.stream()
                        .anyMatch(b -> player.getUUID().equals(b.getOwnerUuid()));
                if (playerAlreadyActive) {
                    player.displayClientMessage(
                            Component.literal("PVP Stadium: You already have an active Beyblade in the arena!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return false;
                }
                if (activeInStadium.size() >= maxPlayers) {
                    player.displayClientMessage(
                            Component.literal(arenaLabel + ": Match in progress (" + maxPlayers + "/" + maxPlayers + " Beyblades)!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return false;
                }
            }
        }

        BeybladeEntity entity = ModEntities.BEYBLADE.get().create(level);
        if (entity == null) {
            return false;
        }

        Vec3 spawnPos;
        Vec3 initialVel;
        if (stadiumPos != null) {
            // Guide the drop-in cleanly onto the stadium bowl (never overshooting out of the arena!)
            double innerDishRadius = stadium != null ? stadium.getInnerDishRadius() : BeystadiumBlock.INNER_DISH_RADIUS;
            double cx = stadiumPos.getX() + 0.5;
            double cz = stadiumPos.getZ() + 0.5;
            double relX = aimPoint.x - cx;
            double relZ = aimPoint.z - cz;
            double dist = Math.hypot(relX, relZ);
            double maxDropRadius = innerDishRadius * 0.68;

            if (dist < 0.35) {
                // Drop onto the outer-mid track slightly toward the player's aim side
                relX = horiz.x * (innerDishRadius * 0.44);
                relZ = horiz.z * (innerDishRadius * 0.44);
                dist = Math.hypot(relX, relZ);
            } else if (dist > maxDropRadius) {
                double scale = maxDropRadius / dist;
                relX *= scale;
                relZ *= scale;
                dist = maxDropRadius;
            }

            BeybladeCatalog.BeybladeType effType = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                    ? balanceMode.asEffectiveType()
                    : spec.type();
            boolean effLeftSpin = BeybladeCatalog.isDualSpinBalance(spec.id())
                    ? (balanceMode == BeybladeCatalog.BalanceMode.STAMINA)
                    : spec.leftSpin();
            boolean isDef = effType == BeybladeCatalog.BeybladeType.DEFENSE;
            boolean isSta = effType == BeybladeCatalog.BeybladeType.STAMINA;
            double dropY = stadiumPos.getY() + BeystadiumBlock.getBowlFloorY(level, stadiumPos, dist) + (isDef ? 0.32 : (isSta ? 0.36 : 0.45));
            spawnPos = new Vec3(cx + relX, dropY, cz + relZ);

            // Launch cleanly along the bowl's tangential orbit (Defense -> Center Stage, Stamina -> smooth inner orbit, Attack -> high-speed track!)
            double rx = relX / dist;
            double rz = relZ / dist;
            double spinSign = effLeftSpin ? -1.0 : 1.0;
            double tx = -rz * spinSign;
            double tz = rx * spinSign;

            double orbitSpeed = (isDef ? (0.072 + spec.speed() * 0.008)
                    : (isSta ? (0.095 + spec.speed() * 0.010) : (0.110 + spec.speed() * 0.012))) * grade.powerScale();
            double inwardSpeed = isDef ? 0.085 : (isSta ? 0.055 : 0.025);
            initialVel = new Vec3(tx * orbitSpeed - rx * inwardSpeed, -0.06, tz * orbitSpeed - rz * inwardSpeed);
        } else {
            spawnPos = player.position().add(horiz.scale(1.25)).add(0.0, 0.75, 0.0);
            double launchSpeed = (0.14 + spec.speed() * 0.012) * grade.powerScale();
            initialVel = horiz.scale(launchSpeed).add(0.0, -0.05, 0.0);
        }

        entity.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        entity.initializeLaunch(spec, initialVel, powerMultiplier, grade.powerScale(), player, balanceMode);
        level.addFreshEntity(entity);

        float pitch = grade == LauncherItem.LaunchGrade.PERFECT ? 1.65f : (grade == LauncherItem.LaunchGrade.WEAK ? 0.85f : 1.25f);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.75f, pitch);
        if (grade == LauncherItem.LaunchGrade.PERFECT) {
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.65f, 1.55f);
        }

        player.displayClientMessage(
                Component.literal("[" + grade.label() + "] " + spec.displayName() + String.format(" (%.0f%% Power)", grade.powerScale() * 100.0f))
                        .withStyle(grade.color(), ChatFormatting.BOLD),
                true
        );

        if (stadiumPos != null && mode == BeystadiumBlock.StadiumMode.PVP) {
            boolean isBrawl = stadium != null && stadium.isBrawlArena();
            int totalNow = activeInStadium.size() + 1;
            int maxPlayers = stadium != null ? stadium.getMaxPlayers() : 2;
            if (level.getBlockEntity(stadiumPos) instanceof BeystadiumBlockEntity stBe) {
                stBe.onBeybladeEntered(level, stadium, totalNow);
            }
            if (isBrawl) {
                if (activeInStadium.isEmpty()) {
                    entity.announceNearby(Component.literal(
                            "BRAWL ARENA (1/" + maxPlayers + "): " + player.getName().getString() + " launched " + spec.displayName()
                                    + " [" + grade.label() + "]! Waiting for challengers!"
                    ).withStyle(ChatFormatting.AQUA));
                } else {
                    entity.announceNearby(Component.literal(
                            "3... 2... 1... LET IT RIP! " + player.getName().getString() + " (" + spec.displayName()
                                    + " - " + grade.label() + ") joined the " + totalNow + "-BLADER BRAWL (" + totalNow + "/" + maxPlayers + ")!"
                    ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                }
            } else if (activeInStadium.isEmpty()) {
                entity.announceNearby(Component.literal(
                        "PVP Arena: " + player.getName().getString() + " launched " + spec.displayName()
                                + " [" + grade.label() + "]! Waiting for opponent..."
                ).withStyle(ChatFormatting.AQUA));
            } else {
                BeybladeEntity opponent = activeInStadium.getFirst();
                entity.announceNearby(Component.literal(
                        "3... 2... 1... LET IT RIP! " + opponent.getOwnerName() + " (" + opponent.getSpec().displayName()
                                + ") vs " + player.getName().getString() + " (" + spec.displayName() + " - " + grade.label() + ")!"
                ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            }
        } else if (stadiumPos != null && mode == BeystadiumBlock.StadiumMode.TRAINING) {
            entity.showMoveCallout("TRAINING TEST [" + grade.label() + "] — [SHIFT] TO STOP", 0xFF66EE66, 40);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack beyStack = player.getItemInHand(hand);
        // SHIFT + RIGHT-CLICK on any Balance-type Beyblade switches Mode (Attack / Defense / Stamina)!
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                BeybladeCatalog.BalanceMode nextMode = getBalanceMode(beyStack).next();
                setBalanceMode(beyStack, nextMode);
                float pitch = switch (nextMode) {
                    case ATTACK -> 1.60f;
                    case DEFENSE -> 1.10f;
                    case STAMINA -> 1.38f;
                };
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.7f, pitch);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 10, 0.25, 0.15, 0.25, 0.08);
                }
                String statHint = switch (nextMode) {
                    case ATTACK -> "(+ATK / +SPD)";
                    case DEFENSE -> "(+DEF / +HP • Center Stage)";
                    case STAMINA -> BeybladeCatalog.isDualSpinBalance(spec.id())
                            ? "(+STA / +HP • LEFT-SPIN STEAL!)"
                            : "(+STA / +HP • Spin Conservation)";
                };
                player.displayClientMessage(
                        Component.literal("⚙ " + spec.displayName() + " → " + nextMode.label().toUpperCase() + " " + statHint)
                                .withStyle(nextMode.color(), ChatFormatting.BOLD),
                        true
                );
            }
            return InteractionResultHolder.sidedSuccess(beyStack, level.isClientSide);
        }

        if (!level.isClientSide) {
            String msg = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                    ? "Shift + Right-Click to Mode Change! Put in Offhand with a Launcher in Main Hand to battle."
                    : "Hold a Launcher in Main Hand and put " + spec.displayName() + " in Offhand, then Hold Shift + Right-Click to launch!";
            player.displayClientMessage(
                    Component.literal(msg).withStyle(spec.type() == BeybladeCatalog.BeybladeType.BALANCE ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.RED),
                    true
            );
        }
        return InteractionResultHolder.fail(beyStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(spec.series() + " • " + spec.systemLabel()).withStyle(ChatFormatting.AQUA));
        String spinText = BeybladeCatalog.isDualSpinBalance(spec.id())
                ? "Dual-Spin (Right / Left)"
                : (spec.leftSpin() ? "Left" : "Right");
        tooltip.add(Component.literal("Type: " + spec.type().label() + " | Spin: " + spinText)
                .withStyle(spec.type() == BeybladeCatalog.BeybladeType.BALANCE ? ChatFormatting.LIGHT_PURPLE
                        : (spec.leftSpin() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD)));
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
            BeybladeCatalog.BalanceMode mode = getBalanceMode(stack);
            tooltip.add(Component.literal("Active Mode: " + mode.label() + " (Shift + Right-Click to Mode Change!)")
                    .withStyle(mode.color(), ChatFormatting.BOLD));
        }
        tooltip.add(Component.empty()
                .append(Component.literal("HP " + spec.health()).withStyle(ChatFormatting.RED))
                .append(Component.literal("  ATK " + spec.attack()).withStyle(ChatFormatting.GOLD))
                .append(Component.literal("  DEF " + spec.defense()).withStyle(ChatFormatting.AQUA))
                .append(Component.literal("  STA " + spec.stamina()).withStyle(ChatFormatting.GREEN))
                .append(Component.literal("  SPD " + spec.speed()).withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("Burst " + spec.burst() + "  •  Weight " + spec.weight()
                + "  •  Max HP " + Math.round(spec.maxHealthPoints()))
                .withStyle(ChatFormatting.GRAY));
        if (!spec.attackSkills().isEmpty()) {
            StringBuilder sb = new StringBuilder("Attack Skills [1]: ");
            for (int i = 0; i < spec.attackSkills().size(); i++) {
                if (i > 0) sb.append(" • ");
                sb.append(spec.attackSkills().get(i).name());
            }
            tooltip.add(Component.literal(sb.toString()).withStyle(ChatFormatting.YELLOW));
        }
        if (!spec.defendSkills().isEmpty()) {
            StringBuilder sb = new StringBuilder("Defense Skills [2]: ");
            for (int i = 0; i < spec.defendSkills().size(); i++) {
                if (i > 0) sb.append(" • ");
                sb.append(spec.defendSkills().get(i).name());
            }
            tooltip.add(Component.literal(sb.toString()).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.beybladeburst.requires_launcher").withStyle(ChatFormatting.DARK_GRAY));
    }
}

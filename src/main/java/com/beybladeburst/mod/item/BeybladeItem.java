package com.beybladeburst.mod.item;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Playable Beyblade item. Must be loaded onto a Launcher (Main Hand) from Offhand,
 * then launched with Shift + Right-Click.
 */
public class BeybladeItem extends Item {
    private final BeybladeCatalog.BeybladeSpec spec;

    public BeybladeItem(BeybladeCatalog.BeybladeSpec spec, Properties properties) {
        super(properties);
        this.spec = spec;
    }

    public BeybladeCatalog.BeybladeSpec getSpec() {
        return spec;
    }

    /**
     * Server-authoritative launch invoked ONLY by a loaded LauncherItem on Shift + Right-Click.
     * Enforces stadium mode selection (must choose TRAINING or PVP first) and PvP 1v1 match rules.
     */
    public boolean launchFromLoadedLauncher(Level level, Player player, float powerMultiplier) {
        if (level.isClientSide) {
            return true;
        }
        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0, look.z);
        horiz = horiz.lengthSqr() < 1e-4 ? new Vec3(0.0, 0.0, 1.0) : horiz.normalize();
        Vec3 spawnPos = player.position().add(horiz.scale(1.15)).add(0.0, 0.65, 0.0);

        BlockPos stadiumPos = findStadiumNear(level, spawnPos);
        BeystadiumBlock.StadiumMode mode = null;
        List<BeybladeEntity> activeInStadium = List.of();
        if (stadiumPos != null) {
            BlockState stState = level.getBlockState(stadiumPos);
            mode = stState.getValue(BeystadiumBlock.MODE);

            if (mode == BeystadiumBlock.StadiumMode.NONE) {
                player.displayClientMessage(
                        Component.literal("Right-Click the stadium first to choose TRAINING or PVP mode!")
                                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD),
                        true
                );
                return false;
            }

            AABB arenaBox = new AABB(
                    stadiumPos.getX() - 1.5, stadiumPos.getY() - 0.5, stadiumPos.getZ() - 1.5,
                    stadiumPos.getX() + 2.5, stadiumPos.getY() + 2.0, stadiumPos.getZ() + 2.5
            );
            activeInStadium = level.getEntitiesOfClass(
                    BeybladeEntity.class,
                    arenaBox,
                    b -> b.isAlive() && b.getSpinState() != BeybladeEntity.STATE_BURST && b.getSpinState() != BeybladeEntity.STATE_STOP
            );

            if (mode == BeystadiumBlock.StadiumMode.PVP) {
                boolean playerAlreadyActive = activeInStadium.stream()
                        .anyMatch(b -> player.getUUID().equals(b.getOwnerUuid()));
                if (playerAlreadyActive) {
                    player.displayClientMessage(
                            Component.literal("PVP Stadium: You already have an active Beyblade in the arena!").withStyle(ChatFormatting.RED),
                            true
                    );
                    return false;
                }
                if (activeInStadium.size() >= 2) {
                    player.displayClientMessage(
                            Component.literal("PVP Stadium: Match in progress (2/2 Beyblades)!").withStyle(ChatFormatting.RED),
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
        entity.setPos(spawnPos.x, spawnPos.y, spawnPos.z);

        double launchSpeed = (0.18 + spec.agility() * 0.015) * powerMultiplier;
        entity.initializeLaunch(spec, horiz.scale(launchSpeed).add(0.0, -0.05, 0.0), powerMultiplier, player);
        level.addFreshEntity(entity);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, 1.35f);

        if (stadiumPos != null && mode == BeystadiumBlock.StadiumMode.PVP) {
            if (activeInStadium.isEmpty()) {
                entity.announceNearby(Component.literal(
                        "PVP Arena: " + player.getName().getString() + " launched " + spec.displayName() + "! Waiting for opponent..."
                ).withStyle(ChatFormatting.AQUA));
            } else {
                BeybladeEntity opponent = activeInStadium.getFirst();
                entity.announceNearby(Component.literal(
                        "3... 2... 1... LET IT RIP! " + opponent.getOwnerName() + " (" + opponent.getSpec().displayName()
                                + ") vs " + player.getName().getString() + " (" + spec.displayName() + ")!"
                ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            }
        } else if (stadiumPos != null && mode == BeystadiumBlock.StadiumMode.TRAINING) {
            player.displayClientMessage(
                    Component.literal("Training Stamina Test Started: " + spec.displayName() + " — Right-Click stadium to stop!")
                            .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                    false
            );
        }
        return true;
    }

    private static BlockPos findStadiumNear(Level level, Vec3 pos) {
        BlockPos center = BlockPos.containing(pos);
        for (int dy = -2; dy <= 1; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (level.getBlockState(p).getBlock() instanceof BeystadiumBlock) {
                        double cx = p.getX() + 0.5;
                        double cz = p.getZ() + 0.5;
                        if (Math.hypot(pos.x - cx, pos.z - cz) <= BeystadiumBlock.ARENA_SEARCH_RADIUS) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack beyStack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(
                    Component.literal("Hold a Launcher in Main Hand and " + spec.displayName() + " in Offhand, Right-Click to load, Shift+Right-Click to launch!")
                            .withStyle(ChatFormatting.RED),
                    true
            );
        }
        return InteractionResultHolder.fail(beyStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(spec.series() + " • " + spec.systemLabel()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Type: Attack | Spin: " + (spec.leftSpin() ? "Left" : "Right"))
                .withStyle(spec.leftSpin() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.literal(
                "ATK " + spec.attack() + "  BST " + spec.burst() + "  WGT " + spec.weight()
                        + "  AGL " + spec.agility() + "  STA " + spec.stamina()
        ).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.beybladeburst.requires_launcher").withStyle(ChatFormatting.DARK_GRAY));
    }
}

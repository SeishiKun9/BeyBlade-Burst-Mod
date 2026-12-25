package com.beybladeburst.mod.item;

import com.beybladeburst.mod.network.PlayerLaunchFxPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Show-accurate 3D Beyblade Burst Launcher with instant physical loading and timing-based launches:
 *   1. Hold Launcher in Main Hand + put a Beyblade in Offhand -> Beyblade instantly snaps onto the Launcher prongs (3D model visible!).
 *   2. Hold Shift + Right-Click to pull back through "3... 2... 1... LET IT RIP!" and release on the golden sweet spot for PERFECT power!
 *   3. Normal Right-Click with empty Offhand -> Unload Beyblade back to inventory (or Right-Click with another Beyblade in Offhand to swap).
 */
public class LauncherItem extends Item {
    public enum LaunchGrade {
        WEAK("WEAK LAUNCH", 0.55f, ChatFormatting.GRAY),
        NORMAL("NORMAL LAUNCH", 0.85f, ChatFormatting.YELLOW),
        STRONG("STRONG LAUNCH!", 1.08f, ChatFormatting.GREEN),
        PERFECT("PERFECT! LET IT RIP!!", 1.38f, ChatFormatting.GOLD),
        OVERPULL("OVERPULL! (SLIPPED)", 0.65f, ChatFormatting.RED);

        private final String label;
        private final float powerScale;
        private final ChatFormatting color;

        LaunchGrade(String label, float powerScale, ChatFormatting color) {
            this.label = label;
            this.powerScale = powerScale;
            this.color = color;
        }

        public String label() {
            return label;
        }

        public float powerScale() {
            return powerScale;
        }

        public ChatFormatting color() {
            return color;
        }

        public static LaunchGrade fromChargeTicks(int ticks) {
            if (ticks < 13) {
                return WEAK;
            }
            if (ticks < 25) {
                return NORMAL;
            }
            if (ticks < 33) {
                return STRONG;
            }
            if (ticks <= 41) {
                return PERFECT;
            }
            return OVERPULL;
        }
    }

    private static final String TAG_LOADED_BEY = "LoadedBeyblade";
    private static final String TAG_LOADED_MODE = "LoadedBalanceMode";
    private static final String TAG_DYE_NAME = "LauncherDyeName";
    private static final int MAX_USE_TICKS = 72000;

    private final float powerMultiplier;
    private final int cooldownTicks;
    private final boolean dualSpin;
    private final String seriesLabel;
    private final boolean swordClang;

    public LauncherItem(
            float powerMultiplier,
            int cooldownTicks,
            boolean dualSpin,
            String seriesLabel,
            boolean swordClang,
            Properties properties
    ) {
        super(properties);
        this.powerMultiplier = powerMultiplier;
        this.cooldownTicks = cooldownTicks;
        this.dualSpin = dualSpin;
        this.seriesLabel = seriesLabel;
        this.swordClang = swordClang;
    }

    public boolean isSwordStyle() {
        return swordClang;
    }

    public static String getLoadedBeybladeId(ItemStack launcherStack) {
        CustomData data = launcherStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag tag = data.copyTag();
        if (!tag.contains(TAG_LOADED_BEY)) {
            return null;
        }
        String id = tag.getString(TAG_LOADED_BEY);
        return id.isEmpty() ? null : id;
    }

    public static void setLoadedBeybladeId(ItemStack launcherStack, String beyId) {
        CustomData.update(DataComponents.CUSTOM_DATA, launcherStack, tag -> {
            if (beyId == null || beyId.isEmpty()) {
                tag.remove(TAG_LOADED_BEY);
                tag.remove(TAG_LOADED_MODE);
            } else {
                tag.putString(TAG_LOADED_BEY, beyId);
            }
        });
    }

    public static BeybladeCatalog.BalanceMode getLoadedBalanceMode(ItemStack launcherStack) {
        CustomData data = launcherStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return BeybladeCatalog.BalanceMode.ATTACK;
        }
        CompoundTag tag = data.copyTag();
        return tag.contains(TAG_LOADED_MODE)
                ? BeybladeCatalog.BalanceMode.byId(tag.getInt(TAG_LOADED_MODE))
                : BeybladeCatalog.BalanceMode.ATTACK;
    }

    public static void setLoadedBalanceMode(ItemStack launcherStack, BeybladeCatalog.BalanceMode mode) {
        CustomData.update(DataComponents.CUSTOM_DATA, launcherStack, tag -> tag.putInt(TAG_LOADED_MODE, mode.id()));
    }

    public static void applyDyeColor(ItemStack launcherStack, DyeColor color) {
        int rgb = color.getTextureDiffuseColor() & 0xFFFFFF;
        launcherStack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, false));
        CustomData.update(DataComponents.CUSTOM_DATA, launcherStack, tag -> tag.putString(TAG_DYE_NAME, color.getName()));
    }

    public static int getTintColor(ItemStack launcherStack, int defaultRgb) {
        DyedItemColor dyed = launcherStack.get(DataComponents.DYED_COLOR);
        int rgb = dyed != null ? (dyed.rgb() & 0xFFFFFF) : (defaultRgb & 0xFFFFFF);
        return 0xFF000000 | rgb;
    }

    private static String formatColorPrefix(String dyeName) {
        String[] parts = dyeName.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(' ');
            }
        }
        return sb.toString();
    }

    @Override
    public Component getName(ItemStack stack) {
        Component base = super.getName(stack);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            String dyeName = data.copyTag().getString(TAG_DYE_NAME);
            if (!dyeName.isEmpty()) {
                base = Component.literal(formatColorPrefix(dyeName)).append(base);
            }
        }
        String loadedId = getLoadedBeybladeId(stack);
        if (loadedId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(loadedId);
            String modeSuffix = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                    ? " - " + getLoadedBalanceMode(stack).shortTag()
                    : "";
            return base.copy().append(
                    Component.literal(" [" + spec.displayName() + modeSuffix + "]").withStyle(ChatFormatting.GOLD)
            );
        }
        return base;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        // Use NONE so vanilla's Bow renderer does not twist the 3D launcher sideways;
        // LauncherItemRenderer plays a custom smooth anime pull-back animation instead!
        return UseAnim.NONE;
    }

    /**
     * Current charge ticks when a player is actively holding Shift + Right-Click on this launcher (0 if not charging).
     */
    public static int getActiveChargeTicks(LivingEntity entity, ItemStack stack) {
        if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack) {
            return 0;
        }
        return Math.max(0, stack.getUseDuration(entity) - entity.getUseItemRemainingTicks());
    }

    /**
     * Live "3... 2... 1... LET IT RIP!" timing meter while holding Shift + Right-Click.
     */
    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(livingEntity instanceof Player player)) {
            return;
        }
        int charge = getUseDuration(stack, livingEntity) - remainingUseDuration;
        LaunchGrade grade = LaunchGrade.fromChargeTicks(charge);

        // Rising countdown chimes at 3, 2, 1, PERFECT sweet-spot open, and OVERPULL slip
        if (charge == 1) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.55f, 0.85f);
        } else if (charge == 13) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.65f, 1.15f);
        } else if (charge == 25) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.75f, 1.45f);
        } else if (charge == 33) {
            level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.85f, 1.85f);
        } else if (charge == 42) {
            level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 0.7f);
        }

        if (charge % 2 == 0 || charge == 1 || charge == 33 || charge == 42) {
            String countText = switch (grade) {
                case WEAK -> "3... ";
                case NORMAL -> "3... 2... ";
                case STRONG -> "3... 2... 1... ";
                case PERFECT -> "★ LET IT RIP! ";
                case OVERPULL -> "OVERPULL! ";
            };
            int bars = Math.min(20, (charge * 20) / 40);
            StringBuilder gauge = new StringBuilder("[");
            for (int i = 0; i < 20; i++) {
                if (i == 16 || i == 19) {
                    gauge.append(i < bars ? '★' : '|');
                } else {
                    gauge.append(i < bars ? '█' : '·');
                }
            }
            gauge.append("] ");
            String hint = grade == LaunchGrade.PERFECT ? "RELEASE NOW!" : grade.label();
            player.displayClientMessage(
                    Component.literal(countText + gauge + hint)
                            .withStyle(grade.color(), grade == LaunchGrade.PERFECT ? ChatFormatting.BOLD : ChatFormatting.RESET),
                    true
            );
        }
    }

    /**
     * Releases the ripcord/string and launches the loaded Beyblade at power scaled by release timing.
     */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }
        String loadedId = getLoadedBeybladeId(stack);
        if (loadedId == null) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return;
        }

        int chargeTicks = getUseDuration(stack, livingEntity) - timeCharged;
        LaunchGrade grade = LaunchGrade.fromChargeTicks(chargeTicks);

        var beyHolder = ModItems.BEYBLADES.get(loadedId);
        if (beyHolder == null) {
            setLoadedBeybladeId(stack, null);
            return;
        }

        float effectivePower = powerMultiplier * grade.powerScale();
        BeybladeCatalog.BalanceMode loadedMode = getLoadedBalanceMode(stack);
        boolean launched = beyHolder.get().launchFromLoadedLauncher(level, player, effectivePower, grade, loadedMode);
        if (launched && !level.isClientSide) {
            setLoadedBeybladeId(stack, null);
            player.swing(InteractionHand.MAIN_HAND, true);
            float zipPitch = grade == LaunchGrade.PERFECT ? 1.85f : (grade == LaunchGrade.STRONG ? 1.60f : 1.35f);
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.72f, zipPitch);
            if (swordClang) {
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.55f, 1.85f);
            }
            if (player instanceof ServerPlayer sp) {
                BeybladeCatalog.BeybladeSpec spec = beyHolder.get().getSpec();
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        sp,
                        new PlayerLaunchFxPayload(sp.getId(), spec.primaryTrailRgb(), spec.secondaryTrailRgb(), (byte) grade.ordinal())
                );
            }
            // Apply cooldown on server only (auto-synced to client) so failed launches never lock the client launcher
            player.getCooldowns().addCooldown(this, cooldownTicks);
        }
    }

    /**
     * Instantly snaps a compatible Beyblade from the player's Offhand onto the Main Hand Launcher prongs.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !isSelected || !(entity instanceof Player player)) {
            return;
        }
        if (player.isUsingItem() || player.getMainHandItem() != stack || getLoadedBeybladeId(stack) != null) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof BeybladeItem beyItem)) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = beyItem.getSpec();
        boolean requiresLeftSpin = spec.leftSpin()
                || (BeybladeCatalog.isDualSpinBalance(spec.id()) && BeybladeItem.getBalanceMode(offhand) == BeybladeCatalog.BalanceMode.STAMINA);
        if (requiresLeftSpin && !dualSpin) {
            return;
        }
        snapBeybladeOntoLauncher(level, player, stack, offhand, spec);
    }

    private void snapBeybladeOntoLauncher(
            Level level,
            Player player,
            ItemStack launcher,
            ItemStack offhand,
            BeybladeCatalog.BeybladeSpec spec
    ) {
        setLoadedBeybladeId(launcher, spec.id());
        BeybladeCatalog.BalanceMode mode = BeybladeItem.getBalanceMode(offhand);
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
            setLoadedBalanceMode(launcher, mode);
        }
        offhand.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.65f, 1.65f);
        String modeTag = spec.type() == BeybladeCatalog.BeybladeType.BALANCE ? (" [" + mode.label() + "]") : "";
        player.displayClientMessage(
                Component.literal("Loaded " + spec.displayName() + modeTag + "! Hold Shift + Right-Click & release on LET IT RIP!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                true
        );
    }

    private void returnBeybladeToInventory(Player player, String beyId, BeybladeCatalog.BalanceMode mode) {
        var beyHolder = ModItems.BEYBLADES.get(beyId);
        if (beyHolder == null) {
            return;
        }
        ItemStack returned = beyHolder.get().getDefaultInstance();
        if (beyHolder.get().getSpec().type() == BeybladeCatalog.BeybladeType.BALANCE) {
            BeybladeItem.setBalanceMode(returned, mode);
        }
        if (player.getAbilities().instabuild && player.getInventory().contains(returned)) {
            return;
        }
        if (!player.addItem(returned)) {
            player.drop(returned, false);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack launcher = player.getItemInHand(hand);
        String loadedId = getLoadedBeybladeId(launcher);

        // SHIFT + HOLD RIGHT-CLICK: Pull back string for timing-based power launch!
        if (player.isShiftKeyDown()) {
            if (loadedId == null) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("No Beyblade loaded! Put a Beyblade in your offhand to snap it onto the Launcher.")
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                }
                return InteractionResultHolder.fail(launcher);
            }
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(launcher);
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(launcher);
        }

        // NORMAL RIGHT-CLICK: Load/swap from Offhand (when in Main Hand) or unload from either hand when other hand is empty
        ItemStack otherHand = hand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
        if (hand == InteractionHand.MAIN_HAND && otherHand.getItem() instanceof BeybladeItem beyItem) {
            BeybladeCatalog.BeybladeSpec spec = beyItem.getSpec();
            boolean requiresLeftSpin = spec.leftSpin()
                    || (BeybladeCatalog.isDualSpinBalance(spec.id()) && BeybladeItem.getBalanceMode(otherHand) == BeybladeCatalog.BalanceMode.STAMINA);
            if (requiresLeftSpin && !dualSpin) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("Use a Dual-Spin LR Launcher or Xcalibur Sword Launcher for Left-Spin Beyblades!")
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            true
                    );
                }
                return InteractionResultHolder.fail(launcher);
            }

            if (!level.isClientSide) {
                if (loadedId != null) {
                    returnBeybladeToInventory(player, loadedId, getLoadedBalanceMode(launcher));
                }
                snapBeybladeOntoLauncher(level, player, launcher, otherHand, spec);
            }
            return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
        }

        if (loadedId != null && otherHand.isEmpty()) {
            if (!level.isClientSide) {
                BeybladeCatalog.BalanceMode prevMode = getLoadedBalanceMode(launcher);
                setLoadedBeybladeId(launcher, null);
                returnBeybladeToInventory(player, loadedId, prevMode);
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.55f, 1.4f);
                player.displayClientMessage(Component.literal("Unloaded Beyblade from Launcher.").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
        }

        if (!level.isClientSide) {
            String msg = loadedId != null
                    ? "Hold Shift + Right-Click and release on LET IT RIP! to launch!"
                    : "Put a Beyblade in your Offhand to snap it onto the Launcher!";
            player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.YELLOW), true);
        }
        return InteractionResultHolder.pass(launcher);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String loadedId = getLoadedBeybladeId(stack);
        if (loadedId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(loadedId);
            tooltip.add(Component.literal("Loaded: " + spec.displayName() + " (Hold Shift + Right-Click to Launch!)")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        } else {
            tooltip.add(Component.literal("Loaded: Empty (Put Beyblade in Offhand)").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.literal(seriesLabel).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(
                String.format("Launch Power: %.2fx | Spin: %s", powerMultiplier, dualSpin ? "Left & Right (LR)" : "Right-Spin")
        ).withStyle(dualSpin ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.beybladeburst.launcher").withStyle(ChatFormatting.GRAY));
    }
}

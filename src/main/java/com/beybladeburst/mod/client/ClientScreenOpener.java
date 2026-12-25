package com.beybladeburst.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/**
 * Isolated client-only screen opener so common/entity code never loads client Screen classes on dedicated servers.
 */
public final class ClientScreenOpener {
    public static void openRefereeScreen(BlockPos stadiumPos, boolean brawlArena, boolean currentPurePvp) {
        Minecraft.getInstance().setScreen(new RefereeMatchScreen(stadiumPos, brawlArena, currentPurePvp));
    }

    public static void onPlayerLaunchFx(int entityId, int primaryRgb, int secondaryRgb, byte gradeOrdinal) {
        PlayerLaunchAnimator.triggerLaunch(entityId, primaryRgb, secondaryRgb, gradeOrdinal);
    }

    private ClientScreenOpener() {}
}

package com.beybladeburst.mod.block;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.UUID;

/**
 * Center BlockEntity for WBBA Beystadiums (both Standard 7x7 1v1 and 11x11 6-Player Brawl).
 * Holds the persistent Best-of-3 WBBA PvP scoreboard, AI Bot roster rotation,
 * and authoritative single-occupant "King of Center Stage" ownership.
 */
public class BeystadiumBlockEntity extends BlockEntity {
    public static final int TARGET_POINTS = 3;
    public static final double CENTER_CLAIM_RADIUS = 0.88;
    public static final double CENTER_KEEP_RADIUS = 0.98;

    private String bladerA = "";
    private int scoreA = 0;
    private String bladerB = "";
    private int scoreB = 0;
    private int botRosterIndex = 0;
    private boolean purePvpMode = false;

    // Runtime authoritative single-occupant Center Stage holder (never >1 Beyblade on Center Stage!)
    private UUID centerKingUuid = null;
    private String centerKingLabel = "";
    private long lastCenterResolveTick = -1L;

    public record MatchScoreResult(String summary, boolean matchWon, String championName) {}

    public BeystadiumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WBBA_BEYSTADIUM.get(), pos, state);
    }

    public int nextBotRosterIndex(int rosterSize) {
        int idx = Math.floorMod(botRosterIndex, Math.max(1, rosterSize));
        botRosterIndex = (idx + 1) % Math.max(1, rosterSize);
        setChanged();
        return idx;
    }

    public void resetMatchScore() {
        this.bladerA = "";
        this.scoreA = 0;
        this.bladerB = "";
        this.scoreB = 0;
        this.centerKingUuid = null;
        this.centerKingLabel = "";
        setChanged();
    }

    public UUID getCenterKingUuid() {
        return centerKingUuid;
    }

    public boolean isPurePvpMode() {
        return purePvpMode;
    }

    public void setPurePvpMode(boolean purePvpMode) {
        this.purePvpMode = purePvpMode;
        setChanged();
    }

    /**
     * Authoritative once-per-tick King of Center Stage resolver.
     * Guarantees strictly ONE Beyblade holds Center Stage at any time:
     * rival Defense/Stamina Beyblades are marked CONTENDER and must challenge/steal the spot!
     */
    public void resolveCenterStage(Level level, List<BeybladeEntity> activeBeys) {
        if (level == null || level.isClientSide) {
            return;
        }
        long now = level.getGameTime();
        if (now == lastCenterResolveTick) {
            return;
        }
        lastCenterResolveTick = now;

        if (activeBeys.isEmpty()) {
            this.centerKingUuid = null;
            this.centerKingLabel = "";
            return;
        }

        double cx = this.worldPosition.getX() + 0.5;
        double cz = this.worldPosition.getZ() + 0.5;

        BeybladeEntity currentKing = null;
        if (this.centerKingUuid != null) {
            for (BeybladeEntity b : activeBeys) {
                if (this.centerKingUuid.equals(b.getUUID())) {
                    double d = Math.hypot(b.getX() - cx, b.getZ() - cz);
                    if (d <= CENTER_KEEP_RADIUS) {
                        currentKing = b;
                    }
                    break;
                }
            }
        }

        if (currentKing == null) {
            UUID prevKingUuid = this.centerKingUuid;
            String prevKingLabel = this.centerKingLabel;
            double maxClaim = prevKingUuid != null ? 1.28 : CENTER_CLAIM_RADIUS;

            BeybladeEntity best = null;
            double bestScore = Double.MAX_VALUE;
            for (BeybladeEntity b : activeBeys) {
                if (prevKingUuid != null && prevKingUuid.equals(b.getUUID())) {
                    continue; // Knocked out of center — let a challenger steal first!
                }
                double d = Math.hypot(b.getX() - cx, b.getZ() - cz);
                if (d <= maxClaim) {
                    boolean centerType = b.getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE
                            || b.getEffectiveType() == BeybladeCatalog.BeybladeType.STAMINA;
                    double score = d - (centerType ? 0.22 : 0.0);
                    if (score < bestScore) {
                        bestScore = score;
                        best = b;
                    }
                }
            }

            if (best != null) {
                this.centerKingUuid = best.getUUID();
                this.centerKingLabel = best.getOwnerName() + "'s " + best.getSpec().displayName();
                currentKing = best;
                if (prevKingUuid != null && !prevKingUuid.equals(best.getUUID())) {
                    best.onStoleCenterStage(prevKingLabel);
                } else if (activeBeys.size() >= 2) {
                    best.onClaimedCenterStage();
                }
            } else {
                this.centerKingUuid = null;
                this.centerKingLabel = "";
            }
        }

        for (BeybladeEntity b : activeBeys) {
            if (currentKing != null && b == currentKing) {
                b.setCenterRole(BeybladeEntity.CENTER_ROLE_KING);
            } else if (currentKing != null && (b.getEffectiveType() == BeybladeCatalog.BeybladeType.DEFENSE
                    || b.getEffectiveType() == BeybladeCatalog.BeybladeType.STAMINA)) {
                b.setCenterRole(BeybladeEntity.CENTER_ROLE_CONTENDER);
            } else {
                b.setCenterRole(BeybladeEntity.CENTER_ROLE_NONE);
            }
        }
    }

    /**
     * Records round points (+2 Burst Finish, +1 Ring-Out / Survivor) and checks for a First-to-3 Match Winner.
     */
    public MatchScoreResult recordRoundWin(String winnerName, String loserName, int points) {
        String w = (winnerName == null || winnerName.isBlank()) ? "Blader 1" : winnerName;
        String l = (loserName == null || loserName.isBlank()) ? "Blader 2" : loserName;

        if (bladerA.isEmpty()) {
            bladerA = w;
            bladerB = l;
            scoreA = 0;
            scoreB = 0;
        } else if (!bladerA.equals(w) && !bladerB.equals(w)) {
            // New matchup started on this stadium
            bladerA = w;
            bladerB = l;
            scoreA = 0;
            scoreB = 0;
        } else if (bladerB.isEmpty() && !bladerA.equals(l)) {
            bladerB = l;
        }

        if (bladerA.equals(w)) {
            scoreA += points;
        } else {
            scoreB += points;
        }

        int winScore = bladerA.equals(w) ? scoreA : scoreB;
        int loseScore = bladerA.equals(w) ? scoreB : scoreA;
        String line = bladerA + " " + scoreA + " - " + scoreB + " " + bladerB;

        if (winScore >= TARGET_POINTS) {
            String finalSummary = "MATCH WINNER: " + w + " (" + winScore + " - " + loseScore + ")!";
            resetMatchScore();
            return new MatchScoreResult(finalSummary, true, w);
        }
        setChanged();
        return new MatchScoreResult("WBBA Score: " + line + " (First to " + TARGET_POINTS + " pts)", false, "");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("BladerA", bladerA);
        tag.putInt("ScoreA", scoreA);
        tag.putString("BladerB", bladerB);
        tag.putInt("ScoreB", scoreB);
        tag.putInt("BotIdx", botRosterIndex);
        tag.putBoolean("PurePvp", purePvpMode);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bladerA = tag.getString("BladerA");
        this.scoreA = tag.getInt("ScoreA");
        this.bladerB = tag.getString("BladerB");
        this.scoreB = tag.getInt("ScoreB");
        this.botRosterIndex = tag.getInt("BotIdx");
        this.purePvpMode = tag.getBoolean("PurePvp");
    }
}

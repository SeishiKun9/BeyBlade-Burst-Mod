package com.beybladeburst.mod.block;

import com.beybladeburst.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Center BlockEntity for the giant 7x7 Anime WBBA Tournament Beystadium.
 * Holds the persistent Best-of-3 (First to 3 Points) WBBA PvP match scoreboard
 * and solo AI Bot sparring roster rotation.
 */
public class BeystadiumBlockEntity extends BlockEntity {
    public static final int TARGET_POINTS = 3;

    private String bladerA = "";
    private int scoreA = 0;
    private String bladerB = "";
    private int scoreB = 0;
    private int botRosterIndex = 0;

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
        setChanged();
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
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bladerA = tag.getString("BladerA");
        this.scoreA = tag.getInt("ScoreA");
        this.bladerB = tag.getString("BladerB");
        this.scoreB = tag.getInt("ScoreB");
        this.botRosterIndex = tag.getInt("BotIdx");
    }
}

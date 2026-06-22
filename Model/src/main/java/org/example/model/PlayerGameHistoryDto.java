package org.example.model;

import java.util.List;

public class PlayerGameHistoryDto {

    private long gameId;
    private int rounds;
    private int totalPoints;
    private List<Integer> positions;
    private List<Integer> roundScores;

    public PlayerGameHistoryDto() {
    }

    public PlayerGameHistoryDto(long gameId, int rounds, int totalPoints,
                                List<Integer> positions, List<Integer> roundScores) {
        this.gameId = gameId;
        this.rounds = rounds;
        this.totalPoints = totalPoints;
        this.positions = positions;
        this.roundScores = roundScores;
    }

    public long getGameId() {
        return gameId;
    }

    public void setGameId(long gameId) {
        this.gameId = gameId;
    }

    public int getRounds() {
        return rounds;
    }

    public void setRounds(int rounds) {
        this.rounds = rounds;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public List<Integer> getPositions() {
        return positions;
    }

    public void setPositions(List<Integer> positions) {
        this.positions = positions;
    }

    public List<Integer> getRoundScores() {
        return roundScores;
    }

    public void setRoundScores(List<Integer> roundScores) {
        this.roundScores = roundScores;
    }
}

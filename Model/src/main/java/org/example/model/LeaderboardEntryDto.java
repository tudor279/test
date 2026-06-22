package org.example.model;

import java.time.LocalDateTime;

public class LeaderboardEntryDto {

    private long gameId;
    private String alias;
    private LocalDateTime startTime;
    private int totalMoney;
    private int rank;

    public LeaderboardEntryDto() {
    }

    public LeaderboardEntryDto(long gameId, String alias, LocalDateTime startTime, int totalMoney, int rank) {
        this.gameId = gameId;
        this.alias = alias;
        this.startTime = startTime;
        this.totalMoney = totalMoney;
        this.rank = rank;
    }

    public long getGameId() {
        return gameId;
    }

    public void setGameId(long gameId) {
        this.gameId = gameId;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public int getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(int totalMoney) {
        this.totalMoney = totalMoney;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}

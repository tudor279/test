package org.example.model;

import jakarta.persistence.*;

@Entity
@Table(name = "round_moves")
public class RoundMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_id", nullable = false)
    private Long gameId;

    @Column(name = "round_num", nullable = false)
    private int roundNum;

    @Column(name = "player_alias", nullable = false, length = 50)
    private String playerAlias;

    @Column(name = "roll_value", nullable = false)
    private int rollValue;

    @Column(name = "position_after", nullable = false)
    private int positionAfter;

    @Column(name = "points_scored", nullable = false)
    private int pointsScored;

    public RoundMove() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public int getRoundNum() {
        return roundNum;
    }

    public void setRoundNum(int roundNum) {
        this.roundNum = roundNum;
    }

    public String getPlayerAlias() {
        return playerAlias;
    }

    public void setPlayerAlias(String playerAlias) {
        this.playerAlias = playerAlias;
    }

    public int getRollValue() {
        return rollValue;
    }

    public void setRollValue(int rollValue) {
        this.rollValue = rollValue;
    }

    public int getPositionAfter() {
        return positionAfter;
    }

    public void setPositionAfter(int positionAfter) {
        this.positionAfter = positionAfter;
    }

    public int getPointsScored() {
        return pointsScored;
    }

    public void setPointsScored(int pointsScored) {
        this.pointsScored = pointsScored;
    }
}

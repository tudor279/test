package org.example.model;

import jakarta.persistence.*;

@Entity
@Table(name = "game_players", uniqueConstraints = @UniqueConstraint(columnNames = {"game_id", "alias"}))
public class GamePlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_id", nullable = false)
    private Long gameId;

    @Column(nullable = false, length = 50)
    private String alias;

    @Column(name = "join_order", nullable = false)
    private int joinOrder;

    @Column(nullable = false)
    private int position;

    @Column(name = "total_points", nullable = false)
    private int totalPoints;

    @Column(name = "has_rolled", nullable = false)
    private boolean hasRolled;

    @Column(name = "visited_positions", length = 100)
    private String visitedPositions;

    public GamePlayer() {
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

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public int getJoinOrder() {
        return joinOrder;
    }

    public void setJoinOrder(int joinOrder) {
        this.joinOrder = joinOrder;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public boolean isHasRolled() {
        return hasRolled;
    }

    public void setHasRolled(boolean hasRolled) {
        this.hasRolled = hasRolled;
    }

    public String getVisitedPositions() {
        return visitedPositions;
    }

    public void setVisitedPositions(String visitedPositions) {
        this.visitedPositions = visitedPositions;
    }
}

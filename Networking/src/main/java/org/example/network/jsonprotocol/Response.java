package org.example.network.jsonprotocol;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;

import java.util.List;

public class Response {

    private ResponseType type;
    private String message;
    private Player player;
    private GameStateDto gameState;
    private List<LeaderboardEntryDto> leaderboard;

    public Response() {
    }

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public GameStateDto getGameState() {
        return gameState;
    }

    public void setGameState(GameStateDto gameState) {
        this.gameState = gameState;
    }

    public List<LeaderboardEntryDto> getLeaderboard() {
        return leaderboard;
    }

    public void setLeaderboard(List<LeaderboardEntryDto> leaderboard) {
        this.leaderboard = leaderboard;
    }
}

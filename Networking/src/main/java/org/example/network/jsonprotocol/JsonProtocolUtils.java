package org.example.network.jsonprotocol;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;

import java.util.List;

public final class JsonProtocolUtils {

    private JsonProtocolUtils() {
    }

    public static Request loginRequest(Player player) {
        Request request = new Request();
        request.setType(RequestType.LOGIN);
        request.setPlayer(player);
        return request;
    }

    public static Request logoutRequest(Player player) {
        Request request = new Request();
        request.setType(RequestType.LOGOUT);
        request.setPlayer(player);
        return request;
    }

    public static Request startGameRequest(String alias) {
        Request request = new Request();
        request.setType(RequestType.START_GAME);
        request.setAlias(alias);
        return request;
    }

    public static Request rollRequest(long gameId, String alias) {
        Request request = new Request();
        request.setType(RequestType.ROLL);
        request.setGameId(gameId);
        request.setAlias(alias);
        return request;
    }

    public static Request leaderboardRequest(String alias) {
        Request request = new Request();
        request.setType(RequestType.GET_LEADERBOARD);
        request.setAlias(alias);
        return request;
    }

    public static Response ok(Player player) {
        Response response = new Response();
        response.setType(ResponseType.OK);
        response.setPlayer(player);
        return response;
    }

    public static Response error(String message) {
        Response response = new Response();
        response.setType(ResponseType.ERROR);
        response.setMessage(message);
        return response;
    }

    public static Response gameState(GameStateDto state) {
        Response response = new Response();
        response.setType(ResponseType.GAME_STATE);
        response.setGameState(state);
        return response;
    }

    public static Response leaderboard(List<LeaderboardEntryDto> entries) {
        Response response = new Response();
        response.setType(ResponseType.LEADERBOARD);
        response.setLeaderboard(entries);
        return response;
    }

    public static Response leaderboardUpdate(List<LeaderboardEntryDto> entries) {
        Response response = new Response();
        response.setType(ResponseType.LEADERBOARD_UPDATE);
        response.setLeaderboard(entries);
        return response;
    }
}

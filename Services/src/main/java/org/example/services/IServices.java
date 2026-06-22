package org.example.services;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;

import java.util.List;

public interface IServices {

    Player login(Player player) throws AppException;

    void logout(Player player) throws AppException;

    GameStateDto startGame(String alias) throws AppException;

    GameStateDto roll(long gameId, String alias) throws AppException;

    List<LeaderboardEntryDto> getLeaderboard(String alias) throws AppException;

    void addObserver(IObserver observer);

    void removeObserver(IObserver observer);
}

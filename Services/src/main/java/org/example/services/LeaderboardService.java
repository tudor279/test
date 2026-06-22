package org.example.services;

import org.example.model.Game;
import org.example.model.GamePlayer;
import org.example.model.LeaderboardEntryDto;
import org.example.persistence.GameRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardService {

    private final GameRepository gameRepository;

    public LeaderboardService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public List<LeaderboardEntryDto> buildLeaderboard(String currentAlias) {
        List<Game> finishedGames = gameRepository.findAllFinishedGames();
        List<LeaderboardEntryDto> entries = new ArrayList<>();

        for (Game game : finishedGames) {
            List<GamePlayer> players = gameRepository.findPlayersByGame(game.getId());
            if (players.isEmpty()) {
                continue;
            }
            GamePlayer player = players.get(0);
            LeaderboardEntryDto entry = new LeaderboardEntryDto();
            entry.setGameId(game.getId());
            entry.setAlias(player.getAlias());
            entry.setStartTime(game.getStartTime());
            entry.setTotalMoney(player.getTotalPoints());
            entries.add(entry);
        }

        entries.sort(Comparator
                .comparingInt(LeaderboardEntryDto::getTotalMoney).reversed()
                .thenComparing(LeaderboardEntryDto::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())));

        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }

        if (currentAlias != null) {
            for (LeaderboardEntryDto entry : entries) {
                if (currentAlias.equals(entry.getAlias())) {
                    entry.setRank(entry.getRank());
                }
            }
        }

        return entries;
    }

    public int findRankForAlias(String alias, List<LeaderboardEntryDto> leaderboard) {
        return leaderboard.stream()
                .filter(e -> alias.equals(e.getAlias()))
                .mapToInt(LeaderboardEntryDto::getRank)
                .findFirst()
                .orElse(-1);
    }
}

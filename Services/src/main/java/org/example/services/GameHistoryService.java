package org.example.services;

import org.example.model.PlayerGameHistoryDto;
import org.example.model.RoundMove;
import org.example.model.GamePlayer;
import org.example.persistence.GameRepository;
import org.example.persistence.RoundMoveRepository;

import java.util.ArrayList;
import java.util.List;

public class GameHistoryService {

    private final GameRepository gameRepository;
    private final RoundMoveRepository roundMoveRepository;

    public GameHistoryService(GameRepository gameRepository, RoundMoveRepository roundMoveRepository) {
        this.gameRepository = gameRepository;
        this.roundMoveRepository = roundMoveRepository;
    }

    public List<PlayerGameHistoryDto> getFinishedGamesForPlayer(String alias) {
        List<Long> gameIds = gameRepository.findFinishedGameIdsByPlayer(alias);
        List<PlayerGameHistoryDto> result = new ArrayList<>();

        for (Long gameId : gameIds) {
            List<RoundMove> moves = roundMoveRepository.findByGameIdAndPlayer(gameId, alias);
            List<Integer> positions = new ArrayList<>();
            List<Integer> roundScores = new ArrayList<>();

            for (RoundMove move : moves) {
                positions.add(move.getPositionAfter());
                roundScores.add(move.getPointsScored());
            }

            int finalTotal = gameRepository.findPlayerInGame(gameId, alias)
                    .map(GamePlayer::getTotalPoints)
                    .orElse(50);

            result.add(new PlayerGameHistoryDto(
                    gameId,
                    moves.size(),
                    finalTotal,
                    positions,
                    roundScores
            ));
        }

        return result;
    }
}

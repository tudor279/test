package org.example.services;

import org.example.model.*;
import org.example.persistence.GameConfigRepository;
import org.example.persistence.GameRepository;
import org.example.persistence.RoundMoveRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class SinglePlayerGameService {

    public static final int STARTING_MONEY = 50;
    public static final int MAX_ROUNDS = 3;
    public static final int LAP_BONUS = 5;
    public static final int BOARD_SIZE = 5;

    private final LoginService loginService;
    private final GameRepository gameRepository;
    private final GameConfigRepository gameConfigRepository;
    private final RoundMoveRepository roundMoveRepository;
    private final LeaderboardService leaderboardService;
    private final List<IObserver> observers = new CopyOnWriteArrayList<>();

    public SinglePlayerGameService(LoginService loginService,
                                   GameRepository gameRepository,
                                   GameConfigRepository gameConfigRepository,
                                   RoundMoveRepository roundMoveRepository,
                                   LeaderboardService leaderboardService) {
        this.loginService = loginService;
        this.gameRepository = gameRepository;
        this.gameConfigRepository = gameConfigRepository;
        this.roundMoveRepository = roundMoveRepository;
        this.leaderboardService = leaderboardService;
    }

    public void addObserver(IObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }

    public GameStateDto startGame(String alias) throws AppException {
        loginService.login(alias);

        GameConfig config = gameConfigRepository.findRandom()
                .orElseThrow(() -> new AppException("Nu exista configuratii de joc in baza de date."));

        Game game = new Game();
        game.setN(1);
        game.setSelectedConfigId(config.getId());
        game.setStatusEnum(GameStatus.PLAYING);
        game.setCurrentRound(0);
        game.setStartTime(java.time.LocalDateTime.now());
        game = gameRepository.save(game);

        GamePlayer player = new GamePlayer();
        player.setGameId(game.getId());
        player.setAlias(alias.trim());
        player.setJoinOrder(1);
        player.setPosition(0);
        player.setTotalPoints(STARTING_MONEY);
        player.setHasRolled(false);
        player.setVisitedPositions("");
        gameRepository.addPlayer(player);

        return toState(game, player, config, 0, 0, false);
    }

    public GameStateDto roll(long gameId, String alias) throws AppException {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new AppException("Jocul nu exista."));
        if (!GameStatus.PLAYING.name().equals(game.getStatus())) {
            throw new AppException("Jocul nu este activ.");
        }
        if (game.getCurrentRound() >= MAX_ROUNDS) {
            throw new AppException("Jocul s-a terminat deja.");
        }

        GamePlayer player = gameRepository.findPlayerInGame(gameId, alias)
                .orElseThrow(() -> new AppException("Jucatorul nu participa la acest joc."));

        GameConfig config = gameConfigRepository.findById(game.getSelectedConfigId())
                .orElseThrow(() -> new AppException("Configuratia jocului nu exista."));
        int[] values = ConfigService.parseValues(config.getValuesText());

        int roll = ThreadLocalRandom.current().nextInt(1, 4);
        int rawPosition = player.getPosition() + roll;
        int boardPosition = rawPosition;
        int roundScore = 0;

        if (rawPosition > BOARD_SIZE) {
            roundScore += LAP_BONUS;
            boardPosition = rawPosition - BOARD_SIZE;
        }

        Set<Integer> visited = parseVisited(player.getVisitedPositions());
        if (boardPosition >= 1 && boardPosition <= BOARD_SIZE) {
            if (visited.contains(boardPosition)) {
                // deja vizitata - fara schimbare de bani
            } else {
                roundScore -= values[boardPosition - 1];
                visited.add(boardPosition);
                player.setVisitedPositions(formatVisited(visited));
            }
        }

        player.setPosition(rawPosition);
        player.setTotalPoints(player.getTotalPoints() + roundScore);
        player.setHasRolled(true);
        gameRepository.updatePlayer(player);

        int roundNum = game.getCurrentRound() + 1;
        game.setCurrentRound(roundNum);

        RoundMove move = new RoundMove();
        move.setGameId(gameId);
        move.setRoundNum(roundNum);
        move.setPlayerAlias(alias);
        move.setRollValue(roll);
        move.setPositionAfter(boardPosition);
        move.setPointsScored(roundScore);
        roundMoveRepository.save(move);

        boolean finished = roundNum >= MAX_ROUNDS;
        if (finished) {
            game.setStatusEnum(GameStatus.FINISHED);
            game.setEndTime(java.time.LocalDateTime.now());
            gameRepository.save(game);
            notifyLeaderboardChanged();
        } else {
            gameRepository.save(game);
        }

        return toState(game, player, config, roll, roundScore, finished);
    }

    public List<LeaderboardEntryDto> getLeaderboard(String alias) throws AppException {
        loginService.login(alias);
        return leaderboardService.buildLeaderboard(alias);
    }

    private void notifyLeaderboardChanged() {
        List<LeaderboardEntryDto> leaderboard = leaderboardService.buildLeaderboard(null);
        for (IObserver observer : observers) {
            observer.onLeaderboardUpdated(leaderboard);
        }
    }

    private GameStateDto toState(Game game, GamePlayer player, GameConfig config,
                                 int lastRoll, int lastRoundScore, boolean finished) {
        GameStateDto dto = new GameStateDto();
        dto.setGameId(game.getId());
        dto.setAlias(player.getAlias());
        dto.setMoney(player.getTotalPoints());
        dto.setPosition(player.getPosition());
        dto.setCurrentRound(game.getCurrentRound());
        dto.setMaxRounds(MAX_ROUNDS);
        dto.setStatus(game.getStatus());
        dto.setConfigValues(parseConfigValues(config.getValuesText()));
        dto.setLastRoll(lastRoll);
        dto.setLastRoundScore(lastRoundScore);
        dto.setFinished(finished);
        return dto;
    }

    private Set<Integer> parseVisited(String visitedPositions) {
        Set<Integer> visited = new HashSet<>();
        if (visitedPositions == null || visitedPositions.isBlank()) {
            return visited;
        }
        for (String part : visitedPositions.split(",")) {
            if (!part.isBlank()) {
                visited.add(Integer.parseInt(part.trim()));
            }
        }
        return visited;
    }

    private String formatVisited(Set<Integer> visited) {
        List<Integer> sorted = new ArrayList<>(visited);
        sorted.sort(Integer::compareTo);
        return sorted.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Integer> parseConfigValues(String valuesText) {
        try {
            return Arrays.stream(ConfigService.parseValues(valuesText))
                    .boxed()
                    .collect(Collectors.toList());
        } catch (AppException e) {
            throw new IllegalStateException(e);
        }
    }
}

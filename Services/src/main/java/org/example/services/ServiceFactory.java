package org.example.services;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;
import org.example.persistence.GameConfigRepository;
import org.example.persistence.GameRepository;
import org.example.persistence.PlayerRepository;
import org.example.persistence.RoundMoveRepository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServiceFactory {

    private static final ServiceFactory INSTANCE = new ServiceFactory();

    private final PlayerRepository playerRepository = new PlayerRepository();
    private final GameConfigRepository gameConfigRepository = new GameConfigRepository();
    private final GameRepository gameRepository = new GameRepository();
    private final RoundMoveRepository roundMoveRepository = new RoundMoveRepository();

    private final LoginService loginService = new LoginService(playerRepository);
    private final ConfigService configService = new ConfigService(gameConfigRepository);
    private final GameHistoryService gameHistoryService = new GameHistoryService(gameRepository, roundMoveRepository);
    private final LeaderboardService leaderboardService = new LeaderboardService(gameRepository);
    private final SinglePlayerGameService singlePlayerGameService = new SinglePlayerGameService(
            loginService, gameRepository, gameConfigRepository, roundMoveRepository, leaderboardService);

    private final Map<String, Player> activeSessions = new ConcurrentHashMap<>();

    private ServiceFactory() {
    }

    public static ServiceFactory getInstance() {
        return INSTANCE;
    }

    public LoginService getLoginService() {
        return loginService;
    }

    public ConfigService getConfigService() {
        return configService;
    }

    public GameHistoryService getGameHistoryService() {
        return gameHistoryService;
    }

    public SinglePlayerGameService getSinglePlayerGameService() {
        return singlePlayerGameService;
    }

    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    public IServices createSocketServices() {
        return new SocketServicesFacade(loginService, singlePlayerGameService, activeSessions);
    }

    private static class SocketServicesFacade implements IServices {

        private final LoginService loginService;
        private final SinglePlayerGameService gameService;
        private final Map<String, Player> activeSessions;

        SocketServicesFacade(LoginService loginService,
                             SinglePlayerGameService gameService,
                             Map<String, Player> activeSessions) {
            this.loginService = loginService;
            this.gameService = gameService;
            this.activeSessions = activeSessions;
        }

        @Override
        public Player login(Player player) throws AppException {
            Player loggedIn = loginService.login(player.getAlias());
            activeSessions.put(loggedIn.getAlias(), loggedIn);
            return loggedIn;
        }

        @Override
        public void logout(Player player) throws AppException {
            if (player != null && player.getAlias() != null) {
                activeSessions.remove(player.getAlias());
            }
        }

        @Override
        public GameStateDto startGame(String alias) throws AppException {
            return gameService.startGame(alias);
        }

        @Override
        public GameStateDto roll(long gameId, String alias) throws AppException {
            return gameService.roll(gameId, alias);
        }

        @Override
        public List<LeaderboardEntryDto> getLeaderboard(String alias) throws AppException {
            return gameService.getLeaderboard(alias);
        }

        @Override
        public void addObserver(IObserver observer) {
            gameService.addObserver(observer);
        }

        @Override
        public void removeObserver(IObserver observer) {
            gameService.removeObserver(observer);
        }
    }
}

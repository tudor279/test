package org.example.network.jsonprotocol;

import org.example.model.LeaderboardEntryDto;
import org.example.network.GsonUtil;
import org.example.services.AppException;
import org.example.services.IObserver;
import org.example.services.IServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.function.Consumer;

public class ClientJsonWorker {

    private static final Logger LOG = LoggerFactory.getLogger(ClientJsonWorker.class);

    private final IServices services;

    public ClientJsonWorker(IServices services) {
        this.services = services;
    }

    public void handle(Socket socket) {
        LOG.info("Client conectat: {}", socket.getRemoteSocketAddress());
        try (Socket client = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(client.getOutputStream()), true)) {

            IObserver pushObserver = leaderboard -> send(writer, JsonProtocolUtils.leaderboardUpdate(leaderboard));
            services.addObserver(pushObserver);

            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    Response response = processLine(line);
                    send(writer, response);
                }
            } finally {
                services.removeObserver(pushObserver);
            }
        } catch (IOException e) {
            LOG.debug("Conexiune inchisa: {}", e.getMessage());
        }
    }

    private Response processLine(String line) {
        try {
            Request request = GsonUtil.gson().fromJson(line, Request.class);
            if (request == null || request.getType() == null) {
                return JsonProtocolUtils.error("Cerere invalida.");
            }
            return switch (request.getType()) {
                case LOGIN -> {
                    if (request.getPlayer() == null || request.getPlayer().getAlias() == null) {
                        yield JsonProtocolUtils.error("Alias lipsa.");
                    }
                    yield JsonProtocolUtils.ok(services.login(request.getPlayer()));
                }
                case LOGOUT -> {
                    services.logout(request.getPlayer());
                    yield JsonProtocolUtils.ok(request.getPlayer());
                }
                case START_GAME -> {
                    String alias = request.getAlias();
                    if (alias == null && request.getPlayer() != null) {
                        alias = request.getPlayer().getAlias();
                    }
                    yield JsonProtocolUtils.gameState(services.startGame(alias));
                }
                case ROLL -> {
                    if (request.getGameId() == null) {
                        yield JsonProtocolUtils.error("gameId lipsa.");
                    }
                    String alias = request.getAlias();
                    if (alias == null && request.getPlayer() != null) {
                        alias = request.getPlayer().getAlias();
                    }
                    yield JsonProtocolUtils.gameState(services.roll(request.getGameId(), alias));
                }
                case GET_LEADERBOARD -> {
                    String alias = request.getAlias();
                    if (alias == null && request.getPlayer() != null) {
                        alias = request.getPlayer().getAlias();
                    }
                    yield JsonProtocolUtils.leaderboard(services.getLeaderboard(alias));
                }
            };
        } catch (AppException e) {
            return JsonProtocolUtils.error(e.getMessage());
        } catch (Exception e) {
            LOG.error("Eroare procesare cerere: {}", e.getMessage(), e);
            return JsonProtocolUtils.error("Eroare server: " + e.getMessage());
        }
    }

    private void send(PrintWriter writer, Response response) {
        writer.println(GsonUtil.gson().toJson(response));
    }
}

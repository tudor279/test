package org.example.network.jsonprotocol;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;
import org.example.network.GsonUtil;
import org.example.services.AppException;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class ServicesJsonProxy {

    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Thread pushThread;
    private volatile Consumer<Response> pushListener;
    private final BlockingQueue<Response> pendingResponses = new LinkedBlockingQueue<>();

    public ServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        if (socket != null && !socket.isClosed()) {
            return;
        }
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        startPushThread();
    }

    public void disconnect() {
        if (pushThread != null) {
            pushThread.interrupt();
        }
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        socket = null;
        reader = null;
        writer = null;
    }

    public void setPushListener(Consumer<Response> pushListener) {
        this.pushListener = pushListener;
    }

    public Player login(Player player) throws AppException, IOException {
        connect();
        Response response = sendAndWait(JsonProtocolUtils.loginRequest(player));
        return extractPlayer(response);
    }

    public void logout(Player player) throws AppException, IOException {
        if (socket == null) {
            return;
        }
        sendAndWait(JsonProtocolUtils.logoutRequest(player));
        disconnect();
    }

    public GameStateDto startGame(String alias) throws AppException, IOException {
        connect();
        Response response = sendAndWait(JsonProtocolUtils.startGameRequest(alias));
        return extractGameState(response);
    }

    public GameStateDto roll(long gameId, String alias) throws AppException, IOException {
        Response response = sendAndWait(JsonProtocolUtils.rollRequest(gameId, alias));
        return extractGameState(response);
    }

    public List<LeaderboardEntryDto> getLeaderboard(String alias) throws AppException, IOException {
        Response response = sendAndWait(JsonProtocolUtils.leaderboardRequest(alias));
        if (response.getType() == ResponseType.ERROR) {
            throw new AppException(response.getMessage());
        }
        return response.getLeaderboard();
    }

    private Response sendAndWait(Request request) throws AppException, IOException {
        if (writer == null) {
            throw new IOException("Nu exista conexiune la server.");
        }
        writer.println(GsonUtil.gson().toJson(request));
        try {
            Response response = pendingResponses.poll(30, TimeUnit.SECONDS);
            if (response == null) {
                throw new AppException("Timeout asteptare raspuns server.");
            }
            if (response.getType() == ResponseType.ERROR) {
                throw new AppException(response.getMessage());
            }
            return response;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AppException("Operatie intrerupta.");
        }
    }

    private void startPushThread() {
        pushThread = new Thread(() -> {
            try {
                String line;
                while (!Thread.currentThread().isInterrupted() && (line = reader.readLine()) != null) {
                    Response response = GsonUtil.gson().fromJson(line, Response.class);
                    if (response.getType() == ResponseType.LEADERBOARD_UPDATE && pushListener != null) {
                        pushListener.accept(response);
                    } else {
                        pendingResponses.offer(response);
                    }
                }
            } catch (IOException ignored) {
            }
        }, "json-proxy-reader");
        pushThread.setDaemon(true);
        pushThread.start();
    }

    private Player extractPlayer(Response response) throws AppException {
        if (response.getType() != ResponseType.OK || response.getPlayer() == null) {
            throw new AppException(response.getMessage() != null ? response.getMessage() : "Login esuat.");
        }
        return response.getPlayer();
    }

    private GameStateDto extractGameState(Response response) throws AppException {
        if (response.getType() != ResponseType.GAME_STATE || response.getGameState() == null) {
            throw new AppException(response.getMessage() != null ? response.getMessage() : "Raspuns invalid.");
        }
        return response.getGameState();
    }
}

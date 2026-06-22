package org.example.network.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public abstract class AbstractServer implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(AbstractServer.class);

    private final int port;
    private ServerSocket serverSocket;
    private volatile boolean running;

    protected AbstractServer(int port) {
        this.port = port;
    }

    public void start() throws ServerException {
        try {
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(port));
            running = true;
            Thread thread = new Thread(this, "tcp-server-" + port);
            thread.setDaemon(true);
            thread.start();
            LOG.info("Server TCP pornit pe portul {}", port);
        } catch (IOException e) {
            throw new ServerException("Nu pot porni serverul pe portul " + port, e);
        }
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                LOG.warn("Eroare la oprirea serverului: {}", e.getMessage());
            }
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                Socket client = serverSocket.accept();
                handleClient(client);
            } catch (IOException e) {
                if (running) {
                    LOG.error("Eroare accept conexiune: {}", e.getMessage());
                }
            }
        }
    }

    protected abstract void handleClient(Socket client);
}

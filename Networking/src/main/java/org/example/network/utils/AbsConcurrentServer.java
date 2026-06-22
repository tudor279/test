package org.example.network.utils;

import org.example.network.jsonprotocol.ClientJsonWorker;

import java.net.Socket;

public class AbsConcurrentServer extends AbstractServer {

    private final ClientJsonWorker workerFactory;

    public AbsConcurrentServer(int port, ClientJsonWorker workerFactory) {
        super(port);
        this.workerFactory = workerFactory;
    }

    @Override
    protected void handleClient(Socket client) {
        Thread thread = new Thread(() -> workerFactory.handle(client), "client-worker");
        thread.setDaemon(true);
        thread.start();
    }
}

package org.example.network.utils;

public class JsonConcurrentServer extends AbsConcurrentServer {

    public JsonConcurrentServer(int port, org.example.network.jsonprotocol.ClientJsonWorker worker) {
        super(port, worker);
    }
}

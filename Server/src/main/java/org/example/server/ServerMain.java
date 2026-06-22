package org.example.server;

import org.example.network.jsonprotocol.ClientJsonWorker;
import org.example.network.utils.JsonConcurrentServer;
import org.example.network.utils.ServerException;
import org.example.persistence.PersistenceBootstrap;
import org.example.rest.RestServer;
import org.example.services.IServices;
import org.example.services.ServiceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ServerMain {

    private static final Logger LOG = LoggerFactory.getLogger(ServerMain.class);

    private JsonConcurrentServer jsonServer;
    private RestServer restServer;

    public static void main(String[] args) {
        new ServerMain().start();
    }

    public void start() {
        PersistenceBootstrap.init();

        Properties props = loadProperties();
        int gamePort = Integer.parseInt(props.getProperty("game.port", "9090"));
        int restPort = Integer.parseInt(props.getProperty("server.port", "8080"));

        PortReleaseUtil.releasePorts(gamePort, restPort);

        IServices services = ServiceFactory.getInstance().createSocketServices();
        ClientJsonWorker worker = new ClientJsonWorker(services);
        jsonServer = new JsonConcurrentServer(gamePort, worker);

        try {
            jsonServer.start();
            LOG.info("JSON socket pornit pe {}", gamePort);
        } catch (ServerException e) {
            PortReleaseUtil.releasePort(gamePort);
            try {
                jsonServer.start();
                LOG.info("JSON socket pornit pe {} (dupa eliberare port)", gamePort);
            } catch (ServerException ex) {
                LOG.error("Nu pot porni socket server pe {}: {}", gamePort, ex.getMessage());
            }
        }

        restServer = new RestServer();
        if (!startRestServer(restPort)) {
            PortReleaseUtil.releasePort(restPort);
            restServer = new RestServer();
            if (!startRestServer(restPort)) {
                LOG.error("Nu pot porni REST server pe {}", restPort);
                return;
            }
        }

        Runtime.getRuntime().addShutdownHook(new Thread(this::stop));

        synchronized (ServerMain.class) {
            try {
                ServerMain.class.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private boolean startRestServer(int restPort) {
        try {
            restServer.start(restPort);
            return true;
        } catch (Exception e) {
            LOG.warn("Portul {} ocupat sau REST indisponibil: {}", restPort, e.getMessage());
            return false;
        }
    }

    public void stop() {
        if (jsonServer != null) {
            jsonServer.stop();
        }
        if (restServer != null) {
            restServer.stop();
        }
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("server.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOG.warn("Nu pot incarca server.properties: {}", e.getMessage());
        }
        return props;
    }
}

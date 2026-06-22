package org.example.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestServer {

    private static final Logger LOG = LoggerFactory.getLogger(RestServer.class);

    private ConfigurableApplicationContext context;

    public void start(int port) {
        context = SpringApplication.run(RestApplication.class,
                "--server.port=" + port,
                "--spring.main.banner-mode=off");
        LOG.info("REST server pornit pe {}", port);
    }

    public void stop() {
        if (context != null) {
            context.close();
        }
    }
}

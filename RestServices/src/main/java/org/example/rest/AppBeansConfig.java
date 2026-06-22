package org.example.rest;

import org.example.services.ConfigService;
import org.example.services.GameHistoryService;
import org.example.services.ServiceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppBeansConfig {

    @Bean
    public GameHistoryService gameHistoryService() {
        return ServiceFactory.getInstance().getGameHistoryService();
    }

    @Bean
    public ConfigService configService() {
        return ServiceFactory.getInstance().getConfigService();
    }
}

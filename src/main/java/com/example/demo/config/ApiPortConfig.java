package com.example.demo.config;

import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Ouvre un second connecteur Tomcat dédié à l'API d'export (hors tunnel Cloudflare). */
@Configuration
public class ApiPortConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> apiConnectorCustomizer(
            @Value("${app.api.port}") int apiPort,
            @Value("${server.port:8080}") int serverPort) {
        return factory -> {
            if (apiPort == serverPort) {
                throw new IllegalStateException("API_PORT doit être différent du port web (" + serverPort + ").");
            }
            Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            connector.setPort(apiPort);
            factory.addAdditionalConnectors(connector);
        };
    }
}

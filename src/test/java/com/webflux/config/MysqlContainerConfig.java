package com.webflux.config;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;

import java.io.File;

public class MysqlContainerConfig {
    @Container
    public static ComposeContainer dockerComposeContainer =
            new ComposeContainer( new File("src/test/resources/docker-compose-webflux-test.yml"))
            .withExposedService("mysql",3306, Wait.forListeningPorts())
                    .withExposedService("mongo",27017, Wait.forListeningPorts());

    static {
        dockerComposeContainer.start();
    }

    @DynamicPropertySource
    static void dynamicPropertiesOverride(DynamicPropertyRegistry registry) {
       String mysqlHost = dockerComposeContainer.getServiceHost("mysql",3306);
        String mongoHost =  dockerComposeContainer.getServiceHost("mongo", 27017);
        Integer mysqlPort = dockerComposeContainer.getServicePort("mysql",3306);
        Integer mongoPort =  dockerComposeContainer.getServicePort("mongo", 27017);
        registry.add("spring.r2dbc.mongo.url", () -> mongoHost);
        registry.add("spring.r2dbc.mongo.port", () -> mongoPort);
        registry.add("spring.r2dbc.url", () -> mysqlHost);
        registry.add("spring.r2dbc.port", () -> mysqlPort);
        registry.add("spring.flyway.url", () -> "jdbc:mysql://" + mysqlHost + ":" + mysqlPort);
    }
}

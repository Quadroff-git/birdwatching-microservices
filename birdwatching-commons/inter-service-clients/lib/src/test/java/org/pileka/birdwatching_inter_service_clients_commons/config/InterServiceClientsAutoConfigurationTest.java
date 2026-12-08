package org.pileka.birdwatching_inter_service_clients_commons.config;

import org.junit.jupiter.api.Test;
import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

class InterServiceClientsAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(InterServiceClientsAutoConfiguration.class))
            .withBean(RestClient.Builder.class, RestClient::builder)
            .withPropertyValues(
                    "api.gateway.host=localhost",
                    "api.gateway.port=8080",
                    "server.servlet.context-path=/api",
                    "api.paths.birds=/birds",
                    "api.paths.users=/users"
            );

    @Test
    void registersInterServiceClients() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(BirdClient.class);
            assertThat(context).hasSingleBean(UserClient.class);
        });
    }

    @Test
    void backsOffWhenApplicationDefinesItsOwnBirdClient() {
        runner.withBean(BirdClient.class, () -> id -> true)
                .run(context -> assertThat(context).hasSingleBean(BirdClient.class));
    }
}

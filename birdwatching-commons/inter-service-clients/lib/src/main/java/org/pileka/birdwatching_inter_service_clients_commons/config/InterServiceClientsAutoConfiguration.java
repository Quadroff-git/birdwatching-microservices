package org.pileka.birdwatching_inter_service_clients_commons.config;

import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.impl.BirdClientImpl;
import org.pileka.birdwatching_inter_service_clients_commons.client.impl.UserClientImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@AutoConfiguration
@ConditionalOnClass(RestClient.class)
public class InterServiceClientsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    BirdClient birdClient(RestClient.Builder builder,
                          @Value("${api.gateway.host}") String gatewayHost,
                          @Value("${api.gateway.port}") String gatewayPort,
                          @Value("${server.servlet.context-path}") String contextPath,
                          @Value("${api.paths.birds}") String birdsPath) {
        return new BirdClientImpl(builder, gatewayHost, gatewayPort, contextPath, birdsPath);
    }

    @Bean
    @ConditionalOnMissingBean
    UserClient userClient(RestClient.Builder builder,
                          @Value("${api.gateway.host}") String gatewayHost,
                          @Value("${api.gateway.port}") String gatewayPort,
                          @Value("${server.servlet.context-path}") String contextPath,
                          @Value("${api.paths.users}") String usersPath) {
        return new UserClientImpl(builder, gatewayHost, gatewayPort, contextPath, usersPath);
    }

}

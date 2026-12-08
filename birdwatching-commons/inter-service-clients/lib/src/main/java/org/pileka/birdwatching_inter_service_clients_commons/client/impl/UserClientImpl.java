package org.pileka.birdwatching_inter_service_clients_commons.client.impl;

import lombok.extern.slf4j.Slf4j;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Slf4j
public class UserClientImpl extends AbstractClientImpl implements UserClient {
    public UserClientImpl(RestClient.Builder builder,
                          @Value("${api.gateway.host}") String gatewayHost,
                          @Value("${api.gateway.port}") String gatewayPort,
                          @Value("${server.servlet.context-path}") String contextPath,
                          @Value("${api.paths.users}") String usersPath) {
        super(builder, "http://%s:%s%s%s".formatted(gatewayHost, gatewayPort, contextPath, usersPath));
    }

    @Override
    public boolean userExists(long id) {
        return super.resourceExists(id);
    }

    @Override
    public String getUsernameById(long id) {
        log.debug("Resolving username for userId={}", id);
        String username = client
                .get()
                .uri("/{id}", id)
                .retrieve()
                .body(JsonNode.class)
                .get("username")
                .asString();
        log.debug("Resolved username for userId={}", id);
        return username;
    }
}

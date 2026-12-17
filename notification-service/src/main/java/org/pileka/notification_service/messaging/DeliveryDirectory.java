package org.pileka.notification_service.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
public class DeliveryDirectory {
    private final RestClient client;
    private final String birds;
    private final String users;

    public DeliveryDirectory(RestClient.Builder builder,
            @Value("${api.gateway.host}") String host, @Value("${api.gateway.port}") int port,
            @Value("${server.servlet.context-path}") String context,
            @Value("${api.paths.birds}") String birds, @Value("${api.paths.users}") String users) {
        this.client = builder.baseUrl("http://" + host + ":" + port + context).build();
        this.birds = birds;
        this.users = users;
    }

    public String getEmailById(long id) {
        return client.get().uri(users + "/{id}", id).retrieve().body(JsonNode.class).get("email").asString();
    }

    public String getCommonName(long id) {
        return client.get().uri(birds + "/{id}", id).header("Accept-Language", "ru")
                .retrieve().body(JsonNode.class).get("commonName").asString();
    }
}

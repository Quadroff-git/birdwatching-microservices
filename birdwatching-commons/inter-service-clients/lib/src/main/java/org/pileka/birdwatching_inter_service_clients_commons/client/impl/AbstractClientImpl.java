package org.pileka.birdwatching_inter_service_clients_commons.client.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

@Slf4j
public class AbstractClientImpl {

    protected RestClient client;

    private final String baseUrl;

    public AbstractClientImpl(RestClient.Builder builder, String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = builder
                .baseUrl(baseUrl)
                .build();
    }

    public boolean resourceExists(long id) {
        log.debug("Checking resource existence: {}{}", baseUrl, id);

        HttpStatusCode status = client
                .get()
                .uri("/{id}", id)
                .retrieve()
                .onStatus(code -> code.isSameCodeAs(HttpStatus.NOT_FOUND),
                        (request, response) -> {})
                .toBodilessEntity()
                .getStatusCode();

        if (status.isSameCodeAs(HttpStatus.OK)) {
            log.debug("Resource exists: {}{}", baseUrl, id);
            return true;
        }

        log.debug("Resource existence check returned no 200 response: {}{}", baseUrl, id);
        return false;
    }

}

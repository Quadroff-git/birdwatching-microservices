package org.pileka.birdwatching_inter_service_clients_commons.client.impl;

import lombok.extern.slf4j.Slf4j;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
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
        try {
            if (client
                    .get()
                    .uri("/{id}", id)
                    .retrieve()
                    .onStatus((code) -> code.isSameCodeAs(HttpStatusCode.valueOf(404)),
                            (request, response) -> {throw new EntityDoesntExistException("skebob");} )
                    .toEntity(Object.class)
                    .getStatusCode() == HttpStatusCode.valueOf(200)) {
                log.debug("Resource exists: {}{}", baseUrl, id);
                return true;
            }
        } catch (EntityDoesntExistException ex) {
            log.debug("Resource does not exist: {}{}", baseUrl, id);
            return false;
        }

        log.debug("Resource existence check returned no 200 response: {}{}", baseUrl, id);
        return false;
    }

}

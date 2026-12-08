package org.pileka.birdwatching_inter_service_clients_commons.client.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UserClientImplTest {

    private static final String USER_URL = "http://localhost:8080/api/users/1";

    private MockRestServiceServer server;
    private UserClientImpl client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new UserClientImpl(builder, "localhost", "8080", "/api", "/users");
    }

    @Test
    void returnsTrueWhenUserExists() {
        server.expect(requestTo(USER_URL)).andRespond(withSuccess());

        assertThat(client.userExists(1)).isTrue();
        server.verify();
    }

    @Test
    void returnsFalseWhenUserDoesNotExist() {
        server.expect(requestTo(USER_URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.userExists(1)).isFalse();
        server.verify();
    }

    @Test
    void propagatesOtherHttpErrors() {
        server.expect(requestTo(USER_URL)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> client.userExists(1))
                .isInstanceOf(RestClientResponseException.class);
        server.verify();
    }

    @Test
    void resolvesUsernameById() {
        server.expect(requestTo(USER_URL))
                .andRespond(withSuccess("{\"username\":\"alice\"}", MediaType.APPLICATION_JSON));

        assertThat(client.getUsernameById(1)).isEqualTo("alice");
        server.verify();
    }
}

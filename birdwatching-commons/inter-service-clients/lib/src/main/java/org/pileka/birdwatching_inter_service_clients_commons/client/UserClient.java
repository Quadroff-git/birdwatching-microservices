package org.pileka.birdwatching_inter_service_clients_commons.client;

public interface UserClient {

    boolean userExists(long id);

    String getUsernameById(long id);

}

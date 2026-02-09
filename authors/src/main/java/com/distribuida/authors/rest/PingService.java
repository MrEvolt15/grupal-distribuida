package com.distribuida.authors.rest;

import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;

/**
 * Ping REST service.
 */
public class PingService implements HttpService {

    @Override
    public void routing(HttpRules rules) {
        rules.get("/", this::ping);
    }

    /**
     * Simple ping endpoint.
     */
    private void ping(ServerRequest request, ServerResponse response) {
        response.send("Pong");
    }
}

package com.distribuida.books;

import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;

/**
 * Simple ping/pong service for health checks
 */
public class PingService implements HttpService {
    
    @Override
    public void routing(HttpRules rules) {
        rules.get("/", this::ping);
    }
    
    private void ping(ServerRequest req, ServerResponse res) {
        res.send("Pong");
    }
}

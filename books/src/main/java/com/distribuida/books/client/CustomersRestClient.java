package com.distribuida.books.client;

import io.helidon.http.Status;
import io.helidon.webclient.http1.Http1Client;
import io.helidon.webclient.http1.Http1ClientResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

public class CustomersRestClient {
    
    private static final Logger LOGGER = Logger.getLogger(CustomersRestClient.class.getName());
    private final Http1Client client;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    
    public CustomersRestClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = Http1Client.builder()
                .baseUri(baseUrl)
                .build();
        this.objectMapper = new ObjectMapper();
        LOGGER.info("CustomersRestClient initialized with base URL: " + baseUrl);
    }
    
    public CompletableFuture<List<Object>> findAll() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String path = "/customers";
                String fullUrl = baseUrl + path;
                LOGGER.info("Calling customers service: " + fullUrl);
                
                Http1ClientResponse response = client.get(path)
                        .request();
                
                LOGGER.info("Customers service response status: " + response.status());
                
                if (response.status() == Status.OK_200) {
                    String json = response.as(String.class);
                    LOGGER.info("Customers service response body: " + json);
                    List<Object> result = objectMapper.readValue(json, new TypeReference<List<Object>>() {});
                    return result;
                }
            } catch (Exception e) {
                LOGGER.severe("Error calling customers service: " + e.getMessage());
                e.printStackTrace();
            }
            return List.of();
        });
    }
}

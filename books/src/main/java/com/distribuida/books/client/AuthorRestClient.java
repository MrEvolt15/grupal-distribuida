package com.distribuida.books.client;

import io.helidon.http.Status;
import io.helidon.webclient.http1.Http1Client;
import io.helidon.webclient.http1.Http1ClientResponse;
import com.distribuida.books.dto.AuthorDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

public class AuthorRestClient {
    
    private static final Logger LOGGER = Logger.getLogger(AuthorRestClient.class.getName());
    private final Http1Client client;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    
    public AuthorRestClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = Http1Client.builder()
                .baseUri(baseUrl)
                .build();
        this.objectMapper = new ObjectMapper();
        LOGGER.info("AuthorRestClient initialized with base URL: " + baseUrl);
    }
    
    public CompletableFuture<List<AuthorDTO>> findByBook(String isbn) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String path = "/authors/find/" + isbn;
                String fullUrl = baseUrl + path;
                LOGGER.info("Calling authors service: " + fullUrl);
                
                Http1ClientResponse response = client.get(path)
                        .request();
                
                LOGGER.info("Authors service response status: " + response.status());
                
                if (response.status() == Status.OK_200) {
                    String json = response.as(String.class);
                    LOGGER.info("Authors service response body: " + json);
                    List<AuthorDTO> result = objectMapper.readValue(json, new TypeReference<List<AuthorDTO>>() {});
                    return result;
                } else {
                    LOGGER.warning("Authors service returned status: " + response.status());
                    // Fallback
                    AuthorDTO fallback = new AuthorDTO(0, "notfound", 0);
                    return List.of(fallback);
                }
            } catch (Exception e) {
                LOGGER.severe("Error calling authors service: " + e.getMessage());
                e.printStackTrace();
                AuthorDTO fallback = new AuthorDTO(0, "notfound", 0);
                return List.of(fallback);
            }
        });
    }
}

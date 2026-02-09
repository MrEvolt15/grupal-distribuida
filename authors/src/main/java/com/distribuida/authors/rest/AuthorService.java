package com.distribuida.authors.rest;

import com.distribuida.authors.db.Author;
import com.distribuida.authors.repo.AuthorRepository;
import io.helidon.config.Config;
import io.helidon.http.Status;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Author REST service.
 */
public class AuthorService implements HttpService {
    
    private final AuthorRepository authorRepository;
    private final Integer port;
    private final AtomicInteger index = new AtomicInteger(1);

    public AuthorService(AuthorRepository authorRepository, Config config) {
        this.authorRepository = authorRepository;
        this.port = config.get("server.port").asInt().orElse(8070);
    }

    @Override
    public void routing(HttpRules rules) {
        rules
            .get("/", this::findAll)
            .get("/{id}", this::findById)
            .get("/find/{isbn}", this::findByBook)
            .get("/test", this::test);
    }

    /**
     * Get all authors.
     */
    private void findAll(ServerRequest request, ServerResponse response) {
        List<Author> authors = authorRepository.listAll();
        response.send(authors);
    }

    /**
     * Get author by ID.
     */
    private void findById(ServerRequest request, ServerResponse response) {
        Long id = Long.parseLong(request.path().pathParameters().get("id"));
        
        authorRepository.findById(id)
            .ifPresentOrElse(
                author -> {
                    author.setName(author.getName() + " " + port);
                    response.send(author);
                },
                () -> response.status(Status.NOT_FOUND_404).send()
            );
    }

    /**
     * Find authors by book ISBN.
     */
    private void findByBook(ServerRequest request, ServerResponse response) {
        String isbn = request.path().pathParameters().get("isbn");
        int valor = index.getAndIncrement();
        /* 
        if (valor % 5 != 0) {
            String msg = String.format("Intento %d, generando error", valor);
            System.out.println("############author###########" + msg);
            throw new RuntimeException(msg);
        }
        */
        List<Author> authors = authorRepository.findByBook(isbn);
        List<Author> modifiedAuthors = authors.stream()
            .map(obj -> {
                String newName = String.format("%s (%s)", obj.getName(), port);
                obj.setName(newName);
                return obj;
            })
            .toList();
        
        response.send(modifiedAuthors);
    }

    /**
     * Test configuration.
     */
    private void test(ServerRequest request, ServerResponse response) {
        Config config = Config.global();
        
        // Log configuration sources
        System.out.println("=== Configuration Test ===");
        
        // Get some configuration values
        String dbUrl = config.get("db.connection.url").asString().orElse("N/A");
        Integer serverPort = config.get("server.port").asInt().orElse(0);
        
        System.out.println("DB URL: " + dbUrl);
        System.out.println("Server Port: " + serverPort);
        
        response.send("test");
    }
}

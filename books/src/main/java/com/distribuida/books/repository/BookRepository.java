package com.distribuida.books.repository;

import io.helidon.dbclient.DbClient;
import io.helidon.common.context.Contexts;
import com.distribuida.books.model.Book;
import com.distribuida.books.mapper.BookMapper;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class BookRepository {
    
    private final DbClient dbClient;
    
    public BookRepository() {
        this.dbClient = Contexts.globalContext()
                .get(DbClient.class)
                .orElseThrow(() -> new IllegalStateException("DbClient not found in global context"));
    }
    
    public BookRepository(DbClient dbClient) {
        this.dbClient = dbClient;
    }
    
    public CompletableFuture<Optional<Book>> findByIsbn(String isbn) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<Book> result = dbClient.execute()
                    .createNamedQuery("select-book-by-isbn")
                    .addParam("isbn", isbn)
                    .execute()
                    .findFirst()
                    .map(BookMapper::fromDbRow);
            return result;
        });
    }
    
    public CompletableFuture<List<Book>> findAll() {
        return CompletableFuture.supplyAsync(() -> {
            List<Book> result = dbClient.execute()
                    .createNamedQuery("select-all-books")
                    .execute()
                    .map(BookMapper::fromDbRow)
                    .collect(Collectors.toList());
            return result;
        });
    }
}

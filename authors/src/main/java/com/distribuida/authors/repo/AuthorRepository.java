package com.distribuida.authors.repo;

import com.distribuida.authors.db.Author;
import io.helidon.dbclient.DbClient;
import io.helidon.dbclient.DbRow;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AuthorRepository {
    
    private final DbClient dbClient;

    public AuthorRepository(DbClient dbClient) {
        this.dbClient = dbClient;
    }

    /**
     * Maps a database row to an Author object.
     */
    private Author mapRowToAuthor(DbRow row) {
        Author author = new Author();
        author.setId(row.column("id").get(Long.class));
        author.setName(row.column("name").get(String.class));
        author.setVersion(row.column("version").get(Integer.class));
        return author;
    }

    /**
     * Find all authors.
     */
    public List<Author> listAll() {
        return dbClient.execute()
                .createQuery("SELECT id, name, version FROM authors")
                .execute()
                .map(this::mapRowToAuthor)
                .collect(Collectors.toList());
    }

    /**
     * Find author by ID.
     */
    public Optional<Author> findById(Long id) {
        return dbClient.execute()
                .createGet("SELECT id, name, version FROM authors WHERE id = ?")
                .addParam(id)
                .execute()
                .map(this::mapRowToAuthor);
    }

    /**
     * Find authors by book ISBN.
     */
    public List<Author> findByBook(String isbn) {
        String query = "SELECT a.id, a.name, a.version " +
                      "FROM authors a " +
                      "INNER JOIN books_authors ba ON a.id = ba.authors_id " +
                      "WHERE ba.books_isbn = ?";
        
        return dbClient.execute()
                .createQuery(query)
                .addParam(isbn)
                .execute()
                .map(this::mapRowToAuthor)
                .collect(Collectors.toList());
    }
}

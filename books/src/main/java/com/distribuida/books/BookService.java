package com.distribuida.books;

import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import io.helidon.http.Status;
import com.distribuida.books.repository.BookRepository;
import com.distribuida.books.client.AuthorRestClient;
import com.distribuida.books.client.CustomersRestClient;
import com.distribuida.books.dto.BookDTO;
import com.distribuida.books.service.MapperService;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.stream.Collectors;

public class BookService implements HttpService {
    
    private final BookRepository bookRepository;
    private final AuthorRestClient authorClient;
    private final CustomersRestClient customersClient;
    private final ModelMapper mapper;
    
    public BookService(String authorsBaseUrl, String customersBaseUrl) {
        this.bookRepository = new BookRepository();
        this.authorClient = new AuthorRestClient(authorsBaseUrl);
        this.customersClient = new CustomersRestClient(customersBaseUrl);
        this.mapper = MapperService.getMapper();
    }
    
    @Override
    public void routing(HttpRules rules) {
        rules
            .get("/{isbn}", this::findByIsbn)
            .get("/", this::findAll)
            .get("/test", this::test)
            .get("/test2", this::test2);
    }
    
    private void findByIsbn(ServerRequest req, ServerResponse res) {
        String isbn = req.path().pathParameters().get("isbn");
        
        try {
            var bookOpt = bookRepository.findByIsbn(isbn).join();
            
            if (bookOpt.isEmpty()) {
                res.status(Status.NOT_FOUND_404).send();
                return;
            }
            
            var book = bookOpt.get();
            System.out.println("Buscando authors para el libro isbn= " + isbn);
            
            var authors = authorClient.findByBook(isbn).join();
            BookDTO dto = new BookDTO();
            mapper.map(book, dto);
            dto.setAuthors(authors);
            res.send(dto);
            
        } catch (Exception e) {
            System.err.println("Error finding book: " + e.getMessage());
            res.status(Status.INTERNAL_SERVER_ERROR_500).send();
        }
    }
    
    private void findAll(ServerRequest req, ServerResponse res) {
        try {
            var books = bookRepository.findAll().join();
            
            // Map books to DTOs and fetch authors for each
            List<BookDTO> dtos = books.stream()
                .map(book -> {
                    BookDTO dto = new BookDTO();
                    mapper.map(book, dto);
                    return dto;
                })
                .collect(Collectors.toList());
            
            // Fetch authors for all books
            var authorFutures = dtos.stream()
                .map(dto -> authorClient.findByBook(dto.getIsbn())
                    .thenApply(authors -> {
                        dto.setAuthors(authors);
                        return dto;
                    }))
                .toArray(java.util.concurrent.CompletableFuture[]::new);
            
            java.util.concurrent.CompletableFuture.allOf(authorFutures).join();
            
            res.send(dtos);
            
        } catch (Exception e) {
            System.err.println("Error finding all books: " + e.getMessage());
            res.status(Status.INTERNAL_SERVER_ERROR_500).send();
        }
    }
    
    private void test(ServerRequest req, ServerResponse res) {
        res.send("ok");
    }
    
    private void test2(ServerRequest req, ServerResponse res) {
        try {
            var customers = customersClient.findAll().join();
            res.send(customers);
        } catch (Exception e) {
            System.err.println("Error calling customers: " + e.getMessage());
            res.status(Status.INTERNAL_SERVER_ERROR_500).send();
        }
    }
}

package com.distribuida.books.mapper;

import io.helidon.dbclient.DbRow;
import com.distribuida.books.model.Book;

import java.math.BigDecimal;

public class BookMapper {
    
    public static Book fromDbRow(DbRow row) {
        Book book = new Book();
        book.setIsbn(row.column("isbn").getString());
        book.setTitle(row.column("title").getString());
        book.setPrice(row.column("price").as(BigDecimal.class).get());
        
        // Inventory fields if joined
        if (row.column("sold").isPresent()) {
            book.setInventorySold(row.column("sold").as(Integer.class).get());
        }
        if (row.column("supplied").isPresent()) {
            book.setInventorySupplied(row.column("supplied").as(Integer.class).get());
        }
        
        return book;
    }
}

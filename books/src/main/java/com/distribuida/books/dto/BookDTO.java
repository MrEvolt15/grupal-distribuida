package com.distribuida.books.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {
    private String title;
    private String isbn;
    private BigDecimal price;
    private Integer inventorySold;
    private Integer inventorySupplied;
    private List<AuthorDTO> authors;
}

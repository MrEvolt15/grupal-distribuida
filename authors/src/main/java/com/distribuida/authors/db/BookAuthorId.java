package com.distribuida.authors.db;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookAuthorId {
    private String bookIsbn;
    private Long authorId;
}

package com.distribuida.authors.db;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookAuthor {
    private BookAuthorId id;
    private Author author;
}

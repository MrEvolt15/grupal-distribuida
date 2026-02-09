package com.prog.distribuida.vaadin.model;

import java.util.List;

public class Book {
    private String isbn;
    private String title;
    private double price;
    private int inventorySold;
    private int inventorySupplied;
    private List<Author> authors;

    // Getters y Setters
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getInventorySold() {
        return inventorySold;
    }

    public void setInventorySold(int inventorySold) {
        this.inventorySold = inventorySold;
    }

    public int getInventorySupplied() {
        return inventorySupplied;
    }

    public void setInventorySupplied(int inventorySupplied) {
        this.inventorySupplied = inventorySupplied;
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public void setAuthors(List<Author> authors) {
        this.authors = authors;
    }
}
package com.prog.distribuida.vaadin.views;

import com.prog.distribuida.vaadin.model.Book;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.web.client.RestTemplate;

@Route("books")
public class BooksView extends VerticalLayout {

    @Value("${BOOKS_API_URL:http://localhost:8080/books}")
    private String url;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Grid<Book> grid = new Grid<>(Book.class);

    public BooksView() {
        // Layout principal
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.START);
        getStyle().set("background-color", "#f9f9f9");

        // Contenedor central
        VerticalLayout container = new VerticalLayout();
        container.setWidth("750px");
        container.setPadding(true);
        container.setSpacing(true);
        container.setAlignItems(Alignment.CENTER);
        container.getStyle().set("background-color", "white");
        container.getStyle().set("border-radius", "12px");
        container.getStyle().set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)");
        container.getStyle().set("padding", "2em");
        container.getStyle().set("margin-top", "2em");

        // Título
        H2 title = new H2("Lista de Libros");
        title.getStyle().set("color", "#0d6efd").set("margin-bottom", "1em").set("text-align", "center");

        // Botón cargar datos
        Button loadButton = new Button("Cargar datos");
        loadButton.getStyle()
                .set("background-color", "#0d6efd")
                .set("color", "white")
                .set("font-size", "1em")
                .set("padding", "0.5em 1.5em")
                .set("border-radius", "6px")
                .set("cursor", "pointer");
        loadButton.addClickListener(e -> fetchBooks());

        // Grid
        grid.setWidthFull();
        grid.setHeight("400px");
        grid.setColumns("isbn", "title", "price");

        // Selección para detalle
        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                getUI().ifPresent(ui -> ui.navigate("books-detalle/" + event.getValue().getIsbn()));
            }
        });

        container.add(title, loadButton, grid);
        add(container);

        // 🔹 Aquí ejecutamos fetchBooks automáticamente al crear la vista
        fetchBooks();
    }

    private void fetchBooks() {
        try {
            Book[] books = restTemplate.getForObject(url, Book[].class);
            if (books != null) {
                grid.setItems(books);
                Notification.show("Datos cargados correctamente!", 2000, Notification.Position.TOP_CENTER);
            } else {
                Notification.show("No se encontraron libros.", 2000, Notification.Position.TOP_CENTER);
            }
        } catch (Exception ex) {
            Notification.show("Error al cargar los libros: " + ex.getMessage(), 3000, Notification.Position.TOP_CENTER);
        }
    }
}
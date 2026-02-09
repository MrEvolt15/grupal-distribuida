package com.prog.distribuida.vaadin.views;

import com.prog.distribuida.vaadin.model.Book;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

@Route("books-detalle/:isbn")
public class BookDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${books.api.detail.url}")
    private String url = "http://localhost:8080/books/{isbn}";

    // Campos como atributos de clase para poder llenarlos desde loadBook
    private TextField isbnField;
    private TextField titleField;
    private NumberField priceField;
    private NumberField inventorySuppliedField;
    private NumberField inventorySoldField;

    public BookDetailView() {
        // Layout principal
        setSizeFull();
        setPadding(true);
        setAlignItems(Alignment.CENTER);
        getStyle().set("background-color", "#f9f9f9");

        // Contenedor central
        VerticalLayout container = new VerticalLayout();
        container.setWidth("450px");
        container.setAlignItems(Alignment.CENTER);
        container.getStyle().set("margin-top", "2em");
        container.getStyle().set("padding", "2em");
        container.getStyle().set("background-color", "white");
        container.getStyle().set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)");
        container.getStyle().set("border-radius", "12px");

        // Título
        H2 title = new H2("Detalle del Libro");
        title.getStyle()
                .set("color", "#0d6efd")
                .set("margin-bottom", "1em")
                .set("text-align", "center");

        // Inicializar campos
        isbnField = new TextField("ISBN");
        isbnField.setWidthFull();

        titleField = new TextField("Título");
        titleField.setWidthFull();

        priceField = new NumberField("Precio");
        priceField.setWidthFull();

        inventorySuppliedField = new NumberField("Inventario");
        inventorySuppliedField.setWidthFull();

        inventorySoldField = new NumberField("Vendidos");
        inventorySoldField.setWidthFull();
        inventorySoldField.setReadOnly(true);

        // Formulario
        FormLayout form = new FormLayout();
        form.setWidthFull();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );
        form.add(isbnField, titleField, priceField, inventorySuppliedField, inventorySoldField);

        // Botón guardar
        Button saveButton = new Button("Guardar");
        saveButton.getStyle()
                .set("background-color", "#0d6efd")
                .set("color", "white")
                .set("font-size", "1.1em")
                .set("padding", "0.6em 2em")
                .set("border-radius", "8px")
                .set("cursor", "pointer");

        saveButton.addClickListener(e -> saveBook());

        // Agregar al contenedor y al layout
        container.add(title, form, saveButton);
        add(container);
    }

    // Método que recibe el ISBN desde la URL antes de mostrar la vista
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String isbn = event.getRouteParameters().get("isbn").orElse(null);
        if (isbn != null) {
            loadBook(isbn);
        }
    }

    // Cargar libro desde microservicio
    private void loadBook(String isbn) {
        try {
            Book book = restTemplate.getForObject(url, Book.class, isbn);
            if (book != null) {
                isbnField.setValue(book.getIsbn());
                titleField.setValue(book.getTitle());
                priceField.setValue(book.getPrice());
                inventorySuppliedField.setValue((double) book.getInventorySupplied());
                inventorySoldField.setValue((double) book.getInventorySold());
            } else {
                Notification.show("Libro no encontrado", 3000, Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            Notification.show("Error al cargar el libro: " + e.getMessage(), 3000, Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    // Guardar libro actualizado en el microservicio
    private void saveBook() {
        try {
            Book book = new Book();
            book.setIsbn(isbnField.getValue());
            book.setTitle(titleField.getValue());
            book.setPrice(priceField.getValue());
            book.setInventorySupplied(inventorySuppliedField.getValue() != null ? inventorySuppliedField.getValue().intValue() : 0);
            book.setInventorySold(inventorySoldField.getValue() != null ? inventorySoldField.getValue().intValue() : 0);

            restTemplate.put("http://localhost:8080/books/" + book.getIsbn(), book);

            Notification notification = Notification.show("Libro guardado correctamente!", 3000, Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (Exception ex) {
            Notification notification = Notification.show("Libro no guardado!", 3000, Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

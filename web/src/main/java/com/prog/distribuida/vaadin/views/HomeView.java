package com.prog.distribuida.vaadin.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.orderedlayout.FlexComponent;

@Route("")
public class HomeView extends VerticalLayout {

    public HomeView() {
        // Layout principal
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        getStyle().set("background-color", "#f0f8ff");

        // Título principal
        H1 title = new H1("Bienvenido a BookStore");
        title.getStyle()
                .set("color", "#0d6efd")
                .set("font-size", "3em")
                .set("margin-bottom", "0.2em");

        // Subtítulo
        H3 subtitle = new H3("Explora nuestras vistas");
        subtitle.getStyle()
                .set("color", "#495057")
                .set("margin-top", "0")
                .set("margin-bottom", "2em");

        // Botón "Comenzar"
        Button startButton = new Button("Comenzar");
        startButton.getStyle()
                .set("background-color", "#0d6efd")
                .set("color", "white")
                .set("font-size", "1.2em")
                .set("padding", "0.8em 2em")
                .set("border-radius", "10px")
                .set("cursor", "pointer");

        // Acción del botón: navegar a BooksView
        startButton.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate("books"));
        });

        // Agregar componentes al layout
        add(title, subtitle, startButton);
    }
}
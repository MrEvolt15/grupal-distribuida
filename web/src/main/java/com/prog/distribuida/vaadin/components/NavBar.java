package com.prog.distribuida.vaadin.components;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.RouterLink;

public class NavBar extends AppLayout {
    public NavBar() {
        H1 title = new H1("Books Store");
        RouterLink homeLink = new RouterLink("Inicio", com.prog.distribuida.vaadin.views.HomeView.class);
        RouterLink booksLink = new RouterLink("Books", com.prog.distribuida.vaadin.views.BooksView.class);

        addToNavbar(title, homeLink, booksLink);
    }
}

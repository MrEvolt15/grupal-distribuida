package com.distribuida.db;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="purchase_orders")
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "delivered_on")
    private LocalDate delivered_on;

    @Column(name = "placed_on")
    private LocalDate placed_on;

    private BigDecimal total;
    private Integer status;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customers customer;

    // Getters y setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDate getDelivered_on() { return delivered_on; }
    public void setDelivered_on(LocalDate delivered_on) { this.delivered_on = delivered_on; }

    public LocalDate getPlaced_on() { return placed_on; }
    public void setPlaced_on(LocalDate placed_on) { this.placed_on = placed_on; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Customers getCustomer() { return customer; }
    public void setCustomer(Customers customer) { this.customer = customer; }
}

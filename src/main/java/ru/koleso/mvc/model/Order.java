package ru.koleso.mvc.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity(name = "orders")
public class Order {
    @Id
    @UuidGenerator
    private UUID id;
    private Status status;
    private UUID userId;
    private BigDecimal amount;

    private String products;

    public Order() {
    }

    public Order(Status status, UUID userId, BigDecimal amount, String products) {
        this.status = status;
        this.userId = userId;
        this.amount = amount;
        this.products = products;
    }

    public Status getStatus() {
        return status;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getProducts() {
        return products;
    }
}

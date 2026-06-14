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

    private enum Status {
        NEW,
        PACKED,
        DELIVERED
    }
}

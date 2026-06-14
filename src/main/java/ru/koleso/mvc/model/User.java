package ru.koleso.mvc.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity(name = "users")
public class User {
    @Id
    @UuidGenerator
    private UUID id;
    private String name;
    private String email;
}

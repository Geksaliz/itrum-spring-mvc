package ru.koleso.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.koleso.mvc.model.User;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
}

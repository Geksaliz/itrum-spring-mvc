package ru.koleso.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.koleso.mvc.model.Order;

import java.util.Collection;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Collection<Order> findAllByUserId(UUID userId);
}

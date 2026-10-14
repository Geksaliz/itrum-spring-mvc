package ru.koleso.mvc.service;

import org.springframework.stereotype.Service;
import ru.koleso.mvc.dto.request.OrderRequest;
import ru.koleso.mvc.model.Order;
import ru.koleso.mvc.model.Status;
import ru.koleso.mvc.repository.OrderRepository;

import java.math.BigDecimal;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void create(OrderRequest order) {
        orderRepository.save(new Order(Status.NEW, order.userId(), getAmount(order), order.products()));
    }

    private BigDecimal getAmount(OrderRequest order) {
        return BigDecimal.TEN;
    }
}

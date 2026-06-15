package ru.koleso.mvc.dto.response;

import com.fasterxml.jackson.annotation.JsonView;
import ru.koleso.mvc.config.Views;
import ru.koleso.mvc.model.Order;
import ru.koleso.mvc.model.Status;

import java.math.BigDecimal;

public record OrderResponse(
        @JsonView(Views.UserDetails.class)
        Status status,

        @JsonView(Views.UserDetails.class)
        BigDecimal amount,

        @JsonView(Views.UserDetails.class)
        String products
) {
    public OrderResponse(Order order) {
        this(order.getStatus(), order.getAmount(), order.getProducts());
    }
}

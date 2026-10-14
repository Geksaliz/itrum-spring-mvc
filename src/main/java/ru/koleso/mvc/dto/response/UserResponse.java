package ru.koleso.mvc.dto.response;

import com.fasterxml.jackson.annotation.JsonView;
import ru.koleso.mvc.config.Views;
import ru.koleso.mvc.model.User;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        @JsonView(Views.UserSummary.class)
        UUID id,

        @JsonView(Views.UserSummary.class)
        String name,

        @JsonView(Views.UserSummary.class)
        String email,

        @JsonView(Views.UserDetails.class)
        List<OrderResponse> orders
) {
    public UserResponse(User user) {
        this(user.getId(), user.getName(), user.getEmail(), null);
    }

    public UserResponse(UUID id, String name, String email) {
        this(id, name, email, null);
    }
}

package ru.koleso.mvc.dto.response;

import com.fasterxml.jackson.annotation.JsonView;
import ru.koleso.mvc.config.Views;

import java.util.List;

public record PageResponse<T>(
        @JsonView(Views.UserSummary.class)
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}

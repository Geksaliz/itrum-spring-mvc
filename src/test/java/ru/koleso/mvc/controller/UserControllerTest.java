package ru.koleso.mvc.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.koleso.mvc.dto.request.UserRequest;
import ru.koleso.mvc.dto.response.OrderResponse;
import ru.koleso.mvc.dto.response.PageResponse;
import ru.koleso.mvc.dto.response.UserResponse;
import ru.koleso.mvc.model.Status;
import ru.koleso.mvc.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.koleso.mvc.dto.exception.ErrorCode.VALIDATION_ERROR;

@WebMvcTest(UserController.class)
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldCreateUserSuccessfullyWhenRequestIsValid() throws Exception {
        UserRequest request = new UserRequest("Koleso", "koleso@example.ru");
        UUID uuid = UUID.randomUUID();
        UserResponse savedUser = new UserResponse(uuid, "Koleso", "koleso@example.ru");
        when(userService.create(any(UserRequest.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(uuid.toString()))
                .andExpect(jsonPath("$.name").value("Koleso"))
                .andExpect(jsonPath("$.email").value("koleso@example.ru"));

        verify(userService).create(any(UserRequest.class));
    }

    @Test
    void shouldReturnBadRequestInvalidEmailFormatValidationErrorWhenCreateUser() throws Exception {
        UserRequest request = new UserRequest("Koleso", "invalid-format");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(VALIDATION_ERROR.name()))
                .andExpect(jsonPath("$.message").value(containsString("Invalid email format")));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnBadRequestExceedEmailCharactersValidationErrorWhenCreateUser() throws Exception {
        String longEmail = "a".repeat(250) + "@example.ru";
        UserRequest request = new UserRequest("Koleso", longEmail);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(VALIDATION_ERROR.name()))
                .andExpect(jsonPath("$.message").value(containsString("Email must not exceed 255 characters")));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnBadRequestNameAndEmailAreBlankValidationErrorWhenCreateUser() throws Exception {
        UserRequest request = new UserRequest("", " ");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(VALIDATION_ERROR.name()))
                .andExpect(jsonPath("$.message", containsString("Name must not be blank")))
                .andExpect(jsonPath("$.message", containsString("Email must not be blank")));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnPageWhenGetAllUsers() throws Exception {
        UserResponse user = new UserResponse(
                UUID.randomUUID(),
                "Koleso",
                "koleso@example.ru"
        );
        PageResponse<UserResponse> page = new PageResponse<>(List.of(user), 0, 10, 1, 1);
        when(userService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/v1/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Koleso"))
                .andExpect(jsonPath("$.content[0].email").value("koleso@example.ru"));

        verify(userService).findAll(0, 10);
    }

    @Test
    void shouldReturnUserWhenGetUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserResponse response =
                new UserResponse(
                        id,
                        "Koleso",
                        "koleso@example.ru"
                );
        when(userService.getUser(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Koleso"))
                .andExpect(jsonPath("$.email").value("koleso@example.ru"));

        verify(userService).getUser(id);
    }

    @Test
    void shouldReturnUpdatedUserWhenUpdateUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserRequest request =
                new UserRequest(
                        "Koleso",
                        "koleso@example.ru"
                );
        UserResponse response =
                new UserResponse(
                        id,
                        "Koleso",
                        "koleso@example.ru"
                );
        when(userService.update(eq(id), any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Koleso"))
                .andExpect(jsonPath("$.email").value("koleso@example.ru"));

        verify(userService).update(eq(id), any(UserRequest.class));
    }

    @Test
    void shouldReturnOkWhenDeleteUser() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing()
                .when(userService)
                .delete(id);

        mockMvc.perform(delete("/api/v1/users/{id}", id))
                .andExpect(status().isNoContent());

        verify(userService).delete(id);
    }

    @Test
    void shouldReturnPageWhenGetAllUsersShowOnlyUserSummary() throws Exception {
        UserResponse user = new UserResponse(
                UUID.randomUUID(),
                "Koleso",
                "koleso@example.ru",
                List.of(new OrderResponse(Status.NEW, BigDecimal.TEN, "test"))
        );
        PageResponse<UserResponse> page = new PageResponse<>(List.of(user), 0, 10, 1, 1);
        when(userService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/v1/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Koleso"))
                .andExpect(jsonPath("$.content[0].email").value("koleso@example.ru"))
                .andExpect(jsonPath("$.content[0].orders").doesNotExist());

        verify(userService).findAll(0, 10);
    }

    @Test
    void shouldReturnUserWhenGetUserShowUserDetails() throws Exception {
        UUID id = UUID.randomUUID();
        OrderResponse order = new OrderResponse(Status.NEW, BigDecimal.TEN, "test");
        UserResponse response =
                new UserResponse(
                        id,
                        "Koleso",
                        "koleso@example.ru",
                        List.of(order)
                );
        when(userService.getUser(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Koleso"))
                .andExpect(jsonPath("$.email").value("koleso@example.ru"))
                .andExpect(jsonPath("$.orders").isArray())
                .andExpect(jsonPath("$.orders[0].status").value(Status.NEW.toString()))
                .andExpect(jsonPath("$.orders[0].amount").value(10))
                .andExpect(jsonPath("$.orders[0].products").value("test"));

        verify(userService).getUser(id);
    }
}

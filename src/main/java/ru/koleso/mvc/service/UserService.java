package ru.koleso.mvc.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.koleso.mvc.dto.request.UserRequest;
import ru.koleso.mvc.dto.response.OrderResponse;
import ru.koleso.mvc.dto.response.PageResponse;
import ru.koleso.mvc.dto.response.UserResponse;
import ru.koleso.mvc.model.User;
import ru.koleso.mvc.repository.OrderRepository;
import ru.koleso.mvc.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public UserService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public UserResponse create(UserRequest request) {
        final User user = userRepository.save(new User(request.name(), request.email()));

        return new UserResponse(user);
    }

    public PageResponse<UserResponse> findAll(int page, int size) {
        final Pageable pageable = PageRequest.of(page, size);

        final Page<User> user = userRepository.findAll(pageable);

        return new PageResponse<>(
                user.getContent().stream().map(UserResponse::new).toList(),
                user.getNumber(),
                user.getSize(),
                user.getTotalElements(),
                user.getTotalPages()
        );
    }

    public UserResponse getUser(UUID userId) {
        final User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with id: " + userId + " not found"));
        final List<OrderResponse> orders = orderRepository.findAllByUserId(userId)
                .stream()
                .map(OrderResponse::new)
                .toList();

        return new UserResponse(userId, user.getName(), user.getEmail(), orders);
    }

    public UserResponse update(UUID userId, UserRequest request) {
        return userRepository.findById(userId)
                .map(user -> {
                    if (request.email() != null) {
                        user.setEmail(request.email());
                    }

                    if (request.name() != null) {
                        user.setName(request.name());
                    }

                    return userRepository.save(user);
                })
                .map(UserResponse::new)
                .orElseThrow(() -> new EntityNotFoundException("User with id: " + userId + " not found"));
    }

    public void delete(UUID id) {
        userRepository.deleteById(id);
    }
}

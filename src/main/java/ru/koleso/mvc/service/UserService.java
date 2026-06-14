package ru.koleso.mvc.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.koleso.mvc.dto.request.UserRequest;
import ru.koleso.mvc.dto.response.UserResponse;
import ru.koleso.mvc.model.User;
import ru.koleso.mvc.repository.UserRepository;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse create(UserRequest request) {
        final User user = userRepository.save(new User(request.name(), request.email()));

        return new UserResponse(user);
    }

    public Page<UserResponse> findAll(int page, int size) {
        final Pageable pageable = PageRequest.of(page, size);

        return userRepository.findAll(pageable)
                .map(UserResponse::new);
    }

    public UserResponse getUser(UUID userId) {
        return userRepository.findById(userId)
                .map(UserResponse::new)
                .orElseThrow(() -> new EntityNotFoundException("User with id: " + userId + " not found"));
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

package com.todo.todo_backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.todo.todo_backend.dto.RegisterRequest;
import com.todo.todo_backend.model.User;
import com.todo.todo_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService; // We are testing this class

    @Test
    void register_ShouldSaveUser_WhenEmailIsUnique() {
        RegisterRequest request = new RegisterRequest("Test", "test@test.com", "password123");

        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashed_secret");

        User savedUser = User.builder()
                .id(1L)
                .name(request.getName())
                .email(request.getEmail())
                .password("hashed_secret")
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        User result = authService.register(request);
        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isEqualTo("hashed_secret"); // Should be hashed
        verify(userRepository).save(any(User.class)); // Verify save was actually called
    }
}
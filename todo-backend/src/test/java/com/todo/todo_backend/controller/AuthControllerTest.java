package com.todo.todo_backend.controller;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.todo_backend.dto.LoginRequest;
import com.todo.todo_backend.dto.LoginResponse;
import com.todo.todo_backend.dto.RegisterRequest;
import com.todo.todo_backend.model.User;
import com.todo.todo_backend.service.AuthService;
import com.todo.todo_backend.repository.UserRepository; // Import
import com.todo.todo_backend.security.JwtAuthenticationFilter; // Import
import com.todo.todo_backend.security.JwtService; // Import

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_ShouldReturnUser_WhenValidRequest() throws Exception {
        RegisterRequest request = new RegisterRequest("Test User", "test@test.com", "password123");

        User mockedUser = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@test.com")
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(mockedUser);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsAreCorrect() throws Exception {
        LoginRequest loginRequest = new LoginRequest("test@test.com", "password123");

        // Mock the service to return a token object
        LoginResponse expectedResponse = new LoginResponse("mocked-jwt-token", 3600L);
        when(authService.login(any(LoginRequest.class))).thenReturn(expectedResponse);

        // Act & Assert
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token"));
    }
}
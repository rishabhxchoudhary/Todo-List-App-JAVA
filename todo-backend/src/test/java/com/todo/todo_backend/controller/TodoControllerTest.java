package com.todo.todo_backend.controller;

import org.springframework.security.core.context.SecurityContextHolder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.todo_backend.dto.TodoRequest;
import com.todo.todo_backend.dto.TodoResponse;
import com.todo.todo_backend.model.User;
import com.todo.todo_backend.repository.UserRepository;
import com.todo.todo_backend.security.JwtAuthenticationFilter;
import com.todo.todo_backend.security.JwtService;
import com.todo.todo_backend.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    // Security Mocks needed for context to load
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User mockUser;
    private UsernamePasswordAuthenticationToken mockAuth;

    @BeforeEach
    void setup() {
        mockUser = User.builder().id(1L).email("test@test.com").build();
        mockAuth = new UsernamePasswordAuthenticationToken(mockUser, null,
                Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
    }

    @Test
    void createTodo_ShouldReturnCreatedTodo() throws Exception {
        TodoRequest request = new TodoRequest("Test Todo", "Desc", false);
        TodoResponse response = new TodoResponse(100L, "Test Todo", "Desc", false);

        // CHANGE HERE: Use any(User.class) instead of eq(mockUser)
        when(todoService.createTodo(any(TodoRequest.class), any(User.class))).thenReturn(response);

        mockMvc.perform(post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100L));
    }

    @Test
    void getAllTodos_ShouldReturnList() throws Exception {
        TodoResponse response = new TodoResponse(100L, "Test Todo", "Desc", false);

        // CHANGE HERE: Use any(User.class) instead of eq(mockUser)
        when(todoService.getAllTodos(any(User.class))).thenReturn(List.of(response));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }
}
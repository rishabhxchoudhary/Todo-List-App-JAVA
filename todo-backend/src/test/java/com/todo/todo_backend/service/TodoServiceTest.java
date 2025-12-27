package com.todo.todo_backend.service;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.todo.todo_backend.dto.TodoRequest;
import com.todo.todo_backend.dto.TodoResponse;
import com.todo.todo_backend.model.Todo;
import com.todo.todo_backend.model.User;
import com.todo.todo_backend.repository.TodoRepository;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    @Test
    void createTodo_ShouldReturnResponse() {
        // Arrange
        User user = User.builder().id(1L).email("test@test.com").build();
        TodoRequest request = new TodoRequest("Title", "Desc", false);

        Todo savedTodo = Todo.builder()
                .id(100L)
                .title("Title")
                .description("Desc")
                .completed(false)
                .user(user)
                .build();

        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        TodoResponse response = todoService.createTodo(request, user);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getTitle()).isEqualTo("Title");
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void deleteTodo_ShouldThrowException_WhenUserIsNotOwner() {
        User owner = User.builder().id(1L).build();
        User hacker = User.builder().id(2L).build();

        Todo todo = Todo.builder().id(100L).user(owner).build();

        when(todoRepository.findById(100L)).thenReturn(Optional.of(todo));

        assertThatThrownBy(() -> todoService.deleteTodo(100L, hacker))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Unauthorized access to todo");
    }
}
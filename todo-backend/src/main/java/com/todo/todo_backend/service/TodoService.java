package com.todo.todo_backend.service;

import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.todo.todo_backend.dto.TodoRequest;
import com.todo.todo_backend.dto.TodoResponse;
import com.todo.todo_backend.model.Todo;
import com.todo.todo_backend.model.User;
import com.todo.todo_backend.repository.TodoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TodoService {
    private final TodoRepository todoRepository;

    public TodoResponse createTodo(TodoRequest request, User user) {
        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.isCompleted())
                .user(user)
                .build();
        Todo finalTodo = todoRepository.save(todo);
        TodoResponse res = TodoResponse.builder()
                .id(finalTodo.getId())
                .title(finalTodo.getTitle())
                .description(finalTodo.getDescription())
                .completed(finalTodo.isCompleted())
                .build();
        return res;
    }

    public void deleteTodo(Long todoId, User user) {
        Optional<Todo> todo = todoRepository.findById(todoId);
        if (todo.isEmpty()) {
            throw new RuntimeException("Todo item does not exists");
        }
        if (!Objects.equals(todo.get().getUser().getId(), user.getId())) {
            throw new RuntimeException("Unauthorized access to todo");
        }
        todoRepository.delete(todo.get());
    }
}

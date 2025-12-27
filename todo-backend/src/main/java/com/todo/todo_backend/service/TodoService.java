package com.todo.todo_backend.service;

import java.util.List;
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

    private TodoResponse mapToTodoResponse(Todo todo) {
        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.isCompleted())
                .build();
    }

    public TodoResponse createTodo(TodoRequest request, User user) {
        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.isCompleted())
                .user(user)
                .build();
        Todo finalTodo = todoRepository.save(todo);
        TodoResponse res = mapToTodoResponse(finalTodo);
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

    public List<TodoResponse> getAllTodos(User user, String keyword) {
        List<Todo> todos;
        if (keyword != null && !keyword.trim().isEmpty()) {
            todos = todoRepository.findByUserIdAndTitleContainingIgnoreCase(user.getId(), keyword);
        } else {
            todos = todoRepository.findAllByUserId(user.getId());
        }
        return todos.stream()
                .map(this::mapToTodoResponse)
                .toList();
    }

    public TodoResponse updateTodo(Long todoId, TodoRequest request, User user) {
        Optional<Todo> todo = todoRepository.findById(todoId);
        if (todo.isEmpty()) {
            throw new RuntimeException("Todo item does not exists");
        }
        if (!Objects.equals(todo.get().getUser().getId(), user.getId())) {
            throw new RuntimeException("Unauthorized access to todo");
        }
        Todo current = todo.get();
        current.setTitle(request.getTitle());
        current.setDescription(request.getDescription());
        current.setCompleted(request.isCompleted());
        Todo finalTodo = todoRepository.save(current);
        return mapToTodoResponse(finalTodo);
    }
}

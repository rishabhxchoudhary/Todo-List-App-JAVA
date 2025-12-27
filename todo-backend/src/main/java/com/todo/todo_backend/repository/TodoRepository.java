package com.todo.todo_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.todo_backend.model.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    public List<Todo> findAllByUserId(Long id);

    List<Todo> findByUserIdAndTitleContainingIgnoreCase(Long userId, String title);
}

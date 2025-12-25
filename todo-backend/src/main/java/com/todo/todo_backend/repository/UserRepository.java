package com.todo.todo_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.todo_backend.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    public User findByEmail(String email);
}

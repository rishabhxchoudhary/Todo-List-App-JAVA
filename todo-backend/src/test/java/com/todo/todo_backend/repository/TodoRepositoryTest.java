package com.todo.todo_backend.repository;

import com.todo.todo_backend.model.Todo;
import com.todo.todo_backend.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class TodoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TodoRepository todoRepository;

    @Test
    public void testFindAllByUserId_ReturnsUserTodosOnly() {
        // Arrange
        // 1. Create and Save Users
        User user1 = User.builder().name("User 1").email("u1@test.com").password("pass").build();
        User user2 = User.builder().name("User 2").email("u2@test.com").password("pass").build();

        entityManager.persist(user1);
        entityManager.persist(user2);

        // 2. Create Todos
        Todo todo1 = Todo.builder().title("Buy Milk").completed(false).user(user1).build();
        Todo todo2 = Todo.builder().title("Walk Dog").completed(true).user(user1).build();
        Todo todo3 = Todo.builder().title("Secret Plan").completed(false).user(user2).build();

        entityManager.persist(todo1);
        entityManager.persist(todo2);
        entityManager.persist(todo3);

        entityManager.flush(); // Force write to DB

        // Act
        List<Todo> user1Todos = todoRepository.findAllByUserId(user1.getId());

        // Assert
        assertThat(user1Todos).hasSize(2);
        assertThat(user1Todos).extracting(Todo::getTitle).contains("Buy Milk", "Walk Dog");
        assertThat(user1Todos).extracting(Todo::getTitle).doesNotContain("Secret Plan");
    }
}
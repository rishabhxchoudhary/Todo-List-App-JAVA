package com.todo.todo_backend.security;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

@SpringBootTest
public class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void testTokenGenerationAndValidation() {
        String email = "test@example.com";
        UserDetails userDetails = new User(email, "password", Collections.emptyList());
        String token = jwtService.generateToken(userDetails);
        String extractedEmail = jwtService.extractUsername(token);
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertThat(token).isNotBlank();
        assertThat(extractedEmail).isEqualTo(email);
        assertThat(isValid).isTrue();
    }


}
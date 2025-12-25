package com.todo.todo_backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @GetMapping("/ping/secure")
    public String securePing() {
        return "Secure Pong! You are logged in.";
    }
}

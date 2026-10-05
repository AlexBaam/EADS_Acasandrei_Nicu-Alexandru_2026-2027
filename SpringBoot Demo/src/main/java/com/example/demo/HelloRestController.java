package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // ← This class handles web requests
public class HelloRestController {
    @GetMapping("/api/hello")
    public String sayHello(String name) {
        return String.format("Hello, %s!", name);
    }
}

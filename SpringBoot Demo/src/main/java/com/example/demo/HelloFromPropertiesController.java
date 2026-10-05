package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloFromPropertiesController {

    @Value("${hello-message:Hello, didn't wrok from props!}")
    private String helloMsg;

    @Value("${welcome-message:Hello, didn't wrok from props!}")
    private String wrongMsg;

    @GetMapping("/api/prop-hello")
    public String sayHello() {
        return String.format(helloMsg);
    }

    @GetMapping("/api/wrong-prop-hello")
    public String sayWrongHello() {
        return String.format(wrongMsg);
    }
}

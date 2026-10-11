package com.example.lab3.compulsory;

import com.example.lab3.interfaces.Greeting;
import org.springframework.stereotype.Component;

@Component
public class GreetingImplement implements Greeting {
    @Override
    public String sayHello() { return "Hello there...."; }
}// @Component is the generic stereotype annotation in Spring.

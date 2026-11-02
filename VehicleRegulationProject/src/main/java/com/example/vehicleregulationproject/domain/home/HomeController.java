package com.example.vehicleregulationproject.domain.home;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String welcome() {
        return "Welcome to the Vehicle Routing Optimization System (VROS) API!";
    }
}
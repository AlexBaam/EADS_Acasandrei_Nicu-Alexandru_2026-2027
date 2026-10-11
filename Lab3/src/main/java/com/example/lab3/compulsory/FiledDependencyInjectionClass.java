package com.example.lab3.compulsory;

import org.springframework.stereotype.Component;

@Component
public class FiledDependencyInjectionClass {
    public String HereIDidAFieldDI(){
        return "So here I did a field DI with @Autowire!";
    }
}

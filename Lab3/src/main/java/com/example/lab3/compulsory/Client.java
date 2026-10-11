package com.example.lab3.compulsory;

import com.example.lab3.interfaces.Greeting;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Client {
    private final Greeting greeting;

    private String name;

    @Autowired
    private FiledDependencyInjectionClass filedDependencyInjectionClass;

    private String someInformation;

    public Client(Greeting greeting) {
        this.greeting = greeting; // Constructor injection
    }

    @Autowired(required = false)
    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return this.name;
    }

    public void doWork() throws InterruptedException {
        System.out.println(greeting.sayHello());
        System.out.println("My name is " + this.getName());
        System.out.println("Wait, I forgot to set my name first...");

        this.setName("Nicu");

        System.out.println("Okkk, done!");
        System.out.println("So yeah, my name is " + this.getName());

        System.out.println("One last thing: " + filedDependencyInjectionClass.HereIDidAFieldDI());
    }
}
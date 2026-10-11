package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
		System.out.println("HELLO WORLD!!!!!!!!!!!!!!!");

		//Endpoint basic luat din curs da pus cu nume mai fun decat Joe, btw e pe 8081
		System.out.println("http://localhost:8081/api/hello?name=NicuAlaMicu");

		//Endpoint ptr actuator
		System.out.println("http://localhost:8081/actuator/info");
		System.out.println("http://localhost:8081/actuator/health");
		System.out.println("http://localhost:8081/actuator/nicu-endpoint");
		System.out.println("http://localhost:8081/actuator/hw-endpoint");
	}
}

package com.example.vehicleregulationproject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableCaching
@EnableAsync // needed by @ApplicationModuleListener, which runs listeners in the background
public class VehicleRegulationProjectApplication {

    private static final Logger log = LoggerFactory.getLogger(VehicleRegulationProjectApplication.class);

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(VehicleRegulationProjectApplication.class, args);
        Environment env = context.getEnvironment();

        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String[] activeProfiles = env.getActiveProfiles().length > 0 ? env.getActiveProfiles() : env.getDefaultProfiles();

        log.info("""
                
                \tApplication '{}' is running! Access URLs:
                \tLocal: \t\thttp://localhost:{}{}
                \tProfile(s): \t{}""",
                env.getProperty("spring.application.name"),
                port,
                contextPath,
                String.join(", ", activeProfiles)
        );

        log.info("http://localhost:8080/swagger-ui.html");
    }
}
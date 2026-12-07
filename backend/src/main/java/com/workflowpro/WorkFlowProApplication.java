package com.workflowpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WorkFlowPro - Task Management System
 * 
 * Started this project to practice Spring Boot + React.
 * Basic CRUD with JWT auth and role-based permissions.
 */
@SpringBootApplication
public class WorkFlowProApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkFlowProApplication.class, args);

        // nice to see this in terminal when testing
        System.out.println();
        System.out.println("  WorkFlowPro is running!");
        System.out.println("  API: http://localhost:8080");
        System.out.println("  Swagger: http://localhost:8080/swagger-ui.html");
        System.out.println();
    }
}

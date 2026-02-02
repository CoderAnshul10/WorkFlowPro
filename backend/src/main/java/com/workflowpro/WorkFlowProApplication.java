package com.workflowpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for WorkFlowPro Application.
 * 
 * WorkFlowPro is an employee task management system that allows:
 * - Admins to manage users and view all tasks
 * - Managers to create and assign tasks to employees
 * - Employees to update task status and add comments
 */
@SpringBootApplication
public class WorkFlowProApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkFlowProApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  WorkFlowPro API is running!");
        System.out.println("  Swagger UI: http://localhost:8080/swagger-ui.html");
        System.out.println("===========================================");
    }
}

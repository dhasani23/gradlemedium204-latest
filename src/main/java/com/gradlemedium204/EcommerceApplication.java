package com.gradlemedium204;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application entry point for the e-commerce platform.
 * This class serves as the bootstrap point for the Spring Boot application.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@SpringBootApplication
public class EcommerceApplication {

    /**
     * Main method that starts the Spring Boot application.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}
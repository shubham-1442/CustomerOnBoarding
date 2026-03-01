package com.banking.customerservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.validation.annotation.Validated;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// Swagger OpenAPI definition
@OpenAPIDefinition(info = @Info(title = "Customer Service API", version = "1.0", description = "API for managing customer registration and verification")

)
@SpringBootApplication
@EnableEurekaClient
@Validated
public class CustomerserviceApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(CustomerserviceApplication.class, args);
	}
}
package com.banking.accountservice;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
@OpenAPIDefinition(info = @Info(
        title = "Account Service API",
        version = "1.0",
        description = "API for managing account registration"
))
@SpringBootApplication
@EnableEurekaClient
public class AccountserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountserviceApplication.class, args);
    }
}
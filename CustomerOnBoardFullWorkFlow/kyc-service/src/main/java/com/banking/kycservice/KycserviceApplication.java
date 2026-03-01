
package com.banking.kycservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@OpenAPIDefinition(info = @Info(title = "Kyc Service API", version = "1.0", description = "API for managing KYC registration and verification"))

@SpringBootApplication
@EnableEurekaClient

public class KycserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(KycserviceApplication.class, args);
	}
}

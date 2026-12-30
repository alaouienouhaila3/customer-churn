package com.churn.churn_ai_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
@EnableFeignClients
@SpringBootApplication
public class ChurnAiServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChurnAiServiceApplication.class, args);
	}

}

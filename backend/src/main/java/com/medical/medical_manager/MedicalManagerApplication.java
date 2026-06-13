package com.medical.medical_manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class MedicalManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicalManagerApplication.class, args);
	}

}

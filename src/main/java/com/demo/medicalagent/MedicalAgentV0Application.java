package com.demo.medicalagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MedicalAgentV0Application {

	public static void main(String[] args) {
		SpringApplication.run(MedicalAgentV0Application.class, args);
	}

}

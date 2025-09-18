package com.aconids.cvtheque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class CvthequeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(CvthequeBackendApplication.class, args);
	}

}

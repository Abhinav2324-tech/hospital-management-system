/*
 * Starts the Spring Boot hospital management service and loads its web and
 * persistence components.
 */
package com.bridgelabz.hospitalmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HospitalManagementSystemApplication {

	public static void main(String[] args) {
		// Pass startup arguments to Spring Boot to create the application context.
		SpringApplication.run(HospitalManagementSystemApplication.class, args);
	}

}

package com.devandre.rentalx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RentalxApplication {

	public static void main(String[] args) {
		SpringApplication.run(RentalxApplication.class, args);
	}

}

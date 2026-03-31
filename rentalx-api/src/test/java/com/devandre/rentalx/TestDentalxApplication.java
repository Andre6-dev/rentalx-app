package com.devandre.rentalx;

import org.springframework.boot.SpringApplication;

public class TestDentalxApplication {

	public static void main(String[] args) {
		SpringApplication.from(RentalxApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

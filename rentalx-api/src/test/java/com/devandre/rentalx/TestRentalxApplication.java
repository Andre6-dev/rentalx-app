package com.devandre.rentalx;

import org.springframework.boot.SpringApplication;

public class TestRentalxApplication {

	public static void main(String[] args) {
		SpringApplication.from(RentalxApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

package com.manish.inventory_processor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InventoryProcessorApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryProcessorApplication.class, args);
	}

}

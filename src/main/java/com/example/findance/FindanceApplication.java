package com.example.findance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FindanceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FindanceApplication.class, args);
	}

}

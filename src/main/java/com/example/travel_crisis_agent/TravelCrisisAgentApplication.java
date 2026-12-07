package com.example.travel_crisis_agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TravelCrisisAgentApplication {

	public static void main(String[] args) {
		SpringApplication.run(TravelCrisisAgentApplication.class, args);
	}

}

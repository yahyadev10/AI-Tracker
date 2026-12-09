package com.App.TaskTracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class TaskTrackerApplication {

	public static void main(String[] args) {
		String timezone = System.getenv().getOrDefault("APP_TIMEZONE", "Europe/Paris");
		TimeZone.setDefault(TimeZone.getTimeZone(timezone));
		SpringApplication.run(TaskTrackerApplication.class, args);
	}

}

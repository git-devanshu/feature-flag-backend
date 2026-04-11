package com.featureflag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;


@EnableAsync
@SpringBootApplication
public class FeatureFlagBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(FeatureFlagBackendApplication.class, args);
	}
}

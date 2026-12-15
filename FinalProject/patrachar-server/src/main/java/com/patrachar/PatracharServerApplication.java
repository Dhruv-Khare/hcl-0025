package com.patrachar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan(basePackages = "com.patrachar.config")
public class PatracharServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PatracharServerApplication.class, args);
	}

}

package com.incident;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.incident.integration")
public class CsvImportApplication {

	public static void main(String[] args) {
				SpringApplication.run(CsvImportApplication.class, args);
	}

}

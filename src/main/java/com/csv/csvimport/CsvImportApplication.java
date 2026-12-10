package com.csv.csvimport;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.csv.csvimport.integration")
public class CsvImportApplication {

	public static void main(String[] args) {
				SpringApplication.run(CsvImportApplication.class, args);
	}

}

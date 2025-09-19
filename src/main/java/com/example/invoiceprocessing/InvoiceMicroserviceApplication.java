package com.example.invoiceprocessing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class InvoiceMicroserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InvoiceMicroserviceApplication.class, args);
	}

}
